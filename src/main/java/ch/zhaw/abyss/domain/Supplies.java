package ch.zhaw.abyss.domain;

/**
 * Vorräte der Figur im Tauchgang: Energie, Schrott, Medkits, Kerne, Notfallkapsel, Tiefenrausch.
 *
 * <p>Muster: Information Expert (Vorräte der Figur), Mitspieler {@link Player}, {@link Build}.
 */
final class Supplies {
    /** Ausstattung derselben Figur; liefert die Höchstwerte im Moment der Verwendung. */
    private final Build build;

    /** Energie für die Fähigkeit, 0 bis {@code stats.maxEnergy()}. */
    double energy;

    /** Schrott des Tauchgangs, 0 bis {@value Player#MAX_SALVAGE}. */
    int salvage;

    /** Mitgeführte Medkits, 0 bis {@code stats.maxRepairKits()}. */
    int repairKits;

    /** In diesem Tauchgang gesammelte Kerne. */
    int cores;

    /** {@code true}, sobald die Notfallkapsel ausgelöst hat. */
    boolean reviveUsed;

    /** Tiefenrausch: gesammelte Stufen; Teil des Spielstands. */
    int rushStacks;

    /**
     * Legt leere Vorräte an; die Startwerte setzt {@link Player} nach der ersten Berechnung der
     * Kampfwerte.
     *
     * @param build Ausstattung derselben Figur
     */
    Supplies(Build build) {
        this.build = build;
    }
}
