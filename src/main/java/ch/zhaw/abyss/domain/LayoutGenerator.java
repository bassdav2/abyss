package ch.zhaw.abyss.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Baut die begehbare Geometrie eines Raums: Breite, Laufstege und Lage der Beute.
 *
 * <p>Muster: Pure Fabrication (aus {@link RoomGenerator} gelöst), Mitspieler {@link RoomGenerator}.
 * Zustandslos.
 */
final class LayoutGenerator {
    /** Höhe der unteren Stege in Welteinheiten. */
    private static final double LOW = 470;

    /** Höhe der hohen Stege in Welteinheiten. */
    private static final double HIGH = 335;

    /** Höhe der obersten Stege des Oberdecks in Welteinheiten. */
    private static final double SKY = 215;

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

    /**
     * Baut die Geometrie: Breite (Zug nur in Kampfräumen), Stege und Lage der Beute.
     *
     * @param context Eckdaten des Raums
     * @param random Hauptstrom
     * @param skyDeckRandom Strom des Oberdecks
     * @return begehbare Geometrie
     */
    static RoomLayout layout(RoomContext context, Random random, Random skyDeckRandom) {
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

    /** Nur statische Schritte; kein Exemplar. */
    private LayoutGenerator() {}
}
