package ch.zhaw.abyss.domain;

/**
 * Prismenbolzen der Prismenkaiserin: drei Fächer aus den Flügeln, die kurz in der Luft hängen und
 * dann auf die Position der Figur zuschnellen. Seitwärts laufen genügt, stehen bleiben nicht. Die
 * Kaiserin steuert während des Angriffs nicht.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EmpressBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link EmpressBrain}.
 */
final class EmpressBolts implements BossAttack {
    /** Ausholzeit in Sekunden ({@value}). */
    private static final double WINDUP_SECONDS = .7;

    /** Angriffsdauer in Sekunden ({@value}). */
    private static final double STRIKE_SECONDS = 1.3;

    /** Anzahl der Fächer je Angriff ({@value}). */
    private static final int VOLLEY_COUNT = 3;

    /** Abstand zwischen zwei Fächern in Sekunden ({@value}). */
    private static final double VOLLEY_INTERVAL_SECONDS = .4;

    /** Bolzen je Fächer in der ersten Phase ({@value}). */
    private static final int BOLT_COUNT = 10;

    /** Zusätzliche Bolzen je Fächer mit jeder weiteren Phase ({@value}). */
    private static final int EXTRA_BOLT_COUNT_PER_PHASE = 2;

    /** Lage eines Bolzens in der Mitte seines Fächerabschnitts, in Abschnitten ({@value}). */
    private static final double SECTOR_CENTER_SHARE = .5;

    /** Verdrehung des ersten und des dritten Fächers gegen den mittleren in Radiant ({@value}). */
    private static final double VOLLEY_TWIST_RADIANS = .08;

    /** Waagrechter Abstand der Startpunkte von der Kaiserin in Welteinheiten ({@value}). */
    private static final int MUZZLE_OFFSET_X = 70;

    /** Senkrechter Abstand der Startpunkte von der Körpermitte in Welteinheiten ({@value}). */
    private static final int MUZZLE_OFFSET_Y = 50;

    /** Starttempo der Bolzen in Welteinheiten je Sekunde, bevor sie abbremsen ({@value}). */
    private static final int LAUNCH_SPEED = 380;

    /** Schaden eines Bolzens vor Schadensfaktor und Raserei ({@value}). */
    private static final int BOLT_DAMAGE = 9;

    /** Radius eines Bolzens in Welteinheiten ({@value}). */
    private static final int BOLT_RADIUS = 9;

    /** Lebensdauer eines Bolzens in Sekunden ({@value}). */
    private static final int BOLT_LIFETIME_SECONDS = 5;

    /**
     * Tempofaktor je Sekunde, mit dem die Bolzen nach dem Start in der Luft abbremsen ({@value}).
     */
    private static final double HANG_SPEED_FACTOR_PER_SECOND = .15;

    /** Alter in Sekunden, in dem der erste Bolzen eines Fächers zuschnellt ({@value}). */
    private static final double FIRST_SURGE_AT_SECONDS = .9;

    /** Verzögerung des Zuschnellens von Bolzen zu Bolzen in Sekunden ({@value}). */
    private static final double SURGE_STAGGER_SECONDS = .035;

    /** Tempo des Zuschnellens in Welteinheiten je Sekunde, wenn die Kaiserin rast ({@value}). */
    private static final int FURIOUS_SURGE_SPEED = 950;

    /** Tempo des Zuschnellens in Welteinheiten je Sekunde ({@value}). */
    private static final int SURGE_SPEED = 760;

    /** Versatz des Farbtons von Fächer zu Fächer in Umläufen des Farbkreises ({@value}). */
    private static final double HUE_SHIFT_PER_VOLLEY = .2;

    /** Erholungszeit in Sekunden ({@value}). */
    private static final double RECOVER_SECONDS = .9;

    /** Ausholzeit in Sekunden. */
    @Override
    public double windupSeconds(Enemy enemy) {
        return WINDUP_SECONDS;
    }

    /** Angriffsdauer in Sekunden. */
    @Override
    public double strikeSeconds(Enemy enemy) {
        return STRIKE_SECONDS;
    }

    /**
     * Feuert je einen Fächer, sobald die Uhr des Angriffs dessen Zeitpunkt überschreitet: den
     * ersten im ersten Schritt, die weiteren im Fächertakt.
     */
    @Override
    public void strike(
            BossBrain brain, Enemy enemy, GameRun run, double seconds, double clockBefore) {
        for (int burst = 0; burst < VOLLEY_COUNT; burst++)
            if (clockBefore <= burst * VOLLEY_INTERVAL_SECONDS
                    && enemy.clock > burst * VOLLEY_INTERVAL_SECONDS) bolts(enemy, run, burst);
    }

    /**
     * Feuert einen Fächer: Die Bolzen starten auf einem Halbbogen über der Kaiserin nach oben und
     * aussen, bremsen ab und hängen kurz in der Luft. Das Zuschnellen auf die Figur, einer nach dem
     * anderen, steuert danach jedes Geschoss selbst. Verbraucht je Bolzen eine Kennung und meldet
     * danach einen Schuss.
     *
     * @param enemy die Kaiserin
     * @param run laufender Tauchgang
     * @param burst Nummer des Fächers ab 0; verdreht den Fächer und verschiebt den Farbton
     */
    private static void bolts(Enemy enemy, GameRun run, int burst) {
        int count = BOLT_COUNT + enemy.phase * EXTRA_BOLT_COUNT_PER_PHASE;
        for (int i = 0; i < count; i++) {
            double angle =
                    Math.PI
                            + (i + SECTOR_CENTER_SHARE) * Math.PI / count
                            + (burst - 1) * VOLLEY_TWIST_RADIANS;
            var bolt =
                    run.projectileSpawner.shoot(
                            Projectile.Kind.PRISM,
                            false,
                            enemy.x + Math.cos(angle) * MUZZLE_OFFSET_X,
                            enemy.centerY() + Math.sin(angle) * MUZZLE_OFFSET_Y,
                            Math.cos(angle) * LAUNCH_SPEED,
                            Math.sin(angle) * LAUNCH_SPEED,
                            BOLT_DAMAGE * EmpressBrain.power(enemy, run),
                            BOLT_RADIUS,
                            BOLT_LIFETIME_SECONDS);
            bolt.accel = HANG_SPEED_FACTOR_PER_SECOND;
            bolt.surgeAt = FIRST_SURGE_AT_SECONDS + i * SURGE_STAGGER_SECONDS;
            bolt.surgeSpeed = (enemy.furious ? FURIOUS_SURGE_SPEED : SURGE_SPEED);
            bolt.hue = (i / (double) count + burst * HUE_SHIFT_PER_VOLLEY) % 1;
        }
        run.emit(GameEvent.at(GameEvent.Type.SHOT, enemy.x, enemy.centerY()));
    }

    /** Erholungszeit in Sekunden. */
    @Override
    public double recoverSeconds(Enemy enemy) {
        return RECOVER_SECONDS;
    }
}
