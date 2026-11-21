package ch.zhaw.abyss.ui;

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
    private final LoadoutDraft draft;

    DiverDossier(LoadoutDraft draft) {
        this.draft = draft;
    }

    private static SkillTree treeOf(DiverClass diver) {
        for (var tree : SkillTree.values()) if (tree.diver() == diver) return tree;
        return SkillTree.DEPTH;
    }

    void draw(Gui g, Profile profile, DiverClass shown) {
        // Personalakte der fokussierten oder gewählten Klasse
        g.screen(636, 70, 308, 178, Tone.TEAL);
        g.big(648, 80, shown.title().toUpperCase(), Gui.TEXT, 2);
        g.text(
                648,
                104,
                Math.round(shown.health())
                        + " LEBEN  ·  TEMPO "
                        + Math.round(shown.speed() * 100)
                        + " %",
                Pal.TEAL_5);
        int dy = 122 + g.wrap(648, 122, 284, shown.description(), Gui.MUTED, 4) + 8;
        var career = profile.career();
        g.text(
                648,
                dy,
                "TALENTE · RANG "
                        + career.rank(shown)
                        + " · "
                        + career.points(treeOf(shown))
                        + " P FREI",
                Pal.VIOLET_4);
        g.text(
                648,
                dy + 16,
                "START: " + shown.weapon().title() + " · " + shown.module().title(),
                Gui.DIM);
        diverStatus(g, profile, shown);
    }

    private void diverStatus(Gui g, Profile profile, DiverClass shown) {
        String status =
                draft.current().diver() == shown
                        ? "AUSGEWÄHLT"
                        : profile.owns(shown)
                                ? "ENTER · WÄHLEN"
                                : "KAUFEN · " + shown.unlockCost() + " ♦";
        g.text(
                648,
                230,
                status,
                draft.current().diver() == shown
                        ? Pal.RUST_6
                        : profile.owns(shown) || profile.cores() >= shown.unlockCost()
                                ? Pal.TEAL_5
                                : Pal.RED_4);
    }
}
