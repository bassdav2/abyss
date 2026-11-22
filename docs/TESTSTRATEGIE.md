# Teststrategie und Prüfnachweise · Version 1.7

Stand 04.10.2026, geprüft auf Apple Silicon macOS mit JDK 25 und JavaFX 26.0.2. Automatisierte Tests, Bot-Läufe und Bildschirmfotos ersetzen keine menschlichen Usability-, Spielgefühl- oder Hörtests.

## Ebenen

1. **Unit-Tests der Domäne** (`src/test/.../domain`, ohne JavaFX und Dateien):
   - `GameRunTest` – Phasen, gesperrtes Schott, Wellen mit Verstärkungsansage, Checkpoint-Rundreise, Ablehnung manipulierter Stände, Niederlage, Schrittgrenze, Sieg und Folgezyklus, Ereignisse, Beute.
   - `MovementTest` – Wände, gehaltene vs. kurze Sprünge, Landung auf Laufstegen, Durchfallen und Durchspringen, Luftsprung nur mit Druckluftdüse, Ausweichen mit Unverwundbarkeit und Abklingzeit, Kühlkreislauf, Gegner fallen durch Stege.
   - `CombatTest` – Treffer nur vorn und einmal pro Schlag, Kombination und Reset, Maus-Zielrichtung, Servo und Panzerung exakt, Stufengrenzen, Notfallkapsel, Barriere, Brand und Kälte, Frost-Immunität der Bosse, Vorwarnung vor jedem Angriff, Schildträger-Frontblock, Bosspanzerung, Bossphasen, Harpunen-Zielhilfe, Sprengkisten, alle acht aktiven Module, alle 16 Gegnerarten (inklusive Bosse) eine Minute ohne Fehler.
   - `RewardTest` – Bergung einmalig und ohne Duplikate, Messingkompass, legendäre Wächterbergung, Schwarzmarkt-Preise, Werkstatt-Reparatur und Waffenstufe, Versorgung, genau ein Kapellenhandel, Gläserner Rumpf, Reparatursets, seltene Bergung in Alarmräumen, Resonanzen (Werte laut Beschreibung, genau eine Meldung, keine erneute Meldung nach dem Fortsetzen).
   - `RoomGeneratorTest` – 600 Seeds deterministisch und strukturell gültig, Wächter und Werkstätten an festen Positionen, Druckstufe vergrössert Wellen, ungültige Räume, begehbare Laufstege, Raumzustände nur in Kampfräumen ab Raum 3 und mit ihren Regeln (Schrott, zusätzliche Gegner, Lecks und Kisten).
   - `MachineryTest` – Förderband schiebt Figur und Gegner, Dampfdüse schleudert und lädt nach, Presse warnt und trifft einmal pro Takt, Laser trifft einmal pro Aktivierung und lässt sich abschalten, alle vier Notschalter-Effekte samt Abklingzeit, Anlagen durchschlagen Bosspanzerung und legen den Kern frei, Schlagseite schiebt und lässt Trümmer fallen, gefährliche Anlagen ruhen nach dem Sichern, gültige Platzierung über 200 Seeds inklusive Bossarenen.
   - `RoomEventTest` – Hüllenbruch mit Nachschub, Countdown, Wasserstand, Abdichten und seltener Bergung; Schmugglerdrohne flieht, greift nie an, entkommt nach 15 Sekunden oder bringt beim Abschuss einen Datenkern.
   - `EndgameTest` (neu in 1.4): Eskalation ab Raum 20 über alle Zyklen, wachsender Schwarmfaktor, breitere Endgame-Räume mit tausenden Schwarmgegnern, Kapazität bis über 900 lebende Gegner am Ende des zweiten Zyklus, alle acht Schwarmangriffe im Endgame, Bedrohungen erst ab dem Maschinendeck und im Endgame meist vorhanden, Zusammensetzung von Luftschlag, Brutnestern und Kolossen, Panzer- und Schalenregeln, Nest mit Brut, Zündmilbe, Speerfisch-Warnlinie, Prismaquallen-Ring, Grenze feindlicher Geschosse, Prüfungsbelohnung, Bereitschaftsanzeige.
   - `BossMechanicsTest` (neu in 1.4): Anker mit Heranziehen und Stampfer, Schottfall mit genau einer Lücke, Kernschmelze mit Notschalter und ohne, Bruteier schlüpfen oder werden zerschlagen, Tinte und Sog, Torpedos betäuben den Lotsen, Kreuzfeuer von beiden Wänden auf zwei Höhen, Prismenkaiserin erst ab Zyklus 2, Lanzenreihen mit Lücke am Boden, drehender Sonnentanz, Entrückung, schnellende Prismenbolzen, Raserei, entfesselte Muster.
   - `EvolutionTest` (neu in 1.4): elf eindeutige Rezepte, Entfesselung obenauf und einmalig, nicht ohne Rezept erhältlich, Gewitterkern trifft weit häufiger, Grenzbrecher hebt Grenzen und übersteht das Fortsetzen, Grenzbrecher-Angebot, Überkritik-Stufen und Schaden, Bollwerk.
2. **Systemnahe Kampagnensimulation** (`CampaignSimulationTest`): Der Testspieler (`qa/CampaignPilot`) spielt mit regulären Eingaben vollständige Tauchgänge: je Klasse acht Seeds; kein Raum darf hängen bleiben, mindestens drei Siege je Klasse. Zusätzlich je Klasse ein Lauf auf Druckstufe 5.
3. **Integration Anwendung/Persistenz**: `GameServiceTest` (Speicher im Arbeitsspeicher: Sieg einmal verbucht, Kerne, Druckstufe, Kompendium, Logbuch einmalig mit Kernen, Tagestauchgang-Seed, Folgezyklus nach Neustart, Freischaltungen, Voraussetzungen, Garderobe, Niederlage, Speicherfehler) und `FileGameRepositoryTest` (echtes Dateiformat in temporären Verzeichnissen: Rundreise inklusive Logbuch, unbekannte Version, beschädigte Werte, Sicherungskopien, Migration von Format 2).
4. **Pixel-Pipeline ohne Fenster**: `FrameTest` (Alpha, Clipping, Anker und Spiegelung, gestuftes Licht, Schrift) und `RenderSmokeTest` (vollständiger Durchlauf durch alle vier Sektionen, jedes achte Bild gezeichnet, Titel- und Kartenansicht).
5. **Eingabe**: `InputControllerTest` (Flanken statt Tastenwiederholung, gehaltener Sprung, Abtauchen, Maus-Zielrichtung, Aufräumen bei Menüwechsel).
6. **JavaFX-Komponentenprüfung** (`./gradlew uiSmoke`): echtes Fenster mit temporärem Speicherort; öffnet Titel, Vorbereitung, Garderobe, Archiv (Taucher, Baupläne, Kompendium, Logbuch, Resonanzen), Optionen, Steuerung, startet einen Tauchgang mit Auftakt, sichert den Raum, zeigt Bergung, Ausrüstung, Karte, Pause, Route, Schwarzmarkt, Boss, Werkstatt, eine Routenwahl mit Raumzustand, erobert die Brücke (Siegesszene, Auswertung) und zeigt eine Niederlage; lädt Audioclips. 37 Prüfungen. Mit `--args="--capture=Verzeichnis"` entsteht zu jedem Schritt ein Bildschirmfoto (`docs/qa/screens`).
7. **Bordsynthesizer** (`MusicEngineTest`, `MusicCueTest`): Notenschrift und Akkordsymbole, Bar-Prüfung jeder Melodie, Stimmführung, alle zehn Partituren vollständig, keine Reibungen langer Melodietöne mit der Harmonie, sauberer Pegel unter Vollaussteuerung, deterministische Aufnahme, Schichten nach Intensität, Unterwasserfilter, Überblendung, Rechenzeit; alle Klangdateien bekannt und lesbar, Klangflut ohne Stau (höchstens 24 Stimmen, 3 je Klang, Überlast verworfen), Klänge auch bei stummer Musik, endlose Atmosphäre; Musikregie für Titel, Sektion, Schwarmgrösse, gesicherten Raum, Wächterphasen, Kaiserin in Raserei, Eskalation, Dämpfung und Niederlage. `./gradlew musicRender` misst Spitzenpegel, RMS und Echtzeitfaktor (`docs/qa/music-report.json`).
8. **Render-Probelauf** (`./gradlew renderSoak`): Testspieler spielt fortlaufend, jedes Bild wird vollständig gezeichnet; misst Zeichenkosten und Fehler (`docs/qa/render-soak.json`).
8. **Balancebericht** (`./gradlew balance --args=30`): Siegquote, Tiefe und Bot-Spielzeit je Klasse über viele Seeds. Diente zum Finden von Hängern (Gegner auf hohen Stegen, Harpunen gegen Flieger) und zum Abgleich der Klassen.
9. **Visuelle Prüfung**: `artSheet` (alle Figuren, Gegner, Bosse), `sceneShot` (echte Szenen ohne Fenster), `endgameShots` (Endgame-Schwärme, Bedrohungen, Bossmuster und Prismenkaiserin aus vorbereiteten Raumeingängen), UI-Bildschirmfotos. Gefundene Fehler wurden behoben: überblendete Bosse, zu dunkle Räume, abgeschnittene Texte, fehlende Pfeil-Glyphen, überlappende Banner.

10. **Golden-Master-Netz** (seit der Überarbeitung des Entwurfs für den dritten Meilenstein): hält das Verhalten bitgenau fest, damit Umbauten es nachweislich nicht ändern. Die Sollwerte liegen in `src/test/resources/golden/` als Textdateien mit einer Zeile je Raum oder Einheit und 64-Bit-Hashes, ohne Klassennamen; Klassen dürfen also umbenannt und verschoben werden. `portable/` gilt auf jeder Plattform (Raumpläne, Tabellen, Partituren, Spielstände), das Verzeichnis mit dem Fingerabdruck der Mathematikbibliothek nur auf der Referenzplattform (Simulation, Bilder, Ton). Die Tests stehen in `src/test/java/ch/zhaw/abyss/golden/` (zum Beispiel `CampaignGoldenTest`, `EnemyGoldenTest`, `BossGoldenTest`, `WorldFrameGoldenTest`, `MusicGoldenTest`, `SaveGoldenTest`, `TablesGoldenTest`), der Harness in `src/qa/java/ch/zhaw/abyss/qa/golden/`: `Replay` spielt Tauchgänge, `StateDigest` liest ihren Zustand, `Hash64` und `GoldenFile` bilden und vergleichen die Zeilen. Der Ausgangsstand trägt den Tag `golden-base`. Ein roter Test nennt die Solldatei und die erste abweichende Zeile; Sollwerte werden nur auf unverändertem Produktionscode neu aufgezeichnet. Anleitung: `src/test/resources/golden/README.md`.

## Prüfwerkzeug für den Umbau

`tools/pruefen.py` bündelt die Prüfungen, die jeder Umbauschritt bestehen muss (nur Python-Standardbibliothek, Aufruf aus der Projektwurzel):

| Befehl | Prüft | Ergebnis |
|---|---|---|
| `python3 tools/pruefen.py schnell` | `test`, `checkJavaFormat` und `goldenMaster` mit `-Pgolden.required`, ohne `clean`, ohne Javadoc und ohne den Zeittest des Synthesizers; Protokoll in `build/pruefen-schnell.log` | `ERGEBNIS: GRUEN` oder `ROT` |
| `python3 tools/pruefen.py voll` | `clean test checkJavaFormat javadoc goldenMaster` mit `-Pgolden.required`; Protokoll in `build/pruefen-voll.log` | `ERGEBNIS: GRUEN` oder `ROT` |
| `python3 tools/pruefen.py bytecode` | Übersetzt den letzten Commit und den Arbeitsbaum und vergleicht jede Methode Anweisung für Anweisung; neu dürfen nur Übersetzungszeit-Konstanten und reine Konstantenhalter sein. `--name` erlaubt umbenannte private Mitglieder, `--alle` nimmt `src/qa` und `src/test` dazu | `ERGEBNIS: GLEICH` oder `ABWEICHUNG` |
| `python3 tools/pruefen.py masse [Pfad …]` | Dateien über 300 und Methoden über 40 Zeilen | Liste |

Während der Überarbeitung lief vor jedem Commit `schnell` und musste `GRUEN` melden; Schritte, die nur Konstanten benannten oder Javadoc ergänzten, mussten zusätzlich im Bytecode-Vergleich `GLEICH` sein. Warum diese zwei Prüfungen zusammen die Verhaltensgleichheit belegen, steht in [ENTWURFSENTSCHEIDE.md](ENTWURFSENTSCHEIDE.md#e-11--nachweis-der-verhaltensgleichheit).

## Werkzeuge für Kennzahlen und Dokumentation

Zwei weitere Werkzeuge unter `tools/` prüfen nicht das Verhalten, sondern Umfang und Dokumentation (nur Python-Standardbibliothek):

| Befehl | Leistet | Ergebnis |
|---|---|---|
| `python3 tools/kennzahlen.py [Wurzel]` | Misst den Produktionscode unter `src/main/java`: Dateien und Zeilen, Dateien über 300 und 500 Zeilen, Methoden über 40 und 80 Zeilen, längste Methode, Zahlen im Klartext gesamt und je Paket, benannte Konstanten. Zählt heuristisch ohne Java-Parser; der Kopfkommentar nennt, was als Methode und was als Zahl im Klartext gilt. Mit einer Wurzel als Argument misst es einen anderen Arbeitsbaum, etwa den Stand vor der Überarbeitung | Tabelle, mit `--json` maschinenlesbar |
| `python3 tools/doku_pruefen.py` | Hält die Entwurfsdokumente und die Diagrammquellen 03 bis 12 gegen den Code: Jeder Klassenname in Code-Schreibweise und jeder Typ in einem Diagramm muss unter `src/main`, `src/test` oder `src/qa` existieren, jeder relative Verweis und jeder genannte Pfad auf eine vorhandene Datei zeigen | Fundstellen mit Datei und Zeile, `ERGEBNIS: SAUBER` oder `FUNDE (n)` |

Die Diagramme selbst erzeugt `python3 tools/render_diagrams.py <Datei.puml>` aus ihren Quellen unter `docs/diagrams`.

## Ergebnisse dieses Stands

| Prüfung | Ergebnis |
|---|---|
| JUnit | 204 Testfälle bestanden, darunter `CaptainTest` (Deckung, Phasensperre, Blinzeln, Taktfeuer, Ankerkette, Mindestdauer; neu in 1.7), `MusicEngineTest`, `MusicCueTest` und das Budget der Trefferpausen in `RenderSmokeTest` (neu in 1.6), `EndgameTest`, `BossMechanicsTest` und `EvolutionTest` (neu in 1.4), Oberflächenebene in `RenderSmokeTest` und `FrameTest` (neu in 1.5), `SwarmTest`, `CareerTest` und `CareerWeaponTest` (siehe `docs/qa/test-summary.json`) |
| Formatprüfung und Javadoc (`-Xdoclint`) | bestanden, keine Compiler-Warnungen |
| UI-Komponentenprüfung | 59/59 mit den neuen Begriffen (Bildschirmfotos neu), auf der Oberflächenebene, inklusive Start des Bordsynthesizers über das echte Ausgabegerät, Levelaufstieg, Laufbahn, Endgame-Schwarm, Routenwahl mit Bedrohung, Entfesselung und Prismenkaiserin (`docs/qa/ui-smoke.txt`, Bildschirmfotos in `docs/qa/screens`) |
| Endgame-Bildproben | 14 Bilder ohne Fenster in 1920 × 1080 mit HUD: Schwarm mit über 1100 Gegnern, vier Bedrohungen, Kernschmelze, Prismenspirale, Tintenwolke, Fischzug, Kreuzfeuer und vier Muster der Prismenkaiserin (`./gradlew endgameShots`, `docs/qa/endgame`) |
| Lotse | Testspieler-Kämpfe 58–79 s statt 8–27 s, 15/15 Siege; gegen unendlichen Schaden 65 s (Entdecker 49 s). Sechs Bildproben der Lotsenmuster in `docs/qa/endgame` (Kreuzfeuer, Taktfeuer, Ankerkette, Zielstrahlen, Enterangriff, Sonarringe) |
| Endgame-Ton und Ruckeln | Ereignisrate im dritten Durchlauf bis 7 000/s (erster Durchlauf ≈ 30/s); 30 s Endgame in Echtzeit über die echte Tonausgabe: 3 µs je Klang im Spiel-Thread, Ausgabe läuft durch. Trefferpausen froren vorher 4–19 % der Zeit ein, jetzt ≈ 4 % in allen Durchläufen. Raumwechsel nach Bosskämpfen unter 1 ms |
| Soundtrack | 11 Stücke (neu: „Letzte Order“ für den Lotsen) je 80 s ohne Ausgabegerät aufgenommen: Spitze höchstens 0,99, RMS −14 bis −17 dB, 28- bis 53-fache Echtzeit; Klangbalance und Harmonien automatisch geprüft, nicht angehört (`docs/qa/music-report.json`) |
| Render-Probelauf | 60 s, 26 528 Bilder, 0 Fehler, Mittel 2,2 ms, 95 % unter 2,5 ms (Lauf vom 9. November 2026) inklusive Oberflächenebene; einzelne Spitze 77 ms beim ersten Aufbau (`docs/qa/render-soak.json`) |
| Schwarm-Lastprobe | Testspieler über fünf Zyklen, bis 1600 Gegner gleichzeitig. Bei 600–999 Gegnern ≈ 3,6 ms Zeichnen und 0,4 ms Simulation pro Bild, bei 1000+ Gegnern ≈ 3,9 ms und 1,0 ms. Einzelne Spitzen bis knapp 200 ms bei Raumwechseln und grossen Abschusswellen (`./gradlew swarmBench --args="777 5 0"`) |
| Balance | Testspieler ohne Laufbahnboni gewinnt Zyklus 1 mit jeder Klasse (8/8 je Klasse). Zwei Endgame-Läufe: beide besiegen die Prismenkaiserin im zweiten Zyklus, einer fällt im dritten Zyklus an ihr, der andere gewinnt alle fünf Zyklen. Danach wurden Wächter ab Eskalation 40 zäher, weil sie dort in Sekunden fielen. Kein menschlicher Spieltest |
| Balancebericht, 30 Seeds je Klasse | Mechanikerin, Harpunier, Schweisserin, Funkerin je 30/30; Koloss 26/30 (nach Anhebung auf 150 Integrität und 20 % Schutz); keine Hänger |

## Testabdeckung

Gemessen mit JaCoCo über die JUnit-Tests (`./gradlew test`, Bericht in `build/reports/jacoco/test/html/index.html`). Lauf vom 13. November 2026, 210 Tests.

| Schicht | Zeilen | Zweige | Bemerkung |
|---|---|---|---|
| `domain` | 95,2 % | 85,7 % | Spielregeln ohne Fenster und Dateien |
| `application` | 92,1 % | 74,9 % | `GameService` mit Speicher im Arbeitsspeicher |
| `infrastructure` | 90,8 % | 73,8 % | Dateiformat 70,3 %, Musik 94,4 %, `AudioSystem` 0 % |
| `ui` | 58,7 % | 56,8 % | Zeichnen 81,1 %, Pixelebene 92,6 %; `GameWindow`, die Bildschirmklassen und `Gui` 0 % |
| Gesamt | 76,4 % | 69,5 % | 12 954 von 16 952 Zeilen |

Die Fenster-Klassen brauchen JavaFX und werden nur von `uiSmoke` ausgeführt; dieser Lauf zählt nicht zur gemessenen Abdeckung.

## Reproduktion

```sh
./gradlew test checkJavaFormat javadoc
./gradlew goldenMaster -Pgolden.required
python3 tools/pruefen.py schnell
./gradlew uiSmoke --args="--capture=docs/qa/screens"
./gradlew endgameShots --args="docs/qa/endgame"
./gradlew musicRender --args="build/music 80"
./gradlew renderSoak --args='--seconds=60'
./gradlew balance --args='30'
python3 tools/package_mac.py
```

## Grenzen

- Der Testspieler liest Vorwarnungen exakt aus dem Zustand und reagiert ohne Verzögerung; seine Siegquoten sind obere Schranken, seine Zeiten keine menschlichen Spieldauern.
- Einige Kampftests setzen Gegner gezielt, um Regeln isoliert zu prüfen. Vollständige Läufe mit regulären Eingaben liefert die Kampagnensimulation.
- Audio wird nur geladen, nicht angehört. Vollbild, Fokusverlust und echte Maus-/Tastatureingaben am Betriebssystem sind nicht automatisiert geprüft.
- Nur Apple-Silicon-macOS wurde ausgeführt; Windows/Linux sind nicht geprüft.
