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

    private static final int[][] CYCLES = {
        {CHARGE, SLAM, ANCHOR, CHARGE, SLAM},
        {FEINT, SLAM, SUMMON, LEAP, ANCHOR, RAIN},
        {RAIN, FEINT, LEAP, SLAM, CHARGE, SUMMON, LEAP}
    };
    private static final int[][] UNLEASHED = {
        {CHARGE, RIVETS, ANCHOR, FEINT, SLAM},
        {FEINT, RIVETS, SUMMON, LEAP, ANCHOR, RAIN, RIVETS},
        {RAIN, FEINT, RIVETS, LEAP, SLAM, CHARGE, RIVETS, SUMMON, LEAP}
    };

    /** Übergang: steht für jedes Muster, das noch keine eigene Klasse hat. */
    private static final BossAttack LEGACY = new WardenLegacyAttack();

    /** Angriffsmuster des Schottmeisters, Index = Mustercode. */
    private static final BossAttack[] ATTACKS = {
        new WardenCharge(),
        LEGACY, // SLAM
        new WardenSummon(),
        LEGACY, // LEAP
        new WardenFeint(),
        LEGACY, // ANCHOR
        LEGACY, // RAIN
        LEGACY // RIVETS
    };

    @Override
    void approach(Enemy e, GameRun run, double dt) {
        Steering.close(e, run, 280);
    }

    @Override
    boolean ready(Enemy e, GameRun run) {
        return true;
    }

    @Override
    BossAttack[] attacks() {
        return ATTACKS;
    }

    @Override
    void selectPattern(Enemy e, GameRun run) {
        if (e.step == HOOKED) {
            e.step = 0;
            e.pattern = SLAM;
            e.aux = 1;
            return;
        }
        e.aux = 0;
        var cycle = (run.cycle() > 0 ? UNLEASHED : CYCLES)[e.phase];
        e.pattern = cycle[e.attacks % cycle.length];
    }

    /** Übergang: Wirkung der Wahl für Muster ohne eigene Klasse. */
    static void legacyChosen(Enemy e, GameRun run) {
        if (e.pattern == RAIN) rain(e, run);
    }

    /**
     * Schottfall: sieben Schotts krachen nacheinander von der Seite der Figur aus durch die Arena.
     * Eine Lücke bleibt; wer mit der Welle läuft oder durch die Lücke ausweicht, bleibt heil.
     */
    private static void rain(Enemy e, GameRun run) {
        double width = run.layout().width();
        int columns = 7;
        double span = (width - 180) / columns;
        boolean fromLeft = run.player.x < width / 2;
        int gap = 1 + run.rng.nextInt(columns - 2);
        for (int i = 0; i < columns; i++) {
            if (i == gap) continue;
            int slot = fromLeft ? i : columns - 1 - i;
            double x = 90 + span * (slot + .5);
            run.addHazard(
                    new Hazard(
                            x, span * .92, Hazard.Kind.BARRAGE, -(1.0 + i * .26), 1.4 + i * .26));
        }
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

    /** Übergang: Ausholzeit für Muster ohne eigene Klasse. */
    static double legacyWindupTime(Enemy e) {
        return switch (e.pattern) {
            case SLAM -> e.aux > 0 ? .35 : .8;
            case ANCHOR -> .7;
            case RAIN -> 1.0;
            case RIVETS -> .85;
            default -> .6;
        };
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

    /** Übergang: Vorwarnung für Muster ohne eigene Klasse. */
    static Telegraph legacyTelegraph(Enemy e, GameRun run) {
        double width = run.layout().width();
        return switch (e.pattern) {
            case SLAM, RIVETS ->
                    new Telegraph(Telegraph.Shape.FLOOR, 60, GameRun.FLOOR, width - 60, 0);
            case LEAP ->
                    new Telegraph(Telegraph.Shape.CIRCLE, e.targetX, GameRun.FLOOR - 20, 170, 0);
            case ANCHOR ->
                    new Telegraph(
                            Telegraph.Shape.AIM, e.x, e.y - e.height * .6, e.targetX, e.targetY);
            default -> null;
        };
    }

    /** Übergang: Angriffsdauer für Muster ohne eigene Klasse. */
    static double legacyStrikeTime(Enemy e) {
        return switch (e.pattern) {
            case LEAP -> 2.5;
            case RIVETS -> .7;
            default -> .3;
        };
    }

    @Override
    void beforeBegin(Enemy e, GameRun run) {
        e.clock = 0;
    }

    /** Übergang: Angriffsbeginn für Muster ohne eigene Klasse. */
    static void legacyStrikeStart(Enemy e, GameRun run) {
        switch (e.pattern) {
            case SLAM -> slam(e, run, 17);
            case LEAP -> {
                e.vy = -1050;
                e.grounded = false;
                e.homeX = GameRun.clamp((e.targetX - e.x) / .95, -700, 700);
            }
            case ANCHOR -> {
                double y = e.y - e.height * .6;
                double angle = Math.atan2(e.targetY - y, e.targetX - e.x);
                var anchor =
                        run.shoot(
                                Projectile.Kind.ENEMY_HARPOON,
                                false,
                                e.x + e.facing * 50,
                                y,
                                Math.cos(angle) * 980,
                                Math.sin(angle) * 980,
                                12 * run.enemyDamage(),
                                16,
                                2);
                anchor.hook = true;
                anchor.owner = e.id;
                run.emit(GameEvent.at(GameEvent.Type.HARPOON, e.x, y));
            }
            case RAIN -> run.emit(new GameEvent(GameEvent.Type.SLAM, e.x, e.y, 200, ""));
            case RIVETS -> {
                slam(e, run, 15);
                rivets(e, run);
            }
            default -> {}
        }
    }

    /** Nietenring: Bolzen fliegen sternförmig aus dem Stampfer, mit einer Lücke über der Figur. */
    private static void rivets(Enemy e, GameRun run) {
        int count = e.phase >= 2 ? 16 : 12;
        double toward = Math.atan2(run.player.centerY() - e.centerY(), run.player.x - e.x);
        for (int i = 0; i < count; i++) {
            double angle = -Math.PI + i * Math.PI / (count - 1);
            if (Math.abs(Math.atan2(Math.sin(angle - toward), Math.cos(angle - toward))) < .2)
                continue;
            run.shoot(
                    Projectile.Kind.BOLT,
                    false,
                    e.x,
                    e.centerY() - 20,
                    Math.cos(angle) * 360,
                    Math.sin(angle) * 360,
                    9 * run.enemyDamage(),
                    9,
                    4);
        }
    }

    @Override
    double beforeStrike(Enemy e, GameRun run, double dt) {
        e.clock += dt;
        return e.clock;
    }

    /** Übergang: Angriffsschritt für Muster ohne eigene Klasse. */
    static void legacyStrike(Enemy e, GameRun run) {
        switch (e.pattern) {
            case LEAP -> {
                e.vx = e.homeX;
                if (e.grounded && e.stateTime < 2.3) {
                    slam(e, run, 20);
                    e.stateTime = 0;
                }
            }
            case RIVETS -> {
                // Zweite Druckwelle in Sprunghöhe: erst springen, dann stehen bleiben.
                if (e.step == 0 && e.clock > .45) {
                    e.step = 2;
                    for (int side : new int[] {-1, 1})
                        run.shoot(
                                Projectile.Kind.SHOCKWAVE,
                                false,
                                e.x + side * 70,
                                GameRun.FLOOR - 150,
                                side * 470,
                                0,
                                15 * run.enemyDamage(),
                                22,
                                4);
                }
            }
            default -> {}
        }
    }

    private static void slam(Enemy e, GameRun run, double damage) {
        run.shockwaves(e.x, damage * run.enemyDamage(), e.enraged ? 520 : 430);
        run.emit(new GameEvent(GameEvent.Type.SLAM, e.x, e.y, 170, ""));
        if (Math.abs(Steering.dx(e, run)) < 170 && run.player.grounded)
            run.combat.hurtPlayer(18 * run.enemyDamage(), e.x, e, true);
    }

    @Override
    void beforeEnd(Enemy e, GameRun run) {
        if (e.step != HOOKED) e.step = 0;
    }

    /** Übergang: Erholungszeit für Muster ohne eigene Klasse. */
    static double legacyRecoverTime(Enemy e) {
        return switch (e.pattern) {
            case SLAM -> 1.5;
            case RAIN -> 1.8;
            case ANCHOR -> .8;
            case RIVETS -> 1.3;
            default -> 1.6;
        };
    }

    @Override
    double cooldownSeconds(Enemy e) {
        return .4;
    }
}
