package ch.zhaw.abyss.domain;

import java.util.EnumMap;

/**
 * Führt die Raumtechnik eines Raums in Listenreihenfolge aus und bedient die Notschalter.
 * Mitarbeiterklasse von {@link GameRun}: Summe des Schubs aus Schlagseite und Anlagen, Schritt
 * jeder Anlage mit Ruhe nach dem Sichern, Suche und Bedienung des Notschalters.
 *
 * <p>Nicht zuständig für die Wirkung einer einzelnen Anlagenart ({@link FixtureMechanism}) und für
 * den Effekt eines Notschalters ({@link ConsoleEffect}).
 *
 * <p>Muster: Strategie (Kontext), Strategien {@link FixtureMechanism} über eine {@link EnumMap} je
 * {@link Fixture.Kind}, Mitspieler {@link ConsoleEffect}. Zustandslos.
 */
final class Machinery {
    /** Waagrechte Reichweite in Welteinheiten, in der die Figur einen Notschalter bedienen kann. */
    static final double CONSOLE_REACH = 70;

    /** Schlagseite, ab der stehende Figuren rutschen, als Betrag der Neigung. */
    private static final double TILT_SLIDE_THRESHOLD = .3;

    /** Schub der Schlagseite je Einheit Neigung in Welteinheiten pro Sekunde. */
    private static final int TILT_PUSH_SPEED = 300;

    /** Mindestruhe ruhender Anlagen nach dem Sichern des Raums in Sekunden. */
    private static final double REST_AFTER_CLEAR_SECONDS = .5;

    /** Zahlwert des Ereignisses {@code "CONSOLE"}, wenn der Schalter eine Kernschmelze stoppt. */
    private static final int REACTOR_VENT_EVENT_AMOUNT = 1;

    /** Wirkung je Anlagenart; der Notschalter bekommt das Null-Objekt. Nie beschrieben. */
    private static final EnumMap<Fixture.Kind, FixtureMechanism> MECHANISMS = mechanisms();

    /** Laufender Tauchgang, dessen Anlagen, Figur und Gegner bearbeitet werden. */
    private final GameRun run;

    /**
     * @param run laufender Tauchgang
     */
    Machinery(GameRun run) {
        this.run = run;
    }

    /**
     * Baut die Zuordnung der Anlagenarten zu ihren Wirkungen; der Notschalter bekommt das
     * Null-Objekt.
     *
     * @return Zuordnung jeder Anlagenart zu ihrer Wirkung
     */
    private static EnumMap<Fixture.Kind, FixtureMechanism> mechanisms() {
        var mechanisms = new EnumMap<Fixture.Kind, FixtureMechanism>(Fixture.Kind.class);
        mechanisms.put(Fixture.Kind.CONVEYOR, new Conveyor());
        mechanisms.put(Fixture.Kind.VENT_PAD, new Vent());
        mechanisms.put(Fixture.Kind.FAN, new Fan());
        mechanisms.put(Fixture.Kind.PRESS, new Press());
        mechanisms.put(Fixture.Kind.LASER, new LaserMechanism());
        mechanisms.put(Fixture.Kind.CONSOLE, FixtureMechanism.NONE);
        return mechanisms;
    }

    /**
     * Horizontaler Schub, den Schlagseite, Band und Wind auf eine Figur ausüben. Summiert in fester
     * Folge: zuerst die Schlagseite, dann jede Anlage in Listenreihenfolge.
     *
     * @param a Figur oder Gegner
     * @return zusätzliche Geschwindigkeit in Welteinheiten pro Sekunde
     */
    double push(Actor a) {
        double push = 0;
        double tilt = run.view().listTilt();
        if (Math.abs(tilt) > TILT_SLIDE_THRESHOLD && !a.flying() && a.grounded)
            push += tilt * TILT_PUSH_SPEED;
        for (var m : run.fixtures) push = MECHANISMS.get(m.kind()).push(m, a, push);
        return push;
    }

    /**
     * Schreitet jede Anlage in Listenreihenfolge fort: zuerst ihr Takt, dann, ausserhalb eines
     * laufenden Kampfs, die Mindestruhe ruhender Arten, zuletzt ihre Wirkung.
     *
     * @param dt Schrittweite in Sekunden
     */
    void update(double dt) {
        boolean running = run.view().phase() == GameRun.Phase.RUNNING;
        for (var m : run.fixtures) {
            m.update(dt);
            var mechanism = MECHANISMS.get(m.kind());
            if (!running && mechanism.restsAfterClear())
                m.disabled = Math.max(m.disabled, REST_AFTER_CLEAR_SECONDS);
            mechanism.update(m, run);
        }
    }

    /**
     * Sucht den ersten Notschalter in Reichweite, solange die Figur am Boden steht. Ob er bereit
     * ist, prüft der Aufrufer ({@link Fixture#active()}).
     *
     * @return erster Notschalter in Reichweite der Figur oder {@code null}
     */
    Fixture console() {
        for (var m : run.fixtures)
            if (m.kind() == Fixture.Kind.CONSOLE
                    && Math.abs(m.x() - run.player.x) <= CONSOLE_REACH
                    && run.player.grounded) return m;
        return null;
    }

    /**
     * Bedient den nahen Notschalter, wenn er bereit ist und der Kampf läuft: setzt die Abklingzeit,
     * stoppt bevorzugt eine Kernschmelze (dann kein Sektionseffekt) und meldet zuletzt {@code
     * "CONSOLE"}, nach einem Sektionseffekt mit der rohen Sektionsnummer.
     *
     * @return {@code true}, wenn ein Effekt ausgelöst wurde
     */
    boolean use() {
        var m = console();
        if (m == null || !m.active() || run.view().phase() != GameRun.Phase.RUNNING) return false;
        m.cooldown = Fixture.CONSOLE_COOLDOWN_SECONDS;
        if (ReactorBrain.vent(run)) {
            run.emit(
                    new GameEvent(
                            GameEvent.Type.MACHINE,
                            m.x(),
                            WorldGeometry.FLOOR,
                            REACTOR_VENT_EVENT_AMOUNT,
                            "CONSOLE"));
            return true;
        }
        ConsoleEffect.of(m.sector()).trigger(m, run);
        run.emit(
                new GameEvent(
                        GameEvent.Type.MACHINE, m.x(), WorldGeometry.FLOOR, m.sector(), "CONSOLE"));
        return true;
    }
}
