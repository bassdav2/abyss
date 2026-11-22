package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.ScreenChrome.BIG_TEXT_SCALE;
import static ch.zhaw.abyss.ui.ScreenChrome.FOOT;
import static ch.zhaw.abyss.ui.ScreenChrome.PRIMARY_BUTTON_HEIGHT_UI_PX;
import static ch.zhaw.abyss.ui.ScreenChrome.PRIMARY_BUTTON_OFFSET_Y_UI_PX;
import static ch.zhaw.abyss.ui.ScreenChrome.PRIMARY_BUTTON_WIDTH_UI_PX;
import static ch.zhaw.abyss.ui.ScreenChrome.W;
import static ch.zhaw.abyss.ui.ScreenChrome.backButton;
import static ch.zhaw.abyss.ui.ScreenChrome.cores;
import static ch.zhaw.abyss.ui.ScreenChrome.foot;

import ch.zhaw.abyss.application.Cosmetics;
import ch.zhaw.abyss.application.GameService;
import ch.zhaw.abyss.application.Profile;
import ch.zhaw.abyss.application.Unlock;
import ch.zhaw.abyss.ui.art.DiverArt;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.gui.Gui.Tone;
import ch.zhaw.abyss.ui.gui.GuiMetrics;

/**
 * Zeichnet den Bildschirm Aussehen mit Spiegel, vier Wahlschaltern und Kauftasten und hält den
 * Entwurf des Aussehens bis zum Übernehmen.
 *
 * <p>Muster: State (konkreter Zustand), Kontext {@link ScreenFlow}, Mitspieler {@link
 * LoadoutDraft}.
 */
final class WardrobeScreen implements Screen {
    /** Oberkante der ersten Kategorie unter der Kopfzeile in Oberflächenpixeln: {@value}. */
    private static final int SLOT_Y_UI_PX = 68;

    /** Zahl der Kategorien des Aussehens: {@value}. */
    private static final int SLOT_COUNT = 4;

    /** Kategorie Anzugfarbe: {@value}. */
    private static final int SUIT_CATEGORY = 0;

    /** Kategorie Helmform: {@value}. */
    private static final int HELMET_CATEGORY = 1;

    /** Kategorie Visierfarbe: {@value}. */
    private static final int VISOR_CATEGORY = 2;

    /** Abstand von Kategorie zu Kategorie in Oberflächenpixeln: {@value}. */
    private static final int SLOT_STEP_UI_PX = 94;

    /** Linke Kante der Platte einer Kategorie in Oberflächenpixeln: {@value}. */
    private static final int SLOT_X_UI_PX = 368;

    /** Breite der Platte einer Kategorie in Oberflächenpixeln: {@value}. */
    private static final int SLOT_WIDTH_UI_PX = 576;

    /** Höhe der Platte einer Kategorie in Oberflächenpixeln: {@value}. */
    private static final int SLOT_HEIGHT_UI_PX = 86;

    /** Linke Kante des Wahlschalters in Oberflächenpixeln: {@value}. */
    private static final int STEPPER_X_UI_PX = 370;

    /** Abstand des Wahlschalters von der Oberkante der Platte in Oberflächenpixeln: {@value}. */
    private static final int STEPPER_OFFSET_Y_UI_PX = 2;

    /** Breite des Wahlschalters einer besessenen Wahl in Oberflächenpixeln: {@value}. */
    private static final int STEPPER_WIDTH_UI_PX = 572;

    /**
     * Breite des Wahlschalters einer gesperrten Wahl, die Platz für die Kauftaste lässt, in
     * Oberflächenpixeln: {@value}.
     */
    private static final int LOCKED_STEPPER_WIDTH_UI_PX = 360;

    /** Höhe des Wahlschalters in Oberflächenpixeln: {@value}. */
    private static final int STEPPER_HEIGHT_UI_PX = 82;

    /** Linke Kante von Titel und Name einer Kategorie in Oberflächenpixeln: {@value}. */
    private static final int SLOT_TEXT_X_UI_PX = 404;

    /**
     * Abstand der Kopfzeile einer Kategorie von der Oberkante der Platte in Oberflächenpixeln:
     * {@value}.
     */
    private static final int SLOT_LABEL_OFFSET_Y_UI_PX = 16;

    /** Abstand des gewählten Namens von der Oberkante der Platte in Oberflächenpixeln: {@value}. */
    private static final int SLOT_VALUE_OFFSET_Y_UI_PX = 40;

    /** Linke Kante der Nummer der Wahl in Oberflächenpixeln: {@value}. */
    private static final int COUNT_X_UI_PX = 660;

    /** Linke Kante von Sperrhinweis und Kauftaste in Oberflächenpixeln: {@value}. */
    private static final int BUY_X_UI_PX = 748;

    /** Abstand der Kauftaste von der Oberkante der Platte in Oberflächenpixeln: {@value}. */
    private static final int BUY_OFFSET_Y_UI_PX = 38;

    /** Breite der Kauftaste in Oberflächenpixeln: {@value}. */
    private static final int BUY_WIDTH_UI_PX = 184;

    /** Höhe der Kauftaste in Oberflächenpixeln: {@value}. */
    private static final int BUY_HEIGHT_UI_PX = 30;

    /**
     * Abstand des Hinweises ERST FREISCHALTEN vom rechten Bildrand in Oberflächenpixeln: {@value}.
     */
    private static final int LOCK_HINT_RIGHT_MARGIN_UI_PX = 232;

    /**
     * Abstand des Hinweises ERST FREISCHALTEN von der Oberkante der Fusszeile in Oberflächenpixeln:
     * {@value}.
     */
    private static final int LOCK_HINT_OFFSET_Y_UI_PX = 16;

    private final ScreenNavigation navigation;
    private final ScreenServices services;
    private final LoadoutDraft draft;
    private final WardrobeMirror mirror;
    private Cosmetics look;

    /**
     * Erzeugt den Bildschirm Aussehen.
     *
     * @param navigation Wechsel zwischen den Bildschirmen
     * @param services Dienst, Tauchgang, Grafikbank und Meldungen des Fensters
     * @param draft Entwurf der Vorbereitung; liefert Klasse und Waffe der Figur und bestimmt den
     *     Rückweg
     */
    WardrobeScreen(ScreenNavigation navigation, ScreenServices services, LoadoutDraft draft) {
        this.navigation = navigation;
        this.services = services;
        this.draft = draft;
        this.mirror = new WardrobeMirror(services);
    }

    /** Lädt das gespeicherte Aussehen des Profils in den Entwurf des Aussehens. */
    void open() {
        look = services.service().profile().cosmetics();
    }

    /**
     * Zeichnet das Aussehen und führt Wahl, Kauf und Übernehmen aus. Die Figur trägt Klasse und
     * Waffe des Entwurfs der Vorbereitung; gibt es noch keinen, die der letzten gespeicherten
     * Vorbereitung.
     *
     * @param g Oberfläche des laufenden Bildes
     * @param inGameModal ohne Bedeutung für diesen Bildschirm
     */
    @Override
    public void draw(Gui g, boolean inGameModal) {
        var service = services.service();
        var profile = service.profile();
        var f = g.frame();
        g.header("AUSSEHEN", "DEIN ANZUG. DEINE FARBEN.", Tone.TEAL);
        cores(g, profile.cores());
        var diver = draft.current() != null ? draft.current().diver() : profile.loadout().diver();
        var weapon =
                draft.current() != null ? draft.current().weapon() : profile.loadout().weapon();
        mirror.draw(g, f, look, diver, weapon);
        boolean allOwned = selectors(g, service, profile);
        foot(g);
        footerButtons(g, service, allOwned);
        g.prefer("look.0");
    }

    private boolean selectors(Gui g, GameService service, Profile profile) {
        // Wahlschalter
        String[] categories = {"suit", "helmet", "visor", "trim"};
        String[] titles = {"ANZUGFARBE", "HELMFORM", "VISIERFARBE", "METALLTON"};
        String[][] names = {
            DiverArt.SUIT_NAMES, DiverArt.HELMET_NAMES, DiverArt.VISOR_NAMES, DiverArt.TRIM_NAMES
        };
        int[] values = {look.suit(), look.helmet(), look.visor(), look.trim()};
        boolean allOwned = true;
        for (int c = 0; c < SLOT_COUNT; c++) {
            int y = SLOT_Y_UI_PX + c * SLOT_STEP_UI_PX;
            g.panel(SLOT_X_UI_PX, y, SLOT_WIDTH_UI_PX, SLOT_HEIGHT_UI_PX);
            String id = Cosmetics.unlockId(categories[c], values[c]);
            boolean owned = profile.owns(id);
            allOwned &= owned;
            stepSlot(g, c, y, owned, names[c]);
            g.text(SLOT_TEXT_X_UI_PX, y + SLOT_LABEL_OFFSET_Y_UI_PX, titles[c], Pal.TEAL_5);
            valueLabel(g, y, names[c], values[c], owned);
            if (!owned) {
                var unlock = Unlock.find(id).orElseThrow();
                g.text(BUY_X_UI_PX, y + SLOT_LABEL_OFFSET_Y_UI_PX, "GESPERRT", Pal.RED_4);
                if (g.button(
                        "buy." + c,
                        BUY_X_UI_PX,
                        y + BUY_OFFSET_Y_UI_PX,
                        BUY_WIDTH_UI_PX,
                        BUY_HEIGHT_UI_PX,
                        unlock.cost() + " ♦ KAUFEN",
                        Tone.AMBER,
                        profile.canBuy(unlock))) {
                    if (service.purchase(unlock)) services.toast("Freigeschaltet");
                }
            }
        }
        return allOwned;
    }

    /** Zeichnet den Wahlschalter einer Kategorie und blättert das Aussehen beim Auslösen um. */
    private void stepSlot(Gui g, int c, int y, boolean owned, String[] names) {
        int delta =
                g.stepper(
                        "look." + c,
                        STEPPER_X_UI_PX,
                        y + STEPPER_OFFSET_Y_UI_PX,
                        owned ? STEPPER_WIDTH_UI_PX : LOCKED_STEPPER_WIDTH_UI_PX,
                        STEPPER_HEIGHT_UI_PX);
        if (delta != 0) look = cycle(look, c, delta, names.length);
    }

    /** Zeichnet den gewählten Namen einer Kategorie und seine Nummer von allen. */
    private static void valueLabel(Gui g, int y, String[] names, int value, boolean owned) {
        g.big(
                SLOT_TEXT_X_UI_PX,
                y + SLOT_VALUE_OFFSET_Y_UI_PX,
                names[value].toUpperCase(),
                owned ? Gui.TEXT : Gui.MUTED,
                BIG_TEXT_SCALE);
        g.text(
                COUNT_X_UI_PX,
                y + SLOT_LABEL_OFFSET_Y_UI_PX,
                (value + 1) + "/" + names.length,
                Gui.DIM);
    }

    private void footerButtons(Gui g, GameService service, boolean allOwned) {
        if (backButton(g)) leaveWardrobe();
        if (g.button(
                "apply",
                W - GuiMetrics.SCREEN_MARGIN_UI_PX - PRIMARY_BUTTON_WIDTH_UI_PX,
                FOOT + PRIMARY_BUTTON_OFFSET_Y_UI_PX,
                PRIMARY_BUTTON_WIDTH_UI_PX,
                PRIMARY_BUTTON_HEIGHT_UI_PX,
                "ÜBERNEHMEN",
                Tone.AMBER,
                allOwned)) {
            if (service.cosmetics(look)) {
                services.toast("Aussehen gespeichert");
                leaveWardrobe();
            }
        }
        if (!allOwned)
            g.right(
                    W - LOCK_HINT_RIGHT_MARGIN_UI_PX,
                    FOOT + LOCK_HINT_OFFSET_Y_UI_PX,
                    "ERST FREISCHALTEN",
                    Pal.RED_4);
    }

    private void leaveWardrobe() {
        look = null;
        if (draft.current() != null) navigation.loadout();
        else navigation.title();
    }

    private static Cosmetics cycle(Cosmetics look, int category, int delta, int count) {
        return switch (category) {
            case SUIT_CATEGORY ->
                    new Cosmetics(
                            Math.floorMod(look.suit() + delta, count),
                            look.helmet(),
                            look.visor(),
                            look.trim());
            case HELMET_CATEGORY ->
                    new Cosmetics(
                            look.suit(),
                            Math.floorMod(look.helmet() + delta, count),
                            look.visor(),
                            look.trim());
            case VISOR_CATEGORY ->
                    new Cosmetics(
                            look.suit(),
                            look.helmet(),
                            Math.floorMod(look.visor() + delta, count),
                            look.trim());
            default ->
                    new Cosmetics(
                            look.suit(),
                            look.helmet(),
                            look.visor(),
                            Math.floorMod(look.trim() + delta, count));
        };
    }
}
