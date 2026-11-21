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

    private static final int[][] CYCLES = {
        {SPIT, LUNGE, EGGS, SPIT, LUNGE},
        {INK, LUNGE, LUNGE, SPAWN, WHIRL, SPIT, EGGS},
        {DIVE, WHIRL, INK, LUNGE, LUNGE, DIVE, EGGS, SPIT}
    };
    private static final int[][] UNLEASHED = {
        {SPIT, SPORES, LUNGE, EGGS, SCHOOL},
        {INK, LUNGE, SPORES, LUNGE, WHIRL, SCHOOL, EGGS},
        {DIVE, SCHOOL, WHIRL, SPORES, INK, LUNGE, LUNGE, DIVE, EGGS}
    };

    /** Übergang: steht für jedes Muster, das noch keine eigene Klasse hat. */
    private static final BossAttack LEGACY = new BroodLegacyAttack();

    /** Angriffsmuster der Brutmutter, Index = Mustercode. */
    private static final BossAttack[] ATTACKS = {
        LEGACY, // LUNGE
        LEGACY, // SPIT
        LEGACY, // SPAWN
        LEGACY, // DIVE
        LEGACY, // EGGS
        LEGACY, // INK
        LEGACY, // WHIRL
        LEGACY, // SPORES
        LEGACY // SCHOOL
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
        var cycle = (run.cycle() > 0 ? UNLEASHED : CYCLES)[enemy.phase];
        enemy.pattern = cycle[enemy.attacks % cycle.length];
    }

    /** Übergang: Wirkung der Wahl für Muster ohne eigene Klasse. */
    static void legacyChosen(Enemy enemy, GameRun run) {
        if (enemy.pattern == INK) run.ink = INK_TIME;
        if (enemy.pattern == SCHOOL) school(enemy, run);
    }

    /**
     * Fischzug: Reihen leuchtender Fische schiessen auf drei Höhen durch die Arena. Eine Höhe
     * bleibt frei; die nächste Reihe kommt von der anderen Seite mit einer anderen Lücke.
     */
    private static void school(Enemy enemy, GameRun run) {
        double width = run.layout().width();
        double[] heights = {GameRun.FLOOR - 40, GameRun.FLOOR - 190, GameRun.FLOOR - 340};
        int first = run.rng.nextInt(3);
        int second = (first + 1 + run.rng.nextInt(2)) % 3;
        for (int round = 0; round < 2; round++) {
            boolean fromLeft = (round == 0) == (run.player.x > width / 2);
            int gap = round == 0 ? first : second;
            for (int row = 0; row < 3; row++) {
                if (row == gap) continue;
                for (int k = 0; k < 3; k++)
                    run.lance(
                            new Lance(
                                    fromLeft ? -40 - k * 70 : width + 40 + k * 70,
                                    heights[row] + (k - 1) * 22,
                                    fromLeft ? 0 : Math.PI,
                                    1150,
                                    12 * run.enemyDamage(),
                                    1.1 + round * 1.1,
                                    Lance.Style.FISH,
                                    .5));
            }
        }
    }

    /** Übergang: Ausholzeit für Muster ohne eigene Klasse. */
    static double legacyWindupTime(Enemy enemy) {
        return switch (enemy.pattern) {
            case LUNGE -> enemy.phase >= 1 ? .65 : .9;
            case SPIT -> .7;
            case SPAWN, EGGS -> .9;
            case INK -> .8;
            case WHIRL -> .7;
            case SPORES -> .8;
            case SCHOOL -> .6;
            default -> 1.1;
        };
    }

    /** Übergang: Vorwarnung für Muster ohne eigene Klasse. */
    static Telegraph legacyTelegraph(Enemy enemy, GameRun run) {
        return switch (enemy.pattern) {
            case LUNGE, SPIT ->
                    new Telegraph(
                            Telegraph.Shape.AIM,
                            enemy.x,
                            enemy.centerY(),
                            enemy.targetX,
                            enemy.targetY);
            case DIVE -> new Telegraph(Telegraph.Shape.COLUMN, enemy.targetX, 0, 190, 0);
            case WHIRL -> new Telegraph(Telegraph.Shape.CIRCLE, enemy.x, enemy.centerY(), 260, 0);
            default -> null;
        };
    }

    /** Übergang: Ausholen für Muster ohne eigene Klasse. */
    static void legacyWindup(BossBrain brain, Enemy enemy, GameRun run, double seconds) {
        if (enemy.pattern == DIVE) Steering.flyTo(enemy, enemy.targetX, enemy.height + 40, 520);
        else brain.idle(enemy, run, seconds);
    }

    /** Übergang: Angriffsdauer für Muster ohne eigene Klasse. */
    static double legacyStrikeTime(Enemy enemy) {
        return switch (enemy.pattern) {
            case LUNGE -> .6;
            case DIVE -> 2;
            case WHIRL -> 2.4;
            case SPORES -> 1.4;
            default -> .25;
        };
    }

    @Override
    void beforeBegin(Enemy enemy, GameRun run) {
        enemy.clock = 0;
    }

    /** Übergang: Angriffsbeginn für Muster ohne eigene Klasse. */
    static void legacyStrikeStart(Enemy enemy, GameRun run) {
        switch (enemy.pattern) {
            case LUNGE -> {
                double ddx = enemy.targetX - enemy.x, ddy = enemy.targetY - enemy.centerY();
                double length = Math.max(1, Math.hypot(ddx, ddy));
                enemy.vx = ddx / length * 900;
                enemy.vy = ddy / length * 900;
            }
            case SPIT -> spit(enemy, run, enemy.phase >= 1 ? 2 : 1);
            case SPAWN -> {
                if (Brain.minions(enemy, run) < 3) {
                    var kind = run.cycle() > 0 ? EnemyKind.PRISM : EnemyKind.JELLY;
                    run.summon(kind, enemy.x - 160, GameRun.FLOOR - 160, enemy);
                    run.summon(kind, enemy.x + 160, GameRun.FLOOR - 160, enemy);
                }
            }
            case EGGS -> {
                // Eierregen: die Eier fallen aus dem Körper und schlüpfen nach kurzer Zeit.
                int count = 3 + enemy.phase;
                for (int i = 0; i < count; i++) {
                    double x = enemy.x + (i - (count - 1) / 2.0) * 120;
                    var egg = run.summon(EnemyKind.EGG, x, enemy.centerY(), enemy);
                    egg.vy = -200;
                    egg.grounded = false;
                }
                run.emit(GameEvent.at(GameEvent.Type.SHOT, enemy.x, enemy.centerY()));
            }
            case INK ->
                    run.emit(
                            new GameEvent(
                                    GameEvent.Type.MACHINE, enemy.x, enemy.centerY(), 0, "INK"));
            case WHIRL -> run.pull(enemy.x, 210, legacyStrikeTime(enemy));
            case SPORES -> {}
            case SCHOOL -> {}
            default -> {
                enemy.x = enemy.targetX;
                enemy.vx = 0;
                enemy.vy = 1500;
            }
        }
    }

    /** Säurefontäne: Klumpen im Bogen, in späteren Phasen eine zweite, weitere Salve. */
    private static void spit(Enemy enemy, GameRun run, int volleys) {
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

    @Override
    double beforeStrike(Enemy enemy, GameRun run, double seconds) {
        double before = enemy.clock;
        enemy.clock += seconds;
        return before;
    }

    /** Übergang: Angriffsschritt für Muster ohne eigene Klasse. */
    static void legacyStrike(Enemy enemy, GameRun run, double seconds, double before) {
        switch (enemy.pattern) {
            case LUNGE -> {
                Strikes.contact(enemy, run, 20);
                if (enemy.y >= GameRun.FLOOR - 1) {
                    enemy.vy = 0;
                    enemy.vx *= .8;
                }
            }
            case DIVE -> {
                enemy.vy = 1500;
                if (enemy.y >= GameRun.FLOOR - 1) {
                    enemy.vy = 0;
                    run.shockwaves(enemy.x, 18 * run.enemyDamage(), 480);
                    run.emit(new GameEvent(GameEvent.Type.SLAM, enemy.x, GameRun.FLOOR, 190, ""));
                    if (Math.abs(Steering.dx(enemy, run)) < 190)
                        run.combat.hurtPlayer(20 * run.enemyDamage(), enemy.x, enemy, true);
                    enemy.stateTime = 0;
                }
            }
            case WHIRL -> {
                // Sog mit Säureregen: wer sich nicht dagegenstemmt, landet im Maul.
                if (Math.floor(before / .55) != Math.floor(enemy.clock / .55)) {
                    enemy.targetX = run.player.x;
                    spit(enemy, run, 1);
                }
                if (Math.abs(Steering.dx(enemy, run)) < 80
                        && Math.abs(run.player.centerY() - enemy.centerY()) < 140)
                    Strikes.contact(enemy, run, 22);
            }
            case SPORES -> {
                if (Math.floor(before / .45) != Math.floor(enemy.clock / .45)) spores(enemy, run);
            }
            default -> {}
        }
    }

    /** Leuchtsporen: Ringe aus Prismageschossen aus dem Köder, jeder Ring etwas verdreht. */
    private static void spores(Enemy enemy, GameRun run) {
        int count = 14;
        double offset = enemy.clock * 1.7 + enemy.attacks;
        double lureX = enemy.x + enemy.facing * 60, lureY = enemy.y - enemy.height - 10;
        for (int k = 0; k < count; k++) {
            if (k % 7 == 3) continue;
            double angle = offset + k * Math.PI * 2 / count;
            var spore =
                    run.shoot(
                            Projectile.Kind.PRISM,
                            false,
                            lureX,
                            lureY,
                            Math.cos(angle) * 210,
                            Math.sin(angle) * 210,
                            8 * run.enemyDamage(),
                            8,
                            5);
            spore.hue = .45 + .15 * Math.sin(angle);
        }
    }

    @Override
    void beforeEnd(Enemy enemy, GameRun run) {
        enemy.vx = 0;
        enemy.vy = 0;
    }

    /** Übergang: Erholung für Muster ohne eigene Klasse. */
    static void legacyRecover(BossBrain brain, Enemy enemy, GameRun run, double seconds) {
        if (enemy.pattern == LUNGE || enemy.pattern == DIVE)
            Steering.flyTo(enemy, enemy.x, GameRun.FLOOR, 220);
        else brain.rest(enemy, run, seconds);
    }

    /** Übergang: Erholungszeit für Muster ohne eigene Klasse. */
    static double legacyRecoverTime(Enemy enemy) {
        return switch (enemy.pattern) {
            case LUNGE -> quick(enemy) ? .7 : 1.6;
            case DIVE -> 1.8;
            case EGGS -> 1.1;
            case WHIRL -> 1.2;
            default -> .8;
        };
    }

    /** Ab der zweiten Phase folgen Stösse paarweise dicht aufeinander. */
    private static boolean quick(Enemy enemy) {
        return enemy.phase >= 1 && enemy.attacks % 2 == 1;
    }

    @Override
    double cooldownSeconds(Enemy enemy) {
        return COOLDOWN_SECONDS;
    }
}
