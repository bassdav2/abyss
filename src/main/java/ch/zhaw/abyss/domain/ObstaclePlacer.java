package ch.zhaw.abyss.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Setzt die Hindernisse und Vorräte eines Raums aus dem Hauptstrom: dauerhafte Rohrgefahren in
 * Kampfräumen ab dem Maschinendeck und die Vorratskisten.
 *
 * <p>Nicht zuständig für die Lecks und Notkisten des Raumzustands ({@link ConditionRules}).
 *
 * <p>Muster: Pure Fabrication (aus {@link RoomGenerator} gelöst), Mitspieler {@link RoomDraft}.
 * Zustandslos.
 */
final class ObstaclePlacer {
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

    /**
     * Setzt in Kampfräumen ab dem Maschinendeck dauerhafte Gefahren; je Gefahr ein Zug für die Lage
     * und einer für die Art.
     *
     * @param draft Entwurf des Raums mit fertiger Geometrie; die Gefahren werden angehängt
     * @param random Hauptstrom
     */
    static void addPipeHazards(RoomDraft draft, Random random) {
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
     * Verteilt Kisten: erst die Anzahl, dann je Kiste Lage, Steg-Züge nur bei vorhandenen Stegen
     * und der Inhalt; die erste Kiste eines Versorgungsraums ist ohne Inhaltszug eine
     * Reparaturkiste.
     *
     * @param kind Raumart
     * @param layout begehbare Geometrie des Raums
     * @param random Hauptstrom
     * @return Vorratskisten in Reihenfolge
     */
    static List<RoomPlan.CrateSlot> crates(RoomPlan.Kind kind, RoomLayout layout, Random random) {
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

    /** Nur statische Schritte; kein Exemplar. */
    private ObstaclePlacer() {}
}
