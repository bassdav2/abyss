#!/usr/bin/env python3
"""Zeichnet die Risikomatrix (Diagramm 15) aus der Risikoliste unten.

Aufruf:
  python3 tools/risikomatrix.py [ZIELORDNER]
      Schreibt 15-risikomatrix.svg und, über rsvg-convert, 15-risikomatrix.png.
      Vorgabe für den Zielordner ist docs/diagrams.

Die Matrix ist das einzige Diagramm ohne PlantUML-Quelle: Ihre Quelle ist die Liste RISKS in diesem
Skript. Die übrigen Diagramme rendert tools/render_diagrams.py aus ihren .puml-Dateien.
"""
from pathlib import Path
import subprocess
import sys

ROOT = Path(__file__).resolve().parents[1]
OUT = Path(sys.argv[1]) if len(sys.argv) > 1 else ROOT / 'docs/diagrams'

# Risikoliste R1–R8 (Stand Iteration 2): (Nr., Kurztext, Eintrittswahrscheinlichkeit, Schadenspotenzial)
# mit 0 = niedrig, 1 = mittel, 2 = hoch. Quelle der Einschätzung: docs/PROJEKTMANAGEMENT.md#risikoliste.
RISKS = [
    ('R1', 'Team versteht KI-Prototyp nicht', 2, 2),
    ('R2', 'Umfang wächst zu stark', 1, 2),
    ('R3', 'Steuerung überzeugt nicht', 1, 1),
    ('R4', 'KI-Einsatz nicht akzeptiert', 0, 2),
    ('R5', 'Darstellung zu langsam', 0, 1),
    ('R6', 'Probleme unter Windows/Linux', 1, 1),
    ('R7', 'Ausfall im Team', 1, 1),
    ('R8', 'Spielstände beschädigt', 0, 1),
    ('R9', 'Technische Qualität ungenügend', 1, 2),
    ('R10', 'Refactoring bricht das Spiel', 0, 1),
]


def risk_matrix():
    """Zeichnet die Risikomatrix Eintrittswahrscheinlichkeit × Schadenspotenzial als SVG (druckgross beschriftet)."""
    W, H = 1040, 520
    x0, y0, cell_w, cell_h = 150, 72, 160, 118
    levels = ['niedrig', 'mittel', 'hoch']
    fills = ['#DCEFD9', '#EEF3D2', '#FBEFD2', '#F7D9B8', '#F2C2B6']
    out = [f'<svg xmlns="http://www.w3.org/2000/svg" width="{W}" height="{H}" viewBox="0 0 {W} {H}" '
           'font-family="Arial, Helvetica, sans-serif">',
           f'<rect width="{W}" height="{H}" fill="#FFFFFF"/>',
           f'<text x="{W / 2}" y="38" font-size="24" font-weight="bold" fill="#102B35" text-anchor="middle">'
           'Risikomatrix ABYSS (Stand Iteration 3)</text>']
    for row in range(3):
        for col in range(3):
            impact = 2 - row
            x, y = x0 + col * cell_w, y0 + row * cell_h
            out.append(f'<rect x="{x}" y="{y}" width="{cell_w}" height="{cell_h}" '
                       f'fill="{fills[col + impact]}" stroke="#FFFFFF" stroke-width="3"/>')
    for i, name in enumerate(levels):
        out.append(f'<text x="{x0 + i * cell_w + cell_w / 2}" y="{y0 + 3 * cell_h + 28}" font-size="20" '
                   f'fill="#355863" text-anchor="middle">{name}</text>')
        out.append(f'<text x="{x0 - 12}" y="{y0 + (2 - i) * cell_h + cell_h / 2 + 7}" font-size="20" '
                   f'fill="#355863" text-anchor="end">{name}</text>')
    out.append(f'<text x="{x0 + 1.5 * cell_w}" y="{y0 + 3 * cell_h + 62}" font-size="21" font-weight="bold" '
               f'fill="#102B35" text-anchor="middle">Eintrittswahrscheinlichkeit</text>')
    out.append(f'<text transform="translate(30 {y0 + 1.5 * cell_h}) rotate(-90)" font-size="21" '
               f'font-weight="bold" fill="#102B35" text-anchor="middle">Schadenspotenzial</text>')
    cells = {}
    for nr, _, p, i in RISKS:
        cells.setdefault((p, i), []).append(nr)
    for (p, i), nrs in cells.items():
        cx, cy = x0 + p * cell_w + cell_w / 2, y0 + (2 - i) * cell_h + cell_h / 2
        for k, nr in enumerate(nrs):
            dx = (k - (len(nrs) - 1) / 2) * 50
            out.append(f'<circle cx="{cx + dx}" cy="{cy}" r="23" fill="#355863"/>')
            out.append(f'<text x="{cx + dx}" y="{cy + 6}" font-size="17" font-weight="bold" fill="#FFFFFF" '
                       f'text-anchor="middle">{nr}</text>')
    lx = x0 + 3 * cell_w + 36
    for k, (nr, text, _, _) in enumerate(RISKS):
        y = y0 + 14 + k * 40
        out.append(f'<circle cx="{lx + 17}" cy="{y}" r="17" fill="#355863"/>')
        out.append(f'<text x="{lx + 17}" y="{y + 5}" font-size="14" font-weight="bold" fill="#FFFFFF" '
                   f'text-anchor="middle">{nr}</text>')
        out.append(f'<text x="{lx + 44}" y="{y + 7}" font-size="20" fill="#102B35">{text}</text>')
    out.append('</svg>')
    svg = OUT / '15-risikomatrix.svg'
    svg.write_text('\n'.join(out) + '\n')
    subprocess.run(['rsvg-convert', '-z', '2', '-o', str(svg.with_suffix('.png')), str(svg)], check=True)


if __name__ == '__main__':
    OUT.mkdir(parents=True, exist_ok=True)
    risk_matrix()
    print('RISIKOMATRIX_READY', OUT / '15-risikomatrix.svg')
