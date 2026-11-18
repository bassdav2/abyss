package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.gui.Gui.Nav;
import ch.zhaw.abyss.ui.gui.Gui.Tone;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.PixelFont;
import ch.zhaw.abyss.ui.pixel.Sprite;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Probebildschirm für die Bedienelemente des Bordsystems: Tasten jeder Farbfamilie, Karten,
 * Wahlschalter, Regler, Kippschalter, Eingabefeld und eine blosse Fokusfläche in einer festen
 * Anordnung, dazu Texte, Flächen und Symbole. Ein fester Ablauf aus Pfeiltasten, Bestätigen,
 * Mausbewegungen, Klicks und getippten Zeichen wandert darüber. Jede Eingabe ergibt eine Zeile mit
 * dem Fokus danach, den ausgelösten Elementen und den Werten der Schalter. Danach wägt eine Reihe
 * knapper Duelle die Wertung der Richtungsnavigation ab ({@code waage}).
 *
 * <p>Weil die Namen der Elemente hier der Harness vergibt, steht die Fokusreihenfolge im Klartext
 * in den Sollwerten, unabhängig von den Namen, die die echten Bildschirme ihren Elementen geben.
 */
public final class ScreenWidgets {
    /** Breite des Probebildes in Pixeln, wie die Oberflächenebene des Spiels. */
    private static final int WIDTH = 960;

    /** Höhe des Probebildes in Pixeln, wie die Oberflächenebene des Spiels. */
    private static final int HEIGHT = 540;

    /** Dauer eines Bildes in Sekunden: 60 Bilder je Sekunde. */
    private static final double FRAME_SECONDS = 1.0 / 60;

    /** Hintergrundfarbe des Probebildes. */
    private static final int BACKGROUND = 0xFF101820;

    /** Bilder ohne Eingabe, über die die Schreibmarke des Eingabefelds einmal blinkt. */
    private static final int BLINK_FRAMES = 70;

    /** Waagrechte Mitte der Ausgangsfläche der Fokuswaage. */
    private static final int CENTER_X = WIDTH / 2;

    /** Senkrechte Mitte der Ausgangsfläche der Fokuswaage. */
    private static final int CENTER_Y = HEIGHT / 2;

    /** Kantenlänge der Ausgangsfläche und der gewöhnlichen Konkurrenten der Fokuswaage. */
    private static final int SIDE = 40;

    /** Ausdehnung eines breiten Konkurrenten quer zur Richtung. */
    private static final int WIDE_SIDE = 200;

    /** Name der Ausgangsfläche der Fokuswaage. */
    private static final String HOME = "mitte";

    /** Namen der Konkurrenten der Fokuswaage in der Reihenfolge des Zeichnens. */
    private static final String[] RIVAL_IDS = {"erste", "zweite"};

    /** Kantenlänge des Probesymbols in Pixeln. */
    private static final int ICON_SIZE = 4;

    /** Namen aller Elemente, die den Fokus tragen können, in der Reihenfolge des Zeichnens. */
    private static final String[] IDS = {
        "stahl",
        "messing",
        "tuerkis",
        "rot",
        "violett",
        "leise",
        "gesperrt",
        "gross",
        "karte1",
        "karte2",
        "karteGesperrt",
        "flaeche",
        "schalter",
        "regler",
        "kipp",
        "feld"
    };

    private final boolean pictures;
    private final PixelFont font = PixelFont.load();
    private final Gui gui = new Gui(font);
    private final Frame frame = new Frame(WIDTH, HEIGHT);
    private final Sprite icon = icon();
    private final List<String> lines = new ArrayList<>();
    private final List<String> fired = new ArrayList<>();
    private String preferred = "messing";
    private int selector;
    private double level = .5;
    private boolean toggle;
    private String field = "";
    private int confirmations;
    private int number;

    private ScreenWidgets(boolean pictures) {
        this.pictures = pictures;
        gui.onConfirm(() -> confirmations++);
    }

    /**
     * @param pictures {@code true} nimmt zu jeder Zeile den Hash des gezeichneten Bildes auf
     *     (Referenzstufe); {@code false} hält nur das Verhalten fest (portable Stufe)
     * @return eine Zeile je Eingabe
     */
    public static List<String> lines(boolean pictures) {
        var probe = new ScreenWidgets(pictures);
        probe.measurements();
        probe.keyboard();
        probe.mouse();
        probe.values();
        probe.typing();
        probe.edges();
        probe.sharedFrame();
        probe.focusRules();
        probe.focusScale();
        return probe.lines;
    }

    // ---------------------------------------------------------------------------------------------
    // Ablauf
    // ---------------------------------------------------------------------------------------------

    private void measurements() {
        gui.begin(frame, 0);
        String sample = "Der Abgrund erwacht: Halte 40 Sekunden durch, bis das Leck dicht ist.";
        lines.add(
                "masse breite="
                        + gui.width(sample)
                        + " breiteLeer="
                        + gui.width("")
                        + " passtGross="
                        + gui.fit(sample, 700, 2)
                        + "/"
                        + gui.fit(sample, 300, 2)
                        + " umbruch="
                        + gui.wrap(0, 0, 200, sample, Gui.TEXT, 9)
                        + "/"
                        + gui.wrap(0, 0, 200, sample, Gui.TEXT, 2)
                        + "/"
                        + gui.wrap(0, 0, 200, sample, Gui.TEXT, 2, 2)
                        + " zeile="
                        + Gui.LINE
                        + " kopf="
                        + Gui.HEADER);
        gui.end();
        gui.reset();
        var colours = new StringBuilder("farben");
        for (Tone tone : Tone.values())
            colours.append(' ').append(tone.name()).append('=').append(colour(tone.glow()));
        colours.append(" text=").append(colour(Gui.TEXT));
        colours.append(" gedaempft=").append(colour(Gui.MUTED));
        colours.append(" blass=").append(colour(Gui.DIM));
        lines.add(colours.toString());
    }

    /** Farbwert als acht Hexadezimalziffern (Deckkraft, Rot, Grün, Blau). */
    private static String colour(int argb) {
        return String.format(Locale.ROOT, "%08x", argb);
    }

    private void keyboard() {
        step("ohne-eingabe", () -> {});
        step("bestaetigen", gui::confirm);
        for (Nav direction : new Nav[] {Nav.RIGHT, Nav.RIGHT, Nav.RIGHT, Nav.RIGHT})
            step(label(direction), () -> gui.nav(direction));
        Nav[] tour = {
            Nav.DOWN, Nav.LEFT, Nav.LEFT, Nav.LEFT, Nav.DOWN, Nav.DOWN, Nav.RIGHT, Nav.DOWN,
            Nav.LEFT, Nav.UP, Nav.UP, Nav.RIGHT, Nav.RIGHT, Nav.UP, Nav.UP, Nav.LEFT, Nav.DOWN,
            Nav.DOWN, Nav.DOWN, Nav.DOWN, Nav.DOWN, Nav.DOWN, Nav.RIGHT, Nav.UP, Nav.RIGHT, Nav.UP
        };
        for (Nav direction : tour) {
            step(label(direction), () -> gui.nav(direction));
            step("bestaetigen", gui::confirm);
        }
    }

    private void mouse() {
        step("maus(330,205)", () -> gui.mouse(330, 205));
        step("bestaetigen", gui::confirm);
        click(110, 82);
        click(270, 122);
        click(530, 205);
        click(720, 205);
        click(900, 400);
        step("druecken(430,82)", () -> press(430, 82));
        step("halten", () -> {});
        step("wegziehen(590,82)", () -> gui.mouse(590, 82));
        step("loslassen", () -> gui.mouseButton(false));
        step(
                "klick-und-bestaetigen",
                () -> {
                    press(110, 82);
                    gui.confirm();
                });
        step("loslassen", () -> gui.mouseButton(false));
        step("zeiger-aus", () -> gui.cursor(false));
        step("zeiger-an", () -> gui.cursor(true));
        step("maus(-5,100)", () -> gui.mouse(-5, 100));
        step("maus(959.9,539.9)", () -> gui.mouse(959.9, 539.9));
        step("maus(960,540)", () -> gui.mouse(960, 540));
    }

    private void values() {
        click(52, 290);
        click(328, 290);
        click(328, 290);
        click(190, 290);
        step("LINKS", () -> gui.nav(Nav.LEFT));
        step("RECHTS", () -> gui.nav(Nav.RIGHT));
        step("HOCH", () -> gui.nav(Nav.UP));
        step("maus(500,285)", () -> gui.mouse(500, 285));
        for (int index = 0; index < 6; index++) step("RECHTS", () -> gui.nav(Nav.RIGHT));
        for (int index = 0; index < 12; index++) step("LINKS", () -> gui.nav(Nav.LEFT));
        step("druecken(475,285)", () -> press(475, 285));
        step("ziehen(613,285)", () -> gui.mouse(613, 285));
        step("ziehen(699,292)", () -> gui.mouse(699, 292));
        step("ziehen(720,292)", () -> gui.mouse(720, 292));
        step("ziehen(398,276)", () -> gui.mouse(398, 276));
        step("ziehen(398,275)", () -> gui.mouse(398, 275));
        step("loslassen", () -> gui.mouseButton(false));
        click(60, 340);
        step("bestaetigen", gui::confirm);
        step("bestaetigen", gui::confirm);
    }

    /**
     * Klicks genau auf und genau neben den Kanten: Taste «stahl» (40 bis 179, 70 bis 93), Pfeile
     * des Wahlschalters (40 bis 63 und 316 bis 339) und Griffbereich des Reglers (397 bis 702).
     */
    private void edges() {
        int[][] points = {
            {40, 70},
            {179, 93},
            {180, 82},
            {39, 82},
            {110, 94},
            {110, 69},
            {63, 290},
            {64, 290},
            {316, 290},
            {315, 290},
            {339, 290},
            {340, 290},
            {702, 285},
            {703, 285},
            {397, 285},
            {396, 285}
        };
        for (int[] point : points) click(point[0], point[1]);
    }

    /**
     * Zwei Eingaben im selben Bild: Hat ein Element ausgelöst, darf kein später gezeichnetes mehr
     * reagieren. Zuerst ein Klick auf den Pfeil des Wahlschalters (ohne Mausbewegung) zusammen mit
     * einer Bestätigung für den fokussierten Kippschalter, dann eine Bestätigung für die erste
     * Taste zusammen mit einem Griff an den Regler.
     */
    private void sharedFrame() {
        click(328, 290);
        step("RUNTER", () -> gui.nav(Nav.DOWN));
        step(
                "klick-ohne-bewegung+bestaetigen",
                () -> {
                    gui.mouseButton(true);
                    gui.confirm();
                });
        step("loslassen", () -> gui.mouseButton(false));
        step(
                "fokus(stahl)+bestaetigen+druecken(550,285)",
                () -> {
                    gui.focus("stahl");
                    gui.confirm();
                    press(550, 285);
                });
        step("halten", () -> {});
        step("loslassen", () -> gui.mouseButton(false));
    }

    private void typing() {
        step("tippen(77)", () -> gui.type("77"));
        click(500, 340);
        step("tippen(12ab34)", () -> gui.type("12ab34"));
        step("loeschen", gui::backspace);
        step(
                "tippen(5)+loeschen",
                () -> {
                    gui.type("5");
                    gui.backspace();
                });
        step("tippen(9876543210123)", () -> gui.type("9876543210123"));
        step("tippen(nichts)", () -> gui.type(null));
        for (int index = 0; index < 13; index++) step("loeschen", gui::backspace);
        step("bestaetigen", gui::confirm);
        waitFrames(BLINK_FRAMES);
    }

    private void focusRules() {
        step("fokus(rot)", () -> gui.focus("rot"));
        step("fokus(unbekannt)", () -> gui.focus("unbekannt"));
        step(
                "zuruecksetzen",
                () -> {
                    gui.mouse(900, 400);
                    gui.reset();
                });
        step("bestaetigen", gui::confirm);
        preferred = "karte2";
        step("vorzug(karte2)", () -> {});
        step("zuruecksetzen", gui::reset);
        preferred = "unbekannt";
        step("zuruecksetzen", gui::reset);
        step(
                "HOCH+verworfen",
                () -> {
                    gui.nav(Nav.UP);
                    gui.confirm();
                    gui.type("1");
                    gui.reset();
                });
        step(
                "RUNTER,dann RECHTS",
                () -> {
                    gui.nav(Nav.DOWN);
                    gui.nav(Nav.RIGHT);
                });
        lines.add("zeit=" + Hash64.bits(gui.time()) + " klicks=" + confirmations);
    }

    // ---------------------------------------------------------------------------------------------
    // Fokuswaage: Welche Fläche gewinnt, wenn zwei um den Fokus konkurrieren?
    // ---------------------------------------------------------------------------------------------

    /**
     * Wägt die Regeln der Richtungsnavigation in knappen Duellen ab. Von einer Ausgangsfläche in
     * der Bildmitte aus konkurrieren je zwei Flächen um den Fokus. Die Wertung einer Fläche ist
     * Abstand plus dreifache Lücke quer zur Richtung plus ein Zehntel des Versatzes; die Duelle
     * liegen so, dass jede kleine Änderung an einem dieser Gewichte, an den Untergrenzen bei
     * Überlappung oder an der Schwelle «liegt in dieser Richtung» den Sieger wechselt.
     */
    private void focusScale() {
        for (Nav direction : Nav.values()) {
            duel(direction, "luecke 90 (283) vor abstand 284", rival(284, 0), rival(0, 130));
            duel(direction, "abstand 282 vor luecke 90 (283)", rival(282, 0), rival(0, 130));
            duel(direction, "versatz 99 (9.9) vor abstand 10", rival(10, 0), wide(99));
            duel(direction, "abstand 10 vor versatz 101 (10.1)", rival(10, 0), wide(101));
            duel(direction, "ueberlappung zaehlt als abstand 0", rival(0, 2), rival(-10, 5));
            duel(direction, "ueberdeckung zaehlt als luecke 0", wide(5), rival(0, 3));
            duel(direction, "mitte genau 1 weiter zaehlt nicht", edge(SIDE), null);
            duel(direction, "mitte 1.5 weiter zaehlt", edge(SIDE + 1), null);
            duel(direction, "gleichstand: zuerst gezeichnete", rival(20, -50), rival(20, 50));
        }
    }

    /**
     * Konkurrierende Fläche, beschrieben relativ zur Ausgangsfläche und zur Richtung.
     *
     * @param primary Abstand der nahen Kante von der Kante der Ausgangsfläche, negativ bei
     *     Überlappung
     * @param along Ausdehnung in Richtung der Navigation
     * @param offset Versatz der Mitte quer zur Richtung
     * @param across Ausdehnung quer zur Richtung
     */
    private record Rival(int primary, int along, int offset, int across) {}

    /** Fläche in der Grösse der Ausgangsfläche. */
    private static Rival rival(int primary, int offset) {
        return new Rival(primary, SIDE, offset, SIDE);
    }

    /** Breite Fläche direkt an der Ausgangsfläche, die sie quer zur Richtung überdeckt. */
    private static Rival wide(int offset) {
        return new Rival(0, SIDE, offset, WIDE_SIDE);
    }

    /**
     * Fläche, deren Mitte eine Einheit (oder anderthalb) hinter der Mitte der Ausgangsfläche liegt.
     */
    private static Rival edge(int along) {
        return new Rival(1 - SIDE, along, 0, SIDE);
    }

    private void duel(Nav direction, String name, Rival first, Rival second) {
        var scale = new Gui(font);
        var rivals = second == null ? List.of(first) : List.of(first, second);
        for (int round = 0; round < 2; round++) {
            if (round == 1) scale.nav(direction);
            scale.begin(frame, FRAME_SECONDS);
            scale.target(HOME, CENTER_X - SIDE / 2, CENTER_Y - SIDE / 2, SIDE, SIDE);
            for (int index = 0; index < rivals.size(); index++)
                place(scale, RIVAL_IDS[index], direction, rivals.get(index));
            scale.prefer(HOME);
            scale.end();
        }
        String winner = "keine";
        for (String id : RIVAL_IDS) if (scale.focused(id)) winner = id;
        lines.add("waage " + label(direction) + " | " + name + " | gewinnt=" + winner);
    }

    /** Legt die Fläche in der gegebenen Richtung neben die Ausgangsfläche. */
    private static void place(Gui scale, String id, Nav direction, Rival rival) {
        int near = SIDE / 2 + rival.primary();
        int side = rival.offset() - rival.across() / 2;
        switch (direction) {
            case RIGHT ->
                    scale.target(
                            id, CENTER_X + near, CENTER_Y + side, rival.along(), rival.across());
            case LEFT ->
                    scale.target(
                            id,
                            CENTER_X - near - rival.along(),
                            CENTER_Y + side,
                            rival.along(),
                            rival.across());
            case DOWN ->
                    scale.target(
                            id, CENTER_X + side, CENTER_Y + near, rival.across(), rival.along());
            case UP ->
                    scale.target(
                            id,
                            CENTER_X + side,
                            CENTER_Y - near - rival.along(),
                            rival.across(),
                            rival.along());
        }
    }

    private void press(int x, int y) {
        gui.mouse(x, y);
        gui.mouseButton(true);
    }

    private void click(int x, int y) {
        step("druecken(" + x + "," + y + ")", () -> press(x, y));
        step("loslassen", () -> gui.mouseButton(false));
    }

    private static String label(Nav direction) {
        return switch (direction) {
            case UP -> "HOCH";
            case DOWN -> "RUNTER";
            case LEFT -> "LINKS";
            case RIGHT -> "RECHTS";
        };
    }

    // ---------------------------------------------------------------------------------------------
    // Ein Bild
    // ---------------------------------------------------------------------------------------------

    /** Zeichnet mehrere Bilder ohne Eingabe und schreibt eine Zeile über alle zusammen. */
    private void waitFrames(int count) {
        var all = new Hash64();
        for (int index = 0; index < count; index++) {
            draw();
            all.add(frame.pixels());
        }
        String line = "bedienung/" + String.format(Locale.ROOT, "%03d", ++number) + " warten x";
        line += count + " | fokus=" + focus();
        lines.add(pictures ? line + " bild=" + all.hex() : line);
    }

    private void step(String input, Runnable action) {
        int before = confirmations;
        action.run();
        draw();
        String line =
                String.format(
                        Locale.ROOT,
                        "bedienung/%03d %s | fokus=%s ausgeloest=%s schalter=%d regler=%s kipp=%s"
                                + " feld=%s klicks=%d",
                        ++number,
                        input,
                        focus(),
                        fired.isEmpty() ? "-" : String.join(",", fired),
                        selector,
                        level,
                        toggle ? "ja" : "nein",
                        field.isEmpty() ? "-" : field,
                        confirmations - before);
        lines.add(pictures ? line + " bild=" + new Hash64().add(frame.pixels()).hex() : line);
    }

    private String focus() {
        for (String id : IDS) if (gui.focused(id)) return id;
        return "-";
    }

    private void draw() {
        frame.clear(BACKGROUND);
        fired.clear();
        gui.begin(frame, FRAME_SECONDS);
        gui.header("PROBE", "BEDIENELEMENTE", Tone.TEAL);
        buttons();
        cards();
        controls();
        texts();
        gui.prefer(preferred);
        gui.end();
    }

    private void buttons() {
        Tone[] tones = {Tone.STEEL, Tone.AMBER, Tone.TEAL, Tone.RED, Tone.VIOLET};
        for (int index = 0; index < tones.length; index++)
            button(IDS[index], 40 + index * 160, 70, 140, 24, tones[index], true);
        button("leise", 40, 110, 140, 20, Tone.QUIET, true);
        button("gesperrt", 200, 110, 140, 24, Tone.AMBER, false);
        button("gross", 360, 104, 300, 40, Tone.AMBER, true);
    }

    private void button(String id, int x, int y, int w, int h, Tone tone, boolean enabled) {
        if (gui.button(id, x, y, w, h, id.toUpperCase(Locale.ROOT), tone, enabled)) fired.add(id);
    }

    private void cards() {
        if (gui.card("karte1", 40, 160, 180, 90, Pal.TEAL_5, true)) fired.add("karte1");
        if (gui.card("karte2", 240, 160, 180, 90, Pal.RUST_6, true)) fired.add("karte2");
        if (gui.card("karteGesperrt", 440, 160, 180, 90, Pal.VIOLET_4, false))
            fired.add("karteGesperrt");
        gui.target("flaeche", 660, 160, 120, 90);
        gui.icon(icon, 50, 190, 8);
        gui.sprite(icon, 330, 240, 6);
    }

    private void controls() {
        gui.panel(36, 266, 308, 48);
        int delta = gui.stepper("schalter", 40, 270, 300, 40);
        selector += delta;
        if (delta != 0) fired.add(delta > 0 ? "schalter+" : "schalter-");
        gui.screen(392, 266, 372, 40, Tone.AMBER);
        double next = gui.slider("regler", 400, 280, 300, level);
        if (next != level) fired.add("regler");
        level = next;
        boolean flipped = gui.toggle("kipp", 44, 334, 300, "Kippschalter", toggle);
        if (flipped != toggle) fired.add("kipp");
        toggle = flipped;
        String typed = gui.field("feld", 400, 330, 220, field, "leer");
        if (!typed.equals(field)) fired.add("feld");
        field = typed;
    }

    private void texts() {
        gui.text(40, 380, "Text mit Schatten äöü ÄÖÜ ♦ → ← ↑ × ✓ … – · „“", Gui.TEXT);
        gui.big(40, 396, "GROSS 0123456789", Gui.MUTED, 2);
        gui.center(480, 420, "zentriert", Gui.DIM);
        gui.right(920, 420, "rechtsbündig", Pal.RUST_6);
        gui.bigCenter(480, 436, "MITTE", Pal.TEAL_5, 3);
        String sentence = "Zeile um Zeile bricht dieser Satz an der Kante des Feldes um.";
        gui.wrap(40, 470, 160, sentence, Gui.MUTED, 2);
        gui.wrap(240, 470, 300, sentence, Gui.TEXT, 3, 2);
        gui.wrap(580, 470, 60, "Unzerbrechlicheswort", Gui.TEXT, 1);
    }

    /** Kleines Symbol mit durchsichtiger Ecke, Anker unten in der Mitte. */
    private static Sprite icon() {
        int[] pixels = new int[ICON_SIZE * ICON_SIZE];
        for (int index = 1; index < pixels.length; index++)
            pixels[index] = index % 2 == 0 ? Pal.RUST_6 : Pal.TEAL_5;
        return new Sprite(pixels, ICON_SIZE, ICON_SIZE, ICON_SIZE / 2, ICON_SIZE);
    }
}
