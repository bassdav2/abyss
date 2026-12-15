"""Baut das Kontext-Bündel (Projektdoku als ein Text) für den Meeting-Assistenten.

Aufruf zum Prüfen:  python3 tools/meeting_assist/context_bundle.py [--light] [--out bundle.md]
"""

from __future__ import annotations

import argparse
import re
import subprocess
from pathlib import Path

REPO = Path(__file__).resolve().parents[2]

# Reihenfolge = Wichtigkeit. Die Berichte und die Architektur zuerst.
CORE = [
    "docs/m3-prototyp/TECHNISCHER_BERICHT_II.md",
    "docs/m2-loesungsarchitektur/TECHNISCHER_BERICHT_I.md",
    "docs/ARCHITEKTUR.md",
    "docs/ENTWURFSENTSCHEIDE.md",
    "docs/ANFORDERUNGEN.md",
    "docs/GLOSSAR.md",
    "docs/praesentationen/ABYSS_Aufbau_und_Architektur_Sprechtext.md",
    "README.md",
]
FULL_EXTRA = [
    "docs/ARCHITEKTUR_ANALYSE.md",
    "docs/TESTSTRATEGIE.md",
    "docs/KONZEPT.md",
    "docs/m1-projektskizze/PROJEKTSKIZZE.md",
    "docs/praesentationen/ABYSS_M1_Projektskizze_Sprechtext.md",
    "docs/PROJEKTMANAGEMENT.md",
    "docs/KI_EINSATZ.md",
    "docs/INHALTE.md",
    "docs/ENTWURF_BELOHNUNG.md",
    "docs/EXPANSION.md",
    "docs/DEMO.md",
    "docs/README.md",
    "CONTRIBUTING.md",
]
DIAGRAM_GLOB = "docs/diagrams/*.puml"


def _git_state() -> str:
    try:
        out = subprocess.run(
            ["git", "-C", str(REPO), "log", "-1", "--format=%h %cs %s"],
            capture_output=True, text=True, timeout=5, check=False,
        ).stdout.strip()
        return out or "unbekannt"
    except OSError:
        return "unbekannt"


def class_index(repo: Path = REPO) -> str:
    """Kompakte Liste: Paket -> Klassen, damit Fragen wie 'welche Klasse macht X' beantwortbar sind."""
    lines: list[str] = []
    for src_set in sorted((repo / "src").glob("*/java")):
        packages: dict[str, list[str]] = {}
        for f in sorted(src_set.rglob("*.java")):
            pkg = str(f.parent.relative_to(src_set)).replace("/", ".")
            packages.setdefault(pkg, []).append(f.stem)
        if not packages:
            continue
        lines.append(f"## Quellset {src_set.parent.name} ({sum(map(len, packages.values()))} Klassen)")
        for pkg, classes in packages.items():
            lines.append(f"- {pkg}: {', '.join(classes)}")
    return "\n".join(lines)


def build(light: bool = False, extra: list[Path] | None = None, repo: Path = REPO) -> str:
    files = list(CORE) if light else CORE + FULL_EXTRA
    parts = [f"Stand des Repos: {_git_state()}"]
    for rel in files:
        p = repo / rel
        if p.is_file():
            parts.append(f'<datei pfad="{rel}">\n{p.read_text(encoding="utf-8").strip()}\n</datei>')
    if not light:
        for p in sorted(repo.glob(DIAGRAM_GLOB)):
            rel = p.relative_to(repo)
            parts.append(f'<datei pfad="{rel}">\n{p.read_text(encoding="utf-8").strip()}\n</datei>')
    idx = class_index(repo)
    if idx:
        parts.append(f'<datei pfad="(generiert) Klassenübersicht">\n{idx}\n</datei>')
    for p in extra or []:
        parts.append(f'<datei pfad="{p}">\n{Path(p).read_text(encoding="utf-8").strip()}\n</datei>')
    return "\n\n".join(parts)


def glossary_terms(repo: Path = REPO, limit: int = 40) -> list[str]:
    """Fachbegriffe aus dem Glossar als Keyword-Hinweise für die Transkription."""
    p = repo / "docs/GLOSSAR.md"
    terms: list[str] = []
    if p.is_file():
        for line in p.read_text(encoding="utf-8").splitlines():
            m = re.match(r"^\|\s*([^|]+?)\s*\|", line)
            if not m or m.group(1) in ("Begriff", "---"):
                continue
            for t in re.split(r"\s*/\s*|\s*\(|\)", m.group(1)):
                t = t.replace("früher", "").strip(" ,")
                if 2 < len(t) < 40 and t not in terms:
                    terms.append(t)
    return terms[:limit]


if __name__ == "__main__":
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument("--light", action="store_true", help="nur Kerndokumente")
    ap.add_argument("--out", type=Path, help="Bündel in Datei schreiben")
    a = ap.parse_args()
    text = build(light=a.light)
    if a.out:
        a.out.write_text(text, encoding="utf-8")
    print(f"{len(text):,} Zeichen, grob {len(text) // 3.6:,.0f} Tokens")
