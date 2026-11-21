package ch.zhaw.abyss.ui.art;

import ch.zhaw.abyss.application.Cosmetics;
import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.Swing;
import ch.zhaw.abyss.domain.Weapon;
import ch.zhaw.abyss.ui.pixel.Sprite;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Erzeugt die animierte Taucherfigur als Pixelgrafik aus einem kleinen Skelett: Posen legen Hüfte,
 * Hände und Füsse fest, Knie und Ellbogen folgen per Zweigelenk-Kinematik. Aussehen und Waffe sind
 * frei kombinierbar, weil jede Kombination beim Start neu gemalt wird.
 */
public final class DiverArt {
    /** Kantenlänge eines Einzelbilds. */
    public static final int SIZE = 48;

    /** Ankerpunkt: Fussmitte. */
    public static final int ANCHOR_X = 24, ANCHOR_Y = 44;

    /** Anzugfarben der Garderobe. */
    public static final int[] SUITS = {
        0xFFE0A526,
        0xFFE06A2A,
        0xFFB8322E,
        0xFF2E9C94,
        0xFF2F4F8C,
        0xFF5E7A34,
        0xFFD8D2C2,
        0xFF43345E
    };

    /** Namen der Anzugfarben. */
    public static final String[] SUIT_NAMES = {
        "Signalgelb",
        "Tieforange",
        "Rettungsrot",
        "Lagunentürkis",
        "Marineblau",
        "Seetangoliv",
        "Polarweiss",
        "Tintenviolett"
    };

    /** Visierfarben. */
    public static final int[] VISORS = {
        0xFF7FF5E6, 0xFFFFC857, 0xFF9CFF6E, 0xFFFF5E57, 0xFFD18CFF, 0xFFF4F7FF
    };

    /** Namen der Visierfarben. */
    public static final String[] VISOR_NAMES = {
        "Cyan", "Bernstein", "Algengrün", "Alarmrot", "Violett", "Weiss"
    };

    /** Namen der Helmformen. */
    public static final String[] HELMET_NAMES = {
        "Rundhelm", "Glaskuppel", "Panzerhelm", "Laternenhelm"
    };

    /** Namen der Metalltöne. */
    public static final String[] TRIM_NAMES = {"Messing", "Stahl", "Kupfer", "Brüniert"};

    /** Animationsarten der Figur. */
    public enum Anim {
        IDLE,
        RUN,
        JUMP,
        FALL,
        DASH,
        HURT,
        DOWN,
        SLASH,
        OVERHEAD,
        THRUST,
        PUNCH,
        UPPERCUT,
        SHOOT,
        AIR_SLASH,
        SLAM
    }

    private DiverArt() {}

    /**
     * Malt alle Animationen einer Kombination.
     *
     * @param look Aussehen
     * @param weapon Waffe in der Hand
     * @param diver Klasse, bestimmt die Statur
     * @return Einzelbilder je Animation
     */
    public static Map<Anim, List<Sprite>> build(Cosmetics look, Weapon weapon, DiverClass diver) {
        var result = new EnumMap<Anim, List<Sprite>>(Anim.class);
        for (var anim : Anim.values()) {
            var frames = new ArrayList<Sprite>();
            for (var pose : DiverPoses.poses(anim))
                frames.add(DiverFigure.paint(look, weapon, diver, pose, anim));
            result.put(anim, List.copyOf(frames));
        }
        return result;
    }

    /**
     * @param style Angriffsart aus der Domäne
     * @return passende Animation
     */
    public static Anim of(Swing.Style style) {
        return switch (style) {
            case SLASH -> Anim.SLASH;
            case OVERHEAD -> Anim.OVERHEAD;
            case THRUST -> Anim.THRUST;
            case PUNCH -> Anim.PUNCH;
            case UPPERCUT -> Anim.UPPERCUT;
            case SHOOT -> Anim.SHOOT;
            case AIR_SLASH -> Anim.AIR_SLASH;
            case SLAM -> Anim.SLAM;
        };
    }
}
