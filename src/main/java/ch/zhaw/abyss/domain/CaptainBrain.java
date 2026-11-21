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

    /** Rotation der Muster je Phase; sie ist in jedem Durchlauf dieselbe. */
    private static final AttackRotation ROTATION =
            AttackRotation.of(
                    new int[][] {
                        {HARPOON, RHYTHM, CHARGE, TORPEDO, BEAMS, WAVE},
                        {CROSSFIRE, ANCHORS, BLINK, TORPEDO, RINGS, RHYTHM, DRONES, HARPOON},
                        {
                            BARRAGE, BEAMS, ANCHORS, BLINK, RHYTHM, BOARDING, RINGS, TORPEDO,
                            CROSSFIRE
                        }
                    });

    /** Höhe der tiefen und der hohen Lanzen. */
    static final double LOW = GameRun.FLOOR - 32, HIGH = GameRun.FLOOR - 150;

    /** Deckung als Anteil der Lebenspunkte: Stoss beim Öffnen, Füllrate, Obergrenze. */
    static final double OPEN_BURST = .03, STUN_BURST = .05, OPEN_RATE = .018, OPEN_CAP = .06;

    static final double CLOSED_RATE = .004, CLOSED_CAP = .012;

    /**
     * Flugrichtung einer Lanze nach rechts in Radiant ({@value}); nach links ist es π, senkrecht
     * nach unten π/2.
     */
    static final int LANCE_RIGHTWARD_RADIANS = 0;

    /** Farbton der Stahllanzen und ihrer Geschosse ({@value}). */
    private static final int STEEL_LANCE_HUE = 0;

    /** Abstand zur Figur in Welteinheiten, unter dem der Lotse zurückweicht ({@value}). */
    private static final int KEEP_DISTANCE_MIN = 300;

    /** Abstand zur Figur in Welteinheiten, über dem der Lotse heranläuft ({@value}). */
    private static final int KEEP_DISTANCE_MAX = 430;

    /** Abstand zur Figur in Welteinheiten, unter dem der Lotse wegblinzelt ({@value}). */
    private static final int BLINK_TRIGGER_DISTANCE = 150;

    /** Dauer des Verschwindens beim Phasenwechsel in Sekunden ({@value}). */
    private static final double HIDDEN_SECONDS = 2.4;

    /** Abklingzeit in Sekunden nach der Rückkehr, bevor der Lotse wieder ausholt ({@value}). */
    private static final double RETURN_COOLDOWN_SECONDS = .4;

    /** Abklingzeit bis zum nächsten Ausholen in Sekunden, für alle Muster gleich ({@value}). */
    private static final double COOLDOWN_SECONDS = .25;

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
        new CaptainRings()
    };

    @Override
    void tick(Enemy enemy, GameRun run, double seconds) {
        CaptainTeleport.coolDown(enemy, seconds);
        CaptainGuard.refill(enemy, run, seconds);
    }

    @Override
    void spawned(Enemy enemy, GameRun run) {
        CaptainGuard.fillToClosedCap(enemy);
    }

    @Override
    void approach(Enemy enemy, GameRun run, double seconds) {
        Steering.keepDistance(enemy, run, KEEP_DISTANCE_MIN, KEEP_DISTANCE_MAX);
        // Nahkämpfern blinzelt er davon: Schaden gibt es in seinen Pausen, nicht im Gedränge.
        if (enemy.blinkCooldown <= 0 && Math.abs(Steering.dx(enemy, run)) < BLINK_TRIGGER_DISTANCE)
            CaptainTeleport.blinkAway(enemy, run);
    }

    @Override
    void phaseChanged(Enemy enemy, GameRun run) {
        enemy.state = State.HIDDEN;
        enemy.stateTime = HIDDEN_SECONDS;
        enemy.telegraph = null;
        anchors(enemy, run, true);
        if (enemy.phase == FINAL_PHASE)
            run.emit(new GameEvent(GameEvent.Type.MACHINE, enemy.x, enemy.y, 0, "ORDER"));
    }

    @Override
    void hidden(Enemy enemy, GameRun run, double seconds) {
        enemy.stateTime -= seconds;
        if (enemy.stateTime > 0) return;
        CaptainTeleport.reappear(enemy, run);
        enemy.state = State.APPROACH;
        enemy.actionCooldown = RETURN_COOLDOWN_SECONDS;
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
    void beforeBegin(Enemy enemy, GameRun run) {}

    @Override
    double beforeStrike(Enemy enemy, GameRun run, double seconds) {
        return enemy.clock;
    }

    @Override
    double cooldownSeconds(Enemy enemy) {
        return COOLDOWN_SECONDS;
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
                x,
                y,
                angle,
                speed,
                damage * run.enemyDamage(),
                warning,
                Lance.Style.STEEL,
                STEEL_LANCE_HUE);
    }

    /** Leitet weiter an {@link CaptainRhythm#fire(Enemy, GameRun)}. */
    static void rhythm(Enemy enemy, GameRun run) {
        CaptainRhythm.fire(enemy, run);
    }

    /** Leitet weiter an {@link CaptainAnchors#drop(Enemy, GameRun, boolean)}. */
    static void anchors(Enemy enemy, GameRun run, boolean transition) {
        CaptainAnchors.drop(enemy, run, transition);
    }
}
