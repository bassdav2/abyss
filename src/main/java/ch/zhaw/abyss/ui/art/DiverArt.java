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
 *
 * <p>Nicht zuständig für die Posen ({@code DiverPoses}), das Malen eines Einzelbilds ({@code
 * DiverFigure}), Helme ({@code HelmetStyle}) und Waffen ({@code WeaponStamps}).
 *
 * <p>Muster: Fassade (vor der Figurenzeichnung), Mitspieler {@code DiverPoses}, {@code
 * DiverFigure}.
 */
public final class DiverArt {
    /** Bildrate der Ruheanimation {@link Anim#IDLE} in Bildern je Sekunde: {@value}. */
    public static final int IDLE_FRAMES_PER_SECOND = 4;

    /** Zahl der Bilder der Ruheanimation {@link Anim#IDLE}: {@value}. */
    public static final int IDLE_FRAME_COUNT = 4;

    /** Anzugfarbe «Signalgelb». */
    private static final int SUIT_SIGNAL_YELLOW = 0xFFE0A526;

    /** Anzugfarbe «Tieforange». */
    private static final int SUIT_DEEP_ORANGE = 0xFFE06A2A;

    /** Anzugfarbe «Rettungsrot». */
    private static final int SUIT_RESCUE_RED = 0xFFB8322E;

    /** Anzugfarbe «Lagunentürkis». */
    private static final int SUIT_LAGOON_TURQUOISE = 0xFF2E9C94;

    /** Anzugfarbe «Marineblau». */
    private static final int SUIT_NAVY_BLUE = 0xFF2F4F8C;

    /** Anzugfarbe «Seetangoliv». */
    private static final int SUIT_KELP_OLIVE = 0xFF5E7A34;

    /** Anzugfarbe «Polarweiss». */
    private static final int SUIT_POLAR_WHITE = 0xFFD8D2C2;

    /** Anzugfarbe «Tintenviolett». */
    private static final int SUIT_INK_VIOLET = 0xFF43345E;

    /** Visierfarbe «Cyan». */
    private static final int VISOR_CYAN = 0xFF7FF5E6;

    /** Visierfarbe «Bernstein». */
    private static final int VISOR_AMBER = 0xFFFFC857;

    /** Visierfarbe «Algengrün». */
    private static final int VISOR_ALGAE_GREEN = 0xFF9CFF6E;

    /** Visierfarbe «Alarmrot». */
    private static final int VISOR_ALARM_RED = 0xFFFF5E57;

    /** Visierfarbe «Violett». */
    private static final int VISOR_VIOLET = 0xFFD18CFF;

    /** Visierfarbe «Weiss». */
    private static final int VISOR_WHITE = 0xFFF4F7FF;

    /** Kantenlänge eines quadratischen Einzelbilds in Pixeln. */
    public static final int SIZE = 48;

    /** Ankerpunkt der Figur (Fussmitte), Spalte in Pixeln. */
    public static final int ANCHOR_X = 24;

    /** Ankerpunkt der Figur (Fussmitte), Zeile in Pixeln. */
    public static final int ANCHOR_Y = 44;

    /**
     * Grundfarben der Anzüge (ARGB); der Index ist der gespeicherte Anzug des Aussehens, die Namen
     * stehen in {@link #SUIT_NAMES}. Reihenfolge nie ändern.
     */
    public static final int[] SUITS = {
        SUIT_SIGNAL_YELLOW,
        SUIT_DEEP_ORANGE,
        SUIT_RESCUE_RED,
        SUIT_LAGOON_TURQUOISE,
        SUIT_NAVY_BLUE,
        SUIT_KELP_OLIVE,
        SUIT_POLAR_WHITE,
        SUIT_INK_VIOLET
    };

    /** Anzeigenamen der Anzugfarben in der Reihenfolge von {@link #SUITS}. */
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

    /**
     * Visierfarben (ARGB); der Index ist das gespeicherte Visier des Aussehens, die Namen stehen in
     * {@link #VISOR_NAMES}. Reihenfolge nie ändern.
     */
    public static final int[] VISORS = {
        VISOR_CYAN, VISOR_AMBER, VISOR_ALGAE_GREEN, VISOR_ALARM_RED, VISOR_VIOLET, VISOR_WHITE
    };

    /** Anzeigenamen der Visierfarben in der Reihenfolge von {@link #VISORS}. */
    public static final String[] VISOR_NAMES = {
        "Cyan", "Bernstein", "Algengrün", "Alarmrot", "Violett", "Weiss"
    };

    /** Anzeigenamen der Helmformen; der Index ist die gespeicherte Helmform. */
    public static final String[] HELMET_NAMES = {
        "Rundhelm", "Glaskuppel", "Panzerhelm", "Laternenhelm"
    };

    /** Anzeigenamen der Metalltöne; der Index ist der gespeicherte Metallton. */
    public static final String[] TRIM_NAMES = {"Messing", "Stahl", "Kupfer", "Brüniert"};

    /** Animationen der Figur; Namen und Reihenfolge der Konstanten nie ändern. */
    public enum Anim {
        /** Ruhe, vier Bilder. */
        IDLE,
        /** Laufen, acht Bilder. */
        RUN,
        /** Sprung aufwärts, ein Bild. */
        JUMP,
        /** Fallen, ein Bild. */
        FALL,
        /** Sprint, zwei Bilder. */
        DASH,
        /** Treffer, zwei Bilder. */
        HURT,
        /** Niederlage, zusammengesunken am Boden, ein Bild. */
        DOWN,
        /** Waagrechter Hieb, drei Bilder. */
        SLASH,
        /** Schlag von oben, drei Bilder. */
        OVERHEAD,
        /** Stoss, drei Bilder. */
        THRUST,
        /** Faustschlag, drei Bilder. */
        PUNCH,
        /** Aufwärtshaken, drei Bilder. */
        UPPERCUT,
        /** Schuss, drei Bilder. */
        SHOOT,
        /** Hieb in der Luft, drei Bilder. */
        AIR_SLASH,
        /** Stampfer aus der Luft, zwei Bilder. */
        SLAM
    }

    private DiverArt() {}

    /**
     * Malt alle Animationen einer Kombination, je Animation die Bilder in der Folge ihrer Posen.
     *
     * @param look Aussehen
     * @param weapon Waffe in der Hand
     * @param diver Klasse, bestimmt Statur und Zubehör
     * @return Einzelbilder je Animation in der Reihenfolge von {@link Anim}, jede Liste
     *     unveränderlich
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
     * Liefert die Angriffsanimation zu einer Angriffsart der Domäne.
     *
     * @param style Angriffsart aus der Domäne
     * @return Animation mit gleichem Namen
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
