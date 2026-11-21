package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.render.WorldUnits.PIXELS_PER_UNIT;

import ch.zhaw.abyss.domain.Hazard;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.art.RoomArt;

import java.util.Random;

/**
 * Lässt die Gefahren des Raums Partikel ausstossen: Dampf, Flammen und Säureblasen. Zieht Zufall
 * aus dem Effektzufall; die Stelle in der Folge der Quellen bestimmt {@link AmbientEmitters}.
 *
 * <p>Muster: Pure Fabrication (aus {@link AmbientEmitters} gelöst).
 */
final class HazardEmitters {
    /**
     * Wahrscheinlichkeit je Bild, dass ein vorwarnender Dampfaustritt überhaupt pufft (0 bis 1).
     */
    private static final double STEAM_WARNING_PUFF_CHANCE = .2;

    /** Dampfstösse je Sekunde eines aktiven Dampfaustritts. */
    private static final int STEAM_ACTIVE_PER_SECOND = 60;

    /** Dampfstösse je Sekunde eines vorwarnenden Dampfaustritts. */
    private static final int STEAM_WARNING_PER_SECOND = 8;

    /** Breite des Bereichs, in dem Dampf austritt, in Pixeln (Grenze des Zufallszugs). */
    private static final int STEAM_RANGE_PX = 30;

    /** Halbe Breite des Dampfbereichs in Pixeln; zentriert den Zufallszug. */
    private static final int STEAM_HALF_RANGE_PX = 15;

    /** Höhe des Dampfaustritts über der Bodenkante in Pixeln. */
    private static final int STEAM_FLOOR_OFFSET_PX = 2;

    /** Grundtempo des Dampfs eines aktiven Austritts in Pixeln je Sekunde. */
    private static final int STEAM_ACTIVE_SPEED = 120;

    /** Grundtempo des Dampfs eines vorwarnenden Austritts in Pixeln je Sekunde. */
    private static final int STEAM_WARNING_SPEED = 30;

    /** Streuung des Dampfs in Bogenmass. */
    private static final double STEAM_SPREAD = .4;

    /** Farbe des Dampfs der Gefahr. */
    private static final int STEAM_COLOR = 0xFFC8D8DC;

    /** Flammen je Sekunde einer Feuergefahr. */
    private static final int FIRE_PER_SECOND = 30;

    /** Kleinste Breite des Flammenbereichs in Pixeln (Grenze des Zufallszugs). */
    private static final int FIRE_MIN_RANGE_PX = 2;

    /** Grundtempo der Flammen einer Feuergefahr in Pixeln je Sekunde. */
    private static final int FIRE_FLAME_SPEED = 40;

    /** Streuung der Flammen einer Feuergefahr in Bogenmass. */
    private static final double FIRE_FLAME_SPREAD = .6;

    /** Blasen je Sekunde einer Säuregefahr. */
    private static final int ACID_PER_SECOND = 10;

    /** Breite des Bereichs, in dem Säure blubbert, in Pixeln (Grenze des Zufallszugs). */
    private static final int ACID_RANGE_PX = 30;

    /** Halbe Breite des Säurebereichs in Pixeln; zentriert den Zufallszug. */
    private static final int ACID_HALF_RANGE_PX = 15;

    /** Grundtempo der Säureblasen in Pixeln je Sekunde. */
    private static final int ACID_BUBBLE_SPEED = 10;

    /** Streuung der Säureblasen in Bogenmass. */
    private static final int ACID_BUBBLE_SPREAD = 1;

    /** Effekte, in die die Partikel gehen. */
    private final Effects fx;

    /**
     * Legt die Quelle der Gefahren an.
     *
     * @param fx Effekte, in die die Partikel gehen
     */
    HazardEmitters(Effects fx) {
        this.fx = fx;
    }

    /**
     * Partikel einer Gefahr: Dampf, Flammen oder Säureblasen. Eine Dampfgefahr in der Warnphase
     * zieht zuerst einen Zug für den Warnstoss (Wahrscheinlichkeit {@value
     * #STEAM_WARNING_PUFF_CHANCE} je Aufruf), eine aktive nicht; danach zieht jede Art einen Zug
     * für die Ratenprüfung, dann die Lage in den Argumenten und die Züge in {@link Effects#burst}.
     *
     * @param h Gefahr
     * @param dt reale Sekunden seit dem letzten Aufruf
     * @param r Effektzufall
     */
    void emitFromHazard(Hazard h, double dt, Random r) {
        double hx = h.x() * PIXELS_PER_UNIT;
        if (h.kind() == Hazard.Kind.STEAM
                && (h.active() || h.warning() && r.nextDouble() < STEAM_WARNING_PUFF_CHANCE)
                && r.nextDouble()
                        < dt * (h.active() ? STEAM_ACTIVE_PER_SECOND : STEAM_WARNING_PER_SECOND))
            fx.burst(
                    Effects.Kind.STEAM,
                    hx + r.nextInt(STEAM_RANGE_PX) - STEAM_HALF_RANGE_PX,
                    RoomArt.FLOOR - STEAM_FLOOR_OFFSET_PX,
                    1,
                    h.active() ? STEAM_ACTIVE_SPEED : STEAM_WARNING_SPEED,
                    -Math.PI / 2,
                    STEAM_SPREAD,
                    STEAM_COLOR);
        if (h.kind() == Hazard.Kind.FIRE && r.nextDouble() < dt * FIRE_PER_SECOND)
            fx.burst(
                    Effects.Kind.FLAME,
                    hx
                            + r.nextInt(
                                    (int) Math.max(FIRE_MIN_RANGE_PX, h.width() * PIXELS_PER_UNIT))
                            - h.width() * PIXELS_PER_UNIT / 2,
                    RoomArt.FLOOR - 1,
                    1,
                    FIRE_FLAME_SPEED,
                    -Math.PI / 2,
                    FIRE_FLAME_SPREAD,
                    Pal.RUST_6);
        if (h.kind() == Hazard.Kind.ACID && r.nextDouble() < dt * ACID_PER_SECOND)
            fx.burst(
                    Effects.Kind.BUBBLE,
                    hx + r.nextInt(ACID_RANGE_PX) - ACID_HALF_RANGE_PX,
                    RoomArt.FLOOR - 1,
                    1,
                    ACID_BUBBLE_SPEED,
                    -Math.PI / 2,
                    ACID_BUBBLE_SPREAD,
                    Pal.GREEN_4);
    }
}
