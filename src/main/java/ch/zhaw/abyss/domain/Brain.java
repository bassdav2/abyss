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
    public final void update(Enemy e, GameRun run, double dt) {
        e.actionCooldown = Math.max(0, e.actionCooldown - dt);
        if (!e.flying()) e.vx = 0;
        tick(e, run, dt);
        if (e.hasPhases() && e.state != State.SPAWNING) checkPhase(e, run);
        STATES.get(e.state).update(this, e, run, dt);
    }

    /** Startet das Ausholen mit Zielwahl und Vorwarnung. */
    final void beginWindup(Enemy e, GameRun run) {
        Steering.face(e, run);
        e.targetX = run.player.x;
        e.targetY = run.player.centerY();
        choose(e, run);
        e.state = State.WINDUP;
        e.stateTime = windupTime(e) * (e.affix == Affix.SWIFT ? .7 : 1);
        e.telegraph = telegraph(e, run);
        run.emit(GameEvent.at(GameEvent.Type.TELEGRAPH, e.x, e.y - e.height));
    }

    final void finishStrike(Enemy e, GameRun run) {
        e.state = State.RECOVER;
        e.stateTime = recoverTime(e) * (e.enraged ? .85 : 1);
        e.actionCooldown = cooldown(e) * (e.affix == Affix.SWIFT ? .7 : 1);
        e.attacks++;
        e.telegraph = null;
        strikeEnd(e, run);
    }

    private void checkPhase(Enemy e, GameRun run) {
        int next = e.healthRatio() < 1 / 3.0 ? 2 : e.healthRatio() < 2 / 3.0 ? 1 : 0;
        if (next > e.phase) {
            e.phase = next;
            e.enraged = true;
            run.emit(
                    new GameEvent(
                            GameEvent.Type.BOSS_PHASE, e.x, e.y - e.height, next, e.kind.title()));
            phaseChanged(e, run);
        }
    }

    // --- Einstiegspunkte der Schablone ---------------------------------------------------------

    void idle(Enemy e, GameRun run, double dt) {
        if (e.flying()) {
            e.vx *= .9;
            e.vy *= .9;
        }
    }

    void spawned(Enemy e, GameRun run) {}

    /** Wird jeden Schritt vor der Zustandsmaschine aufgerufen, etwa für Deckung und Zeitgeber. */
    void tick(Enemy e, GameRun run, double dt) {}

    /** Wird beim Wechsel in eine neue Bossphase aufgerufen. */
    void phaseChanged(Enemy e, GameRun run) {}

    abstract void approach(Enemy e, GameRun run, double dt);

    abstract boolean ready(Enemy e, GameRun run);

    void choose(Enemy e, GameRun run) {
        e.pattern = 0;
    }

    abstract double windupTime(Enemy e);

    Telegraph telegraph(Enemy e, GameRun run) {
        return null;
    }

    void windup(Enemy e, GameRun run, double dt) {
        idle(e, run, dt);
    }

    double strikeTime(Enemy e) {
        return .16;
    }

    void strikeStart(Enemy e, GameRun run) {}

    void strike(Enemy e, GameRun run, double dt) {}

    void strikeEnd(Enemy e, GameRun run) {}

    double recoverTime(Enemy e) {
        return .8;
    }

    double cooldown(Enemy e) {
        return .9;
    }

    void recover(Enemy e, GameRun run, double dt) {
        idle(e, run, dt);
    }

    void hidden(Enemy e, GameRun run, double dt) {
        e.state = State.APPROACH;
    }

    // --- Hilfsfunktionen -----------------------------------------------------------------------

    /** Übergang: leitet weiter an {@link Steering#speed(Enemy)}. */
    static double speed(Enemy e) {
        return Steering.speed(e);
    }

    /** Übergang: leitet weiter an {@link Steering#dx(Enemy, GameRun)}. */
    static double dx(Enemy e, GameRun run) {
        return Steering.dx(e, run);
    }

    /** Übergang: leitet weiter an {@link Steering#dy(Enemy, GameRun)}. */
    static double dy(Enemy e, GameRun run) {
        return Steering.dy(e, run);
    }

    /** Übergang: leitet weiter an {@link Steering#face(Enemy, GameRun)}. */
    static void face(Enemy e, GameRun run) {
        Steering.face(e, run);
    }

    /** Übergang: leitet weiter an {@link Steering#close(Enemy, GameRun, double)}. */
    static void close(Enemy e, GameRun run, double distance) {
        Steering.close(e, run, distance);
    }

    /** Übergang: leitet weiter an {@link Steering#followDown(Enemy, GameRun)}. */
    static void followDown(Enemy e, GameRun run) {
        Steering.followDown(e, run);
    }

    /** Übergang: leitet weiter an {@link Steering#keepDistance(Enemy, GameRun, double, double)}. */
    static void keepDistance(Enemy e, GameRun run, double min, double max) {
        Steering.keepDistance(e, run, min, max);
    }

    /** Übergang: leitet weiter an {@link Steering#flyTo(Enemy, double, double, double)}. */
    static void flyTo(Enemy e, double x, double y, double speed) {
        Steering.flyTo(e, x, y, speed);
    }

    /**
     * Prüft einen einmaligen Nahkampftreffer vor dem Gegner.
     *
     * @return {@code true}, wenn getroffen wurde
     */
    static boolean melee(Enemy e, GameRun run, double reach, double height, double damage) {
        if (e.strikeHit) return false;
        double left = e.facing > 0 ? e.x - 30 : e.x - reach;
        var zone = new Bounds(left, e.y - height, reach + 30, height);
        if (!zone.intersects(run.player.bounds())) return false;
        e.strikeHit = true;
        run.combat.hurtPlayer(damage * run.enemyDamage(), e.x, e, true);
        return true;
    }

    /** Prüft einmaligen Schaden bei Körperkontakt. */
    static boolean contact(Enemy e, GameRun run, double damage) {
        if (e.strikeHit || !e.bounds().intersects(run.player.bounds())) return false;
        e.strikeHit = true;
        run.combat.hurtPlayer(damage * run.enemyDamage(), e.x, e, true);
        return true;
    }

    /** Feuert ein gezieltes Energiegeschoss. */
    static void shootAt(
            Enemy e, GameRun run, double offset, double speed, double damage, double x, double y) {
        double originY = e.y - e.height * .55;
        double angle = Math.atan2(y - originY, x - e.x) + offset;
        run.shoot(
                Projectile.Kind.BOLT,
                false,
                e.x + e.facing * 26,
                originY,
                Math.cos(angle) * speed,
                Math.sin(angle) * speed,
                damage * run.enemyDamage(),
                9,
                4);
        run.emit(GameEvent.at(GameEvent.Type.SHOT, e.x, originY));
    }

    /** Übergang: leitet weiter an {@link Steering#atWall(Enemy, GameRun)}. */
    static boolean atWall(Enemy e, GameRun run) {
        return Steering.atWall(e, run);
    }

    /**
     * @return Anzahl lebender Begleiter dieses Gegners
     */
    static long minions(Enemy e, GameRun run) {
        return run.enemies.stream().filter(m -> m.alive() && e.children.contains(m.id)).count();
    }
}
