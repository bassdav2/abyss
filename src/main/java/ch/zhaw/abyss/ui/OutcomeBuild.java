package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.RunScreenLayout.MARGIN_UI_PX;

import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.ui.art.IconArt;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.pixel.Argb;
import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Zeichnet den Build eines beendeten Tauchgangs: die Symbole der Upgrades in Katalogreihenfolge in
 * einem Raster und darunter die Waffe mit ihrer Stufe.
 *
 * <p>Muster: Pure Fabrication (aus {@link OutcomeScreen} gelöst).
 *
 * <p>Zustandslos.
 */
final class OutcomeBuild {
    /** Oberkante der Überschrift BUILD in Oberflächenpixeln: {@value}. */
    private static final int BUILD_LABEL_Y_UI_PX = 192;

    /** Höchstzahl gezeigter Upgrade-Symbole: {@value}. */
    private static final int BUILD_MAX_ICONS = 48;

    /** Upgrade-Symbole je Reihe: {@value}. */
    private static final int BUILD_ICONS_PER_ROW = 24;

    /** Rasterabstand der Upgrade-Symbole in Oberflächenpixeln: {@value}. */
    private static final int BUILD_ICON_SPACING_UI_PX = 38;

    /** Oberkante der ersten Reihe Upgrade-Symbole in Oberflächenpixeln: {@value}. */
    private static final int BUILD_GRID_Y_UI_PX = 208;

    /** Seitenlänge eines Upgrade-Feldes in Oberflächenpixeln: {@value}. */
    private static final int BUILD_SLOT_UI_PX = 34;

    /** Grund eines Upgrade-Feldes (ARGB). */
    private static final int BUILD_SLOT_FILL = 0xFF061018;

    /** Deckkraft des Rahmens in Seltenheitsfarbe um ein Upgrade-Feld: {@value}. */
    private static final double BUILD_SLOT_EDGE_ALPHA = .6;

    /** Vergrösserung der Upgrade-Symbole: {@value}. */
    private static final int BUILD_ICON_SCALE = 2;

    /** Oberkante des Hinweises ohne Upgrades in Oberflächenpixeln: {@value}. */
    private static final int BUILD_EMPTY_Y_UI_PX = 212;

    /** Oberkante des Waffensymbols in Oberflächenpixeln: {@value}. */
    private static final int WEAPON_ICON_Y_UI_PX = 290;

    /** Vergrösserung des Waffensymbols: {@value}. */
    private static final int WEAPON_ICON_SCALE = 2;

    /** Linke Kante des Waffennamens in Oberflächenpixeln: {@value}. */
    private static final int WEAPON_TEXT_X_UI_PX = 58;

    /** Oberkante des Waffennamens in Oberflächenpixeln: {@value}. */
    private static final int WEAPON_TEXT_Y_UI_PX = 302;

    private OutcomeBuild() {}

    /**
     * Zeichnet die Symbole der Upgrades und die Waffe.
     *
     * @param g Oberfläche des Bildes
     * @param f Zielbild der Oberfläche, am Anfang des Bildes gelesen
     * @param run Tauchgang, am Anfang des Bildes gelesen
     */
    static void drawBuild(Gui g, Frame f, GameRun run) {
        g.text(MARGIN_UI_PX, BUILD_LABEL_Y_UI_PX, "BUILD", Pal.TEAL_5);
        int i = 0;
        for (var item : Item.values())
            if (run.view().player().build().stacks(item) > 0 && i < BUILD_MAX_ICONS) {
                int x = MARGIN_UI_PX + (i % BUILD_ICONS_PER_ROW) * BUILD_ICON_SPACING_UI_PX,
                        y =
                                BUILD_GRID_Y_UI_PX
                                        + (i / BUILD_ICONS_PER_ROW) * BUILD_ICON_SPACING_UI_PX;
                f.fill(x, y, BUILD_SLOT_UI_PX, BUILD_SLOT_UI_PX, BUILD_SLOT_FILL);
                f.rect(
                        x,
                        y,
                        BUILD_SLOT_UI_PX,
                        BUILD_SLOT_UI_PX,
                        Argb.alpha(IconStyle.rarityColor(item.rarity()), BUILD_SLOT_EDGE_ALPHA));
                g.icon(IconArt.item(item), x + 1, y + 1, BUILD_ICON_SCALE);
                i++;
            }
        if (i == 0) g.text(MARGIN_UI_PX, BUILD_EMPTY_Y_UI_PX, "Keine Upgrades.", Gui.MUTED);
        g.icon(
                IconArt.weapon(run.view().player().build().weapon()),
                MARGIN_UI_PX,
                WEAPON_ICON_Y_UI_PX,
                WEAPON_ICON_SCALE);
        g.text(
                WEAPON_TEXT_X_UI_PX,
                WEAPON_TEXT_Y_UI_PX,
                run.view().player().build().weapon().title()
                        + " · Stufe "
                        + run.view().player().build().weaponLevel(),
                Gui.MUTED);
    }
}
