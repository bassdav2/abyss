package ch.zhaw.abyss.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Erzeugt reproduzierbar den Raumplan jeder Position einer Route durch vier Sektionen mit je einem
 * Wächter. Seed, Zyklus und Druckstufe bestimmen Raumarten, Geometrie, Gegnerwellen und Kisten; der
 * Weg nach vorn existiert immer.
 *
 * <p>Nicht zuständig für den Aufbau der Route ({@link RouteMap}), die Ableitung der Zufallsströme
 * ({@link RoomStreams}) und die Formeln der Eskalation ({@link Escalation}).
 *
 * <p>Muster: Fassade (ruft die Schritte der Raumerzeugung ausgeschrieben in fester Folge),
 * Mitspieler {@link RoomContext}, {@link RoomDraft}, {@link SectorProfile}.
 */
public final class RoomGenerator {
    /** Anzahl Sektionen des Bootes; Wert aus {@link RouteMap#SECTORS}. */
    public static final int SECTORS = RouteMap.SECTORS;

    /** Räume pro Sektion; Wert aus {@link RouteMap#SECTOR_ROOMS}. */
    public static final int SECTOR_ROOMS = RouteMap.SECTOR_ROOMS;

    /** Gesamtzahl der Raumpositionen vom Heck bis zur Brücke. */
    public static final int ROOM_COUNT = RouteMap.ROOM_COUNT;

    /**
     * Raumindex, ab dem die Eskalation einsetzt: Raum 20 des ersten Zyklus. Ohne Aufrufer
     * ausserhalb; bleibt wegen der öffentlichen Schnittstelle.
     */
    public static final int ESCALATION_START = Escalation.START_DEPTH;

    /** Obergrenze der Schwarmgegner pro Welle. */
    static final int MAX_HORDE = 4000;

    /** Höhe der unteren Stege in Welteinheiten. */
    private static final double LOW = 470;

    /** Höhe der hohen Stege in Welteinheiten. */
    private static final double HIGH = 335;

    /** Höhe der obersten Stege des Oberdecks in Welteinheiten. */
    private static final double SKY = 215;

    /** Kennung des Hauptwegs, des kleinsten gültigen Abzweigs. */
    private static final int MAIN_BRANCH = 0;

    /** Kennung des Nebenabzweigs. */
    private static final int SIDE_BRANCH = 1;

    /** Höchstzahl wählbarer Räume an einer Position. */
    private static final int MAX_CHOICES = 2;

    /** Anzahl Darstellungsvarianten eines Raums. */
    private static final int VARIANT_COUNT = 4;

    /** Raumbreite in Welteinheiten, ab der zwei Rohrgefahren entstehen. */
    private static final int WIDE_ROOM_WIDTH = 2000;

    /** Anzahl Rohrgefahren in breiten Räumen. */
    private static final int WIDE_ROOM_PIPE_HAZARDS = 2;

    /** Linker Rand des Bereichs der Rohrgefahren in Welteinheiten. */
    private static final int PIPE_HAZARD_LEFT_MARGIN = 520;

    /** Summe beider Ränder des Bereichs der Rohrgefahren in Welteinheiten. */
    private static final int PIPE_HAZARD_MARGINS = 900;

    /** Streuung einer Rohrgefahr als Anteil ihres Abschnitts. */
    private static final double PIPE_HAZARD_SPREAD_SHARE = .6;

    /** Schrott einer Patrouille in der Hecksektion. */
    private static final int COMBAT_SALVAGE = 6;

    /** Zusätzlicher Schrott einer Patrouille je Sektion. */
    private static final int COMBAT_SALVAGE_PER_SECTOR = 2;

    /** Schrott eines schwer bewachten Raums in der Hecksektion. */
    private static final int ELITE_SALVAGE = 14;

    /** Zusätzlicher Schrott eines schwer bewachten Raums je Sektion. */
    private static final int ELITE_SALVAGE_PER_SECTOR = 3;

    /** Schrott eines Wächterraums. */
    private static final int BOSS_SALVAGE = 30;

    /** Schrott eines Versorgungsraums. */
    private static final int CACHE_SALVAGE = 10;

    /** Obergrenze eines Prozentzugs. */
    private static final int PERCENT = 100;

    /** Raumposition, ab der eine Schmugglerdrohne erscheinen kann. */
    private static final int SMUGGLER_MIN_DEPTH = 2;

    /** Chance einer Schmugglerdrohne in Prozent. */
    private static final int SMUGGLER_CHANCE_PERCENT = 14;

    /** Früheste Lage der Schmugglerdrohne als Anteil der Raumbreite. */
    private static final double SMUGGLER_X_SHARE = .55;

    /** Streuung der Schmugglerdrohne als Anteil der Raumbreite. */
    private static final double SMUGGLER_X_SPREAD_SHARE = .3;

    /** Flughöhe der Schmugglerdrohne über dem Boden in Welteinheiten. */
    private static final int SMUGGLER_HEIGHT = 190;

    /** Schrottfaktor bei Stromausfall. */
    private static final double BLACKOUT_SALVAGE_FACTOR = 1.6;

    /** Schrottfaktor bei Schlagseite. */
    private static final double LIST_SALVAGE_FACTOR = 1.4;

    /** Anzahl Lecks bei Raumzustand Leck. */
    private static final int LEAK_COUNT = 2;

    /** Linker Rand des Bereichs der Lecks in Welteinheiten. */
    private static final int LEAK_LEFT_MARGIN = 420;

    /** Summe beider Ränder des Bereichs der Lecks in Welteinheiten. */
    private static final int LEAK_MARGINS = 840;

    /** Frühester Platz eines Lecks als Anteil seines Abschnitts. */
    private static final double LEAK_OFFSET_SHARE = .25;

    /** Linker Rand des Bereichs der Notkisten in Welteinheiten. */
    private static final int LEAK_CRATE_LEFT_MARGIN = 300;

    /** Summe beider Ränder des Bereichs der Notkisten in Welteinheiten. */
    private static final int LEAK_CRATE_MARGINS = 600;

    /** Platz einer Notkiste als Anteil ihres Abschnitts. */
    private static final double LEAK_CRATE_OFFSET_SHARE = .5;

    /** Höchste Chance einer Bedrohung im Endgame in Prozent. */
    private static final int THREAT_CHANCE_MAX_PERCENT = 90;

    /** Grundchance einer Bedrohung im Endgame in Prozent. */
    private static final int ENDGAME_THREAT_CHANCE_PERCENT = 55;

    /** Zusätzliche Chance einer Bedrohung je Eskalationsstufe in Prozentpunkten. */
    private static final int ENDGAME_THREAT_CHANCE_PER_LEVEL = 2;

    /** Grundchance einer Bedrohung vor dem Endgame in Prozent. */
    private static final int THREAT_CHANCE_PERCENT = 12;

    /** Zusätzliche Chance einer Bedrohung je Sektion in Prozentpunkten. */
    private static final int THREAT_CHANCE_PER_SECTOR = 9;

    /** Zusätzliche Chance einer Bedrohung je Druckstufe in Prozentpunkten. */
    private static final int THREAT_CHANCE_PER_PRESSURE = 3;

    /** Schwarmgegner je Welle im allerersten Raum. */
    private static final int FIRST_ROOM_HORDE = 3;

    /** Wachstum des Schwarmkontingents je weitere Welle als Anteil. */
    private static final double HORDE_GROWTH_PER_WAVE = .25;

    /** Grundmenge der Schwärme in Kampfräumen. */
    private static final int COMBAT_HORDE_BASE = 3;

    /** Zusätzliche Schwarmmenge je erreichter Raumposition. */
    private static final double COMBAT_HORDE_PER_REACH = 1.6;

    /** Grundmenge der Schwärme in Wächterräumen. */
    private static final int BOSS_HORDE_BASE = 5;

    /** Zusätzliche Schwarmmenge im Wächterraum je Sektion. */
    private static final int BOSS_HORDE_PER_SECTOR = 5;

    /** Zusätzliche Schwarmmenge im Wächterraum je Zyklus. */
    private static final int BOSS_HORDE_PER_CYCLE = 4;

    /** Schwarmfaktor schwer bewachter Räume im Endgame. */
    private static final double ELITE_ENDGAME_HORDE_FACTOR = 1.25;

    /** Schwarmfaktor schwer bewachter Räume vor dem Endgame. */
    private static final double ELITE_HORDE_FACTOR = 1.5;

    /** Schwarmfaktor bei Alarm. */
    private static final double ALARM_HORDE_FACTOR = 1.5;

    /** Schwarmfaktor bei Hüllenbruch. */
    private static final double BREACH_HORDE_FACTOR = .6;

    /** Schwarmfaktor der Bedrohung Flut. */
    private static final int FLOOD_HORDE_FACTOR = 3;

    /** Schwarmfaktor der Bedrohung Kolosse. */
    private static final double COLOSSUS_HORDE_FACTOR = .35;

    /** Schwarmfaktor der Bedrohung Brutnester. */
    private static final double NESTS_HORDE_FACTOR = .5;

    /** Zusätzlicher Schwarmvervielfacher je Druckstufe. */
    private static final double HORDE_SCALE_PER_PRESSURE = .4;

    /** Kleinster Streufaktor eines Schwarmanteils. */
    private static final double SPLIT_SPREAD_MIN_FACTOR = .85;

    /** Streubreite eines Schwarmanteils. */
    private static final double SPLIT_SPREAD_SHARE = .3;

    /** Lage der linken Dampfdüse im Thronsaal als Anteil der Raumbreite. */
    private static final double THRONE_VENT_LEFT_SHARE = .3;

    /** Lage der rechten Dampfdüse im Thronsaal als Anteil der Raumbreite. */
    private static final double THRONE_VENT_RIGHT_SHARE = .7;

    /** Raumposition, ab der Kampfräume Technik bekommen. */
    private static final int FIXTURES_MIN_DEPTH = 1;

    /** Eins zu so vielen ist die Chance auf eine zweite Anlage in der Hecksektion. */
    private static final int EXTRA_FIXTURE_ODDS = 3;

    /** Anzahl möglicher Anlagenzahlen ab dem Maschinendeck. */
    private static final int FIXTURE_COUNT_SPREAD = 3;

    /** Höchstzahl der Platzierungsversuche für Technik. */
    private static final int FIXTURE_ATTEMPTS = 30;

    /** Früheste Lage einer Anlage in Welteinheiten. */
    private static final int FIXTURE_MIN_X = 560;

    /** Abstand einer Anlage zur Wand in Welteinheiten. */
    private static final int FIXTURE_WALL_GAP = 20;

    /** Mindestabstand einer Anlage zum rechten Raumende in Welteinheiten. */
    private static final int FIXTURE_RIGHT_MARGIN = 420;

    /** Mindestabstand zwischen zwei Anlagen in Welteinheiten. */
    private static final int FIXTURE_GAP = 60;

    /** Mindestabstand einer Anlage zu einer Gefahr in Welteinheiten. */
    private static final int FIXTURE_HAZARD_GAP = 90;

    /** Mindestabstand einer Anlage zur Beute in Welteinheiten. */
    private static final int FIXTURE_REWARD_GAP = 60;

    /** Streuung des Startversatzes einer Anlage in Sekunden. */
    private static final int FIXTURE_START_SPREAD_SECONDS = 3;

    /** Raumposition, ab der ein Raumzustand möglich ist. */
    private static final int CONDITION_MIN_DEPTH = 2;

    /** Grundchance eines Raumzustands in Prozent. */
    private static final int CONDITION_CHANCE_PERCENT = 18;

    /** Zusätzliche Chance eines Raumzustands je Sektion in Prozentpunkten. */
    private static final int CONDITION_CHANCE_PER_SECTOR = 6;

    /** Zusätzliche Chance eines Raumzustands je Druckstufe in Prozentpunkten. */
    private static final int CONDITION_CHANCE_PER_PRESSURE = 3;

    /** Höchster Zuschlag der Zyklen auf die Chance eines Raumzustands in Prozentpunkten. */
    private static final int CONDITION_CYCLE_CHANCE_MAX = 9;

    /** Zusätzliche Chance eines Raumzustands je Zyklus in Prozentpunkten. */
    private static final int CONDITION_CHANCE_PER_CYCLE = 3;

    /** Breitenschritt eines Raums in Welteinheiten. */
    private static final int WIDTH_STEP = 400;

    /** Höchstzahl zusätzlicher Breitenschritte im Endgame. */
    private static final int ENDGAME_WIDTH_STEPS_MAX = 6;

    /** Eskalationsstufen je zusätzlichem Breitenschritt. */
    private static final int LEVELS_PER_WIDTH_STEP = 4;

    /** Kleinste Breite einer Patrouille in Welteinheiten. */
    private static final int COMBAT_WIDTH = 1600;

    /** Anzahl möglicher Breiten einer Patrouille. */
    private static final int COMBAT_WIDTH_STEPS = 3;

    /** Kleinste Breite eines schwer bewachten Raums in Welteinheiten. */
    private static final int ELITE_WIDTH = 2400;

    /** Anzahl möglicher Breiten eines schwer bewachten Raums. */
    private static final int ELITE_WIDTH_STEPS = 2;

    /** Breite aller übrigen Räume in Welteinheiten. */
    private static final int DEFAULT_WIDTH = 1600;

    /** Mindestabstand der Beute zum rechten Raumende in Welteinheiten. */
    private static final int REWARD_RIGHT_MARGIN = 420;

    /** Lage der Beute als Anteil der Raumbreite. */
    private static final double REWARD_X_SHARE = .62;

    /** Lage der Beute in Räumen fester Breite in Welteinheiten. */
    private static final int REWARD_X = 800;

    /** Beginn des ersten Stegabschnitts in Welteinheiten. */
    private static final int SECTION_START = 250;

    /** Abstand zum rechten Raumende, vor dem der letzte Stegabschnitt beginnt, in Welteinheiten. */
    private static final int SECTION_END_MARGIN = 700;

    /** Abstand zweier Stegabschnitte in Welteinheiten. */
    private static final int SECTION_STRIDE = 1250;

    /** Grösste Breite eines Stegabschnitts in Welteinheiten. */
    private static final int SECTION_SPAN_MAX = 1150;

    /** Abstand eines Stegabschnitts zum rechten Raumende in Welteinheiten. */
    private static final int SECTION_RIGHT_MARGIN = 250;

    /** Kleinste Breite eines Stegabschnitts in Welteinheiten. */
    private static final int SECTION_SPAN_MIN = 550;

    /** Anzahl Stegvorlagen einschliesslich der leeren Vorlage 0. */
    private static final int PLATFORM_TEMPLATE_COUNT = 5;

    /** Eskalationsstufe, ab der Kampfräume ein Oberdeck bekommen. */
    private static final int SKY_DECK_MIN_ESCALATION = 4;

    /** Linker Rand des linken Stegs in Arena und Brücke in Welteinheiten. */
    private static final int LEFT_LEDGE_X = 150;

    /** Linker Rand des rechten Stegs in Arena und Brücke in Welteinheiten. */
    private static final int RIGHT_LEDGE_X = 1220;

    /** Breite der seitlichen Stege in Arena und Brücke in Welteinheiten. */
    private static final int LEDGE_WIDTH = 230;

    /** Linker Rand des linken hohen Stegs im Thronsaal in Welteinheiten. */
    private static final int THRONE_LEFT_LEDGE_X = 470;

    /** Linker Rand des rechten hohen Stegs im Thronsaal in Welteinheiten. */
    private static final int THRONE_RIGHT_LEDGE_X = 940;

    /** Breite der hohen Stege im Thronsaal in Welteinheiten. */
    private static final int THRONE_LEDGE_WIDTH = 190;

    /** Sektorindex des Maschinendecks. */
    private static final int ENGINE_DECK_SECTOR = 1;

    /** Höhe der seitlichen Stege in der Arena des Reaktorkerns in Welteinheiten. */
    private static final int REACTOR_LEDGE_Y = 440;

    /** Sektorindex des Forschungsdecks. */
    private static final int RESEARCH_DECK_SECTOR = 2;

    /** Linker Rand des hohen Stegs in der Arena der Brutmutter in Welteinheiten. */
    private static final int HATCHERY_LEDGE_X = 690;

    /** Breite des hohen Stegs in der Arena der Brutmutter in Welteinheiten. */
    private static final int HATCHERY_LEDGE_WIDTH = 220;

    /** Linker Rand des Stegs in Schwarzmarkt und Schrein in Welteinheiten. */
    private static final int SHOP_LEDGE_X = 1080;

    /** Breite des Stegs in Schwarzmarkt und Schrein in Welteinheiten. */
    private static final int SHOP_LEDGE_WIDTH = 300;

    /** Früheste Lage des ersten Oberdeck-Stegs in Welteinheiten. */
    private static final int SKY_DECK_START = 700;

    /** Streuung des ersten Oberdeck-Stegs in Welteinheiten. */
    private static final int SKY_DECK_START_SPREAD = 200;

    /** Abstand des letzten Oberdeck-Stegs zum rechten Raumende in Welteinheiten. */
    private static final int SKY_DECK_END_MARGIN = 600;

    /** Kleinster Abstand zweier Oberdeck-Stege in Welteinheiten. */
    private static final int SKY_DECK_STRIDE = 900;

    /** Streuung des Abstands zweier Oberdeck-Stege in Welteinheiten. */
    private static final int SKY_DECK_STRIDE_SPREAD = 300;

    /**
     * Abstand zu einem hohen Steg, unter dem ein Oberdeck-Steg ganz nach oben ausweicht, in
     * Welteinheiten.
     */
    private static final int SKY_DECK_CLEARANCE = 260;

    /** Halbe Breite eines Oberdeck-Stegs in Welteinheiten. */
    private static final int SKY_DECK_HALF_WIDTH = 110;

    /** Breite eines Oberdeck-Stegs in Welteinheiten. */
    private static final int SKY_DECK_WIDTH = 220;

    /** Versatz des zusätzlichen obersten Stegs in Welteinheiten. */
    private static final int SKY_PERCH_OFFSET = 230;

    /** Breite des zusätzlichen obersten Stegs in Welteinheiten. */
    private static final int SKY_PERCH_WIDTH = 180;

    /** Startlage des Wächters in Welteinheiten. */
    private static final int BOSS_SPAWN_X = 1180;

    /** Schwebehöhe der Prismenkaiserin über dem Boden in Welteinheiten. */
    private static final int EMPRESS_HOVER_HEIGHT = 330;

    /** Schwebehöhe fliegender Wächter über dem Boden in Welteinheiten. */
    private static final int BOSS_HOVER_HEIGHT = 200;

    /** Sektorindex, ab dem die letzte Welle einer Patrouille einen Elitegegner tragen kann. */
    private static final int ELITE_WAVE_MIN_SECTOR = 2;

    /** Eins zu so vielen ist die Chance auf einen Elitegegner in der letzten Welle. */
    private static final int ELITE_WAVE_ODDS = 4;

    /** Wellen eines schwer bewachten Raums. */
    private static final int ELITE_WAVES = 3;

    /** Eskalationsstufe, ab der schwer bewachte Räume eine Welle mehr haben. */
    private static final int ELITE_EXTRA_WAVE_ESCALATION = 12;

    /** Raumposition, bis zu der Patrouillen im ersten Zyklus eine Welle haben. */
    private static final int EARLY_DEPTH = 2;

    /** Raumposition, bis zu der Patrouillen der Hecksektion im ersten Zyklus eine Welle haben. */
    private static final int STERN_EARLY_DEPTH = 3;

    /** Wellen einer Patrouille ohne Eskalation. */
    private static final int COMBAT_WAVES = 2;

    /** Eskalationsstufe, ab der Patrouillen eine Welle mehr haben. */
    private static final int EXTRA_WAVE_ESCALATION = 6;

    /** Eskalationsstufe, ab der Patrouillen eine zweite zusätzliche Welle haben. */
    private static final int SECOND_EXTRA_WAVE_ESCALATION = 24;

    /** Lage des linken Krabblers im allerersten Raum in Welteinheiten. */
    private static final int ENTRY_LEFT_SCUTTLER_X = 980;

    /** Lage des rechten Krabblers im allerersten Raum in Welteinheiten. */
    private static final int ENTRY_RIGHT_SCUTTLER_X = 1320;

    /** Bedrohung, um die ein Gegner das Restbudget überschreiten darf. */
    private static final double BUDGET_TOLERANCE = .5;

    /** Höchste Chance auf einen Champion im Endgame in Prozent. */
    private static final int CHAMPION_CHANCE_MAX_PERCENT = 45;

    /** Chance auf einen Champion je Eskalationsstufe in Prozentpunkten. */
    private static final int CHAMPION_CHANCE_PER_LEVEL = 2;

    /** Grundbudget einer Welle in Bedrohungspunkten. */
    private static final double BUDGET_BASE = 2.5;

    /** Zusätzliches Budget je Sektion. */
    private static final double BUDGET_PER_SECTOR = 1.8;

    /** Zusätzliches Budget je Raum innerhalb der Sektion. */
    private static final double BUDGET_PER_ROOM = .6;

    /** Zusätzliches Budget je weitere Welle. */
    private static final double BUDGET_PER_WAVE = .6;

    /** Höchster Zuschlag der Zyklen auf das Budget. */
    private static final int BUDGET_CYCLE_MAX = 12;

    /** Zusätzliches Budget je Zyklus. */
    private static final double BUDGET_PER_CYCLE = 1.6;

    /** Zusätzliches Budget je Druckstufe. */
    private static final double BUDGET_PER_PRESSURE = .8;

    /** Höchster Zuschlag der Eskalation auf das Budget. */
    private static final int BUDGET_ESCALATION_MAX = 24;

    /** Zusätzliches Budget je Eskalationsstufe. */
    private static final double BUDGET_PER_ESCALATION = .7;

    /** Grundobergrenze fest platzierter Gegner bei Kolossen und Flut. */
    private static final int HEAVY_THREAT_CORE_CAP = 2;

    /** Eskalationsstufen je zusätzlichem Gegner bei Kolossen und Flut. */
    private static final int LEVELS_PER_HEAVY_THREAT_CORE = 12;

    /** Grundzahl der Brutnester. */
    private static final int NEST_COUNT = 2;

    /** Eskalationsstufe, über der ein Brutnest mehr entsteht. */
    private static final int NEST_EXTRA_ESCALATION = 10;

    /** Eskalationsstufe, über der ein zweites zusätzliches Brutnest entsteht. */
    private static final int NEST_SECOND_EXTRA_ESCALATION = 30;

    /** Früheste Lage eines Brutnests in Welteinheiten. */
    private static final int NEST_MIN_X = 640;

    /** Abstand des Bereichs der Brutnester zum rechten Raumende in Welteinheiten. */
    private static final int NEST_RIGHT_MARGIN = 220;

    /** Frühester Platz eines Brutnests als Anteil seines Abschnitts. */
    private static final double NEST_OFFSET_SHARE = .2;

    /** Streuung eines Brutnests als Anteil seines Abschnitts. */
    private static final double NEST_SPREAD_SHARE = .6;

    /** Sektorindex, ab dem Kolosse Schweisser bringen. */
    private static final int WELDER_MIN_SECTOR = 1;

    /** Sektorindex, ab dem Kolosse Schildträger bringen. */
    private static final int SHIELDBEARER_MIN_SECTOR = 2;

    /** Sektorindex, ab dem Kolosse Vollstrecker bringen. */
    private static final int ENFORCER_MIN_SECTOR = 3;

    /** Sektorindex, ab dem die Bedrohung Himmel Quallen bringt. */
    private static final int JELLY_MIN_SECTOR = 2;

    /** Sektorindex, ab dem die Bedrohung Himmel Sucher bringt. */
    private static final int SEEKER_MIN_SECTOR = 3;

    /** Gewicht der eigenen Sektion beim Mischen der Besatzungen im Endgame. */
    private static final int ENDGAME_MIX_ODDS = 8;

    /** Früheste Startlage eines Gegners in Welteinheiten. */
    private static final int SPAWN_MIN_X = 760;

    /** Abstand der Startlagen zum rechten Raumende in Welteinheiten. */
    private static final int SPAWN_RIGHT_MARGIN = 160;

    /** Versatz aufeinanderfolgender Gegner als Anteil des Startbereichs. */
    private static final double SPAWN_STRIDE_SHARE = .37;

    /** Streuung eines Gegners als Anteil des Startbereichs. */
    private static final double SPAWN_SPREAD_SHARE = .3;

    /** Kleinste Flughöhe einer Drohne über dem Boden in Welteinheiten. */
    private static final int DRONE_HEIGHT = 110;

    /** Streuung der Flughöhe einer Drohne in Welteinheiten. */
    private static final int DRONE_HEIGHT_SPREAD = 40;

    /** Kleinste Flughöhe eines Suchers über dem Boden in Welteinheiten. */
    private static final int SEEKER_HEIGHT = 190;

    /** Streuung der Flughöhe eines Suchers in Welteinheiten. */
    private static final int SEEKER_HEIGHT_SPREAD = 40;

    /** Kleinste Schwebehöhe einer Qualle über dem Boden in Welteinheiten. */
    private static final int JELLY_HEIGHT = 110;

    /** Streuung der Schwebehöhe einer Qualle in Welteinheiten. */
    private static final int JELLY_HEIGHT_SPREAD = 90;

    /** Montagehöhe eines Geschützes in Welteinheiten. */
    private static final int TURRET_Y = 330;

    /** Eins zu so vielen ist die Chance, dass ein Bodengegner auf einem Steg startet. */
    private static final int PLATFORM_SPAWN_ODDS = 3;

    /** Früheste Stegmitte für einen Start auf dem Steg in Welteinheiten. */
    private static final int PLATFORM_SPAWN_MIN_X = 600;

    /** Anzahl möglicher Kistenzahlen einer Patrouille. */
    private static final int COMBAT_CRATE_SPREAD = 2;

    /** Kleinste Kistenzahl eines schwer bewachten Raums. */
    private static final int ELITE_CRATES = 2;

    /** Anzahl möglicher Kistenzahlen eines schwer bewachten Raums. */
    private static final int ELITE_CRATE_SPREAD = 2;

    /** Kistenzahl eines Versorgungsraums. */
    private static final int CACHE_CRATES = 3;

    /** Linker Rand des Bereichs der Kisten in Welteinheiten. */
    private static final int CRATE_LEFT_MARGIN = 340;

    /** Summe beider Ränder des Bereichs der Kisten in Welteinheiten. */
    private static final int CRATE_MARGINS = 700;

    /** Frühester Platz einer Kiste als Anteil ihres Abschnitts. */
    private static final double CRATE_OFFSET_SHARE = .2;

    /** Eins zu so vielen ist die Chance, dass eine Kiste auf einem Steg steht. */
    private static final int CRATE_PLATFORM_ODDS = 3;

    /** Abstand einer Kiste zum linken Stegrand in Welteinheiten. */
    private static final int CRATE_LEDGE_INSET = 40;

    /** Summe beider Stegränder, auf denen keine Kiste steht, in Welteinheiten. */
    private static final int CRATE_LEDGE_MARGINS = 80;

    /** Anzahl der Kisteninhalte, aus denen gezogen wird. */
    private static final int CRATE_CONTENT_COUNT = 4;

    /** Routen-Seed. */
    private final long seed;

    /** Zyklus ab 0. */
    private final int cycle;

    /** Druckstufe ab 0. */
    private final int pressure;

    /** Aufbau der Route für Seed und Zyklus. */
    private final RouteMap route;

    /**
     * @param seed Routen-Seed
     * @param cycle Zyklus ab 0
     * @param pressure Druckstufe ab 0
     */
    public RoomGenerator(long seed, int cycle, int pressure) {
        this.seed = seed;
        this.cycle = cycle;
        this.pressure = pressure;
        this.route = new RouteMap(seed, cycle);
    }

    /**
     * Generator ohne Druckstufe.
     *
     * @param seed Routen-Seed
     * @param cycle Zyklus ab 0
     */
    public RoomGenerator(long seed, int cycle) {
        this(seed, cycle, 0);
    }

    /**
     * Eskalationsstufe eines Raums: 0 bis Raum 19 des ersten Zyklus, danach +1 je Raum über alle
     * Zyklen. Sie treibt Schwarmgrösse, Raumbreite, Wellen und Gegnermischung im Endgame.
     *
     * @param cycle Zyklus ab 0
     * @param depth Raumposition
     * @return Eskalationsstufe ab 0
     *     <p>Übergang: Leitet weiter an {@link Escalation#level(int, int)}.
     */
    public static int escalation(int cycle, int depth) {
        return Escalation.level(cycle, depth);
    }

    /**
     * Schwarmvervielfacher der Eskalation: anfangs ein deutlicher Sprung, danach quadratisch.
     *
     * @param escalation Eskalationsstufe
     * @return Faktor ab 1
     *     <p>Übergang: Leitet weiter an {@link Escalation#surge(int)}.
     */
    public static double surge(int escalation) {
        return Escalation.surge(escalation);
    }

    /**
     * Übergang: Leitet weiter an {@link Escalation#maxCore(int)}.
     *
     * @param escalation Eskalationsstufe
     * @return Höchstzahl fest platzierter Gegner pro Welle
     */
    public static int maxCore(int escalation) {
        return Escalation.maxCore(escalation);
    }

    /**
     * Übergang: Leitet weiter an {@link RouteMap#fixed(int)}.
     *
     * @param depth Raumposition
     * @return {@code true}, wenn es an dieser Position keine Wahl gibt
     */
    public static boolean fixed(int depth) {
        return RouteMap.fixed(depth);
    }

    /**
     * Übergang: Leitet weiter an {@link RouteMap#bossDepth(int)}.
     *
     * @param depth Raumposition
     * @return {@code true} für Sektorwächter und Brücke
     */
    public static boolean bossDepth(int depth) {
        return RouteMap.bossDepth(depth);
    }

    /**
     * Übergang: Leitet weiter an {@link RouteMap#workshopDepth(int)}.
     *
     * @param depth Raumposition
     * @return {@code true} für Werkstätten
     */
    public static boolean workshopDepth(int depth) {
        return RouteMap.workshopDepth(depth);
    }

    /**
     * @param depth Raumposition
     * @return wählbare Räume, einer oder zwei
     * @throws IllegalArgumentException bei einer Raumposition ausserhalb der Route
     */
    public List<RoomPlan> choices(int depth) {
        if (depth < 0 || depth >= ROOM_COUNT)
            throw new IllegalArgumentException("Ungültige Raumtiefe");
        var rooms = new ArrayList<RoomPlan>();
        for (int branch = 0; branch < (fixed(depth) ? 1 : MAX_CHOICES); branch++)
            rooms.add(room(depth, branch));
        return List.copyOf(rooms);
    }

    /**
     * Erzeugt einen Raum deterministisch. Die Schritte laufen in fester Folge; der Hauptstrom zieht
     * Thema, Breite, Stegvorlagen, Wellen, Gefahren, Kisten und zuletzt die Variante, jeder übrige
     * Schritt hat einen eigenen Strom aus {@link RoomStreams}.
     *
     * @param depth Raumposition
     * @param branch Abzweig
     * @return Raumplan
     * @throws IllegalArgumentException bei ungültiger Position oder einem Nebenabzweig an fester
     *     Position
     */
    public RoomPlan room(int depth, int branch) {
        if (depth < 0
                || depth >= ROOM_COUNT
                || branch < MAIN_BRANCH
                || branch > SIDE_BRANCH
                || branch == SIDE_BRANCH && fixed(depth))
            throw new IllegalArgumentException("Ungültiger Raum");
        var streams = new RoomStreams(seed, cycle, pressure, depth, branch);
        var random = streams.main();
        var context = RoomContext.create(route, cycle, depth, branch);
        var draft = new RoomDraft(context);
        draft.theme(theme(context, random));
        draft.layout(layout(context, random, streams.skyDeck()));
        // Eigener Zufallsstrom, damit Raumzustände die übrigen Raumdaten nicht verschieben.
        var special = streams.condition();
        draft.condition(condition(context, special));
        draft.threat(threat(context, draft.condition(), streams.threat()));
        draft.waves(waves(context, draft.layout(), random, draft.threat()));
        addPipeHazards(draft, random);
        draft.crates(crates(context.kind(), draft.layout(), random));
        draft.salvage(baseSalvage(context.kind(), context.sector()));
        var smuggler = streams.smuggler();
        addSmuggler(draft, smuggler);
        applyCondition(draft, special);
        return draft.build(
                random.nextInt(VARIANT_COUNT),
                description(context),
                fixtures(context, draft.layout(), draft.hazards(), streams.fixtures()),
                hordes(
                        context,
                        draft.waves().size(),
                        draft.condition(),
                        draft.threat(),
                        streams.hordes()));
    }

    /** Setzt in Kampfräumen ab dem Maschinendeck dauerhafte Gefahren; zieht aus dem Hauptstrom. */
    private static void addPipeHazards(RoomDraft draft, Random random) {
        var context = draft.context();
        if (context.sector() > 0
                && (context.kind() == RoomPlan.Kind.COMBAT
                        || context.kind() == RoomPlan.Kind.ELITE)) {
            int count = draft.layout().width() > WIDE_ROOM_WIDTH ? WIDE_ROOM_PIPE_HAZARDS : 1;
            for (int i = 0; i < count; i++)
                draft.hazards()
                        .add(
                                new RoomPlan.HazardSlot(
                                        PIPE_HAZARD_LEFT_MARGIN
                                                + (draft.layout().width() - PIPE_HAZARD_MARGINS)
                                                        * (i
                                                                + random.nextDouble()
                                                                        * PIPE_HAZARD_SPREAD_SHARE)
                                                        / count,
                                        random.nextBoolean()
                                                ? Hazard.Kind.STEAM
                                                : Hazard.Kind.ELECTRIC));
        }
    }

    /**
     * @param kind Raumart
     * @param sector Sektorindex
     * @return Schrott beim Sichern vor dem Faktor des Raumzustands
     */
    private static int baseSalvage(RoomPlan.Kind kind, int sector) {
        return switch (kind) {
            case COMBAT -> COMBAT_SALVAGE + COMBAT_SALVAGE_PER_SECTOR * sector;
            case ELITE -> ELITE_SALVAGE + ELITE_SALVAGE_PER_SECTOR * sector;
            case BOSS, BRIDGE -> BOSS_SALVAGE;
            case CACHE -> CACHE_SALVAGE;
            default -> 0;
        };
    }

    /** Gelegentlich flieht eine Schmugglerdrohne mit Beute durch den Raum. */
    private static void addSmuggler(RoomDraft draft, Random smuggler) {
        var context = draft.context();
        if (context.kind() == RoomPlan.Kind.COMBAT
                && context.depth() >= SMUGGLER_MIN_DEPTH
                && draft.condition() != RoomCondition.BREACH
                && smuggler.nextInt(PERCENT) < SMUGGLER_CHANCE_PERCENT
                && !draft.waves().isEmpty()
                && draft.waves().getFirst().size() < maxCore(context.escalation())) {
            var first = new ArrayList<>(draft.waves().getFirst());
            first.add(
                    new RoomPlan.Spawn(
                            EnemyKind.SMUGGLER,
                            Affix.NONE,
                            draft.layout().width()
                                    * (SMUGGLER_X_SHARE
                                            + smuggler.nextDouble() * SMUGGLER_X_SPREAD_SHARE),
                            GameRun.FLOOR - SMUGGLER_HEIGHT));
            var copy = new ArrayList<List<RoomPlan.Spawn>>(draft.waves());
            copy.set(0, first);
            draft.waves(copy);
        }
    }

    /**
     * Wendet die Regeln des Raumzustands auf den Entwurf an; zieht aus dem Strom des Raumzustands.
     */
    private void applyCondition(RoomDraft draft, Random special) {
        switch (draft.condition()) {
            case BLACKOUT ->
                    draft.salvage((int) Math.round(draft.salvage() * BLACKOUT_SALVAGE_FACTOR));
            case LIST -> draft.salvage((int) Math.round(draft.salvage() * LIST_SALVAGE_FACTOR));
            case ALARM -> reinforce(draft, special);
            case LEAK -> addLeaks(draft, special);
            default -> {}
        }
    }

    /**
     * Alarm: Jede Welle unter der Obergrenze bekommt einen Gegner mehr, gewählt und platziert aus
     * dem Strom des Raumzustands.
     */
    private void reinforce(RoomDraft draft, Random special) {
        var reinforced = new ArrayList<List<RoomPlan.Spawn>>();
        for (var wave : draft.waves()) {
            var spawns = new ArrayList<>(wave);
            if (spawns.size() < maxCore(draft.context().escalation())
                    && draft.threat() != Threat.COLOSSUS)
                spawns.add(
                        place(
                                pick(draft.context(), special, draft.threat()),
                                Affix.NONE,
                                spawns.size(),
                                draft.layout(),
                                special));
            reinforced.add(spawns);
        }
        draft.waves(reinforced);
    }

    /**
     * Leck: zwei Dampflecks aus dem Strom des Raumzustands, je ein Zug, und zwei Notkisten ohne
     * Zug.
     */
    private static void addLeaks(RoomDraft draft, Random special) {
        for (int i = 0; i < LEAK_COUNT; i++) {
            draft.hazards()
                    .add(
                            new RoomPlan.HazardSlot(
                                    LEAK_LEFT_MARGIN
                                            + (draft.layout().width() - LEAK_MARGINS)
                                                    * (i
                                                            + LEAK_OFFSET_SHARE
                                                            + special.nextDouble() * .5)
                                                    / 2,
                                    Hazard.Kind.STEAM));
            draft.crates()
                    .add(
                            new RoomPlan.CrateSlot(
                                    LEAK_CRATE_LEFT_MARGIN
                                            + (draft.layout().width() - LEAK_CRATE_MARGINS)
                                                    * (i + LEAK_CRATE_OFFSET_SHARE)
                                                    / 2,
                                    GameRun.FLOOR,
                                    i == 0 ? SupplyCrate.Kind.REPAIR : SupplyCrate.Kind.ENERGY));
        }
    }

    /**
     * Wählt die Bedrohung eines Kampfraums. Im ersten Zyklus selten und erst ab dem Maschinendeck,
     * im Endgame fast immer.
     */
    private Threat threat(RoomContext context, RoomCondition condition, Random random) {
        if (context.kind() != RoomPlan.Kind.COMBAT && context.kind() != RoomPlan.Kind.ELITE)
            return Threat.NONE;
        // Ohne Wahl keine Prüfung: feste Räume und Hüllenbrüche bleiben frei.
        if (cycle == 0 && context.depth() < SECTOR_ROOMS
                || fixed(context.depth())
                || condition == RoomCondition.BREACH) return Threat.NONE;
        int chance =
                context.escalation() > 0
                        ? Math.min(
                                THREAT_CHANCE_MAX_PERCENT,
                                ENDGAME_THREAT_CHANCE_PERCENT
                                        + ENDGAME_THREAT_CHANCE_PER_LEVEL * context.escalation())
                        : THREAT_CHANCE_PERCENT
                                + THREAT_CHANCE_PER_SECTOR * context.sector()
                                + THREAT_CHANCE_PER_PRESSURE * pressure;
        if (random.nextInt(PERCENT) >= chance) return Threat.NONE;
        var options = Threat.values();
        return options[1 + random.nextInt(options.length - 1)];
    }

    /**
     * Schwarmkontingente je Welle. Sie wachsen mit Raumtiefe, Zyklus und Druckstufe: früh begleiten
     * eine Handvoll Milben die Patrouille, im Endgame strömen hunderte Gegner nach. Eigener
     * Zufallsstrom, damit die übrigen Raumdaten unverändert bleiben.
     */
    private List<List<RoomPlan.Horde>> hordes(
            RoomContext context,
            int waveCount,
            RoomCondition condition,
            Threat threat,
            Random random) {
        var result = new ArrayList<List<RoomPlan.Horde>>();
        // Über die Zyklen zählt die Tiefe weiter; die Eskalation übernimmt das Wachstum.
        int reach = Math.min(cycle * ROOM_COUNT + context.depth(), ROOM_COUNT - 1);
        double scale = hordeScale() * surge(context.escalation());
        for (int wave = 0; wave < waveCount; wave++) {
            double base = hordeBase(context, reach, condition, threat);
            boolean boss =
                    context.kind() == RoomPlan.Kind.BOSS || context.kind() == RoomPlan.Kind.BRIDGE;
            int total =
                    context.depth() == 0 && cycle == 0
                            ? FIRST_ROOM_HORDE
                            : (int)
                                    Math.min(
                                            MAX_HORDE,
                                            Math.round(
                                                    base
                                                            * (boss ? hordeScale() : scale)
                                                            * (1 + wave * HORDE_GROWTH_PER_WAVE)));
            result.add(total <= 0 ? List.of() : split(context, threat, total, random));
        }
        return result;
    }

    /**
     * @param context Eckdaten des Raums
     * @param reach erreichte Raumposition über alle Zyklen, höchstens die letzte Position
     * @param condition Raumzustand
     * @param threat Bedrohung
     * @return Grundmenge der Schwarmgegner einer Welle vor Skalierung und Wachstum
     */
    private double hordeBase(
            RoomContext context, int reach, RoomCondition condition, Threat threat) {
        double base =
                switch (context.kind()) {
                    case COMBAT, ELITE -> COMBAT_HORDE_BASE + reach * COMBAT_HORDE_PER_REACH;
                    case BOSS, BRIDGE ->
                            context.sector() == 0 && cycle == 0
                                    ? 0
                                    : BOSS_HORDE_BASE
                                            + BOSS_HORDE_PER_SECTOR * context.sector()
                                            + BOSS_HORDE_PER_CYCLE * cycle;
                    default -> 0;
                };
        if (context.kind() == RoomPlan.Kind.ELITE)
            base *= context.escalation() > 0 ? ELITE_ENDGAME_HORDE_FACTOR : ELITE_HORDE_FACTOR;
        if (condition == RoomCondition.ALARM) base *= ALARM_HORDE_FACTOR;
        if (condition == RoomCondition.BREACH) base *= BREACH_HORDE_FACTOR;
        base *=
                switch (threat) {
                    case FLOOD -> FLOOD_HORDE_FACTOR;
                    case COLOSSUS -> COLOSSUS_HORDE_FACTOR;
                    case NESTS -> NESTS_HORDE_FACTOR;
                    default -> 1;
                };
        return base;
    }

    /**
     * Ohne Aufrufer ausserhalb; paketintern wie bisher.
     *
     * @return Vervielfacher der Schwarmgrösse aus der Druckstufe, ab 1
     */
    double hordeScale() {
        return 1 + HORDE_SCALE_PER_PRESSURE * pressure;
    }

    /**
     * Wählt die Schwarmmischung nach Bedrohung, Endgame oder Sektion und teilt die Gesamtzahl auf.
     *
     * @param context Eckdaten des Raums
     * @param threat Bedrohung
     * @param total Schwarmgegner der Welle, positiv
     * @param random Strom der Schwärme, einer für alle Wellen des Raums
     * @return Kontingente je Art, ohne leere
     */
    private static List<RoomPlan.Horde> split(
            RoomContext context, Threat threat, int total, Random random) {
        EnemyKind[] kinds;
        double[] share;
        if (threat == Threat.SKY) {
            kinds =
                    new EnemyKind[] {
                        EnemyKind.GLOWFISH, EnemyKind.NANODRONE, EnemyKind.LANCER, EnemyKind.PRISM
                    };
            share = new double[] {.3, .3, .2, .2};
        } else if (threat == Threat.BARRAGE) {
            kinds =
                    new EnemyKind[] {
                        EnemyKind.SPITTER, EnemyKind.PRISM, EnemyKind.MITE, EnemyKind.FUSE
                    };
            share = new double[] {.35, .3, .2, .15};
        } else if (threat == Threat.ARMORED) {
            kinds = new EnemyKind[] {EnemyKind.CRAB, EnemyKind.MITE, EnemyKind.SPITTER};
            share = new double[] {.3, .4, .3};
        } else if (threat == Threat.FLOOD) {
            kinds = new EnemyKind[] {EnemyKind.MITE, EnemyKind.FUSE, EnemyKind.GLOWFISH};
            share = new double[] {.5, .25, .25};
        } else if (context.escalation() > 0) {
            // Im Endgame mischt der Abgrund alle Schwärme: acht Arten, acht Angriffe.
            kinds =
                    new EnemyKind[] {
                        EnemyKind.MITE,
                        EnemyKind.NANODRONE,
                        EnemyKind.GLOWFISH,
                        EnemyKind.FUSE,
                        EnemyKind.SPITTER,
                        EnemyKind.CRAB,
                        EnemyKind.LANCER,
                        EnemyKind.PRISM
                    };
            share = new double[] {.17, .14, .12, .13, .12, .11, .11, .10};
        } else {
            var profile = SectorProfile.of(context.sector());
            kinds = profile.swarmKinds(context.depth());
            share = profile.swarmShares(context.depth());
        }
        return distribute(kinds, share, total, random);
    }

    /**
     * Teilt die Gesamtzahl nach Anteilen auf die Arten auf. Zieht je Art ausser der letzten genau
     * einen Wert; die letzte Art bekommt den Rest.
     */
    private static List<RoomPlan.Horde> distribute(
            EnemyKind[] kinds, double[] share, int total, Random random) {
        var result = new ArrayList<RoomPlan.Horde>();
        int left = total;
        for (int i = 0; i < kinds.length; i++) {
            int count =
                    i == kinds.length - 1
                            ? left
                            : Math.min(
                                    left,
                                    (int)
                                            Math.round(
                                                    total
                                                            * share[i]
                                                            * (SPLIT_SPREAD_MIN_FACTOR
                                                                    + random.nextDouble()
                                                                            * SPLIT_SPREAD_SHARE)));
            left -= count;
            if (count > 0) result.add(new RoomPlan.Horde(kinds[i], count));
        }
        return result;
    }

    /**
     * Verteilt Raumtechnik passend zur Sektion. Ein eigener Zufallsstrom lässt die übrigen
     * Raumdaten unverändert.
     */
    private static List<RoomPlan.FixtureSlot> fixtures(
            RoomContext context,
            RoomLayout layout,
            List<RoomPlan.HazardSlot> hazards,
            Random random) {
        var result = new ArrayList<RoomPlan.FixtureSlot>();
        if (context.kind() == RoomPlan.Kind.BRIDGE && context.cycle() > 0) {
            // Thronsaal der Prismenkaiserin: Dampfdüsen tragen über die Lanzenreihen.
            double w = layout.width();
            result.add(
                    new RoomPlan.FixtureSlot(
                            Fixture.Kind.VENT_PAD, w * THRONE_VENT_LEFT_SHARE, 1, 0));
            result.add(
                    new RoomPlan.FixtureSlot(
                            Fixture.Kind.VENT_PAD, w * THRONE_VENT_RIGHT_SHARE, 1, 0));
            return result;
        }
        if (context.kind() == RoomPlan.Kind.BOSS || context.kind() == RoomPlan.Kind.BRIDGE) {
            // Bossarenen: feste Anlagen, die sich gegen den Wächter einsetzen lassen.
            double w = layout.width();
            for (var slot : SectorProfile.of(context.sector()).arena())
                result.add(
                        new RoomPlan.FixtureSlot(
                                slot.kind(),
                                w * slot.widthShare(),
                                slot.direction(),
                                slot.start()));
            return result;
        }
        if (context.depth() < FIXTURES_MIN_DEPTH
                || context.kind() != RoomPlan.Kind.COMBAT && context.kind() != RoomPlan.Kind.ELITE)
            return result;
        return placeFixtures(context, layout, hazards, random, result);
    }

    /**
     * Platziert Technik kollisionsfrei in höchstens 30 Versuchen. Zieht erst die Anzahl, dann je
     * Versuch Art, Lage und erst nach bestandener Prüfung Richtung und Startversatz.
     */
    private static List<RoomPlan.FixtureSlot> placeFixtures(
            RoomContext context,
            RoomLayout layout,
            List<RoomPlan.HazardSlot> hazards,
            Random random,
            List<RoomPlan.FixtureSlot> result) {
        var table = SectorProfile.of(context.sector()).fixtures();
        int count = fixtureCount(context, random);
        for (int attempt = 0; attempt < FIXTURE_ATTEMPTS && result.size() < count; attempt++) {
            final var candidate = table.pick(random);
            if ((candidate == Fixture.Kind.CONSOLE || candidate == Fixture.Kind.FAN)
                    && result.stream().anyMatch(f -> f.kind() == candidate)) continue;
            double half = candidate.width() / 2;
            double min = Math.max(FIXTURE_MIN_X, RoomLayout.WALL + half + FIXTURE_WALL_GAP);
            double max =
                    layout.width()
                            - Math.max(
                                    FIXTURE_RIGHT_MARGIN,
                                    half + RoomLayout.WALL + FIXTURE_WALL_GAP);
            if (max <= min) continue;
            double x = min + random.nextDouble() * (max - min);
            boolean clear = true;
            for (var other : result)
                if (Math.abs(other.x() - x) < half + other.kind().width() / 2 + FIXTURE_GAP)
                    clear = false;
            for (var hazard : hazards)
                if (Math.abs(hazard.x() - x) < half + FIXTURE_HAZARD_GAP) clear = false;
            if (candidate != Fixture.Kind.FAN
                    && candidate != Fixture.Kind.CONVEYOR
                    && Math.abs(layout.rewardX() - x) < half + FIXTURE_REWARD_GAP) clear = false;
            if (!clear) continue;
            result.add(
                    new RoomPlan.FixtureSlot(
                            candidate,
                            x,
                            random.nextBoolean() ? 1 : -1,
                            -random.nextDouble() * FIXTURE_START_SPREAD_SECONDS));
        }
        return result;
    }

    /** Zieht die Anzahl der Anlagen eines Kampfraums; genau ein Zug. */
    private static int fixtureCount(RoomContext context, Random random) {
        return context.sector() == 0
                ? 1 + (random.nextInt(EXTRA_FIXTURE_ODDS) == 0 ? 1 : 0)
                : 1 + random.nextInt(FIXTURE_COUNT_SPREAD);
    }

    /**
     * Wählt den Raumzustand eines Kampfraums ab Position 2: erst ein Prozentzug, dann die Auswahl.
     * Frühe Rückgabe ohne Zug.
     */
    private RoomCondition condition(RoomContext context, Random random) {
        if (context.depth() < CONDITION_MIN_DEPTH
                || context.kind() != RoomPlan.Kind.COMBAT && context.kind() != RoomPlan.Kind.ELITE)
            return RoomCondition.NONE;
        int chance =
                CONDITION_CHANCE_PERCENT
                        + CONDITION_CHANCE_PER_SECTOR * context.sector()
                        + CONDITION_CHANCE_PER_PRESSURE * pressure
                        + Math.min(CONDITION_CYCLE_CHANCE_MAX, CONDITION_CHANCE_PER_CYCLE * cycle);
        if (random.nextInt(PERCENT) >= chance) return RoomCondition.NONE;
        var options =
                context.kind() == RoomPlan.Kind.ELITE
                        ? context.sector() == 0
                                ? List.of(RoomCondition.BLACKOUT, RoomCondition.LEAK)
                                : List.of(
                                        RoomCondition.BLACKOUT,
                                        RoomCondition.LEAK,
                                        RoomCondition.LIST)
                        : context.sector() == 0
                                ? List.of(
                                        RoomCondition.BLACKOUT,
                                        RoomCondition.ALARM,
                                        RoomCondition.LEAK)
                                : List.of(
                                        RoomCondition.BLACKOUT,
                                        RoomCondition.ALARM,
                                        RoomCondition.LEAK,
                                        RoomCondition.BREACH,
                                        RoomCondition.LIST);
        return options.get(random.nextInt(options.size()));
    }

    /** Wählt das Raumthema; zieht nur in Kampfräumen einen Wert aus dem Hauptstrom. */
    private static RoomTheme theme(RoomContext context, Random random) {
        return switch (context.kind()) {
            case WORKSHOP -> RoomTheme.WORKSHOP;
            case MERCHANT -> RoomTheme.MARKET;
            case SHRINE -> RoomTheme.SHRINE;
            case CACHE -> RoomTheme.STORAGE;
            case BRIDGE -> RoomTheme.BRIDGE;
            case BOSS -> SectorProfile.of(context.sector()).bossTheme();
            case COMBAT, ELITE -> {
                var themes = RoomTheme.combatThemes(context.sector());
                yield themes[random.nextInt(themes.length)];
            }
        };
    }

    /**
     * Baut die Geometrie: Breite (Zug nur in Kampfräumen), Stege und Lage der Beute.
     *
     * @param context Eckdaten des Raums
     * @param random Hauptstrom
     * @param skyDeckRandom Strom des Oberdecks
     * @return begehbare Geometrie
     */
    private static RoomLayout layout(RoomContext context, Random random, Random skyDeckRandom) {
        // Im Endgame wachsen die Kampfräume um bis zu drei Bildschirmbreiten.
        double extra =
                WIDTH_STEP
                        * Math.min(
                                ENDGAME_WIDTH_STEPS_MAX,
                                context.escalation() / LEVELS_PER_WIDTH_STEP);
        double width =
                switch (context.kind()) {
                    case COMBAT ->
                            COMBAT_WIDTH + WIDTH_STEP * random.nextInt(COMBAT_WIDTH_STEPS) + extra;
                    case ELITE ->
                            ELITE_WIDTH + WIDTH_STEP * random.nextInt(ELITE_WIDTH_STEPS) + extra;
                    default -> DEFAULT_WIDTH;
                };
        var platforms = platforms(context, width, random, skyDeckRandom);
        double reward =
                switch (context.kind()) {
                    case COMBAT, ELITE ->
                            Math.min(width - REWARD_RIGHT_MARGIN, width * REWARD_X_SHARE);
                    case BOSS, BRIDGE -> REWARD_X;
                    default -> REWARD_X;
                };
        return new RoomLayout(width, platforms, reward);
    }

    /**
     * Stege je Raumart; Kampfräume ziehen je Abschnitt eine Vorlage, das Oberdeck aus seinem Strom.
     *
     * @param width Raumbreite in Welteinheiten
     * @return Stege in der Reihenfolge ihres Entstehens
     */
    private static List<Platform> platforms(
            RoomContext context, double width, Random random, Random skyDeckRandom) {
        var platforms = new ArrayList<Platform>();
        switch (context.kind()) {
            case COMBAT, ELITE -> {
                for (double start = SECTION_START;
                        start < width - SECTION_END_MARGIN;
                        start += SECTION_STRIDE) {
                    double span = Math.min(SECTION_SPAN_MAX, width - SECTION_RIGHT_MARGIN - start);
                    if (span < SECTION_SPAN_MIN) break;
                    addTemplate(platforms, random.nextInt(PLATFORM_TEMPLATE_COUNT), start, span);
                }
                if (context.escalation() >= SKY_DECK_MIN_ESCALATION)
                    skyDeck(platforms, width, skyDeckRandom);
            }
            case BRIDGE -> {
                platforms.add(new Platform(LEFT_LEDGE_X, LOW, LEDGE_WIDTH));
                platforms.add(new Platform(RIGHT_LEDGE_X, LOW, LEDGE_WIDTH));
                if (context.cycle() > 0) {
                    // Thronsaal: zwei hohe Stege, um über tiefe Lanzenreihen zu gelangen.
                    platforms.add(new Platform(THRONE_LEFT_LEDGE_X, HIGH, THRONE_LEDGE_WIDTH));
                    platforms.add(new Platform(THRONE_RIGHT_LEDGE_X, HIGH, THRONE_LEDGE_WIDTH));
                }
            }
            case BOSS -> {
                double y = context.sector() == ENGINE_DECK_SECTOR ? REACTOR_LEDGE_Y : LOW;
                platforms.add(new Platform(LEFT_LEDGE_X, y, LEDGE_WIDTH));
                platforms.add(new Platform(RIGHT_LEDGE_X, y, LEDGE_WIDTH));
                if (context.sector() == RESEARCH_DECK_SECTOR)
                    platforms.add(new Platform(HATCHERY_LEDGE_X, HIGH, HATCHERY_LEDGE_WIDTH));
            }
            case MERCHANT, SHRINE ->
                    platforms.add(new Platform(SHOP_LEDGE_X, LOW, SHOP_LEDGE_WIDTH));
            default -> {}
        }
        return platforms;
    }

    /**
     * Oberdeck breiter Endgame-Räume: hohe Stege über den unteren, damit Horden auch von oben
     * kommen und die Figur Höhe als Ausweg nutzen kann.
     */
    private static void skyDeck(List<Platform> out, double width, Random random) {
        for (double x = SKY_DECK_START + random.nextInt(SKY_DECK_START_SPREAD);
                x < width - SKY_DECK_END_MARGIN;
                x += SKY_DECK_STRIDE + random.nextInt(SKY_DECK_STRIDE_SPREAD)) {
            boolean clear = true;
            for (var platform : out)
                if (platform.y() < LOW && Math.abs(platform.centerX() - x) < SKY_DECK_CLEARANCE)
                    clear = false;
            out.add(new Platform(x - SKY_DECK_HALF_WIDTH, clear ? HIGH : SKY, SKY_DECK_WIDTH));
            if (clear && random.nextBoolean())
                out.add(new Platform(x + SKY_PERCH_OFFSET, SKY, SKY_PERCH_WIDTH));
        }
    }

    /**
     * Setzt die Stege einer Vorlage in einen Abschnitt; Vorlage 0 setzt keinen Steg.
     *
     * @param template Vorlage 0 bis 4
     * @param x Beginn des Abschnitts in Welteinheiten
     * @param span Breite des Abschnitts in Welteinheiten
     */
    private static void addTemplate(List<Platform> out, int template, double x, double span) {
        switch (template) {
            case 1 -> out.add(new Platform(x + span * .35, LOW, span * .3));
            case 2 -> {
                out.add(new Platform(x + span * .15, LOW, span * .2));
                out.add(new Platform(x + span * .62, LOW, span * .2));
            }
            case 3 -> {
                out.add(new Platform(x + span * .22, LOW, span * .22));
                out.add(new Platform(x + span * .5, HIGH, span * .2));
            }
            case 4 -> {
                out.add(new Platform(x + span * .1, LOW, span * .17));
                out.add(new Platform(x + span * .4, HIGH + 25, span * .2));
                out.add(new Platform(x + span * .72, LOW, span * .17));
            }
            default -> {}
        }
    }

    /**
     * Wellen fest platzierter Gegner: der Wächter in Arena und Brücke, sonst je Welle der Elite-Zug
     * (nur wo der Kurzschluss ihn erreicht) vor ihren Gegnern.
     */
    private List<List<RoomPlan.Spawn>> waves(
            RoomContext context, RoomLayout layout, Random random, Threat threat) {
        var waves = new ArrayList<List<RoomPlan.Spawn>>();
        switch (context.kind()) {
            case BOSS, BRIDGE -> {
                var boss =
                        boss(context.sector(), context.kind() == RoomPlan.Kind.BRIDGE ? cycle : 0);
                waves.add(
                        List.of(
                                new RoomPlan.Spawn(
                                        boss,
                                        Affix.NONE,
                                        BOSS_SPAWN_X,
                                        boss.flying()
                                                ? GameRun.FLOOR
                                                        - (boss == EnemyKind.EMPRESS
                                                                ? EMPRESS_HOVER_HEIGHT
                                                                : BOSS_HOVER_HEIGHT)
                                                : GameRun.FLOOR)));
            }
            case COMBAT, ELITE -> {
                int count = waveCount(context);
                for (int wave = 0; wave < count; wave++) {
                    boolean elite =
                            context.kind() == RoomPlan.Kind.ELITE && wave == count - 1
                                    || context.sector() >= ELITE_WAVE_MIN_SECTOR
                                            && wave == count - 1
                                            && random.nextInt(ELITE_WAVE_ODDS) == 0;
                    waves.add(wave(context, wave, layout, random, elite, threat));
                }
            }
            default -> {}
        }
        return waves;
    }

    /**
     * @return Anzahl Wellen eines Kampfraums
     */
    private int waveCount(RoomContext context) {
        return context.kind() == RoomPlan.Kind.ELITE
                ? ELITE_WAVES + (context.escalation() >= ELITE_EXTRA_WAVE_ESCALATION ? 1 : 0)
                : (context.depth() < EARLY_DEPTH && cycle == 0
                                ? 1
                                : context.sector() == 0
                                                && context.depth() < STERN_EARLY_DEPTH
                                                && cycle == 0
                                        ? 1
                                        : COMBAT_WAVES)
                        + (context.escalation() >= EXTRA_WAVE_ESCALATION ? 1 : 0)
                        + (context.escalation() >= SECOND_EXTRA_WAVE_ESCALATION ? 1 : 0);
    }

    /**
     * Füllt eine Welle bis Budget oder Obergrenze. Je Gegner: Art, Champion-Zug nur ohne festen
     * Champion im Endgame, Affix nur für Champions, dann die Platzierung; Brutnester zuletzt.
     */
    private List<RoomPlan.Spawn> wave(
            RoomContext context,
            int wave,
            RoomLayout layout,
            Random random,
            boolean elite,
            Threat threat) {
        var spawns = new ArrayList<RoomPlan.Spawn>();
        if (context.depth() == 0 && cycle == 0) {
            spawns.add(
                    new RoomPlan.Spawn(
                            EnemyKind.SCUTTLER, Affix.NONE, ENTRY_LEFT_SCUTTLER_X, GameRun.FLOOR));
            spawns.add(
                    new RoomPlan.Spawn(
                            EnemyKind.SCUTTLER, Affix.NONE, ENTRY_RIGHT_SCUTTLER_X, GameRun.FLOOR));
            return spawns;
        }
        double budget = waveBudget(context, wave);
        int cap = coreCap(context.escalation(), threat);
        int eliteIndex = elite ? 0 : -1;
        while (budget >= 1 && spawns.size() < cap) {
            var kind = chooseKind(context, random, threat, budget, spawns.size());
            budget -= kind.threat();
            boolean champion =
                    rollChampion(
                            context,
                            threat == Threat.COLOSSUS || spawns.size() == eliteIndex,
                            random);
            var affix = rollAffix(champion, random);
            spawns.add(place(kind, affix, spawns.size(), layout, random));
        }
        if (threat == Threat.NESTS) addNests(spawns, context, layout, random);
        return spawns;
    }

    /**
     * Wählt die Art des nächsten Gegners; zu teure Gegner werden ohne weiteren Zug durch Drohne
     * oder Krabbler ersetzt, ausser beim ersten Gegner und bei Kolossen.
     *
     * @param budget Restbudget der Welle in Bedrohungspunkten
     * @param placed bereits platzierte Gegner der Welle
     */
    private EnemyKind chooseKind(
            RoomContext context, Random random, Threat threat, double budget, int placed) {
        var kind =
                threat == Threat.COLOSSUS ? heavy(context, random) : pick(context, random, threat);
        if (kind.threat() > budget + BUDGET_TOLERANCE && placed > 0 && threat != Threat.COLOSSUS) {
            kind = threat == Threat.SKY ? EnemyKind.DRONE : EnemyKind.SCUTTLER;
        }
        return kind;
    }

    /**
     * Macht im Endgame einen gewöhnlichen Gegner mit wachsender Chance zum Champion; der Zug fällt
     * nur ohne festen Champion und nur bei Eskalation.
     *
     * @param champion {@code true} für einen festen Champion (Kolosse, Elitegegner)
     */
    private static boolean rollChampion(RoomContext context, boolean champion, Random random) {
        if (!champion
                && context.escalation() > 0
                && random.nextInt(PERCENT)
                        < Math.min(
                                CHAMPION_CHANCE_MAX_PERCENT,
                                context.escalation() * CHAMPION_CHANCE_PER_LEVEL)) champion = true;
        return champion;
    }

    /**
     * @return Budget einer Welle in Bedrohungspunkten; die Summanden werden von links nach rechts
     *     addiert
     */
    private double waveBudget(RoomContext context, int wave) {
        return BUDGET_BASE
                + context.sector() * BUDGET_PER_SECTOR
                + (context.depth() % SECTOR_ROOMS) * BUDGET_PER_ROOM
                + wave * BUDGET_PER_WAVE
                + Math.min(BUDGET_CYCLE_MAX, cycle * BUDGET_PER_CYCLE)
                + pressure * BUDGET_PER_PRESSURE
                + Math.min(BUDGET_ESCALATION_MAX, context.escalation() * BUDGET_PER_ESCALATION);
    }

    /**
     * @return Obergrenze fest platzierter Gegner einer Welle, bei Kolossen und Flut gesenkt
     */
    private static int coreCap(int escalation, Threat threat) {
        int cap = maxCore(escalation);
        if (threat == Threat.COLOSSUS || threat == Threat.FLOOD)
            cap = Math.min(cap, HEAVY_THREAT_CORE_CAP + escalation / LEVELS_PER_HEAVY_THREAT_CORE);
        return cap;
    }

    /** Zieht die Elite-Eigenschaft nur für Champions; sonst kein Zug. */
    private static Affix rollAffix(boolean champion, Random random) {
        return champion
                ? Affix.values()[1 + random.nextInt(Affix.values().length - 1)]
                : Affix.NONE;
    }

    /** Setzt Brutnester gleichmässig mit Streuung über den Raum; ein Zug je Nest. */
    private static void addNests(
            List<RoomPlan.Spawn> spawns, RoomContext context, RoomLayout layout, Random random) {
        int nests =
                NEST_COUNT
                        + context.sector() / 2
                        + (context.escalation() > NEST_EXTRA_ESCALATION ? 1 : 0)
                        + (context.escalation() > NEST_SECOND_EXTRA_ESCALATION ? 1 : 0);
        double min = NEST_MIN_X, max = layout.width() - NEST_RIGHT_MARGIN;
        for (int i = 0; i < nests; i++) {
            double x =
                    min
                            + (max - min)
                                    * (i
                                            + NEST_OFFSET_SHARE
                                            + random.nextDouble() * NEST_SPREAD_SHARE)
                                    / nests;
            spawns.add(new RoomPlan.Spawn(EnemyKind.HIVE, Affix.NONE, x, GameRun.FLOOR));
        }
    }

    /** Schwere Bodengegner für Kolosse, passend zur Sektion. */
    private EnemyKind heavy(RoomContext context, Random random) {
        var pool = new ArrayList<EnemyKind>(List.of(EnemyKind.SENTINEL));
        if (context.sector() >= WELDER_MIN_SECTOR || context.escalation() > 0)
            pool.add(EnemyKind.WELDER);
        if (context.sector() >= SHIELDBEARER_MIN_SECTOR || context.escalation() > 0)
            pool.add(EnemyKind.SHIELDBEARER);
        if (context.sector() >= ENFORCER_MIN_SECTOR || context.escalation() > 0)
            pool.add(EnemyKind.ENFORCER);
        return pool.get(random.nextInt(pool.size()));
    }

    /**
     * Wählt eine Gegnerart. Bei Bedrohung Himmel aus den Fliegern; im Endgame mit wachsender Chance
     * aus der Besatzung einer zufälligen Sektion, bei der Tiefe des aktuellen Raums.
     *
     * @param random Strom, aus dem gezogen wird: Hauptstrom für Wellen, Strom des Raumzustands für
     *     den Alarm
     */
    private EnemyKind pick(RoomContext context, Random random, Threat threat) {
        if (threat == Threat.SKY) {
            var pool = new ArrayList<EnemyKind>(List.of(EnemyKind.DRONE, EnemyKind.DRONE));
            if (context.sector() >= JELLY_MIN_SECTOR || context.escalation() > 0)
                pool.add(EnemyKind.JELLY);
            if (context.sector() >= SEEKER_MIN_SECTOR || context.escalation() > 0)
                pool.add(EnemyKind.SEEKER);
            return pool.get(random.nextInt(pool.size()));
        }
        // Im Endgame mischt der Abgrund die Besatzungen aller Decks.
        if (context.escalation() > 0
                && random.nextInt(context.escalation() + ENDGAME_MIX_ODDS) >= ENDGAME_MIX_ODDS)
            return pick(random.nextInt(SECTORS), context.depth(), random);
        return pick(context.sector(), context.depth(), random);
    }

    /** Zieht eine Gegnerart aus der Auswahl der Sektion; genau ein Zug. */
    private static EnemyKind pick(int sector, int depth, Random random) {
        return SectorProfile.of(sector).crew(depth).pick(random);
    }

    /**
     * Platziert einen Gegner: ein Zug für die Lage, Flieger einen für die Höhe, Bodengegner ausser
     * Aal bei vorhandenen Stegen einen Zug für die Stegchance und bei Erfolg einen für den Steg.
     */
    private static RoomPlan.Spawn place(
            EnemyKind kind, Affix affix, int index, RoomLayout layout, Random random) {
        double min = SPAWN_MIN_X, max = layout.width() - SPAWN_RIGHT_MARGIN;
        double x =
                min
                        + (max - min)
                                * ((index * SPAWN_STRIDE_SHARE
                                                + random.nextDouble() * SPAWN_SPREAD_SHARE)
                                        % 1);
        double y = GameRun.FLOOR;
        switch (kind) {
            case DRONE -> y = GameRun.FLOOR - DRONE_HEIGHT - random.nextInt(DRONE_HEIGHT_SPREAD);
            case SEEKER -> y = GameRun.FLOOR - SEEKER_HEIGHT - random.nextInt(SEEKER_HEIGHT_SPREAD);
            case JELLY -> y = GameRun.FLOOR - JELLY_HEIGHT - random.nextInt(JELLY_HEIGHT_SPREAD);
            case TURRET -> y = TURRET_Y;
            default -> {
                if (kind != EnemyKind.EEL
                        && !layout.platforms().isEmpty()
                        && random.nextInt(PLATFORM_SPAWN_ODDS) == 0) {
                    var platform =
                            layout.platforms().get(random.nextInt(layout.platforms().size()));
                    if (platform.centerX() > PLATFORM_SPAWN_MIN_X) {
                        x = platform.centerX();
                        y = platform.y();
                    }
                }
            }
        }
        return new RoomPlan.Spawn(kind, affix, x, y);
    }

    /**
     * Verteilt Kisten: erst die Anzahl, dann je Kiste Lage, Steg-Züge nur bei vorhandenen Stegen
     * und der Inhalt; die erste Kiste eines Versorgungsraums ist ohne Inhaltszug eine
     * Reparaturkiste.
     */
    private static List<RoomPlan.CrateSlot> crates(
            RoomPlan.Kind kind, RoomLayout layout, Random random) {
        var crates = new ArrayList<RoomPlan.CrateSlot>();
        int count =
                switch (kind) {
                    case COMBAT -> 1 + random.nextInt(COMBAT_CRATE_SPREAD);
                    case ELITE -> ELITE_CRATES + random.nextInt(ELITE_CRATE_SPREAD);
                    case CACHE -> CACHE_CRATES;
                    default -> 0;
                };
        for (int i = 0; i < count; i++) {
            double x =
                    CRATE_LEFT_MARGIN
                            + (layout.width() - CRATE_MARGINS)
                                    * (i + CRATE_OFFSET_SHARE + random.nextDouble() * .5)
                                    / count;
            double y = GameRun.FLOOR;
            if (!layout.platforms().isEmpty() && random.nextInt(CRATE_PLATFORM_ODDS) == 0) {
                var platform = layout.platforms().get(random.nextInt(layout.platforms().size()));
                x =
                        platform.x()
                                + CRATE_LEDGE_INSET
                                + random.nextDouble()
                                        * Math.max(1, platform.width() - CRATE_LEDGE_MARGINS);
                y = platform.y();
            }
            var content =
                    kind == RoomPlan.Kind.CACHE && i == 0
                            ? SupplyCrate.Kind.REPAIR
                            : SupplyCrate.Kind.values()[random.nextInt(CRATE_CONTENT_COUNT)];
            crates.add(new RoomPlan.CrateSlot(x, y, content));
        }
        return crates;
    }

    /**
     * Ohne Aufrufer; bleibt wegen der öffentlichen Schnittstelle.
     *
     * @param sector Sektorindex
     * @return Wächter des Sektors im ersten Zyklus
     */
    public static EnemyKind boss(int sector) {
        return boss(sector, 0);
    }

    /**
     * Übergang: Leitet weiter an {@link SectorProfile#boss(int)}.
     *
     * @param sector Sektorindex
     * @param cycle Zyklus ab 0
     * @return Wächter des Sektors; auf der Brücke ab dem zweiten Zyklus die Prismenkaiserin
     */
    public static EnemyKind boss(int sector, int cycle) {
        return SectorProfile.of(sector).boss(cycle);
    }

    /** Kurzbeschreibung für die Routenwahl. */
    private static String description(RoomContext context) {
        return switch (context.kind()) {
            case COMBAT -> "Besiege alle Gegner, hol dir ein Upgrade und zerschlag Kisten.";
            case ELITE -> "Drei Patrouillen und ein Elitegegner. Seltene Beute und ein Kern.";
            case WORKSHOP -> "Gratis heilen, ein Upgrade, Medkits und eine stärkere Waffe.";
            case CACHE -> "Sicherer Umweg: Vorräte, Medkit und Schrott.";
            case MERCHANT -> "Eine Händlerin im Dunkeln. Upgrades gegen Schrott.";
            case SHRINE -> "Ein vergessener Schrein. Macht verlangt ein Opfer.";
            case BOSS -> SectorProfile.of(context.sector()).bossDescription();
            case BRIDGE ->
                    context.cycle() > 0
                            ? "Am Grund des Abgrunds wartet etwas Leuchtendes."
                            : "Die letzte Begegnung. Der Lotse erwartet dich.";
        };
    }
}
