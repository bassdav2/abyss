package ch.zhaw.abyss.application;

/**
 * Bedingung eines Erfolgs über dem Stand eines Tauchgangs und des Profils.
 *
 * <p>Zustandslos: Jede Konstante von {@link Achievement} hält ein Lambda ohne eigenen Zustand.
 *
 * <p>Muster: Strategie (Schnittstelle der Strategie), Kontext {@link Achievement}, Mitspieler
 * {@link AchievementContext}.
 */
@FunctionalInterface
interface AchievementCondition {
    /**
     * Prüft die Bedingung.
     *
     * @param context Tauchgang, Profil und schon erreichte Erfolge
     * @return {@code true}, wenn die Bedingung erfüllt ist
     */
    boolean met(AchievementContext context);
}
