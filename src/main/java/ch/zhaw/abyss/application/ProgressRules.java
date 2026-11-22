package ch.zhaw.abyss.application;

import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.RoomGenerator;

/**
 * Belohnungsregeln eines Tauchgangs als reine Funktionen: Erfahrung der Talente aus Abschüssen und,
 * beim Abschluss, aus Tiefe und Sieg sowie die Kerne der Abschlussprämie.
 *
 * <p>Nicht zuständig dafür, was von einem Tauchgang schon verbucht ist ({@link ProgressLedger}).
 *
 * <p>Zustandslos.
 *
 * <p>Muster: Pure Fabrication (trennt die Höhe der Belohnungen von ihrer Verbuchung), Mitspieler
 * {@link ProgressLedger}.
 */
final class ProgressRules {
    /** Abschüsse je Tauchgang, die voll als Erfahrung zählen: {@value}. */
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

    /** Nur statische Regeln, keine Exemplare. */
    private ProgressRules() {}

    /**
     * Erfahrung der Talente für die Abschüsse eines Tauchgangs. Die ersten {@link
     * #KILL_CREDIT_FULL} zählen voll, danach wächst der Wert mit der Wurzel: Endgame-Schwärme mit
     * zehntausenden Abschüssen bringen viel, aber nicht alle Ränge auf einmal.
     *
     * @param kills Abschüsse im Tauchgang; negative zählen 0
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
     * @param career Talente vor der Verbuchung
     * @param reached erreichte Räume
     * @param win {@code true} bei einem Sieg
     * @return zusätzliche Kerne
     */
    static int completionCores(GameRun run, Career career, int reached, boolean win) {
        int bonus =
                reached / ROOMS_PER_COMPLETION_CORE
                        + (win ? VICTORY_CORES + run.view().pressure() : 0);
        double factor = 1 + career.sum(SkillTree.Perk.CORES, null);
        bonus =
                (int) Math.round((bonus + run.view().player().supplies().cores()) * factor)
                        - run.view().player().supplies().cores();
        return bonus;
    }

    /**
     * Faktor auf die Erfahrung einer Verbuchung: mehr je Durchlauf und je Stufe der Schwierigkeit.
     *
     * @param run laufender oder beendeter Tauchgang
     * @return Faktor auf die Erfahrung nach Durchlauf und Schwierigkeit (1 = unverändert)
     */
    static double xpMultiplier(GameRun run) {
        return 1
                + XP_SHARE_PER_CYCLE * run.view().cycle()
                + XP_SHARE_PER_PRESSURE * run.view().pressure();
    }

    /**
     * Erfahrung für den Abschluss eines Tauchgangs aus Tiefe, vollständigen Sektionen und Sieg.
     *
     * @param reached erreichte Räume
     * @param win {@code true} bei einem Sieg
     * @return Erfahrung für den Abschluss vor dem Faktor aus {@link #xpMultiplier}
     */
    static long completionXp(int reached, boolean win) {
        return COMPLETION_XP
                + reached * XP_PER_ROOM
                + (reached / RoomGenerator.SECTOR_ROOMS) * XP_PER_SECTOR
                + (win ? VICTORY_XP : 0);
    }
}
