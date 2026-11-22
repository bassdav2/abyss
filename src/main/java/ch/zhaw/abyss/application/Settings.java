package ch.zhaw.abyss.application;

/**
 * Unveränderliche Benutzereinstellungen für Ton, Darstellung und den Entdeckermodus als Vorgabe.
 *
 * @param masterVolume Gesamtlautstärke 0 bis 1
 * @param musicVolume Musiklautstärke 0 bis 1
 * @param reducedMotion ruhige Darstellung ohne Wackeln und mit weniger Partikeln
 * @param fullscreen Vollbild
 * @param explorer Entdeckermodus als Vorgabe
 * @param screenShake Stärke des Kamerawackelns 0 bis 1
 * @param retroFilter Röhrenbildschirm-Filter mit Scanlines
 * @param damageNumbers Schadenszahlen anzeigen
 */
public record Settings(
        double masterVolume,
        double musicVolume,
        boolean reducedMotion,
        boolean fullscreen,
        boolean explorer,
        double screenShake,
        boolean retroFilter,
        boolean damageNumbers) {
    /** Vorgabe der Gesamtlautstärke, Anteil 0 bis 1 ({@value}). */
    public static final double DEFAULT_MASTER_VOLUME = .65;

    /** Vorgabe der Musiklautstärke, Anteil 0 bis 1 ({@value}). */
    public static final double DEFAULT_MUSIC_VOLUME = .45;

    /** Vorgabe des Kamerawackelns, Anteil 0 bis 1 ({@value}). */
    public static final double DEFAULT_SCREEN_SHAKE = .8;

    /** Vorgabe für neue Profile und für fehlende Werte in der Profildatei. */
    public static final Settings DEFAULT =
            new Settings(
                    DEFAULT_MASTER_VOLUME,
                    DEFAULT_MUSIC_VOLUME,
                    false,
                    false,
                    false,
                    DEFAULT_SCREEN_SHAKE,
                    true,
                    true);

    /**
     * Prüft die Wertebereiche der drei Anteile.
     *
     * @throws IllegalArgumentException wenn eine Lautstärke oder das Wackeln nicht endlich ist oder
     *     ausserhalb von 0 bis 1 liegt
     */
    public Settings {
        if (!Double.isFinite(masterVolume)
                || !Double.isFinite(musicVolume)
                || !Double.isFinite(screenShake)
                || masterVolume < 0
                || masterVolume > 1
                || musicVolume < 0
                || musicVolume > 1
                || screenShake < 0
                || screenShake > 1) throw new IllegalArgumentException("Ungültige Einstellung");
    }

    /**
     * Ändert die Vorgabe für den Entdeckermodus.
     *
     * @param value neue Entdecker-Vorgabe
     * @return Kopie mit geänderter Vorgabe
     */
    public Settings withExplorer(boolean value) {
        return new Settings(
                masterVolume,
                musicVolume,
                reducedMotion,
                fullscreen,
                value,
                screenShake,
                retroFilter,
                damageNumbers);
    }
}
