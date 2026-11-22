package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.ScreenChrome.BIG_TEXT_SCALE;

import ch.zhaw.abyss.application.Career;
import ch.zhaw.abyss.application.GameService;
import ch.zhaw.abyss.application.Profile;
import ch.zhaw.abyss.application.SkillTree;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.gui.Gui.Tone;

import java.util.ArrayList;

/**
 * Zeichnet das Detailfeld einer Seite der Talente: Punktestand, Sperrhinweis, gewählten Knoten mit
 * fehlenden Vorstufen und die Kauftaste.
 *
 * <p>Muster: Pure Fabrication (aus {@link SkillTreePage} gelöst).
 */
final class SkillNodeDetail {
    /** Linke Kante der Texte im Detailfeld in Oberflächenpixeln: {@value}. */
    private static final int DETAIL_TEXT_X_UI_PX = 24;

    /** Oberkante des Schriftzugs GESPERRT im Detailfeld in Oberflächenpixeln: {@value}. */
    private static final int LOCKED_TITLE_Y_UI_PX = 388;

    /** Oberkante der Freischaltbedingung im Detailfeld in Oberflächenpixeln: {@value}. */
    private static final int LOCKED_REQUIREMENT_Y_UI_PX = 416;

    /** Rechte Kante des Punktestands im Detailfeld in Oberflächenpixeln: {@value}. */
    private static final int POINTS_RIGHT_X_UI_PX = 940;

    /** Oberkante des Punktestands im Detailfeld in Oberflächenpixeln: {@value}. */
    private static final int POINTS_Y_UI_PX = 386;

    /** Oberkante des Knotennamens im Detailfeld in Oberflächenpixeln: {@value}. */
    private static final int DETAIL_TITLE_Y_UI_PX = 386;

    /** Oberkante der Wirkung im Detailfeld in Oberflächenpixeln: {@value}. */
    private static final int DETAIL_EFFECT_Y_UI_PX = 414;

    /** Umbruchbreite der Wirkung im Detailfeld in Oberflächenpixeln: {@value}. */
    private static final int DETAIL_EFFECT_WIDTH_UI_PX = 640;

    /** Höchstzahl Zeilen der Wirkung im Detailfeld: {@value}. */
    private static final int DETAIL_EFFECT_MAX_LINES = 3;

    /** Oberkante der Zeile mit fehlenden Vorstufen in Oberflächenpixeln: {@value}. */
    private static final int DETAIL_REQUIRES_Y_UI_PX = 460;

    /** Linke Kante der Kauftaste in Oberflächenpixeln: {@value}. */
    private static final int BUY_BUTTON_X_UI_PX = 732;

    /** Oberkante der Kauftaste in Oberflächenpixeln: {@value}. */
    private static final int BUY_BUTTON_Y_UI_PX = 430;

    /** Breite der Kauftaste in Oberflächenpixeln: {@value}. */
    private static final int BUY_BUTTON_WIDTH_UI_PX = 208;

    /** Höhe der Kauftaste in Oberflächenpixeln: {@value}. */
    private static final int BUY_BUTTON_HEIGHT_UI_PX = 36;

    private final ScreenServices services;

    /**
     * Erzeugt das Detailfeld der Talente.
     *
     * @param services Dienst, Tauchgang, Grafikbank und Meldungen des Fensters
     */
    SkillNodeDetail(ScreenServices services) {
        this.services = services;
    }

    /**
     * Zeichnet den Sperrhinweis mit der Bedingung, die den Baum öffnet.
     *
     * @param g Oberfläche des laufenden Bildes
     * @param tree gesperrter Skill-Baum
     */
    static void locked(Gui g, SkillTree tree) {
        g.big(DETAIL_TEXT_X_UI_PX, LOCKED_TITLE_Y_UI_PX, "GESPERRT", Pal.RED_4, BIG_TEXT_SCALE);
        g.text(DETAIL_TEXT_X_UI_PX, LOCKED_REQUIREMENT_Y_UI_PX, tree.requirement(), Gui.MUTED);
    }

    /**
     * Zeichnet oben rechts im Detailfeld Rang und freie Punkte: bei einem Klassenbaum die der
     * Klasse, sonst die des Kontos.
     *
     * @param g Oberfläche des laufenden Bildes
     * @param career Talentstand
     * @param tree gezeigter Skill-Baum
     */
    static void pointsLine(Gui g, Career career, SkillTree tree) {
        String points =
                tree.classTree()
                        ? tree.diver().title().toUpperCase()
                                + " · RANG "
                                + career.rank(tree.diver())
                                + " · "
                                + career.points(tree)
                                + " P"
                        : "KONTO · RANG " + career.rank() + " · " + career.points(tree) + " P";
        g.right(POINTS_RIGHT_X_UI_PX, POINTS_Y_UI_PX, points, Pal.VIOLET_5);
    }

    /**
     * Zeichnet Name und Wirkung des Knotens und, solange er nicht erreichbar ist, die fehlenden
     * Vorstufen.
     *
     * @param g Oberfläche des laufenden Bildes
     * @param career Talentstand
     * @param shown gezeigter Knoten
     */
    static void nodeDetail(Gui g, Career career, SkillTree.SkillNode shown) {
        g.big(
                DETAIL_TEXT_X_UI_PX,
                DETAIL_TITLE_Y_UI_PX,
                shown.title().toUpperCase(),
                Gui.TEXT,
                BIG_TEXT_SCALE);
        g.wrap(
                DETAIL_TEXT_X_UI_PX,
                DETAIL_EFFECT_Y_UI_PX,
                DETAIL_EFFECT_WIDTH_UI_PX,
                shown.effect(),
                Pal.RUST_6,
                DETAIL_EFFECT_MAX_LINES);
        if (!shown.requires().isEmpty() && !career.reachable(shown)) {
            var names = new ArrayList<String>();
            for (String id : shown.requires())
                if (!career.nodes().contains(id))
                    names.add(SkillTree.SkillNode.find(id).orElseThrow().title());
            g.text(
                    DETAIL_TEXT_X_UI_PX,
                    DETAIL_REQUIRES_Y_UI_PX,
                    "Benötigt: " + String.join(", ", names),
                    Gui.DIM);
        }
    }

    /**
     * Zeichnet die Kauftaste des Knotens und kauft ihn beim Auslösen; eine Meldung sagt, ob der
     * Kauf gelang.
     *
     * @param g Oberfläche des laufenden Bildes
     * @param service Spieldienst für den Kauf
     * @param profile Profil mit Talentstand
     * @param career Talentstand, prüft Besitz und Kaufbarkeit
     * @param shown gezeigter Knoten
     */
    void buyButton(
            Gui g, GameService service, Profile profile, Career career, SkillTree.SkillNode shown) {
        boolean owned = career.nodes().contains(shown.id());
        boolean buyable = career.canBuy(shown, profile);
        String label = owned ? "AKTIV" : "FREISCHALTEN · " + shown.cost() + " P";
        if (g.button(
                "buy",
                BUY_BUTTON_X_UI_PX,
                BUY_BUTTON_Y_UI_PX,
                BUY_BUTTON_WIDTH_UI_PX,
                BUY_BUTTON_HEIGHT_UI_PX,
                label,
                Tone.VIOLET,
                buyable && !owned)) {
            if (service.purchase(shown)) {
                services.toast(
                        shown.weapon() != null
                                ? shown.weapon().title()
                                        + " freigeschaltet · in der Vorbereitung wählbar"
                                : shown.title() + " freigeschaltet");
            } else services.toast("Nicht genug Punkte");
        }
    }
}
