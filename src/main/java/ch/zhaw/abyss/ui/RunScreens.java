package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.RunScreenLayout.CX;
import static ch.zhaw.abyss.ui.RunScreenLayout.FOOT;
import static ch.zhaw.abyss.ui.RunScreenLayout.H;
import static ch.zhaw.abyss.ui.RunScreenLayout.W;
import static ch.zhaw.abyss.ui.RunScreenLayout.footer;

import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.Offer;
import ch.zhaw.abyss.domain.RoomPlan;
import ch.zhaw.abyss.domain.Synergy;
import ch.zhaw.abyss.domain.Weapon;
import ch.zhaw.abyss.ui.art.IconArt;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.gui.Gui.Tone;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.Sprite;

import java.util.List;

/**
 * Bildschirme während eines Tauchgangs, gezeichnet über der angehaltenen Welt auf der
 * Oberflächenebene in 960 × 540: Pause, Bergung als Hologramm-Karten, Händler und Werkstatt,
 * Druckkapelle, Routenwahl mit Kamerabildern, Ausrüstung, Bootskarte und Ergebnis. Sie zeigen
 * Domänenwerte an und rufen nur öffentliche Domänenaktionen auf; Preise und Regeln prüft die
 * Domäne.
 */
final class RunScreens {
    private final Navigator nav;
    private final PauseScreen pauseScreen;
    private final MapScreen mapScreen;
    private final OutcomeScreen outcomeScreen;
    private final InventoryScreen inventoryScreen;
    private final ShrineScreen shrineScreen;
    private final RouteScreen routeScreen;

    RunScreens(Navigator nav) {
        this.nav = nav;
        this.pauseScreen = new PauseScreen(nav);
        this.mapScreen = new MapScreen(nav);
        this.outcomeScreen = new OutcomeScreen(nav);
        this.inventoryScreen = new InventoryScreen(nav);
        this.shrineScreen = new ShrineScreen(nav);
        this.routeScreen = new RouteScreen(nav);
    }

    /**
     * Leitet weiter an {@link PauseScreen#draw(Gui)}.
     *
     * @param g Oberfläche des Bildes
     */
    void pause(Gui g) {
        pauseScreen.draw(g);
    }

    /**
     * Leitet weiter an {@link MapScreen#draw(Gui)}.
     *
     * @param g Oberfläche des Bildes
     */
    void map(Gui g) {
        mapScreen.draw(g);
    }

    /**
     * Leitet weiter an {@link OutcomeScreen#draw(Gui)}.
     *
     * @param g Oberfläche des Bildes
     */
    void outcome(Gui g) {
        outcomeScreen.draw(g);
    }

    /**
     * Leitet weiter an {@link InventoryScreen#draw(Gui)}.
     *
     * @param g Oberfläche des Bildes
     */
    void inventory(Gui g) {
        inventoryScreen.draw(g);
    }

    /**
     * Leitet weiter an {@link ShrineScreen#draw(Gui)}.
     *
     * @param g Oberfläche des Bildes
     */
    void shrine(Gui g) {
        shrineScreen.draw(g);
    }

    /**
     * Leitet weiter an {@link ShrineScreen#acceptDeal(int)}.
     *
     * @param index Index
     */
    void acceptDeal(int index) {
        shrineScreen.acceptDeal(index);
    }

    /**
     * Leitet weiter an {@link RouteScreen#draw(Gui)}.
     *
     * @param g Oberfläche des Bildes
     */
    void route(Gui g) {
        routeScreen.draw(g);
    }

    /**
     * Leitet weiter an {@link RouteScreen#chooseRoute(int)}.
     *
     * @param index Index
     */
    void chooseRoute(int index) {
        routeScreen.chooseRoute(index);
    }

    // --- Bergung, Händlerin, Werkstatt -----------------------------------------------------------

    void reward(Gui g) {
        var run = nav.run();
        var p = run.player();
        var kind = run.room().kind();
        String kicker, title;
        switch (kind) {
            case MERCHANT -> {
                kicker = "SCHWARZMARKT";
                title = "„ALLES HAT SEINEN PREIS.“";
            }
            case WORKSHOP -> {
                kicker = "WERKSTATT";
                title = run.repaired() ? "REPARIERT. VOLLE ENERGIE." : "DURCHATMEN.";
            }
            case ELITE -> {
                kicker = "SELTENE BEUTE";
                title = "MACH DIESEN RUN ZU DEINEM.";
            }
            case BOSS -> {
                kicker = "BOSS-BEUTE";
                title = "DIE BEUTE EINES BOSSES.";
            }
            default -> {
                kicker = "BEUTEKAPSEL";
                title = "WÄHLE EIN UPGRADE.";
            }
        }
        boolean shop = kind == RoomPlan.Kind.MERCHANT || kind == RoomPlan.Kind.WORKSHOP;
        g.header(kicker, title, shop ? Tone.AMBER : Tone.TEAL);
        var offers = run.offers();
        if (shop || offers.size() > 4) {
            int columns = 4, w = 222, h = 168, gap = 12;
            int left = CX - (columns * w + (columns - 1) * gap) / 2;
            for (int i = 0; i < offers.size(); i++)
                compactCard(
                        g,
                        offers.get(i),
                        i,
                        left + (i % columns) * (w + gap),
                        72 + (i / columns) * (h + 14),
                        w,
                        h);
        } else cards(g, offers, 76);
        g.prefer("offer.0");
        footer(
                g,
                p.salvage(),
                p.repairKits(),
                p.stats().maxRepairKits(),
                p.health(),
                p.maxHealth());
        String leave = offers.isEmpty() || shop ? "FERTIG  →" : "SPÄTER";
        if (g.button("leave", W - 16 - 160, FOOT + 10, 160, 30, leave, Tone.STEEL, true))
            nav.play();
    }

    /** Grosse Karten nebeneinander, mittig und leicht schwebend. */
    private void cards(Gui g, List<Offer> offers, int top) {
        int count = Math.max(1, offers.size());
        int w = count >= 4 ? 208 : 236, gap = count >= 4 ? 14 : 22;
        int left = CX - (count * w + (count - 1) * gap) / 2;
        for (int i = 0; i < offers.size(); i++) {
            int bob = (int) Math.round(Math.sin(g.time() * 2 + i * 1.3) * 2);
            fullCard(g, offers.get(i), i, left + i * (w + gap), top + bob, w, 386);
        }
    }

    // --- Überladung: Levelaufstieg mitten im Kampf -----------------------------------------------

    /** Während der Levelauswahl lösen Karten {@link #chooseLevel(int)} statt einer Bergung aus. */
    private boolean levelMode;

    void levelUp(Gui g) {
        var run = nav.run();
        var p = run.player();
        int shown = p.level() - run.pendingLevelUps() + 1;
        g.header(
                "LEVEL " + shown,
                run.pendingLevelUps() > 1
                        ? "WÄHLE · NOCH " + (run.pendingLevelUps() - 1) + " WEITERE"
                        : "WÄHLE EIN UPGRADE",
                Tone.VIOLET);
        levelMode = true;
        cards(g, run.levelOffers(), 76);
        levelMode = false;
        g.prefer("offer.0");
        var f = g.frame();
        f.fill(0, FOOT, W, H - FOOT, 0xF0070B10);
        f.fill(0, FOOT, W, 2, 0xFF2A3440);
        g.big(16, FOOT + 16, "LEVEL " + p.level(), Pal.VIOLET_4, 2);
        g.text(
                160,
                FOOT + 20,
                "UPGRADES "
                        + p.items().values().stream().mapToInt(Integer::intValue).sum()
                        + "   ·   LEBEN "
                        + Math.round(p.health())
                        + "/"
                        + Math.round(p.maxHealth())
                        + "   ·   DIE ZEIT STEHT STILL   ·   ZIFFERN 1–4 WÄHLEN",
                Gui.MUTED);
    }

    void chooseLevel(int index) {
        var run = nav.run();
        var offers = run.levelOffers();
        if (index < 0 || index >= offers.size()) return;
        if (nav.service().chooseLevelUp(offers.get(index))) {
            if (run.pendingLevelUps() == 0) nav.play();
        } else nav.toast("Nicht möglich");
    }

    private void fullCard(Gui g, Offer offer, int index, int x, int y, int w, int h) {
        var p = nav.run().player();
        boolean enabled = possible(offer);
        int accent = accent(offer);
        String id = "offer." + index;
        if (g.card(id, x, y, w, h, accent, enabled)) {
            if (levelMode) chooseLevel(index);
            else choose(index);
        }
        boolean focused = g.focused(id);
        var f = g.frame();
        boolean evolution = offer.type() == Offer.Type.ITEM && offer.item().evolution();
        if (evolution)
            // Entfesselung: schillernder Rahmen, der um die Karte läuft
            for (int i = 0; i < 2 * (w + h); i += 2) {
                int px, py;
                if (i < w) {
                    px = x + i;
                    py = y - 2;
                } else if (i < w + h) {
                    px = x + w + 1;
                    py = y + i - w;
                } else if (i < 2 * w + h) {
                    px = x + w - (i - w - h);
                    py = y + h + 1;
                } else {
                    px = x - 2;
                    py = y + h - (i - 2 * w - h);
                }
                f.fill(px, py, 2, 2, Pal.prism(i / 160.0 - g.time() * .6));
            }
        g.text(x + 10, y + 4, tag(offer), Pal.mix(accent, Pal.WHITE, .2));
        // Symbolschacht
        int cx = x + w / 2;
        f.fill(cx - 40, y + 28, 80, 80, 0xFF03080C);
        f.rect(cx - 40, y + 28, 80, 80, Frame.alpha(accent, .5));
        if (focused) f.addRect(cx - 39, y + 29, 78, 78, accent, .08 + .04 * Math.sin(g.time() * 6));
        g.icon(icon(offer), cx - 32, y + 36, 4);
        int ty = y + 122;
        ty += g.wrap(x + 12, ty, w - 24, offer.title().toUpperCase(), Gui.TEXT, 2, 2) + 8;
        String effect = offer.effect().replace('\n', ' ');
        // Die Wirkung ist das Wichtigste auf der Karte: gross, wenn sie hineinpasst.
        int scale = g.fit(effect, w - 24, 4);
        ty += g.wrap(x + 12, ty, w - 24, effect, Pal.RUST_6, scale == 2 ? 4 : 5, scale) + 8;
        if (evolution)
            g.wrap(
                    x + 12,
                    ty,
                    w - 24,
                    "Aus " + offer.item().base().title() + " + " + offer.item().partner().title(),
                    Pal.MYTHIC,
                    3);
        else if (offer.type() == Offer.Type.ITEM)
            g.wrap(x + 12, ty, w - 24, offer.item().description(), Gui.MUTED, 3);
        if (offer.type() == Offer.Type.ITEM && !evolution) {
            var completes = Synergy.completedBy(p.items(), offer.item());
            if (!completes.isEmpty()) {
                f.fill(x + 2, y + h - 62, w - 4, 18, 0x60401A60);
                g.center(
                        cx,
                        y + h - 57,
                        "+ SYNERGIE " + completes.getFirst().title().toUpperCase(),
                        Pal.VIOLET_4);
            }
            var next = Item.evolutionOf(offer.item());
            if (next != null && p.stacks(next) == 0)
                g.center(
                        cx,
                        y + h - 76,
                        "→ " + next.title().toUpperCase() + " mit " + next.partner().title(),
                        Frame.alpha(Pal.MYTHIC, .8));
        }
        String action =
                "["
                        + (index + 1)
                        + "] "
                        + (offer.type() == Offer.Type.WEAPON ? "AUSRÜSTEN" : "NEHMEN");
        g.bigCenter(
                cx,
                y + h - 30,
                enabled ? action : "NICHT MÖGLICH",
                enabled ? Pal.RUST_6 : Gui.DIM,
                2);
    }

    private void compactCard(Gui g, Offer offer, int index, int x, int y, int w, int h) {
        var p = nav.run().player();
        boolean affordable = p.salvage() >= offer.price();
        boolean enabled = possible(offer) && affordable;
        int accent = accent(offer);
        String id = "offer." + index;
        if (g.card(id, x, y, w, h, accent, enabled)) choose(index);
        g.text(x + 8, y + 4, tag(offer), Pal.mix(accent, Pal.WHITE, .2));
        g.icon(icon(offer), x + 10, y + 26, 3);
        g.wrap(x + 66, y + 28, w - 76, offer.title().toUpperCase(), Gui.TEXT, 3);
        g.wrap(x + 10, y + 80, w - 20, offer.effect().replace('\n', ' '), Pal.RUST_6, 4);
        if (offer.type() == Offer.Type.ITEM) {
            var completes = Synergy.completedBy(p.items(), offer.item());
            if (!completes.isEmpty())
                g.text(
                        x + 10,
                        y + h - 42,
                        "+ SYNERGIE " + completes.getFirst().title().toUpperCase(),
                        Pal.VIOLET_4);
        }
        String price = offer.price() > 0 ? offer.price() + " SCHROTT" : "GRATIS";
        g.text(x + 10, y + h - 22, "[" + (index + 1) + "]", Gui.DIM);
        String label = possible(offer) ? price : "VOLL";
        g.big(
                x + w - 10 - g.font().width(label, 2),
                y + h - 26,
                label,
                !possible(offer) ? Gui.DIM : affordable ? Pal.RUST_6 : Pal.RED_4,
                2);
    }

    private boolean possible(Offer offer) {
        var p = nav.run().player();
        return switch (offer.type()) {
            case ITEM -> p.stacks(offer.item()) < p.maxStacks(offer.item());
            case REPAIR_KIT -> p.repairKits() < p.stats().maxRepairKits();
            case HEAL -> p.health() < p.maxHealth();
            case WEAPON_UPGRADE -> p.weaponLevel() < Weapon.MAX_LEVEL;
            default -> true;
        };
    }

    private static int accent(Offer offer) {
        return switch (offer.type()) {
            case ITEM -> MenuScreens.rarityColor(offer.item().rarity());
            case WEAPON, WEAPON_UPGRADE -> Pal.RUST_5;
            default -> Pal.GREEN_4;
        };
    }

    private String tag(Offer offer) {
        var p = nav.run().player();
        return switch (offer.type()) {
            case ITEM ->
                    offer.item().evolution()
                            ? "EVOLUTION"
                            : offer.item().rarity().title().toUpperCase()
                                    + " "
                                    + (p.stacks(offer.item()) + 1)
                                    + "/"
                                    + p.maxStacks(offer.item());
            case WEAPON -> "WAFFE";
            case WEAPON_UPGRADE -> "STUFE " + (p.weaponLevel() + 1) + "/" + Weapon.MAX_LEVEL;
            default -> "VORRAT";
        };
    }

    private Sprite icon(Offer offer) {
        var p = nav.run().player();
        return switch (offer.type()) {
            case ITEM -> IconArt.item(offer.item());
            case WEAPON -> IconArt.weapon(offer.weapon());
            case REPAIR_KIT -> IconArt.misc("kit");
            case HEAL -> IconArt.misc("heart");
            case WEAPON_UPGRADE -> IconArt.weapon(p.weapon());
            case SUPPLIES -> IconArt.misc("cache");
        };
    }

    /**
     * Nimmt ein Angebot per Index, etwa über die Zifferntasten.
     *
     * @param index Index in den aktuellen Angeboten
     */
    void choose(int index) {
        var run = nav.run();
        if (index < 0 || index >= run.offers().size()) return;
        boolean shop =
                run.room().kind() == RoomPlan.Kind.MERCHANT
                        || run.room().kind() == RoomPlan.Kind.WORKSHOP;
        if (nav.service().take(run.offers().get(index))) {
            if (!shop) nav.play();
        } else nav.toast("Nicht möglich");
    }
}
