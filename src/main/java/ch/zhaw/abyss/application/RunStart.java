package ch.zhaw.abyss.application;

import ch.zhaw.abyss.domain.RunSetup;

import java.time.LocalDate;

/**
 * Leitet aus Profil und Auswahl der Vorbereitung die Startwerte eines neuen Tauchgangs ab.
 *
 * <p>Nicht zuständig für das Verbuchen des Starts im Profil ({@link ProfileTransitions}) und für
 * das Sichern des ersten Raumeingangs ({@link GameService}).
 *
 * <p>Zustandslos.
 *
 * <p>Muster: Pure Fabrication (trennt Startprüfung und Startwerte vom Ablauf des Starts),
 * Mitspieler {@link Profile}, {@link Loadout}.
 */
final class RunStart {
    /** Stellenwert des Jahres im Seed JJJJMMTT. */
    private static final long DAILY_SEED_YEAR_PLACE_VALUE = 10_000L;

    /** Stellenwert des Monats im Seed JJJJMMTT. */
    private static final long DAILY_SEED_MONTH_PLACE_VALUE = 100L;

    /** Nur statische Funktionen, keine Exemplare. */
    private RunStart() {}

    /**
     * Seed des Tagestauchgangs: Alle, die am selben Tag tauchen, erhalten dieselbe Route.
     *
     * @param date Kalendertag
     * @return Seed in der Form JJJJMMTT
     */
    static long dailySeed(LocalDate date) {
        return date.getYear() * DAILY_SEED_YEAR_PLACE_VALUE
                + date.getMonthValue() * DAILY_SEED_MONTH_PLACE_VALUE
                + date.getDayOfMonth();
    }

    /**
     * Prüft die Auswahl gegen das Profil und stellt die Startwerte zusammen. Klasse, Fähigkeit und
     * Waffe müssen gekauft oder die Vorgabe der Klasse sein; die Schwierigkeit darf die
     * freigeschaltete nicht übersteigen.
     *
     * @param profile aktuelles Profil; liefert Bergungspool, Waffen, Startvorteile und die
     *     Verstärkungen der Talente
     * @param loadout Auswahl der Vorbereitung
     * @param seed Routen-Seed
     * @return Startwerte des neuen Tauchgangs
     * @throws IllegalArgumentException wenn Klasse, Waffe, Fähigkeit oder Schwierigkeit gesperrt
     *     sind
     */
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
