package ch.zhaw.abyss.ui;

import ch.zhaw.abyss.application.Profile;
import ch.zhaw.abyss.domain.ActiveModule;
import ch.zhaw.abyss.domain.RunSetup;
import ch.zhaw.abyss.domain.Weapon;
import ch.zhaw.abyss.ui.art.IconArt;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.pixel.Sprite;

import java.util.ArrayList;
import java.util.List;

/**
 * Zeichnet die drei Wahlschalter der Vorbereitung für Waffe, Fähigkeit und Schwierigkeit und
 * schreibt die Wahl in den Entwurf.
 *
 * <p>Muster: Pure Fabrication (aus {@link LoadoutScreen} gelöst), Mitspieler {@link LoadoutDraft}.
 */
final class LoadoutSelectors {
    private final LoadoutDraft draft;

    LoadoutSelectors(LoadoutDraft draft) {
        this.draft = draft;
    }

    void draw(Gui g, Profile profile) {
        var weapons = ownedWeapons(profile);
        var modules = ownedModules(profile);
        cycleWeapon(g, weapons);
        cycleModule(g, modules);
        cyclePressure(g, profile);
    }

    private List<Weapon> ownedWeapons(Profile profile) {
        // Waffe, Modul, Druck
        var weapons = new ArrayList<Weapon>();
        for (var weapon : Weapon.values())
            if (profile.owns(weapon) || weapon == draft.current().diver().weapon())
                weapons.add(weapon);
        return weapons;
    }

    private List<ActiveModule> ownedModules(Profile profile) {
        var modules = new ArrayList<ActiveModule>();
        for (var module : ActiveModule.values())
            if (profile.owns(module) || module == draft.current().diver().module())
                modules.add(module);
        return modules;
    }

    private void cycleWeapon(Gui g, List<Weapon> weapons) {
        int d =
                selector(
                        g,
                        "weapon",
                        16,
                        "WAFFE",
                        IconArt.weapon(draft.current().weapon()),
                        draft.current().weapon().title(),
                        draft.current().weapon().description());
        if (d != 0)
            draft.replace(
                    draft.current()
                            .withWeapon(
                                    weapons.get(
                                            Math.floorMod(
                                                    weapons.indexOf(draft.current().weapon()) + d,
                                                    weapons.size()))));
    }

    private void cycleModule(Gui g, List<ActiveModule> modules) {
        int d =
                selector(
                        g,
                        "module",
                        328,
                        "FÄHIGKEIT · " + draft.current().module().cost() + " E",
                        IconArt.module(draft.current().module()),
                        draft.current().module().title(),
                        draft.current().module().description());
        if (d != 0)
            draft.replace(
                    draft.current()
                            .withModule(
                                    modules.get(
                                            Math.floorMod(
                                                    modules.indexOf(draft.current().module()) + d,
                                                    modules.size()))));
    }

    private void cyclePressure(Gui g, Profile profile) {
        String pressureInfo =
                draft.current().pressure() == 0
                        ? "Ein Sieg schaltet Schwierigkeit 1 frei."
                        : "+"
                                + draft.current().pressure() * 12
                                + " % Gegnerleben, +"
                                + draft.current().pressure() * 10
                                + " % Schaden.";
        int d =
                selector(
                        g,
                        "pressure",
                        640,
                        "SCHWIERIGKEIT · MAX "
                                + profile.maxPressure()
                                + "/"
                                + RunSetup.MAX_PRESSURE,
                        IconArt.misc("skull"),
                        draft.current().pressure() == 0
                                ? "Normal"
                                : "Schwierigkeit " + draft.current().pressure(),
                        pressureInfo);
        if (d != 0)
            draft.replace(
                    draft.current()
                            .withPressure(
                                    Math.floorMod(
                                            draft.current().pressure() + d,
                                            profile.maxPressure() + 1)));
    }

    private int selector(
            Gui g, String id, int x, String kicker, Sprite icon, String value, String info) {
        g.panel(x, 260, 304, 98);
        int delta = g.stepper(id, x + 2, 262, 300, 94);
        g.text(x + 36, 270, kicker, Pal.TEAL_5);
        g.icon(icon, x + 34, 288, 2);
        g.big(x + 76, 296, value, Gui.TEXT, 2);
        g.wrap(x + 36, 326, 236, info, Gui.MUTED, 2);
        return delta;
    }
}
