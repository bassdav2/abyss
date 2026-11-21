package ch.zhaw.abyss.application;

import ch.zhaw.abyss.domain.ActiveModule;
import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.RunSetup;
import ch.zhaw.abyss.domain.Weapon;

/**
 * Auswahl in der Vorbereitung als unveränderlicher Wert: wer taucht, mit welcher Waffe, welcher
 * Fähigkeit und auf welcher Schwierigkeit.
 *
 * <p>Nicht zuständig für die Frage, ob die Auswahl freigeschaltet ist; das prüft {@link
 * GameService#start}.
 *
 * @param diver Klasse
 * @param weapon Startwaffe
 * @param module Fähigkeit (früher aktives Modul)
 * @param pressure Schwierigkeit 0 bis {@link RunSetup#MAX_PRESSURE}
 * @param explorer Entdeckermodus
 */
public record Loadout(
        DiverClass diver, Weapon weapon, ActiveModule module, int pressure, boolean explorer) {
    /** Vorgabe für neue Profile: Mechanikerin mit ihrer Startausrüstung, Schwierigkeit 0. */
    public static final Loadout DEFAULT =
            new Loadout(DiverClass.MECHANIC, Weapon.WRENCH, ActiveModule.PULSE, 0, false);

    /**
     * Prüft Vollständigkeit und Schwierigkeit.
     *
     * @throws IllegalArgumentException wenn Klasse, Waffe oder Fähigkeit fehlen oder die
     *     Schwierigkeit ausserhalb von 0 bis {@link RunSetup#MAX_PRESSURE} liegt
     */
    public Loadout {
        if (diver == null || weapon == null || module == null)
            throw new IllegalArgumentException("Unvollständige Auswahl");
        if (pressure < 0 || pressure > RunSetup.MAX_PRESSURE)
            throw new IllegalArgumentException("Ungültige Schwierigkeit");
    }

    /**
     * Wechselt die Klasse samt ihrer Startausrüstung.
     *
     * @param value neue Klasse; Waffe und Fähigkeit springen auf deren Startausrüstung
     * @return geänderte Auswahl
     */
    public Loadout withDiver(DiverClass value) {
        return new Loadout(value, value.weapon(), value.module(), pressure, explorer);
    }

    /**
     * Wechselt die Waffe.
     *
     * @param value neue Waffe
     * @return geänderte Auswahl
     */
    public Loadout withWeapon(Weapon value) {
        return new Loadout(diver, value, module, pressure, explorer);
    }

    /**
     * Wechselt die Fähigkeit.
     *
     * @param value neue Fähigkeit
     * @return geänderte Auswahl
     */
    public Loadout withModule(ActiveModule value) {
        return new Loadout(diver, weapon, value, pressure, explorer);
    }

    /**
     * Wechselt die Schwierigkeit.
     *
     * @param value neue Schwierigkeit
     * @return geänderte Auswahl
     * @throws IllegalArgumentException wenn die Schwierigkeit ausserhalb des erlaubten Bereichs
     *     liegt
     */
    public Loadout withPressure(int value) {
        return new Loadout(diver, weapon, module, value, explorer);
    }

    /**
     * Schaltet den Entdeckermodus.
     *
     * @param value Entdeckermodus
     * @return geänderte Auswahl
     */
    public Loadout withExplorer(boolean value) {
        return new Loadout(diver, weapon, module, pressure, value);
    }
}
