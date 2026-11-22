package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.render.HudRenderer.W;
import static ch.zhaw.abyss.ui.render.HudStyle.EDGE_MARGIN_UI_PX;
import static ch.zhaw.abyss.ui.render.HudStyle.LARGE_TEXT_SCALE;
import static ch.zhaw.abyss.ui.render.HudStyle.MUTED;
import static ch.zhaw.abyss.ui.render.HudStyle.SHADOW;
import static ch.zhaw.abyss.ui.render.HudStyle.TEXT;
import static ch.zhaw.abyss.ui.render.HudWidgets.icon;
import static ch.zhaw.abyss.ui.render.HudWidgets.panel;

import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.Player;
import ch.zhaw.abyss.domain.RoomGenerator;
import ch.zhaw.abyss.ui.art.IconArt;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.PixelFont;

/**
 * Zeichnet oben rechts Raum, Durchlauf, Eskalation, Schrott und Kerne.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link HudRenderer}, {@link HudElement}.
 *
 * <p>Nicht zustandslos: hält das Zucken der Schrottzahl.
 */
final class RunInfoPanel implements HudElement {
    /** Dauer, für die die Schrottzahl nach dem Einsammeln zuckt, in Sekunden: {@value}. */
    private static final double SCRAP_BUMP_SECONDS = .25;

    /** Breite der Platte in Oberflächenpixeln: {@value}. */
    private static final int PANEL_WIDTH_UI_PX = 216;

    /** Höhe der Platte in Oberflächenpixeln: {@value}. */
    private static final int PANEL_HEIGHT_UI_PX = 62;

    /** Einzug der Textspalte ab linker Plattenkante in Oberflächenpixeln: {@value}. */
    private static final int TEXT_INSET_X_UI_PX = 10;

    /** Textoberkante der Raumnummer in Oberflächenpixeln: {@value}. */
    private static final int DEPTH_Y_UI_PX = 14;

    /** Schriftgrösse der Raumnummer (Faktor der Pixelschrift): {@value}. */
    private static final int DEPTH_TEXT_SCALE = 3;

    /**
     * Abstand der Raumzahl ab linker Plattenkante zusätzlich zur Breite der Raumnummer in
     * Oberflächenpixeln: {@value}.
     */
    private static final int ROOM_COUNT_OFFSET_X_UI_PX = 14;

    /** Textoberkante der Raumzahl in Oberflächenpixeln: {@value}. */
    private static final int ROOM_COUNT_Y_UI_PX = 28;

    /** Textoberkante der Zeile zum Durchlauf in Oberflächenpixeln: {@value}. */
    private static final int CYCLE_Y_UI_PX = 42;

    /** Textoberkante der Zeile zur Eskalation in Oberflächenpixeln: {@value}. */
    private static final int ESCALATION_Y_UI_PX = 54;

    /** Wanderung des Farbtons der Eskalation je Sekunde: {@value}. */
    private static final double ESCALATION_HUE_PER_SECOND = .2;

    /** Sättigung der schillernden Farbe der Eskalation: {@value}. */
    private static final double ESCALATION_SATURATION_SHARE = .45;

    /**
     * Mitte der Symbole für Schrott und Kerne ab linker Plattenkante in Oberflächenpixeln:
     * {@value}.
     */
    private static final int COUNTER_ICON_X_UI_PX = 136;

    /** Mitte des Schrottsymbols in Oberflächenpixeln: {@value}. */
    private static final int SCRAP_ICON_Y_UI_PX = 24;

    /**
     * Linke Kante der Zahlen für Schrott und Kerne ab linker Plattenkante in Oberflächenpixeln:
     * {@value}.
     */
    private static final int COUNTER_TEXT_X_UI_PX = 150;

    /** Textoberkante der Schrottzahl in Ruhe in Oberflächenpixeln: {@value}. */
    private static final int SCRAP_TEXT_Y_UI_PX = 17;

    /** Mitte des Kernsymbols in Oberflächenpixeln: {@value}. */
    private static final int CORE_ICON_Y_UI_PX = 50;

    /** Textoberkante der Kernzahl in Oberflächenpixeln: {@value}. */
    private static final int CORE_TEXT_Y_UI_PX = 43;

    /** Pixelschrift. */
    private final PixelFont font;

    /** Restdauer des Zuckens der Schrottzahl in Sekunden, 0 ohne Zucken. */
    private double scrapBump;

    /**
     * Baut das Feld ohne Zucken.
     *
     * @param font Pixelschrift
     */
    RunInfoPanel(PixelFont font) {
        this.font = font;
    }

    /**
     * Lässt die Schrottzahl für {@value #SCRAP_BUMP_SECONDS} Sekunden zucken, wenn Schrott
     * eingesammelt wurde.
     *
     * @param kind Beuteart als Name; nur {@code "SCRAP"} wirkt
     */
    void pickup(String kind) {
        if ("SCRAP".equals(kind)) scrapBump = SCRAP_BUMP_SECONDS;
    }

    /**
     * Baut das Zucken der Schrottzahl ab, nicht unter 0.
     *
     * @param dt Schrittweite in Sekunden
     */
    void update(double dt) {
        scrapBump = Math.max(0, scrapBump - dt);
    }

    /** Zeichnet Raum, Durchlauf und Eskalation, danach Schrott und Kerne. */
    @Override
    public void draw(Frame f, GameRun run, double time) {
        var p = run.view().player();
        int x = W - EDGE_MARGIN_UI_PX - PANEL_WIDTH_UI_PX;
        panel(f, x, EDGE_MARGIN_UI_PX, PANEL_WIDTH_UI_PX, PANEL_HEIGHT_UI_PX);
        String depth = String.format("%02d", run.view().room().depth() + 1);
        font.drawShadow(
                f, depth, x + TEXT_INSET_X_UI_PX, DEPTH_Y_UI_PX, TEXT, SHADOW, DEPTH_TEXT_SCALE);
        font.drawShadow(
                f,
                "/" + RoomGenerator.ROOM_COUNT,
                x + ROOM_COUNT_OFFSET_X_UI_PX + font.width(depth, DEPTH_TEXT_SCALE),
                ROOM_COUNT_Y_UI_PX,
                MUTED,
                SHADOW,
                1);
        String cycle =
                "DURCHLAUF "
                        + (run.view().cycle() + 1)
                        + (run.view().pressure() > 0 ? " · S" + run.view().pressure() : "");
        font.drawShadow(
                f,
                cycle,
                x + TEXT_INSET_X_UI_PX,
                CYCLE_Y_UI_PX,
                run.view().pressure() > 0 ? Pal.RED_4 : MUTED,
                SHADOW,
                1);
        if (run.view().escalation() > 0)
            font.drawShadow(
                    f,
                    "ESKALATION " + run.view().escalation(),
                    x + TEXT_INSET_X_UI_PX,
                    ESCALATION_Y_UI_PX,
                    Pal.prism(time * ESCALATION_HUE_PER_SECOND, ESCALATION_SATURATION_SHARE),
                    SHADOW,
                    1);
        drawScrapAndCores(f, p, x);
    }

    private void drawScrapAndCores(Frame f, Player p, int x) {
        icon(f, IconArt.misc("scrap"), x + COUNTER_ICON_X_UI_PX, SCRAP_ICON_Y_UI_PX);
        font.drawShadow(
                f,
                "" + p.supplies().salvage(),
                x + COUNTER_TEXT_X_UI_PX,
                SCRAP_TEXT_Y_UI_PX - (scrapBump > 0 ? 1 : 0),
                scrapBump > 0 ? Pal.RUST_7 : Pal.RUST_6,
                SHADOW,
                LARGE_TEXT_SCALE);
        icon(f, IconArt.misc("core"), x + COUNTER_ICON_X_UI_PX, CORE_ICON_Y_UI_PX);
        font.drawShadow(
                f,
                "" + p.supplies().cores(),
                x + COUNTER_TEXT_X_UI_PX,
                CORE_TEXT_Y_UI_PX,
                Pal.TEAL_5,
                SHADOW,
                LARGE_TEXT_SCALE);
    }
}
