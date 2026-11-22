package ch.zhaw.abyss.domain;

/**
 * Schutz der Figur: Unverwundbarkeit, Energieschild mit Ladesperre, Barriere.
 *
 * <p>Muster: Information Expert (Schutz der Figur), Mitspieler {@link Player}, {@link PlayerHurt}.
 */
public final class Protection {
    /** Unverwundbarkeit der Figur nach dem Betreten eines Raums in Sekunden. */
    private static final int ENTRY_INVULNERABLE_SECONDS = 1;

    /** Restliche Unverwundbarkeit in Sekunden. */
    double invulnerableTime;

    /** Energieschild aus Schildzellen, 0 bis {@code stats.maxShield()}. */
    double shield;

    /** Sperre der Schildladung nach einem Treffer in Sekunden. */
    double shieldRegenDelay;

    /** Verbleibende Ladungen des Barrierenfelds im Raum. */
    int barrierCharges;

    /**
     * Setzt die Unverwundbarkeit nach dem Betreten eines Raums. Bitgenau (V30): setzt den Wert,
     * verlängert ihn nicht.
     */
    void enterRoom() {
        invulnerableTime = ENTRY_INVULNERABLE_SECONDS;
    }

    /** Liefert den aktuellen Energieschild, 0 bis zum Höchstwert der Kampfwerte. */
    public double shield() {
        return shield;
    }

    /**
     * Liefert die restliche Unverwundbarkeit nach Treffer, Ausweichen oder Raumeintritt in
     * Sekunden.
     */
    public double invulnerableTime() {
        return invulnerableTime;
    }
}
