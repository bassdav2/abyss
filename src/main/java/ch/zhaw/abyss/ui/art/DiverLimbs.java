package ch.zhaw.abyss.ui.art;

/**
 * Gliedmassen der Taucherfigur: Beine mit Stiefel und Arme mit Manschette aus je zwei Segmenten,
 * dazu die Handschuhe.
 *
 * <p>Zeichnungsdaten: Raster 48 x 48 Pixel, Ursprung oben links.
 *
 * <p>Zustandslos.
 *
 * <p>Muster: Pure Fabrication (aus {@link DiverFigure} gelöst), Mitspieler {@link Kinematics}.
 */
final class DiverLimbs {
    /** Länge von Ober- und Unterschenkel in Pixeln. */
    private static final double LEG_SEGMENT_PX = 6.6;

    /** Beugerichtung des Knies: nach vorn. */
    private static final int KNEE_BEND = 1;

    /** Länge von Ober- und Unterarm in Pixeln. */
    private static final double ARM_SEGMENT_PX = 5.2;

    /** Beugerichtung des Ellbogens: nach hinten. */
    private static final int ELBOW_BEND = -1;

    /** Helligkeit des Glanzpunkts auf dem Stiefel, Faktor auf die Stiefelfarbe. */
    private static final double BOOT_GLINT_SHADE_FACTOR = 1.6;

    /** Leinwand des Einzelbilds, geteilt mit {@link DiverFigure}. */
    private final Painter p;

    /** Schwere Statur: Arme eine Pixelbreite dicker. */
    private final boolean heavy;

    /**
     * Legt den Maler der Gliedmassen für ein Einzelbild an.
     *
     * @param p Leinwand des Einzelbilds
     * @param heavy schwere Statur des Kolosses
     */
    DiverLimbs(Painter p, boolean heavy) {
        this.p = p;
        this.heavy = heavy;
    }

    /**
     * Malt ein Bein von der Hüfte zum Fuss mit gebeugtem Knie und Taucherstiefel.
     *
     * @param limb Hüfte bis Sohlenmitte in Pixeln
     * @param width Breite des Oberschenkels in Pixeln; der Unterschenkel ist ein Pixel schmaler
     * @param color Anzugfarbe (ARGB)
     * @param boot Stiefelfarbe (ARGB)
     * @param trimColor Farbe der Messingkappe (ARGB)
     */
    void leg(Limb limb, int width, int color, int boot, int trimColor) {
        double hipX = limb.rootX(), hipY = limb.rootY(), footX = limb.endX(), footY = limb.endY();
        double ankleX = footX, ankleY = footY - 3;
        double[] knee = new Kinematics(LEG_SEGMENT_PX, KNEE_BEND).joint(hipX, hipY, ankleX, ankleY);
        p.thick(hipX, hipY, knee[0], knee[1], width, color);
        p.thick(knee[0], knee[1], ankleX, ankleY, width - 1, color);
        // Taucherstiefel mit schwerer Sohle und Messingkappe.
        int bx = (int) Math.round(footX - 3), by = (int) Math.round(footY - 4);
        p.rect(bx, by, 6, 3, boot);
        p.rect(bx, by + 3, 7, 1, Pal.STEEL_0);
        p.rect(bx + 5, by + 1, 2, 2, trimColor);
        p.px(bx + 1, by, Pal.shade(boot, BOOT_GLINT_SHADE_FACTOR));
    }

    /**
     * Malt einen Arm von der Schulter zur Hand mit gebeugtem Ellbogen und Manschette.
     *
     * @param limb Schulter bis Hand in Pixeln
     * @param color Anzugfarbe (ARGB)
     * @param cuff Farbe der Manschette am Handgelenk (ARGB)
     */
    void arm(Limb limb, int color, int cuff) {
        double shoulderX = limb.rootX(),
                shoulderY = limb.rootY(),
                handX = limb.endX(),
                handY = limb.endY();
        double[] elbow =
                new Kinematics(ARM_SEGMENT_PX, ELBOW_BEND)
                        .joint(shoulderX, shoulderY, handX, handY);
        p.thick(shoulderX, shoulderY, elbow[0], elbow[1], heavy ? 4 : 3, color);
        p.thick(elbow[0], elbow[1], handX, handY, heavy ? 4 : 3, color);
        p.thick(
                handX - (handX - elbow[0]) * .25,
                handY - (handY - elbow[1]) * .25,
                handX,
                handY,
                3,
                cuff);
    }

    /**
     * Malt den gewöhnlichen Handschuh.
     *
     * @param x Hand, Spalte in Pixeln
     * @param y Hand, Zeile in Pixeln
     */
    void glove(double x, double y) {
        p.ellipse(x, y, 1.8, 1.8, Pal.STEEL_2);
        p.px((int) Math.floor(x) - 1, (int) Math.floor(y) - 1, Pal.STEEL_4);
    }

    /**
     * Malt den Tesla-Handschuh mit leuchtenden Funken; er ersetzt den Waffenstempel.
     *
     * @param x Hand, Spalte in Pixeln
     * @param y Hand, Zeile in Pixeln
     */
    void teslaGlove(double x, double y) {
        p.ellipse(x, y, 2.6, 2.4, Pal.STEEL_3);
        p.rect((int) x - 2, (int) y - 3, 5, 1, Pal.RUST_5);
        p.light((int) x + 2, (int) y - 1, Pal.TEAL_6);
        p.light((int) x + 3, (int) y + 1, Pal.TEAL_5);
        p.light((int) x, (int) y - 4, Pal.TEAL_5);
    }

    /**
     * Endpunkte eines Glieds aus zwei Segmenten.
     *
     * @param rootX Ansatz (Hüfte oder Schulter), Spalte in Pixeln
     * @param rootY Ansatz, Zeile in Pixeln
     * @param endX Ende (Sohle oder Hand), Spalte in Pixeln
     * @param endY Ende, Zeile in Pixeln
     */
    record Limb(double rootX, double rootY, double endX, double endY) {}
}
