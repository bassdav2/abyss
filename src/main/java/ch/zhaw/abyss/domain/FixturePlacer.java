package ch.zhaw.abyss.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Verteilt die Raumtechnik eines Raums: feste Anlagen in Thronsaal und Bossarenen, in Kampfräumen
 * kollisionsfrei gezogene Anlagen aus dem Strom der Technik.
 *
 * <p>Muster: Pure Fabrication (aus {@link RoomGenerator} gelöst), Mitspieler {@link SectorProfile},
 * {@link WeightedTable}. Zustandslos.
 */
final class FixturePlacer {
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

    /**
     * Verteilt Raumtechnik passend zur Sektion. Ein eigener Zufallsstrom lässt die übrigen
     * Raumdaten unverändert; Thronsaal und Bossarenen ziehen nicht.
     *
     * @param context Eckdaten des Raums
     * @param layout begehbare Geometrie des Raums
     * @param hazards dauerhafte Gefahren einschliesslich der Lecks; die Technik hält Abstand
     * @param random Strom der Technik
     * @return Anlagen in der Reihenfolge ihres Entstehens
     */
    static List<RoomPlan.FixtureSlot> fixtures(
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
     * Platziert Technik kollisionsfrei in höchstens {@value #FIXTURE_ATTEMPTS} Versuchen. Zieht
     * erst die Anzahl, dann je Versuch Art, Lage und erst nach bestandener Prüfung Richtung und
     * Startversatz; verworfene Versuche ziehen nach dem Abbruch nichts mehr.
     *
     * @param context Eckdaten des Raums
     * @param layout begehbare Geometrie des Raums
     * @param hazards dauerhafte Gefahren
     * @param random Strom der Technik
     * @param result leere Liste, in die die Anlagen kommen
     * @return dieselbe Liste {@code result}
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

    /**
     * Zieht die Anzahl der Anlagen eines Kampfraums; genau ein Zug.
     *
     * @param context Eckdaten des Raums
     * @param random Strom der Technik
     * @return Anzahl der Anlagen, ab 1
     */
    private static int fixtureCount(RoomContext context, Random random) {
        return context.sector() == 0
                ? 1 + (random.nextInt(EXTRA_FIXTURE_ODDS) == 0 ? 1 : 0)
                : 1 + random.nextInt(FIXTURE_COUNT_SPREAD);
    }

    /** Nur statische Schritte; kein Exemplar. */
    private FixturePlacer() {}
}
