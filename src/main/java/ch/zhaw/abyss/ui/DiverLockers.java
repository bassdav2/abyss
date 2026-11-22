package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.IconStyle.silhouette;
import static ch.zhaw.abyss.ui.ScreenChrome.ICON_SCALE;

import ch.zhaw.abyss.application.GameService;
import ch.zhaw.abyss.application.Profile;
import ch.zhaw.abyss.application.Unlock;
import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.ui.art.DiverArt;
import ch.zhaw.abyss.ui.art.IconArt;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.gui.GuiMetrics;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.Sprite;

/**
 * Zeichnet die Spinde der Vorbereitung, je einen pro Taucherklasse, und wählt oder kauft eine
 * Klasse beim Auslösen.
 *
 * <p>Teil des Bildschirms {@link LoadoutScreen}; schreibt die gewählte Klasse in den {@link
 * LoadoutDraft}.
 */
final class DiverLockers {
    /** Abstand der linken Kanten zweier benachbarter Spinde in Oberflächenpixeln: {@value}. */
    private static final int LOCKER_PITCH_UI_PX = 122;

    /** Oberkante der Spindreihe in Oberflächenpixeln: {@value}. */
    private static final int LOCKER_Y_UI_PX = 70;

    /** Breite eines Spinds in Oberflächenpixeln: {@value}. */
    private static final int LOCKER_WIDTH_UI_PX = 114;

    /** Höhe eines Spinds in Oberflächenpixeln: {@value}. */
    private static final int LOCKER_HEIGHT_UI_PX = 178;

    /**
     * Waagrechte Mitte eines Spinds für Figur und Namensschild, ab seiner linken Kante in
     * Oberflächenpixeln: {@value}.
     */
    private static final int LOCKER_CENTER_OFFSET_X_UI_PX = 57;

    /** Einzug der Spindrückwand von der linken Spindkante in Oberflächenpixeln: {@value}. */
    private static final int BACK_WALL_INSET_X_UI_PX = 8;

    /** Abstand der Spindrückwand von der Spindoberkante in Oberflächenpixeln: {@value}. */
    private static final int BACK_WALL_OFFSET_Y_UI_PX = 22;

    /** Breite der Spindrückwand in Oberflächenpixeln: {@value}. */
    private static final int BACK_WALL_WIDTH_UI_PX = 98;

    /** Höhe der Spindrückwand in Oberflächenpixeln: {@value}. */
    private static final int BACK_WALL_HEIGHT_UI_PX = 132;

    /** Farbe der Spindrückwand (ARGB): {@value}. */
    private static final int BACK_WALL_COLOR = 0xFF0B1118;

    /** Einzug der Gitterlinien von der linken Spindkante in Oberflächenpixeln: {@value}. */
    private static final int GRID_INSET_X_UI_PX = 12;

    /** Abstand der obersten Gitterlinie von der Spindoberkante in Oberflächenpixeln: {@value}. */
    private static final int GRID_FIRST_OFFSET_Y_UI_PX = 30;

    /**
     * Abstand von der Spindoberkante, ab dem keine Gitterlinie mehr beginnt, in Oberflächenpixeln:
     * {@value}.
     */
    private static final int GRID_END_OFFSET_Y_UI_PX = 152;

    /** Senkrechter Abstand der Gitterlinien in Oberflächenpixeln: {@value}. */
    private static final int GRID_STEP_UI_PX = 12;

    /** Länge einer Gitterlinie in Oberflächenpixeln: {@value}. */
    private static final int GRID_LINE_WIDTH_UI_PX = 90;

    /** Dicke einer Gitterlinie in Oberflächenpixeln: {@value}. */
    private static final int GRID_LINE_THICKNESS_UI_PX = 2;

    /** Farbe der Gitterlinien auf der Spindrückwand (ARGB): {@value}. */
    private static final int GRID_LINE_COLOR = 0xFF111922;

    /** Abstand der Spindlampe von der linken Spindkante in Oberflächenpixeln: {@value}. */
    private static final int LAMP_OFFSET_X_UI_PX = 44;

    /** Abstand der Spindlampe von der Spindoberkante in Oberflächenpixeln: {@value}. */
    private static final int LAMP_OFFSET_Y_UI_PX = 22;

    /** Breite der Spindlampe in Oberflächenpixeln: {@value}. */
    private static final int LAMP_WIDTH_UI_PX = 26;

    /** Höhe der Spindlampe in Oberflächenpixeln: {@value}. */
    private static final int LAMP_HEIGHT_UI_PX = 4;

    /** Farbe der Spindlampe eines nicht gewählten Spinds (ARGB): {@value}. */
    private static final int LAMP_OFF_COLOR = 0xFF2A3440;

    /**
     * Einzug des Lichtscheins im gewählten Spind von der linken Spindkante in Oberflächenpixeln:
     * {@value}.
     */
    private static final int GLOW_INSET_X_UI_PX = 20;

    /** Abstand des Lichtscheins von der Spindoberkante in Oberflächenpixeln: {@value}. */
    private static final int GLOW_OFFSET_Y_UI_PX = 26;

    /** Breite des Lichtscheins in Oberflächenpixeln: {@value}. */
    private static final int GLOW_WIDTH_UI_PX = 74;

    /** Höhe des Lichtscheins in Oberflächenpixeln: {@value}. */
    private static final int GLOW_HEIGHT_UI_PX = 124;

    /** Farbe des Lichtscheins im gewählten Spind (ARGB): {@value}. */
    private static final int GLOW_COLOR = 0xFFFFD890;

    /** Deckkraft des Lichtscheins im gewählten Spind: {@value}. */
    private static final double GLOW_ALPHA = .10;

    /**
     * Bildrate der Ruheanimation im gewählten Spind in Bildern pro Sekunde, aus {@link
     * DiverArt#IDLE_FRAMES_PER_SECOND}: {@value}.
     */
    private static final int IDLE_FRAMES_PER_SECOND = DiverArt.IDLE_FRAMES_PER_SECOND;

    /**
     * Anzahl der Bilder, durch die die Ruheanimation im gewählten Spind läuft, aus {@link
     * DiverArt#IDLE_FRAME_COUNT}: {@value}.
     */
    private static final int IDLE_FRAME_COUNT = DiverArt.IDLE_FRAME_COUNT;

    /** Fusspunkt der Figur ab der Spindoberkante in Oberflächenpixeln: {@value}. */
    private static final int FIGURE_FOOT_OFFSET_Y_UI_PX = 152;

    /** Abstand des Schlosssymbols von der linken Spindkante in Oberflächenpixeln: {@value}. */
    private static final int LOCK_OFFSET_X_UI_PX = 41;

    /** Abstand des Schlosssymbols von der Spindoberkante in Oberflächenpixeln: {@value}. */
    private static final int LOCK_OFFSET_Y_UI_PX = 70;

    /** Einzug des Namensschilds von der linken Spindkante in Oberflächenpixeln: {@value}. */
    private static final int NAME_PLATE_INSET_X_UI_PX = 8;

    /** Abstand des Namensschilds von der Spindoberkante in Oberflächenpixeln: {@value}. */
    private static final int NAME_PLATE_OFFSET_Y_UI_PX = 156;

    /** Breite des Namensschilds in Oberflächenpixeln: {@value}. */
    private static final int NAME_PLATE_WIDTH_UI_PX = 98;

    /** Höhe des Namensschilds in Oberflächenpixeln: {@value}. */
    private static final int NAME_PLATE_HEIGHT_UI_PX = 14;

    /** Farbe des Namensschilds (ARGB): {@value}. */
    private static final int NAME_PLATE_COLOR = 0xFF151B22;

    /**
     * Oberkante des Klassennamens auf dem Schild ab der Spindoberkante in Oberflächenpixeln:
     * {@value}.
     */
    private static final int NAME_TEXT_OFFSET_Y_UI_PX = 159;

    private final ScreenServices services;
    private final LoadoutDraft draft;

    /**
     * Erzeugt die Spinde der Vorbereitung.
     *
     * @param services Dienst, Tauchgang, Grafikbank und Meldungen des Fensters
     * @param draft Entwurf der Vorbereitung, in den die gewählte Klasse geschrieben wird
     */
    DiverLockers(ScreenServices services, LoadoutDraft draft) {
        this.services = services;
        this.draft = draft;
    }

    /** Klassenname ohne Artikel, etwa für die Spindschilder. */
    private static String shortName(DiverClass diver) {
        String title = diver.title();
        int space = title.indexOf(' ');
        return (space > 0 ? title.substring(space + 1) : title).toUpperCase();
    }

    /**
     * Zeichnet je Taucherklasse einen Spind. Beim Auslösen wird eine freigeschaltete Klasse gewählt
     * und eine gesperrte gekauft; eine Meldung sagt, ob der Kauf gelang.
     *
     * @param g Oberfläche des laufenden Bildes
     * @param service Spieldienst für den Kauf
     * @param profile Profil mit Freischaltungen und Aussehen der Figuren
     * @param f Bildpuffer des laufenden Bildes
     * @return die fokussierte Klasse, sonst die Klasse des Entwurfs zu Beginn des Bildes
     */
    DiverClass draw(Gui g, GameService service, Profile profile, Frame f) {
        // Spinde mit den Klassen
        var divers = DiverClass.values();
        DiverClass shown = draft.current().diver();
        for (int i = 0; i < divers.length; i++) {
            var diver = divers[i];
            int x = GuiMetrics.SCREEN_MARGIN_UI_PX + i * LOCKER_PITCH_UI_PX, y = LOCKER_Y_UI_PX;
            boolean owned = profile.owns(diver);
            boolean selected = draft.current().diver() == diver;
            int accent = selected ? Pal.RUST_6 : owned ? Pal.STEEL_5 : Pal.RED_3;
            String id = "diver." + i;
            if (g.card(id, x, y, LOCKER_WIDTH_UI_PX, LOCKER_HEIGHT_UI_PX, accent, true))
                pickDiver(service, diver, owned);
            if (g.focused(id)) shown = diver;
            // Spindrückwand, Lampe, Figur
            lockerBack(f, x, y, selected);
            var sprite = idleSprite(g, profile, diver, selected);
            figure(g, sprite, x, y, owned);
            f.fill(
                    x + NAME_PLATE_INSET_X_UI_PX,
                    y + NAME_PLATE_OFFSET_Y_UI_PX,
                    NAME_PLATE_WIDTH_UI_PX,
                    NAME_PLATE_HEIGHT_UI_PX,
                    NAME_PLATE_COLOR);
            g.center(
                    x + LOCKER_CENTER_OFFSET_X_UI_PX,
                    y + NAME_TEXT_OFFSET_Y_UI_PX,
                    shortName(diver),
                    selected ? Pal.RUST_6 : Gui.DIM);
        }
        return shown;
    }

    /**
     * Wählt das Bild der Ruheanimation der Figur; nur im gewählten Spind läuft sie mit der
     * Spielzeit, sonst steht das erste Bild.
     */
    private Sprite idleSprite(Gui g, Profile profile, DiverClass diver, boolean selected) {
        return services.bank()
                .diver(profile.cosmetics(), diver.weapon(), diver)
                .get(DiverArt.Anim.IDLE)
                .get(selected ? ((int) (g.time() * IDLE_FRAMES_PER_SECOND)) % IDLE_FRAME_COUNT : 0);
    }

    private static void figure(Gui g, Sprite sprite, int x, int y, boolean owned) {
        if (owned)
            g.sprite(
                    sprite,
                    x + LOCKER_CENTER_OFFSET_X_UI_PX,
                    y + FIGURE_FOOT_OFFSET_Y_UI_PX,
                    ICON_SCALE);
        else {
            g.sprite(
                    silhouette(sprite),
                    x + LOCKER_CENTER_OFFSET_X_UI_PX,
                    y + FIGURE_FOOT_OFFSET_Y_UI_PX,
                    ICON_SCALE);
            g.icon(
                    IconArt.misc("lock"),
                    x + LOCK_OFFSET_X_UI_PX,
                    y + LOCK_OFFSET_Y_UI_PX,
                    ICON_SCALE);
        }
    }

    /**
     * Zeichnet Rückwand, Gitterlinien und Lampe eines Spinds, im gewählten Spind dazu den
     * Lichtschein.
     */
    private static void lockerBack(Frame f, int x, int y, boolean selected) {
        f.fill(
                x + BACK_WALL_INSET_X_UI_PX,
                y + BACK_WALL_OFFSET_Y_UI_PX,
                BACK_WALL_WIDTH_UI_PX,
                BACK_WALL_HEIGHT_UI_PX,
                BACK_WALL_COLOR);
        for (int yy = y + GRID_FIRST_OFFSET_Y_UI_PX;
                yy < y + GRID_END_OFFSET_Y_UI_PX;
                yy += GRID_STEP_UI_PX)
            f.fill(
                    x + GRID_INSET_X_UI_PX,
                    yy,
                    GRID_LINE_WIDTH_UI_PX,
                    GRID_LINE_THICKNESS_UI_PX,
                    GRID_LINE_COLOR);
        f.fill(
                x + LAMP_OFFSET_X_UI_PX,
                y + LAMP_OFFSET_Y_UI_PX,
                LAMP_WIDTH_UI_PX,
                LAMP_HEIGHT_UI_PX,
                selected ? Pal.RUST_6 : LAMP_OFF_COLOR);
        if (selected)
            f.addRect(
                    x + GLOW_INSET_X_UI_PX,
                    y + GLOW_OFFSET_Y_UI_PX,
                    GLOW_WIDTH_UI_PX,
                    GLOW_HEIGHT_UI_PX,
                    GLOW_COLOR,
                    GLOW_ALPHA);
    }

    private void pickDiver(GameService service, DiverClass diver, boolean owned) {
        if (owned) draft.replace(draft.current().withDiver(diver));
        else
            Unlock.find(Unlock.of(diver))
                    .ifPresent(
                            unlock -> {
                                if (service.purchase(unlock)) {
                                    draft.replace(draft.current().withDiver(diver));
                                    services.toast(diver.title() + " freigeschaltet");
                                } else services.toast("Nicht genug Kerne");
                            });
    }
}
