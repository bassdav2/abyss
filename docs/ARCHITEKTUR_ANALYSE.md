# Architektur- und Code-Analyse · Stand 13.10.2026

Anlass ist das Feedback im Iterations-Review vom 13.10.2026. Bewertet wird vor allem der technische Teil: eine saubere Schichtenarchitektur, ein korrektes Domänenmodell und Code, der Abstraktion, Patterns, Vererbung, hohe Kohäsion und geringe Kopplung zeigt. Die Oberfläche ist gut, steht bei der Bewertung aber nicht im Vordergrund. Das alte Architekturdiagramm zeigte zu viel UI und wurde deshalb neu gezeichnet ([03-architecture](diagrams/03-architecture.svg)).

Die Abschnitte 1 bis 5 halten den Stand vom 13. und 26.10.2026 fest. Was die Überarbeitung des Entwurfs für den dritten Meilenstein daran geändert hat, steht in Abschnitt 6; der heutige Aufbau steht in [ARCHITEKTUR.md](ARCHITEKTUR.md), die Begründungen in [ENTWURFSENTSCHEIDE.md](ENTWURFSENTSCHEIDE.md).

Die Zahlen unten wurden am Code gemessen (`src/main/java`, Kommentare und Leerzeilen nicht mitgezählt). Die Grundsätze stammen aus SWEN1: GRASP (Information Expert, Creator, Controller, Low Coupling, High Cohesion, Polymorphism, Indirection, Protected Variations; GRASP-Übersicht, PDF-Seite 1) und die Schichtentrennung in Präsentation, Anwendung, Domäne und technische Dienste (V2 GUI-Architekturen, PDF-Seiten 5–8).

## 1 Was bereits gut ist

| Kriterium | Beleg im Code |
|---|---|
| Schichten, Abhängigkeiten nach innen | `domain` importiert keine andere Schicht, kein JavaFX, kein Dateisystem (über alle Importe geprüft). `application` hängt nur von `domain` und `ports` ab. |
| Strategie | `EnemyBehavior` mit 28 Implementierungen (23 Gegnerarten, 5 Wächter) |
| Schablonenmethode | `Brain.update` ist `final` und legt den Ablauf Annähern → Ausholen → Angriff → Erholung fest; Unterklassen füllen nur Einstiegspunkte |
| Simple Factory | `EnemyKind.behavior()` ordnet jeder Art ihr Verhalten zu |
| Vererbung | `Actor` ← `Player`, `Enemy`; `Brain` ← 28 Verhaltensklassen |
| Aggregat, Controller | `GameRun` ist die Konsistenzgrenze eines Tauchgangs, `GameService` nimmt die Systemoperationen entgegen |
| Port/Adapter | `GameRepository` (Port) und `FileGameRepository` (Adapter); die Domäne bleibt ohne Dateien testbar |
| Beobachter (Pull) | Darstellung und Audio lesen die `GameEvent`-Liste und verändern keine Regeln |
| Wertobjekte | Records wie `RoomPlan`, `RunCheckpoint`, `StatSheet`, `Offer` |
| Kapselung von Sammlungen | `GameRun` gibt Listen nur lesend heraus (`Collections.unmodifiableList`) |
| Globale Zustände | keine veränderlichen `static`-Felder |
| Tests | 204 automatische Tests, alle grün (Lauf vom 05.10.2026) |

## 2 Schwachstellen

| Nr. | Problem | Messung | Verletztes Prinzip |
|---|---|---|---|
| S1 | **Zu grosse Klassen.** `GameRun` erledigt zu viel selbst. | `GameRun` 1 078 Zeilen und 104 Methoden; `RoomGenerator` 880; in `ui`: `WorldRenderer` 1 309, `MenuScreens` 942, `RunScreens` 867. `Behaviors.java` enthält 23 Klassen in einer Datei. | High Cohesion |
| S2 | **Mitarbeiter kennen das ganze Aggregat.** Sieben Mitarbeiter (`Combat`, `PlayerMotor`, `Arsenal`, `Ballistics`, `Loot`, `Rewards`, `Machinery`) bekommen `GameRun` im Konstruktor und greifen direkt auf seine paketinternen Felder zu. | z. B. 35 Zugriffe aus `Behaviors`, 33 aus `Arsenal`, 19 aus `Machinery` | Low Coupling, Indirection |
| S3 | **Offene Felder in Entitäten.** Andere Klassen setzen Zustand direkt, statt Methoden aufzurufen. | 81 paketinterne, veränderliche Felder in `domain` (`Player` 26, `Enemy` 17, `Projectile` 13, `Actor` 8); 69 direkte Zuweisungen wie `e.vx = …` oder `e.state = …` in `Brain`, `Behaviors`, `Combat` | Information Expert, Kapselung |
| S4 | **Fallunterscheidungen nach Typ** statt Polymorphie | 53 `switch (kind)`, davon in `domain`: `RoomGenerator` 10, `Hazard` 4, `Fixture` 4 | Polymorphism, Protected Variations |
| S5 | **Port im falschen Paket.** `ports.GameRepository` importiert `application.Profile`. Damit hängt `ports` von der Anwendung ab, statt zu ihr zu gehören. | 1 Datei | Dependency Inversion |
| S6 | **Kein eigener Startpunkt.** Die Präsentation erzeugt die Adapter selbst: `AbyssApplication` das `FileGameRepository`, `GameWindow` das `AudioSystem`. | 2 Importe von `ui` nach `infrastructure` | Schichtentrennung |
| S7 | **Architekturregeln nur von Hand geprüft.** Kein Test verhindert, dass jemand eine verbotene Abhängigkeit einbaut. | – | Protected Variations |

Die Präsentation ruft Domänenobjekte auch direkt auf, um Zustand zu lesen. Das ist eine zulässige, lockere Schichtung, solange sie dokumentiert ist und Änderungen nur über `GameService` und `GameRun` laufen.

## 3 Refactoring-Plan

Die Arbeit verteilt sich auf die Pakete aus der [Paketverantwortung](planung/Paketverantwortung.md). Jede Änderung braucht einen eigenen Test, eine zweite Person liest mit, und die 204 bestehenden Tests müssen grün bleiben.

| Prio | Aufgabe | Löst | Paket | Ziel, messbar |
|---|---|---|---|---|
| 1 | `ArchitectureTest` in JUnit: liest die Importe aller Klassen und prüft die Schichtregeln, ohne Zusatzbibliothek | S7 | D | Test schlägt fehl, wenn `domain` eine andere Schicht oder JavaFX importiert |
| 1 | `GameRepository` nach `application` verschieben, Paket `ports` auflösen | S5 | D | `application` hat keine Abhängigkeit mehr nach aussen |
| 1 | Startpunkt (Composition Root) in `Launcher` bzw. eigenes Paket `bootstrap`: dort Adapter erzeugen und an die Präsentation übergeben | S6 | E | `ui` importiert nichts aus `infrastructure` |
| 1 | `Enemy` und `Player` kapseln: Felder `private`, Zustandswechsel über sprechende Methoden (`enterState`, `stun`, `applyKnockback` …) | S3 | B, A | 0 nicht-private veränderliche Felder in `Enemy` und `Player` |
| 2 | `GameRun` aufteilen: Raumablauf (`take`, `interaction`, `chooseNextRoom`) und Wellensteuerung in eigene Klassen | S1 | C, A | `GameRun` unter 600 Zeilen, Mitarbeiter je eine Verantwortung |
| 2 | Mitarbeiter von `GameRun` entkoppeln: schmale Schnittstellen statt des ganzen Aggregats (z. B. `CombatContext` für `Combat`) | S2 | A, B | Kein Mitarbeiter greift mehr direkt auf Felder von `GameRun` zu |
| 2 | `Behaviors.java` in einzelne Dateien und ein Unterpaket `domain.enemy` aufteilen | S1 | B | eine Klasse pro Datei |
| 2 | Typ-Fallunterscheidungen in `RoomGenerator`, `Hazard`, `Fixture` durch Polymorphie ersetzen (Verhalten im Enum oder Strategie pro Art) | S4 | C | 0 `switch (kind)` in `domain` |
| 3 | `WorldRenderer`, `MenuScreens`, `RunScreens` in kleinere Klassen zerlegen (je Bildschirm oder Ebene eine Klasse) | S1 | E, F | keine Klasse über 600 Zeilen in `ui` |
| 3 | Zeichner pro Art über eine Zuordnung registrieren statt `switch (kind)` im Renderer | S4 | F | `WorldRenderer` ohne `switch (kind)` |

Priorität 1 ist bis zur nächsten Iteration machbar und verbessert die Architektur sichtbar. Priorität 2 ist der Kern für den Technischen Bericht I (M2, fällig 09.11.2026), denn Kapitel 4 und 5 begründen dort Architektur, Design-Klassendiagramm und Patterns. Priorität 3 folgt bis M3.

## 4 Was das für den Technischen Bericht I heisst

- Kapitel 4 (Architektur) zeigt das neue Schichtendiagramm und nennt die Regeln, die `ArchitectureTest` automatisch prüft.
- Kapitel 5 (Design) begründet jede Entscheidung mit GRASP und dem Pattern: welches Problem, welche Alternative, warum diese Lösung.
- Die Messgrössen aus Abschnitt 2 werden vorher und nachher angegeben. Das belegt die Verbesserung nachvollziehbar.

## 5 Umgesetzt am 26.10.2026 (vor Iterations-Review 3)

Grundlage: Feedback aus Iterations-Review 2 (13.10.) und LE06 (20.10.). Das Spielverhalten ist unverändert, belegt durch 210 Unit-Tests und 59 Schritte im UI-Durchlauf (`./gradlew uiSmoke`).

| Änderung | Prinzip / Pattern | Vorher | Nachher |
|---|---|---|---|
| Systemoperationen laufen über `GameService` (`step`, `chooseNextRoom`, `take`, `acceptDeal`, `repair`, `useConsole`, `chooseLevelUp`). Die UI entscheidet nicht mehr, wann gesichert oder verbucht wird. | GRASP Controller, Trennung UI/Domäne | 8 verändernde Aufrufe von `GameRun` aus `ui`, Sichern nach Raumwechsel in `RunScreens` | 0 |
| `GameRepository` liegt in `application`, Paket `ports` aufgelöst | Dependency Inversion, zyklenfreie Pakete | Zyklus `application` ↔ `ports` | 0 Zyklen |
| `Boss extends Enemy` mit Simple Factory `Enemy.create`; Wächter überschreiben Rückstoss, Betäubung, Schadensgrenze, Frost, Kern freilegen, Beute | Vererbung, GRASP Polymorphism, Information Expert, Simple Factory | 28 `kind.boss()`-Abfragen in `domain` | 7, nur noch bei der Erzeugung |
| Basisklasse `Body` für `Actor`, `Projectile`, `Pickup`; `Physics.move` wird `Actor.move` | Generalisierung, Verantwortung möglichst weit oben, keine Duplikate | Schwerkraft 3-mal einzeln programmiert, statische Hilfsklasse | 1 Implementierung (`Body.fall`), `Physics` entfernt |
| `ArchitectureTest` prüft Schichtregeln und Zyklen über die Importe | Protected Variations | Regeln nur von Hand geprüft | 6 automatische Regeln |

Damit sind S5 und S7 erledigt, S1, S2 und S4 teilweise. Offen für Iteration 4: Felder `private` (S3), Unterpakete in `domain`, eigener Startpunkt und Audio-Interface (S6), Zustand der Gegnerverhalten in eigene Objekte, `GameRun` weiter aufteilen.

## 6 Stand nach der Überarbeitung des Entwurfs (M3)

Stand 22.11.2026. Das Verhalten ist unverändert, nachgewiesen mit dem Golden-Master-Netz und dem Bytecode-Vergleich ([TESTSTRATEGIE.md](TESTSTRATEGIE.md)). Die Tabelle nennt den Stand je Schwachstelle aus Abschnitt 2; die Kennzahlen vorher und nachher folgen darunter.

| Nr. | Stand im Code |
|---|---|
| S1 | Die Gegnerverhalten stehen je in einer eigenen Datei (`ScuttlerBrain` bis `EggBrain`); `Behaviors.java` ist entfallen, den Katalog der Verhalten führt `EnemyBehaviors`. `Combat`, `Arsenal`, `Rewards`, `RoomGenerator`, `WorldRenderer` und `Gui` sind Fassaden vor kleinen Mitarbeitern; `FileGameRepository` legt als Adapter nur noch die Reihenfolge fest. Statt `MenuScreens` und `RunScreens` gibt es eine Klasse je Bildschirm, als Zustand des State-Musters mit `ScreenFlow` als Kontext und `Screen` als Zustand. Der Tauchgang trennt Kommandos (`GameRun`) und Abfragen (`RunView`); `Player` gliedert seinen Zustand in sechs Teile (`Build`, `Supplies`, `Protection`, `AbilityState`, `MeleeState`, `MoveState`). `GameRun` ist weiter die grösste Klasse der Domäne. |
| S2 | Bewusst beibehalten: Mitarbeiter erreichen den Tauchgang weiter über eine Rückreferenz auf `GameRun`. |
| S3 | Bewusst beibehalten: Die Felder von `Enemy` und die Felder der Teile von `Player` sind weiter paketintern; der Klassenkommentar von `Enemy` nennt den Grund. Oberfläche und Anwendung lesen die Figur über die öffentlichen Abfragen der Teile. |
| S4 | Die Fallunterscheidung über den Gegnerzustand ist das State-Muster (`BrainState`), die über den Mustercode der Wächter eine Strategie (`BossAttack`), die über die Anlagenart eine Strategie (`FixtureMechanism`), die über die Angebotsart in der Wirkung eine versiegelte Schnittstelle (`Reward`), die Raumdaten je Sektion eine Datentabelle (`SectorProfile`). Die Vergleiche mit einzelnen Gegnerarten in `EnemyDefeat`, `HitReactions` und `DamageFactors` sind Haken und Abfragen an `EnemyBehavior` geworden. Offen: Vergleiche mit einzelnen Gegnerarten in der Darstellung (etwa `EnemyRemains`, `EnemyLights`) sowie die Verteiler über `Offer.Type` in `Offer` und `ui/OfferPresentation.java` und über die Raumart `RoomPlan.Kind` in den Schritten der Raumerzeugung. |
| S5 | Erledigt seit 26.10.2026. |
| S6 | Offen: `AbyssApplication` erzeugt den Dateispeicher, `GameWindow` den Ton; `ArchitectureTest` hält genau diese zwei Stellen fest. |
| S7 | Erledigt: `ArchitectureTest` prüft sechs Regeln. |

Die Ereignisliste, die Abschnitt 1 «Beobachter (Pull)» nennt, ist kein Beobachter-Muster: Niemand meldet sich an, die Bildschleife holt die Ereignisse je Bild ab. [ARCHITEKTUR.md](ARCHITEKTUR.md) führt sie deshalb als «Ereignisliste mit Abholung».

### Kennzahlen vorher und nachher

Gemessen mit `tools/kennzahlen.py` über `src/main/java`. Das Werkzeug liest den Quelltext ohne Java-Parser und zählt nach den Regeln im Kopf des Skripts; die Zahlen taugen für den Vergleich zweier Stände mit demselben Werkzeug. Anders als in Abschnitt 2 zählen Kommentare und Leerzeilen bei den Zeilen mit.

- **vorher:** Commit `adba327`, der Code unmittelbar vor der Überarbeitung (er enthält schon das Golden-Master-Netz, aber noch keinen Umbau): `git worktree add build/vorher adba327`, dann `python3 tools/kennzahlen.py build/vorher`, danach `git worktree remove build/vorher`.
- **nachher:** Stand des Repositorys vom 22.11.2026: `python3 tools/kennzahlen.py`.

| Kennzahl | vorher | nachher |
|---|---:|---:|
| Produktionsdateien | 123 | 661 |
| Zeilen | 34 920 | 94 934 |
| Dateien über 300 Zeilen | 36 | 11 |
| Dateien über 500 Zeilen | 21 | 3 |
| Methoden und Konstruktoren | 1 807 | 4 086 |
| Methoden über 40 Zeilen | 114 | 0 |
| Methoden über 80 Zeilen | 35 | 0 |
| Längste Methode (Zeilen) | 542 | 40 |
| Zahlen im Klartext, gesamt | 12 053 | 5 532 |
| Benannte Konstanten | 269 | 6 537 |

Die Zahl der Dateien und der Zeilen ist gestiegen, aus zwei Gründen. Erstens sind aus wenigen grossen Klassen viele kleine mit je einer Aufgabe geworden (im Mittel 284 Zeilen je Datei vorher, 144 nachher); jede neue Datei bringt Paketzeile, Importe und Klassenkopf mit, jede herausgelöste Methode ihren Kopf, jede benannte Konstante eine Deklaration. Zweitens ist der Code jetzt kommentiert: Von den 60 014 zusätzlichen Zeilen sind 28 313 Kommentarzeilen (5 542 vorher, 33 855 nachher) und 10 652 Leerzeilen (2 544 vorher, 13 196 nachher). Der Code ist also nicht kürzer geworden, sondern feiner geteilt und beschrieben.

Kommentarzeilen: `git grep -E '^[[:space:]]*(/\*|\*|//)' adba327 -- src/main/java | wc -l` (nachher mit `HEAD` statt `adba327`); Leerzeilen ebenso mit dem Muster `'^[[:space:]]*$'`.

**Dateien über 300 Zeilen (nachher 11).** Die Richtgrösse von 300 Zeilen ist nicht überall erreicht. Jede verbleibende Datei hat einen der folgenden Gründe (ausführlicher in [ARCHITEKTUR.md](ARCHITEKTUR.md), «Bekannte Grenzen»):

| Datei | Zeilen | Grund |
|---|---:|---|
| `domain/GameRun.java` | 641 | Fassade der Kommandoseite: hält die Mitarbeiter und legt die Reihenfolge von Schritt, Raumeintritt, Raumabschluss und Wiederherstellung an einer Stelle fest; vorher 1 552 Zeilen |
| `domain/Item.java` | 573 | Datentabelle: eine Zeile je Upgrade mit Titel, Text und Werten |
| `ui/gui/Gui.java` | 567 | Fassade des Bordsystems: fast nur einzeilige Weiterleitungen, mehr als die Hälfte der Zeilen ist Javadoc |
| `domain/Enemy.java` | 459 | Kern-Entität: Zustand eines Gegners und seine Reaktionen; gut 40 % der Zeilen sind Javadoc, darunter die Tabelle der Arbeitsfelder je Gehirn |
| `domain/SectorProfile.java` | 434 | Datentabelle: eine Zeile je Sektion mit allen Spalten |
| `ui/render/WorldRenderer.java` | 417 | Fassade der Darstellung: Reihenfolge der Zeichenschritte, öffentlicher Vertrag für Fenster, Tests und Golden Master; vorher 1 499 Zeilen |
| `ui/pixel/Frame.java` | 412 | Fassade des Framebuffers: Weiterleitungen an Formen, Sprites und Übertragungen, mehr als die Hälfte der Zeilen ist Javadoc |
| `application/GameService.java` | 345 | Controller: je Systemoperation eine kurze Methode mit Javadoc |
| `ui/GameWindow.java` | 339 | Fassade des Fensters: baut Fenster und Mitarbeiter und leitet weiter; vorher 800 Zeilen |
| `domain/Weapon.java` | 317 | Datentabelle: eine Zeile je Waffe mit ihren Schlägen |
| `ui/render/EnemyPainter.java` | 304 | Zeichnet einen Gegner in einer festen Folge kurzer Schritte; gut ein Viertel der Datei sind benannte Konstanten mit Javadoc. Lebensbalken und Animation sind schon ausgelagert (`EnemyGaugePainter`, `EnemyAnimator`); die vier Zeilen über der Richtgrösse sind kein Grund für eine weitere Teilung |

Den Anteil der Kommentarzeilen einer Datei zeigt `grep -cE '^[[:space:]]*(/\*|\*|//)' <Datei>` gegen `wc -l <Datei>`.

**Methoden über 40 Zeilen (nachher 0).** Keine Methode liegt über der Grenze. Sechs Methoden sind genau 40 Zeilen lang: `EventSounds.soundFor`, `SongPlayer.render`, `ColorMath.prism`, `WallPainter.wall`, `Bloom.compositeRow` und `BlastFeedback.slam`. Das Werkzeug zählt von der Zeile der öffnenden bis zur Zeile der schliessenden Klammer; `python3 tools/pruefen.py masse` zählt Annotationen und einen umbrochenen Kopf mit und meldet am selben Stand ebenfalls keine Methode über 40 Zeilen. Köpfe von Records, Aufzählungen und Klassen sowie kompakte Konstruktoren von Records (17, der längste 29 Zeilen) sind keine Methoden.

**Zahlen im Klartext (nachher 5 532).** Das Werkzeug zählt jedes Zahlliteral ausserhalb einer `static final`-Deklaration, dessen Wert nicht 0, 1, 2, 0.5 oder 100 ist. Es unterscheidet nicht zwischen Logik und Daten. Was bleibt, sind fast nur Daten:

| Paket | vorher | nachher | Was die verbleibenden Zahlen sind |
|---|---:|---:|---|
| `ui/art` | 4 689 | 3 818 | Zeichnungsdaten: Koordinaten, Radien und Farbstufen der prozeduralen Pixel-Art (`DiverPoses`, die Symboltabellen, die Zeichnungen der Gegner und Stationen) |
| `infrastructure/music` | 1 208 | 812 | Klangparameter der Instrumente (`Instruments`, 304) und Partiturdaten der elf Stücke |
| `domain` | 2 405 | 533 | Zeilen der Datentabellen als Argumente von Enum-Konstanten: `Weapon` (315), `EnemyKind` (136), `ActiveModule`, `Item`, `DiverClass`, `Rarity` |
| `ui/render` | 2 194 | 297 | Zeichnungsdaten von Bootsrumpf und Raumtechnik (`SubmarineHullFittings`, `ConsolePainter`, `PressPainter`, `LaserPainter`) und die Tabelle der Partikelarten in `Effects` |
| `ui/gui` | 157 | 36 | einzelne Pixelversätze beim Zeichnen der Bedienelemente (`ValueControls`, `ToggleSwitch`, `ControlShapes`); hier stehen noch Zahlen in der Zeichenlogik |
| `application` | 125 | 31 | Belohnung je Erfolg als Spalte von `Achievement` |
| `ui` | 1 008 | 5 | Zuordnung der Zifferntasten in `KeyBindings`; zwei Konstanten der Schnittstelle `Screen` |
| `ui/pixel` | 246 | 0 | – |
| `infrastructure` | 21 | 0 | – |

Fünf der gezählten Zahlen sind in Wahrheit benannte Konstanten: Konstanten einer Schnittstelle tragen die Wörter `static final` nicht, das Werkzeug erkennt sie deshalb nicht (`Screen`, `Sacrifice`, `FixtureMechanism`). Zeichnungs- und Partiturdaten sind bewusst nicht benannt: Ein Name je Koordinate oder Note hätte nichts erklärt (siehe E-10 in [ENTWURFSENTSCHEIDE.md](ENTWURFSENTSCHEIDE.md)).
