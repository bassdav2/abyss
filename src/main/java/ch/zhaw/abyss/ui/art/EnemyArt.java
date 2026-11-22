package ch.zhaw.abyss.ui.art;

import ch.zhaw.abyss.domain.EnemyKind;
import ch.zhaw.abyss.ui.pixel.Sprite;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Register der Gegnerzeichnungen: ordnet jeder Gegnerart Leinwand, Anker und Zeichnung zu und malt
 * daraus alle Animationsbilder.
 *
 * <p>Jede Art besteht aus wenigen schattierten Grundformen mit leuchtenden Augen; die Animation
 * entsteht aus verschobenen Gliedmassen je Bild. Nicht zuständig für die Zeichnungen selbst: Sie
 * stehen in den Familienklassen ({@code CrawlerArt}, {@code DroneArt}, {@code GuardArt}, {@code
 * ShieldbearerArt}, {@code MachineArt}, {@code SeaLifeArt}, {@code JellyArt}, {@code BroodArt}) und
 * in je einer Klasse pro Boss ({@code WardenArt}, {@code ReactorArt}, {@code BroodMotherArt},
 * {@code CaptainArt}, {@code EmpressArt}).
 *
 * <p>Zeichnungsdaten: Leinwand und Anker je Gegner in Pixeln, Ursprung oben links.
 *
 * <p>Muster: Fassade (vor den Gegnerzeichnungen) und Kontext der Strategie {@code EnemyDrawing}
 * (Register Gegnerart zu Zeichnung), Mitspieler {@code SpriteSpec}.
 */
public final class EnemyArt {
    /**
     * Animationen der Gegner mit ihrer Bildzahl; Namen und Reihenfolge der Konstanten nie ändern.
     */
    public enum Anim {
        /** Ruhe, vier Bilder. */
        IDLE(4),
        /** Gehen, Schwimmen oder Fliegen, sechs Bilder. */
        MOVE(6),
        /** Ausholen vor dem Angriff, zwei Bilder. */
        WINDUP(2),
        /** Angriff, zwei Bilder. */
        STRIKE(2),
        /** Erholung nach dem Angriff, zwei Bilder. */
        RECOVER(2),
        /** Treffer, ein Bild. */
        HURT(1);

        /** Zahl der Einzelbilder der Animation. */
        private final int frames;

        /**
         * Legt die Bildzahl einer Animation fest.
         *
         * @param frames Zahl der Einzelbilder, mindestens 1
         */
        Anim(int frames) {
            this.frames = frames;
        }

        /**
         * Liefert die Zahl der Einzelbilder dieser Animation; die Bildnummern laufen von 0 bis
         * Bildzahl minus 1.
         *
         * @return Bildzahl, mindestens 1
         */
        public int frames() {
            return frames;
        }
    }

    private EnemyArt() {}

    /**
     * Malt alle Animationen einer Gegnerart, je Animation die Bilder in der Folge ihrer Nummern.
     *
     * @param kind Gegnerart; jede Art hat einen Eintrag im Register
     * @return Einzelbilder je Animation, jede Liste unveränderlich und so lang wie die Bildzahl
     */
    public static Map<Anim, List<Sprite>> build(EnemyKind kind) {
        var result = new EnumMap<Anim, List<Sprite>>(Anim.class);
        for (var anim : Anim.values()) {
            var frames = new ArrayList<Sprite>();
            for (int f = 0; f < anim.frames(); f++) frames.add(paint(kind, anim, f));
            result.put(anim, List.copyOf(frames));
        }
        return result;
    }

    /**
     * Malt ein Bild: legt die Leinwand des Registereintrags an, lässt die Zeichnung malen und
     * schliesst mit Kontur und Anker ab.
     *
     * @param kind Gegnerart
     * @param anim Animation
     * @param f Bildnummer innerhalb der Animation, ab 0
     * @return fertiges Einzelbild
     */
    private static Sprite paint(EnemyKind kind, Anim anim, int f) {
        Entry entry = entry(kind);
        var p = entry.spec().canvas();
        entry.drawing().draw(p, anim, f);
        return entry.spec().finish(p);
    }

    /**
     * Liefert den Registereintrag einer Gegnerart. Der {@code switch} nennt alle Arten ohne {@code
     * default}; der Compiler prüft so die Vollständigkeit. Die Bosse haben einen eigenen Anker
     * neben der Mitte, alle anderen einen mittigen ({@link #centered}).
     *
     * @param kind Gegnerart
     * @return Leinwand, Anker und Zeichnung der Art
     */
    private static Entry entry(EnemyKind kind) {
        return switch (kind) {
            case SCUTTLER -> new Entry(centered(36, 26, 23), CrawlerArt::scuttler);
            case DRONE -> new Entry(centered(32, 30, 27), DroneArt::drone);
            case SENTINEL -> new Entry(centered(52, 50, 47), GuardArt::sentinel);
            case BOMBER -> new Entry(centered(26, 24, 21), DroneArt::bomber);
            case WELDER -> new Entry(centered(44, 38, 35), MachineArt::welder);
            case TURRET -> new Entry(centered(34, 44, 41), MachineArt::turret);
            case MINELAYER -> new Entry(centered(46, 34, 31), MachineArt::minelayer);
            case JELLY -> new Entry(centered(36, 44, 32), JellyArt::jelly);
            case EEL -> new Entry(centered(54, 28, 25), SeaLifeArt::eel);
            case SHIELDBEARER -> new Entry(centered(52, 48, 45), ShieldbearerArt::shieldbearer);
            case ENFORCER -> new Entry(centered(50, 50, 47), GuardArt::enforcer);
            case SEEKER -> new Entry(centered(34, 30, 25), DroneArt::seeker);
            case SMUGGLER -> new Entry(centered(38, 34, 30), DroneArt::smuggler);
            case MITE -> new Entry(centered(22, 16, 14), CrawlerArt::mite);
            case GLOWFISH -> new Entry(centered(24, 16, 12), SeaLifeArt::glowfish);
            case NANODRONE -> new Entry(centered(20, 18, 14), DroneArt::nanodrone);
            case SPITTER -> new Entry(centered(26, 22, 20), CrawlerArt::spitter);
            case FUSE -> new Entry(centered(22, 18, 15), CrawlerArt::fuse);
            case PRISM -> new Entry(centered(30, 38, 26), JellyArt::prism);
            case LANCER -> new Entry(centered(34, 14, 10), SeaLifeArt::lancer);
            case CRAB -> new Entry(centered(34, 24, 21), CrawlerArt::crab);
            case HIVE -> new Entry(centered(40, 40, 38), BroodArt::hive);
            case EGG -> new Entry(centered(18, 20, 18), BroodArt::egg);
            case WARDEN -> new Entry(new SpriteSpec(90, 70, 42, 65), WardenArt::draw);
            case REACTOR -> new Entry(new SpriteSpec(96, 78, 48, 75), ReactorArt::draw);
            case BROOD -> new Entry(new SpriteSpec(110, 84, 52, 66), BroodMotherArt::draw);
            case CAPTAIN -> new Entry(new SpriteSpec(76, 70, 36, 65), CaptainArt::draw);
            case EMPRESS -> new Entry(new SpriteSpec(96, 100, 48, 80), EmpressArt::draw);
        };
    }

    /**
     * Leinwand mit waagrecht mittigem Anker in Spalte {@code width / 2} (Ganzzahldivision; alle
     * Breiten im Register sind gerade, es wird also nie gerundet).
     *
     * @param width Breite der Leinwand in Pixeln
     * @param height Höhe der Leinwand in Pixeln
     * @param anchorY Anker, Zeile in Pixeln (Fusspunkt der Figur)
     * @return Leinwand und Anker
     */
    private static SpriteSpec centered(int width, int height, int anchorY) {
        return new SpriteSpec(width, height, width / 2, anchorY);
    }

    /**
     * Ein Eintrag des Registers.
     *
     * @param spec Leinwand und Anker in Pixeln
     * @param drawing Zeichnung, die je Bild auf die Leinwand malt
     */
    private record Entry(SpriteSpec spec, EnemyDrawing drawing) {}
}
