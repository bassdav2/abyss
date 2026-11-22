package ch.zhaw.abyss.domain;

import java.util.HashSet;
import java.util.Set;

/**
 * Bewegungsgedächtnis der Figur: Sprung (Koyotezeit, Sprungpuffer, verbrauchte Luftsprünge),
 * Ausweichen samt Dauer, Abklingzeit, Luftausweichen und Treffern des Klingenrumpfs, Vorwärtsschub,
 * Stampfer und Nachbrenner.
 *
 * <p>Oberfläche und Tests sehen nur die drei öffentlichen Abfragen. Das Sprunggedächtnis ist privat
 * und hat Übergänge als Methoden, die nur {@link PlayerMotor} und {@link PlayerDash} rufen.
 * Ausweichdauer, Abklingzeit, Schub, Stampfer und Nachbrenner sind paketinterne Felder, weil auch
 * Angriff und Schaden sie lesen und setzen. Je Figur ein Exemplar; der Raumeintritt setzt diese
 * fünf Felder zurück, das Sprunggedächtnis nicht.
 *
 * <p>Muster: Information Expert (Bewegungsgedächtnis der Figur), Mitspieler {@link Player}, {@link
 * PlayerMotor}.
 */
public final class MoveState {
    /** Koyotezeit nach dem Verlassen des Bodens in Sekunden, in der ein Bodensprung noch gilt. */
    private static final double COYOTE_SECONDS = .1;

    /** Dauer, die ein gedrückter Sprung gepuffert bleibt, in Sekunden. */
    private static final double JUMP_BUFFER_SECONDS = .13;

    /** Restliche Koyotezeit in Sekunden; 0 heisst, ein Bodensprung gilt nicht mehr. */
    private double coyoteTime;

    /** Restdauer des gepufferten Sprungs in Sekunden; 0 heisst, kein Sprung wartet. */
    private double jumpBuffer;

    /** Seit der letzten Bodenberührung verbrauchte Luftsprünge, ab 0. */
    private int airJumps;

    /** {@code true}, sobald seit der letzten Bodenberührung in der Luft ausgewichen wurde. */
    private boolean airDashUsed;

    /** Kennungen der Gegner, die der Klingenrumpf im laufenden Ausweichen getroffen hat. */
    private final Set<Long> dashHits = new HashSet<>();

    /** Restdauer des Ausweichens in Sekunden, ab 0; über 0 weicht die Figur gerade aus. */
    double dashTime;

    /** Restliche Abklingzeit des Ausweichens in Sekunden, ab 0. */
    double dashCooldown;

    /** Vorwärtsschub in Welteinheiten je Sekunde; klingt in {@link PlayerMotor} ab. */
    double lungeVelocity;

    /** {@code true}, solange ein Stampfer fällt. */
    boolean slamming;

    /** Nachbrenner geladen: Der nächste direkte Treffer nach dem Ausweichen wird verstärkt. */
    boolean afterburner;

    /**
     * Frischt am Boden Koyotezeit, Luftsprünge und Luftausweichen auf; in der Luft läuft die
     * Koyotezeit bis 0 ab.
     *
     * @param grounded {@code true}, wenn die Figur auf Boden oder Steg steht
     * @param dt Schrittweite in Sekunden
     */
    void updateGroundContact(boolean grounded, double dt) {
        if (grounded) {
            coyoteTime = COYOTE_SECONDS;
            airJumps = 0;
            airDashUsed = false;
        } else coyoteTime = Math.max(0, coyoteTime - dt);
    }

    /**
     * Puffert einen gedrückten Sprung für {@value #JUMP_BUFFER_SECONDS} Sekunden; sonst läuft der
     * Puffer bis 0 ab.
     *
     * @param pressed {@code true}, wenn Sprung in diesem Schritt gedrückt ist
     * @param dt Schrittweite in Sekunden
     */
    void updateJumpBuffer(boolean pressed, double dt) {
        jumpBuffer = pressed ? JUMP_BUFFER_SECONDS : Math.max(0, jumpBuffer - dt);
    }

    /**
     * Sagt, ob ein gepufferter Sprung wartet.
     *
     * @return {@code true}, solange der Puffer über 0 liegt
     */
    boolean jumpBuffered() {
        return jumpBuffer > 0;
    }

    /**
     * Sagt, ob ein Bodensprung noch gilt.
     *
     * @return {@code true}, solange die Koyotezeit über 0 liegt
     */
    boolean withinCoyoteTime() {
        return coyoteTime > 0;
    }

    /**
     * Sagt, ob noch ein Luftsprung übrig ist.
     *
     * @param extraJumps erlaubte Luftsprünge aus den Kampfwerten
     * @return {@code true}, solange weniger Luftsprünge verbraucht als erlaubt sind
     */
    boolean airJumpLeft(int extraJumps) {
        return airJumps < extraJumps;
    }

    /** Verwirft den gepufferten Sprung, etwa beim Abtauchen durch einen Steg. */
    void clearJumpBuffer() {
        jumpBuffer = 0;
    }

    /** Verbraucht Koyotezeit und Puffer für einen Sprung vom Boden. */
    void consumeGroundJump() {
        coyoteTime = 0;
        jumpBuffer = 0;
    }

    /** Zählt einen Luftsprung und verbraucht den Puffer. */
    void consumeAirJump() {
        airJumps++;
        jumpBuffer = 0;
    }

    /**
     * Sagt, ob seit der letzten Bodenberührung schon in der Luft ausgewichen wurde.
     *
     * @return {@code true} nach einem Luftausweichen
     */
    boolean airDashUsed() {
        return airDashUsed;
    }

    /** Merkt ein Ausweichen in der Luft bis zur nächsten Bodenberührung. */
    void useAirDash() {
        airDashUsed = true;
    }

    /** Vergisst die Treffer des Klingenrumpfs zu Beginn eines Ausweichens. */
    void clearDashHits() {
        dashHits.clear();
    }

    /**
     * Sagt, ob der Klingenrumpf einen Gegner in diesem Ausweichen schon getroffen hat.
     *
     * @param enemyId Kennung des Gegners
     * @return {@code true}, wenn der Gegner schon getroffen ist
     */
    boolean hitByDash(long enemyId) {
        return dashHits.contains(enemyId);
    }

    /**
     * Merkt einen Gegner als vom Klingenrumpf getroffen; wird vor dem Treffer gerufen.
     *
     * @param enemyId Kennung des Gegners
     */
    void rememberDashHit(long enemyId) {
        dashHits.add(enemyId);
    }

    /**
     * Beendet beim Raumeintritt Stampfer, Ausweichen samt Abklingzeit, Vorwärtsschub und
     * Nachbrenner. Das Sprunggedächtnis (Koyotezeit, Puffer, Luftsprünge, Luftausweichen) und die
     * Treffer des Klingenrumpfs bleiben stehen.
     */
    void enterRoom() {
        slamming = false;
        dashTime = 0;
        dashCooldown = 0;
        lungeVelocity = 0;
        afterburner = false;
    }

    /** Liefert die Restdauer des Ausweichens in Sekunden. */
    public double dashTime() {
        return dashTime;
    }

    /** Liefert die Abklingzeit des Ausweichens in Sekunden. */
    public double dashCooldown() {
        return dashCooldown;
    }

    /** Sagt, ob gerade ein Stampfer fällt. */
    public boolean slamming() {
        return slamming;
    }
}
