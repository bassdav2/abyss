package ch.zhaw.abyss.ui;

import ch.zhaw.abyss.application.Loadout;
import ch.zhaw.abyss.application.Profile;
import ch.zhaw.abyss.domain.DiverClass;

/**
 * Hält den Entwurf der Vorbereitung, den die Vorbereitung bearbeitet und das Aussehen für Vorschau
 * und Rückweg liest. Der Entwurf entsteht beim ersten Öffnen der Vorbereitung und ist danach nie
 * mehr {@code null}.
 *
 * <p>Muster: Pure Fabrication (aus {@link MenuScreens} gelöst).
 */
final class LoadoutDraft {
    private Loadout loadout;

    /**
     * Liefert den Entwurf der Vorbereitung.
     *
     * @return aktueller Entwurf; {@code null}, bis die Vorbereitung zum ersten Mal geöffnet wurde
     */
    Loadout current() {
        return loadout;
    }

    /**
     * Ersetzt den Entwurf der Vorbereitung.
     *
     * @param next neuer Entwurf
     */
    void replace(Loadout next) {
        loadout = next;
    }

    /**
     * Legt den Entwurf beim ersten Aufruf aus der letzten Vorbereitung des Profils an und passt ihn
     * an das Profil an, in dieser Reihenfolge: Eine nicht freigeschaltete Klasse wird zum
     * Mechaniker, eine nicht freigeschaltete Fähigkeit oder Waffe wird die der Klasse, eine zu hohe
     * Schwierigkeit wird die höchste erlaubte.
     *
     * @param profile Profil mit Freischaltungen, letzter Vorbereitung und höchster Schwierigkeit
     */
    void fitTo(Profile profile) {
        if (loadout == null) loadout = profile.loadout();
        if (!profile.owns(loadout.diver())) loadout = loadout.withDiver(DiverClass.MECHANIC);
        if (!profile.owns(loadout.module()) && loadout.module() != loadout.diver().module())
            loadout = loadout.withModule(loadout.diver().module());
        if (!profile.owns(loadout.weapon()) && loadout.weapon() != loadout.diver().weapon())
            loadout = loadout.withWeapon(loadout.diver().weapon());
        if (loadout.pressure() > profile.maxPressure())
            loadout = loadout.withPressure(profile.maxPressure());
    }
}
