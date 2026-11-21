package ch.zhaw.abyss.domain;

/**
 * Der Schottmeister, Wächter der Hecksektion. Ansturm gegen die Wand, Bodenstampfer und Ankerwurf;
 * später Finten, Verstärkung, Sprungangriffe und der Schottfall, bei dem Schotts in einer Welle
 * durch die Arena krachen. Ab dem zweiten Zyklus entfesselt: Nietenringe und doppelte Druckwellen
 * auf zwei Höhen. Nach einem Ansturm in die Wand ist sein Kern lange offen.
 */
final class WardenBrain extends BossBrain {
    static final int CHARGE = 0, SLAM = 1, SUMMON = 2, LEAP = 3, FEINT = 4, ANCHOR = 5, RAIN = 6;
    static final int RIVETS = 7;

    /**
     * Schrittmarke: keine gesetzt ({@value}). Ausgangswert nach jedem abgeschlossenen Angriff;
     * Finte und Nietenring lesen ihn als «noch am Anfang».
     */
    static final int UNMARKED = 0;

    /** Schrittmarke: der Anker hat getroffen, der nächste Angriff ist ein Stampfer. */
    static final int HOOKED = 1;

    /** Schrittmarke des Nietenrings: Die Druckwellen in Sprunghöhe sind gefeuert ({@value}). */
    static final int UPPER_WAVE_FIRED = 2;

    /** Schrittmarke der Finte: Er hat gebremst und steht ({@value}). */
    static final int FEINT_BRAKING = 3;

    /** Schrittmarke der Finte: Er stürmt zurück ({@value}). */
    static final int FEINT_RETURNING = 4;

    /** Wert von {@code aux}: Der Angriff stammt aus der Rotation ({@value}). */
    static final int FROM_ROTATION = 0;

    /** Wert von {@code aux}: Ein Ankertreffer hat den Stampfer erzwungen ({@value}). */
    static final int FORCED_BY_HOOK = 1;

    /** Tempo des Ansturms und der ersten Stufe der Finte in Welteinheiten je Sekunde ({@value}). */
    static final int CHARGE_SPEED = 640;

    /** Reichweite der Trefferzone vor dem stürmenden Schottmeister in Welteinheiten ({@value}). */
    static final int CHARGE_REACH = 90;

    /** Höhe der Trefferzone des stürmenden Schottmeisters ab dem Boden ({@value}). */
    static final int CHARGE_HEIGHT = 150;

    /**
     * Schaden des Ansturms und der ersten Stufe der Finte vor dem Schadensfaktor des Tauchgangs
     * ({@value}).
     */
    static final int CHARGE_DAMAGE = 20;

    /**
     * Reichweite des Stampfers beidseits des Schottmeisters in Welteinheiten ({@value}); zugleich
     * Radius im Ereignis und in der Vorwarnung des Sprungs.
     */
    static final int SLAM_REACH = 170;

    /** Waagrechter Abstand zur Figur in Welteinheiten, ab dem er stehen bleibt ({@value}). */
    private static final int APPROACH_DISTANCE = 280;

    /** Abklingzeit bis zum nächsten Ausholen in Sekunden, für alle Muster gleich ({@value}). */
    private static final double COOLDOWN_SECONDS = .4;

    /** Ausholzeit von Ansturm und Finte in Sekunden vor dem ersten Phasenwechsel ({@value}). */
    private static final double CHARGE_WINDUP_SECONDS = .95;

    /** Ausholzeit von Ansturm und Finte in Sekunden ab dem ersten Phasenwechsel ({@value}). */
    private static final double ENRAGED_CHARGE_WINDUP_SECONDS = .8;

    /** Abstand des Endes der Ansturm-Vorwarnung zur Wand in Welteinheiten ({@value}). */
    private static final int CHARGE_TELEGRAPH_WALL_MARGIN = 50;

    /** Abstand der Bodenvorwarnung des Stampfers zu beiden Wänden in Welteinheiten ({@value}). */
    private static final int SLAM_TELEGRAPH_WALL_MARGIN = 60;

    /** Tempo der Druckwellen des Stampfers vor dem ersten Phasenwechsel ({@value}). */
    private static final int SHOCKWAVE_SPEED = 430;

    /** Tempo der Druckwellen des Stampfers ab dem ersten Phasenwechsel ({@value}). */
    private static final int ENRAGED_SHOCKWAVE_SPEED = 520;

    /**
     * Schaden des Stampfers an der Figur in Reichweite, vor dem Schadensfaktor des Tauchgangs
     * ({@value}); für jeden Stampfer gleich.
     */
    private static final int SLAM_DIRECT_DAMAGE = 18;

    /**
     * Rotation der Muster je Phase: ein Satz für den ersten Durchlauf, ein zweiter mit dem
     * Nietenring ab dem zweiten.
     */
    private static final AttackRotation ROTATION =
            AttackRotation.of(
                    new int[][] {
                        {CHARGE, SLAM, ANCHOR, CHARGE, SLAM},
                        {FEINT, SLAM, SUMMON, LEAP, ANCHOR, RAIN},
                        {RAIN, FEINT, LEAP, SLAM, CHARGE, SUMMON, LEAP}
                    },
                    new int[][] {
                        {CHARGE, RIVETS, ANCHOR, FEINT, SLAM},
                        {FEINT, RIVETS, SUMMON, LEAP, ANCHOR, RAIN, RIVETS},
                        {RAIN, FEINT, RIVETS, LEAP, SLAM, CHARGE, RIVETS, SUMMON, LEAP}
                    });

    /** Angriffsmuster des Schottmeisters, Index = Mustercode. */
    private static final BossAttack[] ATTACKS = {
        new WardenCharge(),
        new WardenSlam(),
        new WardenSummon(),
        new WardenLeap(),
        new WardenFeint(),
        new WardenAnchor(),
        new WardenBulkheadFall(),
        new WardenRivets()
    };

    @Override
    void approach(Enemy enemy, GameRun run, double seconds) {
        Steering.close(enemy, run, APPROACH_DISTANCE);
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
        if (enemy.step == HOOKED) {
            enemy.step = UNMARKED;
            enemy.pattern = SLAM;
            enemy.aux = FORCED_BY_HOOK;
            return;
        }
        enemy.aux = FROM_ROTATION;
        enemy.pattern = ROTATION.patternAt(enemy.phase, enemy.attacks, run.cycle());
    }

    @Override
    void beforeBegin(Enemy enemy, GameRun run) {
        enemy.clock = 0;
    }

    @Override
    double beforeStrike(Enemy enemy, GameRun run, double seconds) {
        enemy.clock += seconds;
        return enemy.clock;
    }

    @Override
    void beforeEnd(Enemy enemy, GameRun run) {
        if (enemy.step != HOOKED) enemy.step = UNMARKED;
    }

    @Override
    double cooldownSeconds(Enemy enemy) {
        return COOLDOWN_SECONDS;
    }

    /**
     * Ausholzeit des Ansturms; die Finte holt genauso aus, damit sie bis zum Bremsen nicht vom
     * Ansturm zu unterscheiden ist.
     *
     * @param enemy gesteuerter Schottmeister
     * @return Ausholzeit in Sekunden, vor dem Faktor für «Flink»
     */
    static double chargeWindupSeconds(Enemy enemy) {
        return enemy.enraged ? ENRAGED_CHARGE_WINDUP_SECONDS : CHARGE_WINDUP_SECONDS;
    }

    /**
     * Vorwarnung des Ansturms, die auch die Finte zeigt: eine Bodenlinie vom Schottmeister bis kurz
     * vor die Wand, auf die er blickt.
     *
     * @param enemy gesteuerter Schottmeister
     * @param run laufender Tauchgang
     * @return Bodenlinie vom Standort bis vor die Wand in Blickrichtung
     */
    static Telegraph chargeTelegraph(Enemy enemy, GameRun run) {
        double width = run.layout().width();
        return new Telegraph(
                Telegraph.Shape.FLOOR,
                enemy.x,
                enemy.y,
                enemy.facing > 0
                        ? width - CHARGE_TELEGRAPH_WALL_MARGIN
                        : CHARGE_TELEGRAPH_WALL_MARGIN,
                enemy.y);
    }

    /**
     * Vorwarnung des Stampfers, die auch der Nietenring zeigt: der ganze Boden der Arena, mit
     * Abstand zu beiden Wänden.
     *
     * @param run laufender Tauchgang
     * @return Bodenzone über die Raumbreite
     */
    static Telegraph slamTelegraph(GameRun run) {
        double width = run.layout().width();
        return new Telegraph(
                Telegraph.Shape.FLOOR,
                SLAM_TELEGRAPH_WALL_MARGIN,
                GameRun.FLOOR,
                width - SLAM_TELEGRAPH_WALL_MARGIN,
                0);
    }

    static void slam(Enemy enemy, GameRun run, double damage) {
        run.shockwaves(
                enemy.x,
                damage * run.enemyDamage(),
                enemy.enraged ? ENRAGED_SHOCKWAVE_SPEED : SHOCKWAVE_SPEED);
        run.emit(new GameEvent(GameEvent.Type.SLAM, enemy.x, enemy.y, SLAM_REACH, ""));
        if (Math.abs(Steering.dx(enemy, run)) < SLAM_REACH && run.player.grounded)
            run.combat.hurtPlayer(SLAM_DIRECT_DAMAGE * run.enemyDamage(), enemy.x, enemy, true);
    }
}
