package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.ScreenChrome.backButton;
import static ch.zhaw.abyss.ui.ScreenChrome.cores;
import static ch.zhaw.abyss.ui.ScreenChrome.foot;

import ch.zhaw.abyss.application.Unlock;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.gui.Gui.Tone;
import ch.zhaw.abyss.ui.gui.GuiMetrics;

/**
 * Zeichnet den Bildschirm Freischalten mit neun Reitern und der Seite des gewählten Reiters:
 * Freischaltungen je Kategorie, Sammlung, Erfolge oder Synergien.
 *
 * <p>Muster: State (konkreter Zustand), Kontext {@link ScreenFlow}.
 */
final class ArchiveScreen implements Screen {
    /** Reiter der Seite Sammlung: {@value}. */
    private static final int COLLECTION_TAB = 6;

    /** Reiter der Seite Erfolge: {@value}. */
    private static final int ACHIEVEMENT_TAB = 7;

    /** Reiter der Seite Synergien: {@value}. */
    private static final int SYNERGY_TAB = 8;

    /** Oberkante der Platte mit den Reitern in Oberflächenpixeln: {@value}. */
    private static final int TAB_PANEL_Y_UI_PX = 66;

    /** Breite der Platte mit den Reitern in Oberflächenpixeln: {@value}. */
    private static final int TAB_PANEL_WIDTH_UI_PX = 192;

    /** Höhe der Platte mit den Reitern in Oberflächenpixeln: {@value}. */
    private static final int TAB_PANEL_HEIGHT_UI_PX = 416;

    /** Linke Kante der Reitertasten in Oberflächenpixeln: {@value}. */
    private static final int TAB_X_UI_PX = 28;

    /** Oberkante der ersten Reitertaste in Oberflächenpixeln: {@value}. */
    private static final int TAB_Y_UI_PX = 80;

    /** Abstand von Reitertaste zu Reitertaste in Oberflächenpixeln: {@value}. */
    private static final int TAB_STEP_UI_PX = 44;

    /** Breite einer Reitertaste in Oberflächenpixeln: {@value}. */
    private static final int TAB_WIDTH_UI_PX = 168;

    /** Höhe einer Reitertaste in Oberflächenpixeln: {@value}. */
    private static final int TAB_HEIGHT_UI_PX = 34;

    /**
     * Überstand der Platte des Inhaltsbereichs links über den Inhalt in Oberflächenpixeln:
     * {@value}.
     */
    private static final int CONTENT_FRAME_INSET_UI_PX = 4;

    /**
     * Mehrbreite der Platte des Inhaltsbereichs gegenüber dem Inhalt in Oberflächenpixeln:
     * {@value}.
     */
    private static final int CONTENT_FRAME_EXTRA_WIDTH_UI_PX = 8;

    /**
     * Einzug der Kennzahlenzeile einer Seite ab der linken Kante des Inhaltsbereichs in
     * Oberflächenpixeln: {@value}.
     */
    static final int SUMMARY_INSET_X_UI_PX = 8;

    /**
     * Abstand der Kennzahlenzeile einer Seite von der Oberkante des Inhaltsbereichs in
     * Oberflächenpixeln: {@value}.
     */
    static final int SUMMARY_INSET_Y_UI_PX = 10;

    /**
     * Einzug der Texte im Detailfeld einer Seite ab der linken Kante des Inhaltsbereichs in
     * Oberflächenpixeln: {@value}.
     */
    static final int DETAIL_INSET_X_UI_PX = 16;

    /** Oberkante des Namens im Detailfeld einer Seite in Oberflächenpixeln: {@value}. */
    static final int DETAIL_TITLE_Y_UI_PX = 388;

    /**
     * Summe der Ränder links und rechts eines Beschreibungstexts im Detailfeld in
     * Oberflächenpixeln: {@value}.
     */
    static final int DETAIL_TEXT_MARGINS_UI_PX = 32;

    /**
     * Beschriftungen der Reiter in Reiterreihenfolge. Die ersten sechs Reiter zeigen die
     * Freischaltungen der Kategorie mit gleichem Index in {@link Unlock.Category}.
     */
    private static final String[] TABS = {
        "TAUCHER",
        "WAFFEN",
        "FÄHIGKEITEN",
        "BAUPLÄNE",
        "AUSRÜSTUNG",
        "AUSSEHEN",
        "SAMMLUNG",
        "ERFOLGE",
        "SYNERGIEN"
    };

    private final ScreenNavigation navigation;
    private final ScreenServices services;
    private final SynergyPage synergies;
    private final AchievementPage achievements;
    private final CollectionPage collection;
    private final UnlockPage unlocks;
    private int archiveTab;

    /**
     * Erzeugt den Bildschirm Freischalten mit seinen vier Seiten.
     *
     * @param navigation Wechsel zwischen den Bildschirmen
     * @param services Dienst, Tauchgang, Grafikbank und Meldungen des Fensters
     */
    ArchiveScreen(ScreenNavigation navigation, ScreenServices services) {
        this.navigation = navigation;
        this.services = services;
        this.synergies = new SynergyPage(services);
        this.achievements = new AchievementPage(services);
        this.collection = new CollectionPage(services);
        this.unlocks = new UnlockPage(services);
    }

    /**
     * Öffnet Freischalten im Reiter und schlägt die erste Seite auf.
     *
     * @param tab Reiter, wird auf die vorhandenen Reiter begrenzt
     */
    void open(int tab) {
        archiveTab = Math.max(0, Math.min(TABS.length - 1, tab));
        unlocks.firstPage();
    }

    /** Linke Kante des Inhaltsbereichs rechts neben den Reitern in Oberflächenpixeln: {@value}. */
    static final int AX = 220;

    /** Oberkante des Inhaltsbereichs in Oberflächenpixeln: {@value}. */
    static final int AY = 66;

    /** Breite des Inhaltsbereichs in Oberflächenpixeln: {@value}. */
    static final int AW = 724;

    /** Höhe des Inhaltsbereichs in Oberflächenpixeln: {@value}. */
    static final int AH = 300;

    /**
     * Zeichnet Freischalten mit Reitern und der Seite des gewählten Reiters; das Auslösen eines
     * Reiters schlägt die erste Seite auf.
     *
     * @param g Oberfläche des laufenden Bildes
     * @param inGameModal ohne Bedeutung für diesen Bildschirm
     */
    @Override
    public void draw(Gui g, boolean inGameModal) {
        var profile = services.service().profile();
        g.header("FREISCHALTEN", "WAS DU FINDEST, BLEIBT.", Tone.TEAL);
        cores(g, profile.cores());
        g.panel(
                GuiMetrics.SCREEN_MARGIN_UI_PX,
                TAB_PANEL_Y_UI_PX,
                TAB_PANEL_WIDTH_UI_PX,
                TAB_PANEL_HEIGHT_UI_PX);
        for (int i = 0; i < TABS.length; i++) {
            boolean active = i == archiveTab;
            if (g.button(
                    "tab." + i,
                    TAB_X_UI_PX,
                    TAB_Y_UI_PX + i * TAB_STEP_UI_PX,
                    TAB_WIDTH_UI_PX,
                    TAB_HEIGHT_UI_PX,
                    TABS[i],
                    active ? Tone.AMBER : Tone.STEEL,
                    true)) {
                archiveTab = i;
                unlocks.firstPage();
            }
        }
        g.prefer("tab." + archiveTab);
        foot(g);
        if (backButton(g)) navigation.title();
        g.panel(AX - CONTENT_FRAME_INSET_UI_PX, AY, AW + CONTENT_FRAME_EXTRA_WIDTH_UI_PX, AH);
        switch (archiveTab) {
            case COLLECTION_TAB -> collection.draw(g);
            case ACHIEVEMENT_TAB -> achievements.draw(g);
            case SYNERGY_TAB -> synergies.draw(g);
            default -> unlocks.draw(g, Unlock.Category.values()[archiveTab]);
        }
    }
}
