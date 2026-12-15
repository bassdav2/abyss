# Meeting-Assistent fürs Q&A

Hört im Teams-Meeting mit, transkribiert live mit OpenAI **gpt-live-transcribe** und lässt Claude
(Standard **Sonnet 5.5, effort medium**) jede erkannte Frage sofort aus der Projektdoku beantworten.
Die Antwort streamt ins Terminal: zuerst ein Satz, den du direkt sagen kannst, dann höchstens drei Fakten mit Quelle.

```
Teams-Ton ─► BlackHole ─► VAD (lokal) ─► gpt-live-transcribe ─► Fragenerkennung ─► Claude (Doku im Prompt-Cache) ─► Terminal
```

## Einmalig einrichten (macOS)

1. **Python-Pakete**
   ```bash
   brew install portaudio            # falls sounddevice PortAudio nicht findet
   python3 -m venv .venv-meeting && source .venv-meeting/bin/activate
   pip install -r tools/meeting_assist/requirements.txt
   ```
2. **Virtuelles Audiogerät BlackHole**
   ```bash
   brew install blackhole-2ch        # danach einmal ab- und anmelden oder neu starten
   ```
3. **Multi-Output-Gerät**, damit du selbst weiter hörst:
   Programme → Dienstprogramme → **Audio-MIDI-Setup** → unten links «+» → **Multi-Output-Gerät erstellen** →
   deine Kopfhörer/Lautsprecher **und** «BlackHole 2ch» anhaken. Die Kopfhörer als «Hauptgerät» wählen,
   bei BlackHole «Drift-Korrektur» anhaken.
4. **Teams**: Einstellungen → Geräte → **Lautsprecher = Multi-Output-Gerät**. Mikrofon bleibt dein normales.
   (Alternativ macOS-Ton-Ausgabe auf das Multi-Output-Gerät stellen. Die Lautstärketasten gehen dann nicht,
   Lautstärke in Teams regeln.)
5. **API-Schlüssel** nur als Umgebungsvariablen, nie ins Repo:
   ```bash
   export OPENAI_API_KEY=sk-...
   ant auth login        # oder: export ANTHROPIC_API_KEY=sk-ant-...
   ```

## Vor dem Meeting testen (5 Minuten)

```bash
python3 tools/meeting_assist/meeting_assist.py --list-devices          # Name von BlackHole prüfen
python3 tools/meeting_assist/meeting_assist.py --device "BlackHole 2ch" --level
```
Ein YouTube-Video über das Multi-Output-Gerät laufen lassen: Sprache sollte klar über **0.01** liegen,
Stille darunter. Sonst `--threshold` anpassen (z. B. `0.005` bei leisem Ton).

Nur Claude und den Kontext testen, ohne Audio:
```bash
python3 tools/meeting_assist/meeting_assist.py --text
> Warum habt ihr eine Schichtenarchitektur gewählt?
```

## Im Meeting

```bash
python3 tools/meeting_assist/meeting_assist.py --device "BlackHole 2ch"
```

| Eingabe | Wirkung |
|---|---|
| (nichts) | Erkannte Fragen werden automatisch beantwortet |
| **Enter** | Sofort Antwort auf die letzten 3 Minuten Transkript (wenn die Erkennung eine Frage verpasst) |
| Text + Enter | Eigene Frage tippen, mit Transkript als Kontext |
| `/auto` | Automatik an/aus |
| `/q` | Beenden |

Kommt eine neue Frage, während noch geantwortet wird, wird die alte Antwort abgebrochen und die neue beginnt.
Das Transkript landet in `meeting-JJJJMMTT-HHMM.log` (per `.gitignore` ausgeschlossen, `--log -` schaltet es ab).

## Schneller oder genauer

| Option | Wirkung |
|---|---|
| `--model sonnet` (Standard) | Claude Sonnet 5.5: schnell, für Doku-Fragen genau genug |
| `--model opus` | Claude Opus 5.5: gründlicher, etwas langsamer |
| `--fast` | Opus 5.5 im Fast Mode: bis ~2.5× schnellere Ausgabe, doppelter Preis |
| `--effort low` | Weniger Nachdenken, erstes Wort früher. `medium` ist Standard |
| `--light` | Nur Kerndokumente (~53k statt ~100k Tokens Kontext) |
| `--delay minimal` | Transkription noch früher, dafür etwas ungenauer (Standard `low`) |
| `--silence-ms 500` | Satzende früher erkennen (Standard 700 ms). Zu kurz zerhackt Fragen |
| `--extra notizen.md` | Eigene Notizen (z. B. Rollen, Stunden) zusätzlich in den Kontext |
| `--manual` | Keine Automatik, nur Enter |

Die Doku wird beim Start als **Prompt-Cache** (1 Stunde) vorgeladen. Ab der ersten Frage liest Claude den Kontext
aus dem Cache. Nach jeder Antwort zeigt das Tool «erstes Zeichen» und «fertig» in Sekunden an.

## Was im Kontext steckt

`context_bundle.py` baut beim Start aus dem aktuellen Repo: Technischer Bericht II und I, ARCHITEKTUR,
ENTWURFSENTSCHEIDE, ANFORDERUNGEN, GLOSSAR, Sprechtexte, README, dazu (ohne `--light`) Analyse, Teststrategie,
Konzept, Projektskizze, Projektmanagement, KI-Einsatz, PlantUML-Diagramme und eine generierte Klassenübersicht
aller Pakete. Prüfen: `python3 tools/meeting_assist/context_bundle.py --out /tmp/bundle.md`.

## Grenzen

- System-Audio enthält alle Teilnehmenden ausser dir (Dozent **und** Teamkollegen). Die Erkennung reagiert auf
  Fragen; Claude antwortet mit «–», wenn das Transkript keine Frage ans Team enthält.
- Die Fragenerkennung ist eine einfache Regel (Fragezeichen, Fragewörter, «können Sie», «erklärt mal» …).
  Verpasst sie etwas: Enter drücken.
- Steht etwas nicht in der Doku, markiert Claude es mit «⚠ nicht dokumentiert», statt zu raten. `[TEAM]`-Angaben
  kennt das Tool nur über `--extra`.
- Kosten grob: Transkription ~0.017 $/Min. gesendeter Sprache, Claude beim Start einmalig ~0.40 $ für den Cache (Sonnet, volle Doku), danach ~1–2 Cent pro Frage.
