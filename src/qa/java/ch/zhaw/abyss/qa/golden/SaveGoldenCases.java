package ch.zhaw.abyss.qa.golden;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Eingaben der Spielstand-Sollwerte als Tabellen: die festen Dateien unter {@code golden/saves},
 * daraus abgeleitete Grenzfälle und die Namen, die heute in Spielständen stehen dürfen. Ein
 * Grenzfall entsteht aus einer Grundlage und wenigen Änderungen an einzelnen Zeilen; so bleibt
 * sichtbar, was ihn ausmacht.
 *
 * <p>Schreibweise einer Änderung: {@code schluessel=wert} setzt oder ersetzt eine Zeile, {@code
 * -schluessel} entfernt sie, {@code +text} hängt eine Zeile unverändert an.
 *
 * <p>Die Namenslisten sind bewusst ausgeschrieben und nicht aus den Aufzählungen gelesen: Sie
 * halten fest, welche Namen ein Spielstand von heute enthält. Wird eine Konstante umbenannt, liest
 * das Spiel alte Spielstände anders, und genau das zeigen die Sollwerte.
 */
final class SaveGoldenCases {
    /**
     * Profil im Format 3, so wie das Spiel es schreibt; jeder Schlüssel weicht von der Vorgabe ab.
     */
    static final String PROFILE_V3 = "profile-v3.properties";

    /** Raum-Sicherung im Format 3, so wie das Spiel sie schreibt; jeder Schlüssel weicht ab. */
    static final String CHECKPOINT_V3 = "checkpoint-v3.properties";

    /** Profil im Format 2 mit allen Schlüsseln, die dieses Format kannte. */
    static final String PROFILE_V2 = "profile-v2.properties";

    /** Raum-Sicherung im Format 2 mit allen Schlüsseln, die dieses Format kannte. */
    static final String CHECKPOINT_V2 = "checkpoint-v2.properties";

    /** Profil im Format 2, wie es das Werkzeug für Bildschirmaufnahmen schreibt. */
    static final String PROFILE_TOOL = "profile-v2-capture.properties";

    /** Raum-Sicherung im Format 2, wie sie das Werkzeug für Bildschirmaufnahmen schreibt. */
    static final String CHECKPOINT_TOOL = "checkpoint-v2-capture.properties";

    /** Profil im Format 1 mit allen Schlüsseln, die dieses Format kannte. */
    static final String PROFILE_V1 = "profile-v1.properties";

    /** Raum-Sicherung im Format 1 mit allen Schlüsseln, die dieses Format kannte. */
    static final String CHECKPOINT_V1 = "checkpoint-v1.properties";

    /** Grösste Datei in Byte, die das Spiel noch liest: 64 KiB. */
    static final int MAX_FILE_BYTES = 64 * 1024;

    /** Raumzahl eines Zyklus; Raumnummern in Spielständen laufen von 0 bis 23. */
    static final int ROOMS = 24;

    /** Höchster Fortschritt (weitester Raum), den ein Profil im Format 1 enthalten konnte. */
    static final int BEST_ROOM_V1 = 12;

    /** Höchster Fortschritt (weitester Raum), den ein Profil im Format 2 enthalten konnte. */
    static final int BEST_ROOM_V2 = 18;

    /** Zahl der Räume, die eine Raum-Sicherung im Format 1 kennen konnte. */
    static final int ROOMS_V1 = 12;

    /** Räume, für die das Werkzeug für Bildschirmaufnahmen Raum-Sicherungen schreibt. */
    static final List<Integer> TOOL_ROOMS = List.of(0, 3, 4, 5, 8, 9, 10, 13, 14, 17);

    /** Namen der Klassen, wie sie in Spielständen stehen. */
    static final List<String> DIVERS = names("MECHANIC,HARPOONER,WELDER,TITAN,SPARK");

    /** Namen der Waffen, wie sie in Spielständen stehen. */
    static final List<String> WEAPONS =
            names("WRENCH,KNIVES,TORCH_LANCE,ANCHOR,HARPOON,TESLA,GRAPPLE,DRILL,PLASMA,SCYTHE");

    /** Namen der aktiven Module, wie sie in Spielständen stehen. */
    static final List<String> MODULES = names("PULSE,ARC,AEGIS,TORPEDO,SONAR,CRYO,DRONE,OVERDRIVE");

    /** Namen der Module mit Stufen, wie sie in Spielständen stehen. */
    static final List<String> ITEMS =
            names(
                    "SERVO,PLATING,CAPACITOR,MEDICAL,COOLANT,RECOVERY,LANCE,OVERCLOCK,THRUSTER,"
                            + "SIPHON,REGEN,MAGNET,LENS,BALLAST,IGNITER,CRYO_COIL,TOOLBELT,SPIKES,"
                            + "AREA,CHARGER,BLOODRUSH,ARC_COIL,JETPACK,ADRENALINE,AMBUSH,"
                            + "AFTERBURNER,DASH_BLADE,VALVE,CHAIN_REACTION,NANITES,BARRIER,LANTERN,"
                            + "DEPTH_RUSH,SHIELD_CELL,HOMING,CRIT_DAMAGE,BLADE_WAVE,ORBITAL,"
                            + "TESLA_FIELD,MULTISHOT,COMPASS,SECOND_HEART,PHASE_CORE,SINGULARITY,"
                            + "LEVIATHAN_TOOTH,OVERCHARGE,NOVA,GLASS_HULL,GREED,FEVER,LIMIT_BREAK,"
                            + "STORM_BLADES,THUNDERHEAD,SUPERNOVA,TEMPEST,MISSILE_SWARM,DEATH_EYE,"
                            + "BASTION,INFERNO,ABSOLUTE_ZERO,BLOOD_PACT,PHASE_STORM");

    /** Namen der Erfolge, wie sie in Spielständen stehen. */
    static final List<String> ACHIEVEMENTS =
            names(
                    "FIRST_ROOM,WARDEN,REACTOR,BROOD,BRIDGE,CYCLE,PRESSURE,COLLECTOR,CODEX,LEGENDS,"
                            + "CURSED,HUNTER,HOARDER,RESONANCE,SEALED,SEAWORTHY,SMUGGLER,DARKNESS,"
                            + "RED_ALERT,FLOODED,WIN_MECHANIC,WIN_HARPOONER,WIN_WELDER,WIN_TITAN,"
                            + "WIN_SPARK,ALL_CLASSES,ABYSS,TRIAL,UNLEASHED,OVERCRIT,DEEP,EMPRESS");

    /** Kennungen der Freischaltungen, wie sie in Spielständen stehen. */
    static final List<String> UNLOCKS =
            names(
                    "diver:HARPOONER,diver:WELDER,diver:TITAN,diver:SPARK,weapon:TORCH_LANCE,"
                        + "weapon:ANCHOR,weapon:HARPOON,weapon:TESLA,weapon:GRAPPLE,module:ARC,"
                        + "module:AEGIS,module:TORPEDO,module:SONAR,module:CRYO,module:DRONE,"
                        + "module:OVERDRIVE,item:CHAIN_REACTION,item:LANTERN,item:DEPTH_RUSH,"
                        + "item:HOMING,item:COMPASS,item:PHASE_CORE,item:SINGULARITY,"
                        + "item:LEVIATHAN_TOOTH,item:NOVA,perk:hull1,perk:hull2,perk:hull3,"
                        + "perk:kit,perk:scrap,cosmetic:suit:2,cosmetic:suit:3,cosmetic:suit:4,"
                        + "cosmetic:suit:5,cosmetic:suit:6,cosmetic:suit:7,cosmetic:helmet:2,"
                        + "cosmetic:helmet:3,cosmetic:visor:2,cosmetic:visor:3,cosmetic:visor:4,"
                        + "cosmetic:visor:5,cosmetic:trim:2,cosmetic:trim:3");

    /** Kennungen der Laufbahnknoten, wie sie in Spielständen stehen. */
    static final List<String> NODES =
            names(
                    "d.dmg1,d.dmg2,d.speed,d.crit,d.dmg3,d.xp1,d.magnet,d.xp2,d.choice,d.start,"
                            + "d.hp1,d.armor1,d.area,d.hp2,d.armor2,d.eye,a.forge1,a.forge2,"
                            + "a.forge3,a.master,a.hollow,a.loot,a.rotor,a.blast,a.double,a.armory,"
                            + "b.cores1,b.cores2,b.cores3,b.bait,b.hunger,b.rush,b.press,b.cards,"
                            + "b.rotor,b.leviathan,m.1,m.2,m.3,m.4,m.5,m.6,m.7,m.cap,h.1,h.2,h.3,"
                            + "h.4,h.5,h.6,h.7,h.cap,w.1,w.2,w.3,w.4,w.5,w.6,w.7,w.cap,t.1,t.2,t.3,"
                            + "t.4,t.5,t.6,t.7,t.cap,s.1,s.2,s.3,s.4,s.5,s.6,s.7,s.cap");

    /** Name eines Falls je Raum: Raumnummer zweistellig. */
    static final String ROOM_NAME = "raum=%02d";

    /** Kennzeichen einer Änderung, die eine Zeile entfernt. */
    private static final String REMOVE = "-";

    /** Kennzeichen einer Änderung, die eine Zeile unverändert anhängt. */
    private static final String APPEND = "+";

    /** Trenner zwischen Schlüssel und Wert in den Spielstand-Dateien. */
    private static final String ASSIGN = "=";

    /** Zeilenende der abgeleiteten Eingaben. */
    private static final String LINE_END = "\n";

    /** Beginn der Kommentarzeile, mit der eine Datei auf eine feste Grösse aufgefüllt wird. */
    private static final String PADDING_START = "#";

    /** Zeichen, mit dem eine Datei auf eine feste Grösse aufgefüllt wird. */
    private static final String PADDING = "x";

    /** Leerzeichen, wie es in Werten von Grenzfällen vorkommt. */
    private static final String SPACE = " ";

    /** Zeichen, das ein Leerzeichen im Namen eines Falls sichtbar macht. */
    private static final String VISIBLE_SPACE = "\u2423";

    /** Zwei Byte, die in UTF-8 nie vorkommen. */
    private static final byte[] INVALID_UTF8 = {(byte) 0xff, (byte) 0xfe};

    /** Markierung der Bytereihenfolge, die manche Editoren an den Dateianfang setzen. */
    private static final String BYTE_ORDER_MARK = "﻿";

    private SaveGoldenCases() {}

    /**
     * Eine Eingabedatei.
     *
     * @param name Name des Falls in den Sollzeilen
     * @param content Inhalt der Datei oder {@code null}, wenn die Datei fehlt
     */
    record FileCase(String name, byte[] content) {}

    /**
     * Eine Gruppe von Grenzfällen mit gemeinsamer Grundlage.
     *
     * @param name Name der Gruppe in den Sollzeilen
     * @param base Inhalt der Grundlage; {@code null}, wenn die Fälle für sich stehen und ihr
     *     Ergebnis vollständig aufgezeichnet wird
     * @param cases Fälle in fester Reihenfolge
     */
    record Family(String name, String base, List<FileCase> cases) {}

    // ---------------------------------------------------------------------------------------------
    // Bausteine
    // ---------------------------------------------------------------------------------------------

    /**
     * Wendet Änderungen auf den Inhalt einer Spielstand-Datei an.
     *
     * @param base Inhalt der Grundlage
     * @param changes Änderungen in der Schreibweise dieser Klasse
     * @return geänderter Inhalt
     */
    static String apply(String base, String... changes) {
        var lines = new ArrayList<>(base.lines().toList());
        for (String change : changes) {
            if (change.startsWith(APPEND)) {
                lines.add(change.substring(APPEND.length()));
                continue;
            }
            boolean removal = change.startsWith(REMOVE);
            String key =
                    removal
                            ? change.substring(REMOVE.length())
                            : change.substring(0, change.indexOf(ASSIGN));
            lines.removeIf(line -> line.startsWith(key + ASSIGN));
            if (!removal) lines.add(change);
        }
        return String.join(LINE_END, lines) + LINE_END;
    }

    private static FileCase changed(String name, String base, String... changes) {
        return new FileCase(name, SaveGoldenStore.bytes(apply(base, changes)));
    }

    private static FileCase text(String name, String text) {
        return new FileCase(name, SaveGoldenStore.bytes(text));
    }

    /** Je Änderung ein Fall, der so heisst wie die Änderung. */
    private static List<FileCase> each(String base, String... changes) {
        var cases = new ArrayList<FileCase>();
        for (String change : changes)
            cases.add(changed(change.replace(SPACE, VISIBLE_SPACE), base, change));
        return cases;
    }

    /** Füllt eine Datei mit einer Kommentarzeile auf genau die verlangte Grösse auf. */
    private static FileCase padded(String name, String base, int size) {
        int missing = size - SaveGoldenStore.bytes(base).length - PADDING_START.length();
        String padding = PADDING_START + PADDING.repeat(missing - LINE_END.length()) + LINE_END;
        return text(name, base + padding);
    }

    private static FileCase invalidEncoding(String name, String base) {
        var content = new ByteArrayOutputStream();
        content.writeBytes(SaveGoldenStore.bytes(base));
        content.writeBytes(INVALID_UTF8);
        return new FileCase(name, content.toByteArray());
    }

    private static List<String> names(String joined) {
        return List.of(joined.split(","));
    }

    /**
     * @param count Anzahl Einträge
     * @param branch Abzweig, der an jeder Stelle steht
     * @return Weg mit dieser Zahl gleicher Einträge
     */
    static String route(int count, int branch) {
        var entries = new ArrayList<String>();
        for (int index = 0; index < count; index++) entries.add(Integer.toString(branch));
        return String.join(",", entries);
    }

    /**
     * Raum-Sicherung des Werkzeugs für einen anderen Raum, so wie das Werkzeug sie schreibt: Raum
     * und Weg aus lauter Nullen passen zueinander.
     *
     * @param tool Inhalt der festen Datei des Werkzeugs
     * @param room Raumnummer ab 0
     * @return Inhalt der Datei für diesen Raum
     */
    static String toolCheckpoint(String tool, int room) {
        return apply(tool, "depth=" + room, "route=" + route(room + 1, 0));
    }

    // ---------------------------------------------------------------------------------------------
    // Grenzfälle des Profils
    // ---------------------------------------------------------------------------------------------

    /**
     * @param v3 Inhalt des Profils im Format 3
     * @param v2 Inhalt des Profils im Format 2
     * @param v1 Inhalt des Profils im Format 1
     * @return alle Gruppen von Grenzfällen des Profils
     */
    static List<Family> profileFamilies(String v3, String v2, String v1) {
        return List.of(
                new Family("ohne-grundlage", null, standalone("version=3\n")),
                new Family("version", v3, versions(v3)),
                new Family("datei", v3, files(v3)),
                new Family("schluessel-und-namen", v3, profileKeys(v3)),
                new Family("vorbereitung", v3, profileLoadouts(v3)),
                new Family("bereich", v3, profileRanges(v3)),
                new Family("zahlen", v3, profileNumbers(v3)),
                new Family("format2", v2, profileSecondFormat(v2, v3)),
                new Family("format2-fortschritt", v2, progress(v2, BEST_ROOM_V2)),
                new Family("format1", v1, profileFirstFormat(v1)),
                new Family("format1-fortschritt", v1, progress(v1, BEST_ROOM_V1)),
                new Family("namen", v3, profileNames(v3)));
    }

    private static List<FileCase> standalone(String minimal) {
        return List.of(
                new FileCase("datei-fehlt", null),
                text("nur-pflichtangaben", minimal),
                text("leere-datei", ""),
                text("nur-kommentar", "#ABYSS local save\n"));
    }

    private static List<FileCase> versions(String base) {
        var cases = new ArrayList<FileCase>();
        cases.add(changed("version-fehlt", base, "-version"));
        cases.addAll(
                each(
                        base,
                        "version=999",
                        "version=0",
                        "version=4",
                        "version=03",
                        "version=3.0",
                        "version=3 ",
                        "version=  3"));
        return cases;
    }

    private static List<FileCase> files(String base) {
        return List.of(
                padded("genau-64-kib", base, MAX_FILE_BYTES),
                padded("64-kib-und-ein-byte", base, MAX_FILE_BYTES + 1),
                invalidEncoding("kein-utf8", base),
                text("bytereihenfolge-marke", BYTE_ORDER_MARK + base),
                text("zeilenenden-windows", base.replace(LINE_END, "\r\n")),
                changed("kaputte-maskierung", base, "+zusatz=\\u12"));
    }

    private static List<FileCase> profileKeys(String base) {
        return List.of(
                changed(
                        "unbekannte-schluessel",
                        base,
                        "zukunft=1",
                        "career.diver.PIRATE=5",
                        "loadout.helm=3",
                        "item.SERVO=2"),
                changed(
                        "unbekannte-namen",
                        base,
                        "unlocks=module:CRYO,module:WARP,perk:kit,quatsch,PERK:SCRAP,Module:ARC",
                        "discovered=SERVO,TURBINE,lens,Nova",
                        "achievements=WARDEN,KRAKEN,brood,Empress",
                        "career.nodes=d.dmg1,x.9,t.1,T.4,D.XP1"),
                changed(
                        "listen-mit-luecken",
                        base,
                        "unlocks= perk:kit , ,module:CRYO,",
                        "discovered=,,LENS , SERVO",
                        "achievements= EMPRESS ,",
                        "career.nodes= t.1 ,,d.dmg1"),
                changed(
                        "leere-listen",
                        base,
                        "unlocks=",
                        "discovered=",
                        "achievements=   ",
                        "career.nodes="),
                changed(
                        "listen-fehlen",
                        base,
                        "-unlocks",
                        "-discovered",
                        "-achievements",
                        "-career.nodes"),
                changed("andere-trenner", base, "-runs", "-wins", "+runs:41", "+wins 7"));
    }

    private static List<FileCase> profileLoadouts(String base) {
        var cases = new ArrayList<FileCase>();
        cases.add(changed("ohne-klasse", base, "-loadout.diver"));
        cases.add(changed("ohne-waffe", base, "-loadout.weapon"));
        cases.add(changed("ohne-modul", base, "-loadout.module"));
        cases.add(changed("ohne-druckstufe", base, "-loadout.pressure", "-loadout.explorer"));
        cases.addAll(
                each(
                        base,
                        "loadout.diver=PIRATE",
                        "loadout.diver=titan",
                        "loadout.weapon=BANANA",
                        "loadout.module=WARP",
                        "loadout.module=CRYO ",
                        "loadout.pressure=0",
                        "loadout.pressure=5",
                        "loadout.pressure=6",
                        "loadout.pressure=-1"));
        return cases;
    }

    private static List<FileCase> profileRanges(String base) {
        return each(
                base,
                "runs=0",
                "runs=-1",
                "wins=-1",
                "bestRoom=0",
                "bestRoom=24",
                "bestRoom=25",
                "bestRoom=-1",
                "bestCycle=-1",
                "kills=-1",
                "cores=-1",
                "cores=2147483647",
                "maxPressure=5",
                "maxPressure=6",
                "maxPressure=-1",
                "suit=7",
                "suit=8",
                "suit=-1",
                "helmet=3",
                "helmet=4",
                "visor=6",
                "trim=4",
                "volume=0",
                "volume=1",
                "volume=1.0000001",
                "volume=-0.0000001",
                "music=1",
                "music=1.5",
                "screenShake=1",
                "screenShake=1.01",
                "screenShake=-0.01");
    }

    private static List<FileCase> profileNumbers(String base) {
        var cases = new ArrayList<FileCase>();
        cases.addAll(
                each(
                        base,
                        "runs=sieben",
                        "runs=4.5",
                        "runs=",
                        "runs=41  ",
                        "runs=2147483648",
                        "volume=laut",
                        "volume=NaN",
                        "volume=0.4 ",
                        "music=Infinity",
                        "suit=3 ",
                        "career.xp=-5",
                        "career.xp=viel",
                        "career.xp=12345 ",
                        "career.diver.TITAN=-3",
                        "career.diver.TITAN=12abc",
                        "career.weapon.ANCHOR=0",
                        "career.weapon.ANCHOR=1.5"));
        cases.add(
                changed(
                        "wahrheitswerte",
                        base,
                        "reducedMotion=TRUE",
                        "fullscreen=ja",
                        "explorer=1",
                        "retroFilter=True ",
                        "damageNumbers=wahr",
                        "loadout.explorer=TRUE"));
        return cases;
    }

    private static List<FileCase> profileSecondFormat(String base, String current) {
        var cases = new ArrayList<FileCase>();
        cases.addAll(
                each(
                        base,
                        "bestRoom=19",
                        "bestRoom=-1",
                        "runs=0",
                        "runs=1",
                        "runs=2",
                        "runs=40",
                        "runs=41",
                        "runs=1000",
                        "cores=500",
                        "unlocks=perk:kit,module:CRYO",
                        "unlocked=PULSE,WARP",
                        "unlocked=",
                        "unlocked= ARC , AEGIS ",
                        "unlocked=ARC,ARC",
                        "unlocked=pulse",
                        "unlocked=" + String.join(",", MODULES)));
        cases.add(changed("module-fehlen", base, "-unlocked"));
        cases.add(changed("heutige-schluessel-fortschritt-zu-hoch", current, "version=2"));
        cases.add(
                changed(
                        "heutige-schluessel",
                        current,
                        "version=2",
                        "bestRoom=18",
                        "unlocked=PULSE,DRONE"));
        return cases;
    }

    private static List<FileCase> profileFirstFormat(String base) {
        var cases = new ArrayList<FileCase>();
        cases.addAll(
                each(
                        base,
                        "bestRoom=13",
                        "bestRoom=-1",
                        "runs=39",
                        "runs=40",
                        "unlocked=AEGIS,ARC,PULSE",
                        "unlocked=PULSE,WARP"));
        cases.add(changed("module-fehlen", base, "-unlocked"));
        return cases;
    }

    /** Jeder Fortschritt, den ein altes Profil enthalten konnte, einzeln. */
    private static List<FileCase> progress(String base, int best) {
        var changes = new ArrayList<String>();
        for (int room = 0; room <= best; room++) changes.add("bestRoom=" + room);
        return each(base, changes.toArray(String[]::new));
    }

    /** Jeder Name, der heute in einem Profil stehen darf, mindestens einmal. */
    private static List<FileCase> profileNames(String base) {
        var cases = new ArrayList<FileCase>();
        cases.add(
                changed(
                        "alle-listen",
                        base,
                        "unlocks=" + String.join(",", UNLOCKS),
                        "discovered=" + String.join(",", ITEMS),
                        "achievements=" + String.join(",", ACHIEVEMENTS),
                        "career.nodes=" + String.join(",", NODES)));
        for (int index = 0; index < WEAPONS.size(); index++) {
            String diver = DIVERS.get(index % DIVERS.size());
            String module = MODULES.get(index % MODULES.size());
            cases.add(
                    changed(
                            "vorbereitung-" + WEAPONS.get(index),
                            base,
                            "loadout.diver=" + diver,
                            "loadout.weapon=" + WEAPONS.get(index),
                            "loadout.module=" + module));
        }
        return cases;
    }

    // ---------------------------------------------------------------------------------------------
    // Grenzfälle der Raum-Sicherung
    // ---------------------------------------------------------------------------------------------

    /**
     * @param v3 Inhalt der Raum-Sicherung im Format 3
     * @param tool Inhalt der Raum-Sicherung des Werkzeugs im Format 2
     * @param v1 Inhalt der Raum-Sicherung im Format 1
     * @return alle Gruppen von Grenzfällen der Raum-Sicherung
     */
    static List<Family> checkpointFamilies(String v3, String tool, String v1) {
        return List.of(
                new Family("ohne-grundlage", null, standalone("version=3\nseed=1\n")),
                new Family("version", v3, versions(v3)),
                new Family("datei", v3, files(v3)),
                new Family("schluessel-und-namen", v3, checkpointKeys(v3)),
                new Family("zahlen", v3, checkpointNumbers(v3)),
                new Family("weg", v3, checkpointRoutes(v3)),
                new Family("format2", tool, checkpointSecondFormat(tool, v3)),
                new Family("format2-werkzeug", tool, toolRooms(tool)),
                new Family("format2-raeume", tool, rooms(tool, ROOMS)),
                new Family("format1", v1, checkpointFirstFormat(v1)),
                new Family("format1-raeume", v1, rooms(v1, ROOMS_V1)),
                new Family("namen", v3, checkpointNames(v3)));
    }

    private static List<FileCase> checkpointKeys(String base) {
        var cases = new ArrayList<FileCase>();
        cases.add(
                changed(
                        "unbekannte-schluessel",
                        base,
                        "zukunft=1",
                        "item.TURBINE=3",
                        "item.plating=4",
                        "upgrade.SERVO=7",
                        "career.xp=5"));
        cases.add(changed("andere-trenner", base, "-kills", "-cores", "+kills:456", "+cores 5"));
        cases.addAll(
                each(
                        base,
                        "-seed",
                        "-diver",
                        "-weapon",
                        "-module",
                        "-health",
                        "-energy",
                        "-repairKits",
                        "-route",
                        "diver=PIRATE",
                        "diver=titan",
                        "diver=TITAN ",
                        "diver=",
                        "weapon=BANANA",
                        "module=WARP",
                        "explorer=TRUE",
                        "explorer=ja",
                        "reviveUsed=1",
                        "reviveUsed=True "));
        return cases;
    }

    private static List<FileCase> checkpointNumbers(String base) {
        return each(
                base,
                "seed=abc",
                "seed=12 ",
                "seed=  12",
                "seed=1.0",
                "seed=-9223372036854775808",
                "seed=9223372036854775808",
                "depth=7 ",
                "depth=sieben",
                "cycle=1.0",
                "health=viel",
                "health=1e2",
                "health=NaN",
                "health=-Infinity",
                "health=97.5 ",
                "xp=3,75",
                "item.SERVO=viele",
                "item.SERVO=0",
                "item.SERVO=-1",
                "item.SERVO=3 ",
                "item.SERVO=2147483647",
                "item.SERVO=2147483648");
    }

    private static List<FileCase> checkpointRoutes(String base) {
        return each(
                base,
                "route=0, 1 ,0,1,0,0,1,1",
                "route=0,1,0,1,0,0,1,1,",
                "route=0,,1",
                "route=,0",
                "route=",
                "route=0;1",
                "route=0,7,-2,1,0,0,1,1",
                "route=0,1.0");
    }

    private static List<FileCase> checkpointSecondFormat(String base, String current) {
        var cases = new ArrayList<FileCase>();
        cases.add(changed("weg-fehlt", base, "-route"));
        cases.add(changed("module-alt-und-neu", base, "item.SERVO=5", "item.LENS=3"));
        cases.add(changed("klasse-und-waffe", base, "diver=TITAN", "weapon=ANCHOR"));
        cases.add(changed("heutige-schluessel", current, "version=2"));
        cases.addAll(
                each(
                        base,
                        "route=0,0,0",
                        "route=0,0,0,0,0,0,0,0,0,0",
                        "route=0,1,1,1,1,1,1,1,1",
                        "route=3,5,-3,1,9,9,2,0,7",
                        "branch=1",
                        "health=0",
                        "health=-20",
                        "health=0.5",
                        "health=99.5",
                        "health=100",
                        "health=100.5",
                        "health=NaN",
                        "energy=-5",
                        "energy=99.5",
                        "energy=100.5",
                        "repairKits=0",
                        "repairKits=3",
                        "repairKits=4",
                        "repairKits=-2",
                        "upgrade.SERVO=8",
                        "upgrade.SERVO=9",
                        "upgrade.SERVO=0",
                        "upgrade.SERVO=-1",
                        "upgrade.SERVO=viele",
                        "upgrade.TOOLBELT=5",
                        "upgrade.SECOND_HEART=2",
                        "upgrade.TURBINE=2",
                        "upgrade.lens=3"));
        return cases;
    }

    private static List<FileCase> checkpointFirstFormat(String base) {
        var cases = new ArrayList<FileCase>();
        cases.add(changed("module-alt-und-neu", base, "item.SERVO=5", "item.LENS=3"));
        cases.add(
                changed(
                        "raum-ausserhalb",
                        base,
                        "depth=" + ROOMS_V1,
                        "route=" + route(ROOMS_V1 + 1, 0)));
        cases.addAll(
                each(
                        base,
                        "route=0,1",
                        "health=0",
                        "health=250",
                        "energy=250",
                        "repairKits=7",
                        "upgrade.MEDICAL=20",
                        "upgrade.TURBINE=2"));
        return cases;
    }

    /** Die Raum-Sicherungen, die das Werkzeug für Bildschirmaufnahmen schreibt. */
    private static List<FileCase> toolRooms(String tool) {
        var cases = new ArrayList<FileCase>();
        for (int room : TOOL_ROOMS)
            cases.add(
                    text(String.format(Locale.ROOT, ROOM_NAME, room), toolCheckpoint(tool, room)));
        return cases;
    }

    /** Jeder Raum einer alten Raum-Sicherung mit einem Weg, der überall den Abzweig 1 nennt. */
    private static List<FileCase> rooms(String base, int count) {
        var cases = new ArrayList<FileCase>();
        for (int room = 0; room < count; room++)
            cases.add(
                    changed(
                            String.format(Locale.ROOT, ROOM_NAME, room) + "-weg-nur-abzweig-1",
                            base,
                            "depth=" + room,
                            "route=" + route(room + 1, 1)));
        return cases;
    }

    /** Jeder Name, der heute in einer Raum-Sicherung stehen darf, mindestens einmal. */
    private static List<FileCase> checkpointNames(String base) {
        var cases = new ArrayList<FileCase>();
        var items = new ArrayList<String>();
        for (String item : ITEMS) items.add("item." + item + "=1");
        cases.add(changed("alle-module", base, items.toArray(String[]::new)));
        for (String diver : DIVERS) cases.addAll(each(base, "diver=" + diver));
        for (String weapon : WEAPONS) cases.addAll(each(base, "weapon=" + weapon));
        for (String module : MODULES) cases.addAll(each(base, "module=" + module));
        return cases;
    }

    // ---------------------------------------------------------------------------------------------
    // Fortsetzen: Grenzen der Plausibilitätsprüfung
    // ---------------------------------------------------------------------------------------------

    /**
     * Änderungen an der Raum-Sicherung im Format 3, je Eintrag ein Fall. Ohne Profil gelten für die
     * Grundlage: höchstes Leben 247.5, höchste Energie 100, höchstens 3 Reparatursets.
     *
     * @return Fälle, die je eine Grenze der Prüfung von beiden Seiten berühren
     */
    static List<List<String>> resumeLimits() {
        var cases = new ArrayList<List<String>>();
        cases.add(List.of());
        cases.addAll(single(RESUME_RUN));
        cases.addAll(single(RESUME_RESOURCES));
        cases.addAll(single(RESUME_PROGRESS));
        cases.addAll(single(RESUME_ITEMS));
        cases.addAll(RESUME_COMBINED);
        return cases;
    }

    private static List<List<String>> single(List<String> changes) {
        var cases = new ArrayList<List<String>>();
        for (String change : changes) cases.add(List.of(change));
        return cases;
    }

    /** Grenzen von Zyklus, Druckstufe, Abzweig, Weg, Abschüssen, Kernen und Waffenstufe. */
    private static final List<String> RESUME_RUN =
            List.of(
                    "cycle=-1",
                    "cycle=0",
                    "pressure=-1",
                    "pressure=0",
                    "pressure=5",
                    "pressure=6",
                    "depth=-1",
                    "branch=-1",
                    "branch=0",
                    "branch=2",
                    "route=0,1,0,1,0,0,1",
                    "route=0,1,0,1,0,0,1,1,1",
                    "route=0,2,0,1,0,0,1,1",
                    "route=0,-1,0,1,0,0,1,1",
                    "route=0,1,0,1,1,0,1,1",
                    "route=1,1,0,1,0,0,1,1",
                    "kills=-1",
                    "kills=0",
                    "cores=-1",
                    "cores=0",
                    "weaponLevel=-1",
                    "weaponLevel=0",
                    "weaponLevel=8",
                    "weaponLevel=9");

    /** Grenzen von Leben, Energie, Tauchzeit, Opfern, Zusatzleben, Schrott und Reparatursets. */
    private static final List<String> RESUME_RESOURCES =
            List.of(
                    "health=NaN",
                    "health=Infinity",
                    "health=0",
                    "health=0.001",
                    "health=247.5",
                    "health=247.5000005",
                    "health=247.50001",
                    "energy=NaN",
                    "energy=-0.001",
                    "energy=0",
                    "energy=100",
                    "energy=100.0000005",
                    "energy=100.00001",
                    "elapsed=NaN",
                    "elapsed=Infinity",
                    "elapsed=-0.001",
                    "elapsed=0",
                    "healthPenalty=NaN",
                    "healthPenalty=-0.001",
                    "healthPenalty=0",
                    "healthPenalty=162.5",
                    "healthPenalty=162.6",
                    "bonusHealth=NaN",
                    "bonusHealth=-0.001",
                    "bonusHealth=0",
                    "salvage=-1",
                    "salvage=0",
                    "salvage=9999",
                    "salvage=10000",
                    "repairKits=-1",
                    "repairKits=0",
                    "repairKits=3",
                    "repairKits=4",
                    "rushStacks=-1",
                    "rushStacks=0",
                    "rushStacks=1000");

    /** Grenzen von Stufe, offenen Aufstiegen und Erfahrung. */
    private static final List<String> RESUME_PROGRESS =
            List.of(
                    "level=-1",
                    "level=1",
                    "level=2",
                    "level=999",
                    "level=1000",
                    "pendingLevelUps=-1",
                    "pendingLevelUps=0",
                    "pendingLevelUps=9",
                    "pendingLevelUps=10",
                    "xp=NaN",
                    "xp=Infinity",
                    "xp=-0.001",
                    "xp=0");

    /** Grenzen der Modulstufen; die Grundlage enthält eine Stufe des Grenzbrechers. */
    private static final List<String> RESUME_ITEMS =
            List.of(
                    "item.SERVO=10",
                    "item.SERVO=11",
                    "item.SERVO=-1",
                    "item.ORBITAL=8",
                    "item.ORBITAL=9",
                    "item.NOVA=3",
                    "item.NOVA=4",
                    "item.STORM_BLADES=2",
                    "item.FEVER=2",
                    "item.LIMIT_BREAK=99",
                    "item.LIMIT_BREAK=100",
                    "item.OVERCHARGE=999",
                    "item.OVERCHARGE=1000",
                    "-item.LIMIT_BREAK");

    /** Grenzen, die mehrere Angaben zugleich brauchen. */
    private static final List<List<String>> RESUME_COMBINED =
            List.of(
                    List.of("depth=23", "branch=0", "route=" + route(ROOMS, 0)),
                    List.of("depth=24", "branch=0", "route=" + route(ROOMS + 1, 0)),
                    List.of("depth=4", "branch=1", "route=0,1,0,1,1"),
                    List.of("depth=4", "branch=0", "route=0,1,0,1,0"),
                    List.of("depth=0", "branch=0", "route=0"),
                    List.of("level=0", "pendingLevelUps=0", "xp=1000"),
                    List.of("level=0", "pendingLevelUps=0", "xp=5"),
                    List.of("level=0", "pendingLevelUps=1"),
                    List.of("item.LIMIT_BREAK=2", "item.SERVO=12"),
                    List.of("item.LIMIT_BREAK=2", "item.SERVO=13"),
                    List.of("-item.LIMIT_BREAK", "item.LENS=8"),
                    List.of("-item.LIMIT_BREAK", "item.LENS=9"),
                    List.of("explorer=false", "health=197.5"),
                    List.of("explorer=false", "health=197.6"),
                    List.of("item.MEDICAL=3", "health=267.5"),
                    List.of("item.MEDICAL=3", "health=267.6"),
                    List.of("item.OVERCHARGE=2", "health=259.5"),
                    List.of("item.OVERCHARGE=2", "health=259.6"),
                    List.of("item.GLASS_HULL=1", "health=173.25"),
                    List.of("item.GLASS_HULL=1", "health=173.3"),
                    List.of("item.CAPACITOR=2", "energy=140"),
                    List.of("item.CAPACITOR=2", "energy=140.1"),
                    List.of("item.TOOLBELT=1", "repairKits=4"),
                    List.of("item.TOOLBELT=1", "repairKits=5"),
                    List.of("diver=MECHANIC", "repairKits=4"),
                    List.of("diver=MECHANIC", "repairKits=5"),
                    List.of("diver=SPARK", "energy=140"),
                    List.of("diver=SPARK", "energy=140.1"));

    /**
     * Änderungen an der Raum-Sicherung im Format 3, die erst zusammen mit dem Profil im Format 3
     * eine Grenze berühren: Die Laufbahn dieses Profils gibt dem Koloss 30 Leben und der Funkerin
     * 30 Energie mehr.
     *
     * @return Fälle für das Fortsetzen mit Laufbahn
     */
    static List<List<String>> resumeLimitsWithCareer() {
        return List.of(
                List.of(),
                List.of("health=247.5"),
                List.of("health=247.6"),
                List.of("health=277.5"),
                List.of("health=277.6"),
                List.of("diver=SPARK", "energy=140"),
                List.of("diver=SPARK", "energy=170"),
                List.of("diver=MECHANIC", "repairKits=4"));
    }
}
