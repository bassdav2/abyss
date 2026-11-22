package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.RunScreenLayout.FOOT_BAR;
import static ch.zhaw.abyss.ui.RunScreenLayout.FOOT_BUTTON_HEIGHT_UI_PX;
import static ch.zhaw.abyss.ui.RunScreenLayout.FOOT_BUTTON_TOP_UI_PX;
import static ch.zhaw.abyss.ui.RunScreenLayout.FOOT_BUTTON_WIDTH_UI_PX;
import static ch.zhaw.abyss.ui.RunScreenLayout.FOOT_EDGE;
import static ch.zhaw.abyss.ui.RunScreenLayout.FOOT_EDGE_UI_PX;
import static ch.zhaw.abyss.ui.RunScreenLayout.MARGIN_UI_PX;
import static ch.zhaw.abyss.ui.ScreenChrome.FOOT;
import static ch.zhaw.abyss.ui.pixel.Viewport.HEIGHT_UI_PX;
import static ch.zhaw.abyss.ui.pixel.Viewport.WIDTH_UI_PX;

import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.Player;
import ch.zhaw.abyss.domain.Synergy;
import ch.zhaw.abyss.domain.Weapon;
import ch.zhaw.abyss.ui.art.IconArt;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.gui.Gui.Tone;

import java.util.ArrayList;

/**
 * Zeichnet die Ausrüstung während eines Tauchgangs: Figur mit Werten, Waffe und Fähigkeit,
 * Upgrade-Raster mit Detail und Evolutionshinweis sowie die aktiven Synergien.
 *
 * <p>Zustandslos.
 *
 * <p>Muster: State (konkreter Zustand), Kontext {@link ScreenFlow}, Mitspieler {@link
 * InventoryFigure}, {@link InventoryGrid} und {@link InventoryDetail}.
 */
final class InventoryScreen implements Screen {
    /**
     * Oberkante der Figurentafel und der Tafeln für Waffe und Fähigkeit in Oberflächenpixeln:
     * {@value}.
     */
    static final int TOP_PANEL_Y_UI_PX = 66;

    /** Linke Kante der rechten Spalte in Oberflächenpixeln: {@value}. */
    static final int RIGHT_COLUMN_X_UI_PX = 328;

    /** Breite der rechten Spalte in Oberflächenpixeln: {@value}. */
    static final int RIGHT_COLUMN_WIDTH_UI_PX = 616;

    /** Breite der Tafeln für Waffe und Fähigkeit in Oberflächenpixeln: {@value}. */
    private static final int GEAR_PANEL_WIDTH_UI_PX = 302;

    /** Höhe der Tafeln für Waffe und Fähigkeit in Oberflächenpixeln: {@value}. */
    private static final int GEAR_PANEL_HEIGHT_UI_PX = 60;

    /** Linke Kante der Tafel für die Fähigkeit in Oberflächenpixeln: {@value}. */
    private static final int MODULE_PANEL_X_UI_PX = 642;

    /** Linke Kante des Waffensymbols in Oberflächenpixeln: {@value}. */
    private static final int WEAPON_ICON_X_UI_PX = 340;

    /** Linke Kante des Fähigkeitssymbols in Oberflächenpixeln: {@value}. */
    private static final int MODULE_ICON_X_UI_PX = 654;

    /** Oberkante der Symbole für Waffe und Fähigkeit in Oberflächenpixeln: {@value}. */
    private static final int GEAR_ICON_Y_UI_PX = 78;

    /** Vergrösserung der Symbole für Waffe und Fähigkeit: {@value}. */
    private static final int GEAR_ICON_SCALE = 2;

    /** Linke Kante der Texte zur Waffe in Oberflächenpixeln: {@value}. */
    private static final int WEAPON_TEXT_X_UI_PX = 384;

    /** Linke Kante der Texte zur Fähigkeit in Oberflächenpixeln: {@value}. */
    private static final int MODULE_TEXT_X_UI_PX = 698;

    /** Oberkante der Namen von Waffe und Fähigkeit in Oberflächenpixeln: {@value}. */
    private static final int GEAR_TITLE_Y_UI_PX = 78;

    /** Vergrösserung der Namen von Waffe und Fähigkeit: {@value}. */
    private static final int GEAR_TITLE_SCALE = 2;

    /**
     * Oberkante der Zeile unter den Namen von Waffe und Fähigkeit in Oberflächenpixeln: {@value}.
     */
    private static final int GEAR_LINE_Y_UI_PX = 100;

    /** Abstand der Synergiezeile von der Oberkante der Fusszeile in Oberflächenpixeln: {@value}. */
    private static final int SYNERGY_TOP_UI_PX = 12;

    /** Breite der Synergiezeile in Oberflächenpixeln: {@value}. */
    private static final int SYNERGY_WIDTH_UI_PX = 740;

    /** Höchstzahl Zeilen der Synergiezeile: {@value}. */
    private static final int SYNERGY_MAX_LINES = 2;

    /**
     * Abstand des Hinweises ohne Synergie von der Oberkante der Fusszeile in Oberflächenpixeln:
     * {@value}.
     */
    private static final int NO_SYNERGY_TOP_UI_PX = 18;

    private final ScreenNavigation navigation;
    private final ScreenServices services;
    private final InventoryFigure figure;

    /**
     * Erzeugt den Ausrüstungsbildschirm mit seiner Figurentafel.
     *
     * @param navigation Wechsel zwischen den Bildschirmen
     * @param services Dienst, Tauchgang, Grafikbank und Meldungen des Fensters
     */
    InventoryScreen(ScreenNavigation navigation, ScreenServices services) {
        this.navigation = navigation;
        this.services = services;
        this.figure = new InventoryFigure(services);
    }

    /**
     * Zeichnet Figur, Ausrüstung, Upgrade-Raster mit Detail und die aktiven Synergien. Tauchgang,
     * Figur und Werteblatt werden einmal am Anfang gelesen.
     *
     * @param g Oberfläche des Bildes
     * @param inGameModal ohne Bedeutung für diesen Bildschirm
     */
    @Override
    public void draw(Gui g, boolean inGameModal) {
        var run = services.run();
        var p = run.view().player();
        var s = p.build().stats();
        var f = g.frame();
        g.header("AUSRÜSTUNG", p.build().diver().title().toUpperCase(), Tone.TEAL);
        // Figur und Werte
        figure.drawFigure(g, f, p, s);
        // Waffe und Fähigkeit
        drawGear(g, p);
        // Upgrade-Raster
        var items = new ArrayList<Item>();
        for (var item : Item.values()) if (p.build().stacks(item) > 0) items.add(item);
        Item shown = InventoryGrid.drawGrid(g, f, p, items);
        InventoryDetail.drawDetail(g, p, shown);
        drawSynergies(g, p);
        g.prefer(items.isEmpty() ? "resume" : "item." + items.getFirst().name());
        if (g.button(
                "resume",
                WIDTH_UI_PX - MARGIN_UI_PX - FOOT_BUTTON_WIDTH_UI_PX,
                FOOT + FOOT_BUTTON_TOP_UI_PX,
                FOOT_BUTTON_WIDTH_UI_PX,
                FOOT_BUTTON_HEIGHT_UI_PX,
                "WEITER  →",
                Tone.AMBER,
                true)) navigation.play();
    }

    /**
     * Zeichnet die Tafeln für Waffe und Fähigkeit.
     *
     * @param g Oberfläche des Bildes
     * @param p Figur des Tauchgangs
     */
    private static void drawGear(Gui g, Player p) {
        drawWeaponPanel(g, p);
        drawModulePanel(g, p);
    }

    /**
     * Zeichnet die Tafel der Waffe mit Symbol, Titel und Waffenstufe.
     *
     * @param g Oberfläche des Bildes
     * @param p Figur des Tauchgangs
     */
    private static void drawWeaponPanel(Gui g, Player p) {
        g.panel(
                RIGHT_COLUMN_X_UI_PX,
                TOP_PANEL_Y_UI_PX,
                GEAR_PANEL_WIDTH_UI_PX,
                GEAR_PANEL_HEIGHT_UI_PX);
        g.icon(
                IconArt.weapon(p.build().weapon()),
                WEAPON_ICON_X_UI_PX,
                GEAR_ICON_Y_UI_PX,
                GEAR_ICON_SCALE);
        g.big(
                WEAPON_TEXT_X_UI_PX,
                GEAR_TITLE_Y_UI_PX,
                p.build().weapon().title().toUpperCase(),
                Gui.TEXT,
                GEAR_TITLE_SCALE);
        g.text(
                WEAPON_TEXT_X_UI_PX,
                GEAR_LINE_Y_UI_PX,
                "STUFE " + p.build().weaponLevel() + "/" + Weapon.MAX_LEVEL,
                Pal.RUST_6);
    }

    /**
     * Zeichnet die Tafel der Fähigkeit mit Symbol, Titel und Energiekosten; läuft nach der Tafel
     * der Waffe.
     *
     * @param g Oberfläche des Bildes
     * @param p Figur des Tauchgangs
     */
    private static void drawModulePanel(Gui g, Player p) {
        g.panel(
                MODULE_PANEL_X_UI_PX,
                TOP_PANEL_Y_UI_PX,
                GEAR_PANEL_WIDTH_UI_PX,
                GEAR_PANEL_HEIGHT_UI_PX);
        g.icon(
                IconArt.module(p.build().module()),
                MODULE_ICON_X_UI_PX,
                GEAR_ICON_Y_UI_PX,
                GEAR_ICON_SCALE);
        g.big(
                MODULE_TEXT_X_UI_PX,
                GEAR_TITLE_Y_UI_PX,
                p.build().module().title().toUpperCase(),
                Gui.TEXT,
                GEAR_TITLE_SCALE);
        g.text(
                MODULE_TEXT_X_UI_PX,
                GEAR_LINE_Y_UI_PX,
                p.build().module().cost() + " ENERGIE",
                Pal.TEAL_5);
    }

    /**
     * Zeichnet die Fusszeile mit den aktiven Synergien.
     *
     * @param g Oberfläche des Bildes
     * @param p Figur des Tauchgangs
     */
    private static void drawSynergies(Gui g, Player p) {
        var resonances = Synergy.activeIn(p.build().items());
        var text = new StringBuilder();
        for (var synergy : resonances)
            text.append(text.isEmpty() ? "SYNERGIE: " : "  ·  ")
                    .append(synergy.title().toUpperCase());
        var fb = g.frame();
        fb.fill(0, FOOT, WIDTH_UI_PX, HEIGHT_UI_PX - FOOT, FOOT_BAR);
        fb.fill(0, FOOT, WIDTH_UI_PX, FOOT_EDGE_UI_PX, FOOT_EDGE);
        if (!text.isEmpty())
            g.wrap(
                    MARGIN_UI_PX,
                    FOOT + SYNERGY_TOP_UI_PX,
                    SYNERGY_WIDTH_UI_PX,
                    text.toString(),
                    Pal.VIOLET_4,
                    SYNERGY_MAX_LINES);
        else
            g.text(
                    MARGIN_UI_PX,
                    FOOT + NO_SYNERGY_TOP_UI_PX,
                    "Noch keine Synergie aktiv.",
                    Gui.DIM);
    }

    /**
     * Dämpft die Musik wie unter der Pause.
     *
     * @param inGameModal {@code true}, wenn Optionen oder Steuerung aus der Pause eines Tauchgangs
     *     geöffnet wurden
     * @return Dämpfung von 0 (keine) bis 1
     */
    @Override
    public double musicDamping(boolean inGameModal) {
        return PAUSE_MUSIC_DAMPING_SHARE;
    }

    /**
     * Liegt immer über der angehaltenen Welt des Tauchgangs.
     *
     * @param inGameModal {@code true}, wenn Optionen oder Steuerung aus der Pause eines Tauchgangs
     *     geöffnet wurden
     * @return {@code true}, wenn der Bildschirm über der angehaltenen Welt liegt
     */
    @Override
    public boolean overPausedRun(boolean inGameModal) {
        return true;
    }

    /**
     * Kehrt ins Spiel zurück.
     *
     * @param context Bildschirmwechsel, Tauchgang und Dienst des Fensters
     */
    @Override
    public void escape(KeyContext context) {
        context.screens().play();
    }

    /**
     * Kehrt mit der Inventartaste ins Spiel zurück; verbraucht die Taste immer.
     *
     * @param key gedrückte Taste
     * @param digit vor dem Bordsystem gelesene Nummer, Index ab 0; negativ ohne Nummer
     * @param context Bildschirmwechsel, Tauchgang und Dienst des Fensters
     */
    @Override
    public void key(KeyRouter.Press key, int digit, KeyContext context) {
        if (key.togglesInventory()) context.screens().play();
        key.consume();
    }
}
