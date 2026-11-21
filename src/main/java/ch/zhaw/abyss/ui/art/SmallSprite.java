package ch.zhaw.abyss.ui.art;

import java.util.List;

/**
 * Eine kleine Grafik für Beute oder Geschosse, die über ihren Namen gefunden wird.
 *
 * <p>Zeichnungsdaten: Leinwand 20 x 12 Pixel, Ursprung oben links.
 *
 * <p>Muster: Strategie (je Grafik eine konkrete {@link Drawing}), Mitspieler {@link PropArt}.
 *
 * @param name Name, unter dem ein Aufrufer die Grafik bestellt
 * @param drawing Zeichnung der Grafik
 */
record SmallSprite(String name, Drawing drawing) {
    /** Dunkle Stufe der Kryokugel. */
    private static final int CRYO_DEEP = 0xFF2A5A8A;

    /** Helle Stufe der Kryokugel, Reifblau. */
    private static final int CRYO_FROST = 0xFF8AC0F0;

    /**
     * Alle kleinen Grafiken in Suchreihenfolge; {@code scrap0} und {@code scrap1} sowie {@code
     * drone0} und {@code drone1} sind je zwei Bilder derselben Zeichnung.
     */
    private static final List<SmallSprite> ALL =
            List.of(
                    new SmallSprite("scrap0", p -> scrap(p, false)),
                    new SmallSprite("scrap1", p -> scrap(p, true)),
                    new SmallSprite("health", SmallSprite::health),
                    new SmallSprite("energy", SmallSprite::energy),
                    new SmallSprite("core", SmallSprite::core),
                    new SmallSprite("harpoon", SmallSprite::harpoon),
                    new SmallSprite("eharpoon", SmallSprite::eharpoon),
                    new SmallSprite("torpedo", SmallSprite::torpedo),
                    new SmallSprite("mine", SmallSprite::mine),
                    new SmallSprite("cryo", SmallSprite::cryo),
                    new SmallSprite("drone0", p -> drone(p, true)),
                    new SmallSprite("drone1", p -> drone(p, false)));

    /**
     * Sucht die Zeichnung zu einem Namen; der erste Eintrag mit diesem Namen gewinnt.
     *
     * @param name gesuchter Name; bei {@code null} fliegt eine {@link NullPointerException}
     * @param fallback Zeichnung für einen unbekannten Namen
     * @return Zeichnung des Eintrags, sonst {@code fallback}
     */
    static Drawing drawingFor(String name, Drawing fallback) {
        for (SmallSprite entry : ALL) if (name.equals(entry.name)) return entry.drawing;
        return fallback;
    }

    /**
     * Schrottstück als Zahnrad mit vier Zacken.
     *
     * @param p Leinwand
     * @param turn {@code true}: Zacken auf den Achsen, {@code false}: Zacken schräg
     */
    private static void scrap(Painter p, boolean turn) {
        p.ellipse(10, 6, 3, 3, Pal.RUST_4);
        if (turn) {
            p.px(10, 2, Pal.RUST_5);
            p.px(10, 10, Pal.RUST_3);
            p.px(6, 6, Pal.RUST_3);
            p.px(14, 6, Pal.RUST_5);
        } else {
            p.px(7, 3, Pal.RUST_5);
            p.px(13, 3, Pal.RUST_5);
            p.px(7, 9, Pal.RUST_3);
            p.px(13, 9, Pal.RUST_3);
        }
        p.px(10, 6, Pal.INK);
        p.light(9, 5, Pal.RUST_7);
    }

    private static void health(Painter p) {
        p.lightRect(9, 3, 2, 6, Pal.GREEN_5);
        p.lightRect(7, 5, 6, 2, Pal.GREEN_5);
        p.px(10, 4, Pal.WHITE);
    }

    private static void energy(Painter p) {
        int[][] pts = {{11, 2}, {10, 3}, {9, 4}, {8, 5}, {10, 5}, {11, 5}, {10, 6}, {9, 7}, {8, 8}};
        for (int[] pt : pts) p.light(pt[0], pt[1], Pal.TEAL_5);
    }

    private static void core(Painter p) {
        p.poly(new double[] {10, 14, 10, 6}, new double[] {1, 6, 11, 6}, Pal.TEAL_3);
        p.light(10, 4, Pal.TEAL_6);
        p.light(10, 5, Pal.WHITE);
        p.light(9, 6, Pal.TEAL_5);
    }

    private static void harpoon(Painter p) {
        p.rect(2, 5, 13, 1, Pal.STEEL_5);
        p.rect(2, 6, 13, 1, Pal.STEEL_3);
        p.poly(new double[] {14, 19, 14}, new double[] {3, 6, 9}, Pal.STEEL_7);
        p.rect(1, 4, 2, 4, Pal.RUST_4);
    }

    private static void eharpoon(Painter p) {
        p.rect(1, 5, 14, 2, Pal.RUST_2);
        p.poly(new double[] {14, 19, 14}, new double[] {2, 6, 10}, Pal.RED_3);
        p.light(17, 6, Pal.RED_4);
    }

    private static void torpedo(Painter p) {
        p.rect(4, 4, 11, 4, Pal.STEEL_5);
        p.rect(4, 4, 11, 1, Pal.STEEL_7);
        p.ellipse(15, 6, 2.5, 2, Pal.RED_3);
        p.rect(2, 3, 2, 6, Pal.STEEL_3);
        p.light(16, 5, Pal.RED_4);
    }

    private static void mine(Painter p) {
        p.sphere(10, 7, 4, 3.5, Ramps.STEEL_1_2_4_5);
        p.px(6, 4, Pal.STEEL_4);
        p.px(14, 4, Pal.STEEL_4);
        p.px(10, 2, Pal.STEEL_4);
    }

    private static void cryo(Painter p) {
        p.sphere(10, 6, 3.5, 3.5, new int[] {CRYO_DEEP, Pal.CRYO_BLUE, CRYO_FROST, Pal.WHITE});
        p.light(10, 6, Pal.TEAL_6);
    }

    /**
     * Drohne mit Rotorblatt über dem Rumpf.
     *
     * @param p Leinwand
     * @param wide {@code true}: Rotor breit ausgestreckt, {@code false}: Rotor schmal
     */
    private static void drone(Painter p, boolean wide) {
        p.rect(wide ? 4 : 7, 1, wide ? 12 : 6, 1, Pal.STEEL_6);
        p.rect(9, 2, 2, 2, Pal.STEEL_3);
        p.sphere(10, 7, 4, 3.5, new int[] {Pal.RUST_2, Pal.RUST_4, Pal.RUST_5, Pal.RUST_7});
        p.light(12, 7, Pal.TEAL_5);
        p.light(13, 7, Pal.TEAL_6);
    }
}
