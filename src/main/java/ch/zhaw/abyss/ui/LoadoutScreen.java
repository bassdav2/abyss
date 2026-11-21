package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.ScreenChrome.FOOT;
import static ch.zhaw.abyss.ui.ScreenChrome.backButton;
import static ch.zhaw.abyss.ui.ScreenChrome.cores;
import static ch.zhaw.abyss.ui.ScreenChrome.foot;

import ch.zhaw.abyss.application.GameService;
import ch.zhaw.abyss.application.Profile;
import ch.zhaw.abyss.application.SkillTree;
import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.gui.Gui.Tone;
import ch.zhaw.abyss.ui.pixel.Frame;

import java.time.LocalDate;

/**
 * Zeichnet den Bildschirm Vorbereitung: Klassenwahl in Spinden, Personalakte, Wahl von Waffe,
 * Fähigkeit und Schwierigkeit, Startoptionen und Tauchhebel; merkt sich den Seed über Besuche.
 *
 * <p>Muster: Pure Fabrication (aus {@link MenuScreens} gelöst), Mitspieler {@link LoadoutDraft}.
 */
final class LoadoutScreen {
    private final Navigator nav;
    private final LoadoutDraft draft;
    private final DiverLockers lockers;
    private final LoadoutSelectors selectors;
    private String seed = "";

    LoadoutScreen(Navigator nav, LoadoutDraft draft) {
        this.nav = nav;
        this.draft = draft;
        this.lockers = new DiverLockers(nav, draft);
        this.selectors = new LoadoutSelectors(draft);
    }

    void open() {
        var profile = nav.service().profile();
        draft.fitTo(profile);
    }

    private static SkillTree treeOf(DiverClass diver) {
        for (var tree : SkillTree.values()) if (tree.diver() == diver) return tree;
        return SkillTree.DEPTH;
    }

    void draw(Gui g) {
        var service = nav.service();
        var profile = service.profile();
        var f = g.frame();
        g.header("VORBEREITUNG", "WER TAUCHT HEUTE?", Tone.AMBER);
        cores(g, profile.cores());
        g.prefer("dive");
        DiverClass shown = lockers.draw(g, service, profile, f);
        personnelFile(g, profile, shown);
        selectors.draw(g, profile);
        startOptions(g);
        foot(g);
        footerButtons(g, service);
        diveLever(g, f);
    }

    private void personnelFile(Gui g, Profile profile, DiverClass shown) {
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

    private void startOptions(Gui g) {
        // Startoptionen
        g.panel(16, 368, 612, 104);
        boolean explorer =
                g.toggle(
                        "explorer",
                        36,
                        386,
                        576,
                        "Entdecker · mehr Leben, mehr Schaden",
                        draft.current().explorer());
        if (explorer != draft.current().explorer())
            draft.replace(draft.current().withExplorer(explorer));
        g.text(36, 430, "SEED", Gui.DIM);
        seed = g.field("seed", 80, 424, 220, seed, "zufällig");
        if (g.button("daily", 316, 422, 292, 26, "TAGESTAUCHGANG", Tone.TEAL, true))
            seed = "" + GameService.dailySeed(LocalDate.now());
    }

    private void footerButtons(Gui g, GameService service) {
        if (backButton(g)) {
            service.rememberLoadout(draft.current());
            nav.title();
        }
        if (g.button("wardrobe", 172, FOOT + 4, 180, 32, "AUSSEHEN", Tone.STEEL, true)) {
            service.rememberLoadout(draft.current());
            nav.wardrobe();
        }
    }

    private void diveLever(Gui g, Frame f) {
        // Tauchhebel
        g.panel(640, 368, 304, 104);
        g.text(656, 380, "BEREIT ZUM TAUCHEN", Pal.TEAL_5);
        boolean lamp = ((int) (g.time() * 2)) % 2 == 0;
        f.fill(920, 380, 10, 10, lamp ? Pal.GREEN_4 : Pal.GREEN_1);
        if (g.button("dive", 656, 400, 272, 48, "TAUCHEN  →", Tone.AMBER, true)) {
            long value = seed.isBlank() ? System.nanoTime() : Long.parseLong(seed);
            nav.startRun(draft.current(), value);
        }
        g.center(792, 456, seed.isBlank() ? "ZUFÄLLIGE ROUTE" : "SEED " + seed, Gui.DIM);
    }
}
