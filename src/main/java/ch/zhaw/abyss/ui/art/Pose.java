package ch.zhaw.abyss.ui.art;

/**
 * Eine Pose der Taucherfigur: Neigung, Wippen und die Lage von Füssen und Händen in einem
 * Einzelbild; Knie und Ellbogen folgen daraus per Zweigelenk-Kinematik.
 *
 * <p>Koordinaten im Raster 48 x 48 Pixel, Ursprung oben links.
 *
 * @param lean Neigung nach vorn, Versatz der Hüfte in Pixeln (negativ nach hinten)
 * @param bob Absenkung der Hüfte in Pixeln (negativ angehoben)
 * @param frontFootX vorderer Fuss, Spalte in Pixeln
 * @param frontFootY vorderer Fuss, Zeile der Sohle in Pixeln
 * @param backFootX hinterer Fuss, Spalte in Pixeln
 * @param backFootY hinterer Fuss, Zeile der Sohle in Pixeln
 * @param frontHandX vordere Hand, Spalte in Pixeln
 * @param frontHandY vordere Hand, Zeile in Pixeln
 * @param backHandX hintere Hand, Spalte in Pixeln
 * @param backHandY hintere Hand, Zeile in Pixeln
 * @param weaponAngle Drehung der Waffe in Grad, im Uhrzeigersinn
 * @param tilt Vorlage des Oberkörpers als Faktor; verschiebt Schultern, Flaschen und Helm
 */
record Pose(
        double lean,
        int bob,
        double frontFootX,
        double frontFootY,
        double backFootX,
        double backFootY,
        double frontHandX,
        double frontHandY,
        double backHandX,
        double backHandY,
        double weaponAngle,
        double tilt) {}
