package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.InventoryScreen.TOP_PANEL_Y_UI_PX;
import static ch.zhaw.abyss.ui.RunScreenLayout.MARGIN_UI_PX;

import ch.zhaw.abyss.domain.Player;
import ch.zhaw.abyss.domain.StatSheet;
import ch.zhaw.abyss.ui.art.DiverArt;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.gui.Gui.Tone;
import ch.zhaw.abyss.ui.pixel.Frame;

import java.util.Locale;

/**
 * Zeichnet die Figurentafel der Ausrüstung: die Figur in Ruheanimation vor einem Leuchtfeld und
 * darunter ihre Werte als Liste.
 */
final class InventoryFigure {
    /** Breite der Figurentafel in Oberflächenpixeln: {@value}. */
    private static final int FIGURE_PANEL_WIDTH_UI_PX = 300;

    /** Höhe der Figurentafel in Oberflächenpixeln: {@value}. */
    private static final int FIGURE_PANEL_HEIGHT_UI_PX = 414;

    /** Linke Kante des Monitors mit der Figur in Oberflächenpixeln: {@value}. */
    private static final int FIGURE_SCREEN_X_UI_PX = 28;

    /** Oberkante des Monitors mit der Figur in Oberflächenpixeln: {@value}. */
    private static final int FIGURE_SCREEN_Y_UI_PX = 78;

    /** Breite des Monitors mit der Figur in Oberflächenpixeln: {@value}. */
    private static final int FIGURE_SCREEN_WIDTH_UI_PX = 276;

    /** Höhe des Monitors mit der Figur in Oberflächenpixeln: {@value}. */
    private static final int FIGURE_SCREEN_HEIGHT_UI_PX = 124;

    /** Linke Kante des Lichtkegels hinter der Figur in Oberflächenpixeln: {@value}. */
    private static final int FIGURE_GLOW_X_UI_PX = 116;

    /** Oberkante des Lichtkegels hinter der Figur in Oberflächenpixeln: {@value}. */
    private static final int FIGURE_GLOW_Y_UI_PX = 84;

    /** Breite des Lichtkegels hinter der Figur in Oberflächenpixeln: {@value}. */
    private static final int FIGURE_GLOW_WIDTH_UI_PX = 100;

    /** Höhe des Lichtkegels hinter der Figur in Oberflächenpixeln: {@value}. */
    private static final int FIGURE_GLOW_HEIGHT_UI_PX = 112;

    /** Farbe des Lichtkegels hinter der Figur (ARGB). */
    private static final int FIGURE_GLOW = 0xFFB8E0FF;

    /** Deckkraft des Lichtkegels hinter der Figur: {@value}. */
    private static final double FIGURE_GLOW_ALPHA = .05;

    /**
     * Bilder der Ruheanimation der Figur je Sekunde, aus {@link DiverArt#IDLE_FRAMES_PER_SECOND}:
     * {@value}.
     */
    private static final int IDLE_FRAMES_PER_SECOND = DiverArt.IDLE_FRAMES_PER_SECOND;

    /** Mitte der Figur in Oberflächenpixeln: {@value}. */
    private static final int FIGURE_X_UI_PX = 166;

    /** Fusslinie der Figur in Oberflächenpixeln: {@value}. */
    private static final int FIGURE_FEET_Y_UI_PX = 198;

    /** Vergrösserung der Figur: {@value}. */
    private static final int FIGURE_SCALE = 2;

    /** Oberkante des ersten Werts in Oberflächenpixeln: {@value}. */
    private static final int STAT_Y_UI_PX = 214;

    /** Abstand zweier Werte in Oberflächenpixeln: {@value}. */
    private static final int STAT_SPACING_UI_PX = 17;

    /** Linke Kante der Wertnamen in Oberflächenpixeln: {@value}. */
    private static final int STAT_LABEL_X_UI_PX = 30;

    /** Rechte Kante der Werte in Oberflächenpixeln: {@value}. */
    private static final int STAT_VALUE_RIGHT_UI_PX = 302;

    private final ScreenServices services;

    /**
     * Erzeugt die Figurentafel.
     *
     * @param services Dienst, Tauchgang, Grafikbank und Meldungen des Fensters
     */
    InventoryFigure(ScreenServices services) {
        this.services = services;
    }

    /**
     * Zeichnet die Figur in Ruheanimation und ihre Werte. Das Aussehen liest sie aus dem Profil.
     *
     * @param g Oberfläche des Bildes
     * @param f Zielbild der Oberfläche, am Anfang des Bildes gelesen
     * @param p Figur des Tauchgangs
     * @param s Werteblatt der Figur, am Anfang des Bildes gelesen
     */
    void drawFigure(Gui g, Frame f, Player p, StatSheet s) {
        g.panel(
                MARGIN_UI_PX,
                TOP_PANEL_Y_UI_PX,
                FIGURE_PANEL_WIDTH_UI_PX,
                FIGURE_PANEL_HEIGHT_UI_PX);
        g.screen(
                FIGURE_SCREEN_X_UI_PX,
                FIGURE_SCREEN_Y_UI_PX,
                FIGURE_SCREEN_WIDTH_UI_PX,
                FIGURE_SCREEN_HEIGHT_UI_PX,
                Tone.TEAL);
        var look = services.service().profile().cosmetics();
        var idle =
                services.bank()
                        .diver(look, p.build().weapon(), p.build().diver())
                        .get(DiverArt.Anim.IDLE);
        f.addRect(
                FIGURE_GLOW_X_UI_PX,
                FIGURE_GLOW_Y_UI_PX,
                FIGURE_GLOW_WIDTH_UI_PX,
                FIGURE_GLOW_HEIGHT_UI_PX,
                FIGURE_GLOW,
                FIGURE_GLOW_ALPHA);
        g.sprite(
                idle.get(((int) (g.time() * IDLE_FRAMES_PER_SECOND)) % idle.size()),
                FIGURE_X_UI_PX,
                FIGURE_FEET_Y_UI_PX,
                FIGURE_SCALE);
        drawStats(g, p, s);
    }

    /**
     * Zeichnet die Werte der Figur als Zeilen aus Name und Wert.
     *
     * @param g Oberfläche des Bildes
     * @param p Figur des Tauchgangs
     * @param s Werteblatt der Figur, am Anfang des Bildes gelesen
     */
    private static void drawStats(Gui g, Player p, StatSheet s) {
        String[][] stats = {
            {"LEBEN", Math.round(p.health()) + " / " + Math.round(p.maxHealth())},
            {"SCHILD", Math.round(p.protection().shield()) + " / " + Math.round(s.maxShield())},
            {"SCHADEN", pct(s.damage())},
            {"FÄHIGKEITSSCHADEN", pct(s.abilityDamage())},
            {"ANGRIFFSTEMPO", pct(s.attackSpeed())},
            {"REICHWEITE · FLÄCHE", pct(s.reach()) + " · " + pct(s.area())},
            {"LAUFTEMPO", pct(s.moveSpeed())},
            {"KRIT-CHANCE", Math.round(s.critChance() * 100) + " %"},
            {"KRIT-SCHADEN", "×" + String.format(Locale.ROOT, "%.1f", s.critDamage())},
            {"ERLITTEN", Math.round(s.damageTaken() * 100) + " %"},
            {"ABKLINGZEIT", Math.round(s.cooldown() * 100) + " %"},
            {
                "BRAND / KÄLTE",
                Math.round(s.burnChance() * 100) + " / " + Math.round(s.chillChance() * 100) + " %"
            },
            {"LEBENSRAUB", Math.round(s.lifesteal() * 100) + " %"},
            {"ZUSÄTZL. GESCHOSSE", "+" + s.extraProjectiles()},
            {"XP-GEWINN", pct(s.xpGain())},
        };
        for (int i = 0; i < stats.length; i++) {
            int y = STAT_Y_UI_PX + i * STAT_SPACING_UI_PX;
            g.text(STAT_LABEL_X_UI_PX, y, stats[i][0], Gui.DIM);
            g.right(STAT_VALUE_RIGHT_UI_PX, y, stats[i][1], Pal.RUST_6);
        }
    }

    /**
     * Formt einen Faktor in eine ganze Prozentzahl um.
     *
     * @param factor Faktor, 1 = 100 %
     * @return Prozentzahl mit Prozentzeichen
     */
    private static String pct(double factor) {
        return Math.round(factor * 100) + " %";
    }
}
