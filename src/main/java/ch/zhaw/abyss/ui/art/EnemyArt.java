package ch.zhaw.abyss.ui.art;

import ch.zhaw.abyss.domain.EnemyKind;
import ch.zhaw.abyss.ui.pixel.Sprite;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Prozedural gemalte Gegner. Jede Art besteht aus wenigen schattierten Grundformen mit leuchtenden
 * Augen; die Animation entsteht aus verschobenen Gliedmassen je Bild.
 */
public final class EnemyArt {
    /** Animationen der Gegner. */
    public enum Anim {
        IDLE(4),
        MOVE(6),
        WINDUP(2),
        STRIKE(2),
        RECOVER(2),
        HURT(1);

        private final int frames;

        Anim(int frames) {
            this.frames = frames;
        }

        /**
         * @return Anzahl Bilder
         */
        public int frames() {
            return frames;
        }
    }

    private EnemyArt() {}

    /**
     * Malt alle Animationen einer Gegnerart.
     *
     * @param kind Art
     * @return Einzelbilder je Animation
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

    private static Sprite paint(EnemyKind kind, Anim anim, int f) {
        Entry entry = entry(kind);
        var p = entry.spec().canvas();
        entry.drawing().draw(p, anim, f);
        return entry.spec().finish(p);
    }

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

    private static SpriteSpec centered(int width, int height, int anchorY) {
        return new SpriteSpec(width, height, width / 2, anchorY);
    }

    /**
     * Ein Eintrag des Registers.
     *
     * @param spec Leinwand und Anker
     * @param drawing Zeichnung je Bild
     */
    private record Entry(SpriteSpec spec, EnemyDrawing drawing) {}
}
