package ch.zhaw.abyss.domain;

/**
 * Verhalten der Brutmutter, des Bosses des Forschungsdecks: schwebt neben der Figur auf und ab,
 * wählt das nächste Angriffsmuster aus der Rotation und führt die Uhr des Angriffs, an der Sog und
 * Leuchtsporen ihren Takt ablesen.
 *
 * <p>Die neun Muster stehen je in einer eigenen Klasse: Stoss ({@link BroodLunge}), Säurefontäne
 * ({@link BroodSpit}) und Eierregen ({@link BroodEggs}); ab der mittleren Phase Tinte ({@link
 * BroodInk}), Brut ({@link BroodSpawn}) und Sog ({@link BroodWhirl}); in der letzten Phase der
 * Sturz ({@link BroodDive}). Ab dem zweiten Durchlauf kommen Leuchtsporen ({@link BroodSpores}) und
 * Fischzug ({@link BroodSchool}) dazu.
 *
 * <p>Bausteine und Zahlen, die mehrere Muster teilen, stehen hier, damit kein Muster von einem
 * anderen abhängt: {@link #spit}, {@link #aimTelegraph}, {@link #touchesFloor} und {@link
 * #sinkToFloor}.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie von {@link EnemyBehavior}) und Schablonenmethode
 * (konkrete Haken von {@link BossBrain}), Mitspieler {@link BossAttack}, {@link AttackRotation}.
 */
final class BroodBrain extends BossBrain {
    /**
     * Mustercode des Stosses ({@value}); Wert nie ändern, die Tests ({@code BossGolden}, {@code
     * BossMechanicsTest}) vergleichen die Zahlenwerte.
     */
    static final int LUNGE = 0;

    /** Mustercode der Säurefontäne ({@value}). */
    static final int SPIT = 1;

    /** Mustercode der Brut ({@value}). */
    static final int SPAWN = 2;

    /** Mustercode des Sturzes ({@value}). */
    static final int DIVE = 3;

    /** Mustercode des Eierregens ({@value}). */
    static final int EGGS = 4;

    /** Mustercode der Tinte ({@value}). */
    static final int INK = 5;

    /** Mustercode des Sogs ({@value}). */
    static final int WHIRL = 6;

    /** Mustercode der Leuchtsporen ({@value}). */
    static final int SPORES = 7;

    /** Mustercode des Fischzugs ({@value}). */
    static final int SCHOOL = 8;

    /** Schwebehöhe des Fusspunkts in Welteinheiten: 230 über dem Boden. */
    static final double HOVER_FOOT_Y = WorldGeometry.FLOOR - 230;

    /** Dauer der Tintenwolke in Sekunden ({@value}). */
    static final double INK_CLOUD_SECONDS = 6.5;

    /** Tempo der Schwebewelle in Radiant je Sekunde ({@value}). */
    private static final double HOVER_BOB_RADIANS_PER_SECOND = 1.3;

    /** Ausschlag der Schwebewelle um die Schwebehöhe in Welteinheiten ({@value}). */
    private static final int HOVER_BOB_AMPLITUDE = 20;

    /** Tempo zurück zur Schwebehöhe in der Ruhe in Welteinheiten je Sekunde ({@value}). */
    private static final int IDLE_SPEED = 90;

    /** Seitlicher Abstand zur Figur im Annähern in Welteinheiten ({@value}). */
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

    /**
     * Rotation der Muster je Phase: der erste Satz gilt im ersten Durchlauf, der zweite mit
     * Leuchtsporen und Fischzug ab dem zweiten.
     */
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

    /**
     * Kehrt an Ort und Stelle zur Schwebehöhe zurück, die mit der Zeit des Tauchgangs auf und ab
     * schwingt. Gilt auch als Vorgabe im Ausholen und in der Erholung.
     */
    @Override
    void idle(Enemy enemy, GameRun run, double seconds) {
        Steering.flyTo(
                enemy,
                enemy.x,
                HOVER_FOOT_Y
                        + Math.sin(run.view().elapsed() * HOVER_BOB_RADIANS_PER_SECOND)
                                * HOVER_BOB_AMPLITUDE,
                IDLE_SPEED);
    }

    /**
     * Wendet sich der Figur zu und fliegt neben sie: im festen Abstand auf der Seite, auf der die
     * Brutmutter gerade ist, auf der schwingenden Schwebehöhe.
     */
    @Override
    void approach(Enemy enemy, GameRun run, double seconds) {
        Steering.face(enemy, run);
        double side = enemy.x < run.player.x ? -APPROACH_SIDE_DISTANCE : APPROACH_SIDE_DISTANCE;
        Steering.flyTo(
                enemy,
                run.player.x + side,
                HOVER_FOOT_Y
                        + Math.sin(run.view().elapsed() * HOVER_BOB_RADIANS_PER_SECOND)
                                * HOVER_BOB_AMPLITUDE,
                Steering.speed(enemy));
    }

    /** Holt aus, sobald die Abklingzeit abgelaufen ist. */
    @Override
    boolean ready(Enemy enemy, GameRun run) {
        return true;
    }

    /** Liefert die neun Muster der Brutmutter, Index = Mustercode. */
    @Override
    BossAttack[] attacks() {
        return ATTACKS;
    }

    /**
     * Wählt das Muster, das in der Rotation der laufenden Phase und des laufenden Durchlaufs an der
     * Reihe ist.
     */
    @Override
    void selectPattern(Enemy enemy, GameRun run) {
        enemy.pattern = ROTATION.patternAt(enemy.phase, enemy.attacks, run.view().cycle());
    }

    /** Setzt vor jedem Angriff die Uhr zurück. */
    @Override
    void beforeBegin(Enemy enemy, GameRun run) {
        enemy.clock = 0;
    }

    /**
     * Schreibt die Uhr des Angriffs für jedes Muster um die Schrittweite fort.
     *
     * @return Uhrstand in Sekunden vor dem Fortschreiben; Sog und Leuchtsporen erkennen daran, ob
     *     die Uhr in diesem Schritt eine Taktgrenze überschritten hat
     */
    @Override
    double beforeStrike(Enemy enemy, GameRun run, double seconds) {
        double before = enemy.clock;
        enemy.clock += seconds;
        return before;
    }

    /** Hält die Brutmutter nach jedem abgeschlossenen Angriff an. */
    @Override
    void beforeEnd(Enemy enemy, GameRun run) {
        enemy.vx = 0;
        enemy.vy = 0;
    }

    /** Abklingzeit in Sekunden, für alle Muster gleich. */
    @Override
    double cooldownSeconds(Enemy enemy) {
        return COOLDOWN_SECONDS;
    }

    /**
     * Baut die Vorwarnung, die Stoss und Säurefontäne teilen.
     *
     * @param enemy gesteuerter Boss
     * @return Zielstrahl von der Körpermitte zum Ziel, das beim Ausholen gemerkt wurde
     */
    static Telegraph aimTelegraph(Enemy enemy) {
        return Telegraph.aim(enemy.x, enemy.centerY(), enemy.targetX, enemy.targetY);
    }

    /**
     * Spuckt die Säurefontäne, die Säurefontäne und Sog teilen: je Salve drei Klumpen aus dem Maul
     * im Bogen auf das gemerkte Ziel ({@code enemy.targetX}), nebeneinander gestreut; jede weitere
     * Salve steigt höher und fliegt länger. Verbraucht je Klumpen eine Kennung und meldet am Ende
     * einmal {@code SHOT}.
     *
     * @param enemy gesteuerter Boss
     * @param run laufender Tauchgang
     * @param volleys Anzahl Salven
     */
    static void spit(Enemy enemy, GameRun run, int volleys) {
        for (int volley = 0; volley < volleys; volley++)
            for (int i = -1; i <= 1; i++) {
                var acid =
                        run.projectileSpawner.shoot(
                                Projectile.Kind.ACID,
                                false,
                                enemy.x + enemy.facing * MOUTH_FORWARD_OFFSET,
                                enemy.centerY(),
                                (enemy.targetX - enemy.x)
                                                / (ACID_FLIGHT_SECONDS
                                                        + volley * ACID_FLIGHT_SECONDS_PER_VOLLEY)
                                        + i * ACID_SPREAD_SPEED,
                                -ACID_RISE_SPEED - volley * ACID_RISE_SPEED_PER_VOLLEY,
                                ACID_DAMAGE * run.scaling.enemyDamage(),
                                ACID_RADIUS,
                                ACID_LIFETIME_SECONDS);
                acid.gravity = ACID_GRAVITY;
            }
        run.emit(GameEvent.at(GameEvent.Type.SHOT, enemy.x, enemy.centerY()));
    }

    /**
     * Prüft für Stoss und Sturz, ob die Brutmutter den Boden erreicht hat.
     *
     * @param enemy gesteuerter Boss
     * @return {@code true}, wenn der Fusspunkt höchstens die Toleranz über dem Boden liegt
     */
    static boolean touchesFloor(Enemy enemy) {
        return enemy.y >= WorldGeometry.FLOOR - FLOOR_TOLERANCE;
    }

    /**
     * Erholung nach Stoss und Sturz: sinkt an Ort und Stelle zum Boden, statt zur Schwebehöhe
     * zurückzukehren.
     *
     * @param enemy gesteuerter Boss
     */
    static void sinkToFloor(Enemy enemy) {
        Steering.flyTo(enemy, enemy.x, WorldGeometry.FLOOR, SINK_SPEED);
    }
}
