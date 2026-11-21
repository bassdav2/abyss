package ch.zhaw.abyss.ui.art;

import java.util.List;

/**
 * Ein Ressourcen- oder Raumsymbol, das über seinen Namen gefunden wird.
 *
 * <p>Zeichnungsdaten: Raster 16 x 16 Pixel, Ursprung oben links.
 *
 * <p>Muster: Strategie (je Symbol eine konkrete {@link Drawing}), Mitspieler {@link IconArt}.
 *
 * @param name Name, unter dem ein Aufrufer die Grafik bestellt
 * @param drawing Zeichnung der Grafik
 */
record Symbol(String name, Drawing drawing) {
    /** Zahl der Tempostreifen des Sprintsymbols. */
    private static final int DASH_STREAK_COUNT = 3;

    /** Alle Symbole in Suchreihenfolge; «combat» teilt die Zeichnung von «chest». */
    private static final List<Symbol> ALL =
            List.of(
                    new Symbol("scrap", Symbol::scrap),
                    new Symbol("core", Symbol::core),
                    new Symbol("kit", Symbol::kit),
                    new Symbol("heart", Symbol::heart),
                    new Symbol("energy", Symbol::energy),
                    new Symbol("dash", Symbol::dash),
                    new Symbol("lock", Symbol::lock),
                    new Symbol("skull", Symbol::skull),
                    new Symbol("chest", Symbol::chest),
                    new Symbol("combat", Symbol::chest),
                    new Symbol("elite", Symbol::elite),
                    new Symbol("boss", Symbol::boss),
                    new Symbol("shop", Symbol::shop),
                    new Symbol("shrine", Symbol::shrine),
                    new Symbol("workshop", Symbol::workshop),
                    new Symbol("cache", Symbol::cache));

    /**
     * Sucht die Zeichnung zu einem Namen; der erste Eintrag mit diesem Namen gewinnt.
     *
     * @param name gesuchter Name; bei {@code null} fliegt eine {@link NullPointerException}
     * @param fallback Zeichnung für einen unbekannten Namen
     * @return Zeichnung des Eintrags, sonst {@code fallback}
     */
    static Drawing drawingFor(String name, Drawing fallback) {
        for (Symbol entry : ALL) if (name.equals(entry.name)) return entry.drawing;
        return fallback;
    }

    private static void scrap(Painter p) {
        IconMotifs.gear(p, 8, 8, 5, IconMotifs.ramp(Pal.RUST_4));
        p.ellipse(8, 8, 1.5, 1.5, Pal.INK);
    }

    private static void core(Painter p) {
        p.poly(new double[] {8, 13, 8, 3}, new double[] {2, 8, 14, 8}, Pal.TEAL_3);
        p.poly(new double[] {8, 11, 8, 5}, new double[] {4, 8, 12, 8}, Pal.TEAL_5);
        p.light(8, 7, Pal.WHITE);
    }

    private static void kit(Painter p) {
        p.box(3, 4, 10, 9, IconMotifs.ramp(Pal.RED_2));
        p.rect(6, 2, 4, 2, Pal.STEEL_4);
        p.rect(7, 6, 2, 5, Pal.BONE);
        p.rect(5, 7, 6, 2, Pal.BONE);
    }

    private static void heart(Painter p) {
        IconMotifs.heart(p, Pal.RED_3, Pal.RED_5);
    }

    private static void energy(Painter p) {
        IconMotifs.bolt(p, 8, 2, Pal.TEAL_5);
    }

    private static void dash(Painter p) {
        for (int i = 0; i < DASH_STREAK_COUNT; i++)
            p.thick(2 + i * 2, 5 + i * 3, 10 + i, 5 + i * 3, 1.5, Pal.STEEL_6);
        p.poly(new double[] {10, 15, 10}, new double[] {3, 8, 13}, Pal.TEAL_4);
    }

    private static void lock(Painter p) {
        p.box(3, 7, 10, 8, IconMotifs.ramp(Pal.STEEL_4));
        p.thick(5, 7, 5, 3, 2, Pal.STEEL_5);
        p.thick(11, 7, 11, 3, 2, Pal.STEEL_5);
        p.thick(5, 3, 11, 3, 2, Pal.STEEL_5);
        p.rect(7, 10, 2, 3, Pal.INK);
    }

    private static void skull(Painter p) {
        p.sphere(8, 7, 5.5, 5, IconMotifs.ramp(Pal.BONE));
        p.rect(5, 11, 6, 3, Pal.PAPER);
        p.rect(5, 6, 2, 2, Pal.INK);
        p.rect(9, 6, 2, 2, Pal.INK);
    }

    private static void chest(Painter p) {
        p.box(2, 6, 12, 8, IconMotifs.ramp(Pal.RUST_3));
        p.box(2, 3, 12, 4, IconMotifs.ramp(Pal.RUST_4));
        p.rect(7, 6, 2, 3, Pal.RUST_6);
    }

    private static void elite(Painter p) {
        p.poly(
                new double[] {2, 5, 8, 11, 14, 12, 4},
                new double[] {5, 9, 3, 9, 5, 13, 13},
                Pal.RUST_5);
        p.light(8, 5, Pal.RED_4);
    }

    private static void boss(Painter p) {
        p.sphere(8, 8, 6, 6, IconMotifs.ramp(Pal.RED_2));
        p.light(6, 7, Pal.RUST_7);
        p.light(10, 7, Pal.RUST_7);
        p.rect(5, 11, 6, 1, Pal.INK);
    }

    private static void shop(Painter p) {
        IconMotifs.gear(p, 8, 8, 5, IconMotifs.ramp(Pal.RUST_5));
        p.rect(7, 4, 2, 8, Pal.INK);
    }

    private static void shrine(Painter p) {
        p.rect(7, 2, 2, 12, Pal.VIOLET_3);
        p.rect(4, 5, 8, 2, Pal.VIOLET_3);
        p.light(8, 5, Pal.VIOLET_5);
    }

    private static void workshop(Painter p) {
        p.thick(3, 13, 11, 5, 2, Pal.STEEL_5);
        p.rect(9, 2, 5, 3, Pal.STEEL_6);
        p.thick(3, 4, 12, 13, 2, Pal.RUST_4);
    }

    private static void cache(Painter p) {
        p.box(3, 4, 10, 10, IconMotifs.ramp(Pal.GREEN_2));
        p.rect(7, 6, 2, 6, Pal.BONE);
        p.rect(5, 8, 6, 2, Pal.BONE);
    }
}
