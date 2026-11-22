package ch.zhaw.abyss.domain;

/**
 * Salve der Plasmawaffe: Plasmakugeln, die beim Aufprall explodieren.
 *
 * <p>Nicht zuständig für Abschusspunkt und Zielhilfe ({@link HarpoonVolley}).
 *
 * <p>Muster: Pure Fabrication (aus {@link Arsenal} gelöst), Mitspieler {@link HarpoonVolley}.
 */
final class PlasmaVolley {
    /** Winkel zwischen benachbarten Plasmakugeln in Radiant ({@value}). */
    private static final double FAN_STEP_RADIANS = .12;

    /** Tempo einer Plasmakugel in Einheiten pro Sekunde ({@value}). */
    private static final int PLASMA_SPEED = 880;

    /** Trefferradius der grossen Ladung in Welteinheiten ({@value}). */
    private static final int HEAVY_RADIUS = 18;

    /** Trefferradius einer Plasmakugel in Welteinheiten ({@value}). */
    private static final int PLASMA_RADIUS = 12;

    /** Lebensdauer einer Plasmakugel in Sekunden ({@value}). */
    private static final double PLASMA_LIFE_SECONDS = 1.2;

    /** Explosionsradius der grossen Ladung vor dem Flächenfaktor in Welteinheiten ({@value}). */
    private static final int HEAVY_EXPLOSION_RADIUS = 150;

    /** Explosionsradius einer Plasmakugel vor dem Flächenfaktor in Welteinheiten ({@value}). */
    private static final int EXPLOSION_RADIUS = 85;

    private final GameRun run;

    /**
     * Merkt sich den Tauchgang; die Figur wird bei jedem Schuss neu gelesen.
     *
     * @param run laufender Tauchgang
     */
    PlasmaVolley(GameRun run) {
        this.run = run;
    }

    /**
     * Feuert die Plasmakugeln eines Fernschlags als Fächer um den Zielwinkel; sie explodieren beim
     * Aufprall, im dritten Schlag besonders gross. Setzt danach den Vorstoss der Figur und meldet
     * den Schuss. Verbraucht je Kugel eine Kennung.
     *
     * @param swing laufender Schlag; liefert Schaden und Vorstoss
     * @param originX x-Lage des Abschusspunkts in Welteinheiten
     * @param originY y-Lage des Abschusspunkts in Welteinheiten
     * @param aim senkrechter Zielwinkel der Zielhilfe in Radiant, positiv nach unten
     * @param count Zahl der Plasmakugeln, mindestens 1
     */
    void fire(Swing swing, double originX, double originY, double aim, int count) {
        var p = run.player;
        boolean heavy = p.melee.swingIndex == ComboAttack.THIRD_SWING_INDEX;
        for (int i = 0; i < count; i++) {
            double angle = aim + (i - (count - 1) / 2.0) * FAN_STEP_RADIANS;
            var plasma =
                    run.projectileSpawner.shoot(
                            Projectile.Kind.PLASMA,
                            true,
                            originX,
                            originY,
                            p.facing * Math.cos(angle) * PLASMA_SPEED,
                            Math.sin(angle) * PLASMA_SPEED,
                            swing.damage(),
                            heavy ? HEAVY_RADIUS : PLASMA_RADIUS,
                            PLASMA_LIFE_SECONDS);
            plasma.explosionRadius =
                    (heavy ? HEAVY_EXPLOSION_RADIUS : EXPLOSION_RADIUS) * p.build.stats.area();
            plasma.homing = p.build.stacks(Item.HOMING) > 0;
        }
        p.moves.lungeVelocity = p.facing * swing.lunge() * ComboAttack.LUNGE_SPEED_FACTOR;
        run.emit(GameEvent.at(GameEvent.Type.SHOT, originX, originY));
    }
}
