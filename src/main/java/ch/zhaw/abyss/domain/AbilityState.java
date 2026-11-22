package ch.zhaw.abyss.domain;

/**
 * Fähigkeit der Figur: Abklingzeit, laufende Wirkungen von Druckschild, Überlastung und Drohne,
 * Sperren von Todesblick und Bollwerk, Blutrausch.
 *
 * <p>Oberfläche und Tests sehen nur die öffentlichen Abfragen. Die Felder sind paketintern: Die
 * Wirkungen der Fähigkeiten ({@link AbilityEffect}) und die Reaktionen der Upgrades setzen sie;
 * {@link PlayerMotor}, {@link DroneCompanion} und {@link Bloodrush} lassen sie ablaufen. Bitgenau:
 * Jeder Zeitgeber läuft bei dem Mitarbeiter ab, der ihn führt; das Teil schreibt sie nicht
 * gemeinsam fort. Der Raumeintritt setzt nur Abklingzeit, Druckschild, Überlastung und
 * Drohneneinsatz zurück; Sperren, Schusstakt der Drohne und Blutrausch behalten ihren Stand.
 *
 * <p>Zustandsteil von {@link Player} ohne eigene Regeln: hält die Werte und setzt sie beim
 * Raumeintritt zurück; gesetzt und abgezählt werden sie bei den genannten Nutzern.
 */
public final class AbilityState {
    /** Restliche Abklingzeit der Fähigkeit in Sekunden, ab 0; bei 0 ist sie bereit. */
    double abilityCooldown;

    /**
     * Restdauer des Druckschilds (Fähigkeit) in Sekunden; nicht der Energieschild {@link
     * Protection#shield}.
     */
    double shieldTime;

    /** Restdauer der Überlastung in Sekunden, ab 0. */
    double overdriveTime;

    /** Restliche Einsatzzeit der Begleitdrohne in Sekunden, ab 0. */
    double droneTime;

    /** Sekunden bis zum nächsten Schuss der Begleitdrohne; {@link DroneCompanion} zählt sie ab. */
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
