package ch.zhaw.abyss.domain;

/**
 * Lässt die Gefahren eines Raums je Schritt ablaufen und verletzt die Figur, die in einer aktiven
 * Gefahr steht.
 *
 * <p>Nicht zuständig für das Erzeugen der Gefahren (Raumplan, Wächter, {@link ThreatRules}) und für
 * die Schadensregeln ({@link Combat}).
 *
 * <p>Muster: Pure Fabrication (aus {@link GameRun} gelöst), Mitspieler {@link Hazard}, {@link
 * Combat}. Zustandslos.
 */
final class HazardUpkeep {
    /** Dauer des Brands in Sekunden, den ein Treffer einer Feuergefahr auslöst. */
    private static final int FIRE_BURN_SECONDS = 2;

    /** Schaden je Sekunde des Brands, den ein Treffer einer Feuergefahr auslöst. */
    private static final int FIRE_BURN_DAMAGE_PER_SECOND = 3;

    /** Nur statische Anwendung; keine Exemplare. */
    private HazardUpkeep() {}

    /**
     * Lässt die Gefahren des Raums ablaufen und verletzt die Figur, die in einer aktiven Gefahr
     * steht; ein Treffer einer Feuergefahr setzt sie zusätzlich in Brand. Abgelaufene Gefahren
     * verschwinden. Gerufen von {@link GameRun#update}, nur solange der Raum läuft.
     *
     * <p>Bitgenau (V24): Keine Stelle erzeugt heute eine Feuergefahr; der Zweig bleibt trotzdem.
     *
     * @param run laufender Tauchgang mit Gefahren, Figur und Skalierung des Schadens
     * @param seconds Schrittweite in Sekunden
     */
    static void update(GameRun run, double seconds) {
        for (var hazard : run.hazards) {
            hazard.update(seconds);
            if (hazard.active() && hazard.bounds().intersects(run.player.bounds())) {
                if (run.combat.hurtPlayer(
                                hazard.damage() * run.scaling.enemyDamage(),
                                hazard.x(),
                                null,
                                false)
                        && hazard.kind() == Hazard.Kind.FIRE)
                    run.player.statuses.ignite(FIRE_BURN_SECONDS, FIRE_BURN_DAMAGE_PER_SECOND);
            }
        }
        run.hazards.removeIf(Hazard::expired);
    }
}
