# Dokumentation ABYSS · Wegweiser

Stand 05.10.2026, Spielversion 1.7 (Showdown). Die Dokumentation folgt den Abgaben im Modul **PM3 Software-Projekt 3 (HS26)**: Projektskizze (M1), Technischer Bericht I zur Lösungsarchitektur (M2) und Technischer Bericht II zum Prototyp (M3), dazu die Präsentationen und die KI-Dokumentation. Die Originalunterlagen aus Moodle (Aufträge, Vorlagen, Folien der Dozierenden) liegen aus urheberrechtlichen Gründen **nicht** im Repository. Die Berichte nennen nur, welche Vorgabe sie umsetzen.

Stellen mit `[TEAM]` ergänzt oder bestätigt das Projektteam: Namen, Rollen, Stunden, eigene Begründungen. Die finalen Abgaben entstehen in der SoE-Vorlage. Die Markdown-Fassungen hier liefern den Inhalt dafür.

## Abgaben nach Meilenstein

| Meilenstein | Termin (HS26) | Dokument | Präsentation |
|---|---|---|---|
| **M1 Projektskizze** | Abgabe Di 29.09.2026, 12:00 | **[ABYSS_Projektskizze_M1.pdf](m1-projektskizze/ABYSS_Projektskizze_M1.pdf)** im SoE-Layout, [Word-Fassung](m1-projektskizze/ABYSS_Projektskizze_M1.docx) auf Basis der SoE-Vorlage, [Lesefassung](m1-projektskizze/PROJEKTSKIZZE.md); erzeugt mit `tools/create_projektskizze.py` | [ABYSS_M1_Projektskizze.pdf](praesentationen/ABYSS_M1_Projektskizze.pdf) + [Sprechtext](praesentationen/ABYSS_M1_Projektskizze_Sprechtext.md) |
| **M2 Lösungsarchitektur** | SW9, ab 09.11.2026 | [m2-loesungsarchitektur/TECHNISCHER_BERICHT_I.md](m2-loesungsarchitektur/TECHNISCHER_BERICHT_I.md): Use Cases, Domänenmodell, Architektur, Design, fünf Systemoperationen mit Interaktionsdiagrammen | [ABYSS_Aufbau_und_Architektur.pdf](praesentationen/ABYSS_Aufbau_und_Architektur.pdf) (Folien 1–9) |
| **M3 Prototyp** | SW13, ab 07.12.2026 | [m3-prototyp/TECHNISCHER_BERICHT_II.md](m3-prototyp/TECHNISCHER_BERICHT_II.md): englisches Abstract, Analyse, Design, Implementation, Resultate, Anhang | [ABYSS_Aufbau_und_Architektur.pdf](praesentationen/ABYSS_Aufbau_und_Architektur.pdf) (Folien 10–17) + [Sprechtext](praesentationen/ABYSS_Aufbau_und_Architektur_Sprechtext.md) |
| **KI-Einsatz** | jede Abgabe | [KI_EINSATZ.md](KI_EINSATZ.md): Tabelle nach PM3-Vorgabe (KI, Ziel, Aufwand, Verwendung, Art) | – |

## Aufbau des Systems (Fachdokumente)

| Dokument | Inhalt |
|---|---|
| [ANFORDERUNGEN.md](ANFORDERUNGEN.md) | Use Cases UC-01 bis UC-03 mit Rang und Abhängigkeiten, UC-01 fully dressed, Arbeitspakete, funktionale (F-xx) und nicht-funktionale Anforderungen nach FURPS+ (Q-xx) |
| [ARCHITEKTUR.md](ARCHITEKTUR.md) | Schichten und ihre Regeln (`ArchitectureTest`), Aufbau je Bereich mit Musterrollen, Architekturentscheidungen ADR-01 bis ADR-18 |
| [ENTWURFSENTSCHEIDE.md](ENTWURFSENTSCHEIDE.md) | Entwurfsentscheide der Überarbeitung für den dritten Meilenstein: Ausgangslage, Muster, Begründung, verworfene Alternative, Fundstelle; Nachweis der Verhaltensgleichheit |
| [ARCHITEKTUR_ANALYSE.md](ARCHITEKTUR_ANALYSE.md) | Gemessene Code-Qualität (Kohäsion, Kopplung, Kapselung, Schichten), Schwachstellen S1–S7, Refactoring-Plan pro Paket |
| [ENTWURF_BELOHNUNG.md](ENTWURF_BELOHNUNG.md) | Begriffe und Verantwortlichkeiten von Belohnung, Angebot, Handel und Station; Varianten, gewählter Entwurf mit Composite, Entscheid zur Raumwelt |
| [TESTSTRATEGIE.md](TESTSTRATEGIE.md) | Teststufen, JUnit-Tests, Golden-Master-Netz und Prüfwerkzeug `tools/pruefen.py`, UI-Prüfung, Render-Dauertest, Balance-Testspieler |
| [GLOSSAR.md](GLOSSAR.md) | Fachbegriffe (Tauchgang, Bergung, Raumzustand, Resonanz …) |
| [INHALTE.md](INHALTE.md) | Generierter Katalog aller Inhalte: Gegner, Module, Räume, Zustände, Logbuch |
| [PROJEKTMANAGEMENT.md](PROJEKTMANAGEMENT.md) | Iterationen, Planung, offene Punkte |
| [ASSET_PIPELINE.md](ASSET_PIPELINE.md) · [CREDITS.md](CREDITS.md) | Wie Grafik und Klang entstehen, Herkunft und Lizenzen |
| [MORGEN.md](MORGEN.md) | Spielerischer Überblick über Version 1.1 für David |
| [WORK_PLAN.md](WORK_PLAN.md) | Arbeitsjournal der Entwicklungsläufe |

## UML-Diagramme

Quellen als PlantUML (`.puml`), gerendert als SVG und PNG. Die `.puml`-Dateien unter `docs/diagrams` sind die Quellen; ein Diagramm nach einer Änderung neu erzeugen: `python3 tools/render_diagrams.py docs/diagrams/<Name>.puml` (ruft `plantuml` auf, schreibt SVG und PNG neben die Quelle und löscht nichts). Die Risikomatrix hat keine `.puml`-Quelle; sie entsteht mit `python3 tools/risikomatrix.py` aus der Risikoliste im Skript.

| Nr. | Diagramm | Verwendet in |
|---|---|---|
| 01 | [Use-Case-Übersicht](diagrams/01-use-cases.svg) | M1, M2 |
| 02 | [Domänenmodell](diagrams/02-domain.svg) | M2 |
| 03 | [Logische Architektur](diagrams/03-architecture.svg) | M2, M3 |
| 04 | [Design-Klassendiagramm](diagrams/04-design-classes.svg) | M2 |
| 05 | [Systemsequenzdiagramm UC-01](diagrams/05-ssd-progress.svg) | M2 |
| 06 | [Sequenz: Tauchgang starten](diagrams/06-start-sequence.svg) | M2 |
| 07 | [Sequenz: Kampfschritt](diagrams/07-combat-sequence.svg) | M2 |
| 08 | [Sequenz: Beute wählen](diagrams/08-reward-sequence.svg) | M2 |
| 09 | [Sequenz: Raumwechsel und Sicherung](diagrams/09-room-sequence.svg) | M2 |
| 10 | [Sequenz: Fortsetzen](diagrams/10-resume-sequence.svg) | M2 |
| 11 | [Zustandsmaschine Gegner](diagrams/11-enemy-state.svg) | M3 |
| 12 | [Bildschirmnavigation](diagrams/12-navigation.svg) | M2, M3 |
| 13 | [Render-Pipeline](diagrams/13-render-pipeline.svg) | M3 |
| 14 | [Arbeitspakete: Rang und Abhängigkeiten](diagrams/14-arbeitspakete.svg) | M2, Reviews |
| 15 | [Risikomatrix](diagrams/15-risikomatrix.svg) | M2, Reviews |

## Präsentationen

Alle Foliensätze und Sprechtexte: [praesentationen/README.md](praesentationen/README.md). Die aktuellen PDFs erzeugt `python3 tools/create_slides.py` aus echten Spielszenen, Bildschirmfotos und den UML-Diagrammen. Frühere Präsentationen (Konzeptdemo, SWEN1-Abgabe, Konzept v2) liegen unter [praesentationen/archiv](praesentationen/archiv).

## Nachweise und Qualitätssicherung

- [qa/test-summary.json](qa/test-summary.json): JUnit, Format, Javadoc, Balance je Klasse
- [qa/render-soak.json](qa/render-soak.json): 60-Sekunden-Dauertest, 30 733 Bilder, Ø 1,9 ms pro Bild
- [qa/ui-smoke.txt](qa/ui-smoke.txt): 37 Schritte durch alle Bildschirme im echten JavaFX-Fenster
- [qa/screens](qa/screens): Bildschirmfotos aller Menüs und Spielsituationen
- [qa/endgame](qa/endgame): Endgame-Bildproben (Schwarm mit über 1100 Gegnern, Bedrohungen, Bossmuster, Prismenkaiserin)

## Planung und Geschichte

| Dokument | Stand |
|---|---|
| [planung/2026-09-18_Ideenpool.md](planung/2026-09-18_Ideenpool.md) | ursprüngliche Ideensammlung |
| [planung/2026-09-21_Toolchain-Setup.md](planung/2026-09-21_Toolchain-Setup.md) | lokale Werkzeuge (JDK 25, JavaFX, PlantUML, Git LFS) |
| [planung/2026-09-21_Produktionsplan.md](planung/2026-09-21_Produktionsplan.md) | Produktionsplan bis 1.0 |
| [KONZEPT.md](KONZEPT.md) · [CONCEPT-PROMPTS.md](CONCEPT-PROMPTS.md) | Konzept v2 (Roguelite im langen Boot) und Bildprompts |
| [EXPANSION.md](EXPANSION.md) · [ART_PROMPTS.md](ART_PROMPTS.md) | Ausbau 0.2 mit ImageGen-Hintergründen (inzwischen ersetzt) |
| [DEMO.md](DEMO.md) | Gameplay-Video aus dem echten Renderer |
