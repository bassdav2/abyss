package ch.zhaw.abyss.application;

import ch.zhaw.abyss.domain.GameRun;

/**
 * Belohnungsregeln eines Tauchgangs als reine Funktionen: Erfahrung aus Abschüssen und, beim
 * Abschluss, aus Tiefe und Sieg.
 *
 * <p>Muster: Pure Fabrication (aus {@link GameService} gelöst), Mitspieler {@link GameService}.
 */
final class ProgressRules {
    /** Abschüsse pro Tauchgang, die voll in die Laufbahn zählen. */
    static final int KILL_CREDIT_FULL = 500;

    private ProgressRules() {}

    /**
     * Laufbahnwert der Abschüsse eines Tauchgangs. Die ersten 500 zählen voll, danach wächst der
     * Wert mit der Wurzel: Endgame-Schwärme mit zehntausenden Abschüssen bringen viel, aber nicht
     * die ganze Laufbahn auf einmal.
     *
     * @param kills Abschüsse im Tauchgang
     * @return Erfahrung dafür
     */
    static long killCredit(int kills) {
        if (kills <= KILL_CREDIT_FULL) return Math.max(0, kills);
        return KILL_CREDIT_FULL + Math.round(18 * Math.sqrt(kills - KILL_CREDIT_FULL));
    }

    /**
     * Kerne der Abschlussprämie samt Aufschlag der Kontoknoten. Der Faktor wirkt auf Prämie und
     * alle Kerne, die der Tauchgang schon trägt; zurück kommt nur der Teil über den getragenen
     * Kernen.
     *
     * @param run beendeter Tauchgang; Schwierigkeit wird nur bei einem Sieg gelesen
     * @param career Laufbahn vor der Verbuchung
     * @param reached erreichte Räume
     * @param win {@code true} bei einem Sieg
     * @return zusätzliche Kerne
     */
    static int completionCores(GameRun run, Career career, int reached, boolean win) {
        int bonus = reached / 4 + (win ? 3 + run.pressure() : 0);
        double factor = 1 + career.sum(SkillTree.Perk.CORES, null);
        bonus = (int) Math.round((bonus + run.player().cores()) * factor) - run.player().cores();
        return bonus;
    }

    /**
     * @param run laufender oder beendeter Tauchgang
     * @return Faktor auf die Laufbahnerfahrung nach Durchlauf und Schwierigkeit (1 = unverändert)
     */
    static double xpMultiplier(GameRun run) {
        return 1 + .5 * run.cycle() + .2 * run.pressure();
    }

    /**
     * @param reached erreichte Räume
     * @param win {@code true} bei einem Sieg
     * @return Laufbahnerfahrung für den Abschluss vor dem Faktor
     */
    static long completionXp(int reached, boolean win) {
        return 50 + reached * 25L + (reached / 6) * 150L + (win ? 600 : 0);
    }
}
