package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.ScreenChrome.BIG_TEXT_SCALE;
import static ch.zhaw.abyss.ui.ScreenChrome.ICON_SCALE;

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
    /** Linke Kante des Wahlschalters für die Waffe in Oberflächenpixeln: {@value}. */
    private static final int WEAPON_SELECTOR_X_UI_PX = 16;

    /** Linke Kante des Wahlschalters für die Fähigkeit in Oberflächenpixeln: {@value}. */
    private static final int MODULE_SELECTOR_X_UI_PX = 328;

    /** Linke Kante des Wahlschalters für die Schwierigkeit in Oberflächenpixeln: {@value}. */
    private static final int PRESSURE_SELECTOR_X_UI_PX = 640;

    /**
     * Mehr Gegnerleben je Schwierigkeitsstufe im Infotext in Prozent; die Domäne rechnet mit 15:
     * {@value}.
     */
    private static final int HEALTH_PERCENT_PER_PRESSURE = 12;

    /**
     * Mehr Schaden je Schwierigkeitsstufe im Infotext in Prozent; Kopie der Regel in {@code
     * GameRun}: {@value}.
     */
    private static final int DAMAGE_PERCENT_PER_PRESSURE = 10;

    /** Oberkante der Platte eines Wahlschalters in Oberflächenpixeln: {@value}. */
    private static final int PANEL_Y_UI_PX = 260;

    /** Breite der Platte eines Wahlschalters in Oberflächenpixeln: {@value}. */
    private static final int PANEL_WIDTH_UI_PX = 304;

    /** Höhe der Platte eines Wahlschalters in Oberflächenpixeln: {@value}. */
    private static final int PANEL_HEIGHT_UI_PX = 98;

    /** Einzug des Wahlschalters in seiner Platte in Oberflächenpixeln: {@value}. */
    private static final int STEPPER_INSET_X_UI_PX = 2;

    /** Oberkante des Wahlschalters in Oberflächenpixeln: {@value}. */
    private static final int STEPPER_Y_UI_PX = 262;

    /** Breite des Wahlschalters in Oberflächenpixeln: {@value}. */
    private static final int STEPPER_WIDTH_UI_PX = 300;

    /** Höhe des Wahlschalters in Oberflächenpixeln: {@value}. */
    private static final int STEPPER_HEIGHT_UI_PX = 94;

    /**
     * Einzug von Kopfzeile und Infotext ab der linken Plattenkante in Oberflächenpixeln: {@value}.
     */
    private static final int TEXT_X_UI_PX = 36;

    /** Oberkante der Kopfzeile eines Wahlschalters in Oberflächenpixeln: {@value}. */
    private static final int KICKER_Y_UI_PX = 270;

    /** Einzug des Symbols ab der linken Plattenkante in Oberflächenpixeln: {@value}. */
    private static final int ICON_X_UI_PX = 34;

    /** Oberkante des Symbols in Oberflächenpixeln: {@value}. */
    private static final int ICON_Y_UI_PX = 288;

    /** Einzug des gewählten Werts ab der linken Plattenkante in Oberflächenpixeln: {@value}. */
    private static final int VALUE_X_UI_PX = 76;

    /** Oberkante des gewählten Werts in Oberflächenpixeln: {@value}. */
    private static final int VALUE_Y_UI_PX = 296;

    /** Oberkante des Infotexts in Oberflächenpixeln: {@value}. */
    private static final int INFO_Y_UI_PX = 326;

    /** Umbruchbreite des Infotexts in Oberflächenpixeln: {@value}. */
    private static final int INFO_WIDTH_UI_PX = 236;

    /** Höchstzahl Zeilen des Infotexts: {@value}. */
    private static final int INFO_MAX_LINES = 2;

    private final LoadoutDraft draft;

    /**
     * Erzeugt die Wahlschalter der Vorbereitung.
     *
     * @param draft Entwurf der Vorbereitung, in den die Wahl geschrieben wird
     */
    LoadoutSelectors(LoadoutDraft draft) {
        this.draft = draft;
    }

    /**
     * Zeichnet die Wahlschalter für Waffe, Fähigkeit und Schwierigkeit und schreibt eine geänderte
     * Wahl in den Entwurf. Zur Wahl stehen die freigeschalteten Waffen und Fähigkeiten sowie die
     * der gewählten Klasse.
     *
     * @param g Oberfläche des laufenden Bildes
     * @param profile Profil mit Freischaltungen und höchster Schwierigkeit
     */
    void draw(Gui g, Profile profile) {
        var weapons = ownedWeapons(profile);
        var modules = ownedModules(profile);
        cycleWeapon(g, weapons);
        cycleModule(g, modules);
        cyclePressure(g, profile);
    }

    private List<Weapon> ownedWeapons(Profile profile) {
        // Waffe, Fähigkeit, Schwierigkeit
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
                        WEAPON_SELECTOR_X_UI_PX,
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
                        MODULE_SELECTOR_X_UI_PX,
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
                                + draft.current().pressure() * HEALTH_PERCENT_PER_PRESSURE
                                + " % Gegnerleben, +"
                                + draft.current().pressure() * DAMAGE_PERCENT_PER_PRESSURE
                                + " % Schaden.";
        int d =
                selector(
                        g,
                        "pressure",
                        PRESSURE_SELECTOR_X_UI_PX,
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
        g.panel(x, PANEL_Y_UI_PX, PANEL_WIDTH_UI_PX, PANEL_HEIGHT_UI_PX);
        int delta =
                g.stepper(
                        id,
                        x + STEPPER_INSET_X_UI_PX,
                        STEPPER_Y_UI_PX,
                        STEPPER_WIDTH_UI_PX,
                        STEPPER_HEIGHT_UI_PX);
        g.text(x + TEXT_X_UI_PX, KICKER_Y_UI_PX, kicker, Pal.TEAL_5);
        g.icon(icon, x + ICON_X_UI_PX, ICON_Y_UI_PX, ICON_SCALE);
        g.big(x + VALUE_X_UI_PX, VALUE_Y_UI_PX, value, Gui.TEXT, BIG_TEXT_SCALE);
        g.wrap(x + TEXT_X_UI_PX, INFO_Y_UI_PX, INFO_WIDTH_UI_PX, info, Gui.MUTED, INFO_MAX_LINES);
        return delta;
    }
}
