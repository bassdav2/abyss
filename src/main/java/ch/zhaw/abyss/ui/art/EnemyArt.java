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
            case JELLY -> new Entry(centered(36, 44, 32), SeaLifeArt::jelly);
            case EEL -> new Entry(centered(54, 28, 25), SeaLifeArt::eel);
            case SHIELDBEARER -> new Entry(centered(52, 48, 45), GuardArt::shieldbearer);
            case ENFORCER -> new Entry(centered(50, 50, 47), GuardArt::enforcer);
            case SEEKER -> new Entry(centered(34, 30, 25), DroneArt::seeker);
            case SMUGGLER -> new Entry(centered(38, 34, 30), DroneArt::smuggler);
            case MITE -> new Entry(centered(22, 16, 14), CrawlerArt::mite);
            case GLOWFISH -> new Entry(centered(24, 16, 12), SeaLifeArt::glowfish);
            case NANODRONE -> new Entry(centered(20, 18, 14), DroneArt::nanodrone);
            case SPITTER -> new Entry(centered(26, 22, 20), CrawlerArt::spitter);
            case FUSE -> new Entry(centered(22, 18, 15), CrawlerArt::fuse);
            case PRISM -> new Entry(centered(30, 38, 26), SeaLifeArt::prism);
            case LANCER -> new Entry(centered(34, 14, 10), SeaLifeArt::lancer);
            case CRAB -> new Entry(centered(34, 24, 21), CrawlerArt::crab);
            case HIVE -> new Entry(centered(40, 40, 38), EnemyArt::hive);
            case EGG -> new Entry(centered(18, 20, 18), EnemyArt::egg);
            case WARDEN -> new Entry(new SpriteSpec(90, 70, 42, 65), BossArt::warden);
            case REACTOR -> new Entry(new SpriteSpec(96, 78, 48, 75), BossArt::reactor);
            case BROOD -> new Entry(new SpriteSpec(110, 84, 52, 66), BossArt::brood);
            case CAPTAIN -> new Entry(new SpriteSpec(76, 70, 36, 65), BossArt::captain);
            case EMPRESS -> new Entry(new SpriteSpec(96, 100, 48, 80), BossArt::empress);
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

    // --- Brutnest: organischer Rosthügel mit glühenden Brutlöchern
    // --------------------------------

    private static void hive(Painter p, Anim anim, int f) {
        double pulse = Math.sin(f / (double) anim.frames() * Math.PI * 2) * .8;
        boolean charged = anim == Anim.WINDUP || anim == Anim.STRIKE;
        double cx = 20, base = 38;
        double swell = charged ? 1.5 : pulse;
        p.sphere(
                cx,
                base - 12,
                17 + swell,
                12 + swell * .6,
                new int[] {0xFF3A1E14, Pal.RUST_2, Pal.RUST_3, Pal.RUST_4});
        p.sphere(
                cx - 4,
                base - 24,
                10 + swell * .5,
                9,
                new int[] {0xFF3A1E14, Pal.RUST_2, Pal.RUST_3, Pal.RUST_5});
        p.rect((int) cx - 18, (int) base - 2, 37, 2, Pal.RUST_1);
        int[][] holes = {{-9, -10}, {4, -6}, {10, -14}, {-4, -22}, {-12, -17}, {2, -27}};
        for (int i = 0; i < holes.length; i++) {
            int hx = (int) cx + holes[i][0], hy = (int) base + holes[i][1];
            p.ellipse(hx, hy, 2.5, 2, Pal.INK);
            boolean bright = charged && (i + f) % 2 == 0;
            p.light(hx, hy, bright ? Pal.WHITE : Pal.RED_4);
            p.glowOnly(hx + 1, hy, bright ? Pal.RED_5 : Pal.RED_3);
        }
        for (int i = 0; i < 6; i++) {
            double a = i * 1.1 + f * .3;
            p.px((int) (cx + Math.cos(a) * 15), (int) (base - 12 + Math.sin(a) * 9), Pal.RUST_5);
        }
        if (anim == Anim.STRIKE) {
            p.sphere(cx + 4, base - 7, 3, 2.4, EnemyRamps.RUST);
            p.light((int) cx + 6, (int) base - 8, Pal.RED_5);
        }
        if (anim == Anim.HURT) p.light((int) cx, (int) base - 14, Pal.WHITE);
    }

    // --- Brutei: durchscheinendes Ei mit zuckendem Embryo
    // -----------------------------------------

    private static void egg(Painter p, Anim anim, int f) {
        double wobble = Math.sin(f * 1.7) * (anim == Anim.IDLE ? .5 : 1);
        double cx = 9 + wobble * .5, cy = 11;
        p.sphere(cx, cy, 6.5, 7.5, new int[] {Pal.TEAL_1, Pal.TEAL_2, Pal.TEAL_3, Pal.TEAL_6});
        p.ellipse(cx + .5, cy + 1, 3, 3.5, 0xFF1A2A30);
        p.px((int) cx - 1 + (f % 2), (int) cy, Pal.RUST_3);
        p.light((int) cx + 1, (int) cy + 1, f % 2 == 0 ? Pal.RED_4 : Pal.RED_3);
        p.light((int) cx - 3, (int) cy - 4, Pal.TEAL_6);
        p.glowOnly((int) cx, (int) cy - 6, Pal.TEAL_4);
        if (anim == Anim.HURT) p.light((int) cx, (int) cy, Pal.WHITE);
    }
}
