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

    /** Schrittmarke: der Anker hat getroffen, der nächste Angriff ist ein Stampfer. */
    static final int HOOKED = 1;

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
        Steering.close(enemy, run, 280);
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
            enemy.step = 0;
            enemy.pattern = SLAM;
            enemy.aux = 1;
            return;
        }
        enemy.aux = 0;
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
        if (enemy.step != HOOKED) enemy.step = 0;
    }

    @Override
    double cooldownSeconds(Enemy enemy) {
        return .4;
    }

    /**
     * Ausholzeit des Ansturms; die Finte holt genauso aus, damit sie bis zum Bremsen nicht vom
     * Ansturm zu unterscheiden ist.
     *
     * @param enemy gesteuerter Schottmeister
     * @return Ausholzeit in Sekunden, vor dem Faktor für «Flink»
     */
    static double chargeWindupSeconds(Enemy enemy) {
        return enemy.enraged ? .8 : .95;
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
                enemy.facing > 0 ? width - 50 : 50,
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
        return new Telegraph(Telegraph.Shape.FLOOR, 60, GameRun.FLOOR, width - 60, 0);
    }

    static void slam(Enemy enemy, GameRun run, double damage) {
        run.shockwaves(enemy.x, damage * run.enemyDamage(), enemy.enraged ? 520 : 430);
        run.emit(new GameEvent(GameEvent.Type.SLAM, enemy.x, enemy.y, 170, ""));
        if (Math.abs(Steering.dx(enemy, run)) < 170 && run.player.grounded)
            run.combat.hurtPlayer(18 * run.enemyDamage(), enemy.x, enemy, true);
    }
}
