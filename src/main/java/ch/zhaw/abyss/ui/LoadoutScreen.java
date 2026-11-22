package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.ScreenChrome.FOOT;
import static ch.zhaw.abyss.ui.ScreenChrome.backButton;
import static ch.zhaw.abyss.ui.ScreenChrome.cores;
import static ch.zhaw.abyss.ui.ScreenChrome.foot;

import ch.zhaw.abyss.application.GameService;
import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.gui.Gui.Tone;
import ch.zhaw.abyss.ui.gui.GuiMetrics;
import ch.zhaw.abyss.ui.pixel.Frame;

import java.time.LocalDate;

/**
 * Zeichnet den Bildschirm Vorbereitung: Klassenwahl in Spinden, Personalakte, Wahl von Waffe,
 * Fähigkeit und Schwierigkeit, Startoptionen und Tauchhebel; merkt sich den Seed über Besuche.
 *
 * <p>Muster: State (konkreter Zustand), Kontext {@link ScreenFlow}, Mitspieler {@link
 * LoadoutDraft}.
 */
final class LoadoutScreen implements Screen {
    /** Oberkante der Platten für Startoptionen und Tauchhebel in Oberflächenpixeln: {@value}. */
    private static final int LOWER_ROW_Y_UI_PX = 368;

    /** Höhe der Platten für Startoptionen und Tauchhebel in Oberflächenpixeln: {@value}. */
    private static final int LOWER_ROW_HEIGHT_UI_PX = 104;

    /** Breite der Platte mit den Startoptionen in Oberflächenpixeln: {@value}. */
    private static final int OPTIONS_PANEL_WIDTH_UI_PX = 612;

    /** Linke Kante von Entdecker-Schalter und Seed-Beschriftung in Oberflächenpixeln: {@value}. */
    private static final int OPTIONS_CONTENT_X_UI_PX = 36;

    /** Oberkante des Entdecker-Schalters in Oberflächenpixeln: {@value}. */
    private static final int EXPLORER_TOGGLE_Y_UI_PX = 386;

    /** Breite des Entdecker-Schalters in Oberflächenpixeln: {@value}. */
    private static final int EXPLORER_TOGGLE_WIDTH_UI_PX = 576;

    /** Oberkante der Beschriftung SEED in Oberflächenpixeln: {@value}. */
    private static final int SEED_LABEL_Y_UI_PX = 430;

    /** Linke Kante des Eingabefelds für den Seed in Oberflächenpixeln: {@value}. */
    private static final int SEED_FIELD_X_UI_PX = 80;

    /** Oberkante des Eingabefelds für den Seed in Oberflächenpixeln: {@value}. */
    private static final int SEED_FIELD_Y_UI_PX = 424;

    /** Breite des Eingabefelds für den Seed in Oberflächenpixeln: {@value}. */
    private static final int SEED_FIELD_WIDTH_UI_PX = 220;

    /** Linke Kante der Taste Tagestauchgang in Oberflächenpixeln: {@value}. */
    private static final int DAILY_BUTTON_X_UI_PX = 316;

    /** Oberkante der Taste Tagestauchgang in Oberflächenpixeln: {@value}. */
    private static final int DAILY_BUTTON_Y_UI_PX = 422;

    /** Breite der Taste Tagestauchgang in Oberflächenpixeln: {@value}. */
    private static final int DAILY_BUTTON_WIDTH_UI_PX = 292;

    /** Höhe der Taste Tagestauchgang in Oberflächenpixeln: {@value}. */
    private static final int DAILY_BUTTON_HEIGHT_UI_PX = 26;

    /** Linke Kante der Taste Aussehen in der Fusszeile in Oberflächenpixeln: {@value}. */
    private static final int WARDROBE_BUTTON_X_UI_PX = 172;

    /**
     * Abstand der Taste Aussehen von der Oberkante der Fusszeile in Oberflächenpixeln: {@value}.
     */
    private static final int WARDROBE_BUTTON_OFFSET_Y_UI_PX = 4;

    /** Breite der Taste Aussehen in Oberflächenpixeln: {@value}. */
    private static final int WARDROBE_BUTTON_WIDTH_UI_PX = 180;

    /** Höhe der Taste Aussehen in Oberflächenpixeln: {@value}. */
    private static final int WARDROBE_BUTTON_HEIGHT_UI_PX = 32;

    /** Linke Kante der Platte mit dem Tauchhebel in Oberflächenpixeln: {@value}. */
    private static final int LEVER_PANEL_X_UI_PX = 640;

    /** Breite der Platte mit dem Tauchhebel in Oberflächenpixeln: {@value}. */
    private static final int LEVER_PANEL_WIDTH_UI_PX = 304;

    /** Linke Kante von Titel und Taste im Tauchhebel in Oberflächenpixeln: {@value}. */
    private static final int LEVER_CONTENT_X_UI_PX = 656;

    /** Oberkante des Titels im Tauchhebel in Oberflächenpixeln: {@value}. */
    private static final int LEVER_TITLE_Y_UI_PX = 380;

    /** Wechsel der Bereitschaftslampe zwischen an und aus pro Sekunde: {@value}. */
    private static final int LAMP_PHASES_PER_SECOND = 2;

    /** Linke Kante der Bereitschaftslampe in Oberflächenpixeln: {@value}. */
    private static final int LAMP_X_UI_PX = 920;

    /** Oberkante der Bereitschaftslampe in Oberflächenpixeln: {@value}. */
    private static final int LAMP_Y_UI_PX = 380;

    /** Kantenlänge der quadratischen Bereitschaftslampe in Oberflächenpixeln: {@value}. */
    private static final int LAMP_SIZE_UI_PX = 10;

    /** Oberkante der Taste Tauchen in Oberflächenpixeln: {@value}. */
    private static final int DIVE_BUTTON_Y_UI_PX = 400;

    /** Breite der Taste Tauchen in Oberflächenpixeln: {@value}. */
    private static final int DIVE_BUTTON_WIDTH_UI_PX = 272;

    /** Höhe der Taste Tauchen in Oberflächenpixeln: {@value}. */
    private static final int DIVE_BUTTON_HEIGHT_UI_PX = 48;

    /**
     * Waagrechte Mitte des Seed-Hinweises unter der Taste Tauchen in Oberflächenpixeln: {@value}.
     */
    private static final int SEED_HINT_CENTER_X_UI_PX = 792;

    /** Oberkante des Seed-Hinweises unter der Taste Tauchen in Oberflächenpixeln: {@value}. */
    private static final int SEED_HINT_Y_UI_PX = 456;

    private final ScreenNavigation navigation;
    private final ScreenServices services;
    private final LoadoutDraft draft;
    private final DiverLockers lockers;
    private final DiverDossier dossier;
    private final LoadoutSelectors selectors;
    private String seed = "";

    /**
     * Erzeugt die Vorbereitung mit Spinden, Personalakte und Wahlschaltern.
     *
     * @param navigation Wechsel zwischen den Bildschirmen
     * @param services Dienst, Tauchgang, Grafikbank und Meldungen des Fensters
     * @param draft Entwurf der Vorbereitung, den auch das Aussehen liest
     */
    LoadoutScreen(ScreenNavigation navigation, ScreenServices services, LoadoutDraft draft) {
        this.navigation = navigation;
        this.services = services;
        this.draft = draft;
        this.lockers = new DiverLockers(services, draft);
        this.dossier = new DiverDossier(draft);
        this.selectors = new LoadoutSelectors(draft);
    }

    /**
     * Passt den Entwurf beim Öffnen an das Profil an (siehe {@link LoadoutDraft#fitTo(Profile)}).
     */
    void open() {
        var profile = services.service().profile();
        draft.fitTo(profile);
    }

    /**
     * Zeichnet die Vorbereitung und führt die ausgelöste Wahl oder Taste aus. Die Zurück-Taste und
     * die Taste AUSSEHEN speichern den Entwurf im Profil; die Taste TAUCHEN startet den Tauchgang
     * mit dem eingegebenen Seed, ohne Seed mit der Systemzeit in Nanosekunden.
     *
     * @param g Oberfläche des laufenden Bildes
     * @param inGameModal ohne Bedeutung für diesen Bildschirm
     */
    @Override
    public void draw(Gui g, boolean inGameModal) {
        var service = services.service();
        var profile = service.profile();
        var f = g.frame();
        g.header("VORBEREITUNG", "WER TAUCHT HEUTE?", Tone.AMBER);
        cores(g, profile.cores());
        g.prefer("dive");
        DiverClass shown = lockers.draw(g, service, profile, f);
        dossier.draw(g, profile, shown);
        selectors.draw(g, profile);
        startOptions(g);
        foot(g);
        footerButtons(g, service);
        diveLever(g, f);
    }

    private void startOptions(Gui g) {
        // Startoptionen
        g.panel(
                GuiMetrics.SCREEN_MARGIN_UI_PX,
                LOWER_ROW_Y_UI_PX,
                OPTIONS_PANEL_WIDTH_UI_PX,
                LOWER_ROW_HEIGHT_UI_PX);
        boolean explorer =
                g.toggle(
                        "explorer",
                        OPTIONS_CONTENT_X_UI_PX,
                        EXPLORER_TOGGLE_Y_UI_PX,
                        EXPLORER_TOGGLE_WIDTH_UI_PX,
                        "Entdecker · mehr Leben, mehr Schaden",
                        draft.current().explorer());
        if (explorer != draft.current().explorer())
            draft.replace(draft.current().withExplorer(explorer));
        g.text(OPTIONS_CONTENT_X_UI_PX, SEED_LABEL_Y_UI_PX, "SEED", Gui.DIM);
        seed =
                g.field(
                        "seed",
                        SEED_FIELD_X_UI_PX,
                        SEED_FIELD_Y_UI_PX,
                        SEED_FIELD_WIDTH_UI_PX,
                        seed,
                        "zufällig");
        if (g.button(
                "daily",
                DAILY_BUTTON_X_UI_PX,
                DAILY_BUTTON_Y_UI_PX,
                DAILY_BUTTON_WIDTH_UI_PX,
                DAILY_BUTTON_HEIGHT_UI_PX,
                "TAGESTAUCHGANG",
                Tone.TEAL,
                true)) seed = "" + GameService.dailySeed(LocalDate.now());
    }

    private void footerButtons(Gui g, GameService service) {
        if (backButton(g)) {
            service.rememberLoadout(draft.current());
            navigation.title();
        }
        if (g.button(
                "wardrobe",
                WARDROBE_BUTTON_X_UI_PX,
                FOOT + WARDROBE_BUTTON_OFFSET_Y_UI_PX,
                WARDROBE_BUTTON_WIDTH_UI_PX,
                WARDROBE_BUTTON_HEIGHT_UI_PX,
                "AUSSEHEN",
                Tone.STEEL,
                true)) {
            service.rememberLoadout(draft.current());
            navigation.wardrobe();
        }
    }

    private void diveLever(Gui g, Frame f) {
        // Tauchhebel
        g.panel(
                LEVER_PANEL_X_UI_PX,
                LOWER_ROW_Y_UI_PX,
                LEVER_PANEL_WIDTH_UI_PX,
                LOWER_ROW_HEIGHT_UI_PX);
        g.text(LEVER_CONTENT_X_UI_PX, LEVER_TITLE_Y_UI_PX, "BEREIT ZUM TAUCHEN", Pal.TEAL_5);
        boolean lamp = ((int) (g.time() * LAMP_PHASES_PER_SECOND)) % 2 == 0;
        f.fill(
                LAMP_X_UI_PX,
                LAMP_Y_UI_PX,
                LAMP_SIZE_UI_PX,
                LAMP_SIZE_UI_PX,
                lamp ? Pal.GREEN_4 : Pal.GREEN_1);
        if (g.button(
                "dive",
                LEVER_CONTENT_X_UI_PX,
                DIVE_BUTTON_Y_UI_PX,
                DIVE_BUTTON_WIDTH_UI_PX,
                DIVE_BUTTON_HEIGHT_UI_PX,
                "TAUCHEN  →",
                Tone.AMBER,
                true)) {
            long value = seed.isBlank() ? System.nanoTime() : Long.parseLong(seed);
            services.startRun(draft.current(), value);
        }
        g.center(
                SEED_HINT_CENTER_X_UI_PX,
                SEED_HINT_Y_UI_PX,
                seed.isBlank() ? "ZUFÄLLIGE ROUTE" : "SEED " + seed,
                Gui.DIM);
    }
}
