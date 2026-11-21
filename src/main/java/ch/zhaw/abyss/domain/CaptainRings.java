package ch.zhaw.abyss.domain;

/**
 * Sonarringe des Lotsen: Ringe aus Geschossen, die sich unterschiedlich schnell ausbreiten. Jeder
 * Ring hat an zufälliger Stelle eine Lücke, durch die die Figur schlüpfen kann.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link CaptainBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link CaptainBrain}.
 */
final class CaptainRings implements BossAttack {
    /** Ausholzeit in Sekunden ({@value}). */
    private static final double WINDUP_SECONDS = .7;

    /** Höhe der Ringmitte über dem Fusspunkt als Anteil der Körperhöhe ({@value}). */
    private static final double RING_HEIGHT_SHARE = .55;

    /** Radius der Kreisvorwarnung um die Ringmitte in Welteinheiten ({@value}). */
    private static final int TELEGRAPH_RADIUS = 90;

    /** Angriffsdauer in Sekunden ({@value}). */
    private static final double STRIKE_SECONDS = 1.0;

    /** Plätze für Geschosse je Ring in der letzten Phase ({@value}). */
    private static final int FINAL_PHASE_BOLT_COUNT = 18;

    /** Plätze für Geschosse je Ring vor der letzten Phase ({@value}). */
    private static final int BOLT_COUNT = 14;

    /** Ringe in der letzten Phase ({@value}). */
    private static final int FINAL_PHASE_RING_COUNT = 3;

    /** Ringe vor der letzten Phase ({@value}). */
    private static final int RING_COUNT = 2;

    /** Plätze beidseits der Lückenmitte, die ebenfalls leer bleiben ({@value}). */
    private static final int GAP_NEIGHBOR_COUNT = 1;

    /** Versatz von Ring zu Ring in Geschossabständen ({@value}). */
    private static final double RING_STAGGER = .5;

    /** Tempo des ersten Rings in Welteinheiten je Sekunde ({@value}). */
    private static final int RING_SPEED = 210;

    /** Welteinheiten je Sekunde, um die jeder weitere Ring schneller ist ({@value}). */
    private static final int RING_SPEED_STEP = 80;

    /** Schaden eines Geschosses vor dem Schadensfaktor des Tauchgangs ({@value}). */
    private static final int BOLT_DAMAGE = 9;

    /** Radius eines Geschosses in Welteinheiten ({@value}). */
    private static final int BOLT_RADIUS = 9;

    /** Lebensdauer eines Geschosses in Sekunden ({@value}). */
    private static final double BOLT_LIFETIME_SECONDS = 4.5;

    /** Erholungszeit in Sekunden ({@value}). */
    private static final double RECOVER_SECONDS = 2.0;

    /** Ausholzeit in Sekunden. */
    @Override
    public double windupSeconds(Enemy enemy) {
        return WINDUP_SECONDS;
    }

    /** Kreis um die Ringmitte. */
    @Override
    public Telegraph telegraph(Enemy enemy, GameRun run) {
        return new Telegraph(
                Telegraph.Shape.CIRCLE,
                enemy.x,
                enemy.y - enemy.height * RING_HEIGHT_SHARE,
                TELEGRAPH_RADIUS,
                0);
    }

    /** Angriffsdauer in Sekunden. */
    @Override
    public double strikeSeconds(Enemy enemy) {
        return STRIKE_SECONDS;
    }

    /**
     * Feuert alle Ringe auf einmal und meldet {@code SHOT}: je Ring ein Geschoss je Platz, ausser
     * in der Lücke aus drei Plätzen, jeder weitere Ring schneller und um einen halben Platz
     * verdreht. Zieht je Ring einen Zufallswert für die Lage der Lücke und verbraucht je Geschoss
     * eine Kennung.
     */
    @Override
    public void begin(Enemy enemy, GameRun run) {
        int count = enemy.phase >= BossBrain.FINAL_PHASE ? FINAL_PHASE_BOLT_COUNT : BOLT_COUNT;
        int rings = enemy.phase >= BossBrain.FINAL_PHASE ? FINAL_PHASE_RING_COUNT : RING_COUNT;
        double y = enemy.y - enemy.height * RING_HEIGHT_SHARE;
        for (int ring = 0; ring < rings; ring++) {
            // Bitgenau (V1): ein Zug je Ring, vor dessen Geschossen.
            int gap = run.rng.nextInt(count);
            for (int i = 0; i < count; i++) {
                int distance = Math.floorMod(i - gap, count);
                if (distance <= GAP_NEIGHBOR_COUNT || distance == count - GAP_NEIGHBOR_COUNT)
                    continue;
                double angle = (i + ring * RING_STAGGER) / count * Math.PI * 2;
                double speed = RING_SPEED + ring * RING_SPEED_STEP;
                run.shoot(
                        Projectile.Kind.BOLT,
                        false,
                        enemy.x,
                        y,
                        Math.cos(angle) * speed,
                        Math.sin(angle) * speed,
                        BOLT_DAMAGE * run.enemyDamage(),
                        BOLT_RADIUS,
                        BOLT_LIFETIME_SECONDS);
            }
        }
        run.emit(GameEvent.at(GameEvent.Type.SHOT, enemy.x, y));
    }

    /** Erholungszeit in Sekunden. */
    @Override
    public double recoverSeconds(Enemy enemy) {
        return RECOVER_SECONDS;
    }
}
