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
            case WELDER -> new Entry(centered(44, 38, 35), EnemyArt::welder);
            case TURRET -> new Entry(centered(34, 44, 41), EnemyArt::turret);
            case MINELAYER -> new Entry(centered(46, 34, 31), EnemyArt::minelayer);
            case JELLY -> new Entry(centered(36, 44, 32), EnemyArt::jelly);
            case EEL -> new Entry(centered(54, 28, 25), EnemyArt::eel);
            case SHIELDBEARER -> new Entry(centered(52, 48, 45), GuardArt::shieldbearer);
            case ENFORCER -> new Entry(centered(50, 50, 47), GuardArt::enforcer);
            case SEEKER -> new Entry(centered(34, 30, 25), DroneArt::seeker);
            case SMUGGLER -> new Entry(centered(38, 34, 30), DroneArt::smuggler);
            case MITE -> new Entry(centered(22, 16, 14), CrawlerArt::mite);
            case GLOWFISH -> new Entry(centered(24, 16, 12), EnemyArt::glowfish);
            case NANODRONE -> new Entry(centered(20, 18, 14), DroneArt::nanodrone);
            case SPITTER -> new Entry(centered(26, 22, 20), CrawlerArt::spitter);
            case FUSE -> new Entry(centered(22, 18, 15), CrawlerArt::fuse);
            case PRISM -> new Entry(centered(30, 38, 26), EnemyArt::prism);
            case LANCER -> new Entry(centered(34, 14, 10), EnemyArt::lancer);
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

    // --- Schweissroboter -----------------------------------------------------------------------

    private static void welder(Painter p, Anim anim, int f) {
        int bob = Gait.bob(anim, f);
        p.box(9, 28, 24, 7, new int[] {Pal.STEEL_1, Pal.STEEL_2, Pal.STEEL_3});
        for (int i = 0; i < 4; i++) {
            int wx = 12 + i * 6 + (anim == Anim.MOVE ? f % 2 : 0);
            p.ellipse(wx, 31.5, 2, 2, Pal.STEEL_4);
            p.px(wx, 31, Pal.STEEL_1);
        }
        p.box(12, 15 + bob, 18, 13, new int[] {Pal.RUST_2, Pal.RUST_4, Pal.RUST_5});
        for (int x = 0; x < 18; x += 4) {
            p.rect(12 + x, 24 + bob, 2, 3, Pal.INK);
        }
        p.rect(12, 23 + bob, 18, 1, Pal.RUST_2);
        p.sphere(19, 12 + bob, 5.5, 4.5, EnemyRamps.STEEL);
        p.rect(19, 11 + bob, 6, 2, Pal.INK);
        for (int x = 19; x < 25; x++) p.light(x, 11 + bob, Pal.GREEN_4);
        p.rect(8, 16 + bob, 4, 8, Pal.STEEL_3);
        p.rect(7, 15 + bob, 2, 3, Pal.RED_2);
        double reach = anim == Anim.STRIKE ? 13 : anim == Anim.WINDUP ? 7 : 9;
        p.thick(27, 19 + bob, 27 + reach * .6, 21 + bob, 3, Pal.STEEL_4);
        p.thick(27 + reach * .6, 21 + bob, 29 + reach, 20 + bob, 3, Pal.STEEL_3);
        int nx = (int) (30 + reach);
        p.rect(nx - 1, 19 + bob, 3, 3, Pal.STEEL_5);
        boolean hot = anim == Anim.WINDUP || anim == Anim.STRIKE;
        p.light(nx + 2, 20 + bob, hot ? 0xFFBFE8FF : Pal.RUST_5);
        if (hot) p.light(nx + 3, 20 + bob, Pal.WHITE);
    }

    // --- Geschützturm an der Decke ---------------------------------------------------------------

    private static void turret(Painter p, Anim anim, int f) {
        p.box(8, 0, 18, 4, new int[] {Pal.STEEL_1, Pal.STEEL_3, Pal.STEEL_4});
        p.rect(15, 4, 4, 16, Pal.STEEL_2);
        p.rect(16, 4, 1, 16, Pal.STEEL_4);
        p.rect(13, 12, 8, 3, Pal.STEEL_3);
        double cx = 17, cy = 30;
        double recoil = anim == Anim.STRIKE && f == 0 ? -2 : 0;
        p.thick(cx + 3, cy + 2, cx + 13 + recoil, cy + 8, 3, Pal.STEEL_2);
        p.rect((int) (cx + 12 + recoil), (int) cy + 7, 3, 3, Pal.STEEL_4);
        p.sphere(cx, cy, 8, 7, EnemyRamps.STEEL);
        p.rect((int) cx - 8, (int) cy - 1, 17, 2, Pal.STEEL_3);
        boolean charged = anim == Anim.WINDUP || anim == Anim.STRIKE;
        p.ellipse(cx + 3, cy + 2, 2.6, 2.6, Pal.INK);
        p.light((int) cx + 3, (int) cy + 1, charged ? Pal.WHITE : Pal.RED_4);
        p.light((int) cx + 4, (int) cy + 2, Pal.RED_4);
        p.light((int) cx + 2, (int) cy + 2, Pal.RED_3);
        if (anim == Anim.STRIKE && f == 0) {
            p.light((int) (cx + 16), (int) cy + 8, Pal.RUST_7);
            p.light((int) (cx + 17), (int) cy + 9, Pal.RUST_6);
        }
    }

    // --- Minenleger ----------------------------------------------------------------------------

    private static void minelayer(Painter p, Anim anim, int f) {
        int bob = Gait.bob(anim, f);
        p.box(5, 24, 36, 7, new int[] {Pal.STEEL_1, Pal.STEEL_2, Pal.STEEL_3});
        for (int i = 0; i < 6; i++)
            p.ellipse(9 + i * 6 + (anim == Anim.MOVE ? f % 2 : 0), 27.5, 2, 2, Pal.STEEL_4);
        p.box(8, 13 + bob, 28, 11, new int[] {0xFF2F3B2A, 0xFF4C5E3C, 0xFF6F8757});
        p.rect(8, 19 + bob, 28, 1, 0xFF2F3B2A);
        // Minen auf dem Heck
        for (int i = 0; i < 3; i++) {
            p.sphere(12 + i * 5, 10 + bob, 2.4, 2.4, EnemyRamps.DARK);
            p.light(12 + i * 5, 9 + bob, Pal.RED_4);
        }
        double angle = anim == Anim.STRIKE ? -.7 : anim == Anim.WINDUP ? -1.0 : -.85;
        double bx = 30, by = 13 + bob;
        p.thick(bx, by, bx + Math.cos(angle) * 11, by + Math.sin(angle) * 11, 4, Pal.STEEL_3);
        p.px((int) (bx + Math.cos(angle) * 11), (int) (by + Math.sin(angle) * 11), Pal.INK);
        p.rect(30, 16 + bob, 6, 3, Pal.INK);
        for (int x = 31; x < 36; x++)
            p.light(x, 17 + bob, anim == Anim.WINDUP ? Pal.RUST_7 : Pal.RUST_5);
    }

    // --- Leuchtqualle --------------------------------------------------------------------------

    private static void jelly(Painter p, Anim anim, int f) {
        double pulse = anim == Anim.IDLE || anim == Anim.MOVE ? Math.sin(f / 4.0 * Math.PI * 2) : 0;
        double cx = 18, cy = 12 - pulse;
        boolean charged = anim == Anim.WINDUP || anim == Anim.STRIKE;
        for (int t = 0; t < 5; t++) {
            double x0 = cx - 7 + t * 3.5;
            double prevX = x0, prevY = cy + 5;
            for (int s = 1; s <= 8; s++) {
                double y = cy + 5 + s * 2.6;
                double x = x0 + Math.sin(s * .8 + f * 1.3 + t) * (1 + s * .25);
                p.line(
                        (int) prevX,
                        (int) prevY,
                        (int) x,
                        (int) y,
                        t % 2 == 0 ? Pal.VIOLET_2 : Pal.VIOLET_3);
                prevX = x;
                prevY = y;
            }
            p.light((int) prevX, (int) prevY, charged ? Pal.TEAL_6 : Pal.TEAL_5);
        }
        int[] bell =
                charged
                        ? new int[] {Pal.VIOLET_2, Pal.VIOLET_3, Pal.VIOLET_4, Pal.VIOLET_5}
                        : new int[] {Pal.VIOLET_1, Pal.VIOLET_2, Pal.VIOLET_3, Pal.VIOLET_4};
        p.sphere(cx, cy, 10 + pulse * .6, 7.5, bell);
        for (int x = (int) cx - 10; x <= cx + 10; x++) p.px(x, (int) cy + 5, 0);
        for (int x = (int) cx - 9; x <= cx + 9; x += 2) p.px(x, (int) cy + 4, Pal.VIOLET_4);
        p.ellipse(cx, cy, 4, 3, Pal.VIOLET_1);
        p.light((int) cx, (int) cy, charged ? Pal.WHITE : Pal.TEAL_6);
        p.light((int) cx - 1, (int) cy, Pal.TEAL_5);
        p.light((int) cx + 1, (int) cy - 1, Pal.TEAL_5);
        int[][] spots = {{-6, -2}, {5, -3}, {-3, -5}, {7, 1}, {-8, 2}};
        for (int[] s : spots)
            p.light((int) cx + s[0], (int) cy + s[1], charged ? Pal.TEAL_6 : Pal.TEAL_4);
    }

    // --- Tiefseeaal ------------------------------------------------------------------------------

    private static void eel(Painter p, Anim anim, int f) {
        double phase = f * .9 + (anim == Anim.STRIKE ? 1.5 : 0);
        double headX = 42, headY = 15;
        double[] xs = new double[12], ys = new double[12];
        for (int i = 0; i < 12; i++) {
            xs[i] = headX - i * 3.2;
            ys[i] =
                    headY
                            + Math.sin(phase + i * .6)
                                    * (anim == Anim.RECOVER ? 4 : 2.2)
                                    * (i / 11.0 + .2);
        }
        for (int i = 11; i >= 0; i--) {
            double r = 1.5 + (11 - i) * .38;
            p.sphere(
                    xs[i], ys[i], r, r, new int[] {Pal.TEAL_0, Pal.TEAL_1, Pal.TEAL_2, Pal.TEAL_3});
        }
        p.thick(xs[11], ys[11], xs[11] - 5, ys[11] - 3, 2, Pal.TEAL_1);
        p.thick(xs[11], ys[11], xs[11] - 5, ys[11] + 3, 2, Pal.TEAL_1);
        for (int i = 2; i < 11; i += 2) p.light((int) xs[i], (int) ys[i] + 2, Pal.GREEN_4);
        boolean open = anim == Anim.WINDUP || anim == Anim.STRIKE;
        p.sphere(
                headX + 2,
                headY,
                5.5,
                4.5,
                new int[] {Pal.TEAL_0, Pal.TEAL_1, Pal.TEAL_2, Pal.TEAL_4});
        if (open) {
            p.poly(
                    new double[] {headX + 2, headX + 9, headX + 9},
                    new double[] {headY, headY - 4, headY + 4},
                    0);
            p.rect((int) headX + 3, (int) headY - 1, 5, 2, Pal.RED_1);
            p.px((int) headX + 5, (int) headY - 2, Pal.BONE);
            p.px((int) headX + 7, (int) headY - 3, Pal.BONE);
            p.px((int) headX + 5, (int) headY + 2, Pal.BONE);
            p.px((int) headX + 7, (int) headY + 3, Pal.BONE);
        } else p.rect((int) headX + 4, (int) headY + 1, 4, 1, Pal.INK);
        p.light((int) headX + 3, (int) headY - 2, Pal.RUST_6);
        p.light((int) headX + 3, (int) headY + 5, Pal.GREEN_5);
    }

    // --- Glimmfisch: leuchtender Tiefseefisch mit Schwanzflosse
    // -----------------------------------

    private static void glowfish(Painter p, Anim anim, int f) {
        double swish =
                Math.sin(f * Math.PI / (anim == Anim.MOVE ? 3 : 2)) * (anim == Anim.STRIKE ? 0 : 2);
        double cx = 12 + (anim == Anim.STRIKE ? 2 : 0), cy = 8;
        p.thick(cx - 6, cy, cx - 10, cy - 3 + swish, 2, Pal.VIOLET_2);
        p.thick(cx - 6, cy, cx - 10, cy + 3 + swish, 2, Pal.VIOLET_2);
        p.sphere(
                cx, cy, 6, 3.4, new int[] {Pal.VIOLET_1, Pal.VIOLET_2, Pal.VIOLET_3, Pal.VIOLET_4});
        p.rect((int) cx - 3, (int) cy + 2, 7, 1, Pal.TEAL_3);
        p.px((int) cx - 1, (int) cy - 3, Pal.VIOLET_4);
        p.lightRect((int) cx - 4, (int) cy, 5, 1, Pal.TEAL_4);
        boolean charged = anim == Anim.WINDUP || anim == Anim.STRIKE;
        p.light((int) cx + 4, (int) cy - 1, charged ? Pal.WHITE : Pal.TEAL_5);
        p.light((int) cx + 1, (int) cy - 5, Pal.TEAL_6);
        p.px((int) cx + 1, (int) cy - 4, Pal.VIOLET_3);
        if (anim == Anim.HURT) p.light((int) cx, (int) cy, Pal.WHITE);
    }

    // --- Prismaqualle: kristalline Glocke mit schillernden Facetten ------------------------------

    private static void prism(Painter p, Anim anim, int f) {
        double pulse = anim == Anim.IDLE || anim == Anim.MOVE ? Math.sin(f / 4.0 * Math.PI * 2) : 0;
        boolean charged = anim == Anim.WINDUP || anim == Anim.STRIKE;
        double cx = 15, cy = 11 - pulse;
        for (int t = 0; t < 4; t++) {
            double x0 = cx - 6 + t * 4;
            double prevX = x0, prevY = cy + 5;
            for (int s = 1; s <= 8; s++) {
                double y = cy + 5 + s * 2.7;
                double x = x0 + Math.sin(s * .9 + f * 1.4 + t) * (1 + s * .2);
                p.line((int) prevX, (int) prevY, (int) x, (int) y, Pal.prism(t / 4.0, .35));
                prevX = x;
                prevY = y;
            }
            p.light((int) prevX, (int) prevY, Pal.prism(t / 4.0 + .5, .5));
        }
        double rx = 10 + pulse * .6 + (charged ? 1 : 0), ry = 8;
        for (int y = (int) (cy - ry); y <= cy + 4; y++)
            for (int x = (int) (cx - rx); x <= cx + rx; x++) {
                double dx = (x + .5 - cx) / rx, dy = (y + .5 - cy) / ry;
                if (dx * dx + dy * dy > 1) continue;
                // Facetten: Farbton nach Winkel, hell an der Kante
                double angle = Math.atan2(dy, dx) / (Math.PI * 2) + .5;
                double facet = Math.floor(angle * 6) / 6;
                double rim = dx * dx + dy * dy;
                int c = Pal.prism(facet + (charged ? f * .1 : 0), .3 + rim * .4);
                p.px(x, y, Pal.shade(c, .55 + .45 * (1 - rim)));
                if (rim > .7 || charged) p.glowOnly(x, y, c);
            }
        for (int x = (int) (cx - rx); x <= cx + rx; x += 2) p.light(x, (int) cy + 4, Pal.WHITE);
        p.light((int) cx, (int) cy - 1, charged ? Pal.WHITE : Pal.prism(.6));
        p.light((int) cx - 1, (int) cy, Pal.prism(.8));
        p.light((int) cx + 1, (int) cy - 2, Pal.prism(.2));
    }

    // --- Speerfisch: schlanker Fisch mit Nadelschnauze
    // --------------------------------------------

    private static void lancer(Painter p, Anim anim, int f) {
        boolean dash = anim == Anim.STRIKE;
        double swish = dash ? 0 : Math.sin(f * Math.PI / 3) * 1.5;
        double cx = 15, cy = 7;
        p.thick(cx - 9, cy, cx - 14, cy - 4 + swish, 2, Pal.TEAL_2);
        p.thick(cx - 9, cy, cx - 14, cy + 4 + swish, 2, Pal.TEAL_2);
        p.sphere(cx - 2, cy, 8, 2.8, new int[] {Pal.TEAL_1, Pal.TEAL_2, Pal.TEAL_4, Pal.TEAL_6});
        p.line((int) cx + 6, (int) cy, (int) cx + 17, (int) cy, Pal.STEEL_6);
        p.px((int) cx + 6, (int) cy - 1, Pal.STEEL_5);
        p.thick(cx - 3, cy - 2, cx, cy - 5, 2, Pal.TEAL_3);
        p.lightRect((int) cx - 7, (int) cy + 1, 9, 1, Pal.TEAL_5);
        boolean charged = anim == Anim.WINDUP || dash;
        p.light((int) cx + 3, (int) cy - 1, charged ? Pal.WHITE : Pal.TEAL_6);
        if (charged) p.light((int) cx + 17, (int) cy, Pal.WHITE);
        if (dash)
            for (int k = 1; k < 6; k++) p.glowOnly((int) cx - 12 - k * 2, (int) cy, Pal.TEAL_5);
        if (anim == Anim.HURT) p.light((int) cx, (int) cy, Pal.WHITE);
    }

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
