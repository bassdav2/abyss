#!/usr/bin/env python3
"""Rendert PlantUML-Diagramme als SVG und PNG neben ihre Quelle.

Aufruf:
  python3 tools/render_diagrams.py [DATEI.puml ...]
      Rendert die angegebenen Diagramme; ohne Angabe alle .puml-Dateien unter docs/diagrams.

Die .puml-Dateien unter docs/diagrams sind die Quellen der Diagramme. Das Skript ruft nur
`plantuml` auf, ändert keine Quelle und löscht nichts. Nach einer Änderung an einem Diagramm
genügt es, dieses eine anzugeben: Ein Lauf ohne Angabe schreibt jedes Bild neu, auch wenn sich
seine Quelle nicht geändert hat.

Voraussetzung: `plantuml` im Suchpfad. Die Risikomatrix hat keine .puml-Quelle, sie entsteht mit
tools/risikomatrix.py.
"""
from pathlib import Path
import shutil
import subprocess
import sys

ROOT = Path(__file__).resolve().parents[1]
DIAGRAMS = ROOT / 'docs' / 'diagrams'
FORMATS = ('svg', 'png')


def sources(arguments):
    """Liefert die zu rendernden .puml-Dateien: die genannten oder alle unter docs/diagrams."""
    if not arguments:
        return sorted(DIAGRAMS.glob('*.puml'))
    files = [Path(argument) for argument in arguments]
    for file in files:
        if file.suffix != '.puml' or not file.is_file():
            raise SystemExit(f'{file} ist keine vorhandene .puml-Datei')
    return files


def main(arguments):
    if arguments and arguments[0] in ('-h', '--help'):
        print(__doc__)
        return 0
    if shutil.which('plantuml') is None:
        raise SystemExit('plantuml fehlt im Suchpfad (macOS: brew install plantuml)')
    files = sources(arguments)
    for fmt in FORMATS:
        subprocess.run(['plantuml', '-charset', 'UTF-8', '-t' + fmt, *map(str, files)], check=True)
    for file in files:
        print('gerendert:', ', '.join(str(file.with_suffix('.' + fmt)) for fmt in FORMATS))
    print('DIAGRAMS_READY', len(files))
    return 0


if __name__ == '__main__':
    sys.exit(main(sys.argv[1:]))
