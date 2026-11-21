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

    /** Rhythmus des Taktfeuers: t = tief (springen), h = hoch (unten bleiben). */
    private static final String[] RHYTHMS = {"thththt", "tthththt", "thhttththt"};

    /** Höhe der tiefen und der hohen Lanzen. */
    static final double LOW = GameRun.FLOOR - 32, HIGH = GameRun.FLOOR - 150;

    /** Deckung als Anteil der Lebenspunkte: Stoss beim Öffnen, Füllrate, Obergrenze. */
    static final double OPEN_BURST = .03, STUN_BURST = .05, OPEN_RATE = .018, OPEN_CAP = .06;

    static final double CLOSED_RATE = .004, CLOSED_CAP = .012;

    /** Übergang: steht für jedes Muster, das noch keine eigene Klasse hat. */
    private static final BossAttack LEGACY = new CaptainLegacyAttack();

    /** Angriffsmuster des Lotsen, Index = Mustercode. */
    private static final BossAttack[] ATTACKS = {
        LEGACY, // HARPOON
        LEGACY, // CHARGE
        LEGACY, // WAVE
        LEGACY, // DRONES
        LEGACY, // BARRAGE
        LEGACY, // TORPEDO
        LEGACY, // CROSSFIRE
        LEGACY, // BOARDING
        LEGACY, // RHYTHM
        LEGACY, // ANCHORS
        LEGACY, // BEAMS
        LEGACY, // BLINK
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

    private static void teleport(Enemy enemy, GameRun run, double x) {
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

    /** Übergang: Wirkung der Wahl für Muster ohne eigene Klasse. */
    static void legacyChosen(Enemy enemy, GameRun run) {
        switch (enemy.pattern) {
            case BARRAGE -> barrage(enemy, run);
            case CROSSFIRE -> crossfire(run);
            case BLINK -> {
                // Erscheint hinter der Figur, mit Blick auf sie.
                double behind = run.player.x - run.player.facing * 130;
                double width = run.layout().width();
                if (behind < 140 || behind > width - 140)
                    behind = run.player.x + run.player.facing * 130;
                teleport(enemy, run, GameRun.clamp(behind, 140, width - 140));
                Steering.face(enemy, run);
            }
            default -> {}
        }
    }

    /**
     * Sperrfeuer: In der letzten Phase zwei versetzte Reihen im Schachbrettmuster. Wer nach der
     * ersten Reihe in deren Einschlagstellen wechselt, steht sicher.
     */
    private static void barrage(Enemy enemy, GameRun run) {
        double width = run.layout().width();
        if (enemy.phase < 2) {
            for (int k = -2; k <= 2; k++) {
                double x = GameRun.clamp(run.player.x + k * 190, 90, width - 90);
                run.addHazard(
                        new Hazard(x, 110, Hazard.Kind.BARRAGE, -1.05 - Math.abs(k) * .08, 1.6));
            }
            return;
        }
        double offset = run.rng.nextInt(2) * 160;
        for (int round = 0; round < 2; round++)
            for (double x = 100 + offset + round * 160; x < width - 60; x += 320)
                run.addHazard(
                        new Hazard(x, 140, Hazard.Kind.BARRAGE, -1.05 - round * .85, 1.6 + round));
    }

    /**
     * Kreuzfeuer: Harpunengeschütze an beiden Wänden zielen zuerst auf Kopfhöhe der Figur, dann in
     * Sprunghöhe. Erst ducken bleiben, dann springen.
     */
    private static void crossfire(GameRun run) {
        double width = run.layout().width();
        double low = Math.min(GameRun.FLOOR - 60, run.player.centerY());
        double high = GameRun.FLOOR - 210;
        for (int side : new int[] {-1, 1}) {
            double x = side < 0 ? 30 : width - 30;
            double angle = side < 0 ? 0 : Math.PI;
            run.lance(steelLance(run, x, low, angle, 1500, 14, 1.0));
            run.lance(steelLance(run, x, high, angle, 1500, 14, 1.9));
        }
    }

    private static Lance steelLance(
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

    /** Taktfeuer: Lanzen von wechselnden Wänden im Takt, tief zum Springen, hoch zum Bleiben. */
    static void rhythm(Enemy enemy, GameRun run) {
        double width = run.layout().width();
        String beats = RHYTHMS[Math.min(enemy.phase, RHYTHMS.length - 1)];
        double spacing = rhythmSpacing(enemy);
        for (int i = 0; i < beats.length(); i++) {
            boolean left = i % 2 == 0;
            double y = beats.charAt(i) == 't' ? LOW : HIGH;
            run.lance(
                    steelLance(
                            run,
                            left ? 30 : width - 30,
                            y,
                            left ? 0 : Math.PI,
                            1350,
                            11,
                            .9 + i * spacing));
        }
    }

    private static double rhythmSpacing(Enemy enemy) {
        return .62 - .06 * enemy.phase;
    }

    /**
     * Ankerkette: Lanzen fallen als Welle von der Decke. Zwischen zwei Säulen bleibt eine Lücke,
     * alternativ trägt das Ausweichen hindurch. In der letzten Phase kommen zwei Wellen von beiden
     * Seiten.
     */
    static void anchors(Enemy enemy, GameRun run, boolean transition) {
        double width = run.layout().width();
        boolean fromLeft = enemy.x < width / 2;
        int columns = (int) ((width - 180) / 120) + 1;
        for (int k = 0; k < columns; k++) {
            double x = fromLeft ? 90 + k * 120 : width - 90 - k * 120;
            run.lance(steelLance(run, x, 70, Math.PI / 2, 1400, 13, 1.0 + k * .07));
        }
        if (enemy.phase >= 2 && !transition)
            for (int k = 0; k < columns; k++) {
                double x = fromLeft ? width - 150 - k * 120 : 150 + k * 120;
                run.lance(steelLance(run, x, 70, Math.PI / 2, 1400, 13, 1.6 + k * .07));
            }
    }

    private static double anchorTime(Enemy enemy, GameRun run) {
        int columns = (int) ((run.layout().width() - 180) / 120) + 1;
        return 1.2 + columns * .07 + (enemy.phase >= 2 ? .6 : 0);
    }

    /** Zielstrahlen: Harpunen von der Decke auf die Stelle, an der die Figur gerade steht. */
    static void beams(Enemy enemy, GameRun run) {
        double width = run.layout().width();
        int count = enemy.phase >= 2 ? 5 : 3;
        double tx = run.player.x, ty = run.player.centerY();
        for (int i = 0; i < count; i++) {
            double ox = GameRun.clamp(tx + (i - (count - 1) / 2.0) * 330, 60, width - 60);
            double oy = 90 + (i % 2) * 40;
            double angle = Math.atan2(ty - oy, tx - ox);
            run.lance(steelLance(run, ox, oy, angle, 1800, 13, 1.0 + i * .22));
        }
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
            case HARPOON -> enemy.enraged ? .6 : .75;
            case CHARGE -> .9;
            case WAVE -> .8;
            case DRONES, BOARDING -> .7;
            case TORPEDO -> .8;
            case CROSSFIRE, RINGS -> .7;
            case RHYTHM, ANCHORS -> .6;
            case BEAMS -> .5;
            case BLINK -> .6 - .06 * enemy.phase;
            default -> 1.0;
        };
    }

    /** Übergang: Vorwarnung für Muster ohne eigene Klasse. */
    static Telegraph legacyTelegraph(Enemy enemy, GameRun run) {
        double width = run.layout().width();
        return switch (enemy.pattern) {
            case HARPOON, TORPEDO ->
                    new Telegraph(
                            Telegraph.Shape.AIM,
                            enemy.x,
                            enemy.y - enemy.height * .6,
                            enemy.targetX,
                            enemy.targetY);
            case CHARGE ->
                    new Telegraph(
                            Telegraph.Shape.FLOOR,
                            enemy.x,
                            enemy.y,
                            enemy.facing > 0 ? width - 50 : 50,
                            enemy.y);
            case WAVE -> new Telegraph(Telegraph.Shape.FLOOR, 60, GameRun.FLOOR, width - 60, 0);
            case BLINK ->
                    new Telegraph(
                            Telegraph.Shape.CIRCLE, enemy.x, enemy.y - enemy.height * .5, 175, 0);
            case RINGS ->
                    new Telegraph(
                            Telegraph.Shape.CIRCLE, enemy.x, enemy.y - enemy.height * .55, 90, 0);
            default -> null;
        };
    }

    /** Übergang: Angriffsdauer für Muster ohne eigene Klasse. */
    static double legacyStrikeTime(Enemy enemy) {
        return switch (enemy.pattern) {
            case CHARGE -> 3;
            case RHYTHM -> .9 + RHYTHMS[Math.min(enemy.phase, 2)].length() * rhythmSpacing(enemy);
            case BEAMS -> enemy.phase >= 2 ? 2.1 : 1.6;
            case RINGS -> 1.0;
            default -> .2;
        };
    }

    /** Übergang: Angriffsbeginn für Muster ohne eigene Klasse. */
    static void legacyStrikeStart(Enemy enemy, GameRun run) {
        switch (enemy.pattern) {
            case HARPOON -> {
                double y = enemy.y - enemy.height * .6;
                double angle = Math.atan2(enemy.targetY - y, enemy.targetX - enemy.x);
                int shots = 1 + 2 * enemy.phase;
                for (int i = 0; i < shots; i++)
                    run.shoot(
                            Projectile.Kind.ENEMY_HARPOON,
                            false,
                            enemy.x + enemy.facing * 40,
                            y,
                            Math.cos(angle + (i - (shots - 1) / 2.0) * .18) * 1150,
                            Math.sin(angle + (i - (shots - 1) / 2.0) * .18) * 1150,
                            16 * run.enemyDamage(),
                            12,
                            3);
                run.emit(GameEvent.at(GameEvent.Type.HARPOON, enemy.x, y));
            }
            case WAVE -> {
                run.shockwaves(enemy.x, 17 * run.enemyDamage(), 500);
                run.emit(new GameEvent(GameEvent.Type.SLAM, enemy.x, enemy.y, 140, ""));
            }
            case DRONES -> {
                if (Brain.minions(enemy, run) < 3) {
                    run.summon(EnemyKind.DRONE, enemy.x - 200, GameRun.FLOOR - 220, enemy);
                    run.summon(EnemyKind.DRONE, enemy.x + 200, GameRun.FLOOR - 220, enemy);
                }
            }
            case BOARDING -> {
                if (Brain.minions(enemy, run) < 3) {
                    run.summon(EnemyKind.ENFORCER, 140, GameRun.FLOOR, enemy);
                    run.summon(
                            EnemyKind.ENFORCER, run.layout().width() - 140, GameRun.FLOOR, enemy);
                    run.emit(
                            new GameEvent(GameEvent.Type.MACHINE, enemy.x, enemy.y, 0, "BOARDING"));
                }
            }
            case TORPEDO -> torpedoes(enemy, run);
            case RHYTHM -> rhythm(enemy, run);
            case ANCHORS -> {
                anchors(enemy, run, false);
                enemy.stateTime = anchorTime(enemy, run);
            }
            case BEAMS -> beams(enemy, run);
            case RINGS -> rings(enemy, run);
            case BLINK -> {
                Strikes.melee(enemy, run, 190, 170, 22);
                run.emit(new GameEvent(GameEvent.Type.SLAM, enemy.x, enemy.y, 90, ""));
            }
            default -> {}
        }
    }

    /** Torpedofächer: langsame, zielsuchende Torpedos, die auch den Lotsen selbst treffen. */
    private static void torpedoes(Enemy enemy, GameRun run) {
        int count = 2 + enemy.phase;
        double y = enemy.y - enemy.height * .6;
        for (int i = 0; i < count; i++) {
            double angle = -Math.PI / 2 + (i - (count - 1) / 2.0) * .55;
            var torpedo =
                    run.shoot(
                            Projectile.Kind.TORPEDO,
                            false,
                            enemy.x,
                            y,
                            Math.cos(angle) * 300 + enemy.facing * 80,
                            Math.sin(angle) * 300,
                            15 * run.enemyDamage(),
                            16,
                            7);
            torpedo.homing = true;
            torpedo.steerStart = .35;
            torpedo.explosionRadius = 110;
            torpedo.wreck = true;
            torpedo.owner = enemy.id;
        }
        run.emit(GameEvent.at(GameEvent.Type.TORPEDO, enemy.x, y));
    }

    /** Übergang: Angriffsschritt für Muster ohne eigene Klasse. */
    static void legacyStrike(Enemy enemy, GameRun run, double seconds) {
        if (enemy.pattern != CHARGE) return;
        enemy.vx = enemy.facing * 740;
        Strikes.melee(enemy, run, 90, 150, 20);
        if (Steering.atWall(enemy, run) || (enemy.x - enemy.targetX) * enemy.facing > 350)
            enemy.stateTime = 0;
    }

    /** Übergang: Erholungszeit für Muster ohne eigene Klasse. */
    static double legacyRecoverTime(Enemy enemy) {
        // Die Pausen sind die Fenster für Schaden; nach schweren Mustern dauern sie länger.
        return switch (enemy.pattern) {
            case HARPOON -> .9;
            case CHARGE -> 1.8;
            case WAVE -> 1.4;
            case DRONES, BOARDING -> 1.0;
            case TORPEDO -> 1.6;
            case CROSSFIRE, BARRAGE -> 1.6;
            case RHYTHM -> 2.4;
            case ANCHORS -> 2.2;
            case BEAMS -> 1.8;
            case BLINK -> 1.6;
            case RINGS -> 2.0;
            default -> .9;
        };
    }
}
