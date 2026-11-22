# Architektur und Design · Version 1.1

Stand 25.09.2026. Beschreibt den implementierten Stand; Teamentscheide und Dozentenabsprachen sind nicht belegt. Paketnamen relativ zu `ch.zhaw.abyss`. Diagramme: `docs/diagrams` (PlantUML-Quellen und gerenderte PNG/SVG).

Die Abschnitte «Logische Architektur», «Aufbau je Bereich», «Entwurfsmuster» und «Verantwortlichkeiten» beschreiben den Code nach der Überarbeitung des Entwurfs für den dritten Meilenstein (Stand 22.11.2026). Pfade sind relativ zu `src/main/java/ch/zhaw/abyss/`. Warum der Entwurf so geschnitten ist, begründet [ENTWURFSENTSCHEIDE.md](ENTWURFSENTSCHEIDE.md).

## Kontext und Grenzen

ABYSS ist ein lokales Einzelspieler-Desktopspiel. Eine Figur kämpft sich vom Heck eines U-Boots durch 24 Räume in vier Sektionen bis zur Brücke. Kein Server, kein Konto, keine Datenbank. Produktionsbibliothek ist ausschliesslich JavaFX (Fenster, Zeichenfläche, Eingabe, Audio, Bildausgabe). Gradle baut, JUnit testet. Die Vorgaben aus dem PM3-Kick-off (Java, eigene geschichtete Architektur, keine Frameworks, JavaFX-Controller ohne Fachlogik) sind die wichtigsten Einflussfaktoren.

## Einflussfaktoren

| Einflussfaktor | Konsequenz | Verifikation |
|---|---|---|
| PM3: Java, eigene Architektur, keine Frameworks | Eigene Domäne statt Engine; JavaFX nur in `ui`/`infrastructure` | Domain-Tests ohne JavaFX; Paketabhängigkeiten |
| Reaktionsfähiger 2D-Kampf mit Plattformen | Fester Simulationsschritt 1/120 s, eigene Physik mit einseitigen Laufstegen | Bewegungs- und Kampftests, Kampagnensimulation |
| Pixel-Art-Look mit dynamischem Licht | Eigener Software-Framebuffer 480 × 270, prozedurale Grafik, Upload als `WritableImage` | Render-Smoke-Test, Render-Probelauf (≈2 ms/Bild) |
| Wiederspielwert | Seed-basierter Generator, Meta-Progression, Zyklen, Druckstufen | Generator-Tests über 600 Seeds, Balancebericht |
| Verlässlicher Unterbruch | Unveränderlicher Checkpoint am Raumeingang, versioniertes Dateiformat mit Migration | Rundreise-, Fehler- und Migrationstests |

## Logische Architektur (Diagramm 03)

Vier Schichten, Abhängigkeiten zeigen nach innen: `ui` → `application` → `domain`; `infrastructure` setzt den Port der Anwendung um. `ArchitectureTest` (`src/test/java/ch/zhaw/abyss/ArchitectureTest.java`) liest die Importe aller Quelldateien und prüft sechs Regeln ohne Zusatzbibliothek:

| Regel | Testmethode |
|---|---|
| `domain` importiert nur `java.util` und sich selbst | `domainImportsOnlyItselfAndJavaUtil` |
| `application` kennt weder `ui` noch `infrastructure` noch JavaFX | `applicationKnowsNeitherUiNorInfrastructureNorJavaFx` |
| `infrastructure` kennt weder `ui` noch JavaFX | `infrastructureKnowsNeitherUiNorJavaFx` |
| `ui.pixel`, `ui.art`, `ui.render` und `ui.gui` laufen ohne JavaFX | `renderingWorksWithoutJavaFx` |
| Aus `ui` importieren nur `AbyssApplication` und `GameWindow` etwas aus `infrastructure` (bekannte Abweichung: die Präsentation erzeugt die Adapter beim Start) | `onlyTheStartupWiresInfrastructure` |
| Keine Zyklen zwischen den vier Paketen der obersten Ebene (Unterpakete zählen zu ihrem obersten Paket) | `packagesHaveNoCycles` |

- **domain** – reine Spielregeln in einem Paket. Ein Tauchgang hat zwei Seiten: `GameRun` nimmt die Kommandos an (Schritt, Raumwahl, Angebote, Schrein, Werkstatt, Medkit, Notschalter, Level-Up, nächster Durchlauf, Wiederherstellen) und gibt die Ereignisse heraus; die Lesesicht `RunView` (`GameRun.view()`) beantwortet alle Abfragen. Ausserhalb der Domäne wird der Tauchgang nur über `run.view()` gelesen. `GameRun` erzeugt die Figur, alle Mitarbeiter und den Rauminhalt und besitzt, was die Reihenfolge bestimmt (Raum, Phase, Durchlauf, Route, Zufallsstrom des Raums, Kennungszähler, Spielstand des Raumeingangs). Die Regeln selbst liegen bei den Mitarbeitern, siehe «Aufbau je Bereich».
- **application** – `GameService` ist der Controller. Er koordiniert und rechnet nicht; Belohnungsregeln (`ProgressRules`), Verbuchen (`ProgressLedger`), Startwerte (`RunStart`), Profilübergänge (`ProfileTransitions`) und das Verwahren von Profil und Spielstand (`SaveKeeper`) liegen in eigenen Klassen. Unveränderliche Werte: `Profile` (gebaut über `ProfileBuilder`), `Loadout`, `Cosmetics`, `Settings`, `Unlock`, `Career`, `SkillTree`, `Achievement` mit `AchievementCondition`. Dazu der Port `GameRepository`.
- **infrastructure** – `FileGameRepository` setzt den Port um, dahinter `SaveFiles`, `PropertyReader`, die Codecs und die Altformate. `AudioSystem` übersetzt Ereignisse in Klänge (`EventSounds`) und gibt der Musikregie den Spielzustand; `infrastructure.music` enthält den Bordsynthesizer (`MusicEngine`), die Partituren (`Scores`) und die Musikregie (`MusicDirector`).
- **ui.pixel** – JavaFX-freie Pixelgrundlagen: `Frame` (Framebuffer mit Alpha, Clipping, Sprites, Linien), `Sprite` (mit Leuchtebene), `LightMap` (gestuftes Licht mit Bayer-Raster), `Bayer` (die Rastermatrix, die auch Meer und Bootsrumpf lesen), `PostProcess` (Fassade vor `Bloom`, `ColorGrade`, `Vignette`), `PixelFont`, `Viewport` (Bildmasse).
- **ui.art** – prozedurale Pixel-Art: `Painter` (Formen, Kugelschattierung, Kontur), `Pal` (Palette), Fassaden `DiverArt`, `EnemyArt`, `RoomArt`, `PropArt`, `IconArt` vor Familienklassen je Gegnergruppe und je Wächter (`WardenArt`, `ReactorArt`, `BroodMotherArt`, `CaptainArt`, `EmpressArt`).
- **ui.render** – `WorldRenderer` zeichnet einen Tauchgang, den er über `GameRun.view()` liest, und hält nur die Reihenfolge der Schritte; die Ebenen zeichnen eigene Klassen (`RoomPropPainter`, `HazardPainter`, `ProjectilePainter` …), Licht `SceneLighting` und `ActorLights`, Nachbearbeitung `ScreenFinish`. `ActorPainter` (Figuren), `EventEffects` (Ereignis → Effekt), `ScreenFeel` (Blitz, Trefferpause, Zeitlupe), `FixturePainters` (Raumtechnik), `ConsoleLook` (Farbe und Meldung der Notschalter je Sektion), `HudRenderer`, `Effects`, `Camera`, `Ocean`, `SubmarineScene` (Titel, Bootskarte, Auftakt, Siegesszene), `SpriteBank` (Zwischenspeicher). Raumzustände wirken im Renderer nur auf Licht und Partikel (Stromausfall, Alarmlichter, Lecks); ihre Regeln liegen in der Domäne.
- **ui.gui** – `Gui`: Bordsystem-Oberfläche im Framebuffer (Immediate-Mode), Fassade vor `GuiInput`, `FocusMap`, `GuiText`, `GuiSurfaces`, `PixelCursor`, `Controls`, `ValueControls` und `HologramCard`. Gemeinsame Masse und Farben der Oberfläche halten die Konstantenträger `GuiMetrics` und `GuiColors`.
- **ui** – `GameWindow` ist die JavaFX-Hülle und verteilt die Arbeit: `FrameLoop` (ein Bild), `SimulationClock` (fester Takt), `RunSession` (hält den laufenden `GameRun` für die Oberfläche; der Anwendungsdienst hält denselben), `ScreenFlow` (aktueller Bildschirm), `KeyRouter` (Tasten), `WindowInput` (rohe Eingaben der Szene), `WindowControls`, `StartupAutomation`; dazu `PixelView` (pixelgenaue Ausgabe), `InputController` und die 16 Bildschirmklassen, die als Zustände eines State-Musters die Schnittstelle `Screen` umsetzen (siehe «Oberfläche»).
- **Composition Root** – `AbyssApplication` verbindet Dateispeicher, Dienst und Fenster; `Launcher` startet.

Darstellung, Klang und Anwendung lesen den Tauchgang über `GameRun.view()`; an `GameRun` selbst ruft die Oberfläche nichts anderes auf. Alle Systemoperationen eines Tauchgangs laufen über `GameService` (`step`, `chooseNextRoom`, `take`, `chooseLevelUp`, `acceptDeal`, `repair`, `useConsole`, `nextCycle`), der sie als Kommandos an `GameRun` weitergibt; auch die Ereignisse eines Bildes entnimmt die Bildschleife über den Dienst (`GameService.drainEvents()`); wann gesichert und verbucht wird, entscheidet allein der Controller. Was die Interaktionstaste auslöst, entscheidet die Domäne (`RunView.interaction()`, Regeln in `InteractionRules`), nicht die Oberfläche.

## Aufbau je Bereich

Alle Klassen eines Bereichs liegen im genannten Paket. «Rolle» nennt die Musterrolle aus der Zeile «Muster:» des Klassenkommentars; stehen in einer Zeile mehrere Klassen und gilt die Rolle nicht für alle, steht die Klasse dahinter in Klammern. «–» heisst: Die Klasse trägt keine solche Zeile. Datentabelle, Wertobjekt, Record und Parameterobjekt beschreiben die Bauform, wie sie der Klassenkommentar nennt, und sind keine Muster aus dem Katalog.

### Tauchgang und Kampf (`domain/`)

| Klasse | Verantwortung | Rolle |
|---|---|---|
| `GameRun` | Nimmt die Kommandos des Tauchgangs an, erzeugt und verdrahtet die Mitarbeiter, legt die Reihenfolge von Schritt, Raumeintritt, Raumabschluss und Wiederherstellung fest; beantwortet selbst keine Abfragen | Fassade (Kommandoseite), Creator, Urheber des Memento |
| `RunView` | Lesesicht des Tauchgangs (`GameRun.view()`, immer dasselbe Exemplar): beantwortet alle Abfragen im Moment des Aufrufs, Listen als unveränderliche Sicht oder Kopie | Fassade (Leseseite) |
| `PlayerStep`, `MedkitUse`, `HazardUpkeep` | Schritt der Figur in fester Folge und Ablauf ihrer Zustände; Medkit einsetzen; Gefahren des Raums ablaufen lassen und die Figur darin verletzen | – |
| `RoomSeed`, `SynergyAnnouncer` | Saat des Zufallsstroms eines Raums aus Seed, Raumposition, Abzweig und Durchlauf; jede neu vervollständigte Synergie genau einmal melden | Information Expert (`SynergyAnnouncer`) |
| `Combat` | Einziger Einstieg für Schaden: Treffer auf Gegner und Figur, Zustände, Explosionen, Kettenblitze; rechnet selbst nicht | Fassade |
| `EnemyHit`, `DamageFactors` | Treffer auf einen Gegner in fester Folge der Faktoren (Herkunft, Krit, Angriffsboni, Block und Panzer, Zustand des Ziels, Deckung), buchen, Folgen auslösen | Pure Fabrication (`DamageFactors`) |
| `HitReactions`, `EnemyDefeat`, `KillUpgrades` | Rückstoss und Zustände nach Treffern; Folgen eines Abschusses; Upgrades, die beim Abschuss wirken | Pure Fabrication; Information Expert (`KillUpgrades`) |
| `PlayerHurt`, `ChainLightning`, `BlastQueue` | Treffer auf die Figur; Kettenblitz; Explosionen als Warteschlange mit Budget je Schritt | Pure Fabrication (`BlastQueue`) |
| `Arsenal` | Nimmt Angriffs- und Fähigkeitseingaben an und reicht sie an `ComboAttack`, `SlamStrike`, `DroneCompanion` und die Dauerwerkzeuge weiter | Fassade; Kontext der Strategie `AbilityEffect` |
| `AbilityEffect`, `AbilityEffects` | Wirkung je Fähigkeit in acht Klassen (`PulseEffect`, `ArcEffect`, `AegisEffect`, `TorpedoEffect`, `SonarEffect`, `CryoEffect`, `DroneEffect`, `OverdriveEffect`); Katalog mit je einem geteilten Exemplar | Strategie; Simple Factory |
| `PlayerMotor` | Bewegung der Figur: Sprünge, Luftsprünge, Abtauchen, Ausweichen | – |
| `Ballistics`, `ProjectileHits`, `ProjectileSpawner` | Flug der Geschosse; ihre Treffer; Erzeugen unter den Obergrenzen des Raums | Creator (`ProjectileSpawner`) |
| `StatSheet` mit `StatCalculator`, `AttackStatCalculator`, `StatAdjustments` | Unveränderliche Kampfwerte; Grundwerte, Angriffswerte, Synergien und Kappungen in fester Folge | Record; Pure Fabrication |
| `Loot` | Fundstücke und Kisten im Raum | Pure Fabrication |
| `EnemySpawner`, `EnemyUpkeep`, `EnemyScaling` | Gegner auf drei Wegen erzeugen (Welle, Schwarm, Beschwörung); Pflege je Schritt; Formeln für Leben, Schaden und Höchstzahlen | Creator (`EnemySpawner`) |
| `WaveSequence`, `HordeSpawner`, `HullBreach`, `ShipListing`, `ThreatRules`, `RoomEffects`, `LanceLauncher` | Laufzeitregeln eines Raums: Wellen, Schwärme, Hüllenbruch, Schlagseite, Bedrohungen, Tinte und Sog, Lichtlanzen | Information Expert (`HullBreach`, `ShipListing`, `RoomEffects`) |
| `LevelUps`, `LevelOfferRoller`, `CareerStart` | XP und Level-Up-Angebote; Startvorteile der Talente | – |
| `EventLog`, `EnemyGrid`, `GridCache` | Ereignisse genau einmal herausgeben; räumliches Raster der Gegner und sein Neuaufbau | Pure Fabrication |
| `CheckpointValidator` | Lehnt unplausible oder manipulierte Spielstände gestuft ab | Pure Fabrication |

Ablauf eines Kommandos am Beispiel des Schritts: `GameService.step` ruft `GameRun.update`; `GameRun` legt nur die Folge fest und überlässt die Teilschritte den Mitarbeitern (`PlayerStep`, `Machinery`, `HazardUpkeep`, `EnemyUpkeep`, `Ballistics` …). Danach liest die Darstellung über `run.view()`, was sich geändert hat.

### Spieler (`domain/`)

`Player` (`domain/Player.java`) gliedert den Zustand der Figur in sechs Teilobjekte, je eines für eine Sache; die Teile liegen in `domain/Build.java`, `domain/Supplies.java`, `domain/Protection.java`, `domain/AbilityState.java`, `domain/MeleeState.java` und `domain/MoveState.java`. Leben, Lage und Zustände erbt die Figur von `Actor`; Level, XP und offene Level-Ups hält sie selbst.

| Klasse | Verantwortung | Rolle |
|---|---|---|
| `Player` | Hält die sechs Teile, gibt sie mit `build()`, `supplies()`, `protection()`, `abilities()`, `melee()` und `moves()` zum Lesen heraus und führt die Übergänge aus, die mehrere Teile betreffen: Erzeugen, Startzugaben (`grantStart`), `recompute`, `install`, `heal`, `enterRoom`, Anhalten nach dem Sieg (`haltForVictory`), Wiederherstellen | Information Expert (Verbund) |
| `Build` | Klasse, Fähigkeit, Waffe, Upgrades mit Stufen, Waffenstufe, Lebensopfer und die daraus berechneten Kampfwerte (`StatSheet`) | Information Expert |
| `Supplies` | Energie, Schrott, Medkits, Kerne, Notfallkapsel, Tiefenrausch | Information Expert |
| `Protection` | Unverwundbarkeit, Energieschild mit Ladesperre, Barriere | – (Zustandsteil ohne eigene Regeln) |
| `AbilityState` | Abklingzeit der Fähigkeit, laufende Wirkungen von Druckschild, Überlastung und Drohne, Sperren, Blutrausch | – (Zustandsteil ohne eigene Regeln) |
| `MeleeState` | Laufender Schlag mit Merkern und Trefferlisten, Stand der Kombination | – (Zustandsteil ohne eigene Regeln) |
| `MoveState` | Sprunggedächtnis, Ausweichen, Vorwärtsschub, Stampfer, Nachbrenner | Information Expert |

Lesen und Schreiben trennt die Sichtbarkeit: Oberfläche und Anwendung lesen über die öffentlichen Abfragen der Teile (etwa `run.view().player().supplies().cores()`), die Mitarbeiter der Domäne schreiben die paketinternen Felder direkt (etwa `player.supplies.repairKits`). Bewegung, Angriff und Schaden bleiben bei `PlayerMotor`, `Arsenal` und `Combat`.

### Gegner (`domain/`)

| Klasse | Verantwortung | Rolle |
|---|---|---|
| `EnemyBehavior` | Schnittstelle `update(Enemy, GameRun, double)`: Verhalten einer Gegnerart je Schritt. Dazu Haken und Abfragen mit leerer Vorgabe, über die eine Art sagt, was sie sonst von den anderen unterscheidet: die Folgen eines Abschusses (`defeated`, `detonate`), eines Ankertreffers (`anchorLanded`) und feste Eigenschaften (`carriesCore`, `immovable`, `bearsShield`, `bearsShell`) | Strategie |
| `Brain` | Gerüst des Kampfzyklus: Vorlauf (Abklingzeit, Tick, Phasenprüfung) in der `final`-Methode `update`, danach ein Schritt des aktuellen Zustands; benannte Haken für die Arten; Zustandstabelle `EnumMap<State, BrainState>`, deren Vollständigkeit der statische Initialisierer prüft | Schablonenmethode; Kontext des State |
| `BrainState` mit `SpawningState`, `ApproachState`, `WindupState`, `StrikeState`, `RecoverState`, `StunnedState`, `HiddenState` | Ein Schritt im jeweiligen Zustand; zustandslos, je Zustand ein geteiltes Exemplar | State |
| 23 Klassen `<Art>Brain` von `ScuttlerBrain` bis `EggBrain` | Verhalten einer Gegnerart, zustandslos, ein geteiltes Exemplar je Art | konkrete Strategie; konkrete Haken der Schablonenmethode |
| `EnemyBehaviors` | Katalog der 28 geteilten Verhaltensexemplare; `of(EnemyKind)` als erschöpfender `switch`-Ausdruck | Simple Factory |
| `EnemyFactory` | Einziger Ort, der `Enemy` oder `Boss` erzeugt; holt das Verhalten aus `EnemyBehaviors` und übergibt es dem Konstruktor | Simple Factory |
| `Enemy`, `Boss` | Zustand eines Gegners und seine Reaktionen auf Treffer, Rückstoss, Betäubung und Raumtechnik; `Boss` überschreibt sie (Phasengrenze, Standfestigkeit, Panzerung) und nennt mit `phaseAt` die Phase zu einem Lebensanteil, die `Brain` im Vorlauf abfragt | Information Expert; Kontext der Strategie |
| `EnemyKind`, `Affix` | Grundwerte und Einordnung je Art (etwa `flying()`, `lurking()`, `guarded()`); Elite-Eigenschaften mit Faktorspalte | Datentabelle |
| `Steering`, `Strikes`, `Telegraph` | Bewegung relativ zur Figur; Angriffsbausteine (Nahkampf, Kontakt, Schuss); Vorwarnung als Wertobjekt | Pure Fabrication (`Steering`, `Strikes`); Record |

Die Mitarbeiter des Kampfs fragen keine einzelne Gegnerart ab, sondern das Verhalten: `EnemyDefeat` ruft die Haken `defeated` und `detonate` und fragt `carriesCore`, `HitReactions` fragt `immovable`, `DamageFactors` fragt `bearsShield` und `bearsShell`, `ProjectileHits` ruft bei einem Ankertreffer `anchorLanded`. Überschrieben sind Haken und Abfragen nur in den Gehirnen der betroffenen Arten: `HiveBrain` und `SmugglerBrain` (`defeated`, die Schmugglerdrohne zudem `carriesCore`), `FuseBrain` und `BomberBrain` (`detonate`), `TurretBrain` (`immovable`), `ShieldBearerBrain` (`bearsShield`), `CrabBrain` (`bearsShell`) und `WardenBrain` (`anchorLanded`: merkt den Treffer, solange der Ankerwurf läuft). Ebenso fragen die Mitarbeiter die Herkunft eines Treffers nicht einzeln ab: `Combat.Source` beantwortet `direct`, `rollsCrit`, `plain`, `blockable` und `piercesArmor`, gelesen von `EnemyHit` und `DamageFactors`. Ob eine Art lauert, ist dagegen eine Einordnung in der Datentabelle: `EnemyKind.lurking()` lesen `EnemySpawner`, `EnemyPicker` und `Enemy.separable()`.

### Wächter (`domain/`)

| Klasse | Verantwortung | Rolle |
|---|---|---|
| `BossBrain` | Erbt von `Brain`, leitet jeden musterabhängigen Haken an das gewählte Muster weiter und legt die Hakenfolge fest (Vorspann des Bosses, dann Muster) | Schablonenmethode; Kontext der Strategie |
| `BossAttack` | Ein Angriffsmuster mit den Haken `chosen`, `windupSeconds`, `telegraph`, `windup`, `strikeSeconds`, `begin`, `strike`, `end`, `recover`, `recoverSeconds`, `cooldownSeconds` | Strategie |
| 46 Musterklassen: Reaktorkern 7 (`ReactorFan` …), Schottmeister 8 (`WardenSlam` …), Brutmutter 9 (`BroodEggs` …), Prismenkaiserin 9 (`EmpressSunDance` …), Lotse 13 (`CaptainRings` …) | Je ein Muster mit eigenen Zeitkonstanten, zustandslos | konkrete Strategie |
| `ReactorBrain`, `WardenBrain`, `BroodBrain`, `EmpressBrain`, `CaptainBrain` | Boss-weite Regeln, Musterwahl, Vorspann-Haken, Mustercodes, Tabelle `BossAttack[]` | konkrete Strategie von `EnemyBehavior`; konkrete Haken von `BossBrain` |
| `AttackRotation` | Feste Folge der Mustercodes je Phase, wahlweise mit zweitem Satz für spätere Durchläufe; ohne eigenen Zeiger | Datentabelle |
| `CaptainGuard`, `CaptainTeleport` | Deckung und Teleport des Lotsen | – |
| `Lance`, `Beam` | Lichtlanze mit Warnlinie; Lichtstrahl als Strecke | Information Expert (`Lance`) |

### Räume (`domain/`)

| Klasse | Verantwortung | Rolle |
|---|---|---|
| `RoomGenerator` | Ruft die Schritte der Raumerzeugung in fester Folge auf und baut den `RoomPlan` | Fassade |
| `RoomStreams` | Hauptstrom und sechs Nebenströme eines Raums, je Aufruf genau einmal abgeleitet | Pure Fabrication |
| `RouteMap`, `Escalation` | Aufbau der Route und Raumart jeder Position (die Raumart `RoomPlan.Kind` beantwortet selbst `fight`, `guardian` und `shop`); Formeln der Eskalation | – |
| `RoomContext`, `RoomDraft`, `RoomPlan` | Eckdaten als Parameterobjekt; Sammeln der Teile; unveränderliches Ergebnis | Parameterobjekt; Erbauer; Produkt des Erbauers |
| `LayoutGenerator`, `WaveGenerator`, `EnemyPicker`, `HordeGenerator`, `FixturePlacer`, `ObstaclePlacer`, `ThreatPicker`, `ConditionRules`, `SalvagePlanner` | Je ein Schritt der Raumerzeugung; der Zufallsstrom ist immer Parameter | Pure Fabrication (`WaveGenerator`, `EnemyPicker`) |
| `SectorProfile`, `WeightedTable`, `HordeMix`, `PlatformTemplate` | Daten je Sektion mit Rückfall auf die letzte (Name, Kampfthemen, Notschaltereffekt, Wächter, Gegner-, Schwarm- und Technikauswahl); gewichtete Ziehung; Schwarmmischung; Stegvorlagen | Datentabelle |
| `Machinery` | Führt die Raumtechnik in Listenreihenfolge und bedient die Notschalter | Kontext der Strategie |
| `FixtureMechanism` mit `Conveyor`, `Fan`, `Vent`, `Press`, `LaserMechanism` | Wirkung je Anlagenart, zugeordnet über eine `EnumMap` in `Machinery`; Notschalter mit Null-Objekt `NONE` | Strategie |
| `ConsoleEffect` | Sektionseffekt eines Notschalters: abstrakte Klasse mit vier Konstanten mit eigenem Rumpf; welche gilt, steht als Spalte in `SectorProfile` | Strategie (konkrete Strategien als Konstanten), Kontext `Machinery` |
| `Fixture` mit `FixtureCycle`, `Hazard` mit `HazardRhythm`, `SupplyCrate` | Anlagen mit Takt als Daten; Gefahren, deren Rhythmus je Art eine Konstante von `HazardRhythm` rechnet und die nur über `Hazard.periodic`, `impact` und `lingering` entstehen; Kisten | Datentabelle (`Fixture`, `FixtureCycle`); Strategie (`Hazard` als Kontext, `HazardRhythm` als konkrete Strategien) |

### Belohnungen (`domain/`)

| Klasse | Verantwortung | Rolle |
|---|---|---|
| `Rewards` | Auslage eines gesicherten Raums: öffnen, jede Wahl genau einmal abrechnen, schliessen | Fassade; Information Expert (Zustand der Auslage) |
| `OfferGenerator`, `UpgradeRoller` | Erzeugt und bepreist die Angebote; zieht Upgrades nach Seltenheitsgewicht | Simple Factory; Pure Fabrication |
| `Offer` | Angebot als Wertobjekt; `possibleFor(Player)` beantwortet, ob die Figur es noch nehmen kann (der Preis zählt dabei nicht), `affordableFor(Player)`, ob ihr Schrott reicht; `reward()` ist der einzige Verteiler von der Angebotsart zur Belohnung; die Dienstangebote tragen Titel und Wirkung als Spalten von `Offer.Type` | Wertobjekt |
| `Reward` (versiegelt) mit `InstallUpgrade`, `EquipWeapon`, `RaiseWeaponLevel`, `GrantMedkit`, `Heal`, `GrantEnergy`, `GrantScrap`, `RandomUpgrades` | Wirkung einer Belohnung; `grant` = `refusedBy`, `applyTo`, `announce` | Schablonenmethode; Komponente und Blätter des Kompositums |
| `Reward.Bundle` | Mehrere Belohnungen als eine (Vorräte, zwei Schreingewinne); meldet selbst | Kompositum |
| `ShrineDeal`, `Sacrifice` | Schreinhandel als Zeile mit Opfer und verfluchtem Upgrade als Spalten; Opfer mit Null-Objekt `NONE` | Datentabelle; Strategie mit Null-Objekt |
| `Item`, `Rarity`, `EvolutionRecipe`, `Weapon`, `Synergy`, `DiverClass`, `MetaBonus` mit `MetaBonusBuilder` | Kataloge mit Spalten; dauerhafte Verstärkungen | Datentabelle; Erbauer |

### Anwendung (`application/`)

| Klasse | Verantwortung | Rolle |
|---|---|---|
| `GameService` | Einziger Einstieg der Oberfläche: Tauchgang beginnen, fortsetzen, Schritt, Raumwahl, Angebote, Ereignisse eines Bildes entnehmen, sichern, Ergebnis verbuchen, freischalten; entscheidet, wann gesichert und verbucht wird | Controller (GRASP) |
| `SaveKeeper` | Verwahrt Profil und Spielstand im Repository, hält den zuletzt gesicherten Spielstand und macht Ein- und Ausgabefehler zu Meldungen für die Oberfläche | Verwahrer des Memento |
| `ProgressRules`, `ProgressLedger` | Belohnungsregeln als reine Funktionen (etwa `killCredit` für die Erfahrung aus Abschüssen); Verbuchen im Profil (Kerne, Erfahrung, Meisterschaft, Erfolge) | Pure Fabrication |
| `RunStart`, `ProfileTransitions` | Startprüfung und Startwerte eines Tauchgangs, Seed des Tagestauchgangs; Übergänge des Profils über `ProfileBuilder` | Pure Fabrication |
| `Profile`, `Unlock`, `Gear`, `CosmeticSlot` | Besitzregeln des Profils (`Profile.owns(…)` für Klasse, Fähigkeit, Waffe, Upgrade und Aussehen); Katalog und Kennungsschema der Freischaltungen mit Abfragen wie `Unlock.weapon()`, `module()` und `item()`; Ausrüstung; Kennungen des Aussehens | Information Expert |
| `Achievement`, `AchievementCondition` | Erfolge mit je einer Bedingung als Lambda | Strategie |
| `Career`, `SkillTree`, `TreeBlueprint`, `UnlockCatalog` | Talente, Bäume (Öffnungsbedingung je Baum als `TreeGate`) und Freischaltungen | Information Expert; Kontext der Strategie `TreeGate`; Erbauer; Creator |
| `GameRepository` | Speichervertrag für Profil und Spielstand | Port |

Der Spielstand eines Raumeingangs ist ein Memento: `RunCheckpoint` (`domain/RunCheckpoint.java`) ist das unveränderliche Memento, `GameRun` der Urheber (hält ihn beim Raumeintritt fest und stellt mit `restore(…)` wieder her; herausgegeben über `RunView.checkpoint()`), `SaveKeeper` (hält den zuletzt gesicherten Spielstand) und `GameRepository` (speichert ihn) verwahren es, ohne es zu deuten: Ob ein geladener Spielstand gilt, prüft `SaveKeeper` mit einer Wiederherstellung zur Probe durch `GameRun.restore(…)`. Wann gesichert und wann der Spielstand entfernt wird, entscheidet `GameService`.

### Persistenz (`infrastructure/`)

| Klasse | Verantwortung | Rolle |
|---|---|---|
| `FileGameRepository` | Setzt `GameRepository` auf zwei Properties-Dateien um und legt nur die Reihenfolge fest | Adapter |
| `SaveFiles` | Sichere Datei-E/A: Grössengrenze, Formatstempel, Schreiben über Zwischendatei, Sicherungskopie | Pure Fabrication |
| `PropertyReader` | Typisierte Lesearten mit eigener Nachsicht | Pure Fabrication |
| `ProfileCodec`, `CheckpointCodec`, `CareerCodec`, `SettingsCodec` | Abbildung Profil, Spielstand, Talente und Einstellungen auf Einträge im Format 3 und zurück | Data Mapper |
| `LegacyProfile`, `LegacyCheckpoint` | Übertragen der Formate 1 und 2 ins heutige Format | Data Mapper (`LegacyProfile`); Pure Fabrication (`LegacyCheckpoint`) |

### Klang (`infrastructure/`, `infrastructure/music/`)

| Klasse | Verantwortung | Rolle |
|---|---|---|
| `AudioSystem` | Übersetzt Ereignisse in Klänge und den Spielzustand in Musik | Fassade |
| `EventSounds` | Zuordnung Ereignis zu Klangname | Pure Fabrication |
| `MusicDirector` | Wählt rein lesend Stück, Intensität, Dämpfung und Tempo | Pure Fabrication |
| `MusicEngine` | Bordaudio: Überblendung (`Soundtrack`), Master mit Tiefpass und Begrenzer (`MasterBus`), Klangmischer (`SoundMixer`), Ausgabe (`AudioOutput`) | Fassade |
| `Scores` mit `TitleScore` bis `EndingScore`, `Song`, `SongPlayer` mit `TrackVoices` | Katalog der elf Stücke; Partitur, die ihre Stimmen anlegt; Wiedergabe, die die Stimmen jeder Spur ohne Fallunterscheidung nach Spurart anschlägt und rechnet (`SynthTrackVoices`, `DrumTrackVoices`) | Creator (`Song`); Strategie (`SongPlayer` als Kontext, `TrackVoices`) |
| `DrumSound` mit 13 Instrumenten (`KickDrum`, `SnareDrum`, `HiHat` …) | Klangrezept einer Schlagzeugart in festem Ablauf; `create` als Fabrik | Schablonenmethode; Simple Factory |

### Darstellung (`ui/render/`, `ui/art/`, `ui/pixel/`, `ui/gui/`)

| Klasse | Verantwortung | Rolle |
|---|---|---|
| `WorldRenderer` | Reihenfolge der Zeichenschritte, Uhr des Renderers | Fassade |
| `RoomPropPainter`, `HazardPainter`, `ProjectilePainter`, `TelegraphPainter`, `BeamPainter`, `WaterPainter`, `LootPainter` … | Je eine Ebene der Welt | – |
| `ActorPainter` mit `EnemyPainter`, `PlayerPainter` | Figuren zeichnen | Fassade |
| `FixturePainters` mit sechs `FixturePainter` (`ConveyorPainter`, `FanPainter`, `VentPainter`, `PressPainter`, `LaserPainter`, `ConsolePainter`) | Raumtechnik in vier Durchläufen | Simple Factory; Strategie |
| `EventEffects` mit `EventReaction` und acht Gruppen (`HitFeedback`, `KillFeedback`, `MovementFeedback`, `AbilityFeedback`, `ProgressFeedback`, `BossFeedback`, `RoomFeedback`, `MachineFeedback`) | Verteiltabelle Ereignisart zu Reaktion | Strategie |
| `Effects`, `HudRenderer` | Partikel und zeitgesteuerte Effekte; HUD aus `HudElement`en | Fassade |
| `Frame`, `PostProcess`, `Gui` | Framebuffer; Nachbearbeitung; Bordsystem-Oberfläche | Fassade |
| `EnemyArt`, `DiverArt`, `RoomArt` mit `RoomArtBuilder`, `PropArt`, `IconArt` | Prozedurale Pixel-Art; `RoomArtBuilder` malt ein Raumbild in fester Folge der Malschritte aus einem Zufallsstrom | Fassade; `EnemyArt` und `IconArt` zugleich Kontext der Strategien `EnemyDrawing` und `Drawing`; Pure Fabrication (`RoomArtBuilder`) |

### Oberfläche (`ui/`)

Die Bildschirme sind ein State-Muster: `ScreenFlow` ist der Kontext, `Screen` der Zustand, die 16 Bildschirmklassen sind die konkreten Zustände.

| Klasse | Verantwortung | Rolle |
|---|---|---|
| `GameWindow` | JavaFX-Hülle: baut Fenster und Mitarbeiter, bietet den Bildschirmen seine Dienste (`ScreenServices`), leitet die Einstiege für Start und Oberflächenprüfung weiter | Fassade |
| `ScreenFlow` | Bildschirmzustand des Fensters: aktueller Bildschirm, sofortige Wechsel (`ScreenNavigation`), Zeichnen des aktuellen Bildschirms | Kontext des State |
| `Screen` | Schnittstelle eines Bildschirms: `draw`, `escape`, `key` und Abfragen, wie er Musik, Hintergrund und Eingabe beeinflusst; die `default`-Methoden gelten für die Menüs ausserhalb des Tauchgangs | State |
| 16 Bildschirmklassen (`TitleScreen`, `LoadoutScreen`, `PauseScreen`, `RouteScreen`, `RewardScreen` … `PlayScreen`) | Je ein Bildschirm zeichnet sein Bordsystem und führt Escape und seine Tasten aus; `PlayScreen` ist das laufende Spiel ohne Bordsystem | konkreter Zustand |
| `Screens` | Erzeugt jeden Bildschirm einmal je Fenster und ordnet jeder `ScreenId` ihren Bildschirm zu (erschöpfender `switch`) | Simple Factory |
| `ScreenNavigation`, `ScreenServices` | Die zwei Rollen, über die ein Bildschirm den Bildschirm wechselt bzw. Dienst, Tauchgang, Grafikbank und Meldungen erreicht; umgesetzt von `ScreenFlow` bzw. `GameWindow`. Auch die Hilfsklassen der Bildschirme nehmen nur diese Rollen, etwa die Angebotskarten (`OfferCards`) | Indirection |
| `WindowInput`, `KeyRouter`, `KeyContext` | Rohe JavaFX-Eingaben der Szene annehmen; eine Taste verteilen (Fensterkürzel, Escape, Bordsystem, Taste des Bildschirms); Empfänger von `escape` und `key` (Bildschirmwechsel, Tauchgang, Dienst) | Pure Fabrication; Parameterobjekt |
| `RunSession`, `FrameLoop` | Hält den laufenden `GameRun` für die Oberfläche (Start, Fortsetzen, nächster Durchlauf, Weg zum Ergebnis); Ablauf eines Bildes | Pure Fabrication |

Ablauf eines Bildschirmwechsels: `WindowInput` gibt eine gedrückte Taste an `KeyRouter`. Dieser behandelt Fensterkürzel selbst und überlässt Escape und die übrigen Tasten dem aktuellen Bildschirm (`ScreenFlow.current().escape(…)` bzw. `key(…)`). Der Bildschirm ruft einen Wechsel aus `ScreenNavigation` auf, etwa `pause()`. `ScreenFlow` bereitet den Zielbildschirm wo nötig vor (frischer Entwurf, Reiter), setzt in der privaten Methode `setScreen` die neue `ScreenId`, vergisst Tasten und Fokus und stellt den Mauszeiger um. Der Wechsel wirkt sofort, auch mitten im Zeichnen; `FrameLoop` zeichnet ab dem nächsten Bild den neuen Bildschirm. Knöpfe im Bordsystem lösen denselben Wechsel aus dem Zeichnen heraus aus (`navigation.play()`), `RunSession` öffnet Level-Up und Ergebnis über die benannten Wechsel `ScreenFlow.levelUp()` und `ScreenFlow.showOutcome()`. Diagramm [12-navigation](diagrams/12-navigation.svg).

## Entwurfsmuster

| Muster | Umsetzung | Nutzen |
|---|---|---|
| State | `Brain` als Kontext, `BrainState` mit sieben Zuständen (`SpawningState` … `HiddenState`); `ScreenFlow` als Kontext, `Screen` mit 16 Bildschirmklassen (`TitleScreen` … `PlayScreen`) | Kampfzyklus und Bildschirme ohne `switch` über die Zustandskennung (Hintergrund je Bildschirm: siehe «Bekannte Grenzen») |
| Strategie | `EnemyBehavior` (28: 23 Gegnerarten, 5 Wächter; mit Haken und Abfragen je Art); `BossAttack` (46 Muster); `AbilityEffect` (8); `FixtureMechanism` (5); `FixturePainter` (6); `ConsoleEffect` (4 Konstanten); `HazardRhythm`; `Sacrifice`; `EventReaction`; `EnemyDrawing` (28 Gegnerzeichnungen als Methodenverweise); `Drawing` (Symbole und kleine Grafiken); `FurniturePicker` (Möbelwahl je Raumthema); `HelmetStyle` (4 Helmformen); `TrackVoices` (Stimmen einer Spur, Kontext `SongPlayer`); `Notation.StepMapper` (Begleitfiguren, Kontext `Accompaniment`); `AchievementCondition`; `TreeGate` | Neue Gegner, Muster und Fähigkeiten ohne Änderung an `GameRun` |
| Schablonenmethode | `Brain.update` (final) mit Haken; `BossBrain` mit fester Hakenfolge; `Reward.grant`; `DrumSound` | Fester Ablauf, Unterschiede an benannten Stellen |
| Simple Factory | `EnemyBehaviors.of`, `EnemyFactory`, `AbilityEffects`, `OfferGenerator`, `FixturePainters`, `DrumSound.create`, `Screens` | Erzeugungswissen an einer Stelle; erschöpfender `switch` vom Compiler geprüft |
| Fassade | `GameRun` (Kommandos) und `RunView` (Abfragen); `Combat`, `Arsenal`, `Rewards`; `RoomGenerator`; `WorldRenderer`, `ActorPainter`, `Effects`, `HudRenderer`, `Gui`, `Frame`, `PostProcess`; `SubmarineScene`; `MusicEngine`, `AudioSystem`; `EnemyArt`, `DiverArt`, `RoomArt`, `PropArt`, `IconArt`; `GameWindow` | Öffentlicher Vertrag bleibt, Teilsystem dahinter ist geteilt |
| Controller (GRASP) | `GameService` | Ein Einstieg je Systemoperation |
| Memento | `RunCheckpoint`, Urheber `GameRun`, Verwahrer `SaveKeeper` und `GameRepository` | Raumeingang sichern und wiederherstellen |
| Port/Adapter | `GameRepository` / `FileGameRepository` | Speicher austauschbar, Speicher im Arbeitsspeicher für Tests |
| Data Mapper | `ProfileCodec`, `CheckpointCodec`, `CareerCodec`, `SettingsCodec`; `LegacyProfile` für die Formate 1 und 2 | Dateiformat getrennt vom Modell |
| Kompositum | `Reward.Bundle` | Bündel aus Einzelbelohnungen |
| Null-Objekt | `Sacrifice.NONE`, `MetaBonus.NONE`, `FixtureMechanism.NONE`, `EventReaction.NONE`, `GameService.CareerReport.NONE` | Sonderfälle ohne `null` |
| Erbauer | `RoomDraft`, `MetaBonusBuilder`, `ProfileBuilder`, `TreeBlueprint`, `InputFrame.Builder` | Viele Komponenten, unveränderliches Ergebnis |
| Datentabelle statt Verzweigung | `EnemyKind`, `Affix`, `Rarity`, `Item`, `Weapon`, `SectorProfile`, `AttackRotation`, `HordeMix`, `PlatformTemplate` | Varianten unterscheiden sich nur in Daten |
| Ereignisliste mit Abholung (kein Beobachter) | `EventLog` sammelt die `GameEvent` des Tauchgangs; `FrameLoop` entnimmt sie je Bild über `GameService.drainEvents()` und gibt jedes an `WorldRenderer` (Verteiltabelle in `EventEffects`) und an den Ton weiter | Die Regeln kennen ihre Leser nicht, niemand meldet sich an; Effekte und Ton wirken nicht auf die Regeln zurück |
| Wertobjekte | Records: `RoomPlan`, `RunSetup`, `RunCheckpoint`, `StatSheet`, `Offer`, `Profile` | Unveränderlichkeit, einfache Tests |
| Zwischenspeicher | `SpriteBank`; `SpriteCache` hinter `PropArt` und `IconArt` | Grafik nur einmal malen |

## Architekturentscheidungen

### ADR-01 · JavaFX und eigene Domäne (unverändert)
JavaFX liefert Fenster, Controls, Eingaben und Audio. Die Spielregeln bleiben eigenes, direkt testbares Java. Alternativen wie LibGDX, Godot oder Unity würden die Java-/Framework-Vorgaben verletzen.

### ADR-02 · Fester Simulationsschritt, Trefferpause und Zeitlupe in der UI
`FrameLoop` sammelt mit `SimulationClock` reale Zeit und lässt über `GameService.step` den Tauchgang (`GameRun.update`) in Schritten von 1/120 s rechnen; ein Bild ist auf 100 ms begrenzt. Trefferpausen (35–70 ms) und Zeitlupe (Bossniederlage, eigener Tod) sind reine Präsentation: Die UI speist in dieser Zeit weniger Simulationszeit ein; die Regeln bleiben unverändert.

### ADR-03 · Checkpoint am Raumeingang (erweitert)
Gespeichert werden Seed, Zyklus, Druckstufe, Route, Klasse, Waffe mit Stufe, Modul, Ressourcen, Module, Kerne, Notfallkapsel, Tiefenrausch und Integritätsopfer. Gegner und Geschosse werden beim Laden aus dem Raumplan rekonstruiert. `GameRun.restore` lässt alle Werte von `CheckpointValidator` prüfen und lehnt Manipulationen ab.

### ADR-04 · Dateiformat 3 mit Migration
Zwei Properties-Dateien, atomar geschrieben. Format 1/2 wird gelesen: Profilfortschritt skaliert, alte Freischaltungen übernommen, Raum-Sicherungen bestmöglich in dieselbe Sektion übertragen; das Original bleibt als `.bak`. Profil und Checkpoint sind keine gemeinsame Transaktion.

### ADR-05 · Ereignisse für Rückmeldung (erweitert)
55 Ereignisarten (Treffer, Krit, Block, Explosion, Boss-Auftritt, Phasenwechsel, Raumtechnik …). Pro Bild entnimmt die UI alle Ereignisse über `GameService.drainEvents()`; Renderer und Audio werten sie getrennt aus.

### ADR-06 · Generator mit festen Wächtern und variabler Geometrie
Vier Sektionen à sechs Positionen; Wächter an 5, 11, 17 und die Brücke an 24, Werkstätten danach. Sonderräume (Elite, Schwarzmarkt, Kapelle, Versorgung) werden pro Sektion gemischt. Seed und Abzweig bestimmen Thema, Breite (1–1,75 Bildschirme), Laufstege aus Vorlagen, Wellen nach Bedrohungsbudget, Gefahren und Kisten.

### ADR-07 · Software-Pixel-Pipeline statt Bildplatten (neu)
Die Welt wird in einen 480 × 270 Framebuffer gezeichnet (Farb- und Leuchtebene), mit einer Lichtkarte in halber Auflösung multipliziert, die in 9 Stufen quantisiert und per Bayer-Matrix gerastert wird. Bloom entsteht aus der Leuchtebene. Das fertige Bild wird einmal pro Bild in ein `WritableImage` geschrieben und ohne Glättung skaliert. Vorteile: pixelgenauer Look, dynamisches Licht, volle Kontrolle, ohne JavaFX testbar, ≈2 ms pro Bild. Nachteil: Zeichenfunktionen werden selbst gepflegt.

### ADR-08 · Prozedurale Pixel-Art in Java (neu)
Figuren, Gegner, Räume, Symbole und Effekte werden beim Start aus Grundformen gemalt (Kugelschattierung, Konturen, Skelettposen mit Zweigelenk-Kinematik). Dadurch sind Garderobe und Waffen frei kombinierbar, die Grafik ist reproduzierbar und versionierbar, und es entstehen keine Lizenzfragen. Der frühere Mischstil (ImageGen-Platten, Blender-Renderings) ist abgelöst; die Quellen bleiben in `art-source` und der Git-Historie.

### ADR-09 · Menüs als Bordsysteme im Framebuffer (geändert in 1.1)
In 1.0 waren Menüs JavaFX-Controls mit CSS über der Pixelfläche; sie wirkten wie ein Fremdkörper. Seit 1.1 zeichnet ein eigenes Immediate-Mode-GUI (`ui.gui.Gui`) alle Menüs, Karten und Regler in denselben 480 × 270 Framebuffer: Schottplatten, Terminals, Hologramm-Karten, Kamerabilder der nächsten Räume. Maus und Tastatur werden gesammelt und einmal pro Bild ausgewertet; Pfeiltasten wandern räumlich zum nächsten Element. Vorteile: einheitlicher Pixel-Look, Menüs wirken wie Teil des U-Boots, keine Abhängigkeit von Schriftdateien, Menüs laufen mit der Spielschleife. Nachteil: Layout und Bedienelemente werden selbst gepflegt. Controller rufen weiterhin nur Anwendungsfälle und öffentliche Domänenaktionen auf.

### ADR-10 · Raumtechnik als Aggregat-Mitarbeiter (neu in 1.1)
Förderbänder, Dampfdüsen, Turbinenwind, Pressen, Lasergitter und Notschalter sind `Fixture`s im `GameRun`. `Fixture` kennt nur Art, Lage und Takt (`FixtureCycle`); `Machinery` führt die Anlagen in Listenreihenfolge und überlässt die Wirkung je Anlagenart einer Strategie (`FixtureMechanism` mit `Conveyor`, `Fan`, `Vent`, `Press`, `LaserMechanism`), den Effekt eines Notschalters `ConsoleEffect`. Anlagen-Treffer nutzen die Quelle `MACHINE`, die die Panzerung von Wächtern durchschlägt und ihren Kern kurz freilegt. So werden Bossarenen interaktiv, ohne die Bossverhalten anzufassen. Der Generator verteilt Anlagen aus einem eigenen Zufallsstrom.

### ADR-11 · Schwärme: räumliches Raster, Hordenkontingente und Explosionswarteschlange (neu in 1.2)
Hunderte Gegner gleichzeitig verlangen, dass keine Abfrage über alle Gegner läuft. `EnemyGrid` teilt den Raum in Zellen von 160 Einheiten und wird pro Schritt einmal aufgebaut; Nahkampf, Geschosse, Explosionen, Kettenblitze, Zielsucher und Horden-Werkzeuge fragen nur Zellen in Reichweite ab. Treffer werden in Spawn-Reihenfolge geliefert, damit Zufallszüge und damit ganze Tauchgänge deterministisch bleiben. Schwärme stehen als `RoomPlan.Horde` je Welle im Raumplan; `HordeSpawner` lässt sie schubweise bis zu einer Obergrenze gleichzeitiger Gegner nachströmen, eine Welle endet erst, wenn auch ihr Kontingent besiegt ist. `BlastQueue` hinter der Fassade `Combat` wertet Explosionen über eine Warteschlange aus: Kettenreaktionen laufen iterativ statt rekursiv und höchstens 160 pro Schritt. Die Darstellung begrenzt Funken, Trümmer, Lichter und Trefferpausen pro Bild. Gemessen: mit 200–299 lebenden Gegnern ≈ 2,2 ms Zeichenzeit und 0,06 ms Simulation pro Bild (`./gradlew swarmBench`).

### ADR-12 · Laufbahn in der Anwendungsschicht, Wirkung als Wertobjekt in der Domäne (neu in 1.3)
Ränge, Punkte, Skill-Bäume und Waffenmeisterschaft sind Anwendungswissen über mehrere Tauchgänge: `Career` (Erfahrung, gekaufte Knoten) steckt im `Profile`, `SkillTree` beschreibt Bäume und Knoten samt Öffnungsbedingung. Die Domäne kennt nur das Ergebnis: `MetaBonus` ist ein unveränderliches Wertobjekt mit Faktoren und Startvorteilen, das die Anwendungsschicht beim Start aus der Laufbahn berechnet (`RunStart`) und über `RunSetup` an `GameRun` gibt. `StatSheet` wendet es an; Startvorteile setzt `CareerStart` am ersten Raumeingang, und `GameRun` nimmt sie in die Sicherung auf. Erfahrung wird wie Abschüsse und Kerne inkrementell verbucht (`ProgressLedger`), damit auch abgebrochene Tauchgänge zählen. So bleibt die Domäne ohne Wissen über Profile oder Speicherung testbar.

### ADR-13 · Eskalation und Bedrohungen im Raumplan (neu in 1.4)
Das Endgame entsteht vollständig im Generator und im Aggregat, ohne neue Schichten. `RoomGenerator.escalation(cycle, depth)` ist eine reine Funktion der Raumnummer über alle Zyklen (Formeln in `Escalation`). Sie treibt Schwarmfaktor (`surge`), Raumbreite, Wellenzahl, Kerngegner, Elite-Anteil und die Mischung aller Decks. Die `Threat` eines Raums steht im `RoomPlan` und wird wie Raumzustände aus einem eigenen Zufallsstrom gewählt; bestehende Räume ohne Eskalation bleiben dadurch bitgleich. Was die Bedrohung verändert, liegt beim Generator (Zusammensetzung der Wellen und Schwärme) und bei den Laufzeitregeln (`ThreatRules`: Panzer, Kolossgrösse, Schwarmintegrität, Regeneration, Einschläge). `Threat.prepared(Player)` beantwortet für die Routenwahl, ob ein Build passt (Regeln in `BuildReadiness`), ohne dass die Oberfläche Spielregeln kennt. Gegnerzahlen sind doppelt begrenzt: höchstens 1600 lebende Gegner und 650 feindliche Geschosse. Gemessen mit über 1000 lebenden Gegnern: ≈ 3,9 ms Zeichenzeit und ≈ 0,9 ms Simulation pro Bild.

### ADR-14 · Lanzen, Strahlen und Entfesselungen als Domänenobjekte (neu in 1.4)
Bullet-Hell-Muster brauchen Vorwarnungen, die länger leben als ein Gegnerzustand. `Lance` ist eine Warnlinie mit Ablaufzeit, die `LanceLauncher` danach als Geschoss abfeuert. `Beam` ist eine Strecke, die eine Bossstrategie pro Schritt setzt und selbst auf Treffer prüft. Die Darstellung liest beide nur. Bossmuster laufen im Kampfzyklus von `Brain`: Jedes Muster ist eine eigene Klasse, die `BossAttack` umsetzt; `BossBrain` schlägt sie über den Mustercode `pattern` am Gegner nach, Zwischenwerte liegen in `step`, `clock`, `aux` und `burst` am Gegner. Erlernbare Gegenspiele laufen über bestehende Wege: der Notschalter über `Machinery`, Torpedos über `Ballistics`, der Anker über die Figur. Entfesselungen und Grenzbrecher sind gewöhnliche `Item`s. Rezept und Seltenheit `MYTHIC` liegen im Enum, ihre Wirkung an den bekannten Stellen in `StatSheet`, `Combat` und `Arsenal`. Spielstände brauchen dafür kein neues Feld, nur die Prüfung der Höchststufe kennt den Grenzbrecher.

### ADR-15 · Oberflächenebene in doppelter Auflösung (neu in 1.5)
Bis 1.4 zeichneten Welt, HUD und Menüs in denselben 480 × 270 grossen Framebuffer. Mit Eskalation, Bedrohungen und Entfesselungen wurde die Oberfläche zu eng. Jetzt rendert `WorldRenderer` zuerst die Pixelwelt samt Licht und Nachbearbeitung in 480 × 270. `compose()` überträgt sie per `Frame.upscale` als 2 × 2-Blöcke auf eine zweite Ebene in 960 × 540. Darauf zeichnen `HudRenderer`, Schadenszahlen, Tastenhinweise und alle `Gui`-Bildschirme im feinen Raster. `PixelView` zeigt nur noch diese Ebene; Mausziele der Welt werden durch den Faktor geteilt, und der Röhrenfilter folgt weiter den Zeilen der Pixelwelt. Domäne, Licht und Effekte bleiben unverändert. Die Kosten sind gering, gemessen ≈ 0,2 ms mehr pro Bild.

### ADR-16 · Soundtrack zur Laufzeit synthetisiert (neu in 1.6)
Ein Soundtrack aus WAV-Dateien hätte bei zehn Stücken von ein bis anderthalb Minuten über 100 MB gekostet. JavaFX kann `AudioClip`s während der Wiedergabe weder überblenden noch in der Lautstärke ändern, und komprimierte Formate laufen in JavaFX nicht lückenlos als Schleife. Deshalb erzeugt `MusicEngine` die Musik selbst. Ein eigener Thread schreibt 16-Bit-Stereo mit 44,1 kHz über Java Sound (`SourceDataLine`, Modul `java.desktop`, bereits Teil der Laufzeit). Das Spiel braucht dafür keine neue Bibliothek.

Aufbau:
- Partituren in einer kleinen Notenschrift (`Notation`): Melodien als Tracker-Zeilen, Harmonie als Akkordsymbole, Begleitung (Flächen mit Stimmführung, Bass, Arpeggio, Akkordschläge) daraus abgeleitet.
- `SongPlayer` sequenziert die Noten und verwaltet die Stimmen (`SynthVoice`: PolyBLEP-Oszillatoren, Zustandsvariablenfilter, FM, Formanten; `DrumSound` mit 13 Instrumenten: synthetisches Schlagzeug).
- Raumklang: Ping-Pong-Echo und ein Hall aus einem Feedback-Delay-Netz.
- Jede Stimme hat eine Intensitätsschwelle. Schichten wechseln nur auf Taktgrenzen.
- `MusicEngine` überblendet Stücke und regelt über einen Tiefpass im Master die Unterwasserdämpfung, ein Begrenzer verhindert Übersteuerung.

Auch alle Spielklänge laufen seit 1.6 durch diesen Thread. JavaFX-`AudioClip`s spielen höchstens 16 Klänge zugleich und reihen weitere in eine unbegrenzte Warteschlange. Diese durchsucht `play()` bei jedem Aufruf linear im Spiel-Thread. Im Endgame mit tausenden Ereignissen pro Sekunde verstummte so der Ton, und das Spiel ruckelte zunehmend. `SoundMixer` ersetzt sie:
- Die Klänge liegen als Abtastwerte im Speicher (`SoundBank`).
- Zwischen den Threads liegt eine begrenzte Ein-Erzeuger-Warteschlange.
- Der Mischer hat 24 Stimmen, höchstens drei Kopien je Klang und verdrängt die ältesten.
- Überlast wird verworfen statt gestaut, ein verspäteter Klang wäre schlimmer als ein fehlender.

Klänge umgehen den Unterwasserfilter und die Musiklautstärke; der Begrenzer schützt die Summe. Fällt das Ausgabegerät weg, öffnet der Thread es nach zwei Sekunden neu.

`MusicDirector` übersetzt den Spielzustand rein lesend in Stück, Intensität, Dämpfung und Tempo. So ist die Musikregie ohne Ausgabegerät testbar. Der Render-Thread teilt nach dem Aufbau eines Stücks keinen Speicher mehr zu. Eine Aufnahme ohne Ausgabegerät (`MusicEngine.offline()`) dient Tests, `musicRender` und dem Demo-Video. Kosten: 28- bis 53-fache Echtzeit auf einem Kern, also etwa 2–4 % Last.

### ADR-17 · Deckung und Phasensperre für Bosskämpfe (neu in 1.7)
Mit gestapelten Upgrades, Krits und Evolutionen machen Builds im späten ersten Durchlauf tausende Schaden pro Sekunde. Der Lotse fiel dadurch nach 8–27 Sekunden, seine Muster sah man kaum. Mehr Leben hätte nur schwache Builds bestraft. Deshalb begrenzt der Kampf nicht das Leben, sondern den Schaden pro Zeit:
- **Phasensperre** (alle Bosse): Ein Treffer über `Combat.hitEnemy` wird an der Grenze der laufenden Phase abgeschnitten (`Boss.limitDamage` mit `Boss.phaseFloor`, gerufen aus `DamageFactors`). Die nächste Phase beginnt im nächsten Schritt.
- **Deckung** (`EnemyKind.guarded()`, derzeit der Lotse): Ein Kontingent `Enemy.guard` legt fest, wie viel Schaden noch durchdringt; `CaptainGuard` füllt es auf.
  - Ausserhalb der Erholung füllt es sich langsam auf höchstens 1,2 % des Lebens.
  - Beim Öffnen eines Fensters (Erholung, Betäubung) springt es auf 3 bzw. 5 % und wächst bis 6 %.
  - Was darüber hinausgeht, prallt ab („GEBLOCKT“).
  - Eigene Torpedos und Anlagen (`Source.MACHINE`) schlagen durch und belohnen das Mitdenken.

Die Bossstrategie bekommt dafür zwei neue Einstiegspunkte der Schablonenmethode: `tick` (jeder Schritt, für Deckung und Zeitgeber) und `phaseChanged`. Der Lotse nutzt `phaseChanged`, um zu verschwinden (Zustand `HIDDEN`) und eine Ankerkette auszulösen. Seine neuen Muster sind Kombinationen vorhandener Domänenobjekte: Lanzen mit Warnlinie, Geschossringe und ein Teleport mit Kreiswarnung. So brauchen Darstellung und Ballistik keine Änderung. Messung ohne Fenster: Gegen unendlichen Schaden hält der Lotse 65 s (Entdecker 49 s), Testspieler-Kämpfe dauern 58–79 s.

### ADR-18 · Überarbeitung des Entwurfs ohne Verhaltensänderung (M3)
Für den dritten Meilenstein wurde der Code in kleine kohäsive Klassen mit kurzen Methoden, benannten Konstanten und benannten Mustern zerlegt. Das Verhalten blieb bitgenau gleich; nachgewiesen mit dem Golden-Master-Netz und einem Bytecode-Vergleich (siehe [TESTSTRATEGIE.md](TESTSTRATEGIE.md)). Die einzelnen Entscheide stehen mit Ausgangslage, Begründung und verworfener Alternative in [ENTWURFSENTSCHEIDE.md](ENTWURFSENTSCHEIDE.md).

## Verantwortlichkeiten

| Klasse | Verantwortung | Bewusst nicht zuständig |
|---|---|---|
| GameRun | Kommandos; Reihenfolge von Schritt, Raumeintritt, Raumabschluss und Wiederherstellung; Besitz von Raum, Phase, Zufallsstrom, Kennungen, Spielstand | Abfragen (`RunView`), Regeln der Mitarbeiter, Dateien, Controls, Grafik |
| RunView | Abfragen zum Zustand des Tauchgangs, im Moment des Aufrufs gelesen | Kommandos, eigener Zustand |
| Player | Verbund der sechs Zustandsteile; Übergänge über mehrere Teile | Bewegung, Angriff, Schaden |
| PlayerMotor / Arsenal | Bewegung bzw. Angriffe und Fähigkeiten der Figur | Gegnerlogik |
| Ballistics / Loot / Rewards | Geschosse, Beute, Auslage und Abrechnung | Eingaben, Wirkung einer Belohnung (`Reward`) |
| Combat | Einstieg für Schaden; Rechnung bei `EnemyHit`, `DamageFactors`, `PlayerHurt`, `BlastQueue` | Eingaben, Raumfolge |
| Brain + Unterklassen | Kampfzyklus (Gerüst) und Entscheidungen je Gegnerart | Animation |
| BrainState | Ein Schritt im jeweiligen Zustand | Was ein Haken tut (die Art) |
| BossBrain / BossAttack | Hakenfolge der Wächter; ein Angriffsmuster | Musterwahl (Gehirn des Bosses), Bewegung |
| RoomGenerator | Reproduzierbare Raumpläne aus Schritten in fester Folge | Laufzeitzustand |
| StatSheet | Abgeleitete Werte aus Klasse, Waffe und Modulen | Ressourcen |
| GameService | Systemoperationen; wann gesichert und verbucht wird; Freischaltungen | Trefferregeln, Verwahren von Profil und Spielstand (`SaveKeeper`), Dateiformate |
| FileGameRepository | Reihenfolge von Lesen, Schreiben, Migration | Schlüssel und Lesearten (Codecs), Menüablauf |
| WorldRenderer | Reihenfolge der Zeichenschritte | Regeln, Zeichnen der einzelnen Ebenen |
| GameWindow | JavaFX-Hülle, verteilt Bild, Takt, Tasten und Bildschirme an Mitarbeiter | Spielregeln |
| ScreenFlow / Screen | Aktueller Bildschirm und Wechsel; Zeichnen und Tasten je Bildschirm | Tauchgang (`RunSession`), Verteilung der Tasten (`KeyRouter`), Spielregeln |
| MusicDirector | Stück, Intensität, Dämpfung und Tempo aus dem Spielzustand | Klangerzeugung |
| MusicEngine / SongPlayer | Synthese, Sequenzer, Schichten, Überblendung, Ausgabe | Spielregeln |
| SoundMixer / SoundBank | Spielklänge mit fester Stimmenzahl und begrenzter Warteschlange | Auswahl der Klänge |

## Bekannte Grenzen

Was bewusst geblieben ist, je mit Grund:

- **Dateien über 300 Zeilen.** Elf Dateien liegen über der Richtgrösse von 300 Zeilen, drei davon über 500 (gemessen mit `python3 tools/kennzahlen.py`; Tabelle mit allen Kennzahlen in [ARCHITEKTUR_ANALYSE.md](ARCHITEKTUR_ANALYSE.md), Abschnitt 6). Keine Methode ist länger als 40 Zeilen. Jede der elf Dateien hat eine der folgenden Rollen:
  - *Fassade:* `GameRun` (641 Zeilen), `Gui` (567), `WorldRenderer` (417), `Frame` (412), `GameWindow` (339). Sie halten den öffentlichen Vertrag ihres Teilsystems, die Arbeit liegt bei den Mitarbeitern dahinter. In `Gui`, `Frame` und `GameWindow` sind die meisten Methoden höchstens drei Zeilen lang, und `Gui` und `Frame` bestehen zu mehr als der Hälfte aus Javadoc. `GameRun` bleibt die grösste Klasse der Domäne: Er hält die Mitarbeiter und legt die Reihenfolge von Schritt, Raumeintritt, Raumabschluss und Wiederherstellung an einer Stelle fest. Diese Klassen weiter zu teilen, hätte den Vertrag geändert, an dem Anwendung, Tests und Golden Master hängen.
  - *Datentabelle:* `Item` (573 Zeilen), `SectorProfile` (434), `Weapon` (317). Die Länge kommt aus der Zahl der Zeilen der Tabelle (ein Upgrade, eine Sektion, eine Waffe), nicht aus Logik; eine Teilung würde zusammengehörende Zeilen trennen.
  - *Kern-Entität:* `Enemy` (459 Zeilen). Zustand eines Gegners und seine Reaktionen; gut 40 % der Datei sind Javadoc, darunter die Tabelle im Klassenkommentar, die je Gehirn die Bedeutung der gemeinsamen Arbeitsfelder nennt.
  - *Controller:* `GameService` (345 Zeilen). Je Systemoperation eine kurze Methode mit Javadoc; gerechnet und verwahrt wird in den Klassen daneben.
  - *Zeichner:* `EnemyPainter` (304 Zeilen). Zeichnet einen Gegner in einer festen Folge kurzer Schritte; gut ein Viertel der Datei sind benannte Konstanten mit Javadoc, Lebensbalken und Animation sind schon ausgelagert. Vier Zeilen über der Richtgrösse waren kein Grund für eine weitere Teilung.
- **Typabfragen auf die Gegnerart in der Darstellung.** Die Mitarbeiter des Kampfs fragen keine einzelne Gegnerart mehr ab (siehe «Gegner»). Die Darstellung vergleicht dagegen weiter mit einzelnen Arten, etwa `EnemyRemains` (welche Arten sich auflösen statt zu zerbersten), `EnemyLights`, `ActorEmitters` und `KillFeedback`; ebenso `MusicDirector` für das Tempo im Kampf gegen die Prismenkaiserin. Diese Vergleiche wählen nur Farben, Lichter, Partikel und Tempo und liegen in den Schichten, die dieses Wissen besitzen; sie ändern keine Regel. Ein Zeichner je Gegnerart, wie `FixturePainter` für die Raumtechnik, wäre der nächste Schritt. In der Domäne bleiben einzelne Vergleiche mit einem bestimmten Wächter (`Boss`, `ReactorMeltdown`, `WaveGenerator`).
- **Angebotsart und Raumart als Typcode.** `Offer.Type` ist weiter ein Typcode: `Offer.reward()`, `Offer.possibleFor(Player)` und die Darstellung in `OfferPresentation` verzweigen darüber. Das Angebot bleibt ein Wertobjekt mit Gleichheit über alle Komponenten (siehe E-06 in [ENTWURFSENTSCHEIDE.md](ENTWURFSENTSCHEIDE.md)). Ebenso verzweigen die Schritte der Raumerzeugung (`LayoutGenerator`, `WaveGenerator`, `HordeGenerator`, `ObstaclePlacer`, `SalvagePlanner`) und `Rewards` mit `switch` über die Raumart `RoomPlan.Kind`: Je Schritt ist das ein Verteiler, dessen Zweige in fester Folge aus dem Zufallsstrom ziehen; eine Klasse je Raumart hätte diese Folge über viele Dateien verteilt.
- **Flaches Paket `domain`.** Alle 255 Dateien der Domäne liegen in einem Paket. Die Mitarbeiter lesen und schreiben paketinterne Felder von `GameRun`, `Enemy` und den Teilen von `Player` direkt; Unterpakete hätten diese Felder öffentlich gemacht oder für jedes einen Zugriff verlangt. Die Gliederung leisten stattdessen die Bereiche in «Aufbau je Bereich» und die Namen der Klassen.
- **Kapselung an der Paketgrenze, nicht an der Klassengrenze.** Nach aussen ist die Domäne dicht: Kein veränderliches Feld ist öffentlich, Oberfläche und Anwendung sehen nur Abfragen. Innerhalb des Pakets schreiben die Regelklassen die Felder der Entitäten direkt, auch über zwei Stufen (`player.melee.swing = …`, `player.supplies.salvage -= …`, `enemy.vx = …`). Die Zustandsteile `MeleeState`, `AbilityState` und `Protection` halten deshalb nur Werte und Abfragen; ihre Regeln liegen bei `ComboAttack`, `PlayerMotor` und `PlayerHurt`, und ihr Klassenkommentar sagt das. Auch der Kampfzustand der Gegner wechselt durch Zuweisung an `Enemy.state`; als Operation benannt sind nur die zusammengesetzten Wechsel `Brain.beginWindup`, `Brain.beginStrike`, `Brain.finishStrike`, `Enemy.stun` und `Enemy.expose`. Grund: Eine Methode je Zuweisung hätte an mehreren hundert Stellen die Reihenfolge von Gleitkomma-Zuweisungen und Zeitgebern berührt, die bitgenau gleich bleiben musste.
- **Arbeitsfelder und Mustercodes am Gegner.** `Enemy` hält fünf Arbeitsfelder (`aux`, `clock`, `step`, `burst`, `homeX`), deren Bedeutung je Gehirn wechselt (Tabelle im Klassenkommentar von `Enemy`). Angriffsmuster, Schrittmarke und Bossphase sind Zahlen (`pattern`, `step`, `phase`) mit benannten Werten je Gehirn (`WardenBrain.ANCHOR` …), und Zustand einzelner Wächter liegt in der gemeinsamen Klasse: `guard`, `exposedLast` und `blinkCooldown` nutzt nur der Lotse, `veiled` und `furious` nur die Prismenkaiserin. Grund: Gehirne und Muster sind zustandslos und je Art geteilt, aller Zustand hat genau einen Ort am `Enemy`; Tests und Golden Master lesen die Zahlen über die öffentlichen Abfragen (siehe E-03). Der Mustercode wird an genau einer Stelle zum Objekt (`BossBrain` schlägt ihn in der Tabelle `attacks()` nach). Ein Zustandsobjekt je Wächter wäre der nächste Schritt.
- **Klassen mit vielen Feldern.** `Projectile` hält den ganzen Flugzustand eines Geschosses, den die Erzeuger, `Ballistics` und `ProjectileHits` gemeinsam fortschreiben; einige Felder gelten nur für eine Geschossart (Zielsuche, Zuschnellen, Mine, Anker). `Patch` ist die flache Parameterliste eines Synthesizer-Klangs, nach dem Bau unveränderlich; der Golden Master liest jedes Feld einzeln. `SongPlayer`, `SynthVoice` und `OscillatorBank` halten Mischpuffer, Phasen und Hüllkurven je Stimme, die Erbauer ein Feld je Komponente ihres Produkts. Grosse Records wie `StatSheet`, `RunCheckpoint`, `MetaBonus` und `RoomPlan` sind Wert- und Speicherverträge, deren Konstruktoren Tests und Golden Master rufen.
- **Ereignisse mit Schlüsseltexten.** `GameEvent` trägt Unterarten als Text und Zahl: Die Ereignisart `MACHINE` unterscheidet Raumtechnik, Raumzustände und Bossmeldungen über Schlüssel wie `"VENT"`, `"CONSOLE"` oder `"EXPOSED"`, und der Betrag trägt je nach Art eine Ordnungszahl oder die Sektion. Die Domäne schreibt diese Schlüssel als Zeichenketten, Darstellung und Ton vergleichen sie zeichengenau (`MachineFeedback`, `EnemyMachineFeedback`, `EventSounds`). Aufgezählt sind sie im Javadoc von `GameEvent.Type`. Grund: Betrag und Text stehen in den Sollwerten des Golden Masters; benannte Konstanten für die Schlüssel wären ohne Risiko möglich und sind der nächste Schritt, eine getypte Unterart hiesse dagegen, den Record zu ändern.
- **`ConsoleEffect` als Klasse mit Konstanten.** Die vier Sektionseffekte der Notschalter sind Konstanten einer abstrakten Klasse mit privatem Konstruktor, keine Aufzählung. Der Golden Master zählt jede Aufzählung der Produktion gegen seine Tabellen (`TablesGoldenTest`); eine neue Aufzählung hätte das Netz geändert, das während der Überarbeitung unverändert bleiben musste.
- **Fassaden mit eigenem Rest und Rückverweisen.** `PostProcess` leitet Bloom, Farbstimmung und Vignette weiter und rechnet Aberration, Bildblitz und Welle selbst; `PropArt` malt die Versorgungskiste selbst. Jeder Rest ist kurze Pixelarithmetik ohne eigene Puffer. Bei den zerlegten Fassaden `Frame`, `Gui` und `Effects` kennen die Teile ihre Fassade: Der Zustand (Pixel und Clipping, Zeit und Fokus, Partikel) blieb in der Fassade, die Teile lesen und schreiben ihn über einen Rückverweis. Ebenso halten `RunSession`, `FrameLoop` und `KeyRouter` das konkrete `GameWindow`, das Meldungen, Ton und Bildschirmwechsel zwischen ihnen vermittelt. Die Bildschirme hängen dagegen nur an den Rollen `ScreenServices` und `ScreenNavigation`.
- **Hintergrund je Bildschirm.** Vier Abfragen von `Screen` bejaht je genau ein Bildschirm (`showsGame`, `showsTitle`, `showsMap`, `showsOutcome`); in der Sache fragen sie nach der Art des Bildschirms. `FrameLoop` wählt damit laufende Welt, Titelszene, Bootskarte, Siegesszene oder abgedunkelte Welt und das Mass der Abdunklung, `ScreenFlow` die Art der Meldungen, `KeyRouter` die Sperre der Tasten während der Siegesszene. Zeichnen, Escape, Tasten und Musikdämpfung liegen beim Bildschirm; den Hintergrund setzt weiter die Bildschleife zusammen, weil er zugleich am Stand des Tauchgangs hängt und Zeichner, Sitzung und Szenenuhr des Fensters braucht.
- **Lesen ist Regel, nicht erzwungen.** Dass die Oberfläche den Tauchgang nur liest und jedes Kommando über `GameService` schickt, ist eine Regel des Entwurfs: `GameService.start`, `resume` und `run` sowie `ScreenServices.run()` geben den `GameRun` mit seinen öffentlichen Kommandos heraus, und kein Test verbietet ihren Aufruf. Zeichner, HUD, Musikregie und Bildschirme bekommen den `GameRun` und rufen darauf nur `view()`; allein die Bedingungen der Erfolge bekommen die Lesesicht `RunView` selbst. Grund: Tests und Golden Master rufen die Kommandos direkt am `GameRun` und liegen in anderen Paketen; die Parameter aller Leser auf `RunView` zu verengen, ist der nächste Schritt.
- **Namen und Einstiege als Vertrag mit Tests und Golden Master.** Einige Dutzend Methoden und Konstanten haben in `src/main` keinen Aufrufer mehr oder leiten nur noch weiter. Sie bleiben, weil Tests und das Golden-Master-Netz sie rufen; ihr Javadoc sagt «Einstieg für die Tests» und nennt die Testklasse (etwa in `RoomGenerator`, `Painter`, `Notation` und `Arsenal`). Aus demselben Grund tragen einzelne öffentliche Namen keine Einheit (`StatSheet.MAX_AREA` ist ein Faktor, `GameRun.BREACH_TIME` eine Dauer in Sekunden; das Javadoc nennt sie). Sie zu ändern, hiesse die Prüfungen umzuschreiben, die die Verhaltensgleichheit belegen.
- **Startpunkt und Ton ohne Port.** `AbyssApplication` erzeugt den Dateispeicher, `GameWindow` den Ton (`AudioSystem`) selbst. Der Speicher liegt hinter dem Port `GameRepository`; für den Ton gibt es keinen Port, weil er in `application` liegen müsste, obwohl die Anwendung keinen Ton kennt. `ArchitectureTest` hält genau diese zwei Stellen fest (`onlyTheStartupWiresInfrastructure`), damit keine weitere dazukommt.
- **Reichweite des Architekturtests.** `ArchitectureTest` liest Importzeilen. Voll ausgeschriebene Typnamen im Code sieht er nicht (es gibt einzelne, alle in erlaubter Richtung), und Zyklen prüft er nur zwischen den vier Paketen der obersten Ebene. Die Unterpakete sind geschichtet (`ui` → `ui.render` und `ui.gui` → `ui.art` → `ui.pixel`; `infrastructure.music` kennt `infrastructure` nicht), aber kein Test hält das fest.
- **Umfang und Plattform.** Gamepad, frei belegbare Tasten, Screenreader-Bedienung und Netzwerkspiel fehlen. Geprüft wurde nur auf Apple-Silicon-macOS.
