package ch.zhaw.abyss.domain;

/**
 * Einseitig begehbarer Laufsteg. Figuren landen von oben darauf; von unten springen sie hindurch
 * und mit "Abtauchen" (unten + Sprung) lassen sie sich fallen.
 *
 * @param x linke Kante in Welteinheiten
 * @param y Oberkante (Fusshöhe einer darauf stehenden Figur)
 * @param width Breite in Welteinheiten
 */
public record Platform(double x, double y, double width) {
    /**
     * Prüft die Geometrie, damit keine unerreichbaren oder negativen Stege entstehen.
     *
     * @throws IllegalArgumentException wenn x oder y nicht endlich ist, die Breite nicht über 0
     *     liegt oder y nicht über 0 liegt
     */
    public Platform {
        if (!Double.isFinite(x) || !Double.isFinite(y) || width <= 0 || y <= 0)
            throw new IllegalArgumentException("Ungültige Plattform");
    }

    /**
     * Prüft, ob eine horizontale Position über dem Steg liegt; beide Kanten zählen dazu.
     *
     * @param px horizontale Position in Welteinheiten
     * @return {@code true}, wenn die Position über dem Steg liegt
     */
    public boolean covers(double px) {
        return px >= x && px <= x + width;
    }

    /**
     * Liefert die rechte Kante des Stegs.
     *
     * @return rechte Kante in Welteinheiten
     */
    public double right() {
        return x + width;
    }

    /**
     * Liefert die horizontale Mitte des Stegs.
     *
     * @return Mitte in Welteinheiten
     */
    public double centerX() {
        return x + width / 2;
    }
}
