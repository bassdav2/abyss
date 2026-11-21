package ch.zhaw.abyss.ui.art;

import static ch.zhaw.abyss.ui.art.RoomArt.FLOOR;

import ch.zhaw.abyss.domain.RoomPlan;
import ch.zhaw.abyss.domain.RoomTheme;
import ch.zhaw.abyss.ui.art.RoomArt.Foreground;

import java.util.List;
import java.util.Random;

/**
 * Malt die Einzelheiten eines Raums: Beschriftung, Schmutz und die Vordergrundsilhouetten, je als
 * einzelnen Malschritt.
 *
 * <p>Muster: Pure Fabrication (aus {@link RoomArtBuilder} gelöst), Mitspieler {@link RoomCanvas}.
 */
final class RoomDetailPainter {
    private final RoomScheme scheme;
    private final int width;
    private final List<Foreground> foreground;

    RoomDetailPainter(RoomCanvas canvas) {
        scheme = canvas.scheme();
        width = canvas.width();
        foreground = canvas.foreground();
    }

    void signage(Painter p, Random r, RoomPlan plan) {
        var font = ArtFont.get();
        String code = String.format("%s-%02d", sectorCode(plan.sector()), plan.depth() + 1);
        int x = 40 + r.nextInt(40);
        font.stencil(p, code, x, 52, Pal.mix(scheme.wall()[1], Pal.BONE, .35));
        if (r.nextBoolean()) {
            warningStripes(p, x);
        }
        String label = themeLabel(plan.theme());
        if (label != null)
            font.stencil(
                    p,
                    label,
                    width / 2 - label.length() * 3 + r.nextInt(60) - 30,
                    42,
                    Pal.mix(scheme.accent(), scheme.wall()[1], .45));
    }

    private void warningStripes(Painter p, int x) {
        for (int i = 0; i < 18; i++)
            for (int y = 0; y < 5; y++)
                p.px(
                        x + i,
                        62 + y,
                        ((i + y) / 3) % 2 == 0
                                ? Pal.mix(scheme.accent(), scheme.wall()[1], .5)
                                : scheme.wall()[0]);
    }

    private static String themeLabel(RoomTheme theme) {
        return switch (theme) {
            case TORPEDO -> "TORPEDO";
            case REACTOR -> "GEFAHR";
            case MEDBAY -> "SANITÄT";
            case BRIDGE -> "BRÜCKE";
            case WORKSHOP -> "WERKSTATT";
            case LAB -> "LABOR";
            case SECURITY -> "ZUTRITT";
            case BALLAST -> "BALLAST";
            case GALLEY -> "KOMBÜSE";
            case BOILER -> "KESSEL";
            case GENERATOR -> "HOCHSPANNUNG";
            case ARCHIVE -> "ARCHIV";
            case CRYO -> "KRYO";
            case ARMORY -> "WAFFEN";
            default -> null;
        };
    }

    private static String sectorCode(int sector) {
        return switch (sector) {
            case 0 -> "HK";
            case 1 -> "MD";
            case 2 -> "FD";
            default -> "KD";
        };
    }

    void grime(Painter p, Random r, RoomPlan plan) {
        int count = width * 3;
        for (int i = 0; i < count; i++) {
            int x = r.nextInt(width), y = 26 + r.nextInt(FLOOR - 26);
            int c = p.get(x, y);
            if (c >>> 24 == 0) continue;
            p.px(x, y, Pal.shade(c, .82));
        }
        if (plan.sector() == 0 || plan.theme() == RoomTheme.BALLAST) {
            for (int i = 0; i < width / 10; i++) {
                int x = r.nextInt(width), y = 40 + r.nextInt(100), len = 6 + r.nextInt(24);
                for (int k = 0; k < len; k++) {
                    int c = p.get(x, y + k);
                    if (c >>> 24 != 0)
                        p.px(x, y + k, Pal.mix(c, Pal.RUST_2, .45 * (1 - k / (double) len)));
                }
            }
        }
        if (plan.sector() == 2) {
            for (int i = 0; i < width / 14; i++) {
                int x = r.nextInt(width), y = 140 + r.nextInt(46);
                for (int k = 0; k < 5; k++)
                    p.px(
                            x + r.nextInt(5),
                            y - r.nextInt(8),
                            r.nextBoolean() ? Pal.GREEN_2 : Pal.GREEN_1);
            }
        }
    }

    void foregroundLayer(Random r, RoomPlan plan) {
        int w = (int) (width * 1.3) + 200;
        for (int x = r.nextInt(120); x < w; x += 160 + r.nextInt(180)) {
            int kind = r.nextInt(9);
            if (kind > 4) kind = kind == 5 ? 0 : kind == 6 ? 4 : kind == 7 ? 2 : 0;
            foreground.add(new Foreground(kind, x, 10 + r.nextInt(20)));
        }
        if (plan.theme() == RoomTheme.ENGINE || plan.theme() == RoomTheme.PUMPS)
            for (int x = 60; x < w; x += 220) foreground.add(new Foreground(3, x, 30));
    }
}
