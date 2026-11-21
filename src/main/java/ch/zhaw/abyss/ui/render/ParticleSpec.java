package ch.zhaw.abyss.ui.render;

/**
 * Beschreibung eines Partikelstosses ohne Ursprung: Art, Anzahl, Tempo, Richtung, Streuung und
 * Farbe. {@link Effects#burst} bündelt damit seine schon ausgewerteten Argumente für {@link
 * ParticleSystem}; Aufrufer mit festen Rezepten entpacken eine solche Beschreibung an der
 * Aufrufstelle, die Ratenprüfung bleibt dort.
 *
 * <p>Muster: Pure Fabrication (Parameterobjekt, aus {@link Effects} gelöst).
 *
 * @param kind Partikelart
 * @param count Anzahl vor dem Partikelbudget
 * @param speed Grundtempo in Pixeln pro Sekunde
 * @param angle Hauptrichtung in Radiant
 * @param spread Streuung um die Hauptrichtung in Radiant
 * @param color Farbe ARGB
 */
record ParticleSpec(
        Effects.Kind kind, int count, double speed, double angle, double spread, int color) {}
