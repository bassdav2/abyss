package ch.zhaw.abyss.domain;

/**
 * Die Prismenkaiserin, Endgegnerin am Grund des Abgrunds ab dem zweiten Zyklus. Ein Kampf wie ein
 * Lichtgewitter: schwebende Prismenbolzen, die auf die Figur zuschnellen, Reihen von Lichtlanzen
 * mit Lücken, ein Lanzenregen, der Ewige Regenbogen, Lichtstürze quer durch den Saal und der
 * Sonnentanz, bei dem sich Strahlen um sie drehen. Jedes Muster hat eine erlernbare Lösung; bei
 * jedem Phasenwechsel entrückt sie kurz und lässt einen Sternenbruch los. Nach jedem Muster sinkt
 * sie erschöpft herab und ist verwundbar. Wer zu lange braucht, erlebt sie rasend.
 */
final class EmpressBrain extends BossBrain {
    static final int BOLTS = 0, LANCES = 1, SUN_DANCE = 2, DASH = 3, RAINBOW = 4, RAIN = 5;
    static final int BROOD = 6, STARBURST = 7, ASCEND = 8;

    /** Sekunden bis zur Raserei. */
    static final double FURY = 240;

    /** Schwebehöhe: mit einem Sprung oder von den Stegen aus erreichbar. */
    static final double HOVER = GameRun.FLOOR - 250;

    /** Erschöpft sinkt sie nach jedem Muster tief herab: das Fenster zum Zuschlagen. */
    static final double LOW = GameRun.FLOOR - 120;

    /** Tempo der Schwebewelle in Radiant je Sekunde ({@value}). */
    private static final double BOB_RADIANS_PER_SECOND = 1.1;

    /** Ausschlag der Schwebewelle über und unter der Schwebehöhe in Welteinheiten ({@value}). */
    private static final int BOB_AMPLITUDE = 26;

    /** Flugtempo im Ruheverhalten in Welteinheiten je Sekunde ({@value}). */
    private static final int IDLE_SPEED = 160;

    /** Tempo des Pendelns um die Raummitte in Radiant je Sekunde ({@value}). */
    private static final double SWAY_RADIANS_PER_SECOND = .45;

    /** Weite des Pendelns beidseits der Raummitte in Welteinheiten ({@value}). */
    private static final int SWAY_AMPLITUDE = 430;

    /** Drehrichtung im Uhrzeigersinn, als Wert von {@code aux} ({@value}). */
    private static final int CLOCKWISE = 1;

    /** Drehrichtung im Gegenuhrzeigersinn, als Wert von {@code aux} ({@value}). */
    private static final int COUNTERCLOCKWISE = -1;

    /** Faktor auf den Schaden aller Muster, sobald die Kaiserin rast ({@value}). */
    private static final double FURIOUS_DAMAGE_FACTOR = 1.5;

    /** Radius der Kreisvorwarnung vor einem Ring in Welteinheiten ({@value}). */
    static final int RING_TELEGRAPH_RADIUS = 180;

    /** Lückenwinkel für {@link #ring}, der keine Lücke lässt: Der Ring ist geschlossen. */
    static final double CLOSED_RING = Double.NaN;

    /** Halbe Breite der Lücke eines Rings als Winkel in Radiant ({@value}). */
    private static final double RING_GAP_HALF_ANGLE_RADIANS = .32;

    /** Schaden eines Geschosses eines Rings vor Schadensfaktor und Raserei ({@value}). */
    private static final int RING_BOLT_DAMAGE = 9;

    /** Radius eines Geschosses eines Rings in Welteinheiten ({@value}). */
    private static final int RING_BOLT_RADIUS = 9;

    /** Lebensdauer eines Geschosses eines Rings in Sekunden ({@value}). */
    private static final int RING_BOLT_LIFETIME_SECONDS = 5;

    /** Sinktempo in der Erholung in Welteinheiten je Sekunde ({@value}). */
    private static final int REST_SPEED = 260;

    /** Abklingzeit bis zum nächsten Ausholen in Sekunden, wenn die Kaiserin rast ({@value}). */
    private static final double FURIOUS_COOLDOWN_SECONDS = .1;

    /** Abklingzeit bis zum nächsten Ausholen in Sekunden ({@value}). */
    private static final double COOLDOWN_SECONDS = .3;

    /** Rotation der Muster je Phase; sie ist in jedem Durchlauf dieselbe. */
    private static final AttackRotation ROTATION =
            AttackRotation.of(
                    new int[][] {
                        {BOLTS, LANCES, DASH, RAINBOW, LANCES, SUN_DANCE},
                        {SUN_DANCE, BOLTS, RAIN, DASH, BROOD, RAINBOW, LANCES},
                        {STARBURST, DASH, SUN_DANCE, RAIN, BOLTS, DASH, RAINBOW, LANCES}
                    });

    /** Angriffsmuster der Prismenkaiserin, Index = Mustercode. */
    private static final BossAttack[] ATTACKS = {
        new EmpressBolts(),
        new EmpressLanceRows(),
        new EmpressSunDance(),
        new EmpressDash(),
        new EmpressRainbow(),
        new EmpressLanceRain(),
        new EmpressBrood(),
        new EmpressStarburst(),
        new EmpressAscend()
    };

    @Override
    void idle(Enemy enemy, GameRun run, double seconds) {
        Steering.flyTo(
                enemy,
                enemy.x,
                HOVER + Math.sin(run.elapsed() * BOB_RADIANS_PER_SECOND) * BOB_AMPLITUDE,
                IDLE_SPEED);
    }

    @Override
    void approach(Enemy enemy, GameRun run, double seconds) {
        Steering.face(enemy, run);
        double center = run.layout().width() / 2;
        double swayX = center + Math.sin(run.elapsed() * SWAY_RADIANS_PER_SECOND) * SWAY_AMPLITUDE;
        Steering.flyTo(
                enemy,
                swayX,
                HOVER + Math.sin(run.elapsed() * BOB_RADIANS_PER_SECOND) * BOB_AMPLITUDE,
                Steering.speed(enemy));
        if (!enemy.furious && enemy.animationTime > FURY) {
            enemy.furious = true;
            run.emit(new GameEvent(GameEvent.Type.MACHINE, enemy.x, enemy.centerY(), 0, "FURY"));
        }
    }

    @Override
    boolean ready(Enemy enemy, GameRun run) {
        return true;
    }

    @Override
    BossAttack[] attacks() {
        return ATTACKS;
    }

    @Override
    void selectPattern(Enemy enemy, GameRun run) {
        if (enemy.step < enemy.phase) {
            // Phasenwechsel: sie entrückt und bereitet den Sternenbruch vor.
            enemy.step = enemy.phase;
            enemy.pattern = ASCEND;
            enemy.veiled = true;
            return;
        }
        enemy.pattern = ROTATION.patternAt(enemy.phase, enemy.attacks, run.cycle());
        enemy.aux =
                (enemy.attacks / ROTATION.lengthAt(enemy.phase, run.cycle())) % 2 == 0
                        ? CLOCKWISE
                        : COUNTERCLOCKWISE;
    }

    static double power(Enemy enemy, GameRun run) {
        return run.enemyDamage() * (enemy.furious ? FURIOUS_DAMAGE_FACTOR : 1);
    }

    @Override
    void beforeBegin(Enemy enemy, GameRun run) {
        enemy.clock = 0;
    }

    @Override
    double beforeStrike(Enemy enemy, GameRun run, double seconds) {
        double before = enemy.clock;
        enemy.clock += seconds;
        return before;
    }

    /**
     * Sternenbruch: ein Ring aus Prismageschossen mit einer Lücke in Richtung {@code gapAngle}. Mit
     * {@link Double#NaN} schliesst sich der Ring vollständig.
     */
    static void ring(Enemy enemy, GameRun run, int count, double speed, double gapAngle) {
        for (int k = 0; k < count; k++) {
            double angle = k * Math.PI * 2 / count + enemy.clock;
            if (!Double.isNaN(gapAngle)
                    && Math.abs(Math.atan2(Math.sin(angle - gapAngle), Math.cos(angle - gapAngle)))
                            < RING_GAP_HALF_ANGLE_RADIANS) continue;
            var bolt =
                    run.shoot(
                            Projectile.Kind.PRISM,
                            false,
                            enemy.x,
                            enemy.centerY(),
                            Math.cos(angle) * speed,
                            Math.sin(angle) * speed,
                            RING_BOLT_DAMAGE * power(enemy, run),
                            RING_BOLT_RADIUS,
                            RING_BOLT_LIFETIME_SECONDS);
            bolt.hue = k / (double) count;
        }
        run.emit(GameEvent.at(GameEvent.Type.SHOT, enemy.x, enemy.centerY()));
    }

    @Override
    void rest(Enemy enemy, GameRun run, double seconds) {
        Steering.flyTo(enemy, enemy.x, LOW, REST_SPEED);
    }

    @Override
    void beforeEnd(Enemy enemy, GameRun run) {
        enemy.veiled = false;
    }

    @Override
    double cooldownSeconds(Enemy enemy) {
        return enemy.furious ? FURIOUS_COOLDOWN_SECONDS : COOLDOWN_SECONDS;
    }
}
