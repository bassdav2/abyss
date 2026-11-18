package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.ui.art.Pal;

import java.util.ArrayList;
import java.util.List;

/**
 * Teil des Golden-Master-Ziels «Pixelebene»: die gemeinsame Palette. Die Farbrampen stehen im
 * Klartext, die Farbfunktionen (Regenbogenfarbe, Aufhellen, Mischen, Rampe aus einer Grundfarbe)
 * als Hash über ein festes Gitter von Eingaben und mit einzelnen Werten im Klartext. Nur
 * Grundrechenarten und Rundung, also portabel.
 */
final class PixelGoldenPalette {
    /** Gruppe der Zeilen zur Palette. */
    private static final String GROUP = "palette";

    /** Farbtöne der Regenbogenprobe: unter 0, die Grenzen der sechs Abschnitte, über 1. */
    private static final double[] HUES = {
        -1.25, -.5, -1 / 12.0, 0, 1 / 12.0, 1 / 6.0, .25, 1 / 3.0, .5, 2 / 3.0, .75, 5 / 6.0, .999,
        1, 1.5, 2.2
    };

    /** Sättigungen der Regenbogenprobe. */
    private static final double[] SATURATIONS = {0, .3, .62, 1};

    /** Faktoren der Aufhellprobe: Schwarz, die Stufen der Raumrampen, unverändert, Überlauf. */
    private static final double[] SHADES = {0, .55, .78, .9, 1, 1.25, 1.5, 1.55, 3};

    /** Anteile der Mischprobe von der Ausgangs- bis zur Zielfarbe. */
    private static final double[] SHARES = {0, .06, .15, .25, .3, .35, .5, .55, .6, 1};

    /** Grundfarben der Proben: Anzugfarben, Palettenfarben, Schwarz, Weiss, halbe Deckkraft. */
    private static final int[] BASES = {
        0xFFE0A526,
        0xFF43345E,
        Pal.RUST_4,
        Pal.STEEL_5,
        Pal.TEAL_3,
        Pal.GREEN_3,
        0xFF000000,
        0xFFFFFFFF,
        0x80C07426
    };

    private PixelGoldenPalette() {}

    /**
     * @return alle Zeilen zur Palette
     */
    static List<String> lines() {
        var lines = new ArrayList<String>();
        lines.addAll(ramps());
        lines.add(prismLine());
        lines.add(GROUP + " regenbogen-standard " + standardPrism());
        lines.add(shadeLine());
        lines.add(mixLine());
        for (int base : BASES)
            lines.add(
                    GROUP
                            + " rampe-aus "
                            + ArtGoldenSprites.colorText(base)
                            + " "
                            + colors(Pal.ramp(base)));
        return lines;
    }

    private static List<String> ramps() {
        var lines = new ArrayList<>(metalRamps());
        lines.addAll(glowRamps());
        lines.add(ramp("hell", Pal.BONE, Pal.PAPER, Pal.WHITE, Pal.MYTHIC));
        return lines;
    }

    private static List<String> metalRamps() {
        return List.of(
                ramp("tinte", Pal.OUTLINE, Pal.INK),
                ramp("tiefe", Pal.NIGHT, Pal.DEEP, Pal.ABYSS, Pal.DUSK, Pal.SEA, Pal.TIDE),
                ramp(
                        "stahl",
                        Pal.STEEL_0,
                        Pal.STEEL_1,
                        Pal.STEEL_2,
                        Pal.STEEL_3,
                        Pal.STEEL_4,
                        Pal.STEEL_5,
                        Pal.STEEL_6,
                        Pal.STEEL_7),
                ramp(
                        "rost",
                        Pal.RUST_0,
                        Pal.RUST_1,
                        Pal.RUST_2,
                        Pal.RUST_3,
                        Pal.RUST_4,
                        Pal.RUST_5,
                        Pal.RUST_6,
                        Pal.RUST_7));
    }

    private static List<String> glowRamps() {
        return List.of(
                ramp(
                        "tuerkis",
                        Pal.TEAL_0,
                        Pal.TEAL_1,
                        Pal.TEAL_2,
                        Pal.TEAL_3,
                        Pal.TEAL_4,
                        Pal.TEAL_5,
                        Pal.TEAL_6),
                ramp("rot", Pal.RED_0, Pal.RED_1, Pal.RED_2, Pal.RED_3, Pal.RED_4, Pal.RED_5),
                ramp(
                        "gruen",
                        Pal.GREEN_0,
                        Pal.GREEN_1,
                        Pal.GREEN_2,
                        Pal.GREEN_3,
                        Pal.GREEN_4,
                        Pal.GREEN_5),
                ramp(
                        "violett",
                        Pal.VIOLET_0,
                        Pal.VIOLET_1,
                        Pal.VIOLET_2,
                        Pal.VIOLET_3,
                        Pal.VIOLET_4,
                        Pal.VIOLET_5));
    }

    private static String ramp(String name, int... colors) {
        return GROUP + " farben " + name + " " + colors(colors);
    }

    private static String colors(int[] colors) {
        var texts = new ArrayList<String>();
        for (int color : colors) texts.add(ArtGoldenSprites.colorText(color));
        return String.join(" ", texts);
    }

    private static String prismLine() {
        var hash = new Hash64();
        for (double hue : HUES)
            for (double saturation : SATURATIONS) hash.add(Pal.prism(hue, saturation));
        return GROUP + " regenbogen " + hash.hex();
    }

    private static String standardPrism() {
        var texts = new int[HUES.length];
        for (int index = 0; index < HUES.length; index++) texts[index] = Pal.prism(HUES[index]);
        return colors(texts);
    }

    private static String shadeLine() {
        var hash = new Hash64();
        for (int base : BASES) for (double factor : SHADES) hash.add(Pal.shade(base, factor));
        return GROUP
                + " aufhellen "
                + hash.hex()
                + " beispiele "
                + colors(
                        new int[] {
                            Pal.shade(Pal.RUST_4, .55),
                            Pal.shade(Pal.RUST_4, 1.25),
                            Pal.shade(0x80C07426, 3)
                        });
    }

    private static String mixLine() {
        var hash = new Hash64();
        for (int from : BASES)
            for (int to : BASES) for (double share : SHARES) hash.add(Pal.mix(from, to, share));
        return GROUP
                + " mischen "
                + hash.hex()
                + " beispiele "
                + colors(
                        new int[] {
                            Pal.mix(Pal.RUST_4, Pal.TEAL_3, .25),
                            Pal.mix(0x80C07426, Pal.WHITE, .5),
                            Pal.mix(Pal.BONE, Pal.TEAL_5, 1)
                        });
    }
}
