package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.ScreenChrome.FOOT;
import static ch.zhaw.abyss.ui.ScreenChrome.cores;
import static ch.zhaw.abyss.ui.ScreenChrome.foot;

import ch.zhaw.abyss.application.Unlock;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.gui.Gui.Tone;

/**
 * Zeichnet den Bildschirm Freischalten mit neun Reitern und der Seite des gewählten Reiters:
 * Freischaltungen je Kategorie, Sammlung, Erfolge oder Synergien.
 *
 * <p>Muster: Pure Fabrication (aus {@link MenuScreens} gelöst).
 */
final class ArchiveScreen {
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

    private final Navigator nav;
    private final SynergyPage synergies;
    private final AchievementPage achievements;
    private final CollectionPage collection;
    private final UnlockPage unlocks;
    private int archiveTab;

    ArchiveScreen(Navigator nav) {
        this.nav = nav;
        this.synergies = new SynergyPage(nav);
        this.achievements = new AchievementPage(nav);
        this.collection = new CollectionPage(nav);
        this.unlocks = new UnlockPage(nav);
    }

    void open(int tab) {
        archiveTab = Math.max(0, Math.min(TABS.length - 1, tab));
        unlocks.firstPage();
    }

    /** Inhaltsbereich des Archivs rechts neben den Reitern. */
    static final int AX = 220, AY = 66, AW = 724, AH = 300;

    void draw(Gui g) {
        var profile = nav.service().profile();
        g.header("FREISCHALTEN", "WAS DU FINDEST, BLEIBT.", Tone.TEAL);
        cores(g, profile.cores());
        g.panel(16, 66, 192, 416);
        for (int i = 0; i < TABS.length; i++) {
            boolean active = i == archiveTab;
            if (g.button(
                    "tab." + i,
                    28,
                    80 + i * 44,
                    168,
                    34,
                    TABS[i],
                    active ? Tone.AMBER : Tone.STEEL,
                    true)) {
                archiveTab = i;
                unlocks.firstPage();
            }
        }
        g.prefer("tab." + archiveTab);
        foot(g);
        if (g.button("back", 16, FOOT + 10, 140, 24, "← ZURÜCK", Tone.QUIET, true)) nav.title();
        g.panel(AX - 4, AY, AW + 8, AH);
        switch (archiveTab) {
            case 6 -> collection.draw(g);
            case 7 -> achievements.draw(g);
            case 8 -> synergies.draw(g);
            default -> unlocks.draw(g, Unlock.Category.values()[archiveTab]);
        }
    }
}
