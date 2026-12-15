#!/usr/bin/env python3
"""Live-Souffleur fürs Q&A: Teams-Audio -> OpenAI gpt-live-transcribe -> Frage erkannt -> Claude streamt Antwort.

Schnellstart (Details in README.md):
    export OPENAI_API_KEY=...  ANTHROPIC_API_KEY=...
    python3 tools/meeting_assist/meeting_assist.py --list-devices
    python3 tools/meeting_assist/meeting_assist.py --device "BlackHole 2ch"

Im Lauf:
    Enter            -> sofort Antwort auf das, was zuletzt gesagt wurde
    Text + Enter     -> eigene Frage tippen (wird mit Transkript-Kontext beantwortet)
    /auto            -> automatische Fragenerkennung an/aus
    /q               -> beenden
"""

from __future__ import annotations

import argparse
import asyncio
import base64
import json
import os
import re
import sys
import threading
import time
from collections import deque
from dataclasses import dataclass, field
from datetime import datetime
from pathlib import Path

import numpy as np

sys.path.insert(0, str(Path(__file__).resolve().parent))
import context_bundle  # noqa: E402

OPENAI_WS_URL = "wss://api.openai.com/v1/realtime?intent=transcription"
TRANSCRIBE_MODEL = "gpt-live-transcribe"
RATE = 24_000  # gpt-live-transcribe erwartet PCM16 mono 24 kHz
BLOCK_MS = 50

MODELS = {"sonnet": "claude-sonnet-5-5", "opus": "claude-opus-5-5"}
FALLBACK_BETA = "server-side-fallback-2026-07-01"

# --- Terminal-Farben -------------------------------------------------------
TTY = sys.stdout.isatty()


def _c(code: str) -> str:
    return code if TTY else ""


DIM, BOLD, CYAN, YEL, RED, GRN, RST = (
    _c("\033[2m"), _c("\033[1m"), _c("\033[36m"), _c("\033[33m"), _c("\033[31m"), _c("\033[32m"), _c("\033[0m"),
)

SYSTEM_PROMPT = """Du bist der Souffleur für David im mündlichen Q&A zum ZHAW-Projekt ABYSS (Modul PM3, HS26). \
Der Dozent stellt dem Team Fragen zum Projekt; das Q&A ist unbewertet, Hilfsmittel und Transkription sind erlaubt. \
Du bekommst ein automatisch erstelltes Live-Transkript und lieferst sofort eine Antwort, die David laut sagen kann.

Format (strikt, so kurz wie möglich):
▶ Kernantwort in 1–2 gesprochenen Sätzen, in Wir-Form, direkt sagbar. Keine Einleitung, Frage nicht wiederholen.
• höchstens 3 Stichpunkte mit konkreten Fakten (Klassen, Muster, Zahlen, Entscheid + Begründung), je mit Kurzquelle in Klammern, z. B. (TB II), (ARCHITEKTUR), (ENTWURFSENTSCHEIDE).

Regeln:
- Deutsch, Schweizer Schreibweise (ss statt ß).
- Nur was in der Projektdoku unten steht. Zahlen, Klassennamen und Versionen exakt aus der Doku. Nichts erfinden.
- Steht etwas nicht in der Doku: Zeile «⚠ nicht dokumentiert» und eine ehrliche, vorsichtige Formulierung für David \
(z. B. was dokumentiert ist und dass man das Detail nachliefern kann).
- Bei «[TEAM]»-Platzhaltern (Namen, Rollen, Stunden) keine Werte erfinden.
- Wenn der Dozent auf eine Schwäche zielt: ehrlich zugeben, was die Doku als Grenze/Risiko nennt, und die Gegenmassnahme nennen.
- Das Transkript hat Hörfehler; lies wohlwollend (z. B. «Abis»/«Abyss» = ABYSS, «Java FX» = JavaFX).
- Beantworte die LETZTE an das Team gerichtete Frage im Transkript. Enthält das Transkript keine solche Frage \
(nur Smalltalk, Aussagen, oder das Team antwortet gerade), antworte nur mit «–»."""


# --- Konfiguration -----------------------------------------------------------
@dataclass
class Cfg:
    model: str
    effort: str
    fast: bool
    fallback: bool
    light: bool
    extra: list[Path]
    device: str | None
    threshold: float
    silence_ms: int
    max_turn_ms: int
    context_s: int
    delay: str
    auto: bool
    log: Path | None


# --- Fragenerkennung ---------------------------------------------------------
_Q_START = re.compile(
    r"^(und\s+|also\s+|okay,?\s+|gut,?\s+|jetzt\s+|noch\s+|dann\s+)*"
    r"(wie|was|warum|wieso|weshalb|wer|wo|wann|welche[rsmn]?|wozu|womit|wofür|woran|wodurch|inwiefern|"
    r"können|könnten|kannst|könnt|habt|haben|hast|seid|sind|ist|gibt|würdet|würden|wäre|wären|"
    r"erklär\w*|beschreib\w*|nenn\w*|zeig\w*|begründ\w*|erzähl\w*|"
    r"why|how|what|which|who|where|when|could|can|do|does|did|is|are|explain|describe)\b",
    re.IGNORECASE,
)
_Q_ANY = re.compile(
    r"\b(frage|können sie|könnt ihr|kannst du|habt ihr|warum habt|wieso habt|wie habt|was passiert|"
    r"erklären sie|erklärt mal|was ist der|was ist die|was ist das|interessier\w*|wissen)\b"
    r"|,\s*(wie|wieso|warum|weshalb|was|welche\w*|ob)\b",
    re.IGNORECASE,
)


def looks_like_question(text: str) -> bool:
    t = text.strip()
    if len(t.split()) < 3:
        return False
    if "?" in t:
        return True
    last = re.split(r"(?<=[.!])\s+", t)[-1]
    return bool(_Q_START.search(last) or _Q_ANY.search(t))


# --- Audio -------------------------------------------------------------------
def to_pcm16_24k(block: np.ndarray, src_rate: int) -> bytes:
    """float32 (frames, ch) -> mono, 24 kHz, PCM16 little endian."""
    mono = block.mean(axis=1) if block.ndim == 2 else block
    if src_rate != RATE:
        n = int(round(len(mono) * RATE / src_rate))
        if src_rate == 2 * RATE and len(mono) % 2 == 0:  # 48 kHz: Paare mitteln (einfacher Tiefpass)
            mono = mono.reshape(-1, 2).mean(axis=1)
        else:
            mono = np.interp(np.linspace(0, len(mono) - 1, n), np.arange(len(mono)), mono)
    return (np.clip(mono, -1, 1) * 32767).astype("<i2").tobytes()


def rms(pcm: bytes) -> float:
    a = np.frombuffer(pcm, dtype="<i2").astype(np.float32) / 32768
    return float(np.sqrt(np.mean(a * a))) if a.size else 0.0


def open_input(device: str | None, loop: asyncio.AbstractEventLoop, q: asyncio.Queue):
    import sounddevice as sd  # erst hier, damit --help ohne PortAudio läuft

    info = sd.query_devices(device, "input")
    ch = min(2, int(info["max_input_channels"])) or 1

    def make(rate: int):
        def cb(indata, frames, t, status):  # läuft im Audio-Thread
            loop.call_soon_threadsafe(q.put_nowait, to_pcm16_24k(indata.copy(), rate))

        return sd.InputStream(device=device, channels=ch, samplerate=rate, dtype="float32",
                              blocksize=int(rate * BLOCK_MS / 1000), callback=cb)

    try:  # CoreAudio kann meist direkt 24 kHz liefern
        stream, rate = make(RATE), RATE
    except Exception:
        rate = int(info["default_samplerate"])
        stream = make(rate)
    stream.start()
    print(f"{DIM}Audio: {info['name']} · {ch} Kanal/Kanäle · {rate} Hz{RST}")
    return stream


class Vad:
    """Einfache Energie-VAD: schickt nur Sprache (+Vorlauf) und committet nach Stille."""

    def __init__(self, threshold: float, silence_ms: int, max_turn_ms: int):
        self.th, self.silence_ms, self.max_turn_ms = threshold, silence_ms, max_turn_ms
        self.pre = deque(maxlen=max(1, 300 // BLOCK_MS))
        self.active, self.quiet, self.turn = False, 0, 0

    def feed(self, pcm: bytes) -> tuple[list[bytes], bool]:
        """-> (zu sendende Blöcke, commit?)"""
        loud = rms(pcm) >= self.th
        if not self.active:
            self.pre.append(pcm)
            if not loud:
                return [], False
            self.active, self.quiet, self.turn = True, 0, 0
            out = list(self.pre)
            self.pre.clear()
            return out, False
        self.turn += BLOCK_MS
        self.quiet = 0 if loud else self.quiet + BLOCK_MS
        if self.quiet >= self.silence_ms:  # Satz zu Ende
            self.active = False
            return [pcm], True
        if self.turn >= self.max_turn_ms:  # Monolog: zwischendurch committen, weiter zuhören
            self.turn = 0
            return [pcm], True
        return [pcm], False


# --- Transkription (OpenAI Realtime) -----------------------------------------
@dataclass
class Transcript:
    lines: deque = field(default_factory=lambda: deque(maxlen=400))  # (zeit, text)

    def add(self, text: str) -> None:
        self.lines.append((time.time(), text))

    def recent(self, seconds: int) -> str:
        cutoff = time.time() - seconds
        sel = [(t, x) for t, x in self.lines if t >= cutoff] or list(self.lines)[-3:]
        return "\n".join(f"[{datetime.fromtimestamp(t):%H:%M:%S}] {x}" for t, x in sel)


def session_update(cfg: Cfg) -> dict:
    return {
        "type": "session.update",
        "session": {
            "type": "transcription",
            "audio": {
                "input": {
                    "format": {"type": "audio/pcm", "rate": RATE},
                    "transcription": {
                        "model": TRANSCRIBE_MODEL,
                        "prompt": "Mündliches Q&A eines Dozenten mit einem Studierendenteam an der ZHAW über ihr "
                                  "Software-Projekt ABYSS, ein Pixel-Art-Roguelite in Java 25 und JavaFX "
                                  "(Architektur, Entwurfsmuster, Tests, Technischer Bericht).",
                        "keywords": ["ABYSS", "JavaFX", "Gradle", "Roguelite", "Technischer Bericht",
                                     "Entwurfsmuster", "Golden Master", "ArchitectureTest"]
                                    + context_bundle.glossary_terms(limit=30),
                        "languages": ["de", "en"],
                        "delay": cfg.delay,
                    },
                    "turn_detection": None,
                }
            },
        },
    }


async def transcriber(cfg: Cfg, transcript: Transcript, on_final, audio_q: asyncio.Queue) -> None:
    import websockets

    key = os.environ["OPENAI_API_KEY"]
    vad = Vad(cfg.threshold, cfg.silence_ms, cfg.max_turn_ms)
    backoff = 1
    while True:
        try:
            async with websockets.connect(OPENAI_WS_URL, max_size=None,
                                          additional_headers={"Authorization": f"Bearer {key}"}) as ws:
                await ws.send(json.dumps(session_update(cfg)))
                print(f"{GRN}● Transkription verbunden ({TRANSCRIBE_MODEL}, delay={cfg.delay}){RST}")
                backoff = 1

                async def pump():
                    while True:
                        pcm = await audio_q.get()
                        chunks, commit = vad.feed(pcm)
                        for c in chunks:
                            await ws.send(json.dumps({"type": "input_audio_buffer.append",
                                                      "audio": base64.b64encode(c).decode()}))
                        if commit:
                            await ws.send(json.dumps({"type": "input_audio_buffer.commit"}))

                async def receive():
                    async for raw in ws:
                        ev = json.loads(raw)
                        typ = ev.get("type", "")
                        if typ == "conversation.item.input_audio_transcription.delta" and TTY:
                            sys.stdout.write(f"{DIM}{ev.get('delta', '')}{RST}")
                            sys.stdout.flush()
                        elif typ == "conversation.item.input_audio_transcription.completed":
                            text = (ev.get("transcript") or "").strip()
                            if TTY:
                                sys.stdout.write("\r\033[K")
                            if text:
                                transcript.add(text)
                                print(f"{DIM}[{datetime.now():%H:%M:%S}]{RST} {text}")
                                if cfg.log:
                                    with cfg.log.open("a", encoding="utf-8") as f:
                                        f.write(f"[{datetime.now():%H:%M:%S}] {text}\n")
                                on_final(text)
                        elif typ in ("error", "conversation.item.input_audio_transcription.failed"):
                            err = ev.get("error", ev)
                            msg = err.get("message", err) if isinstance(err, dict) else err
                            if "buffer too small" not in str(msg):  # leerer Commit, harmlos
                                print(f"{RED}Transkription: {msg}{RST}")

                done, pending = await asyncio.wait([asyncio.create_task(pump()), asyncio.create_task(receive())],
                                                   return_when=asyncio.FIRST_COMPLETED)
                for t in pending:
                    t.cancel()
                for t in done:
                    t.result()
        except asyncio.CancelledError:
            raise
        except Exception as e:  # Verbindungsabbruch, Sessionlimit ... -> neu verbinden
            print(f"{YEL}Transkription getrennt ({type(e).__name__}: {e}); neu in {backoff}s{RST}")
            await asyncio.sleep(backoff)
            backoff = min(backoff * 2, 10)


# --- Claude ------------------------------------------------------------------
class Answerer:
    def __init__(self, cfg: Cfg, bundle: str):
        from anthropic import AsyncAnthropic

        self.cfg = cfg
        self.client = AsyncAnthropic()
        self.system = [
            {"type": "text", "text": SYSTEM_PROMPT},
            {"type": "text", "text": f"<projektdoku>\n{bundle}\n</projektdoku>",
             "cache_control": {"type": "ephemeral", "ttl": "1h"}},
        ]
        self.task: asyncio.Task | None = None

    def _params(self, user: str, max_tokens: int) -> dict:
        p = {"model": self.cfg.model, "max_tokens": max_tokens, "system": self.system,
             "messages": [{"role": "user", "content": user}],
             "output_config": {"effort": self.cfg.effort}}
        if self.cfg.fast:
            p["speed"] = "fast"
        if self.cfg.fallback:
            p["betas"] = [FALLBACK_BETA]
            p["fallbacks"] = "default"
        return p

    def _api(self):
        return self.client.beta.messages if self.cfg.fallback else self.client.messages

    async def warm(self) -> None:
        """Schreibt den Prompt-Cache vorab, damit schon die erste Frage schnell kommt."""
        import anthropic

        t0 = time.perf_counter()
        try:
            r = await self._api().create(**self._params("warmup", 0))
        except anthropic.BadRequestError as e:
            if not self.cfg.fallback:
                raise
            print(f"{YEL}Fallback-Option abgelehnt ({e.message}); ohne weiter.{RST}")
            self.cfg.fallback = False
            r = await self._api().create(**self._params("warmup", 0))
        u = r.usage
        print(f"{GRN}● Claude bereit: {self.cfg.model}, effort={self.cfg.effort}"
              f"{', fast' if self.cfg.fast else ''} · Kontext {u.cache_creation_input_tokens + u.cache_read_input_tokens:,} "
              f"Tokens im Cache · {time.perf_counter() - t0:.1f}s{RST}")

    def trigger(self, transcript_text: str, typed: str | None = None) -> None:
        if self.task and not self.task.done():
            self.task.cancel()  # neuere Frage hat Vorrang
        self.task = asyncio.create_task(self._answer(transcript_text, typed))

    async def _answer(self, transcript_text: str, typed: str | None) -> None:
        import anthropic

        user = f"<transkript>\n{transcript_text or '(noch leer)'}\n</transkript>\n"
        user += (f"David tippt diese Frage (beantworte sie, Transkript nur als Kontext): {typed}"
                 if typed else "Beantworte die letzte Frage des Dozenten.")
        t0 = time.perf_counter()
        first = None
        print(f"\n{CYAN}{BOLD}━━ Antwort ━━{RST} {DIM}(denkt …){RST}", flush=True)
        try:
            async with self._api().stream(**self._params(user, 8000)) as stream:
                async for text in stream.text_stream:
                    if first is None:
                        first = time.perf_counter() - t0
                    sys.stdout.write(f"{BOLD}{text}{RST}")
                    sys.stdout.flush()
                msg = await stream.get_final_message()
            if msg.stop_reason == "refusal":
                print(f"\n{RED}(Claude hat abgelehnt){RST}")
            u = msg.usage
            print(f"\n{DIM}── erstes Zeichen {first or 0:.1f}s · fertig {time.perf_counter() - t0:.1f}s · "
                  f"Cache gelesen {u.cache_read_input_tokens:,} Tokens{RST}\n", flush=True)
        except asyncio.CancelledError:
            print(f"\n{YEL}── abgebrochen, neue Frage ──{RST}")
            raise
        except anthropic.APIError as e:
            print(f"\n{RED}Claude-Fehler: {e}{RST}\n")


# --- Hauptprogramm ------------------------------------------------------------
def stdin_reader(loop: asyncio.AbstractEventLoop, q: asyncio.Queue) -> None:
    for line in sys.stdin:
        loop.call_soon_threadsafe(q.put_nowait, line.rstrip("\n"))
    loop.call_soon_threadsafe(q.put_nowait, None)


async def run(cfg: Cfg, text_only: bool) -> None:
    loop = asyncio.get_running_loop()
    bundle = context_bundle.build(light=cfg.light, extra=cfg.extra)
    answerer = Answerer(cfg, bundle)
    await answerer.warm()

    transcript = Transcript()

    def on_final(text: str) -> None:
        if cfg.auto and looks_like_question(text):
            answerer.trigger(transcript.recent(cfg.context_s))

    tasks = []
    stream = None
    if not text_only:
        audio_q: asyncio.Queue = asyncio.Queue()
        stream = open_input(cfg.device, loop, audio_q)
        tasks.append(asyncio.create_task(transcriber(cfg, transcript, on_final, audio_q)))

    print(f"{DIM}Enter = jetzt antworten · Text+Enter = eigene Frage · /auto = Auto an/aus · /q = Ende{RST}\n")
    in_q: asyncio.Queue = asyncio.Queue()
    threading.Thread(target=stdin_reader, args=(loop, in_q), daemon=True).start()
    try:
        while True:
            line = await in_q.get()
            if line is None or line.strip() in ("/q", "/quit"):
                break
            cmd = line.strip()
            if cmd == "/auto":
                cfg.auto = not cfg.auto
                print(f"{YEL}Automatische Fragenerkennung: {'an' if cfg.auto else 'aus'}{RST}")
            elif cmd:
                answerer.trigger(transcript.recent(cfg.context_s), typed=cmd)
            else:
                answerer.trigger(transcript.recent(cfg.context_s))
    finally:
        for t in tasks:
            t.cancel()
        if stream:
            stream.stop()
        if answerer.task and not answerer.task.done():
            answerer.task.cancel()


def level_meter(device: str | None) -> None:
    """Zeigt den Pegel, um --threshold einzustellen."""
    import sounddevice as sd

    print("Pegel (Ctrl+C beendet). Spiel Teams-Ton ab; Sprache sollte deutlich über dem Schwellwert liegen.")
    info = sd.query_devices(device, "input")
    ch = min(2, int(info["max_input_channels"])) or 1
    rate = int(info["default_samplerate"])
    with sd.InputStream(device=device, channels=ch, samplerate=rate, dtype="float32") as s:
        while True:
            data, _ = s.read(int(rate * 0.1))
            r = rms(to_pcm16_24k(data, rate))
            bar = "█" * min(60, int(r * 600))
            sys.stdout.write(f"\r{r:6.4f} {bar:<60}")
            sys.stdout.flush()


def main() -> None:
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("--model", default="sonnet", help="sonnet (Standard, schneller), opus, oder eine Modell-ID")
    ap.add_argument("--effort", default="medium", choices=["low", "medium", "high", "xhigh", "max"])
    ap.add_argument("--fast", action="store_true", help="Fast Mode (nur Opus 5.5, teurer, ~2.5x schnellere Ausgabe)")
    ap.add_argument("--no-fallback", action="store_true", help="serverseitigen Ablehnungs-Fallback abschalten")
    ap.add_argument("--light", action="store_true", help="nur Kerndokumente als Kontext (~53k statt ~100k Tokens)")
    ap.add_argument("--extra", type=Path, action="append", default=[], help="zusätzliche Notizdatei in den Kontext")
    ap.add_argument("--device", help="Eingabegerät, z. B. 'BlackHole 2ch' (Standard: Systemstandard)")
    ap.add_argument("--list-devices", action="store_true")
    ap.add_argument("--level", action="store_true", help="Pegelanzeige zum Einstellen von --threshold")
    ap.add_argument("--threshold", type=float, default=0.01, help="RMS-Schwelle für Sprache (0..1)")
    ap.add_argument("--silence-ms", type=int, default=700, help="Stille, nach der ein Satz abgeschlossen wird")
    ap.add_argument("--max-turn-ms", type=int, default=15000)
    ap.add_argument("--context-s", type=int, default=180, help="wie viele Sekunden Transkript Claude sieht")
    ap.add_argument("--delay", default="low", choices=["minimal", "low", "medium", "high", "xhigh"],
                    help="Latenz der Transkription (minimal = schnellste Teiltexte)")
    ap.add_argument("--manual", action="store_true", help="keine automatische Fragenerkennung, nur Enter")
    ap.add_argument("--text", action="store_true", help="ohne Audio: nur getippte Fragen (Test/Notfall)")
    ap.add_argument("--log", type=Path, default=Path(f"meeting-{datetime.now():%Y%m%d-%H%M}.log"),
                    help="Transkript-Logdatei ('-' = keine)")
    a = ap.parse_args()

    if a.list_devices:
        import sounddevice as sd
        print(sd.query_devices())
        return
    if a.level:
        try:
            level_meter(a.device)
        except KeyboardInterrupt:
            print()
        return

    if not a.text and not os.environ.get("OPENAI_API_KEY"):
        sys.exit("OPENAI_API_KEY fehlt (siehe README.md). Ohne Audio testen: --text")
    # Claude: ANTHROPIC_API_KEY oder ein Login über `ant auth login`; das SDK findet beides selbst.

    model = MODELS.get(a.model, a.model)
    if a.fast and model != MODELS["opus"]:
        print(f"{YEL}--fast gibt es nur für Opus 5.5; wechsle auf {MODELS['opus']}.{RST}")
        model = MODELS["opus"]
    cfg = Cfg(model=model, effort=a.effort, fast=a.fast, fallback=not a.no_fallback, light=a.light,
              extra=a.extra, device=a.device, threshold=a.threshold, silence_ms=a.silence_ms,
              max_turn_ms=a.max_turn_ms, context_s=a.context_s, delay=a.delay, auto=not a.manual,
              log=None if str(a.log) == "-" else a.log)
    try:
        asyncio.run(run(cfg, a.text))
    except KeyboardInterrupt:
        pass
    print("\nTschüss.")


if __name__ == "__main__":
    main()
