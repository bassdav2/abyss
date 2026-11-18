package ch.zhaw.abyss.domain;

import ch.zhaw.abyss.domain.Enemy.State;

import java.util.EnumMap;

/**
 * Gerüst des Kampfzyklus aller Gegner: Annähern, Ausholen mit Vorwarnung, Angriff, Erholung.
 * Unterklassen überschreiben nur die Haken, an denen sich die Arten unterscheiden.
 *
 * <p>Wann ein Haken läuft, legt der Zustand fest ({@link BrainState}); was er tut, die Art.
 * Zustandslos: je Art gibt es ein geteiltes Exemplar, alles Veränderliche liegt am {@link Enemy}.
 * Jeder Haken erhält den gesteuerten Gegner ({@code enemy}), die meisten den laufenden Tauchgang
 * ({@code run}); Haken, die je Schritt laufen, zusätzlich die um Kälte verlangsamte Schrittweite in
 * Sekunden ({@code seconds}).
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

    /**
     * Schablonenmethode. Vorlauf: Abklingzeit senken, Bodengegner anhalten, {@link #tick},
     * Phasenprüfung (nicht im Auftritt). Danach ein Schritt des Zustands, den der Gegner dann hat.
     */
    @Override
    public final void update(Enemy enemy, GameRun run, double seconds) {
        enemy.actionCooldown = Math.max(0, enemy.actionCooldown - seconds);
        if (!enemy.flying()) enemy.vx = 0;
        tick(enemy, run, seconds);
        if (enemy.hasPhases() && enemy.state != State.SPAWNING) checkPhase(enemy, run);
        STATES.get(enemy.state).update(this, enemy, run, seconds);
    }

    /**
     * Startet das Ausholen, in dieser Folge: Blick zur Figur, Ziel merken, {@link #choose},
     * Zustandswechsel, {@link #windupTime}, {@link #telegraph}, Ereignis {@code TELEGRAPH}.
     *
     * @param enemy gesteuerter Gegner
     * @param run laufender Tauchgang
     */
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

    /**
     * Schliesst einen Angriff ab, in dieser Folge: Wechsel in die Erholung, {@link #recoverTime},
     * {@link #cooldown}, Angriffszähler erhöhen, Vorwarnung löschen, {@link #strikeEnd}. Läuft
     * nicht, wenn der Angriff von aussen unterbrochen wurde.
     *
     * @param enemy gesteuerter Gegner
     * @param run laufender Tauchgang
     */
    final void finishStrike(Enemy enemy, GameRun run) {
        enemy.state = State.RECOVER;
        enemy.stateTime = recoverTime(enemy) * (enemy.enraged ? ENRAGED_RECOVER_FACTOR : 1);
        enemy.actionCooldown =
                cooldown(enemy) * (enemy.affix == Affix.SWIFT ? SWIFT_TEMPO_FACTOR : 1);
        enemy.attacks++;
        enemy.telegraph = null;
        strikeEnd(enemy, run);
    }

    /**
     * Hebt die Bossphase an, sobald das Leben unter eine Schwelle fällt, nie zurück. Meldet dann
     * {@code BOSS_PHASE} mit der Phasennummer als Betrag und ruft danach {@link #phaseChanged}.
     */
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

    // --- Haken der Schablone -------------------------------------------------------------------

    /**
     * Haken: Ruheverhalten in Auftritt und Betäubung, als Vorgabe auch beim Ausholen und in der
     * Erholung. Vorgabe: Flieger verlieren je Schritt einen festen Anteil ihres Tempos.
     */
    void idle(Enemy enemy, GameRun run, double seconds) {
        if (enemy.flying()) {
            enemy.vx *= IDLE_DRIFT_FACTOR_PER_STEP;
            enemy.vy *= IDLE_DRIFT_FACTOR_PER_STEP;
        }
    }

    /** Haken: läuft einmal am Ende des Auftritts, nach dem Wechsel ins Annähern. */
    void spawned(Enemy enemy, GameRun run) {}

    /** Haken: läuft jeden Schritt vor Phasenprüfung und Zustand, etwa für Deckung und Zeitgeber. */
    void tick(Enemy enemy, GameRun run, double seconds) {}

    /** Haken: läuft einmal beim Wechsel in eine höhere Bossphase, nach dem Ereignis. */
    void phaseChanged(Enemy enemy, GameRun run) {}

    /** Haken: bewegt den Gegner im Annähern; läuft jeden Schritt vor {@link #ready}. */
    abstract void approach(Enemy enemy, GameRun run, double seconds);

    /**
     * Haken: läuft im Annähern nur, wenn die Abklingzeit abgelaufen ist; darf Nebenwirkungen haben.
     *
     * @return {@code true}, wenn der Gegner jetzt ausholen soll
     */
    abstract boolean ready(Enemy enemy, GameRun run);

    /** Haken: wählt vor dem Wechsel ins Ausholen das Angriffsmuster; Vorgabe ist das einzige. */
    void choose(Enemy enemy, GameRun run) {
        enemy.pattern = DEFAULT_PATTERN;
    }

    /**
     * Haken: läuft nach {@link #choose}, direkt nach dem Wechsel ins Ausholen.
     *
     * @return Ausholzeit in Sekunden, vor dem Faktor für «Flink»
     */
    abstract double windupTime(Enemy enemy);

    /**
     * Haken: läuft nach {@link #windupTime}.
     *
     * @return Vorwarnung des gewählten Angriffs oder {@code null}, wenn die Art keine zeigt
     */
    Telegraph telegraph(Enemy enemy, GameRun run) {
        return null;
    }

    /** Haken: läuft jeden Schritt des Ausholens nach dem Herunterzählen; Vorgabe {@link #idle}. */
    void windup(Enemy enemy, GameRun run, double seconds) {
        idle(enemy, run, seconds);
    }

    /**
     * Haken: läuft beim Wechsel vom Ausholen in den Angriff, vor {@link #strikeStart}.
     *
     * @return Angriffsdauer in Sekunden
     */
    double strikeTime(Enemy enemy) {
        return DEFAULT_STRIKE_SECONDS;
    }

    /** Haken: läuft einmal zu Beginn des Angriffs, nach dem Leeren von Treffermerker und Salve. */
    void strikeStart(Enemy enemy, GameRun run) {}

    /** Haken: läuft jeden Schritt des Angriffs, bevor die Angriffszeit heruntergezählt wird. */
    void strike(Enemy enemy, GameRun run, double seconds) {}

    /** Haken: läuft einmal am Ende eines nicht unterbrochenen Angriffs, als letzter Schritt. */
    void strikeEnd(Enemy enemy, GameRun run) {}

    /**
     * Haken: läuft am Ende des Angriffs, bevor der Angriffszähler steigt.
     *
     * @return Erholungszeit in Sekunden, vor dem Faktor für Bosse nach dem ersten Phasenwechsel
     */
    double recoverTime(Enemy enemy) {
        return DEFAULT_RECOVER_SECONDS;
    }

    /**
     * Haken: läuft am Ende des Angriffs nach {@link #recoverTime}, bevor der Angriffszähler steigt.
     *
     * @return Abklingzeit bis zum nächsten Ausholen in Sekunden, vor dem Faktor für «Flink»
     */
    double cooldown(Enemy enemy) {
        return DEFAULT_COOLDOWN_SECONDS;
    }

    /** Haken: läuft jeden Schritt der Erholung nach dem Herunterzählen; Vorgabe {@link #idle}. */
    void recover(Enemy enemy, GameRun run, double seconds) {
        idle(enemy, run, seconds);
    }

    /**
     * Haken: läuft jeden Schritt, solange der Gegner verborgen ist; die Schablone zählt dort keine
     * Zeit. Vorgabe: sofort zurück ins Annähern.
     */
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
     * Zählt die lebenden Begleiter eines Gegners. Keine Weiterleitung: die Abfrage bleibt hier.
     *
     * @param enemy Gegner, dessen Begleiter gezählt werden
     * @param run laufender Tauchgang
     * @return Anzahl lebender Begleiter dieses Gegners
     */
    static long minions(Enemy enemy, GameRun run) {
        return run.enemies.stream().filter(m -> m.alive() && enemy.children.contains(m.id)).count();
    }
}
