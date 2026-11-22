package ch.zhaw.abyss.domain;

/**
 * Fähigkeit der Figur: Abklingzeit, laufende Wirkungen von Druckschild, Überlastung und Drohne,
 * Sperren von Todesblick und Bollwerk, Blutrausch.
 *
 * <p>Muster: Information Expert (Fähigkeit der Figur), Mitspieler {@link Player}, {@link Arsenal}.
 */
public final class AbilityState {
    /** Abklingzeit der Fähigkeit in Sekunden. */
    double abilityCooldown;

    /**
     * Restdauer des Druckschilds (Fähigkeit) in Sekunden; nicht der Energieschild {@link
     * Protection#shield}.
     */
    double shieldTime;

    /** Restdauer der Überlastung in Sekunden. */
    double overdriveTime;

    /** Restliche Einsatzzeit der Begleitdrohne in Sekunden. */
    double droneTime;

    /** Sekunden bis zum nächsten Schuss der Begleitdrohne. */
    double droneCooldown;

    /** Sperre des Todesblicks in Sekunden, die {@link PlayerMotor} bis 0 ablaufen lässt. */
    double deathEyeTime;

    /** Sperre des Bollwerks in Sekunden, die {@link PlayerMotor} bis 0 ablaufen lässt. */
    double bastionTime;

    /** Blutrausch ({@link Item#BLOODRUSH}): Abschüsse in Folge, ab 0. */
    int frenzy;

    /** Blutrausch: Sekunden bis zum Abbau einer Stufe; läuft nur im laufenden Kampf ab. */
    double frenzyTime;

    /**
     * Beendet beim Raumeintritt Druckschild, Überlastung und Drohneneinsatz und macht die Fähigkeit
     * sofort wieder bereit.
     */
    void enterRoom() {
        shieldTime = 0;
        overdriveTime = 0;
        droneTime = 0;
        abilityCooldown = 0;
    }

    /** Liefert den Zähler des Blutrauschs: Abschüsse in Folge, ab 0. */
    public int frenzy() {
        return frenzy;
    }

    /** Liefert die restliche Abklingzeit der Fähigkeit in Sekunden. */
    public double abilityCooldown() {
        return abilityCooldown;
    }

    /** Liefert die Restdauer des Druckschilds in Sekunden. */
    public double shieldTime() {
        return shieldTime;
    }

    /** Liefert die Restdauer der Überlastung in Sekunden. */
    public double overdriveTime() {
        return overdriveTime;
    }

    /** Liefert die restliche Einsatzzeit der Begleitdrohne in Sekunden. */
    public double droneTime() {
        return droneTime;
    }
}
