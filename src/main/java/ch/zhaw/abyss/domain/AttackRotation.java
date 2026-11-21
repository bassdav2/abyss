package ch.zhaw.abyss.domain;

/**
 * Rotation der Angriffsmuster eines Wächters: je Phase die feste Folge der Mustercodes, wahlweise
 * mit einem zweiten Satz für spätere Durchläufe.
 *
 * <p>Nicht zuständig für den Platz in der Folge: Die Tabelle führt keinen eigenen Zeiger. Der Platz
 * ist der Angriffszähler des Wächters ({@code enemy.attacks}); ein erzwungenes Muster belegt
 * deshalb den nächsten Platz der Folge, und ein abgebrochener Angriff lässt den Platz stehen.
 *
 * <p>Unveränderlich: Die Folgen werden beim Anlegen kopiert und nie herausgegeben.
 *
 * <p>Datentabelle: Zeile = Phase, Spalte = Platz in der Folge, Wert = Mustercode des Wächters.
 */
final class AttackRotation {
    /** Folgen des ersten Durchlaufs, Index = Phase. */
    private final int[][] firstRunCycle;

    /** Folgen ab dem zweiten Durchlauf, Index = Phase; ohne zweiten Satz dieselben Folgen. */
    private final int[][] laterRunCycles;

    private AttackRotation(int[][] firstRunCycle, int[][] laterRunCycles) {
        this.firstRunCycle = firstRunCycle;
        this.laterRunCycles = laterRunCycles;
    }

    /**
     * Legt eine Rotation an, die in jedem Durchlauf gleich ist.
     *
     * @param patternsByPhase je Phase (Index 0 bis 2) die Folge der Mustercodes
     * @return Rotation mit einem Satz Folgen
     */
    static AttackRotation of(int[][] patternsByPhase) {
        int[][] patterns = copy(patternsByPhase);
        return new AttackRotation(patterns, patterns);
    }

    /**
     * Legt eine Rotation mit einem eigenen Satz für spätere Durchläufe an.
     *
     * @param firstRunCycle je Phase die Folge der Mustercodes im ersten Durchlauf
     * @param laterRunCycles je Phase die Folge der Mustercodes ab dem zweiten Durchlauf
     * @return Rotation mit zwei Sätzen Folgen
     */
    static AttackRotation of(int[][] firstRunCycle, int[][] laterRunCycles) {
        return new AttackRotation(copy(firstRunCycle), copy(laterRunCycles));
    }

    /**
     * Liest das Muster, das an der Reihe ist: Die Folge beginnt nach ihrem letzten Platz wieder von
     * vorn.
     *
     * @param phase Phase des Wächters, 0 bis 2
     * @param attacks Angriffszähler des Wächters, mindestens 0
     * @param runCycle Durchlauf des Tauchgangs, 0 für den ersten
     * @return Mustercode an diesem Platz der Folge
     */
    int patternAt(int phase, int attacks, int runCycle) {
        int[] sequence = sequenceAt(phase, runCycle);
        return sequence[attacks % sequence.length];
    }

    /**
     * Liest die Länge der laufenden Folge, etwa um volle Umläufe der Rotation zu zählen.
     *
     * @param phase Phase des Wächters, 0 bis 2
     * @param runCycle Durchlauf des Tauchgangs, 0 für den ersten
     * @return Anzahl Plätze der Folge dieser Phase
     */
    int lengthAt(int phase, int runCycle) {
        return sequenceAt(phase, runCycle).length;
    }

    private int[] sequenceAt(int phase, int runCycle) {
        return (runCycle > 0 ? laterRunCycles : firstRunCycle)[phase];
    }

    private static int[][] copy(int[][] patternsByPhase) {
        int[][] copy = new int[patternsByPhase.length][];
        for (int phase = 0; phase < patternsByPhase.length; phase++) {
            copy[phase] = patternsByPhase[phase].clone();
        }
        return copy;
    }
}
