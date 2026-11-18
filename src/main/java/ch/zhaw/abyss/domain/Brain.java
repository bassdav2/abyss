package ch.zhaw.abyss.domain;

import ch.zhaw.abyss.domain.Enemy.State;

import java.util.EnumMap;

/**
 * Schablonenmethode für die gemeinsame Kampf-Zustandsmaschine: Annähern, Ausholen mit Vorwarnung,
 * Angriff, Erholung. Unterklassen überschreiben nur die Stellen, an denen sich Arten unterscheiden.
 *
 * <p>Muster: Schablonenmethode (Gerüst) und State (Kontext), Mitspieler {@link BrainState}.
 */
abstract class Brain implements EnemyBehavior {

    /** Faktor auf Aushol- und Abklingzeit eines Elitegegners «Flink» ({@value}). */
    private static final double SWIFT_TEMPO_FACTOR = .7;

    /** Faktor auf die Erholungszeit eines Bosses ab dem ersten Phasenwechsel ({@value}). */
    private static final double ENRAGED_RECOVER_FACTOR = .85;

    /** Anteil des Lebens, unter dem die mittlere Bossphase beginnt (zwei Drittel). */
    private static final double MIDDLE_PHASE_BELOW_HEALTH_SHARE = 2 / 3.0;

    /** Anteil des Lebens, unter dem die letzte Bossphase beginnt (ein Drittel). */
    private static final double FINAL_PHASE_BELOW_HEALTH_SHARE = 1 / 3.0;

    /** Nummer der ersten Bossphase bei vollem Leben ({@value}). */
    private static final int OPENING_PHASE = 0;

    /** Nummer der mittleren Bossphase ({@value}). */
    private static final int MIDDLE_PHASE = 1;

    /** Nummer der letzten Bossphase ({@value}). */
    private static final int FINAL_PHASE = 2;

    /** Dämpfung des Tempos eines ruhenden Fliegers je Schritt, nicht je Sekunde ({@value}). */
    private static final double IDLE_DRIFT_FACTOR_PER_STEP = .9;

    /** Mustercode für Arten, die nur ein Angriffsmuster kennen ({@value}). */
    private static final int DEFAULT_PATTERN = 0;

    /** Angriffsdauer in Sekunden, wenn die Art keine eigene festlegt ({@value}). */
    private static final double DEFAULT_STRIKE_SECONDS = .16;

    /** Erholungszeit in Sekunden, wenn die Art keine eigene festlegt ({@value}). */
    private static final double DEFAULT_RECOVER_SECONDS = .8;

    /** Abklingzeit in Sekunden, wenn die Art keine eigene festlegt ({@value}). */
    private static final double DEFAULT_COOLDOWN_SECONDS = .9;

    /** Zustandstabelle des Kampfzyklus: je Zustandskennung das eine, geteilte Zustandsobjekt. */
    private static final EnumMap<State, BrainState> STATES = new EnumMap<>(State.class);

    static {
        STATES.put(State.SPAWNING, new SpawningState());
        STATES.put(State.APPROACH, new ApproachState());
        STATES.put(State.WINDUP, new WindupState());
        STATES.put(State.STRIKE, new StrikeState());
        STATES.put(State.RECOVER, new RecoverState());
        STATES.put(State.STUNNED, new StunnedState());
        STATES.put(State.HIDDEN, new HiddenState());
        for (State state : State.values()) {
            if (!STATES.containsKey(state)) {
                throw new IllegalStateException("Kein BrainState für " + state);
            }
        }
    }

    @Override
    public final void update(Enemy enemy, GameRun run, double seconds) {
        enemy.actionCooldown = Math.max(0, enemy.actionCooldown - seconds);
        if (!enemy.flying()) enemy.vx = 0;
        tick(enemy, run, seconds);
        if (enemy.hasPhases() && enemy.state != State.SPAWNING) checkPhase(enemy, run);
        STATES.get(enemy.state).update(this, enemy, run, seconds);
    }

    /** Startet das Ausholen mit Zielwahl und Vorwarnung. */
    final void beginWindup(Enemy enemy, GameRun run) {
        Steering.face(enemy, run);
        enemy.targetX = run.player.x;
        enemy.targetY = run.player.centerY();
        choose(enemy, run);
        enemy.state = State.WINDUP;
        enemy.stateTime = windupTime(enemy) * (enemy.affix == Affix.SWIFT ? SWIFT_TEMPO_FACTOR : 1);
        enemy.telegraph = telegraph(enemy, run);
        run.emit(GameEvent.at(GameEvent.Type.TELEGRAPH, enemy.x, enemy.y - enemy.height));
    }

    final void finishStrike(Enemy enemy, GameRun run) {
        enemy.state = State.RECOVER;
        enemy.stateTime = recoverTime(enemy) * (enemy.enraged ? ENRAGED_RECOVER_FACTOR : 1);
        enemy.actionCooldown =
                cooldown(enemy) * (enemy.affix == Affix.SWIFT ? SWIFT_TEMPO_FACTOR : 1);
        enemy.attacks++;
        enemy.telegraph = null;
        strikeEnd(enemy, run);
    }

    private void checkPhase(Enemy enemy, GameRun run) {
        int phaseByHealth =
                enemy.healthRatio() < FINAL_PHASE_BELOW_HEALTH_SHARE
                        ? FINAL_PHASE
                        : enemy.healthRatio() < MIDDLE_PHASE_BELOW_HEALTH_SHARE
                                ? MIDDLE_PHASE
                                : OPENING_PHASE;
        if (phaseByHealth > enemy.phase) {
            enemy.phase = phaseByHealth;
            enemy.enraged = true;
            run.emit(
                    new GameEvent(
                            GameEvent.Type.BOSS_PHASE,
                            enemy.x,
                            enemy.y - enemy.height,
                            phaseByHealth,
                            enemy.kind.title()));
            phaseChanged(enemy, run);
        }
    }

    // --- Einstiegspunkte der Schablone ---------------------------------------------------------

    void idle(Enemy enemy, GameRun run, double seconds) {
        if (enemy.flying()) {
            enemy.vx *= IDLE_DRIFT_FACTOR_PER_STEP;
            enemy.vy *= IDLE_DRIFT_FACTOR_PER_STEP;
        }
    }

    void spawned(Enemy enemy, GameRun run) {}

    /** Wird jeden Schritt vor der Zustandsmaschine aufgerufen, etwa für Deckung und Zeitgeber. */
    void tick(Enemy enemy, GameRun run, double seconds) {}

    /** Wird beim Wechsel in eine neue Bossphase aufgerufen. */
    void phaseChanged(Enemy enemy, GameRun run) {}

    abstract void approach(Enemy enemy, GameRun run, double seconds);

    abstract boolean ready(Enemy enemy, GameRun run);

    void choose(Enemy enemy, GameRun run) {
        enemy.pattern = DEFAULT_PATTERN;
    }

    abstract double windupTime(Enemy enemy);

    Telegraph telegraph(Enemy enemy, GameRun run) {
        return null;
    }

    void windup(Enemy enemy, GameRun run, double seconds) {
        idle(enemy, run, seconds);
    }

    double strikeTime(Enemy enemy) {
        return DEFAULT_STRIKE_SECONDS;
    }

    void strikeStart(Enemy enemy, GameRun run) {}

    void strike(Enemy enemy, GameRun run, double seconds) {}

    void strikeEnd(Enemy enemy, GameRun run) {}

    double recoverTime(Enemy enemy) {
        return DEFAULT_RECOVER_SECONDS;
    }

    double cooldown(Enemy enemy) {
        return DEFAULT_COOLDOWN_SECONDS;
    }

    void recover(Enemy enemy, GameRun run, double seconds) {
        idle(enemy, run, seconds);
    }

    void hidden(Enemy enemy, GameRun run, double seconds) {
        enemy.state = State.APPROACH;
    }

    // --- Übergang: Weiterleitungen für Unterklassen, die noch die alten Namen rufen ------------

    /** Übergang: leitet weiter an {@link Steering#speed(Enemy)}. */
    static double speed(Enemy enemy) {
        return Steering.speed(enemy);
    }

    /** Übergang: leitet weiter an {@link Steering#dx(Enemy, GameRun)}. */
    static double dx(Enemy enemy, GameRun run) {
        return Steering.dx(enemy, run);
    }

    /** Übergang: leitet weiter an {@link Steering#dy(Enemy, GameRun)}. */
    static double dy(Enemy enemy, GameRun run) {
        return Steering.dy(enemy, run);
    }

    /** Übergang: leitet weiter an {@link Steering#face(Enemy, GameRun)}. */
    static void face(Enemy enemy, GameRun run) {
        Steering.face(enemy, run);
    }

    /** Übergang: leitet weiter an {@link Steering#close(Enemy, GameRun, double)}. */
    static void close(Enemy enemy, GameRun run, double distance) {
        Steering.close(enemy, run, distance);
    }

    /** Übergang: leitet weiter an {@link Steering#followDown(Enemy, GameRun)}. */
    static void followDown(Enemy enemy, GameRun run) {
        Steering.followDown(enemy, run);
    }

    /** Übergang: leitet weiter an {@link Steering#keepDistance(Enemy, GameRun, double, double)}. */
    static void keepDistance(Enemy enemy, GameRun run, double min, double max) {
        Steering.keepDistance(enemy, run, min, max);
    }

    /** Übergang: leitet weiter an {@link Steering#flyTo(Enemy, double, double, double)}. */
    static void flyTo(Enemy enemy, double x, double y, double speed) {
        Steering.flyTo(enemy, x, y, speed);
    }

    /** Übergang: leitet weiter an {@link Strikes#melee(Enemy, GameRun, double, double, double)}. */
    static boolean melee(Enemy enemy, GameRun run, double reach, double height, double damage) {
        return Strikes.melee(enemy, run, reach, height, damage);
    }

    /** Übergang: leitet weiter an {@link Strikes#contact(Enemy, GameRun, double)}. */
    static boolean contact(Enemy enemy, GameRun run, double damage) {
        return Strikes.contact(enemy, run, damage);
    }

    /**
     * Übergang: leitet weiter an {@link Strikes#shootAt(Enemy, GameRun, double, double, double,
     * double, double)}.
     */
    static void shootAt(
            Enemy enemy,
            GameRun run,
            double offset,
            double speed,
            double damage,
            double x,
            double y) {
        Strikes.shootAt(enemy, run, offset, speed, damage, x, y);
    }

    /** Übergang: leitet weiter an {@link Steering#atWall(Enemy, GameRun)}. */
    static boolean atWall(Enemy enemy, GameRun run) {
        return Steering.atWall(enemy, run);
    }

    /**
     * @return Anzahl lebender Begleiter dieses Gegners
     */
    static long minions(Enemy enemy, GameRun run) {
        return run.enemies.stream().filter(m -> m.alive() && enemy.children.contains(m.id)).count();
    }
}
