package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.ScreenChrome.BIG_TEXT_SCALE;

import ch.zhaw.abyss.application.Profile;
import ch.zhaw.abyss.application.SkillTree;
import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.gui.Gui.Tone;

/**
 * Zeichnet die Personalakte der Vorbereitung für die fokussierte oder gewählte Taucherklasse:
 * Werte, Beschreibung, Talentstand, Startausrüstung und Status.
 *
 * <p>Muster: Pure Fabrication (aus {@link LoadoutScreen} gelöst), Mitspieler {@link LoadoutDraft}.
 */
final class DiverDossier {
    /** Linke Kante des Monitors der Personalakte in Oberflächenpixeln: {@value}. */
    private static final int DOSSIER_X_UI_PX = 636;

    /** Oberkante des Monitors der Personalakte in Oberflächenpixeln: {@value}. */
    private static final int DOSSIER_Y_UI_PX = 70;

    /** Breite des Monitors der Personalakte in Oberflächenpixeln: {@value}. */
    private static final int DOSSIER_WIDTH_UI_PX = 308;

    /** Höhe des Monitors der Personalakte in Oberflächenpixeln: {@value}. */
    private static final int DOSSIER_HEIGHT_UI_PX = 178;

    /** Linke Kante aller Texte der Personalakte in Oberflächenpixeln: {@value}. */
    private static final int TEXT_X_UI_PX = 648;

    /** Oberkante des Klassennamens in Oberflächenpixeln: {@value}. */
    private static final int TITLE_Y_UI_PX = 80;

    /** Oberkante der Zeile mit Leben und Tempo in Oberflächenpixeln: {@value}. */
    private static final int STATS_Y_UI_PX = 104;

    /** Oberkante der Beschreibung in Oberflächenpixeln: {@value}. */
    private static final int DESCRIPTION_Y_UI_PX = 122;

    /** Umbruchbreite der Beschreibung in Oberflächenpixeln: {@value}. */
    private static final int DESCRIPTION_WIDTH_UI_PX = 284;

    /** Höchstzahl Zeilen der Beschreibung: {@value}. */
    private static final int DESCRIPTION_MAX_LINES = 4;

    /** Abstand zwischen Beschreibung und Talentzeile in Oberflächenpixeln: {@value}. */
    private static final int PARAGRAPH_GAP_UI_PX = 8;

    /** Abstand von Talentzeile zu Startzeile in Oberflächenpixeln: {@value}. */
    private static final int LINE_STEP_UI_PX = 16;

    /** Oberkante der Statuszeile in Oberflächenpixeln: {@value}. */
    private static final int STATUS_Y_UI_PX = 230;

    private final LoadoutDraft draft;

    /**
     * Erzeugt die Personalakte der Vorbereitung.
     *
     * @param draft Entwurf der Vorbereitung; seine Klasse gilt als ausgewählt
     */
    DiverDossier(LoadoutDraft draft) {
        this.draft = draft;
    }

    private static SkillTree treeOf(DiverClass diver) {
        for (var tree : SkillTree.values()) if (tree.diver() == diver) return tree;
        return SkillTree.DEPTH;
    }

    /**
     * Zeichnet die Personalakte der angezeigten Klasse.
     *
     * @param g Oberfläche des laufenden Bildes
     * @param profile Profil mit Talentstand, Freischaltungen und Kernen
     * @param shown angezeigte Klasse: die fokussierte, sonst die gewählte
     */
    void draw(Gui g, Profile profile, DiverClass shown) {
        // Personalakte der fokussierten oder gewählten Klasse
        g.screen(
                DOSSIER_X_UI_PX,
                DOSSIER_Y_UI_PX,
                DOSSIER_WIDTH_UI_PX,
                DOSSIER_HEIGHT_UI_PX,
                Tone.TEAL);
        g.big(TEXT_X_UI_PX, TITLE_Y_UI_PX, shown.title().toUpperCase(), Gui.TEXT, BIG_TEXT_SCALE);
        g.text(
                TEXT_X_UI_PX,
                STATS_Y_UI_PX,
                Math.round(shown.health())
                        + " LEBEN  ·  TEMPO "
                        + Math.round(shown.speed() * 100)
                        + " %",
                Pal.TEAL_5);
        int dy =
                DESCRIPTION_Y_UI_PX
                        + g.wrap(
                                TEXT_X_UI_PX,
                                DESCRIPTION_Y_UI_PX,
                                DESCRIPTION_WIDTH_UI_PX,
                                shown.description(),
                                Gui.MUTED,
                                DESCRIPTION_MAX_LINES)
                        + PARAGRAPH_GAP_UI_PX;
        careerAndStartLines(g, profile, shown, dy);
        diverStatus(g, profile, shown);
    }

    private void careerAndStartLines(Gui g, Profile profile, DiverClass shown, int dy) {
        var career = profile.career();
        g.text(
                TEXT_X_UI_PX,
                dy,
                "TALENTE · RANG "
                        + career.rank(shown)
                        + " · "
                        + career.points(treeOf(shown))
                        + " P FREI",
                Pal.VIOLET_4);
        g.text(
                TEXT_X_UI_PX,
                dy + LINE_STEP_UI_PX,
                "START: " + shown.weapon().title() + " · " + shown.module().title(),
                Gui.DIM);
    }

    private void diverStatus(Gui g, Profile profile, DiverClass shown) {
        String status =
                draft.current().diver() == shown
                        ? "AUSGEWÄHLT"
                        : profile.owns(shown)
                                ? "ENTER · WÄHLEN"
                                : "KAUFEN · " + shown.unlockCost() + " ♦";
        g.text(
                TEXT_X_UI_PX,
                STATUS_Y_UI_PX,
                status,
                draft.current().diver() == shown
                        ? Pal.RUST_6
                        : profile.owns(shown) || profile.cores() >= shown.unlockCost()
                                ? Pal.TEAL_5
                                : Pal.RED_4);
    }
}
