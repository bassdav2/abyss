package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.ui.art.RoomArt;

/**
 * Rechnet Welteinheiten der Domäne in Pixel der Pixelwelt um.
 *
 * <p>Muster: Pure Fabrication (trennt die Umrechnung in Pixel von der Domäne, die nur Welteinheiten
 * kennt).
 */
final class WorldUnits {
    /** Pixel je Welteinheit; derselbe Massstab wie das Raumbild ({@link RoomArt#PX}). */
    static final double PIXELS_PER_UNIT = RoomArt.PX;

    private WorldUnits() {}

    /**
     * Rechnet eine Weltposition oder Weltlänge in ganze Pixel um.
     *
     * @param units Position oder Länge in Welteinheiten
     * @return gerundeter Wert in Pixeln der Pixelwelt ({@link Math#round(double)})
     */
    static int toPixels(double units) {
        return (int) Math.round(units * PIXELS_PER_UNIT);
    }
}
