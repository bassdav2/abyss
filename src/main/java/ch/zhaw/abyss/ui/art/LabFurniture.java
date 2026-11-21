package ch.zhaw.abyss.ui.art;

import static ch.zhaw.abyss.ui.art.RoomArt.FLOOR;

import ch.zhaw.abyss.ui.art.RoomArt.Light;
import ch.zhaw.abyss.ui.art.RoomArt.Prop;
import ch.zhaw.abyss.ui.art.RoomArt.PropKind;

import java.util.List;
import java.util.Random;

/**
 * Labormöbel eines Raums: Kryokapsel, Becken, Labortisch und Pflanzbeet; jedes Möbel malt sich an
 * eine Stelle und liefert seine belegte Breite.
 *
 * <p>Zeichnungsdaten: Koordinaten in Pixeln des Raumstreifens, Ursprung oben links.
 *
 * <p>Muster: Pure Fabrication (aus {@link RoomDecor} gelöst), Mitspieler {@link RoomCanvas}.
 */
final class LabFurniture {
    /** Grundfarbe des Glases einer Kryokapsel. */
    private static final int POD_GLASS = 0xFF1E3A48;

    /** Farbe der beleuchteten Glaskante und des Schimmers einer Kryokapsel. */
    private static final int POD_FROST_LIGHT = 0xFFB4E8F4;

    /** Farbe der Schattenkante des Glases einer Kryokapsel. */
    private static final int POD_GLASS_SHADOW = 0xFF2A5A6A;

    /** Farbe des Schläfers in einer Kryokapsel. */
    private static final int POD_SLEEPER = 0xFF2E4A58;

    /** Farbe eines Reifkorns am Fuss einer Kryokapsel. */
    private static final int POD_FROST_SPECK = 0xFFDCF4FA;

    /** Höhe des Sockels einer Kryokapsel in Pixeln. */
    private static final int POD_BASE_PX = 6;

    /** Anzahl der Reifkörner am Fuss einer Kryokapsel. */
    private static final int FROST_SPECK_COUNT = 8;

    /** Spielraum der Höhe eines Reifkorns über dem Sockel in Pixeln. */
    private static final int FROST_SPECK_HEIGHT_RANGE_PX = 8;

    /** Radius des Lichts einer Kryokapsel in Pixeln. */
    private static final int POD_LIGHT_RADIUS_PX = 40;

    /** Helligkeit des Lichts einer Kryokapsel. */
    private static final double POD_LIGHT_INTENSITY = .5;

    /** Wie weit der Sockel die Kryokapsel verbreitert, in Pixeln. */
    private static final int POD_BASE_OVERHANG_PX = 2;

    /** Anteil Tinte in der Grundfarbe der Flüssigkeit eines Beckens. */
    private static final double TANK_LIQUID_DARKEN_SHARE = .72;

    /** Anteil Weiss in der Lichtkante eines Beckens. */
    private static final double TANK_GLINT_SHARE = .2;

    /** Anteil Tinte in der Schattenkante eines Beckens. */
    private static final double TANK_SHADOW_SHARE = .5;

    /** Anteil Tinte in der Farbe des Wesens im Becken. */
    private static final double CREATURE_DARKEN_SHARE = .45;

    /** Anteil Weiss im leuchtenden Auge des Wesens im Becken. */
    private static final double CREATURE_EYE_SHARE = .5;

    /** Höhe des Sockels eines Beckens in Pixeln. */
    private static final int TANK_FOOT_PX = 8;

    /** Radius des Lichts eines Beckens in Pixeln. */
    private static final int TANK_LIGHT_RADIUS_PX = 50;

    /** Helligkeit des Lichts eines Beckens. */
    private static final double TANK_LIGHT_INTENSITY = .55;

    /** Wie weit Sockel und Deckel das Becken verbreitern, in Pixeln. */
    private static final int TANK_FOOT_OVERHANG_PX = 4;

    /** Anzahl der Glasröhrchen auf dem Labortisch. */
    private static final int VIAL_COUNT = 4;

    /** Anzahl der Leuchtfarben, aus denen je Röhrchen gezogen wird. */
    private static final int VIAL_COLOR_COUNT = 4;

    /** Belegte Breite des Labortischs in Pixeln. */
    private static final int LAB_BENCH_WIDTH_PX = 42;

    /** Farbe der Erde im Pflanzbeet. */
    private static final int PLANTER_SOIL = 0xFF2A1A10;

    /** Anzahl der Triebe im Pflanzbeet. */
    private static final int SPROUT_COUNT = 9;

    /** Kleinste Höhe eines Triebs in Pixeln. */
    private static final int SPROUT_MIN_HEIGHT_PX = 10;

    /** Spielraum der Höhe eines Triebs in Pixeln. */
    private static final int SPROUT_HEIGHT_RANGE_PX = 16;

    /** Phasenschritt der Wellenform eines Triebs je Pixel Höhe in Bogenmass. */
    private static final double SPROUT_WAVE_RADIANS_PER_PX = .5;

    /** Seitlicher Ausschlag der Wellenform eines Triebs in Pixeln. */
    private static final double SPROUT_SWAY_PX = 1.2;

    /** Periode der helleren Pixel entlang eines Triebs in Pixeln. */
    private static final int LEAF_COLOR_PERIOD_PX = 3;

    /** Periode der Blätter entlang eines Triebs in Pixeln. */
    private static final int LEAF_PERIOD_PX = 4;

    /** Lage eines Blatts innerhalb seiner Periode in Pixeln. */
    private static final int LEAF_PHASE_PX = 2;

    /** Ein Trieb von so vielen trägt eine leuchtende Blüte. */
    private static final int BLOSSOM_ODDS = 3;

    /** Radius des Pflanzenlichts über dem Beet in Pixeln. */
    private static final int GROW_LIGHT_RADIUS_PX = 50;

    /** Helligkeit des Pflanzenlichts über dem Beet. */
    private static final double GROW_LIGHT_INTENSITY = .7;

    private final List<Light> lights;
    private final List<Prop> props;

    /**
     * Übernimmt die Listen für Lichter und animierte Elemente aus dem Malkontext.
     *
     * @param canvas Malkontext des Raumbilds
     */
    LabFurniture(RoomCanvas canvas) {
        lights = canvas.lights();
        props = canvas.props();
    }

    /**
     * Malt eine Kryokapsel mit Schläfer und Reif und meldet Blasen und Licht; zieht je Reifkorn
     * erst die Spalte, dann die Höhe.
     *
     * @param p Leinwand
     * @param x linke Kante in Pixeln des Streifens
     * @param r Malstrom des Raumbilds
     * @return belegte Breite in Pixeln
     */
    int cryoPod(Painter p, int x, Random r) {
        int w = 22, h = 52;
        p.box(x - 1, FLOOR - 6, w + 2, 6, new int[] {Pal.STEEL_1, Pal.STEEL_3, Pal.STEEL_5});
        p.rect(x, FLOOR - h, w, h - 6, POD_GLASS);
        for (int y = FLOOR - h; y < FLOOR - POD_BASE_PX; y++) {
            p.px(x + 1, y, POD_FROST_LIGHT);
            p.px(x + w - 2, y, POD_GLASS_SHADOW);
        }
        p.ellipse(x + w / 2.0, FLOOR - h / 2.0 - 2, 5, 12, POD_SLEEPER);
        p.light(x + w / 2 + 1, FLOOR - h / 2 - 10, Pal.TEAL_6);
        for (int k = 0; k < FROST_SPECK_COUNT; k++)
            p.px(
                    x + r.nextInt(w),
                    FLOOR - 7 - r.nextInt(FROST_SPECK_HEIGHT_RANGE_PX),
                    POD_FROST_SPECK);
        p.rect(x - 1, FLOOR - h - 4, w + 2, 4, Pal.STEEL_4);
        props.add(new Prop(PropKind.TANK, x, FLOOR - h, w, h - 8, POD_FROST_LIGHT));
        lights.add(
                new Light(
                        x + w / 2,
                        FLOOR - h / 2,
                        POD_LIGHT_RADIUS_PX,
                        Pal.TEAL_6,
                        POD_LIGHT_INTENSITY,
                        RoomArt.FLICKER_PULSING));
        return w + POD_BASE_OVERHANG_PX;
    }

    /**
     * Malt ein Becken mit Flüssigkeit, auf Wunsch mit Wesen darin, und meldet Blasen und Licht;
     * zieht keinen Zufall.
     *
     * @param p Leinwand
     * @param x linke Kante in Pixeln des Streifens
     * @param liquid Farbe der Flüssigkeit (ARGB)
     * @param creature ob ein Wesen im Becken schwebt
     * @return belegte Breite in Pixeln
     */
    int tank(Painter p, int x, int liquid, boolean creature) {
        int w = 26, h = 58;
        p.box(x - 2, FLOOR - 8, w + 4, 8, new int[] {Pal.STEEL_1, Pal.STEEL_3, Pal.STEEL_4});
        p.box(x - 2, FLOOR - h - 6, w + 4, 6, new int[] {Pal.STEEL_1, Pal.STEEL_3, Pal.STEEL_4});
        p.rect(x, FLOOR - h, w, h - 8, Pal.mix(liquid, Pal.INK, TANK_LIQUID_DARKEN_SHARE));
        for (int y = FLOOR - h; y < FLOOR - TANK_FOOT_PX; y++) {
            p.px(x + 2, y, Pal.mix(liquid, Pal.WHITE, TANK_GLINT_SHARE));
            p.px(x + w - 3, y, Pal.mix(liquid, Pal.INK, TANK_SHADOW_SHARE));
        }
        if (creature) {
            p.ellipse(
                    x + w / 2.0,
                    FLOOR - h / 2.0 - 4,
                    6,
                    8,
                    Pal.mix(liquid, Pal.INK, CREATURE_DARKEN_SHARE));
            p.light(
                    x + w / 2 + 2,
                    FLOOR - h / 2 - 7,
                    Pal.mix(liquid, Pal.WHITE, CREATURE_EYE_SHARE));
        }
        props.add(new Prop(PropKind.TANK, x, FLOOR - h, w, h - 8, liquid));
        lights.add(
                new Light(
                        x + w / 2,
                        FLOOR - h / 2,
                        TANK_LIGHT_RADIUS_PX,
                        liquid,
                        TANK_LIGHT_INTENSITY,
                        RoomArt.FLICKER_PULSING));
        return w + TANK_FOOT_OVERHANG_PX;
    }

    /**
     * Malt einen Labortisch mit leuchtenden Glasröhrchen; zieht je Röhrchen seine Farbe.
     *
     * @param p Leinwand
     * @param x linke Kante in Pixeln des Streifens
     * @param r Malstrom des Raumbilds
     * @return belegte Breite in Pixeln
     */
    int labBench(Painter p, int x, Random r) {
        p.rect(x, FLOOR - 18, 42, 3, Pal.PAPER);
        p.rect(x, FLOOR - 15, 42, 15, Pal.STEEL_3);
        p.rect(x + 20, FLOOR - 15, 1, 15, Pal.STEEL_2);
        for (int i = 0; i < VIAL_COUNT; i++) {
            int vx = x + 3 + i * 9;
            int color =
                    new int[] {Pal.GREEN_4, Pal.VIOLET_4, Pal.TEAL_5, Pal.RUST_6}
                            [r.nextInt(VIAL_COLOR_COUNT)];
            p.rect(vx, FLOOR - 24, 3, 6, Pal.STEEL_6);
            p.light(vx + 1, FLOOR - 21, color);
            p.light(vx + 1, FLOOR - 20, color);
        }
        return LAB_BENCH_WIDTH_PX;
    }

    /**
     * Malt ein Pflanzbeet mit gewellten Trieben unter einer Pflanzenlampe und meldet deren Licht;
     * zieht je Trieb erst seine Höhe und nach dem Trieb, ob er eine Blüte trägt.
     *
     * @param p Leinwand
     * @param x linke Kante in Pixeln des Streifens
     * @param r Malstrom des Raumbilds
     * @return belegte Breite in Pixeln
     */
    int planter(Painter p, int x, Random r) {
        int w = 40;
        p.box(x, FLOOR - 10, w, 10, new int[] {Pal.RUST_1, Pal.RUST_2, Pal.RUST_3});
        p.rect(x + 1, FLOOR - 11, w - 2, 2, PLANTER_SOIL);
        for (int i = 0; i < SPROUT_COUNT; i++) {
            int sx = x + 3 + i * 4, h = SPROUT_MIN_HEIGHT_PX + r.nextInt(SPROUT_HEIGHT_RANGE_PX);
            for (int k = 0; k < h; k++) {
                int px =
                        sx
                                + (int)
                                        Math.round(
                                                Math.sin(k * SPROUT_WAVE_RADIANS_PER_PX + i)
                                                        * SPROUT_SWAY_PX);
                p.px(px, FLOOR - 11 - k, k % LEAF_COLOR_PERIOD_PX == 0 ? Pal.GREEN_4 : Pal.GREEN_3);
                if (k % LEAF_PERIOD_PX == LEAF_PHASE_PX) p.px(px + 1, FLOOR - 11 - k, Pal.GREEN_2);
            }
            if (r.nextInt(BLOSSOM_ODDS) == 0) p.light(sx, FLOOR - 11 - h, Pal.VIOLET_4);
        }
        p.rect(x + 2, FLOOR - 58, w - 4, 3, Pal.STEEL_2);
        p.lightRect(x + 4, FLOOR - 55, w - 8, 1, Pal.VIOLET_4);
        lights.add(
                new Light(
                        x + w / 2,
                        FLOOR - 50,
                        GROW_LIGHT_RADIUS_PX,
                        Pal.VIOLET_4,
                        GROW_LIGHT_INTENSITY,
                        RoomArt.FLICKER_STEADY));
        return w;
    }
}
