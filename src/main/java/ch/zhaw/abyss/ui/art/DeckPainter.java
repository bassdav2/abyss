package ch.zhaw.abyss.ui.art;

import static ch.zhaw.abyss.ui.art.RoomArt.FLOOR;
import static ch.zhaw.abyss.ui.art.RoomArt.HEIGHT;
import static ch.zhaw.abyss.ui.art.RoomArt.PX;

import ch.zhaw.abyss.domain.Platform;
import ch.zhaw.abyss.ui.art.RoomArt.Light;
import ch.zhaw.abyss.ui.art.RoomArt.Prop;
import ch.zhaw.abyss.ui.art.RoomArt.PropKind;

import java.util.List;
import java.util.Random;

/**
 * Malt das Deck eines Raums: Bodengitter, Unterdeck mit Bilge und die Laufstege, je als einzelnen
 * Malschritt.
 *
 * <p>Muster: Pure Fabrication (aus {@link RoomArtBuilder} gelöst), Mitspieler {@link RoomCanvas}.
 */
final class DeckPainter {
    private final RoomCanvas canvas;
    private final RoomScheme scheme;
    private final int width;
    private final List<Light> lights;
    private final List<Prop> props;

    DeckPainter(RoomCanvas canvas) {
        this.canvas = canvas;
        scheme = canvas.scheme();
        width = canvas.width();
        lights = canvas.lights();
        props = canvas.props();
    }

    void floor(Painter p, Random r) {
        grating(p, r);
        canvas.pipe(FLOOR + 30, 4, RoomScheme.ramp(Pal.shade(scheme.pipe()[2], .6)), false);
        canvas.pipe(FLOOR + 48, 2, RoomScheme.ramp(Pal.shade(scheme.pipe()[2], .5)), false);
        // Bilge: trübes Wasser im Unterdeck, nach unten dunkler
        int bilge = FLOOR + 60;
        for (int y = bilge; y < HEIGHT; y++) {
            double t = (y - bilge) / (double) (HEIGHT - bilge);
            int c = Pal.mix(Pal.mix(scheme.accent(), Pal.INK, .78), Pal.INK, Math.min(1, t * 1.4));
            p.rect(0, y, width, 1, c);
        }
        for (int x = r.nextInt(20); x < width; x += 14 + r.nextInt(18))
            p.rect(
                    x,
                    bilge + 3 + r.nextInt(8),
                    4 + r.nextInt(8),
                    1,
                    Pal.mix(scheme.accent(), Pal.INK, .6));
        underfloorLamps(p, r);
        for (int x = r.nextInt(80); x < width; x += 90 + r.nextInt(80))
            props.add(new Prop(PropKind.WATER, x, bilge, 40 + r.nextInt(40), 6, scheme.accent()));
    }

    private void grating(Painter p, Random r) {
        int[] f = scheme.floor();
        p.rect(0, FLOOR, width, 2, f[4]);
        p.rect(0, FLOOR + 2, width, 1, f[3]);
        p.rect(0, FLOOR + 3, width, 8, f[2]);
        for (int x = 0; x < width; x += 4) {
            p.rect(x + 1, FLOOR + 4, 2, 5, f[0]);
        }
        p.rect(0, FLOOR + 10, width, 1, f[1]);
        p.rect(0, FLOOR + 11, width, HEIGHT - FLOOR - 11, Pal.INK);
        for (int x = r.nextInt(30); x < width; x += 40 + r.nextInt(20)) {
            p.rect(x, FLOOR + 11, 6, HEIGHT - FLOOR - 11, f[0]);
            p.rect(x, FLOOR + 11, 1, HEIGHT - FLOOR - 11, f[1]);
            for (int k = 0; k < 6; k++) p.px(x + k, FLOOR + 12 + k, f[1]);
        }
    }

    private void underfloorLamps(Painter p, Random r) {
        // Unterflurlampen machen Rohre und Streben sichtbar
        for (int x = 60 + r.nextInt(60); x < width - 20; x += 150 + r.nextInt(70)) {
            p.rect(x - 3, FLOOR + 12, 7, 2, Pal.STEEL_2);
            p.rect(x - 2, FLOOR + 14, 5, 3, Pal.STEEL_1);
            p.light(x, FLOOR + 15, scheme.accent());
            p.light(x - 1, FLOOR + 15, Pal.mix(scheme.accent(), Pal.INK, .3));
            lights.add(new Light(x, FLOOR + 18, 48, scheme.accent(), .42, 2));
        }
    }

    void catwalk(Painter p, Platform platform, Random r) {
        int x0 = (int) Math.round(platform.x() * PX), x1 = (int) Math.round(platform.right() * PX);
        int y = (int) Math.round(platform.y() * PX);
        int[] f = scheme.floor();
        // Geländer liegt hinter der Spielebene
        p.rect(x0, y - 10, x1 - x0, 1, scheme.pipe()[3]);
        p.rect(x0, y - 9, x1 - x0, 1, scheme.pipe()[0]);
        p.rect(x0, y - 5, x1 - x0, 1, scheme.pipe()[1]);
        for (int x = x0 + 2; x < x1; x += 12) p.rect(x, y - 10, 2, 10, scheme.pipe()[1]);
        p.rect(x0, y, x1 - x0, 1, f[4]);
        p.rect(x0, y + 1, x1 - x0, 3, f[2]);
        for (int x = x0 + 1; x < x1 - 1; x += 3) p.px(x, y + 2, f[0]);
        p.rect(x0, y + 4, x1 - x0, 1, f[0]);
        // Stützen zum Boden oder Ketten zur Decke
        if (y < FLOOR - 70) {
            for (int x : new int[] {x0 + 4, x1 - 6}) {
                for (int yy = 26; yy < y; yy += 3) {
                    p.px(x, yy, Pal.STEEL_3);
                    p.px(x + 1, yy + 1, Pal.STEEL_2);
                }
            }
        } else {
            for (int x : new int[] {x0 + 6, x1 - 9}) {
                p.rect(x, y + 5, 3, FLOOR - y - 5, scheme.rib()[1]);
                p.rect(x, y + 5, 1, FLOOR - y - 5, scheme.rib()[3]);
            }
            for (int k = 0; k < Math.min(20, FLOOR - y - 6); k++)
                p.px(x0 + 9 + k, y + 5 + k, scheme.rib()[0]);
        }
    }
}
