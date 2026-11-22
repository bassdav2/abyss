package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.render.HudStyle.EDGE_MARGIN_UI_PX;
import static ch.zhaw.abyss.ui.render.HudStyle.EMPTY_PIP;
import static ch.zhaw.abyss.ui.render.HudStyle.LARGE_TEXT_SCALE;
import static ch.zhaw.abyss.ui.render.HudStyle.SHADOW;
import static ch.zhaw.abyss.ui.render.HudStyle.TEXT;
import static ch.zhaw.abyss.ui.render.HudWidgets.bar;
import static ch.zhaw.abyss.ui.render.HudWidgets.icon;
import static ch.zhaw.abyss.ui.render.HudWidgets.panel;

import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.Player;
import ch.zhaw.abyss.domain.RunView;
import ch.zhaw.abyss.ui.art.IconArt;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Argb;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.PixelFont;

/**
 * Zeichnet oben links Leben, Schild, Energie, Medkits sowie Stufe und XP. Nicht zustandslos: hält
 * die nachlaufende Lebensanzeige, die sich beim Zeichnen fortschreibt.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link HudRenderer}, {@link HudElement}.
 */
final class VitalsPanel implements HudElement {
    /** Anteil des Abstands, den die nachlaufende Lebensanzeige je Aufruf aufholt: {@value}. */
    private static final double HEALTH_TRAIL_CATCH_UP_SHARE = .08;

    /** Breite der Platte in Oberflächenpixeln: {@value}. */
    private static final int PANEL_WIDTH_UI_PX = 300;

    /** Höhe der Platte in Oberflächenpixeln: {@value}. */
    private static final int PANEL_HEIGHT_UI_PX = 70;

    /** Mitte der Symbolspalte (Herz, Energie, Stufe) in Oberflächenpixeln: {@value}. */
    private static final int ICON_CENTER_X_UI_PX = 24;

    /** Mitte des Herzsymbols in Oberflächenpixeln: {@value}. */
    private static final int HEALTH_ICON_Y_UI_PX = 22;

    /** Linke Kante der Leisten in Oberflächenpixeln: {@value}. */
    private static final int BAR_X_UI_PX = 42;

    /** Oberkante der Lebensleiste in Oberflächenpixeln: {@value}. */
    private static final int HEALTH_BAR_Y_UI_PX = 16;

    /** Breite der Lebensleiste und der XP-Leiste in Oberflächenpixeln: {@value}. */
    private static final int WIDE_BAR_WIDTH_UI_PX = 252;

    /** Höhe der Lebensleiste in Oberflächenpixeln: {@value}. */
    private static final int HEALTH_BAR_HEIGHT_UI_PX = 12;

    /** Unter diesem Anteil am Höchstleben färbt sich die Lebensleiste alarmrot: {@value}. */
    private static final double LOW_HEALTH_SHARE = .3;

    /** Leben je Teilstrich der Lebensleiste: {@value}. */
    private static final int HEALTH_PER_TICK = 10;

    /** Höhe des Schildstreifens auf der Lebensleiste in Oberflächenpixeln: {@value}. */
    private static final int SHIELD_STRIPE_HEIGHT_UI_PX = 3;

    /** Mitte der Lebenszahl in Oberflächenpixeln: {@value}. */
    private static final int HEALTH_TEXT_CENTER_X_UI_PX = 168;

    /** Textoberkante der Lebenszahl in Oberflächenpixeln: {@value}. */
    private static final int HEALTH_TEXT_Y_UI_PX = 19;

    /** Mitte des Energiesymbols in Oberflächenpixeln: {@value}. */
    private static final int ENERGY_ICON_Y_UI_PX = 41;

    /** Oberkante der Energieleiste und ihrer Zahl in Oberflächenpixeln: {@value}. */
    private static final int ENERGY_ROW_Y_UI_PX = 38;

    /** Breite der Energieleiste in Oberflächenpixeln: {@value}. */
    private static final int ENERGY_BAR_WIDTH_UI_PX = 170;

    /** Höhe der Energieleiste in Oberflächenpixeln: {@value}. */
    private static final int ENERGY_BAR_HEIGHT_UI_PX = 6;

    /** Linke Kante der Energiezahl in Oberflächenpixeln: {@value}. */
    private static final int ENERGY_TEXT_X_UI_PX = 220;

    /** Linke Kante des ersten Medkits in Oberflächenpixeln: {@value}. */
    private static final int KITS_X_UI_PX = 252;

    /** Oberkante der ersten Medkit-Reihe in Oberflächenpixeln: {@value}. */
    private static final int KITS_Y_UI_PX = 36;

    /** Medkits je Reihe: {@value}. */
    private static final int KITS_PER_ROW = 4;

    /** Waagrechter Abstand der Medkits in Oberflächenpixeln: {@value}. */
    private static final int KIT_STEP_X_UI_PX = 11;

    /** Senkrechter Abstand der Medkit-Reihen in Oberflächenpixeln: {@value}. */
    private static final int KIT_STEP_Y_UI_PX = 10;

    /** Breite eines Medkits in Oberflächenpixeln: {@value}. */
    private static final int KIT_WIDTH_UI_PX = 9;

    /** Höhe eines Medkits in Oberflächenpixeln: {@value}. */
    private static final int KIT_HEIGHT_UI_PX = 8;

    /** Versatz des senkrechten Kreuzbalkens im Medkit in Oberflächenpixeln: {@value}. */
    private static final int CROSS_VERTICAL_X_UI_PX = 3;

    /** Breite des senkrechten Kreuzbalkens in Oberflächenpixeln: {@value}. */
    private static final int CROSS_VERTICAL_WIDTH_UI_PX = 3;

    /** Höhe des senkrechten Kreuzbalkens in Oberflächenpixeln: {@value}. */
    private static final int CROSS_VERTICAL_HEIGHT_UI_PX = 6;

    /** Versatz des waagrechten Kreuzbalkens im Medkit in Oberflächenpixeln: {@value}. */
    private static final int CROSS_HORIZONTAL_Y_UI_PX = 3;

    /** Breite des waagrechten Kreuzbalkens in Oberflächenpixeln: {@value}. */
    private static final int CROSS_HORIZONTAL_WIDTH_UI_PX = 7;

    /** Höhe des waagrechten Kreuzbalkens in Oberflächenpixeln: {@value}. */
    private static final int CROSS_HORIZONTAL_HEIGHT_UI_PX = 2;

    /** Wechsel je Sekunde, mit denen die Stufe bei offenem Level-Up blinkt: {@value}. */
    private static final int LEVEL_BLINK_PER_SECOND = 6;

    /** Textoberkante der Stufe in Oberflächenpixeln: {@value}. */
    private static final int LEVEL_TEXT_Y_UI_PX = 56;

    /** Oberkante der XP-Leiste in Oberflächenpixeln: {@value}. */
    private static final int XP_TRACK_Y_UI_PX = 60;

    /** Höhe der XP-Leiste in Oberflächenpixeln: {@value}. */
    private static final int XP_TRACK_HEIGHT_UI_PX = 8;

    /** Linke Kante der XP-Füllung in Oberflächenpixeln: {@value}. */
    private static final int XP_FILL_X_UI_PX = 43;

    /** Oberkante der XP-Füllung in Oberflächenpixeln: {@value}. */
    private static final int XP_FILL_Y_UI_PX = 61;

    /** Volle Breite der XP-Füllung in Oberflächenpixeln: {@value}. */
    private static final int XP_FILL_WIDTH_UI_PX = 250;

    /** Höhe der XP-Füllung in Oberflächenpixeln: {@value}. */
    private static final int XP_FILL_HEIGHT_UI_PX = 6;

    /** Höhe des hellen Streifens auf der XP-Füllung in Oberflächenpixeln: {@value}. */
    private static final int XP_HIGHLIGHT_HEIGHT_UI_PX = 2;

    /** Linke Kante der Beschriftung XP in Oberflächenpixeln: {@value}. */
    private static final int XP_LABEL_X_UI_PX = 46;

    /** Textoberkante der Beschriftung XP in Oberflächenpixeln: {@value}. */
    private static final int XP_LABEL_Y_UI_PX = 50;

    /** Deckkraft der Beschriftung XP: {@value}. */
    private static final double XP_LABEL_OPACITY_SHARE = .8;

    /** Pixelschrift. */
    private final PixelFont font;

    /** Nachlaufend angezeigtes Leben; negativ, solange noch nichts gezeichnet wurde. */
    private double shownHealth = -1;

    /**
     * Baut das Feld mit noch leerer Lebensanzeige.
     *
     * @param font Pixelschrift
     */
    VitalsPanel(PixelFont font) {
        this.font = font;
    }

    /** Zeichnet Leben, Energie, Medkits und Stufe in dieser Reihenfolge. */
    @Override
    public void draw(Frame f, GameRun run, double time) {
        var p = run.view().player();
        drawHealth(f, p);
        drawEnergy(f, p);
        drawRepairKits(f, p);
        drawLevel(f, run, p, time);
    }

    /** Schreibt die nachlaufende Lebensanzeige einen Schritt fort und zeichnet die Lebensleiste. */
    private void drawHealth(Frame f, Player p) {
        if (shownHealth < 0 || shownHealth < p.health()) shownHealth = p.health();
        shownHealth += (p.health() - shownHealth) * HEALTH_TRAIL_CATCH_UP_SHARE;
        panel(f, EDGE_MARGIN_UI_PX, EDGE_MARGIN_UI_PX, PANEL_WIDTH_UI_PX, PANEL_HEIGHT_UI_PX);
        icon(f, IconArt.misc("heart"), ICON_CENTER_X_UI_PX, HEALTH_ICON_Y_UI_PX);
        bar(
                f,
                BAR_X_UI_PX,
                HEALTH_BAR_Y_UI_PX,
                WIDE_BAR_WIDTH_UI_PX,
                HEALTH_BAR_HEIGHT_UI_PX,
                p.health() / p.maxHealth(),
                shownHealth / p.maxHealth(),
                p.health() < p.maxHealth() * LOW_HEALTH_SHARE ? Pal.RED_4 : Pal.RED_3,
                HEALTH_PER_TICK / p.maxHealth());
        if (p.build().stats().maxShield() > 0) {
            int w =
                    (int)
                            Math.round(
                                    WIDE_BAR_WIDTH_UI_PX
                                            * Math.min(
                                                    1,
                                                    p.protection().shield()
                                                            / Math.max(1, p.maxHealth())));
            f.fill(BAR_X_UI_PX, HEALTH_BAR_Y_UI_PX, w, SHIELD_STRIPE_HEIGHT_UI_PX, Pal.TEAL_5);
        }
        String health = Math.round(p.health()) + " / " + Math.round(p.maxHealth());
        font.drawOutlined(
                f,
                health,
                HEALTH_TEXT_CENTER_X_UI_PX - font.width(health) / 2,
                HEALTH_TEXT_Y_UI_PX,
                TEXT,
                SHADOW,
                1);
    }

    private void drawEnergy(Frame f, Player p) {
        icon(f, IconArt.misc("energy"), ICON_CENTER_X_UI_PX, ENERGY_ICON_Y_UI_PX);
        bar(
                f,
                BAR_X_UI_PX,
                ENERGY_ROW_Y_UI_PX,
                ENERGY_BAR_WIDTH_UI_PX,
                ENERGY_BAR_HEIGHT_UI_PX,
                p.supplies().energy() / p.supplies().maxEnergy(),
                p.supplies().energy() / p.supplies().maxEnergy(),
                Pal.TEAL_4,
                0);
        font.drawShadow(
                f,
                Math.round(p.supplies().energy()) + " E",
                ENERGY_TEXT_X_UI_PX,
                ENERGY_ROW_Y_UI_PX,
                Pal.TEAL_5,
                SHADOW,
                1);
    }

    private void drawRepairKits(Frame f, Player p) {
        // Medkits als kleine Kreuze, daneben die Taste
        int kits = p.build().stats().maxRepairKits();
        for (int i = 0; i < kits; i++) {
            int x = KITS_X_UI_PX + (i % KITS_PER_ROW) * KIT_STEP_X_UI_PX,
                    y = KITS_Y_UI_PX + (i / KITS_PER_ROW) * KIT_STEP_Y_UI_PX;
            if (i < p.supplies().repairKits()) {
                f.fill(x, y, KIT_WIDTH_UI_PX, KIT_HEIGHT_UI_PX, Pal.RED_2);
                f.fill(
                        x + CROSS_VERTICAL_X_UI_PX,
                        y + 1,
                        CROSS_VERTICAL_WIDTH_UI_PX,
                        CROSS_VERTICAL_HEIGHT_UI_PX,
                        Pal.BONE);
                f.fill(
                        x + 1,
                        y + CROSS_HORIZONTAL_Y_UI_PX,
                        CROSS_HORIZONTAL_WIDTH_UI_PX,
                        CROSS_HORIZONTAL_HEIGHT_UI_PX,
                        Pal.BONE);
            } else f.rect(x, y, KIT_WIDTH_UI_PX, KIT_HEIGHT_UI_PX, EMPTY_PIP);
        }
    }

    private void drawLevel(Frame f, GameRun run, Player p, double time) {
        // XP: violette Leiste zur nächsten Stufe, Stufe als grosse Zahl
        double need = RunView.xpToNext(p.level());
        boolean pending =
                run.view().pendingLevelUps() > 0
                        && ((int) (time * LEVEL_BLINK_PER_SECOND)) % 2 == 0;
        String level = "" + p.level();
        font.drawOutlined(
                f,
                level,
                ICON_CENTER_X_UI_PX - font.width(level, LARGE_TEXT_SCALE) / 2,
                LEVEL_TEXT_Y_UI_PX,
                pending ? Pal.WHITE : Pal.VIOLET_5,
                SHADOW,
                LARGE_TEXT_SCALE);
        f.fill(
                BAR_X_UI_PX,
                XP_TRACK_Y_UI_PX,
                WIDE_BAR_WIDTH_UI_PX,
                XP_TRACK_HEIGHT_UI_PX,
                Pal.OUTLINE);
        int xpWidth = (int) Math.round(XP_FILL_WIDTH_UI_PX * Math.min(1, p.xp() / need));
        f.fill(XP_FILL_X_UI_PX, XP_FILL_Y_UI_PX, xpWidth, XP_FILL_HEIGHT_UI_PX, Pal.VIOLET_3);
        f.fill(XP_FILL_X_UI_PX, XP_FILL_Y_UI_PX, xpWidth, XP_HIGHLIGHT_HEIGHT_UI_PX, Pal.VIOLET_5);
        font.drawShadow(
                f,
                "XP",
                XP_LABEL_X_UI_PX,
                XP_LABEL_Y_UI_PX,
                Argb.alpha(Pal.VIOLET_4, XP_LABEL_OPACITY_SHARE),
                SHADOW,
                1);
    }
}
