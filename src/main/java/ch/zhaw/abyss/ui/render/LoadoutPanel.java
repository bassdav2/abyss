package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.render.HudRenderer.H;
import static ch.zhaw.abyss.ui.render.HudStyle.EDGE_MARGIN_UI_PX;
import static ch.zhaw.abyss.ui.render.HudStyle.EMPTY_PIP;
import static ch.zhaw.abyss.ui.render.HudStyle.MUTED;
import static ch.zhaw.abyss.ui.render.HudStyle.SHADOW;
import static ch.zhaw.abyss.ui.render.HudStyle.TEXT;

import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.Player;
import ch.zhaw.abyss.domain.Weapon;
import ch.zhaw.abyss.ui.art.IconArt;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.PixelFont;

/**
 * Zeichnet unten links Waffe, Fähigkeit und Ausweichen mit Abklingzeit und Stufe.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link HudRenderer}, {@link HudElement}.
 *
 * <p>Zustandslos.
 */
final class LoadoutPanel implements HudElement {
    /** Höhe der Feldreihe, gleich der Kantenlänge eines Felds, in Oberflächenpixeln: {@value}. */
    private static final int ROW_HEIGHT_UI_PX = 42;

    /** Linke Kante der ersten Markierung der Waffenstufe in Oberflächenpixeln: {@value}. */
    private static final int PIP_X_UI_PX = 10;

    /** Abstand der Markierungen der Waffenstufe in Oberflächenpixeln: {@value}. */
    private static final int PIP_STEP_UI_PX = 5;

    /**
     * Oberkante der Markierungen unter den Feldern ab Feldoberkante in Oberflächenpixeln: {@value}.
     */
    private static final int PIP_OFFSET_Y_UI_PX = 44;

    /** Kantenlänge einer Markierung der Waffenstufe in Oberflächenpixeln: {@value}. */
    private static final int PIP_SIZE_UI_PX = 3;

    /**
     * Untergrenze der vollen Abklingzeit der Fähigkeit gegen Teilen durch null, in Sekunden:
     * {@value}.
     */
    private static final double MIN_COOLDOWN_TOTAL_SECONDS = .01;

    /** Linke Kante des Felds der Fähigkeit in Oberflächenpixeln: {@value}. */
    private static final int ABILITY_SLOT_X_UI_PX = 56;

    /** Linke Kante des Warnstreifens bei fehlender Energie in Oberflächenpixeln: {@value}. */
    private static final int NO_ENERGY_BAR_X_UI_PX = 58;

    /** Breite des Warnstreifens bei fehlender Energie in Oberflächenpixeln: {@value}. */
    private static final int NO_ENERGY_BAR_WIDTH_UI_PX = 38;

    /** Höhe des Warnstreifens bei fehlender Energie in Oberflächenpixeln: {@value}. */
    private static final int NO_ENERGY_BAR_HEIGHT_UI_PX = 3;

    /** Linke Kante des Felds für das Ausweichen in Oberflächenpixeln: {@value}. */
    private static final int DASH_SLOT_X_UI_PX = 104;

    /**
     * Volle Abklingzeit des Ausweichens für die Anzeige in Sekunden; Kopie des Grundwerts aus
     * PlayerMotor ohne dessen Faktoren: {@value}.
     */
    private static final double DASH_COOLDOWN_SECONDS = .9;

    /** Linke Kante der Textspalte neben den Feldern in Oberflächenpixeln: {@value}. */
    private static final int TEXT_X_UI_PX = 156;

    /** Textoberkante des Waffennamens ab Feldoberkante in Oberflächenpixeln: {@value}. */
    private static final int WEAPON_TEXT_OFFSET_Y_UI_PX = 6;

    /** Textoberkante der Waffenstufe ab Feldoberkante in Oberflächenpixeln: {@value}. */
    private static final int LEVEL_TEXT_OFFSET_Y_UI_PX = 18;

    /** Textoberkante der Fähigkeit ab Feldoberkante in Oberflächenpixeln: {@value}. */
    private static final int ABILITY_TEXT_OFFSET_Y_UI_PX = 30;

    /** Pixelschrift. */
    private final PixelFont font;

    /** Bausteine für die drei Felder. */
    private final HudWidgets widgets;

    /**
     * Baut das Ausrüstungsfeld.
     *
     * @param font Pixelschrift
     * @param widgets Bausteine des HUD
     */
    LoadoutPanel(PixelFont font, HudWidgets widgets) {
        this.font = font;
        this.widgets = widgets;
    }

    /** Zeichnet Waffe, Fähigkeit und Ausweichen als Felder und daneben die Textspalte. */
    @Override
    public void draw(Frame f, GameRun run, double time) {
        var p = run.view().player();
        int y = H - EDGE_MARGIN_UI_PX - ROW_HEIGHT_UI_PX;
        widgets.slot(f, EDGE_MARGIN_UI_PX, y, IconArt.weapon(p.build().weapon()), "J", 0, TEXT);
        drawWeaponPips(f, p, y);
        double cooldown =
                p.abilities().abilityCooldown()
                        / Math.max(MIN_COOLDOWN_TOTAL_SECONDS, p.build().abilityCooldownTotal());
        boolean ready = cooldown <= 0 && p.supplies().energy() >= p.build().module().cost();
        widgets.slot(
                f,
                ABILITY_SLOT_X_UI_PX,
                y,
                IconArt.module(p.build().module()),
                "K",
                cooldown,
                ready ? Pal.TEAL_5 : MUTED);
        if (!ready && cooldown <= 0)
            f.fill(
                    NO_ENERGY_BAR_X_UI_PX,
                    y + PIP_OFFSET_Y_UI_PX,
                    NO_ENERGY_BAR_WIDTH_UI_PX,
                    NO_ENERGY_BAR_HEIGHT_UI_PX,
                    Pal.RED_3);
        widgets.slot(
                f,
                DASH_SLOT_X_UI_PX,
                y,
                IconArt.misc("dash"),
                "SH",
                p.moves().dashCooldown() / DASH_COOLDOWN_SECONDS,
                TEXT);
        drawTextColumn(f, p, y, ready);
    }

    private void drawWeaponPips(Frame f, Player p, int y) {
        for (int i = 0; i < Weapon.MAX_LEVEL; i++)
            f.fill(
                    PIP_X_UI_PX + i * PIP_STEP_UI_PX,
                    y + PIP_OFFSET_Y_UI_PX,
                    PIP_SIZE_UI_PX,
                    PIP_SIZE_UI_PX,
                    i < p.build().weaponLevel() ? Pal.RUST_6 : EMPTY_PIP);
    }

    private void drawTextColumn(Frame f, Player p, int y, boolean ready) {
        font.drawShadow(
                f,
                p.build().weapon().title(),
                TEXT_X_UI_PX,
                y + WEAPON_TEXT_OFFSET_Y_UI_PX,
                TEXT,
                SHADOW,
                1);
        font.drawShadow(
                f,
                "Stufe " + p.build().weaponLevel() + "/" + Weapon.MAX_LEVEL,
                TEXT_X_UI_PX,
                y + LEVEL_TEXT_OFFSET_Y_UI_PX,
                Pal.RUST_6,
                SHADOW,
                1);
        font.drawShadow(
                f,
                p.build().module().title() + " · " + p.build().module().cost() + " E",
                TEXT_X_UI_PX,
                y + ABILITY_TEXT_OFFSET_Y_UI_PX,
                ready ? Pal.TEAL_5 : MUTED,
                SHADOW,
                1);
    }
}
