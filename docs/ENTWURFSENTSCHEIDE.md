# Entwurfsentscheide · Überarbeitung des Entwurfs für den dritten Meilenstein

Stand 22.11.2026. Dieses Dokument begründet, wie der Code nach der Überarbeitung des Entwurfs für den dritten Meilenstein geschnitten ist. Es ergänzt [ARCHITEKTUR.md](ARCHITEKTUR.md), das die Klassen je Bereich auflistet, und soll erlauben, den Entwurf mündlich zu erklären: Was war schwierig, was wurde entschieden, warum, was wurde verworfen, und wo steht es im Code.

Ziel der Überarbeitung waren kleine kohäsive Klassen mit je einer Verantwortung, kurze Methoden, benannte Konstanten und klar benannte Entwurfsmuster, ohne das Verhalten des Spiels zu ändern. Wie die Verhaltensgleichheit nachgewiesen wurde, steht in [E-11](#e-11--nachweis-der-verhaltensgleichheit).

Pfade sind relativ zu `src/main/java/ch/zhaw/abyss/`. Den Ausgangsstand hält der Git-Tag `golden-base` fest.

| Nr. | Entscheid | Muster |
|---|---|---|
| [E-01](#e-01--kampfzyklus-der-gegner-als-zustände) | Kampfzyklus der Gegner als Zustände | State, Schablonenmethode |
| [E-02](#e-02--eine-strategie-je-gegnerart) | Eine Strategie je Gegnerart | Strategie, Simple Factory |
| [E-03](#e-03--wächter-gerüst-und-ein-objekt-je-angriffsmuster) | Wächter: Gerüst und ein Objekt je Angriffsmuster | Schablonenmethode, Strategie, Datentabelle |
| [E-04](#e-04--datentabellen-statt-verzweigungen) | Datentabellen statt Verzweigungen | Datentabelle |
| [E-05](#e-05--fassaden-vor-den-teilsystemen) | Fassaden vor den Teilsystemen | Fassade |
| [E-06](#e-06--belohnungen-als-versiegelte-schnittstelle-mit-kompositum) | Belohnungen als versiegelte Schnittstelle mit Kompositum | Schablonenmethode, Kompositum, Strategie mit Null-Objekt |
| [E-07](#e-07--spielstand-als-memento) | Spielstand als Memento | Memento |
| [E-08](#e-08--persistenz-mit-port-adapter-und-data-mapper) | Persistenz mit Port, Adapter und Data Mapper | Port/Adapter, Data Mapper |
| [E-09](#e-09--controller-und-domänengrenze) | Controller und Domänengrenze | Controller (GRASP), Fassade |
| [E-10](#e-10--benannte-konstanten-mit-einheit) | Benannte Konstanten mit Einheit | – |
| [E-11](#e-11--nachweis-der-verhaltensgleichheit) | Nachweis der Verhaltensgleichheit | Golden Master, Bytecode-Vergleich |
| [E-12](#e-12--kommandos-und-lesesicht-am-tauchgang) | Kommandos und Lesesicht am Tauchgang | Fassade, Komposition |
| [E-13](#e-13--spieler-aus-teilobjekten) | Spieler aus Teilobjekten | Komposition, Information Expert |
| [E-14](#e-14--state-muster-für-die-bildschirme) | State-Muster für die Bildschirme | State, Simple Factory |

## E-01 · Kampfzyklus der Gegner als Zustände

**Ausgangslage.** Jeder Gegner durchläuft denselben Zyklus: Auftritt, Annähern, Ausholen mit Vorwarnung, Angriff, Erholung, dazu Betäubung und Abtauchen. `Brain.update` entschied das mit einem `switch (e.state)` über alle sieben Zustände. Jede Änderung an einem Zustand berührte die Methode, die auch alle anderen Zustände enthielt.

**Entscheid.** State-Muster mit `Brain` als Kontext. Die Schnittstelle `BrainState` hat sieben zustandslose Umsetzungen in je eigener Datei: `SpawningState`, `ApproachState`, `WindupState`, `StrikeState`, `RecoverState`, `StunnedState`, `HiddenState`. `Brain` hält sie in einer `EnumMap<State, BrainState>`; der statische Initialisierer bricht ab, wenn ein Zustand fehlt. `Brain.update` ist zugleich Schablonenmethode: Sie ist `final`, führt den Vorlauf aus (Abklingzeit, `tick`, Phasenprüfung) und übergibt dann an das Zustandsobjekt.

**Begründung.** Der Zustand entscheidet, *wann* ein Haken läuft, die Gegnerart, *was* er tut. Damit hat jede Klasse genau eine Verantwortung (hohe Kohäsion), und ein Zustand kennt die anderen nicht (geringe Kopplung). Weil die Zustandsobjekte keine Felder haben, genügt je Zustand ein geteiltes Exemplar; alles Veränderliche liegt am `Enemy`. Ein neuer Zustand ist eine neue Klasse und ein Eintrag in der Tabelle; vergisst man den Eintrag, scheitert schon das Laden der Klasse.

**Verworfen.** Das Zustandsobjekt als Konstruktorargument von `Enemy.State`: Die öffentliche Kennung trüge dann Logik, und mehr Klassen hingen im Zyklus von `Enemy`. Eine Übergangstabelle: Übergänge werden auch von aussen gesetzt (Treffer, Betäubung, Raumtechnik), eine Tabelle hätte diese Stellen nicht erfasst.

**Fundstelle.** `domain/Brain.java` (Zustandstabelle und `update`), `domain/BrainState.java`, `domain/WindupState.java`; Diagramm [11-enemy-state](diagrams/11-enemy-state.svg).

## E-02 · Eine Strategie je Gegnerart

**Ausgangslage.** Die 23 Verhalten der gewöhnlichen Gegner standen als Klassen in einer einzigen Datei `Behaviors.java`; die Zuordnung Art zu Verhalten lag als `behavior()` in der Datentabelle `EnemyKind`. Daten und Verhalten waren damit vermischt, und wer ein Verhalten suchte, suchte in einer sehr langen Datei.

**Entscheid.** Strategie-Muster: `EnemyBehavior` ist die Schnittstelle (`update(Enemy, GameRun, double)`), `Enemy` der Kontext. Jede Gegnerart hat ihre eigene Klasse, von `ScuttlerBrain` bis `EggBrain` (23 Klassen, alle Unterklassen von `Brain`), dazu die fünf Wächter-Gehirne. Der Katalog `EnemyBehaviors` hält je Art genau ein geteiltes Exemplar und ordnet es in `of(EnemyKind)` mit einem erschöpfenden `switch`-Ausdruck zu (Simple Factory). `EnemyFactory` erzeugt einen `Enemy` oder einen `Boss`, holt das Verhalten aus dem Katalog und übergibt es dem Konstruktor. `EnemyKind` ist nur noch Datentabelle.

Was eine Art neben ihrem Schritt von den anderen unterscheidet, sagt sie ebenfalls selbst. `EnemyBehavior` hat dafür Haken und Abfragen mit leerer Vorgabe: `defeated` und `detonate` für die Folgen eines Abschusses, `anchorLanded` für einen Ankertreffer, `carriesCore`, `immovable`, `bearsShield` und `bearsShell` für feste Eigenschaften. `EnemyDefeat`, `HitReactions`, `DamageFactors` und `ProjectileHits` rufen sie am Verhalten des Gegners auf (`e.behavior.detonate(…)`), statt die Gegnerart zu vergleichen. Überschrieben sind sie nur, wo sie gelten, etwa `detonate` in `FuseBrain` und `BomberBrain`, `immovable` in `TurretBrain` oder `anchorLanded` in `WardenBrain`.

**Begründung.** Eine Gegnerart ist eine Datei mit einer Verantwortung. `GameRun`, `Combat` und `Brain` kennen keine einzelne Art, und dank der Haken auch `EnemyDefeat`, `HitReactions`, `DamageFactors` und `ProjectileHits` nicht: Eine Sonderregel wie die Explosion der Zündmilbe steht bei der Art, nicht als Vergleich im Ablauf des Abschusses. Um einen Gegner hinzuzufügen, ändert man heute:

1. `EnemyKind`: eine Zeile mit den Grundwerten (am Ende, weil die Position einer Art Spielregel ist).
2. Eine neue Klasse `<Art>Brain extends Brain`, die nur die Haken überschreibt, in denen sich die Art unterscheidet; dazu gehören bei Bedarf die Haken und Abfragen von `EnemyBehavior`.
3. `EnemyBehaviors`: ein Feld und ein `case`; fehlt er, meldet der Compiler den unvollständigen `switch`.
4. Die Zeichnung in `ui/art/EnemyArt.java` (ein Eintrag) und einer Familienklasse, die Auswahl in `SectorProfile` oder `EnemyPicker`.

Weil ein neuer Gegner das Verhalten ändert, werden danach die Golden-Master-Sollwerte in einem eigenen Commit neu aufgezeichnet (siehe E-11).

**Verworfen.** Das Verhalten als Spalte von `EnemyKind`: Die Tabelle hinge dann an allen Strategien, und `Enemy`, Fabrik und Strategien bildeten einen grossen Abhängigkeitszyklus. Ein Dekorierer für Elite-Eigenschaften: Die Eigenschaften unterscheiden sich nur in Faktoren und stehen deshalb als Spalte in `Affix`. Alle Eigenschaften einer Art als Abfragen am Verhalten: Ob eine Art lauert, fragen auch `EnemyPicker` und `EnemySpawner`, bevor es einen Gegner gibt; das bleibt deshalb eine Einordnung in der Datentabelle (`EnemyKind.lurking()`).

**Fundstelle.** `domain/EnemyBehavior.java` (Haken und Abfragen), `domain/EnemyBehaviors.java`, `domain/EnemyFactory.java` (`create`), `domain/ScuttlerBrain.java`, `domain/FuseBrain.java` (`detonate`), `domain/EnemyDefeat.java`.

## E-03 · Wächter: Gerüst und ein Objekt je Angriffsmuster

**Ausgangslage.** Jedes Wächter-Gehirn enthielt alle Angriffsmuster seines Bosses in mehreren `switch (e.pattern)`, je einer für Ausholen, Vorwarnung, Angriff, Ende und Erholung. Ein Muster war über fünf Verzweigungen verstreut; ein neues Muster hiess, jede dieser Verzweigungen zu ändern.

**Entscheid.** `BossBrain` erbt von `Brain` und ist Schablonenmethode und Kontext der Strategie: Es überschreibt jeden musterabhängigen Haken `final` und ruft zuerst den Vorspann des Bosses (`selectPattern`, `beforeBegin`, `beforeStrike`, `beforeEnd`), danach den Haken des Musters. `BossAttack` ist die Strategie mit den Haken `chosen`, `windupSeconds`, `telegraph`, `windup`, `strikeSeconds`, `begin`, `strike`, `end`, `recover`, `recoverSeconds` und `cooldownSeconds`. 46 Musterklassen setzen sie um, zustandslos und mit eigenen Zeitkonstanten: Reaktorkern 7, Schottmeister 8, Brutmutter 9, Prismenkaiserin 9, Lotse 13. Jedes Gehirn hält seine Muster in einer Tabelle `BossAttack[]`, deren Index der Mustercode ist. Die Reihenfolge der Muster je Phase steht als Datentabelle in `AttackRotation`.

**Begründung.** Ein Muster steht vollständig in einer Datei, von der Wahl bis zur Erholung. Die Hakenfolge ist einmal in `BossBrain` festgelegt und im Javadoc von `BossAttack` beschrieben. Was für alle Muster eines Bosses gilt (Bewegung, Uhr, Zufallszug vor jedem Angriff), bleibt im Gehirn des Bosses; ein Muster ruft kein anderes. Um ein Angriffsmuster hinzuzufügen, ändert man heute:

1. Eine neue Klasse, die `BossAttack` umsetzt.
2. Im Gehirn des Bosses einen Mustercode und den Eintrag in der Tabelle `BossAttack[]` an diesem Index.
3. Den Mustercode in den Zeilen von `AttackRotation`, in denen er vorkommen soll.

`BossBrain`, `Brain` und die übrigen Muster bleiben unverändert.

**Verworfen.** Der Mustercode als Enum: Tests vergleichen mit den Zahlkonstanten der Gehirne (`WardenBrain.ANCHOR`), und Golden Master und Prüfwerkzeuge lesen ihn als Zahl (`Enemy.pattern()`). Eine gemeinsame Fortschreibung der Uhr im Gerüst: Jeder Boss behandelt Uhr und Hilfswerte anders. State für Bossphasen: Die Phase wählt nur die Zeile der Rotation, sie hat kein eigenes Verhalten.

**Fundstelle.** `domain/BossBrain.java`, `domain/BossAttack.java`, `domain/AttackRotation.java`, `domain/ReactorBrain.java` mit `domain/ReactorSpiral.java`.

## E-04 · Datentabellen statt Verzweigungen

**Ausgangslage.** Viele Fallunterscheidungen wählten nur Werte aus, etwa die Raumdaten je Sektion in mehreren `switch (sector)` im Raumgenerator oder die Wirkung der Anlagen in `switch (m.kind())` in `Machinery`. Wer eine Sektion verstehen wollte, musste alle Verzweigungen zusammenlesen.

**Entscheid.** Wo sich Varianten nur in Daten unterscheiden, sind sie eine Tabelle mit Spalten: `SectorProfile` (eine Zeile je Sektion, Rückfall auf die letzte), `EnemyKind`, `Affix`, `Rarity`, `Item`, `Weapon`, `HordeMix`, `PlatformTemplate`, `AttackRotation`, `FixtureCycle`. Die Tabellen nennen im Klassenkommentar, was Zeile und Spalten bedeuten. Wo sich Varianten im Verhalten unterscheiden, ist es eine Strategie: `FixtureMechanism` mit `Conveyor`, `Fan`, `Vent`, `Press`, `LaserMechanism`, zugeordnet über eine `EnumMap` in `Machinery`; ebenso der Sektionseffekt der Notschalter (`ConsoleEffect`, vier Konstanten mit eigenem Rumpf, gewählt über eine Spalte von `SectorProfile`) und der Rhythmus der Gefahren (`HazardRhythm`).

**Begründung.** Eine Sektion ist eine Zeile, die man auf einen Blick vergleicht. Eine neue Sektion, Seltenheit oder Waffe ist eine neue Zeile; der Code, der die Tabelle liest, bleibt unverändert. Die Grenze ist bewusst gezogen: Tabelle für Daten, Strategie für Verhalten.

**Verworfen.** Eine Unterklasse je Sektion: Sie hätte nur Werte zurückgegeben. Ein gemeinsamer Takttyp für Anlagen und Gefahren: Die beiden rechnen ihre Fenster verschieden (`FixtureCycle` mit `floorMod` in ganzen Millisekunden, `HazardRhythm` mit dem Rest auf der Gleitkommazeit) und fielen an den Grenzen anders aus.

**Fundstelle.** `domain/SectorProfile.java`, `domain/EnemyKind.java`, `domain/Machinery.java`, `domain/FixtureMechanism.java`.

## E-05 · Fassaden vor den Teilsystemen

**Ausgangslage.** Einige Klassen erledigten ein ganzes Teilsystem selbst: `Combat` rechnete Treffer, Abschüsse, Explosionen und Kettenblitze, der Raumgenerator alle Schritte der Raumerzeugung, der Renderer alle Ebenen der Welt. Zugleich riefen viele Stellen diese Klassen auf, auch Tests und der Golden Master.

**Entscheid.** Die Klasse bleibt als Fassade mit unverändertem Vertrag, die Arbeit wandert in kleine Mitarbeiter dahinter:

| Fassade | Mitarbeiter (Auswahl) |
|---|---|
| `domain/Combat.java` | `EnemyHit`, `DamageFactors`, `HitReactions`, `EnemyDefeat`, `PlayerHurt`, `ChainLightning`, `BlastQueue` |
| `domain/Arsenal.java` | `ComboAttack`, `SlamStrike`, `DroneCompanion`, `AbilityEffects` |
| `domain/Rewards.java` | `OfferGenerator`, `UpgradeRoller`, `Reward` |
| `domain/RoomGenerator.java` | `RoomStreams`, `LayoutGenerator`, `WaveGenerator`, `HordeGenerator`, `FixturePlacer` |
| `ui/render/WorldRenderer.java` | `RoomPropPainter`, `SceneLighting`, `ScreenFinish`, `RoomTransition` |
| `ui/gui/Gui.java` | `GuiInput`, `FocusMap`, `GuiText`, `Controls` |
| `infrastructure/music/MusicEngine.java` | `Soundtrack`, `MasterBus`, `SoundMixer`, `AudioOutput` |

Methoden, die von aussen gerufen werden, bleiben mit gleicher Signatur an der Fassade und leiten in einer Zeile weiter; ihr Javadoc sagt «Leitet weiter an …». Die Mitarbeiter sind paketintern.

**Begründung.** Wer eine Regel sucht, findet sie in einer kleinen Klasse mit sprechendem Namen (die Faktorenfolge eines Treffers in `DamageFactors`, die Explosionswarteschlange in `BlastQueue`). Nach aussen ändert sich nichts: Aufrufer, Tests und Golden Master rufen dieselben Methoden wie vorher. `Combat` bleibt der eine Einstieg, weil sich Treffer, Abschuss und Explosion gegenseitig auslösen; die Mitarbeiter rufen einander über die Fassade.

**Verworfen.** Für den Renderer eine Liste oder ein Kompositum von Ebenen: Die Ebenen brauchen verschiedene Eingaben und eine feste, ausgeschriebene Reihenfolge, die man in `render` lesen soll. Den Vertrag der Fassade gleich mitzuändern: Das hätte Tests und Golden Master berührt und die Verhaltensgleichheit schwerer nachweisbar gemacht.

**Fundstelle.** `domain/Combat.java` (Klassenkommentar nennt die Mitarbeiter), `domain/EnemyHit.java`.

## E-06 · Belohnungen als versiegelte Schnittstelle mit Kompositum

**Ausgangslage.** `Rewards.apply` entschied mit einem `switch (offer.type())`, was ein gewähltes Angebot bewirkt; Schreinhandel und Vorräte hatten eigene Verzweigungen. Prüfen, Anwenden und Melden waren je Fall unterschiedlich ausgeschrieben.

**Entscheid.** Die Wirkung ist ein Objekt: `Reward` ist eine versiegelte Schnittstelle mit den Umsetzungen `InstallUpgrade`, `EquipWeapon`, `RaiseWeaponLevel`, `GrantMedkit`, `Heal`, `GrantEnergy`, `GrantScrap`, `RandomUpgrades` und `Reward.Bundle`. `grant` ist die Schablonenmethode: `refusedBy` prüft, `applyTo` wendet an, `announce` meldet genau einmal. `Reward.Bundle` ist ein Kompositum: Es wendet seine Teile still in Listenreihenfolge an und meldet selbst (Vorräte, zwei Schreingewinne). `Offer.reward()` ist der einzige Verteiler von der Angebotsart zur Belohnung. Ob die Figur ein Angebot noch nehmen kann, beantwortet das Angebot selbst mit `Offer.possibleFor(Player)` (freier Stapel, freier Platz für ein Medkit, fehlendes Leben, Waffenstufe unter der höchsten; der Preis zählt dabei nicht); ob ihr Schrott für den Preis reicht, sagt `Offer.affordableFor(Player)`. Die Angebotskarten der Oberfläche fragen nur noch diese beiden Abfragen, und `Rewards.take` prüft den Preis mit derselben. Die Abrechnung verlässt sich nicht darauf, `refusedBy` prüft beim Gewähren selbst. Das Opfer eines Schreinhandels ist eine eigene versiegelte Schnittstelle `Sacrifice`, eine Strategie mit den Umsetzungen `HealthShare`, `Scrap` und `AllMedkits` und dem Null-Objekt `NONE`; welches Opfer ein Handel verlangt, steht als Spalte in `ShrineDeal`. `Rewards` führt nur noch Auslage und Abrechnung.

**Begründung.** Jede Belohnung kennt ihre eigene Vorbedingung und Meldung (Information Expert). Die Regel, wann ein Angebot möglich ist, liegt in der Domäne und nicht in der Karte, die es zeichnet. Die Reihenfolge Prüfen, Anwenden, Melden ist an einer Stelle festgelegt. `sealed` zeigt dem Leser und dem Compiler alle Umsetzungen. Um eine Belohnung hinzuzufügen, ändert man heute:

1. Eine neue Umsetzung von `Reward` und ihren Eintrag in der `permits`-Liste.
2. Wird sie als eigenes Angebot ausgelegt: eine Konstante in `Offer.Type` mit Titel und Wirkung als Spalten, ihren Fall in `Offer.reward` und, wenn sie nicht immer möglich ist, in `Offer.possibleFor`, die Darstellung in `ui/OfferPresentation.java` und das Erzeugen in `OfferGenerator`.

Schritt 2 zeigt die Grenze des Entwurfs: Die Angebotsart ist weiter ein Typcode, über den noch mehrere Stellen verzweigen.

**Verworfen.** `Offer` als Klassenhierarchie: Das Angebot ist ein Wertobjekt mit Gleichheit über alle Komponenten; `Rewards.take` findet es so in der Auslage wieder. Das Opfer als `Reward`: Ein Opfer nimmt, statt zu geben, und hat eine andere Vorbedingung.

**Fundstelle.** `domain/Reward.java`, `domain/Offer.java` (`reward()`, `possibleFor`, `affordableFor`), `domain/Rewards.java` (`take`), `domain/Sacrifice.java`, `ui/LargeOfferCard.java`; Diagramm [08-reward-sequence](diagrams/08-reward-sequence.svg).

## E-07 · Spielstand als Memento

**Ausgangslage.** Ein Tauchgang muss sich unterbrechen und fortsetzen lassen, ohne dass Anwendung oder Speicher die Spielregeln kennen. Ein Spielstand darf ausserdem nicht manipulierbar sein.

**Entscheid.** Memento-Muster. `RunCheckpoint` ist das unveränderliche Memento (ein Record) mit den Werten beim Betreten eines Raums. `GameRun` ist der Urheber: Er hält den Spielstand des aktuellen Raumeingangs fest, herausgegeben wird er über die Lesesicht mit `RunView.checkpoint()` (siehe E-12); `GameRun.restore(…)` baut daraus einen neuen Tauchgang, erzeugt den Raum aus dem Seed neu und lässt jeden Wert von `CheckpointValidator` gestuft prüfen. Verwahrer sind `SaveKeeper` (hält den zuletzt gesicherten Spielstand) und `GameRepository` (speichert ihn), ohne ihn zu deuten; `GameService` entscheidet nur, wann gesichert, fortgesetzt und der Spielstand entfernt wird.

**Begründung.** Nur der Urheber kennt die Bedeutung der Werte; die Anwendung reicht das Memento weiter. Auch ob ein geladener Spielstand noch gilt, entscheidet der Urheber: `SaveKeeper` lässt ihn beim Laden zur Probe von `GameRun.restore(…)` herstellen und behält ihn nur, wenn das gelingt. Weil der Raum aus dem Seed reproduzierbar ist, genügt der Zustand am Raumeingang: Gegner und Geschosse werden aus dem Raumplan rekonstruiert. Die Prüfung ist eine eigene Klasse mit je einer Methode und Meldung je Prüfung.

**Verworfen.** Eine Momentaufnahme mitten im Kampf: Sie hätte jedes Geschoss und jeden Gegnerzustand ins Dateiformat gezogen. Das Memento in der Anwendung zu deuten, etwa um Werte zu korrigieren: Das hätte Spielregeln aus der Domäne gelöst.

**Fundstelle.** `domain/RunCheckpoint.java`, `domain/GameRun.java` (`snapshot`, `restore`), `domain/RunView.java` (`checkpoint`), `domain/CheckpointValidator.java`, `application/GameService.java` (`saveRoom`, `resume`), `application/SaveKeeper.java` (`saveCheckpoint`, `loadCheckpoint`); Diagramm [10-resume-sequence](diagrams/10-resume-sequence.svg).

## E-08 · Persistenz mit Port, Adapter und Data Mapper

**Ausgangslage.** `FileGameRepository` las und schrieb Dateien, kannte alle Schlüssel von Profil, Talenten, Einstellungen und Spielstand und übertrug die alten Formate, alles in einer Klasse.

**Entscheid.** `GameRepository` ist der Port in der Anwendungsschicht (Dependency Inversion: Die Schicht, die den Vertrag benutzt, besitzt ihn). `FileGameRepository` ist der Adapter und legt nur noch die Reihenfolge fest. Dahinter: `SaveFiles` (sichere Datei-E/A mit Grössengrenze, Formatstempel, Zwischendatei und Sicherungskopie), `PropertyReader` (typisierte Lesearten), die Data Mapper `ProfileCodec`, `CheckpointCodec`, `CareerCodec` und `SettingsCodec` (je eine Abbildung Objekt zu Einträgen im Format 3 und zurück) sowie `LegacyProfile` und `LegacyCheckpoint` für die Formate 1 und 2.

**Begründung.** Jede Klasse hat einen Grund, sich zu ändern: ein neuer Schlüssel nur im Codec, eine neue Sicherheitsregel nur in `SaveFiles`, ein altes Format nur in seiner Legacy-Klasse. Die Anwendung kennt weder Pfade noch Formate, und Tests setzen einen Speicher im Arbeitsspeicher ein. `ArchitectureTest` sichert, dass `application` nichts aus `infrastructure` importiert.

**Verworfen.** Eine Migrationskette oder eine Strategie je Version: Es gibt nur zwei alte Formate, die direkt ins heutige übertragen werden. Ein Persistenz-Framework: Die Vorgaben schliessen Frameworks aus, und zwei kleine Textdateien brauchen keines.

**Fundstelle.** `application/GameRepository.java`, `infrastructure/FileGameRepository.java`, `infrastructure/CheckpointCodec.java`.

## E-09 · Controller und Domänengrenze

**Ausgangslage.** Die Oberfläche soll keine Spielregeln enthalten und nicht entscheiden, wann gesichert oder ein Ergebnis verbucht wird. Zugleich soll die Domäne nichts von Profil, Speicher und Fenster wissen.

**Entscheid.** `GameService` ist der Controller (GRASP): einziger Einstieg der Oberfläche für alle Systemoperationen (`start`, `resume`, `step`, `chooseNextRoom`, `take`, `chooseLevelUp`, `acceptDeal`, `repair`, `useConsole`, `nextCycle`, `drainEvents`, Käufe). Er koordiniert und rechnet nicht: Belohnungsregeln liegen in `ProgressRules`, das Verbuchen in `ProgressLedger`, Startprüfung, Startwerte und der Seed des Tagestauchgangs in `RunStart`, die Profilübergänge in `ProfileTransitions`. Profil und Spielstand verwahrt `SaveKeeper`: Nur er ruft in der Anwendung das `GameRepository` auf; er hält den zuletzt gesicherten Spielstand und macht Ein- und Ausgabefehler zu Meldungen, die die Oberfläche über `GameService.takeStorageMessage()` entnimmt. `GameRun` ist die Grenze der Domäne und ihre Fassade; er kennt weder Profil noch Speicher. Die Oberfläche liest den Zustand des Tauchgangs über `GameRun.view()` (siehe E-12); jedes Kommando geht über `GameService`, auch das Entnehmen der Ereignisse eines Bildes (`GameService.drainEvents()`). Erzwungen ist das nicht: `GameService` gibt den `GameRun` mit seinen öffentlichen Kommandos heraus (siehe «Bekannte Grenzen» in [ARCHITEKTUR.md](ARCHITEKTUR.md)). Was die Interaktionstaste bewirkt, entscheidet `RunView.interaction()` mit `InteractionRules`.

**Begründung.** Systemoperationen haben genau einen Ort, und die Reihenfolge (Schritt, Ergebnis verbuchen; Raum betreten, sichern) steht im Controller. Weil der Controller selbst weder rechnet noch Speicherfehler behandelt, bleibt er schmal und testbar: Wann gesichert wird, steht im Controller, wie verwahrt wird, im `SaveKeeper`. Die Domäne ist ohne Fenster und Dateien testbar; `ArchitectureTest` prüft, dass `domain` nur `java.util` und sich selbst importiert.

**Verworfen.** Zwei Controller (Tauchgang und Profil): Die Systemoperationen eines Tauchgangs verbuchen zugleich im Profil, zwei Controller hätten sich gegenseitig rufen müssen. Ein Beobachter oder Ereignisbus für Erfolge: Die Erfolge werden nach jeder Verbuchung geprüft, ein Bus hätte die Reihenfolge verschleiert.

**Fundstelle.** `application/GameService.java` (Klassenkommentar, `saveRoom`, `recordOutcome`), `application/SaveKeeper.java`, `application/RunStart.java`, `domain/GameRun.java`, `domain/RunView.java`, `src/test/java/ch/zhaw/abyss/ArchitectureTest.java`; Diagramme [07-combat-sequence](diagrams/07-combat-sequence.svg) und [09-room-sequence](diagrams/09-room-sequence.svg).

## E-10 · Benannte Konstanten mit Einheit

**Ausgangslage.** Zeiten, Radien, Faktoren und Schwellen standen als Zahlen im Klartext im Code. Ein Leser konnte nicht erkennen, ob `.8` Sekunden, ein Anteil oder ein Faktor ist.

**Entscheid.** Jede nicht triviale Zahl der Logik ist eine benannte `static final`-Konstante, deren Name die Einheit trägt (`_SECONDS`, `_PER_SECOND`, `_SHARE`, `_FACTOR`, `_COUNT` …) und deren Javadoc den Wert mit `{@value}` zeigt. Beispiele: `WINDUP_SECONDS` und `TURN_RADIANS_PER_SECOND` in `domain/ReactorSpiral.java`, `ENRAGED_RECOVER_FACTOR` in `domain/Brain.java`, `PHASE_BOUNDARY_HEALTH_SHARES` in `domain/Boss.java`, `BLASTS_PER_FLUSH` in `domain/BlastQueue.java`. Die Konstante hat Typ und Stelle des ersetzten Literals. Zeichnungs- und Partiturdaten (Koordinaten, Notentexte) bleiben Daten und sind im Klassenkommentar als solche gekennzeichnet.

**Begründung.** Der Name erklärt die Absicht, die Einheit verhindert Verwechslungen. Weil es Übersetzungszeit-Konstanten sind, setzt der Compiler den Wert ein: Der Bytecode bleibt gleich, was der Bytecode-Vergleich bei jedem dieser Schritte nachweist (E-11).

**Verworfen.** Eine Konstante für einen Teilausdruck wie `b * c` in `a * b * c`: Gleitkommarechnung ist nicht assoziativ, das Ergebnis könnte im letzten Bit abweichen. Eine Konstante je Pixel in den Zeichnungen: Koordinaten sind Daten, ihr Name hätte nichts erklärt.

**Fundstelle.** `domain/ReactorSpiral.java`, `domain/Brain.java`.

## E-11 · Nachweis der Verhaltensgleichheit

**Ausgangslage.** Eine Überarbeitung dieser Grösse darf das Spiel nicht unbemerkt verändern. Unit-Tests prüfen einzelne Regeln, aber nicht, ob jeder Zufallszug, jede Gleitkommarechnung und jedes Ereignis in derselben Reihenfolge geschieht.

**Entscheid.** Zwei sich ergänzende Prüfungen:

- **Golden Master.** Vor der Überarbeitung wurde das Verhalten aufgezeichnet (Tag `golden-base`): Simulation ganzer Tauchgänge, Raumpläne, Tabellen, Bilder, Ton und Spielstände, als Textdateien mit einer Zeile je Raum oder Einheit und 64-Bit-Hashes. Die Golden-Master-Tests (`src/test/java/ch/zhaw/abyss/golden/`, Harness in `src/qa/java/ch/zhaw/abyss/qa/golden/`) rechnen alles neu und vergleichen bitgenau mit `src/test/resources/golden/`. Die Sollwerte enthalten keine Klassennamen, deshalb dürfen Klassen umbenannt und verschoben werden.
- **Bytecode-Vergleich.** `python3 tools/pruefen.py bytecode` übersetzt den letzten Commit und den Arbeitsbaum und vergleicht jede Methode Anweisung für Anweisung. Neu sein dürfen nur Übersetzungszeit-Konstanten und reine Konstantenhalter.

Jeder Schritt war ein eigener Commit mit einer Art (verschieben, zerlegen, Muster, Tabelle, Konstanten, Javadoc). Vor jedem Commit lief `python3 tools/pruefen.py schnell` (Tests, Formatprüfung, Golden Master) und musste mit `GRUEN` enden; Schritte, die nur Konstanten oder Javadoc betrafen, mussten im Bytecode-Vergleich `GLEICH` sein. Ein roter Lauf hiess immer: Der Umbau hat einen Fehler. Seit dem Tag `golden-base` hat kein Commit die Sollwerte geändert.

**Begründung.** Der Golden Master deckt ab, was Unit-Tests nicht sehen: die Reihenfolge von Zufallszügen und Ereignissen über ganze Tauchgänge, jedes Pixel und jedes Tonsample. Der Bytecode-Vergleich beweist für reine Benennungs- und Dokumentationsschritte, dass sich am übersetzten Programm nichts geändert hat. Damit ist «Verhalten unverändert» belegt, nicht behauptet.

**Verworfen.** Sollwerte nach jedem Schritt neu aufzeichnen: Dann hätte der Golden Master nichts mehr geprüft. Nur die vorhandenen Unit-Tests: Sie hätten vertauschte Zufallszüge oder eine andere Klammerung nicht bemerkt.

**Fundstelle.** `src/test/resources/golden/README.md`, `tools/pruefen.py`, [TESTSTRATEGIE.md](TESTSTRATEGIE.md).

## E-12 · Kommandos und Lesesicht am Tauchgang

**Ausgangslage.** `GameRun` nahm alle Kommandos eines Tauchgangs an und beantwortete zugleich alle Abfragen: Phase, Raum, Figur, Gegner, Geschosse, Angebote, Spielstand und mehr. Darstellung, Klang, Anwendung und Tests lasen damit an derselben Klasse, die den Zustand ändert, und sie war die grösste Klasse der Domäne. Daneben lagen kleinere Abläufe direkt in `GameRun`: der Schritt der Figur, der Ablauf der Gefahren, das Medkit, die Saat des Raumstroms und das Melden der Synergien.

**Entscheid.** Trennung von Kommando und Abfrage durch Komposition. `GameRun` hält genau ein Exemplar der Lesesicht `RunView` (`domain/RunView.java`) und gibt es mit `view()` heraus. `RunView` beantwortet alle Abfragen, liest im Moment des Aufrufs und gibt Listen als unveränderliche Sicht oder Kopie heraus. `GameRun` behält die Kommandos (`update`, `chooseNextRoom`, `nextCycle`, `take`, `acceptDeal`, `repair`, `useRepairKit`, `useConsole`, `chooseLevelUp`, `restore`) und `drainEvents()`, das die Ereignisse entnimmt (die Oberfläche ruft es über `GameService.drainEvents()`). Die kleineren Abläufe sind eigene Mitarbeiter im selben Paket: `PlayerStep`, `HazardUpkeep`, `MedkitUse` und `RoomSeed` sind zustandslos, `SynergyAnnouncer` merkt sich, welche Synergien schon gemeldet sind. Ausserhalb der Domäne wird der Tauchgang nur über `run.view()` gelesen; die Bedingungen der Erfolge bekommen nur die Lesesicht (`application/AchievementContext.java`).

**Begründung.** Jede der beiden Klassen hat eine Verantwortung: `GameRun` nimmt Kommandos an und legt die Reihenfolge fest, `RunView` liest (hohe Kohäsion). Wer nur liest, hängt an einer Klasse ohne ändernde Methode (geringere Kopplung der Leser): Die Erfolge bekommen nur noch `RunView`; Darstellung und Klang halten den `GameRun` zwar noch, lesen aber nur über `view()`. Die fünf Mitarbeiter folgen dem Schnitt von `Combat` oder `Ballistics`: eine kleine Klasse je Ablauf, über den Tauchgang als Parameter oder Rückreferenz erreicht. Der Preis: `RunView` liest die Felder von `GameRun` direkt, dafür sind einige vorher private Felder paketintern geworden. Beide Klassen liegen im selben Paket, und nur die Lesesicht greift so zu.

**Verworfen.** Ein abstrakter Obertyp mit allen Abfragen und `GameRun` als einziger Unterklasse: Er hätte nur die Datei geteilt. Die Klasse wäre gleich breit geblieben, jeder Leser hätte weiter ein Objekt mit Kommandos in der Hand gehabt, und Vererbung ohne Ist-ein-Beziehung ist kein tragfähiger Grund für einen Obertyp.

**Fundstelle.** `domain/GameRun.java` (Klassenkommentar, `view()`, `update`), `domain/RunView.java`, `domain/PlayerStep.java`, `domain/SynergyAnnouncer.java`, `application/AchievementContext.java`; Diagramme [07-combat-sequence](diagrams/07-combat-sequence.svg), [08-reward-sequence](diagrams/08-reward-sequence.svg) und [09-room-sequence](diagrams/09-room-sequence.svg).

## E-13 · Spieler aus Teilobjekten

**Ausgangslage.** `Player` hielt jedes Feld der Figur selbst: Ausstattung und Kampfwerte, Vorräte, Schutz, die Zeitgeber der Fähigkeit, den laufenden Schlag und das Bewegungsgedächtnis, dazu ihre öffentlichen Abfragen. Wer etwa die Vorräte verstehen wollte, las eine Klasse, die auch Schlag und Sprung führte, und die Mitarbeiter, die diese Felder schreiben, waren aus der Klasse nicht abzulesen.

**Entscheid.** Komposition. `Player` (`domain/Player.java`) hält sechs Teile, je Figur ein Exemplar: `Build` (Klasse, Fähigkeit, Waffe, Upgrades, Waffenstufe, Lebensopfer, `StatSheet`), `Supplies` (Energie, Schrott, Medkits, Kerne, Notfallkapsel, Tiefenrausch), `Protection` (Unverwundbarkeit, Schild, Barriere), `AbilityState` (Abklingzeit, laufende Wirkungen, Sperren, Blutrausch), `MeleeState` (Schlag und Kombination) und `MoveState` (Sprung, Ausweichen, Schub, Stampfer, Nachbrenner). `Build`, `Supplies` und `MoveState` rechnen und prüfen selbst, was sie wissen (Information Expert); `Protection`, `AbilityState` und `MeleeState` sind Zustandsteile ohne eigene Regeln: Sie halten Werte und Abfragen und setzen sich beim Raumeintritt zurück, ihre Regeln liegen bei den Mitarbeitern, die ihr Klassenkommentar nennt. Übergänge, die mehrere Teile betreffen, bleiben am `Player`: `recompute` kappt Leben, Energie, Schild und Medkits auf neue Höchstwerte, dazu `install`, `heal`, `enterRoom` und das Wiederherstellen. Oberfläche und Anwendung lesen über die öffentlichen Abfragen der Teile (`player().supplies().cores()`), die Mitarbeiter der Domäne schreiben deren paketinterne Felder. Leben, Lage und Zustände erbt `Player` weiter von `Actor`, wie `Enemy`.

**Begründung.** Jedes Teil weiss genau eine Sache und hat einen Grund, sich zu ändern (hohe Kohäsion); sein Klassenkommentar nennt, wer seine Felder schreibt, etwa `PlayerHurt` und `PlayerMotor` bei `Protection`. Die Mitarbeiter erreichen die Teile weiter über die Figur (etwa `p.protection.shield` in `PlayerHurt`), hängen aber nur am Teil, dessen Felder sie lesen oder schreiben; Oberfläche und Anwendung sehen von jedem Teil nur die Abfragen (geringere Kopplung). Die Vererbung von `Actor` bleibt, weil die Figur ein Akteur ist; die Teile dagegen hat sie.

**Verworfen.** Ein Obertyp mit den Feldern und `Player` als einziger Unterklasse: Die Datei wäre kürzer geworden, die Klasse gleich breit, und eine Ist-ein-Beziehung gibt es nicht. Die Felder in der einen Klasse zu lassen und nur die Methoden zu ordnen: Die Felder gehören zu sechs Themen mit verschiedenen Schreibern; jede Änderung an Schlag oder Sprung hätte weiter dieselbe Datei berührt wie Vorräte und Kampfwerte.

**Fundstelle.** `domain/Player.java` (`recompute`, `enterRoom`), `domain/Supplies.java`, `domain/Protection.java`, `domain/MoveState.java`; Diagramm [04-design-classes](diagrams/04-design-classes.svg).

## E-14 · State-Muster für die Bildschirme

**Ausgangslage.** Der Bildschirm des Fensters war nur eine Kennung `ScreenId`. Der Bildschirmzustand und die Tastenverteilung verzweigten mit `switch` über diese Kennung: um zu zeichnen, die Musikdämpfung zu wählen, zu entscheiden, ob ein Bildschirm über dem angehaltenen Tauchgang liegt, und um Escape und die übrigen Tasten auszuführen. Gezeichnet wurde in zwei grossen Sammelklassen, eine für die Menüs und eine für die Bildschirme des Tauchgangs. Ein neuer Bildschirm hiess, jede dieser Verzweigungen zu ändern.

**Entscheid.** State-Muster. Kontext ist `ScreenFlow` (`ui/ScreenFlow.java`): Er hält die Kennung des aktuellen Bildschirms und eine Tabelle `EnumMap<ScreenId, Screen>` und schlägt den Zustand mit `current()` bei jedem Aufruf nach, damit ein Wechsel sofort wirkt. Zustand ist die Schnittstelle `Screen` (`ui/Screen.java`) mit `draw`, `escape` und `key` sowie Abfragen wie `musicDamping`, `overPausedRun` und `showsPanel`; ihre `default`-Methoden gelten für die Menüs ausserhalb des Tauchgangs, und jeder Bildschirm überschreibt nur, worin er abweicht. Konkrete Zustände sind 16 Bildschirmklassen, darunter `PlayScreen` für das laufende Spiel ohne Bordsystem. Die einfache Fabrik `Screens` erzeugt jeden Bildschirm einmal je Fenster und ordnet ihn in `byId()` mit einem erschöpfenden `switch` seiner Kennung zu. `KeyRouter` gibt Escape und Tasten an den aktuellen Zustand weiter, mit `KeyContext` als Parameterobjekt. Die Bildschirme und ihre Hilfsklassen (etwa die Angebotskarten `OfferCards`) sehen das Fenster nur über zwei Rollen: `ScreenNavigation` für die Wechsel (umgesetzt von `ScreenFlow`) und `ScreenServices` für Dienst, Tauchgang, Grafikbank und Meldungen (umgesetzt von `GameWindow`).

**Begründung.** Was ein Bildschirm zeichnet, wie er auf Escape reagiert und ob er die Musik dämpft, steht in seiner Klasse (hohe Kohäsion); `ScreenFlow` hält nur noch Wechsel und Nachschlagen. Die Bildschirme hängen an zwei schmalen Rollen statt am ganzen Fenster (geringe Kopplung). Um einen Bildschirm hinzuzufügen, ändert man heute:

1. Eine neue Klasse, die `Screen` umsetzt und nur überschreibt, worin sie abweicht.
2. Eine Konstante in `ScreenId` sowie ein Feld und einen `case` in `Screens`; fehlt der `case`, meldet der Compiler den unvollständigen `switch`.
3. Einen Wechsel in `ScreenNavigation` und seine Umsetzung in `ScreenFlow`.

**Verworfen.** Den `switch` über die Kennung zu behalten: Je Frage an den Bildschirm gäbe es weiter eine Verzweigung, und ein neuer Bildschirm berührte alle. Zustände, die ihren Folgezustand selbst zurückgeben: Wechsel kommen auch von aussen (Fokusverlust in `GameWindow`, Level-Up und Ergebnis aus `RunSession`, Startparameter), eine Rückgabe aus dem Zustand hätte diese Stellen nicht erfasst. Jeder Wechsel ist deshalb eine benannte Methode von `ScreenFlow` (`pause()`, `levelUp()`, `showOutcome()` …); nur sie setzen die Kennung.

**Fundstelle.** `ui/ScreenFlow.java` (`current`, die Wechsel wie `pause()` und `showOutcome()`, privat `setScreen`), `ui/Screen.java`, `ui/Screens.java` (`byId`), `ui/PlayScreen.java`, `ui/KeyRouter.java`; Diagramm [12-navigation](diagrams/12-navigation.svg).
