package ch.zhaw.abyss.application;

import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.RoomGenerator;

/**
 * Belohnungsregeln eines Tauchgangs als reine Funktionen: Erfahrung aus Abschüssen und, beim
 * Abschluss, aus Tiefe und Sieg.
 *
 * <p>Muster: Pure Fabrication (aus {@link GameService} gelöst), Mitspieler {@link GameService}.
 */
final class ProgressRules {
    /** Abschüsse pro Tauchgang, die voll in die Laufbahn zählen. */
    static final int KILL_CREDIT_FULL = 500;

    /** Erfahrung je Quadratwurzel der Abschüsse über der vollen Anrechnung. */
    private static final int KILL_CREDIT_PER_ROOT = 18;

    /** Erreichte Räume je Kern der Abschlussprämie. */
    private static final int ROOMS_PER_COMPLETION_CORE = 4;

    /** Kerne für einen Sieg, dazu ein Kern je Stufe der Schwierigkeit. */
    private static final int VICTORY_CORES = 3;

    /** Kerne je gewonnenem Rang des Kontos. */
    static final int RANK_UP_CORES = 3;

    /** Zuschlag auf die Erfahrung je Durchlauf als Anteil (0.5 = +50 %). */
    private static final double XP_SHARE_PER_CYCLE = .5;

    /** Zuschlag auf die Erfahrung je Stufe der Schwierigkeit als Anteil. */
    private static final double XP_SHARE_PER_PRESSURE = .2;

    /** Erfahrung für jeden Abschluss eines Tauchgangs. */
    private static final int COMPLETION_XP = 50;

    /** Erfahrung je erreichtem Raum beim Abschluss. */
    private static final long XP_PER_ROOM = 25L;

    /** Erfahrung je vollständig erreichter Sektion beim Abschluss. */
    private static final long XP_PER_SECTOR = 150L;

    /** Erfahrung für einen Sieg. */
    private static final int VICTORY_XP = 600;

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
        return KILL_CREDIT_FULL
                + Math.round(KILL_CREDIT_PER_ROOT * Math.sqrt(kills - KILL_CREDIT_FULL));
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
        int bonus =
                reached / ROOMS_PER_COMPLETION_CORE + (win ? VICTORY_CORES + run.pressure() : 0);
        double factor = 1 + career.sum(SkillTree.Perk.CORES, null);
        bonus = (int) Math.round((bonus + run.player().cores()) * factor) - run.player().cores();
        return bonus;
    }

    /**
     * @param run laufender oder beendeter Tauchgang
     * @return Faktor auf die Laufbahnerfahrung nach Durchlauf und Schwierigkeit (1 = unverändert)
     */
    static double xpMultiplier(GameRun run) {
        return 1 + XP_SHARE_PER_CYCLE * run.cycle() + XP_SHARE_PER_PRESSURE * run.pressure();
    }

    /**
     * @param reached erreichte Räume
     * @param win {@code true} bei einem Sieg
     * @return Laufbahnerfahrung für den Abschluss vor dem Faktor
     */
    static long completionXp(int reached, boolean win) {
        return COMPLETION_XP
                + reached * XP_PER_ROOM
                + (reached / RoomGenerator.SECTOR_ROOMS) * XP_PER_SECTOR
                + (win ? VICTORY_XP : 0);
    }
}
