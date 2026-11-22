package ch.zhaw.abyss.domain;

/**
 * Schutz der Figur: Unverwundbarkeit, Energieschild mit Ladesperre, Barriere.
 *
 * <p>Oberfläche und Tests sehen nur die öffentlichen Abfragen. Die Felder sind paketintern: {@link
 * PlayerHurt} verbraucht Schild und Barriere und setzt Unverwundbarkeit und Ladesperre, {@link
 * PlayerMotor} lässt die Zeitgeber ablaufen und lädt den Schild.
 *
 * <p>Zustandsteil von {@link Player} ohne eigene Regeln: hält die Werte und setzt die
 * Unverwundbarkeit beim Raumeintritt; Treffer rechnet {@link PlayerHurt}, die Zeitgeber führt
 * {@link PlayerMotor}.
 */
public final class Protection {
    /** Unverwundbarkeit der Figur nach dem Betreten eines Raums in Sekunden: {@value}. */
    private static final int ENTRY_INVULNERABLE_SECONDS = 1;

    /**
     * Restliche Unverwundbarkeit in Sekunden, ab 0; über 0 nimmt {@link PlayerHurt} keinen Treffer
     * an.
     */
    double invulnerableTime;

    /** Energieschild aus Schildzellen in Leben, 0 bis {@link StatSheet#maxShield()}. */
    double shield;

    /** Sperre der Schildladung nach einem Treffer in Sekunden, ab 0. */
    double shieldRegenDelay;

    /** Verbleibende Ladungen des Barrierenfelds im Raum, ab 0; der Raumeintritt füllt sie auf. */
    int barrierCharges;

    /**
     * Setzt die Unverwundbarkeit nach dem Betreten eines Raums. Bitgenau: setzt den Wert,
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
