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
| Keine Zyklen zwischen den Paketen | `packagesHaveNoCycles` |

- **domain** – reine Spielregeln in einem Paket. `GameRun` ist Fassade und Grenze eines Tauchgangs: einziger Einstieg für Anwendung, Darstellung und Klang. Er erzeugt die Figur, alle Mitarbeiter und den Rauminhalt und besitzt, was die Reihenfolge bestimmt (Raum, Phase, Durchlauf, Route, Zufallsstrom des Raums, Kennungszähler, Spielstand des Raumeingangs). Die Regeln selbst liegen bei den Mitarbeitern, siehe «Aufbau je Bereich».
- **application** – `GameService` ist der Controller. Er koordiniert und rechnet nicht; Belohnungsregeln (`ProgressRules`), Verbuchen (`ProgressLedger`), Startwerte (`RunStart`) und Profilübergänge (`ProfileTransitions`) liegen in eigenen Klassen. Unveränderliche Werte: `Profile` (gebaut über `ProfileBuilder`), `Loadout`, `Cosmetics`, `Settings`, `Unlock`, `Career`, `SkillTree`, `Achievement` mit `AchievementCondition`. Dazu der Port `GameRepository`.
- **infrastructure** – `FileGameRepository` setzt den Port um, dahinter `SaveFiles`, `PropertyReader`, die Codecs und die Altformate. `AudioSystem` übersetzt Ereignisse in Klänge (`EventSounds`) und gibt der Musikregie den Spielzustand; `infrastructure.music` enthält den Bordsynthesizer (`MusicEngine`), die Partituren (`Scores`) und die Musikregie (`MusicDirector`).
- **ui.pixel** – JavaFX-freie Pixelgrundlagen: `Frame` (Framebuffer mit Alpha, Clipping, Sprites, Linien), `Sprite` (mit Leuchtebene), `LightMap` (gestuftes Licht mit Bayer-Raster), `PostProcess` (Fassade vor `Bloom`, `ColorGrade`, `Vignette`), `PixelFont`, `Viewport` (Bildmasse).
- **ui.art** – prozedurale Pixel-Art: `Painter` (Formen, Kugelschattierung, Kontur), `Pal` (Palette), Fassaden `DiverArt`, `EnemyArt`, `RoomArt`, `PropArt`, `IconArt` vor Familienklassen je Gegnergruppe und je Wächter (`WardenArt`, `ReactorArt`, `BroodMotherArt`, `CaptainArt`, `EmpressArt`).
- **ui.render** – `WorldRenderer` zeichnet einen `GameRun` lesend und hält nur die Reihenfolge der Schritte; die Ebenen zeichnen eigene Klassen (`RoomPropPainter`, `HazardPainter`, `ProjectilePainter` …), Licht `SceneLighting` und `ActorLights`, Nachbearbeitung `ScreenFinish`. `ActorPainter` (Figuren), `EventEffects` (Ereignis → Effekt), `ScreenFeel` (Blitz, Trefferpause, Zeitlupe), `FixturePainters` (Raumtechnik), `HudRenderer`, `Effects`, `Camera`, `Ocean`, `SubmarineScene` (Titel, Bootskarte, Auftakt, Siegesszene), `SpriteBank` (Zwischenspeicher). Raumzustände wirken im Renderer nur auf Licht und Partikel (Stromausfall, Alarmlichter, Lecks); ihre Regeln liegen in der Domäne.
- **ui.gui** – `Gui`: Bordsystem-Oberfläche im Framebuffer (Immediate-Mode), Fassade vor `GuiInput`, `FocusMap`, `GuiText`, `GuiSurfaces`, `PixelCursor`, `Controls`, `ValueControls` und `HologramCard`.
- **ui** – `GameWindow` ist die JavaFX-Hülle und verteilt die Arbeit: `FrameLoop` (ein Bild), `SimulationClock` (fester Takt), `RunSession` (einziger Besitzer des laufenden `GameRun`), `ScreenFlow` (aktueller Bildschirm), `KeyRouter` (Tasten), `WindowControls`, `StartupAutomation`; dazu `PixelView` (pixelgenaue Ausgabe), `InputController` und die Bildschirmklassen.
- **Composition Root** – `AbyssApplication` verbindet Dateispeicher, Dienst und Fenster; `Launcher` startet.

Die Darstellung liest die Domäne und ruft keine ändernde Methode von `GameRun` auf. Alle Systemoperationen eines Tauchgangs laufen über `GameService` (`step`, `chooseNextRoom`, `take`, `chooseLevelUp`, `acceptDeal`, `repair`, `useConsole`, `nextCycle`); wann gesichert und verbucht wird, entscheidet allein der Controller. Was die Interaktionstaste auslöst, entscheidet die Domäne (`GameRun.interaction()`, Regeln in `InteractionRules`), nicht die Oberfläche.

## Aufbau je Bereich

Alle Klassen eines Bereichs liegen im genannten Paket. «Rolle» nennt die Musterrolle, wie sie auch im Klassenkommentar steht.

### Tauchgang und Kampf (`domain/`)

| Klasse | Verantwortung | Rolle |
|---|---|---|
| `GameRun` | Erzeugt und verdrahtet die Mitarbeiter, legt die Reihenfolge von Schritt, Raumeintritt, Raumabschluss und Wiederherstellung fest, reicht Kommandos weiter, gibt Leseabfragen heraus | Fassade, Creator, Urheber des Memento |
| `Combat` | Einziger Einstieg für Schaden: Treffer auf Gegner und Figur, Zustände, Explosionen, Kettenblitze; rechnet selbst nicht | Fassade |
| `EnemyHit`, `DamageFactors` | Treffer auf einen Gegner in fester Folge der Faktoren (Herkunft, Krit, Angriffsboni, Block und Panzer, Zustand des Ziels, Deckung), buchen, Folgen auslösen | Pure Fabrication |
| `HitReactions`, `EnemyDefeat`, `KillUpgrades` | Rückstoss und Zustände nach Treffern; Folgen eines Abschusses; Upgrades, die beim Abschuss wirken | Pure Fabrication |
| `PlayerHurt`, `ChainLightning`, `BlastQueue` | Treffer auf die Figur; Kettenblitz; Explosionen als Warteschlange mit Budget je Schritt | Pure Fabrication |
| `Arsenal` | Nimmt Angriffs- und Fähigkeitseingaben an und reicht sie an `ComboAttack`, `SlamStrike`, `DroneCompanion` und die Dauerwerkzeuge weiter | Fassade |
| `AbilityEffect`, `AbilityEffects` | Wirkung je Fähigkeit in acht Klassen (`PulseEffect`, `ArcEffect`, `AegisEffect`, `TorpedoEffect`, `SonarEffect`, `CryoEffect`, `DroneEffect`, `OverdriveEffect`); Katalog mit je einem geteilten Exemplar | Strategie; Simple Factory |
| `PlayerMotor` | Bewegung der Figur: Sprünge, Luftsprünge, Abtauchen, Ausweichen | Pure Fabrication |
| `Ballistics`, `ProjectileHits`, `ProjectileSpawner` | Flug der Geschosse; ihre Treffer; Erzeugen unter den Obergrenzen des Raums | Pure Fabrication; Creator |
| `StatSheet` mit `StatCalculator`, `AttackStatCalculator`, `StatAdjustments` | Unveränderliche Kampfwerte; Grundwerte, Angriffswerte, Synergien und Kappungen in fester Folge | Record; Pure Fabrication |
| `Loot` | Fundstücke und Kisten im Raum | Pure Fabrication |
| `EnemySpawner`, `EnemyUpkeep`, `EnemyScaling` | Gegner auf drei Wegen erzeugen (Welle, Schwarm, Beschwörung); Pflege je Schritt; Formeln für Leben, Schaden und Höchstzahlen | Creator; Pure Fabrication |
| `WaveSequence`, `HordeSpawner`, `HullBreach`, `ShipListing`, `ThreatRules`, `RoomEffects`, `LanceLauncher` | Laufzeitregeln eines Raums: Wellen, Schwärme, Hüllenbruch, Schlagseite, Bedrohungen, Tinte und Sog, Lichtlanzen | Pure Fabrication; Information Expert |
| `LevelUps`, `LevelOfferRoller`, `CareerStart` | XP und Level-Up-Angebote; Startvorteile der Talente | Pure Fabrication |
| `EventLog`, `EnemyGrid`, `GridCache` | Ereignisse genau einmal herausgeben; räumliches Raster der Gegner und sein Neuaufbau | Pure Fabrication |
| `CheckpointValidator` | Lehnt unplausible oder manipulierte Spielstände gestuft ab | Pure Fabrication |

### Gegner (`domain/`)

| Klasse | Verantwortung | Rolle |
|---|---|---|
| `EnemyBehavior` | Schnittstelle `update(Enemy, GameRun, double)`: Verhalten einer Gegnerart je Schritt | Strategie |
| `Brain` | Gerüst des Kampfzyklus: Vorlauf (Abklingzeit, Tick, Phasenprüfung) in der `final`-Methode `update`, danach ein Schritt des aktuellen Zustands; benannte Haken für die Arten; Zustandstabelle `EnumMap<State, BrainState>`, deren Vollständigkeit der statische Initialisierer prüft | Schablonenmethode; Kontext des State |
| `BrainState` mit `SpawningState`, `ApproachState`, `WindupState`, `StrikeState`, `RecoverState`, `StunnedState`, `HiddenState` | Ein Schritt im jeweiligen Zustand; zustandslos, je Zustand ein geteiltes Exemplar | State |
| 23 Klassen `<Art>Brain` von `ScuttlerBrain` bis `EggBrain` | Verhalten einer Gegnerart, zustandslos, ein geteiltes Exemplar je Art | konkrete Strategie |
| `EnemyBehaviors` | Katalog der 28 geteilten Verhaltensexemplare; `of(EnemyKind)` als erschöpfender `switch`-Ausdruck | Simple Factory |
| `EnemyFactory` | Erzeugt `Enemy` oder `Boss` | Simple Factory |
| `Enemy`, `Boss` | Zustand eines Gegners und seine Reaktionen auf Treffer, Rückstoss, Betäubung und Raumtechnik; `Boss` überschreibt sie (Phasengrenze, Standfestigkeit, Panzerung) | Information Expert; Kontext der Strategie |
| `EnemyKind`, `Affix` | Grundwerte und Einordnung je Art; Elite-Eigenschaften mit Faktorspalte | Datentabelle |
| `Steering`, `Strikes`, `Telegraph` | Bewegung relativ zur Figur; Angriffsbausteine (Nahkampf, Kontakt, Schuss); Vorwarnung als Wertobjekt | Pure Fabrication; Wertobjekt |

### Wächter (`domain/`)

| Klasse | Verantwortung | Rolle |
|---|---|---|
| `BossBrain` | Erbt von `Brain`, leitet jeden musterabhängigen Haken an das gewählte Muster weiter und legt die Hakenfolge fest (Vorspann des Bosses, dann Muster) | Schablonenmethode; Kontext der Strategie |
| `BossAttack` | Ein Angriffsmuster mit den Haken `chosen`, `windupSeconds`, `telegraph`, `windup`, `strikeSeconds`, `begin`, `strike`, `end`, `recover`, `recoverSeconds`, `cooldownSeconds` | Strategie |
| 46 Musterklassen: Reaktorkern 7 (`ReactorFan` …), Schottmeister 8 (`WardenSlam` …), Brutmutter 9 (`BroodEggs` …), Prismenkaiserin 9 (`EmpressSunDance` …), Lotse 13 (`CaptainRings` …) | Je ein Muster mit eigenen Zeitkonstanten, zustandslos | konkrete Strategie |
| `ReactorBrain`, `WardenBrain`, `BroodBrain`, `EmpressBrain`, `CaptainBrain` | Boss-weite Regeln, Musterwahl, Vorspann-Haken, Mustercodes, Tabelle `BossAttack[]` | Strategie der Art |
| `AttackRotation` | Feste Folge der Mustercodes je Phase, wahlweise mit zweitem Satz für spätere Durchläufe; ohne eigenen Zeiger | Datentabelle |
| `CaptainGuard`, `CaptainTeleport` | Deckung und Teleport des Lotsen | Pure Fabrication |
| `Lance`, `Beam` | Lichtlanze mit Warnlinie; Lichtstrahl als Strecke | Information Expert |

### Räume (`domain/`)

| Klasse | Verantwortung | Rolle |
|---|---|---|
| `RoomGenerator` | Ruft die Schritte der Raumerzeugung in fester Folge auf und baut den `RoomPlan` | Fassade |
| `RoomStreams` | Hauptstrom und sechs Nebenströme eines Raums, je Aufruf genau einmal abgeleitet | Pure Fabrication |
| `RouteMap`, `Escalation` | Aufbau der Route und Raumart jeder Position; Formeln der Eskalation | Pure Fabrication |
| `RoomContext`, `RoomDraft`, `RoomPlan` | Eckdaten als Parameterobjekt; Sammeln der Teile; unveränderliches Ergebnis | Erbauer |
| `LayoutGenerator`, `WaveGenerator`, `EnemyPicker`, `HordeGenerator`, `FixturePlacer`, `ObstaclePlacer`, `ThreatPicker`, `ConditionRules`, `SalvagePlanner` | Je ein Schritt der Raumerzeugung; der Zufallsstrom ist immer Parameter | Pure Fabrication |
| `SectorProfile`, `WeightedTable`, `HordeMix`, `PlatformTemplate` | Raumdaten je Sektion mit Rückfall auf die letzte; gewichtete Ziehung; Schwarmmischung; Stegvorlagen | Datentabelle |
| `Machinery` | Führt die Raumtechnik in Listenreihenfolge und bedient die Notschalter | Kontext der Strategie |
| `FixtureMechanism` mit `Conveyor`, `Fan`, `Vent`, `Press`, `LaserMechanism` | Wirkung je Anlagenart, zugeordnet über eine `EnumMap` in `Machinery`; Notschalter mit Null-Objekt `NONE` | Strategie |
| `ConsoleEffect` | Sektionseffekt eines Notschalters, vier Konstanten mit eigenem Rumpf | Enum mit Verhalten |
| `Fixture` mit `FixtureCycle`, `Hazard` mit `HazardRhythm`, `SupplyCrate` | Anlagen, Gefahren und Kisten mit Takt als Daten | Datentabelle |

### Belohnungen (`domain/`)

| Klasse | Verantwortung | Rolle |
|---|---|---|
| `Rewards` | Auslage eines gesicherten Raums: öffnen, jede Wahl genau einmal abrechnen, schliessen | Fassade des Teilsystems |
| `OfferGenerator`, `UpgradeRoller` | Erzeugt und bepreist die Angebote; zieht Upgrades nach Seltenheitsgewicht | Simple Factory; Pure Fabrication |
| `Offer` | Angebot als Wertobjekt; `reward()` ist der einzige Verteiler von der Angebotsart zur Belohnung | Simple Factory |
| `Reward` (versiegelt) mit `InstallUpgrade`, `EquipWeapon`, `RaiseWeaponLevel`, `GrantMedkit`, `Heal`, `GrantEnergy`, `GrantScrap`, `RandomUpgrades` | Wirkung einer Belohnung; `grant` = `refusedBy`, `applyTo`, `announce` | Schablonenmethode; Polymorphie |
| `Reward.Bundle` | Mehrere Belohnungen als eine (Vorräte, zwei Schreingewinne); meldet selbst | Kompositum |
| `ShrineDeal`, `Sacrifice` | Schreinhandel; Opfer mit Null-Objekt `NONE` | Datentabelle; Null-Objekt |
| `Item`, `Rarity`, `EvolutionRecipe`, `Weapon`, `Synergy`, `DiverClass`, `MetaBonus` mit `MetaBonusBuilder` | Kataloge mit Spalten; dauerhafte Verstärkungen | Datentabelle; Erbauer |

### Anwendung (`application/`)

| Klasse | Verantwortung | Rolle |
|---|---|---|
| `GameService` | Einziger Einstieg der Oberfläche: Tauchgang beginnen, fortsetzen, Schritt, Raumwahl, Angebote, sichern, Ergebnis verbuchen, freischalten | Controller (GRASP); Verwahrer des Memento |
| `ProgressRules`, `ProgressLedger` | Belohnungsregeln als reine Funktionen; Verbuchen im Profil (Kerne, Erfahrung, Meisterschaft, Erfolge) | Pure Fabrication |
| `RunStart`, `ProfileTransitions` | Startwerte eines Tauchgangs; Übergänge des Profils über `ProfileBuilder` | Pure Fabrication |
| `Achievement`, `AchievementCondition` | Erfolge mit je einer Bedingung als Lambda | Strategie |
| `Career`, `SkillTree`, `TreeBlueprint`, `UnlockCatalog` | Talente, Bäume und Freischaltungen | Information Expert; Erbauer; Creator |
| `GameRepository` | Speichervertrag für Profil und Spielstand | Port |

Der Spielstand eines Raumeingangs ist ein Memento: `RunCheckpoint` (`domain/RunCheckpoint.java`) ist das unveränderliche Memento, `GameRun` der Urheber (`checkpoint()`, `restore(…)`), `GameService` und `GameRepository` verwahren es, ohne es zu deuten.

### Persistenz (`infrastructure/`)

| Klasse | Verantwortung | Rolle |
|---|---|---|
| `FileGameRepository` | Setzt `GameRepository` auf zwei Properties-Dateien um und legt nur die Reihenfolge fest | Adapter |
| `SaveFiles` | Sichere Datei-E/A: Grössengrenze, Formatstempel, Schreiben über Zwischendatei, Sicherungskopie | Pure Fabrication |
| `PropertyReader` | Typisierte Lesearten mit eigener Nachsicht | Pure Fabrication |
| `ProfileCodec`, `CheckpointCodec`, `CareerCodec`, `SettingsCodec` | Abbildung Profil, Spielstand, Talente und Einstellungen auf Einträge im Format 3 und zurück | Data Mapper |
| `LegacyProfile`, `LegacyCheckpoint` | Übertragen der Formate 1 und 2 ins heutige Format | Pure Fabrication |

### Klang (`infrastructure/`, `infrastructure/music/`)

| Klasse | Verantwortung | Rolle |
|---|---|---|
| `AudioSystem` | Übersetzt Ereignisse in Klänge und den Spielzustand in Musik | Fassade |
| `EventSounds` | Zuordnung Ereignis zu Klangname | Pure Fabrication |
| `MusicDirector` | Wählt rein lesend Stück, Intensität, Dämpfung und Tempo | Pure Fabrication |
| `MusicEngine` | Bordaudio: Überblendung (`Soundtrack`), Master mit Tiefpass und Begrenzer (`MasterBus`), Klangmischer (`SoundMixer`), Ausgabe (`AudioOutput`) | Fassade |
| `Scores` mit `TitleScore` bis `EndingScore`, `Song`, `SongPlayer` | Katalog der elf Stücke; Partitur; Wiedergabe | Information Expert; Creator |
| `DrumSound` mit 13 Instrumenten (`KickDrum`, `SnareDrum`, `HiHat` …) | Klangrezept einer Schlagzeugart in festem Ablauf; `create` als Fabrik | Schablonenmethode; Simple Factory |

### Darstellung (`ui/render/`, `ui/art/`, `ui/pixel/`, `ui/gui/`)

| Klasse | Verantwortung | Rolle |
|---|---|---|
| `WorldRenderer` | Reihenfolge der Zeichenschritte, Uhr des Renderers | Fassade |
| `RoomPropPainter`, `HazardPainter`, `ProjectilePainter`, `TelegraphPainter`, `BeamPainter`, `WaterPainter`, `LootPainter` … | Je eine Ebene der Welt | Pure Fabrication |
| `ActorPainter` mit `EnemyPainter`, `PlayerPainter` | Figuren zeichnen | Fassade |
| `FixturePainters` mit sechs `FixturePainter` (`ConveyorPainter`, `FanPainter`, `VentPainter`, `PressPainter`, `LaserPainter`, `ConsolePainter`) | Raumtechnik in vier Durchläufen | Simple Factory; Strategie |
| `EventEffects` mit `EventReaction` und acht Gruppen (`HitFeedback`, `KillFeedback`, `MovementFeedback`, `AbilityFeedback`, `ProgressFeedback`, `BossFeedback`, `RoomFeedback`, `MachineFeedback`) | Verteiltabelle Ereignisart zu Reaktion | Strategie |
| `Effects`, `HudRenderer` | Partikel und zeitgesteuerte Effekte; HUD aus `HudElement`en | Fassade |
| `Frame`, `PostProcess`, `Gui` | Framebuffer; Nachbearbeitung; Bordsystem-Oberfläche | Fassade |
| `EnemyArt`, `DiverArt`, `RoomArt` mit `RoomArtBuilder`, `PropArt`, `IconArt` | Prozedurale Pixel-Art | Fassade; Erbauer |

## Entwurfsmuster

| Muster | Umsetzung | Nutzen |
|---|---|---|
| State | `Brain` als Kontext, `BrainState` mit sieben Zuständen (`SpawningState` … `HiddenState`) | Kampfzyklus ohne Fallunterscheidung über den Zustand |
| Strategie | `EnemyBehavior` (28: 23 Gegnerarten, 5 Wächter); `BossAttack` (46 Muster); `AbilityEffect` (8); `FixtureMechanism` (5); `FixturePainter` (6); `EventReaction`; `AchievementCondition`; `Weapon` als Daten-Strategie der Angriffe | Neue Gegner, Muster und Fähigkeiten ohne Änderung an `GameRun` |
| Schablonenmethode | `Brain.update` (final) mit Haken; `BossBrain` mit fester Hakenfolge; `Reward.grant`; `DrumSound` | Fester Ablauf, Unterschiede an benannten Stellen |
| Simple Factory | `EnemyBehaviors.of`, `EnemyFactory`, `AbilityEffects`, `OfferGenerator`, `Offer.reward()`, `FixturePainters`, `DrumSound.create` | Erzeugungswissen an einer Stelle; erschöpfender `switch` vom Compiler geprüft |
| Fassade | `GameRun`; `Combat`, `Arsenal`, `Rewards`; `RoomGenerator`; `WorldRenderer`, `ActorPainter`, `Effects`, `HudRenderer`, `Gui`, `Frame`, `PostProcess`; `MusicEngine`, `AudioSystem`; `EnemyArt`, `DiverArt`, `RoomArt` | Öffentlicher Vertrag bleibt, Teilsystem dahinter ist geteilt |
| Controller (GRASP) | `GameService` | Ein Einstieg je Systemoperation |
| Memento | `RunCheckpoint`, Urheber `GameRun`, Verwahrer `GameService` und `GameRepository` | Raumeingang sichern und wiederherstellen |
| Port/Adapter | `GameRepository` / `FileGameRepository` | Speicher austauschbar, Speicher im Arbeitsspeicher für Tests |
| Data Mapper | `ProfileCodec`, `CheckpointCodec`, `CareerCodec`, `SettingsCodec` | Dateiformat getrennt vom Modell |
| Kompositum | `Reward.Bundle` | Bündel aus Einzelbelohnungen |
| Null-Objekt | `Sacrifice.NONE`, `MetaBonus.NONE`, `FixtureMechanism.NONE`, `EventReaction.NONE`, `GameService.CareerReport.NONE` | Sonderfälle ohne `null` |
| Erbauer | `RoomDraft`, `MetaBonusBuilder`, `ProfileBuilder`, `TreeBlueprint`, `RoomArtBuilder`, `InputFrame.Builder` | Viele Komponenten, unveränderliches Ergebnis |
| Datentabelle statt Verzweigung | `EnemyKind`, `Affix`, `Rarity`, `Item`, `Weapon`, `SectorProfile`, `AttackRotation`, `HordeMix`, `PlatformTemplate` | Varianten unterscheiden sich nur in Daten |
| Beobachter (Pull) | `GameEvent`-Liste in `EventLog`, von UI und Audio pro Bild über `GameRun.drainEvents()` entnommen | Effekte/Audio ohne Rückwirkung auf Regeln |
| Wertobjekte | Records: `RoomPlan`, `RunSetup`, `RunCheckpoint`, `StatSheet`, `Offer`, `Profile` | Unveränderlichkeit, einfache Tests |
| Zwischenspeicher | `SpriteBank`, `PropArt`, `IconArt` | Grafik nur einmal malen |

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
50 Ereignisarten (Treffer, Krit, Block, Explosion, Boss-Auftritt, Phasenwechsel, Raumtechnik …). Pro Bild entnimmt die UI alle Ereignisse; Renderer und Audio werten sie getrennt aus.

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
| GameRun | Reihenfolge von Schritt, Raumeintritt, Raumabschluss und Wiederherstellung; Besitz von Raum, Phase, Zufallsstrom, Kennungen, Spielstand; Leseabfragen | Regeln der Mitarbeiter, Dateien, Controls, Grafik |
| PlayerMotor / Arsenal | Bewegung bzw. Angriffe und Fähigkeiten der Figur | Gegnerlogik |
| Ballistics / Loot / Rewards | Geschosse, Beute, Auslage und Abrechnung | Eingaben, Wirkung einer Belohnung (`Reward`) |
| Combat | Einstieg für Schaden; Rechnung bei `EnemyHit`, `DamageFactors`, `PlayerHurt`, `BlastQueue` | Eingaben, Raumfolge |
| Brain + Unterklassen | Kampfzyklus (Gerüst) und Entscheidungen je Gegnerart | Animation |
| BrainState | Ein Schritt im jeweiligen Zustand | Was ein Haken tut (die Art) |
| BossBrain / BossAttack | Hakenfolge der Wächter; ein Angriffsmuster | Musterwahl (Gehirn des Bosses), Bewegung |
| RoomGenerator | Reproduzierbare Raumpläne aus Schritten in fester Folge | Laufzeitzustand |
| StatSheet | Abgeleitete Werte aus Klasse, Waffe und Modulen | Ressourcen |
| GameService | Systemoperationen, Sichern, Verbuchen, Freischaltungen | Trefferregeln, Dateiformate |
| FileGameRepository | Reihenfolge von Lesen, Schreiben, Migration | Schlüssel und Lesearten (Codecs), Menüablauf |
| WorldRenderer | Reihenfolge der Zeichenschritte | Regeln, Zeichnen der einzelnen Ebenen |
| GameWindow | JavaFX-Hülle, verteilt Bild, Takt, Tasten und Bildschirme an Mitarbeiter | Spielregeln |
| MusicDirector | Stück, Intensität, Dämpfung und Tempo aus dem Spielzustand | Klangerzeugung |
| MusicEngine / SongPlayer | Synthese, Sequenzer, Schichten, Überblendung, Ausgabe | Spielregeln |
| SoundMixer / SoundBank | Spielklänge mit fester Stimmenzahl und begrenzter Warteschlange | Auswahl der Klänge |

## Bekannte Grenzen

`GameRun` und `Player` sind die grössten Klassen der Domäne. Viele Domänenfelder sind paketintern, weil Verhalten, `Combat` und `GameRun` sie direkt lesen und schreiben (siehe Klassenkommentar von `Enemy`). Gamepad, frei belegbare Tasten, Screenreader-Bedienung und Netzwerkspiel fehlen. Geprüft wurde nur auf Apple-Silicon-macOS.
