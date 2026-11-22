package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.ui.art.Pal;

/**
 * Farbe und Meldung eines Notschalters je Sektion; die Zeilen folgen {@code ConsoleEffect.of} in
 * der Domäne. Es gibt genau diese fünf geteilten Exemplare.
 *
 * <p>Zustandslos.
 *
 * @param color Farbe von Lampe, Licht, Ring und Bildblitz als ARGB
 * @param toast Meldung beim Auslösen; {@code null} ohne Meldung
 */
record ConsoleLook(int color, String toast) {
    /** Sektion 0: Torpedorohr. */
    static final ConsoleLook TORPEDO = new ConsoleLook(Pal.RUST_6, "TORPEDO ABGEFEUERT");

    /** Sektion 1: Dampfventil, ohne Meldung. */
    static final ConsoleLook STEAM = new ConsoleLook(MachineFeedback.STEAM_WHITE, null);

    /** Sektion 2: Kältekammer. */
    static final ConsoleLook COLD = new ConsoleLook(Pal.TEAL_5, "KÄLTEKAMMER GEFLUTET");

    /** Sektion 3: Überlast des Sicherheitsnetzes. */
    static final ConsoleLook OVERLOAD = new ConsoleLook(Pal.RED_4, "SICHERHEITSNETZ ÜBERLASTET");

    /** Jede andere Sektion: rot, ohne Meldung. */
    static final ConsoleLook OTHER = new ConsoleLook(Pal.RED_4, null);

    /**
     * Liefert Farbe und Meldung zur Sektion.
     *
     * @param sector Sektion des Notschalters
     * @return eines der fünf Exemplare; ausserhalb 0 bis 3 {@link #OTHER}
     */
    static ConsoleLook of(int sector) {
        return switch (sector) {
            case 0 -> TORPEDO;
            case 1 -> STEAM;
            case 2 -> COLD;
            case 3 -> OVERLOAD;
            default -> OTHER;
        };
    }
}
