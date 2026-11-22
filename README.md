# ABYSS · Vom Heck bis zur Brücke

Ein Pixel-Art-Roguelite in Java/JavaFX: Du beginnst im Heck eines riesigen U-Boots und kämpfst dich durch vier Sektionen und 24 Räume bis zur Brücke nach vorn – und danach immer tiefer, gegen Schwärme aus bis zu 1600 gleichzeitigen Gegnern. Mit Laufstegen, Kombos, Ausweichen, acht Fähigkeiten, stapelbaren Upgrades und Evolutionen, Level-Ups, fünf Taucherklassen, vier Bossen, der Prismenkaiserin und dauerhaften Talenten.

**Version 1.7 vom 05.10.2026 (Showdown: neuer Bosskampf gegen den Lotsen mit eigenem Thema, klare Begriffe im ganzen Spiel; baut auf 1.6 Bordorchester, 1.5 Klare Sicht und dem Endgame-Update 1.4 auf).** Weiterentwicklung des Prototyps 0.2 (22.09.2026) mit Claude Code (Modell Claude Opus 5.5). Das Spiel wird weiter ausgebaut. Code, Grafiken, Klänge und Dokumentation sind KI-gestützt entstanden; Details in `docs/KI_EINSATZ.md`. Menschliche Spieltests, Teamreview und fachliche Abnahme stehen noch aus.

## Sofort spielen

Aus dem Quellcode: `./gradlew run` (JDK 25) oder auf dem Mac `run.command` doppelklicken. Eine eigenständige Mac-App (Java enthalten, Apple Silicon) baut `python3 tools/package_mac.py` nach `dist/Abyss.app`; das fertige Paket ist nicht im Repository.

Erster Versuch: **Neuer Tauchgang → Die Mechanikerin → Tauchen.** Der erste Raum zeigt die Steuerung.

## Steuerung

| Aktion | Taste |
|---|---|
| Bewegen | A / D oder Pfeiltasten |
| Springen (halten = höher) | Leertaste, W oder Pfeil hoch |
| Durch Laufsteg fallen | S + Leertaste |
| Angreifen (halten = Kombination) | J oder linke Maustaste; Mausrichtung zielt |
| Ausweichen (auch in der Luft) | Shift oder L |
| Fähigkeit | K oder rechte Maustaste |
| Beute, Händlerin, Werkstatt, Schrein, Tür | E |
| Medkit (+35 Leben) | Q |
| Ausrüstung / Bootskarte | I oder Tab / M |
| Pause · Vollbild · Bildschirmfoto | Esc · F11 · F12 |

Rote Markierungen kündigen Angriffe an. Bosse tragen Panzerung; in ihrer Erholung ist der Kern offen („KERN OFFEN · JETZT ANGREIFEN“). Der Lotse trägt Deckung: Weich seinen Mustern aus und schlag in seinen Pausen zu („PAUSE · JETZT ZUSCHLAGEN“).

## Inhalt

**Neu in 1.7 – Showdown:**
- **Der Lotse als echter Bosskampf.** Bisher fiel er nach 8–27 Sekunden, Ausweichen war unnötig. Jetzt:
  - **Deckung:** Er blockt fast alles. Nur in den Pausen nach seinen Mustern dringt ein Teil des Schadens durch, auch bei Monster-Builds. Der Kampf dauert so etwa eine Minute.
  - **Phasen-Sperre:** Keine Bossphase lässt sich überspringen, das gilt für alle Bosse. Beim Phasenwechsel verschwindet der Lotse und lässt eine Ankerkette los.
  - **Blinzeln:** Wer ihm im Nahkampf zu nahe kommt, dem teleportiert er weg.
  - **Fünf neue Ausweichmuster:**
    - **Taktfeuer:** Lanzen im Rhythmus, tief zum Springen, hoch zum Unten-Bleiben.
    - **Ankerkette:** Eine Säulenwelle von der Decke; zwischen zwei Säulen stehen oder hindurchdashen.
    - **Zielstrahlen**
    - **Enterangriff:** Er erscheint hinter dir.
    - **Sonarringe** mit einer Lücke
- **Neues Thema „Letzte Order“:** Chiptune mit 126 BPM, eigene Melodie, mit Phase für Phase mehr Stimmen. Im Geist klassischer Endgegner-Themen, aber eigene Noten.
- **Klare Sprache:** Das Spiel spricht jetzt wie ein Spiel:
  - Leben statt Integrität
  - XP und Level-Up statt Überladung
  - Medkit statt Reparaturset, Beute statt Bergung, Kerne statt Datenkerne
  - Upgrades und Fähigkeiten statt passiver und aktiver Module
  - Evolution und Synergie statt Entfesselung und Resonanz
  - Durchlauf statt Zyklus, Schwierigkeit statt Druckstufe
  - Schrein statt Kapelle, Tür statt Schott
  - Talente, Freischalten und Erfolge statt Laufbahn, Archiv und Logbuch
  - „Krit“ statt „Kritik“

  Die Zuordnung steht in [docs/GLOSSAR.md](docs/GLOSSAR.md).

**Neu in 1.6 – Bordorchester:** ABYSS hat einen eigenen Soundtrack. Er liegt nicht als Audiodatei bei, sondern ein im Spiel geschriebener Synthesizer mit Sequenzer erzeugt ihn beim Spielen aus Partituren im Java-Code (Java Sound, keine Samples, keine neue Bibliothek).
- **Zehn Stücke:**
  - Titel „Abyss“.
  - Je eins pro Sektion: „Rost im Heck“, „Turbinenherz“, „Glasgarten“, „Kommandobrücke“.
  - „Wächter“ für die Sektorwächter und „Prismenkaiserin“ für den Endkampf.
  - „Abgrund“ (Drum and Bass) für die Eskalation.
  - „Atempause“ für Versorgung, Händlerin, Werkstatt und Kapelle.
  - „Auftauchen“ für den Sieg.
- **Ein Leitmotiv:** Das frühere Titelthema zieht sich durch alle Stücke, jeweils in Tonart und Stil der Sektion: industriell im Heck, Säurebass im Maschinendeck, gläsern im Forschungsdeck, als Marsch im Kommandodeck, als Hymne bei der Kaiserin, in Dur beim Sieg.
- **Adaptiv:** Die Musik baut sich mit dem Kampf auf, in dieser Reihenfolge:
  1. Grundierung
  2. Bass und Becken
  3. Schlagzeug
  4. Melodie
  5. volle Wucht bei grossen Schwärmen

  Nach dem Sichern eines Raums wird sie ruhig. Wächter treiben die Musik Phase für Phase, die rasende Kaiserin beschleunigt sie. Schichten setzen nur auf Taktgrenzen ein, Stücke wechseln mit Überblendung.
- **Unterwasserfilter:**
  - In Pause, Karte und Ausrüstung klingt die Musik gedämpft, beim Levelaufstieg leicht.
  - Bei wenig Integrität wird sie dumpf.
  - Nach einer Niederlage bleibt nur die Grundierung.
- **Aufgeräumt:** Die alten Musikschleifen (24 MB WAV) sind entfernt. Der Synthesizer braucht etwa 2–4 % eines Prozessorkerns.
- `./gradlew musicRender` nimmt alle Stücke als WAV auf, das Demo-Video bekommt die adaptive Tonspur.
- **Behoben: Ton weg und Ruckeln ab dem zweiten Durchlauf.**
  - JavaFX spielt höchstens 16 Klänge gleichzeitig und stellt alle weiteren in eine unbegrenzte Warteschlange. Diese durchsucht es bei jedem neuen Klang im Spiel-Thread.
  - Im Endgame entstehen tausende Ereignisse pro Sekunde. Die Klänge kamen immer später oder gar nicht, und das Spiel ruckelte immer stärker.
  - Jetzt mischt das Bordaudio auch alle Klänge selbst: 24 Stimmen, höchstens drei Kopien je Klang, Überlast wird verworfen statt gestaut. Ein Klang kostet den Spiel-Thread etwa 3 µs.
  - Treffer-Pausen haben jetzt ein Budget: Sie froren das Spiel im Endgame bis zu 19 % der Zeit ein, inzwischen höchstens etwa 4 %. Kurze Kämpfe behalten ihre Wucht.
  - Fällt das Ausgabegerät weg, etwa weil Kopfhörer gezogen werden, öffnet das Bordaudio es neu.

**Neu in 1.5 – Klare Sicht:** HUD und alle Menüs liegen jetzt auf einer eigenen Oberflächenebene in 960 × 540, doppelt so fein wie die Pixelwelt (480 × 270). Die Welt bleibt grobe Pixel-Art, Fliesstext nutzt die Pixelschrift einfach, Überschriften und wichtige Zahlen doppelt. So passt doppelt so viel auf jeden Bildschirm.
- Das HUD ist neu geordnet. Lebenswerte stehen oben links, Raum, Zyklus, Eskalation und Ressourcen oben rechts. Oben in der Mitte fasst eine Statuszeile Welle, Schwarm und Bedrohung zusammen. Die Modulleiste zeigt Entfesselungen zuerst; Schadenszahlen und Meldungen sind kleiner und überlagern sich nicht mehr.
- Alle Bildschirme haben mehr Platz:
  - Levelkarten zeigen die Wirkung gross und den Weg zur Entfesselung.
  - Die Ausrüstung zeigt 15 Werte, ein Raster für 60 Module und den Fortschritt zur nächsten Entfesselung.
  - Die Laufbahn hat ausgeschriebene Reiter und Knoten mit Wirkung.
  - Die Routenkarten haben grosse Kamerabilder, Archiv und Logbuch passen ohne Gedränge, und die Pause zeigt einen Überblick über den Tauchgang.
- Meldungen aus dem Tauchgang verschwinden beim Wechsel ins Menü und ragen nicht mehr hinein.

**Neu in 1.4 – Entfesselt (Endgame):**
- **Eskalation ab Raum 20:** Ab dem 20. Raum eskaliert jeder weitere Raum, über alle Zyklen hinweg. Schwärme wachsen quadratisch (im dritten Zyklus mehrere tausend Gegner pro Raum, bis zu 1600 gleichzeitig), Kampfräume werden bis zu drei Bildschirme breiter und bekommen ein Oberdeck, es gibt bis zu vier Wellen und mehr Elitegegner. Die Besatzungen aller Decks mischen sich, und das Licht kippt ins Violette des Abgrunds.
- **Acht Schwarmangriffe:** Neu sind Säurespucker (Säure im Bogen), Zündmilbe (sprengt sich; wer sie vorher erwischt, sprengt ihre Nachbarn), Prismaqualle (Ringe aus Prismageschossen), Speerfisch (zielt sichtbar und schiesst quer durch den Raum) und Panzerkrabbe (Schale fängt Treffer von vorn ab). Zusammen mit Rostmilbe, Glimmfisch und Nanodrohne greift der Endgame-Schwarm auf acht Arten an. Dazu kommen Brutnester: Fällt ein Nest, stirbt seine Brut.
- **Bedrohungen als Build-Prüfung:** Kampfräume können eine Bedrohung tragen, im ersten Zyklus ab dem Maschinendeck selten, im Endgame fast immer. Es gibt sieben: Panzerschwarm (nur Kritik, Brand und Explosionen wirken voll), Flutwelle, Kolosse, Luftschlag, Brutnester, Sperrfeuer und Regeneration. Die Routenwahl zeigt, ob dein Build bereit ist. Wer bestanden hat, bekommt eine seltene Bergung und einen Datenkern.
- **Entfesselungen:** Ist ein Modul ausgereizt und sein Partner installiert, liegt beim nächsten Levelaufstieg die Entfesselung obenauf. Es gibt elf:
  - Klingensturm, Gewitterkern, Supernova, Klingenorkan
  - Raketenschwarm, Todesblick, Bollwerk, Höllenglut
  - Nullpunkt, Blutsauger, Phasensturm
- **Grenzbrecher und Überkritik:** Grenzbrecher heben die Höchststufe aller Standard- und Seltenmodule. Kritische Chance über 100 % wird zu Überkritik mit bis zu drei Stufen.
- **Bosse mit Lernkurve:** Jeder Wächter hat neue Muster mit einer erlernbaren Lösung:
  - Schottmeister: Finte, Ankerwurf mit Stampfer, Schottfall mit einer Lücke
  - Reaktorkern: Kernspirale, Gitterstrahlen, Kernschmelze, die nur der aufgesparte Notschalter stoppt
  - Brutmutter: Eier, die man zerschlagen muss, Tintenwolke, Sog
  - Lotse: Torpedos, die ihn selbst betäuben, wenn man sie in ihn lenkt, Kreuzfeuer auf zwei Höhen, Schachbrett-Sperrfeuer, Enterkommando

  Ab dem zweiten Zyklus sind die Bosse entfesselt: Nietenringe, Prismenspiralen, Leuchtsporen, Fischzüge.
- **Die Prismenkaiserin:** Ab dem zweiten Zyklus wartet sie auf der Brücke, ein Bullet-Hell-Kampf aus Licht. Sie setzt Prismenbolzen ein, die in der Luft hängen und dann zuschnellen, dazu Lanzenreihen mit Lücke, Lanzenregen, den Ewigen Regenbogen, Lichtstürze und den Sonnentanz aus drehenden Strahlen. Nach jedem Muster sinkt sie erschöpft herab und ist verwundbar. Bei jedem Phasenwechsel entrückt sie und lässt einen Sternenbruch los. Wer zu lange braucht, erlebt sie rasend.
- Abschüsse über 500 pro Tauchgang zählen in der Laufbahn mit abnehmendem Ertrag, damit ein einziger Endgame-Lauf nicht alle Bäume füllt.

**Neu in 1.3 – Laufbahn:** Jeder Tauchgang gibt dauerhafte Laufbahn-Erfahrung (Abschüsse, Tiefe, Wächter, Sieg; mehr in späteren Zyklen und auf höherer Druckstufe). Ränge gibt es für die Laufbahn und für jede Klasse; jeder Rang bringt einen Punkt und beim Laufbahnrang drei Datenkerne. Die Punkte fliessen in acht Skill-Bäume auf der neuen Seite **Laufbahn**: Tiefenbaum (immer offen), Arsenal (nach fünf Knoten im Tiefenbaum), Abgrund (nach dem ersten Sieg) und fünf Klassenbäume, die nur mit ihrer Klasse wirken. Die Endknoten dreier Klassenbäume schalten neue Waffen frei, die es nur über die Laufbahn gibt: Tiefenbohrer, Plasmawerfer und Tiefseesense. Abschüsse mit einer Waffe steigern ihre Meisterschaft bis Stufe 10 (+4 % Schaden je Stufe, Kritik ab Stufe 5 und 10).

**Neu in 1.2 – Schwarm-Update:** Wellen sind nicht mehr auf sechs Gegner begrenzt. Aus Lüftungen und Schotts strömen Rostmilben, Glimmfische und Nanodrohnen in Pulks nach: im ersten Raum eine Handvoll, im Endgame mehrere hundert gleichzeitig. Jeder Abschuss lässt einen Energiesplitter fallen; eine volle Überladung bringt einen Levelaufstieg mit drei Karten, die Zeit steht dabei still. Module stapeln bis zu achtfach und multiplikativ, dazu kommen Horden-Werkzeuge (Klingenwelle, Kreiselmesser, Teslafeld, Mehrfachlader, Druckwellenkern, Blutrausch, Druckkammer), mehrfach springende Kettenblitze und Kettenreaktionen, die durch ganze Schwärme laufen. Werkstattstufen gehen bis 8, und der unbegrenzt stapelbare Überladungskern hält ausgereizte Builds am Wachsen. Im Archiv wächst der Tiefenbaum (Schaden, Tempo, Fläche, Überladung, Magnet, Kritik, zusätzliche Karte). Gegner werden mit jeder Raumtiefe und jedem Zyklus exponentiell stärker.

- **Vier Sektionen, 24 Raumpositionen:** Hecksektion (Rost, Amber), Maschinendeck (Turbinen, Grün), Forschungsdeck (Labore, Violett), Kommandodeck (Blau). 33 Abteilungen (Raumthemen) wie Kombüse, Kesselraum, Datenarchiv, Kryolabor oder Waffenkammer, Routenwahl mit Vorschau, Räume bis zu 1,75 Bildschirme breit mit Laufstegen.
- **Raumarten:** Patrouille, Elite (drei Wellen und Elitegegner), Versorgung, Schwarzmarkt, Schrein (Handel mit Fluch), Werkstatt (heilen, Waffenstufen), Boss, Brücke.
- **Raumzustände:** Stromausfall (nur Stirnlampe, mehr Schrott), Alarmstufe Rot (mehr Gegner, seltene Beute), Druckleck (Wasser, Dampf, zusätzliche Kisten), Hüllenbruch (40 Sekunden überleben, Wasser steigt), Schlagseite (das Boot krängt, alles rutscht, Trümmer fallen) – in der Routenwahl angekündigt.
- **Raumtechnik:** Förderbänder, Dampfdüsen, Turbinenwind, Hydraulikpressen, Lasergitter und Notschalter (Torpedo, Dampfventil, Kältekammer, Überlast). Bossarenen haben feste Anlagen: Wer einen Boss unter die Presse oder durch den Laser lockt, legt seinen Kern frei.
- **Schmugglerdrohnen:** fliehen mit Beute und entkommen nach 15 Sekunden.
- **Zwölf Gegnerarten und die Schmugglerdrohne:** Schrottläufer, Wachdrohne, Schottwächter, Kugelbombe, Schweissroboter, Geschützturm, Minenleger, Leuchtqualle, Tiefseeaal, Schildträger, Sicherheitsautomat, Suchlichtsonde – plus fünf Elite-Eigenschaften. Dazu acht Schwarmarten, Brutnester und Bruteier.
- **Fünf Bosse mit je drei Phasen:** Der Schottmeister, Der Reaktorkern, Die Brutmutter, Der Lotse und ab dem zweiten Durchlauf Die Prismenkaiserin.
- **Fünf Klassen:** Mechanikerin, Harpunier, Schweisserin, Koloss, Funkerin – mit eigenen Werten, Eigenheiten und Accessoires.
- **Sieben Waffen** (Rohrzange, Bergungsmesser, Schweisslanze, Ankerhammer, Harpunenwerfer, Tesla-Handschuh, Enterhaken) mit Kombinationen, Luftangriffen und Waffenstufen.
- **Acht Fähigkeiten:** Schildimpuls, Lichtbogen, Druckschild, Minitorpedo, Sonarpuls, Kryogranate, Wartungsdrohne, Überlastung.
- **51 Upgrades** in vier Seltenheiten (46 als Beute, 3 verfluchte aus Schreinen, dazu Überladungskern und Grenzbrecher) und **11 Evolutionen**; Zustände Brand, Kälte, Frost, Markierung, Schock.
- **Neun Synergien:** Upgrade-Paare mit Zusatzbonus (z. B. Zündkerze + Übertakter = Feuersturm); Beutekarten zeigen an, wenn ein Angebot eine Synergie vervollständigt.
- **Meta-Progression:** Kerne schalten Klassen, Waffen, Fähigkeiten, legendäre Baupläne, Anzugverstärkungen und Aussehen frei. Sammlung aller entdeckten Upgrades, 32 Erfolge, die einmalig Kerne bringen, Talente mit Rängen für Konto und Klassen. Tagestauchgang mit gemeinsamem Seed. Nach einem Sieg: nächster Durchlauf oder höhere Schwierigkeit (bis 5).
- **Aussehen:** 8 Anzugfarben, 4 Helmformen, 6 Visierfarben, 4 Metalltöne.
- **Grafik:** eigene Software-Pixel-Pipeline (480 × 270) mit gestufter Lichtkarte, Stirnlampe, Bloom, Partikeln, Explosionen, Trefferpausen, Zeitlupe, Parallaxe-Meer und optionalem Röhrenfilter. Alle Grafiken werden prozedural in Java gemalt. Auftakt vor dem ersten Tauchgang, Siegesszene mit auftauchendem Boot, Schott-Animation beim Raumwechsel, kippendes Bild bei Schlagseite.
- **Bordsystem-Oberfläche:** Alle Menüs, Beutekarten, Händler, Routenwahl (mit Kamerabildern der nächsten Räume), Freischalten und Optionen werden im selben Pixelbild gezeichnet wie das Spiel – als Schottplatten, Terminals und Hologramme, bedienbar mit Maus oder Tastatur.
- **Audio:** 29 selbst synthetisierte Klänge (keine Fremd-Samples), gemischt im eigenen Effektmischer, und der Bordsynthesizer, der elf Stücke zur Laufzeit spielt: Sägezahn-, Rechteck- und FM-Stimmen mit Filtern, synthetisches Schlagzeug, Hall und Echo, alles in Java.

## Dokumentation (PM3)

Der Einstieg ist **[docs/README.md](docs/README.md)**. Die Dokumentation ist nach den PM3-Abgaben gegliedert:

| Abgabe | Dokument | Präsentation |
|---|---|---|
| M1 Projektskizze | [PROJEKTSKIZZE.md](docs/m1-projektskizze/PROJEKTSKIZZE.md) | [PDF](docs/praesentationen/ABYSS_M1_Projektskizze.pdf) · [Sprechtext](docs/praesentationen/ABYSS_M1_Projektskizze_Sprechtext.md) |
| M2 Lösungsarchitektur | [TECHNISCHER_BERICHT_I.md](docs/m2-loesungsarchitektur/TECHNISCHER_BERICHT_I.md) | [Aufbau und Architektur (PDF)](docs/praesentationen/ABYSS_Aufbau_und_Architektur.pdf) |
| M3 Prototyp | [TECHNISCHER_BERICHT_II.md](docs/m3-prototyp/TECHNISCHER_BERICHT_II.md) | [Sprechtext](docs/praesentationen/ABYSS_Aufbau_und_Architektur_Sprechtext.md) |
| KI-Einsatz | [KI_EINSATZ.md](docs/KI_EINSATZ.md) | – |

Fachdokumente: [Anforderungen](docs/ANFORDERUNGEN.md), [Architektur](docs/ARCHITEKTUR.md), [Entwurfsentscheide](docs/ENTWURFSENTSCHEIDE.md), [Teststrategie](docs/TESTSTRATEGIE.md), [Glossar](docs/GLOSSAR.md), 13 [UML-Diagramme](docs/diagrams). Die Originalunterlagen aus Moodle sind aus urheberrechtlichen Gründen nicht enthalten.

![Logische Architektur](docs/diagrams/03-architecture.svg)

## Quellcode starten und prüfen

Voraussetzung: **JDK 25**; beim ersten Build lädt Gradle JavaFX 26.0.2.

```sh
./gradlew run                     # Spiel
./gradlew test checkJavaFormat javadoc
python3 tools/pruefen.py schnell  # Tests, Format, Golden Master (Umbauprüfung)
./gradlew uiSmoke                 # JavaFX-Komponentenprüfung aller Bildschirme
./gradlew renderSoak --args='--seconds=60'
./gradlew swarmBench              # Zeichenzeit bei hunderten Gegnern (Druckstufe 5)
./gradlew balance --args='30'     # Testspieler: Siegquote je Klasse
./gradlew artSheet                # Pixelgrafiken als Übersichtsbögen nach build/art
./gradlew sceneShot               # echte Spielszenen ohne Fenster nach build/scenes
./gradlew musicRender             # Soundtrack als WAV-Dateien nach build/music
./gradlew renderDemo              # Gameplay-Video (benötigt ffmpeg)
python3 tools/package_mac.py      # dist/Abyss.app
plantuml -charset UTF-8 -tsvg docs/diagrams/*.puml   # UML neu rendern (ebenso -tpng)
python3 tools/create_slides.py    # Präsentationen nach docs/praesentationen
```

Auf Davids Mac vorher `source /Users/davidbass/abyss-tools/env.sh`.

## Orientierung

| Pfad | Inhalt |
|---|---|
| `src/main/java/ch/zhaw/abyss/domain` | Spielregeln ohne JavaFX und Dateien: `GameRun`, `Combat`, `Body`/`Actor` (Bewegung), `Boss`, `Machinery`, Gegnerstrategien, `RoomGenerator` |
| `application` | Anwendungsfälle (`GameService` als Controller), Profil, Freischaltungen, Speichervertrag `GameRepository` |
| `infrastructure` | Versioniertes Dateiformat, Audio; `infrastructure/music`: Bordsynthesizer, Partituren, Musikregie |
| `ui` · `ui/gui` | JavaFX-Fenster, Bildschirme, Eingabe · Bordsystem-GUI im Pixelbild (Immediate Mode) |
| `ui/pixel` · `ui/art` · `ui/render` | Software-Framebuffer · prozedurale Pixel-Art · Welt- und HUD-Renderer |
| `src/test` · `src/qa` | JUnit-Tests · Testspieler, Balance, UI-Prüfung, Render-Probelauf, Demo |
| `docs` | PM3-Berichte M1–M3, Präsentationen, Anforderungen, Architektur, Tests, KI-Einsatz, UML (`docs/diagrams`) |

JavaFX ist die einzige Produktionsbibliothek. JUnit und google-java-format sind Test- bzw. Build-Werkzeuge. Quellen und Lizenzen: `docs/CREDITS.md`.

## Speicherstände

macOS: `~/Library/Application Support/Abyss`. Gesichert werden der **Raumeingang** (Format 3) und das Profil. Stände der Versionen 0.1/0.2 werden übernommen; die Originale bleiben vor dem ersten Überschreiben als `.bak` erhalten.
