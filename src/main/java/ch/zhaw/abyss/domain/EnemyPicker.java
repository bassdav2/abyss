package ch.zhaw.abyss.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Wählt Art und Startplatz fest platzierter Gegner. Der Strom ist immer Parameter: die Wellen
 * ziehen aus dem Hauptstrom, die Alarmverstärkung aus dem Strom des Raumzustands.
 *
 * <p>Muster: Pure Fabrication (aus {@link RoomGenerator} gelöst), Mitspieler {@link RoomGenerator},
 * {@link SectorProfile}. Zustandslos.
 */
final class EnemyPicker {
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

    /**
     * Wählt eine Gegnerart. Bei Bedrohung Himmel aus den Fliegern; im Endgame mit wachsender Chance
     * aus der Besatzung einer zufälligen Sektion, bei der Tiefe des aktuellen Raums.
     *
     * @param random Strom, aus dem gezogen wird: Hauptstrom für Wellen, Strom des Raumzustands für
     *     den Alarm
     */
    static EnemyKind pick(RoomContext context, Random random, Threat threat) {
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
            return pick(random.nextInt(RouteMap.SECTORS), context.depth(), random);
        return pick(context.sector(), context.depth(), random);
    }

    /** Zieht eine Gegnerart aus der Auswahl der Sektion; genau ein Zug. */
    private static EnemyKind pick(int sector, int depth, Random random) {
        return SectorProfile.of(sector).crew(depth).pick(random);
    }

    /** Schwere Bodengegner für Kolosse, passend zur Sektion. */
    static EnemyKind heavy(RoomContext context, Random random) {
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
     * Platziert einen Gegner: ein Zug für die Lage, Flieger einen für die Höhe, Bodengegner ausser
     * Aal bei vorhandenen Stegen einen Zug für die Stegchance und bei Erfolg einen für den Steg.
     */
    static RoomPlan.Spawn place(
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

    /** Nur statische Schritte; kein Exemplar. */
    private EnemyPicker() {}
}
