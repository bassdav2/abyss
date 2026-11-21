package ch.zhaw.abyss.domain;

/**
 * Die Brutmutter, Wächterin des Forschungsdecks: ein schwimmendes Tiefseewesen mit Leuchtköder.
 * Stösst herab, spuckt Säure und legt Eier, die zu Milben schlüpfen, wenn man sie nicht rechtzeitig
 * zerschlägt. Später hüllt sie die Arena in Tinte, in der nur ihr Köder leuchtet, zieht die Figur
 * mit einem Sog heran und stürzt sich von oben herab. Ab dem zweiten Zyklus entfesselt:
 * Leuchtsporenringe und Fischzüge auf drei Höhen.
 */
final class BroodBrain extends BossBrain {
    static final int LUNGE = 0, SPIT = 1, SPAWN = 2, DIVE = 3, EGGS = 4, INK = 5, WHIRL = 6;
    static final int SPORES = 7, SCHOOL = 8;
    static final double HOVER = GameRun.FLOOR - 230;

    /** Dauer der Tintenwolke. */
    static final double INK_TIME = 6.5;

    /** Tempo der Schwebewelle in Radiant je Sekunde ({@value}). */
    private static final double HOVER_BOB_RADIANS_PER_SECOND = 1.3;

    /** Ausschlag der Schwebewelle um die Schwebehöhe in Welteinheiten ({@value}). */
    private static final int HOVER_BOB_AMPLITUDE = 20;

    /** Tempo zurück zur Schwebehöhe in der Ruhe in Welteinheiten je Sekunde ({@value}). */
    private static final int IDLE_SPEED = 90;

    /** Seitlicher Abstand zur Figur, den die Brutmutter im Annähern hält ({@value}). */
    private static final int APPROACH_SIDE_DISTANCE = 270;

    /** Abklingzeit bis zum nächsten Ausholen in Sekunden, für alle Muster gleich ({@value}). */
    private static final double COOLDOWN_SECONDS = .4;

    /** Abstand des Mauls vor der Körpermitte in Welteinheiten ({@value}). */
    private static final int MOUTH_FORWARD_OFFSET = 70;

    /** Flugzeit der Säureklumpen der ersten Salve bis zum Ziel in Sekunden ({@value}). */
    private static final double ACID_FLIGHT_SECONDS = .9;

    /** Zusätzliche Flugzeit je weiterer Salve in Sekunden ({@value}). */
    private static final double ACID_FLIGHT_SECONDS_PER_VOLLEY = .25;

    /** Seitliche Streuung benachbarter Klumpen in Welteinheiten je Sekunde ({@value}). */
    private static final int ACID_SPREAD_SPEED = 140;

    /** Steigtempo der Klumpen der ersten Salve in Welteinheiten je Sekunde ({@value}). */
    private static final int ACID_RISE_SPEED = 480;

    /** Zusätzliches Steigtempo je weiterer Salve in Welteinheiten je Sekunde ({@value}). */
    private static final int ACID_RISE_SPEED_PER_VOLLEY = 140;

    /** Schaden eines Säureklumpens vor dem Schadensfaktor des Tauchgangs ({@value}). */
    private static final int ACID_DAMAGE = 10;

    /** Radius eines Säureklumpens in Welteinheiten ({@value}). */
    private static final int ACID_RADIUS = 14;

    /** Lebensdauer eines Säureklumpens in Sekunden ({@value}). */
    private static final int ACID_LIFETIME_SECONDS = 5;

    /** Fallbeschleunigung eines Säureklumpens in Welteinheiten je Quadratsekunde ({@value}). */
    private static final int ACID_GRAVITY = 1500;

    /**
     * Abstand zum Boden in Welteinheiten, unter dem die Brutmutter als gelandet gilt ({@value}).
     */
    private static final int FLOOR_TOLERANCE = 1;

    /** Wunschtempo des Absinkens nach Stoss und Sturz in Welteinheiten je Sekunde ({@value}). */
    private static final int SINK_SPEED = 220;

    /** Rotation der Muster je Phase, mit einem eigenen Satz ab dem zweiten Durchlauf. */
    private static final AttackRotation ROTATION =
            AttackRotation.of(
                    new int[][] {
                        {SPIT, LUNGE, EGGS, SPIT, LUNGE},
                        {INK, LUNGE, LUNGE, SPAWN, WHIRL, SPIT, EGGS},
                        {DIVE, WHIRL, INK, LUNGE, LUNGE, DIVE, EGGS, SPIT}
                    },
                    new int[][] {
                        {SPIT, SPORES, LUNGE, EGGS, SCHOOL},
                        {INK, LUNGE, SPORES, LUNGE, WHIRL, SCHOOL, EGGS},
                        {DIVE, SCHOOL, WHIRL, SPORES, INK, LUNGE, LUNGE, DIVE, EGGS}
                    });

    /** Angriffsmuster der Brutmutter, Index = Mustercode. */
    private static final BossAttack[] ATTACKS = {
        new BroodLunge(),
        new BroodSpit(),
        new BroodSpawn(),
        new BroodDive(),
        new BroodEggs(),
        new BroodInk(),
        new BroodWhirl(),
        new BroodSpores(),
        new BroodSchool()
    };

    @Override
    void idle(Enemy enemy, GameRun run, double seconds) {
        Steering.flyTo(
                enemy,
                enemy.x,
                HOVER
                        + Math.sin(run.elapsed() * HOVER_BOB_RADIANS_PER_SECOND)
                                * HOVER_BOB_AMPLITUDE,
                IDLE_SPEED);
    }

    @Override
    void approach(Enemy enemy, GameRun run, double seconds) {
        Steering.face(enemy, run);
        double side = enemy.x < run.player.x ? -APPROACH_SIDE_DISTANCE : APPROACH_SIDE_DISTANCE;
        Steering.flyTo(
                enemy,
                run.player.x + side,
                HOVER
                        + Math.sin(run.elapsed() * HOVER_BOB_RADIANS_PER_SECOND)
                                * HOVER_BOB_AMPLITUDE,
                Steering.speed(enemy));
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
        enemy.pattern = ROTATION.patternAt(enemy.phase, enemy.attacks, run.cycle());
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

    @Override
    void beforeEnd(Enemy enemy, GameRun run) {
        enemy.vx = 0;
        enemy.vy = 0;
    }

    @Override
    double cooldownSeconds(Enemy enemy) {
        return COOLDOWN_SECONDS;
    }

    /** Zielstrahl von der Körpermitte zum Ziel, das beim Ausholen gemerkt wurde. */
    static Telegraph aimTelegraph(Enemy enemy) {
        return new Telegraph(
                Telegraph.Shape.AIM, enemy.x, enemy.centerY(), enemy.targetX, enemy.targetY);
    }

    /** Säurefontäne: Klumpen im Bogen, in späteren Phasen eine zweite, weitere Salve. */
    static void spit(Enemy enemy, GameRun run, int volleys) {
        for (int volley = 0; volley < volleys; volley++)
            for (int i = -1; i <= 1; i++) {
                var acid =
                        run.shoot(
                                Projectile.Kind.ACID,
                                false,
                                enemy.x + enemy.facing * MOUTH_FORWARD_OFFSET,
                                enemy.centerY(),
                                (enemy.targetX - enemy.x)
                                                / (ACID_FLIGHT_SECONDS
                                                        + volley * ACID_FLIGHT_SECONDS_PER_VOLLEY)
                                        + i * ACID_SPREAD_SPEED,
                                -ACID_RISE_SPEED - volley * ACID_RISE_SPEED_PER_VOLLEY,
                                ACID_DAMAGE * run.enemyDamage(),
                                ACID_RADIUS,
                                ACID_LIFETIME_SECONDS);
                acid.gravity = ACID_GRAVITY;
            }
        run.emit(GameEvent.at(GameEvent.Type.SHOT, enemy.x, enemy.centerY()));
    }

    /** Prüft, ob die Brutmutter den Boden erreicht hat. */
    static boolean touchesFloor(Enemy enemy) {
        return enemy.y >= GameRun.FLOOR - FLOOR_TOLERANCE;
    }

    /** Erholung nach Stoss und Sturz: sinkt an Ort und Stelle zum Boden. */
    static void sinkToFloor(Enemy enemy) {
        Steering.flyTo(enemy, enemy.x, GameRun.FLOOR, SINK_SPEED);
    }
}
