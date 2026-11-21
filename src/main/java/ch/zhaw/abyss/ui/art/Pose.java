package ch.zhaw.abyss.ui.art;

/**
 * Eine Pose der Taucherfigur: Neigung, Wippen und die Lage von Füssen und Händen in einem
 * Einzelbild; Knie und Ellbogen folgen daraus per Zweigelenk-Kinematik.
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
