package ch.zhaw.abyss.application;

import ch.zhaw.abyss.domain.RunSetup;

/** Leitet aus Profil und Auswahl der Vorbereitung die Startwerte eines neuen Tauchgangs ab. */
final class RunStart {
    private RunStart() {}

    static RunSetup setupFor(Profile profile, Loadout loadout, long seed) {
        if (!profile.owns(loadout.diver())
                || !(profile.owns(loadout.module()) || loadout.module() == loadout.diver().module())
                || !(profile.owns(loadout.weapon()) || loadout.weapon() == loadout.diver().weapon())
                || loadout.pressure() > profile.maxPressure())
            throw new IllegalArgumentException("Auswahl ist noch nicht freigeschaltet");
        return new RunSetup(
                seed,
                loadout.diver(),
                loadout.weapon(),
                loadout.module(),
                loadout.explorer(),
                loadout.pressure(),
                profile.itemPool(),
                profile.weaponPool(loadout.diver()),
                profile.bonusHealth(),
                profile.bonusKits(),
                profile.startSalvage(),
                profile.meta(loadout.diver()));
    }
}
