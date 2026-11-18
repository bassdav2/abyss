package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.application.Cosmetics;
import ch.zhaw.abyss.application.Settings;
import ch.zhaw.abyss.domain.ActiveModule;
import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.RunCheckpoint;
import ch.zhaw.abyss.domain.RunSetup;
import ch.zhaw.abyss.domain.StatSheet;
import ch.zhaw.abyss.domain.Weapon;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;

/**
 * Katalog der festen Szenen der Weltbild-Sollwerte: Raumeingänge mit Ausrüstung und die Ausschnitte
 * der Kämpfe, die gezeichnet werden. Alle Szenen liegen auf der Route mit dem Startwert {@link
 * #SEED}; die Raumeingänge entstehen wie in den Bildproben des Endgames aus einer Raum-Sicherung.
 *
 * <p>Die Zeiten der Ausschnitte sind an diesem Stand des Spiels abgelesen: Nach dem Vorlauf zeigt
 * der Ausschnitt die im Namen und im Kommentar genannte Mechanik. Die Sollzeile hält fest, welcher
 * Raumzustand und welche Bedrohung galten, welche Muster des Wächters und wie viele Gegner zu sehen
 * waren. Die Zahlen hinter den Mustern im Kommentar sind die Musternummern der Sollzeile.
 */
public final class WorldFrameCatalog {
    /** Startwert der Route aller Szenen, wie in den Bildproben des Endgames. */
    public static final long SEED = 4242;

    /** Bilder je Sekunde der meisten Szenen: acht Simulationsschritte je Bild. */
    public static final int STANDARD_RATE = 15;

    /** Bilder je Sekunde des Spiels: zwei Simulationsschritte je Bild. */
    public static final int GAME_RATE = 60;

    /**
     * Bilder je Sekunde der langen Wächterszenen: zwölf Simulationsschritte je Bild, die längste
     * Bilddauer, die das Fenster zulässt.
     */
    public static final int BOSS_RATE = 10;

    /** Aussehen der Figur in der Szene mit anderem Aussehen. */
    public static final Cosmetics OTHER_LOOK = new Cosmetics(5, 2, 3, 0);

    /** Ruhige Darstellung: kein Wackeln, weniger Partikel, Blenden statt Bewegung. */
    public static final Settings CALM = settings(true, Settings.DEFAULT.screenShake(), true);

    /** Kamerawackeln abgeschaltet. */
    public static final Settings STEADY = settings(false, 0, true);

    /** Schadenszahlen abgeschaltet. */
    public static final Settings NO_NUMBERS =
            settings(false, Settings.DEFAULT.screenShake(), false);

    /** Energie der Figur am Raumeingang. */
    private static final double ENTRY_ENERGY = 50;

    /** Reparatursets der Figur am Raumeingang. */
    private static final int ENTRY_REPAIR_KITS = 2;

    /** Schrott der Figur am Raumeingang; reicht für Käufe bei Händlerin und Werkstatt. */
    private static final int ENTRY_SALVAGE = 400;

    /** Werkstattstufen der Waffe je Zyklus. */
    private static final int WEAPON_LEVELS_PER_CYCLE = 3;

    /** Bonusintegrität aus dem Archiv im ersten Zyklus. */
    private static final double BONUS_HEALTH = 200;

    /** Zusätzliche Bonusintegrität je Zyklus. */
    private static final double BONUS_HEALTH_PER_CYCLE = 300;

    /** Bonusintegrität des Entdeckermodus, mit dem alle Szenen spielen. */
    private static final double EXPLORER_HEALTH = 50;

    /** Überladungsstufe im ersten Zyklus. */
    private static final int LEVEL = 20;

    /** Zusätzliche Überladungsstufen je Zyklus. */
    private static final int LEVELS_PER_CYCLE = 30;

    /** Gezeichnete Sekunden einer Waffenübung: drei Runden des Drehbuchs. */
    private static final double DRILL_SECONDS = 3;

    private WorldFrameCatalog() {}

    private static Settings settings(boolean reducedMotion, double shake, boolean numbers) {
        var base = Settings.DEFAULT;
        return new Settings(
                base.masterVolume(),
                base.musicVolume(),
                reducedMotion,
                base.fullscreen(),
                base.explorer(),
                shake,
                base.retroFilter(),
                numbers);
    }

    /** Ausrüstung der Figur am Raumeingang. */
    public enum Gear {
        /** Schmaler Build für die Wächter des ersten Zyklus, damit alle Phasen zu sehen sind. */
        STARTER,
        /** Starker Build für den zweiten Zyklus mit Kreiselmessern, Teslafeld und Klingenwelle. */
        VETERAN,
        /** Build für die grössten Schwärme des dritten Zyklus. */
        SWARM,
        /** Jedes Modul ohne Fluch einmal: füllt die Modulanzeige und zeigt alle Wirkungen. */
        COMPLETE;

        /**
         * @return Module mit Stufen
         */
        public Map<Item, Integer> items() {
            var items = new EnumMap<Item, Integer>(Item.class);
            switch (this) {
                case STARTER -> starter(items);
                case VETERAN -> veteran(items);
                case SWARM -> swarm(items);
                case COMPLETE -> complete(items);
            }
            return items;
        }

        private static void starter(Map<Item, Integer> items) {
            items.put(Item.PLATING, 3);
            items.put(Item.MEDICAL, 4);
            items.put(Item.NANITES, 2);
            items.put(Item.SHIELD_CELL, 2);
        }

        /** Grundstock der starken Builds: sechs häufige und fünf seltene Module in einer Stufe. */
        private static void broad(Map<Item, Integer> items, int common, int rare) {
            items.put(Item.SERVO, common);
            items.put(Item.PLATING, common);
            items.put(Item.MEDICAL, common);
            items.put(Item.OVERCLOCK, common);
            items.put(Item.AREA, common);
            items.put(Item.LENS, common);
            items.put(Item.NANITES, rare);
            items.put(Item.ORBITAL, rare);
            items.put(Item.TESLA_FIELD, rare);
            items.put(Item.SHIELD_CELL, rare);
            items.put(Item.BLADE_WAVE, rare);
        }

        private static void veteran(Map<Item, Integer> items) {
            broad(items, 6, 5);
            unleashed(items);
        }

        private static void swarm(Map<Item, Integer> items) {
            broad(items, 8, 5);
            unleashed(items);
            items.put(Item.MULTISHOT, 3);
            items.put(Item.TEMPEST, 1);
            items.put(Item.LIMIT_BREAK, 2);
            items.put(Item.SERVO, 12);
        }

        /** Entfesselungen und Zusätze der starken Builds. */
        private static void unleashed(Map<Item, Integer> items) {
            items.put(Item.ORBITAL, 6);
            items.put(Item.STORM_BLADES, 1);
            items.put(Item.ARC_COIL, 2);
            items.put(Item.THUNDERHEAD, 1);
            items.put(Item.SECOND_HEART, 1);
        }

        private static void complete(Map<Item, Integer> items) {
            for (var item : Item.values()) if (!item.cursed()) items.put(item, 1);
        }
    }

    /**
     * Raumeingang einer Szene.
     *
     * @param cycle Zyklus ab 0
     * @param depth Raumposition
     * @param branch Abzweig des Raums; die Räume davor liegen auf Abzweig 0
     * @param pressure Druckstufe
     * @param diver Klasse
     * @param weapon Waffe
     * @param module aktives Modul
     * @param gear Ausrüstung
     * @param pendingLevelUps offene Levelaufstiege
     */
    public record Entry(
            int cycle,
            int depth,
            int branch,
            int pressure,
            DiverClass diver,
            Weapon weapon,
            ActiveModule module,
            Gear gear,
            int pendingLevelUps) {
        /**
         * Raumeingang des Mechanikers mit Schraubenschlüssel und Druckwelle ohne Druckstufe.
         *
         * @param cycle Zyklus ab 0
         * @param depth Raumposition
         * @param branch Abzweig des Raums
         * @param gear Ausrüstung
         * @return Raumeingang
         */
        public static Entry of(int cycle, int depth, int branch, Gear gear) {
            return new Entry(
                    cycle,
                    depth,
                    branch,
                    0,
                    DiverClass.MECHANIC,
                    Weapon.WRENCH,
                    ActiveModule.PULSE,
                    gear,
                    0);
        }

        /**
         * @param otherDiver Klasse
         * @param otherWeapon Waffe
         * @param otherModule aktives Modul
         * @return derselbe Raumeingang mit anderer Klasse, Waffe und anderem Modul
         */
        public Entry with(DiverClass otherDiver, Weapon otherWeapon, ActiveModule otherModule) {
            return new Entry(
                    cycle,
                    depth,
                    branch,
                    pressure,
                    otherDiver,
                    otherWeapon,
                    otherModule,
                    gear,
                    pendingLevelUps);
        }

        /**
         * @param level Druckstufe
         * @return derselbe Raumeingang auf dieser Druckstufe
         */
        public Entry atPressure(int level) {
            return new Entry(
                    cycle, depth, branch, level, diver, weapon, module, gear, pendingLevelUps);
        }

        /**
         * @param count offene Levelaufstiege
         * @return derselbe Raumeingang mit offenen Levelaufstiegen
         */
        public Entry withPendingLevelUps(int count) {
            return new Entry(cycle, depth, branch, pressure, diver, weapon, module, gear, count);
        }

        /**
         * Stellt den Tauchgang am Raumeingang her, wie beim Fortsetzen eines Spielstands.
         *
         * @return Tauchgang zu Beginn des Raums
         */
        public GameRun run() {
            var pool = EnumSet.noneOf(Item.class);
            pool.addAll(Item.lootable());
            return GameRun.restore(checkpoint(), pool, EnumSet.allOf(Weapon.class));
        }

        private RunCheckpoint checkpoint() {
            var items = gear.items();
            int weaponLevel = Math.min(Weapon.MAX_LEVEL, cycle * WEAPON_LEVELS_PER_CYCLE);
            double bonus = BONUS_HEALTH + BONUS_HEALTH_PER_CYCLE * cycle;
            double health =
                    StatSheet.compute(diver, weapon, weaponLevel, items, bonus + EXPLORER_HEALTH)
                            .maxHealth();
            return new RunCheckpoint(
                    SEED,
                    cycle,
                    pressure,
                    depth,
                    branch,
                    diver,
                    weapon,
                    weaponLevel,
                    module,
                    true,
                    health,
                    ENTRY_ENERGY,
                    ENTRY_SALVAGE,
                    ENTRY_REPAIR_KITS,
                    items,
                    0,
                    0,
                    route(),
                    0,
                    false,
                    0,
                    0,
                    bonus,
                    LEVEL + cycle * LEVELS_PER_CYCLE,
                    0,
                    pendingLevelUps);
        }

        private List<Integer> route() {
            var route = new ArrayList<Integer>();
            for (int room = 0; room < depth; room++) route.add(0);
            route.add(branch);
            return route;
        }
    }

    /**
     * Ausschnitt eines Kampfes, den der Testspieler spielt.
     *
     * @param name Name der Szene in der Sollzeile
     * @param entry Raumeingang
     * @param leadSeconds Vorlauf in simulierten Sekunden, der ohne Darstellung gespielt wird
     * @param shownSeconds gezeichnete simulierte Sekunden
     * @param rate Bilder je Sekunde
     * @param settings Einstellungen der Darstellung
     * @param look Aussehen der Figur
     */
    public record Fight(
            String name,
            Entry entry,
            double leadSeconds,
            double shownSeconds,
            int rate,
            Settings settings,
            Cosmetics look) {
        /**
         * Ausschnitt mit Standardeinstellungen, Standardaussehen und der üblichen Bildrate.
         *
         * @param name Name der Szene
         * @param entry Raumeingang
         * @param leadSeconds Vorlauf in simulierten Sekunden
         * @param shownSeconds gezeichnete simulierte Sekunden
         * @return Ausschnitt
         */
        public static Fight of(String name, Entry entry, double leadSeconds, double shownSeconds) {
            return new Fight(
                    name,
                    entry,
                    leadSeconds,
                    shownSeconds,
                    STANDARD_RATE,
                    Settings.DEFAULT,
                    Cosmetics.DEFAULT);
        }

        /**
         * @param otherName Name der Variante
         * @param otherSettings Einstellungen der Variante
         * @param otherLook Aussehen der Variante
         * @return derselbe Ausschnitt mit anderen Einstellungen und anderem Aussehen
         */
        public Fight variant(String otherName, Settings otherSettings, Cosmetics otherLook) {
            return new Fight(
                    otherName, entry, leadSeconds, shownSeconds, rate, otherSettings, otherLook);
        }

        /**
         * @param otherRate Bilder je Sekunde
         * @return derselbe Ausschnitt mit anderer Bildrate
         */
        public Fight atRate(int otherRate) {
            return new Fight(name, entry, leadSeconds, shownSeconds, otherRate, settings, look);
        }
    }

    /**
     * @return Ausschnitte mit allen Mustern der fünf Wächter
     */
    public static List<Fight> bosses() {
        var fights = new ArrayList<Fight>();
        fights.addAll(warden());
        fights.addAll(reactor());
        fights.addAll(brood());
        fights.addAll(captain());
        fights.addAll(empress());
        return fights;
    }

    /** Schottmeister im dritten Zyklus mit seinen entfesselten Mustern. */
    private static List<Fight> warden() {
        var entry = Entry.of(2, 4, 0, Gear.VETERAN);
        return List.of(
                // Ansturm 0, Nieten 7, Anker 5, Finte 4, Stampfer 1
                boss("waechter-ansturm", entry, 0, 19),
                // Verstärkung 2, Sprung 3, Anker 5, Trümmerregen 6
                boss("waechter-truemmerregen", entry, 33.5, 10));
    }

    /** Reaktorkern im ersten Zyklus. */
    private static List<Fight> reactor() {
        var entry = Entry.of(0, 10, 0, Gear.STARTER);
        return List.of(
                // Fächer 0, Welle 1, Spirale 4
                boss("reaktor-faecher", entry, 0, 12),
                // Strahl 2, Gitter 5, Fächer 0
                boss("reaktor-gitter", entry, 34.5, 7.5),
                // Puls 3, Fächer 0, Strahl 2, Kernschmelze 6
                boss("reaktor-kernschmelze", entry, 53, 15));
    }

    /** Brutmutter im ersten Zyklus und entfesselt im zweiten. */
    private static List<Fight> brood() {
        var entry = Entry.of(0, 16, 0, Gear.STARTER);
        return List.of(
                // Vorstoss 0, Spucken 1, Eier 4
                boss("brut-eier", entry, 0, 10),
                // Tinte 5, Vorstoss 0, Brut 2, Wirbel 6
                boss("brut-tinte", entry, 35.5, 14),
                // Sturzflug 3
                boss("brut-sturzflug", entry, 72, 4.5),
                // Entfesselt: Sporen 7, Vorstoss 0, Eier 4, Fischschwarm 8
                boss("brut-fischschwarm", Entry.of(1, 16, 0, Gear.VETERAN), 4.5, 11.5));
    }

    /** Lotse auf der Brücke des ersten Zyklus; die späten Muster folgen nach Minuten. */
    private static List<Fight> captain() {
        var entry = Entry.of(0, 23, 0, Gear.STARTER);
        return List.of(
                // Harpune 0, Taktfeuer 8, Ansturm 1, Torpedo 5, Zielstrahlen 10, Welle 2
                boss("lotse-taktfeuer", entry, 0, 25),
                // Kreuzfeuer 6, Ankerkette 9, Enterangriff 11, Torpedo 5, Sonarringe 12, Drohnen 3
                boss("lotse-kreuzfeuer", entry, 144.5, 25),
                // Enterkommando 7, Sonarringe 12, Torpedo 5, Kreuzfeuer 6, Sperrfeuer 4
                boss("lotse-enterkommando", entry, 248, 14.5));
    }

    /** Prismenkaiserin auf der Brücke des zweiten Zyklus. */
    private static List<Fight> empress() {
        var entry = Entry.of(1, 23, 0, Gear.VETERAN);
        return List.of(
                // Blitze 0, Lanzen 1, Sprung 3, Regenbogen 4, Sonnentanz 2
                boss("kaiserin-sonnentanz", entry, 0, 24),
                // Aufstieg 8
                boss("kaiserin-aufstieg", entry, 45, 5),
                // Lanzenregen 5, Sprung 3, Brut 6
                boss("kaiserin-lanzenregen", entry, 60.5, 7),
                // Sternsturm 7
                boss("kaiserin-sternsturm", entry, 109, 3.5));
    }

    private static Fight boss(String name, Entry entry, double leadSeconds, double shownSeconds) {
        return Fight.of(name, entry, leadSeconds, shownSeconds).atRate(BOSS_RATE);
    }

    /**
     * @return Ausschnitte mit dem grössten Schwarm, jeder Bedrohung, jedem Raumzustand und jeder
     *     Anlagenart
     */
    public static List<Fight> rooms() {
        var fights = new ArrayList<Fight>();
        fights.addAll(swarms());
        fights.addAll(threats());
        fights.addAll(conditions());
        return fights;
    }

    /** Derselbe Raum des dritten Zyklus: Alarmstufe Rot, Regeneration, Lasergitter. */
    private static List<Fight> swarms() {
        var entry = Entry.of(2, 21, 0, Gear.SWARM);
        return List.of(
                // Erste Welle: über tausend Gegner
                Fight.of("schwarm-alarm", entry, 0, 6),
                // Zweite Welle: über hundertsechzig Geschosse zugleich
                Fight.of("schwarm-geschosse", entry, 30.5, 2.5));
    }

    /**
     * Jede Bedrohung, dazu Stromausfall und Druckleck. Die Kommentare nennen die Anlagen, die im
     * Ausschnitt im Bild liegen.
     */
    private static List<Fight> threats() {
        var pressured = Entry.of(1, 3, 0, Gear.VETERAN).atPressure(RunSetup.MAX_PRESSURE);
        return List.of(
                // Panzerschwarm
                Fight.of("bedrohung-panzerschwarm", Entry.of(1, 19, 0, Gear.VETERAN), 2, 5),
                // Flutwelle; Hydraulikpresse
                Fight.of("bedrohung-flutwelle", Entry.of(2, 6, 0, Gear.SWARM), 0, 6.5),
                // Kolosse; Förderband nach links
                Fight.of("bedrohung-kolosse", Entry.of(1, 3, 0, Gear.VETERAN), 3, 5),
                // Kolosse; Turbinenwind und Lasergitter nach rechts
                Fight.of("anlage-turbinenwind", Entry.of(1, 21, 0, Gear.VETERAN), 17, 4),
                // Höchste Druckstufe: andere Räume, Anzeige der Stufe
                Fight.of("druckstufe-hoechste", pressured, 3, 4),
                // Luftschlag bei Druckleck
                Fight.of("bedrohung-luftschlag", Entry.of(2, 2, 0, Gear.VETERAN), 1, 5),
                // Brutnester bei Stromausfall; Notschalter überlastet das Sicherheitsnetz
                Fight.of("bedrohung-brutnester", Entry.of(1, 18, 0, Gear.VETERAN), 2, 5),
                // Sperrfeuer; Turbinenwind und Lasergitter nach links
                Fight.of("bedrohung-sperrfeuer", Entry.of(0, 18, 0, Gear.STARTER), 1, 6),
                // Regeneration bei Stromausfall; Förderband nach rechts
                Fight.of("bedrohung-regeneration", Entry.of(1, 2, 0, Gear.VETERAN), 0, 4));
    }

    /** Hüllenbruch und Druckleck des ersten Zyklus, dazu die Wäscherei mit Förderband. */
    private static List<Fight> conditions() {
        var breach = Entry.of(0, 9, 0, Gear.STARTER);
        var laundry =
                Entry.of(0, 1, 0, Gear.STARTER)
                        .with(DiverClass.HARPOONER, Weapon.KNIVES, ActiveModule.ARC);
        return List.of(
                // Wasser steigt, die Figur brennt, der Notschalter öffnet das Dampfventil
                Fight.of("zustand-huellenbruch", breach, 10.5, 5),
                // Die letzten Sekunden vor dem Abdichten
                Fight.of("zustand-huellenbruch-ende", breach, 31, 8.9),
                // Druckleck; Dampfdüse, Kältekammer
                Fight.of("zustand-druckleck", Entry.of(0, 12, 1, Gear.STARTER), 13, 5),
                // Förderband nach rechts; der Notschalter feuert einen Torpedo
                Fight.of("anlage-foerderband", laundry, 0, 4.2));
    }

    /**
     * @return derselbe Ausschnitt eines Raums mit Schlagseite in jeder Einstellungsvariante
     */
    public static List<Fight> settings() {
        // Schlagseite, Brutnester, Hydraulikpresse; das Boot krängt ab Sekunde 7.5
        var list = Fight.of("zustand-schlagseite", Entry.of(2, 13, 1, Gear.VETERAN), 6.5, 4);
        var look = Cosmetics.DEFAULT;
        return List.of(
                list,
                list.variant("einstellung-ruhig", CALM, look),
                list.variant("einstellung-ohne-wackeln", STEADY, look),
                list.variant("einstellung-ohne-schadenszahlen", NO_NUMBERS, look),
                list.variant("einstellung-anderes-aussehen", Settings.DEFAULT, OTHER_LOOK),
                list.variant("bildrate-spiel", Settings.DEFAULT, look).atRate(GAME_RATE));
    }

    /**
     * Aufenthalt in einem Raum: Der Testspieler sichert ihn, danach läuft die Figur nach Drehbuch
     * an Bergung oder Station vorbei zum Ausgang und benutzt die Station einmal.
     *
     * @param name Name der Szene in der Sollzeile
     * @param entry Raumeingang
     * @param fightSeconds gezeichnete simulierte Sekunden vor dem Sichern; ist der Kampf kürzer,
     *     beginnt die Szene am Raumeingang
     * @param staySeconds gezeichnete Sekunden nach dem Sichern
     */
    public record Stay(String name, Entry entry, double fightSeconds, double staySeconds) {}

    /**
     * @return Aufenthalte im ersten Raum, in jeder Station und nach Stromausfall und Hüllenbruch
     */
    public static List<Stay> stays() {
        var workshop = Entry.of(0, 5, 0, Gear.STARTER).withPendingLevelUps(1);
        return List.of(
                // Bedienhinweise des ersten Raums, Beutekapsel, Ausgang
                new Stay("aufenthalt-erster-raum", Entry.of(0, 0, 0, Gear.STARTER), 16, 4.5),
                // Vorratslager mit Kisten und Bergung
                new Stay("aufenthalt-lager", Entry.of(0, 1, 1, Gear.STARTER), 0, 4.5),
                // Händlerin, ein Kauf
                new Stay("aufenthalt-haendlerin", Entry.of(0, 2, 1, Gear.STARTER), 0, 4.5),
                // Druckkapelle, ein Handel
                new Stay("aufenthalt-kapelle", Entry.of(0, 3, 1, Gear.STARTER), 0, 4.5),
                // Werkstatt mit offenem Levelaufstieg: Reparatur und ein Kauf
                new Stay("aufenthalt-werkstatt", workshop, 0, 4.5),
                // Stromausfall: nach dem Sichern kehrt der Strom flackernd zurück
                new Stay("aufenthalt-stromausfall", Entry.of(1, 2, 0, Gear.SWARM), 2, 4),
                // Hüllenbruch: nach dem Abdichten wird das Wasser abgepumpt
                new Stay("aufenthalt-huellenbruch", Entry.of(0, 9, 0, Gear.STARTER), 1, 5));
    }

    /**
     * Waffenübung nach Drehbuch: Sprünge, Luft- und Bodenschläge nach rechts, Ausweichen und Modul.
     * Der Testspieler benutzt nicht jede Waffe; hier ist jede einmal zu sehen.
     *
     * @param name Name der Szene in der Sollzeile
     * @param entry Raumeingang mit Klasse, Waffe und Modul
     * @param seconds gezeichnete Sekunden
     * @param rate Bilder je Sekunde
     */
    public record Drill(String name, Entry entry, double seconds, int rate) {}

    /**
     * @return Waffenübungen im ersten Raum mit jeder Waffe, jedem Modul und jeder Klasse, dazu eine
     *     mit allen Modulen in einem Raum des Maschinendecks
     */
    public static List<Drill> drills() {
        var all = Entry.of(0, 7, 0, Gear.COMPLETE);
        return List.of(
                drill(
                        "schraubenschluessel",
                        DiverClass.MECHANIC,
                        Weapon.WRENCH,
                        ActiveModule.PULSE),
                drill("messer", DiverClass.HARPOONER, Weapon.KNIVES, ActiveModule.ARC),
                drill("brennlanze", DiverClass.WELDER, Weapon.TORCH_LANCE, ActiveModule.AEGIS),
                drill("anker", DiverClass.TITAN, Weapon.ANCHOR, ActiveModule.TORPEDO),
                drill("harpune", DiverClass.SPARK, Weapon.HARPOON, ActiveModule.SONAR),
                drill("tesla", DiverClass.MECHANIC, Weapon.TESLA, ActiveModule.CRYO),
                drill("greifer", DiverClass.HARPOONER, Weapon.GRAPPLE, ActiveModule.DRONE),
                drill("bohrer", DiverClass.WELDER, Weapon.DRILL, ActiveModule.OVERDRIVE),
                drill("plasma", DiverClass.TITAN, Weapon.PLASMA, ActiveModule.PULSE),
                drill("sense", DiverClass.SPARK, Weapon.SCYTHE, ActiveModule.ARC),
                new Drill("uebung-alle-module", all, DRILL_SECONDS, STANDARD_RATE));
    }

    private static Drill drill(String name, DiverClass diver, Weapon weapon, ActiveModule module) {
        var entry = Entry.of(0, 0, 0, Gear.STARTER).with(diver, weapon, module);
        return new Drill("uebung-" + name, entry, DRILL_SECONDS, STANDARD_RATE);
    }
}
