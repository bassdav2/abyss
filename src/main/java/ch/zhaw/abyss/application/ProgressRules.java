package ch.zhaw.abyss.application;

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
}
