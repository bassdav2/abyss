package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.RunScreenLayout.FOOT;
import static ch.zhaw.abyss.ui.RunScreenLayout.H;
import static ch.zhaw.abyss.ui.RunScreenLayout.W;

import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.Player;
import ch.zhaw.abyss.domain.StatSheet;
import ch.zhaw.abyss.domain.Synergy;
import ch.zhaw.abyss.domain.Weapon;
import ch.zhaw.abyss.ui.art.DiverArt;
import ch.zhaw.abyss.ui.art.IconArt;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.gui.Gui.Tone;
import ch.zhaw.abyss.ui.pixel.Frame;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Zeichnet die Ausrüstung während eines Tauchgangs: Figur mit Werten, Waffe und Fähigkeit,
 * Upgrade-Raster mit Detail und Evolutionshinweis sowie die aktiven Synergien.
 *
 * <p>Muster: Pure Fabrication (aus {@link RunScreens} gelöst), künftig konkreter Zustand des
 * Musters State.
 */
final class InventoryScreen {
    private final Navigator nav;

    InventoryScreen(Navigator nav) {
        this.nav = nav;
    }

    void draw(Gui g) {
        var run = nav.run();
        var p = run.player();
        var s = p.stats();
        var f = g.frame();
        g.header("AUSRÜSTUNG", p.diver().title().toUpperCase(), Tone.TEAL);
        // Figur und Werte
        drawFigure(g, f, p, s);
        // Waffe und Modul
        drawGear(g, p);
        // Modulraster
        var items = new ArrayList<Item>();
        for (var item : Item.values()) if (p.stacks(item) > 0) items.add(item);
        Item shown = drawGrid(g, f, p, items);
        drawDetail(g, p, shown);
        drawSynergies(g, p);
        g.prefer(items.isEmpty() ? "resume" : "item." + items.getFirst().name());
        if (g.button("resume", W - 16 - 160, FOOT + 10, 160, 30, "WEITER  →", Tone.AMBER, true))
            nav.play();
    }

    private void drawFigure(Gui g, Frame f, Player p, StatSheet s) {
        g.panel(16, 66, 300, 414);
        g.screen(28, 78, 276, 124, Tone.TEAL);
        var look = nav.service().profile().cosmetics();
        var idle = nav.bank().diver(look, p.weapon(), p.diver()).get(DiverArt.Anim.IDLE);
        f.addRect(116, 84, 100, 112, 0xFFB8E0FF, .05);
        g.sprite(idle.get(((int) (g.time() * 4)) % idle.size()), 166, 198, 2);
        String[][] stats = {
            {"LEBEN", Math.round(p.health()) + " / " + Math.round(p.maxHealth())},
            {"SCHILD", Math.round(p.shield()) + " / " + Math.round(s.maxShield())},
            {"SCHADEN", pct(s.damage())},
            {"FÄHIGKEITSSCHADEN", pct(s.abilityDamage())},
            {"ANGRIFFSTEMPO", pct(s.attackSpeed())},
            {"REICHWEITE · FLÄCHE", pct(s.reach()) + " · " + pct(s.area())},
            {"LAUFTEMPO", pct(s.moveSpeed())},
            {"KRIT-CHANCE", Math.round(s.critChance() * 100) + " %"},
            {"KRIT-SCHADEN", "×" + String.format(Locale.ROOT, "%.1f", s.critDamage())},
            {"ERLITTEN", Math.round(s.damageTaken() * 100) + " %"},
            {"ABKLINGZEIT", Math.round(s.cooldown() * 100) + " %"},
            {
                "BRAND / KÄLTE",
                Math.round(s.burnChance() * 100) + " / " + Math.round(s.chillChance() * 100) + " %"
            },
            {"LEBENSRAUB", Math.round(s.lifesteal() * 100) + " %"},
            {"ZUSÄTZL. GESCHOSSE", "+" + s.extraProjectiles()},
            {"XP-GEWINN", pct(s.xpGain())},
        };
        for (int i = 0; i < stats.length; i++) {
            int y = 214 + i * 17;
            g.text(30, y, stats[i][0], Gui.DIM);
            g.right(302, y, stats[i][1], Pal.RUST_6);
        }
    }

    private static void drawGear(Gui g, Player p) {
        g.panel(328, 66, 302, 60);
        g.icon(IconArt.weapon(p.weapon()), 340, 78, 2);
        g.big(384, 78, p.weapon().title().toUpperCase(), Gui.TEXT, 2);
        g.text(384, 100, "STUFE " + p.weaponLevel() + "/" + Weapon.MAX_LEVEL, Pal.RUST_6);
        g.panel(642, 66, 302, 60);
        g.icon(IconArt.module(p.module()), 654, 78, 2);
        g.big(698, 78, p.module().title().toUpperCase(), Gui.TEXT, 2);
        g.text(698, 100, p.module().cost() + " ENERGIE", Pal.TEAL_5);
    }

    private static Item drawGrid(Gui g, Frame f, Player p, List<Item> items) {
        g.panel(328, 134, 616, 180);
        Item shown = null;
        for (int i = 0; i < Math.min(items.size(), 60); i++) {
            var item = items.get(i);
            int x = 340 + (i % 15) * 40, y = 144 + (i / 15) * 40;
            String id = "item." + item.name();
            g.card(id, x, y, 36, 36, MenuScreens.rarityColor(item.rarity()), true);
            if (g.focused(id) || shown == null) shown = item;
            g.icon(IconArt.item(item), x + 2, y + 2, 2);
            if (p.stacks(item) > 1) {
                String n = "" + p.stacks(item);
                f.fill(x + 34 - g.width(n) - 3, y + 24, g.width(n) + 4, 11, 0xE0000000);
                g.font().draw(f, n, x + 34 - g.width(n) - 1, y + 26, Pal.RUST_6, 1);
            }
        }
        return shown;
    }

    private static void drawDetail(Gui g, Player p, Item shown) {
        g.screen(328, 322, 616, 158, Tone.TEAL);
        if (shown == null) {
            g.wrap(
                    344,
                    338,
                    584,
                    "Noch keine Upgrades. Beute und Händler liefern sie.",
                    Gui.MUTED,
                    3);
            g.target("empty", 328, 322, 1, 1);
        } else {
            g.icon(IconArt.item(shown), 340, 334, 3);
            g.big(400, 334, shown.title().toUpperCase(), Gui.TEXT, 2);
            g.text(
                    400,
                    358,
                    shown.rarity().title().toUpperCase()
                            + "  ·  STUFE "
                            + p.stacks(shown)
                            + "/"
                            + p.maxStacks(shown),
                    MenuScreens.rarityColor(shown.rarity()));
            int ty = 386;
            ty += g.wrap(340, ty, 588, shown.effect().replace('\n', ' '), Pal.RUST_6, 2) + 4;
            ty += g.wrap(340, ty, 588, shown.description(), Gui.MUTED, 1) + 6;
            evolutionHint(g, p, shown, 340, ty);
        }
    }

    private static void drawSynergies(Gui g, Player p) {
        var resonances = Synergy.activeIn(p.items());
        var text = new StringBuilder();
        for (var synergy : resonances)
            text.append(text.isEmpty() ? "SYNERGIE: " : "  ·  ")
                    .append(synergy.title().toUpperCase());
        var fb = g.frame();
        fb.fill(0, FOOT, W, H - FOOT, 0xF0070B10);
        fb.fill(0, FOOT, W, 2, 0xFF2A3440);
        if (!text.isEmpty()) g.wrap(16, FOOT + 12, 740, text.toString(), Pal.VIOLET_4, 2);
        else g.text(16, FOOT + 18, "Noch keine Synergie aktiv.", Gui.DIM);
    }

    /** Zeigt, wohin ein Modul führt: die Entfesselung, ihr Partner und wie weit der Build ist. */
    private static void evolutionHint(
            Gui g, ch.zhaw.abyss.domain.Player p, Item item, int x, int y) {
        Item evolution = item.evolution() ? null : Item.evolutionOf(item);
        Item fromPartner = null;
        for (var candidate : Item.evolutions())
            if (candidate.partner() == item) fromPartner = candidate;
        if (item.evolution()) {
            g.text(
                    x,
                    y,
                    "ENTWICKELT AUS " + item.base().title() + " + " + item.partner().title(),
                    Pal.MYTHIC);
            return;
        }
        var target = evolution != null ? evolution : fromPartner;
        if (target == null) return;
        if (p.stacks(target) > 0) {
            g.text(x, y, "EVOLUTION: " + target.title().toUpperCase(), Pal.MYTHIC);
            return;
        }
        var base = target.base();
        boolean full = p.stacks(base) >= base.maxStacks();
        boolean partner = p.stacks(target.partner()) > 0;
        g.text(
                x,
                y,
                "→ "
                        + target.title().toUpperCase()
                        + ":  "
                        + base.title()
                        + " "
                        + p.stacks(base)
                        + "/"
                        + base.maxStacks()
                        + (full ? " ✓" : "")
                        + "  ·  "
                        + target.partner().title()
                        + (partner ? " ✓" : " fehlt"),
                full && partner ? Pal.MYTHIC : Frame.alpha(Pal.MYTHIC, .75));
    }

    private static String pct(double factor) {
        return Math.round(factor * 100) + " %";
    }
}
