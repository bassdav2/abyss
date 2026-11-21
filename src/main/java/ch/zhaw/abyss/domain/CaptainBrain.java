package ch.zhaw.abyss.domain;

import ch.zhaw.abyss.domain.Enemy.State;

/**
 * Der Lotse auf der Brücke: ein Kampf ums Ausweichen. Er trägt Deckung und blockt fast alles; nur
 * in den Pausen nach seinen Mustern dringt Schaden durch, und auch dann nur ein Stück. Wer ihm zu
 * nahe kommt, dem blinzelt er davon. Seine Muster lassen sich lernen:
 *
 * <ul>
 *   <li>Taktfeuer: Lanzen von beiden Wänden im Rhythmus, tief (springen) oder hoch (unten bleiben).
 *   <li>Ankerkette: eine Lanzenwelle von der Decke; zwischen zwei Säulen stehen oder
 *       hindurchdashen.
 *   <li>Zielstrahlen: Harpunen von oben, die dorthin zielen, wo du gerade stehst.
 *   <li>Enterangriff: Er erscheint hinter dir und schlägt nach einer kurzen Warnung zu.
 *   <li>Sonarringe: Ringe aus Geschossen mit einer Lücke.
 *   <li>dazu Harpune, Ansturm, Bodenwelle, Kreuzfeuer, Sperrfeuer, Drohnen, Enterkommando und
 *       Torpedos, die ihn selbst betäuben, wenn man sie in ihn lenkt.
 * </ul>
 *
 * Beim Phasenwechsel verschwindet er und lässt eine Ankerkette los, bevor er zurückkehrt.
 */
final class CaptainBrain extends BossBrain {
    static final int HARPOON = 0, CHARGE = 1, WAVE = 2, DRONES = 3, BARRAGE = 4, TORPEDO = 5;
    static final int CROSSFIRE = 6, BOARDING = 7, RHYTHM = 8, ANCHORS = 9, BEAMS = 10;
    static final int BLINK = 11, RINGS = 12;
    private static final int[][] CYCLES = {
        {HARPOON, RHYTHM, CHARGE, TORPEDO, BEAMS, WAVE},
        {CROSSFIRE, ANCHORS, BLINK, TORPEDO, RINGS, RHYTHM, DRONES, HARPOON},
        {BARRAGE, BEAMS, ANCHORS, BLINK, RHYTHM, BOARDING, RINGS, TORPEDO, CROSSFIRE}
    };

    /** Höhe der tiefen und der hohen Lanzen. */
    static final double LOW = GameRun.FLOOR - 32, HIGH = GameRun.FLOOR - 150;

    /** Deckung als Anteil der Lebenspunkte: Stoss beim Öffnen, Füllrate, Obergrenze. */
    static final double OPEN_BURST = .03, STUN_BURST = .05, OPEN_RATE = .018, OPEN_CAP = .06;

    static final double CLOSED_RATE = .004, CLOSED_CAP = .012;

    /** Übergang: steht für jedes Muster, das noch keine eigene Klasse hat. */
    private static final BossAttack LEGACY = new CaptainLegacyAttack();

    /** Angriffsmuster des Lotsen, Index = Mustercode. */
    private static final BossAttack[] ATTACKS = {
        new CaptainHarpoon(),
        new CaptainCharge(),
        new CaptainWave(),
        new CaptainDrones(),
        new CaptainBarrage(),
        new CaptainTorpedo(),
        new CaptainCrossfire(),
        new CaptainBoarding(),
        new CaptainRhythm(),
        new CaptainAnchors(),
        new CaptainBeams(),
        new CaptainBlink(),
        LEGACY // RINGS
    };

    // --- Deckung und Blinzeln ------------------------------------------------------------------

    @Override
    void tick(Enemy enemy, GameRun run, double seconds) {
        enemy.blinkCooldown = Math.max(0, enemy.blinkCooldown - seconds);
        boolean open = enemy.state == State.RECOVER || enemy.state == State.STUNNED;
        double easy = run.player.explorer ? 1.6 : 1;
        if (open && !enemy.exposedLast)
            enemy.guard =
                    Math.max(
                            enemy.guard,
                            enemy.maxHealth
                                    * (enemy.state == State.STUNNED ? STUN_BURST : OPEN_BURST));
        if (!open && enemy.exposedLast)
            enemy.guard = Math.min(enemy.guard, enemy.maxHealth * CLOSED_CAP);
        enemy.exposedLast = open;
        double cap = (open ? OPEN_CAP : CLOSED_CAP) * enemy.maxHealth;
        double rate = (open ? OPEN_RATE : CLOSED_RATE) * easy * enemy.maxHealth;
        if (enemy.guard < cap) enemy.guard = Math.min(cap, enemy.guard + rate * seconds);
    }

    @Override
    void spawned(Enemy enemy, GameRun run) {
        enemy.guard = enemy.maxHealth * CLOSED_CAP;
    }

    @Override
    void approach(Enemy enemy, GameRun run, double seconds) {
        Steering.keepDistance(enemy, run, 300, 430);
        // Nahkämpfern blinzelt er davon: Schaden gibt es in seinen Pausen, nicht im Gedränge.
        if (enemy.blinkCooldown <= 0 && Math.abs(Steering.dx(enemy, run)) < 150)
            blinkAway(enemy, run);
    }

    private static void blinkAway(Enemy enemy, GameRun run) {
        double width = run.layout().width();
        double side = run.player.x < width / 2 ? 1 : -1;
        double x = GameRun.clamp(run.player.x + side * 480, 160, width - 160);
        if (Math.abs(x - run.player.x) < 300)
            x = GameRun.clamp(run.player.x - side * 480, 160, width - 160);
        teleport(enemy, run, x);
        enemy.blinkCooldown = 2.4 - .5 * enemy.phase;
        Steering.face(enemy, run);
    }

    static void teleport(Enemy enemy, GameRun run, double x) {
        run.emit(
                new GameEvent(
                        GameEvent.Type.SPAWN, enemy.x, enemy.y, enemy.kind.ordinal(), "blink"));
        enemy.x = x;
        enemy.vx = 0;
        run.emit(
                new GameEvent(
                        GameEvent.Type.SPAWN, enemy.x, enemy.y, enemy.kind.ordinal(), "blink"));
    }

    // --- Phasenwechsel -------------------------------------------------------------------------

    @Override
    void phaseChanged(Enemy enemy, GameRun run) {
        enemy.state = State.HIDDEN;
        enemy.stateTime = 2.4;
        enemy.telegraph = null;
        anchors(enemy, run, true);
        if (enemy.phase == 2)
            run.emit(new GameEvent(GameEvent.Type.MACHINE, enemy.x, enemy.y, 0, "ORDER"));
    }

    @Override
    void hidden(Enemy enemy, GameRun run, double seconds) {
        enemy.stateTime -= seconds;
        if (enemy.stateTime > 0) return;
        double width = run.layout().width();
        teleport(enemy, run, run.player.x < width / 2 ? width - 260 : 260);
        Steering.face(enemy, run);
        enemy.state = State.APPROACH;
        enemy.actionCooldown = .4;
    }

    // --- Muster --------------------------------------------------------------------------------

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
        var cycle = CYCLES[enemy.phase];
        enemy.pattern = cycle[enemy.attacks % cycle.length];
    }

    @Override
    void beforeBegin(Enemy enemy, GameRun run) {}

    @Override
    double beforeStrike(Enemy enemy, GameRun run, double seconds) {
        return enemy.clock;
    }

    @Override
    double cooldownSeconds(Enemy enemy) {
        return .25;
    }

    static Lance steelLance(
            GameRun run,
            double x,
            double y,
            double angle,
            double speed,
            double damage,
            double warning) {
        return new Lance(
                x, y, angle, speed, damage * run.enemyDamage(), warning, Lance.Style.STEEL, 0);
    }

    /** Leitet weiter an {@link CaptainRhythm#fire(Enemy, GameRun)}. */
    static void rhythm(Enemy enemy, GameRun run) {
        CaptainRhythm.fire(enemy, run);
    }

    /** Leitet weiter an {@link CaptainAnchors#drop(Enemy, GameRun, boolean)}. */
    static void anchors(Enemy enemy, GameRun run, boolean transition) {
        CaptainAnchors.drop(enemy, run, transition);
    }

    /** Sonarringe: Geschossringe mit einer Lücke, unterschiedlich schnell. */
    static void rings(Enemy enemy, GameRun run) {
        int count = enemy.phase >= 2 ? 18 : 14;
        int rings = enemy.phase >= 2 ? 3 : 2;
        double y = enemy.y - enemy.height * .55;
        for (int ring = 0; ring < rings; ring++) {
            int gap = run.rng.nextInt(count);
            for (int i = 0; i < count; i++) {
                int distance = Math.floorMod(i - gap, count);
                if (distance <= 1 || distance == count - 1) continue;
                double angle = (i + ring * .5) / count * Math.PI * 2;
                double speed = 210 + ring * 80;
                run.shoot(
                        Projectile.Kind.BOLT,
                        false,
                        enemy.x,
                        y,
                        Math.cos(angle) * speed,
                        Math.sin(angle) * speed,
                        9 * run.enemyDamage(),
                        9,
                        4.5);
            }
        }
        run.emit(GameEvent.at(GameEvent.Type.SHOT, enemy.x, y));
    }

    /** Übergang: Ausholzeit für Muster ohne eigene Klasse. */
    static double legacyWindupTime(Enemy enemy) {
        return switch (enemy.pattern) {
            case RINGS -> .7;
            default -> 1.0;
        };
    }

    /** Übergang: Vorwarnung für Muster ohne eigene Klasse. */
    static Telegraph legacyTelegraph(Enemy enemy, GameRun run) {
        return switch (enemy.pattern) {
            case RINGS ->
                    new Telegraph(
                            Telegraph.Shape.CIRCLE, enemy.x, enemy.y - enemy.height * .55, 90, 0);
            default -> null;
        };
    }

    /** Übergang: Angriffsdauer für Muster ohne eigene Klasse. */
    static double legacyStrikeTime(Enemy enemy) {
        return switch (enemy.pattern) {
            case RINGS -> 1.0;
            default -> .2;
        };
    }

    /** Übergang: Angriffsbeginn für Muster ohne eigene Klasse. */
    static void legacyStrikeStart(Enemy enemy, GameRun run) {
        switch (enemy.pattern) {
            case RINGS -> rings(enemy, run);
            default -> {}
        }
    }

    /** Übergang: Erholungszeit für Muster ohne eigene Klasse. */
    static double legacyRecoverTime(Enemy enemy) {
        // Die Pausen sind die Fenster für Schaden; nach schweren Mustern dauern sie länger.
        return switch (enemy.pattern) {
            case RINGS -> 2.0;
            default -> .9;
        };
    }
}
