package ch.zhaw.abyss.domain;

import java.util.List;

/**
 * Stegvorlage eines Abschnitts in Kampfräumen: welche Stege der Abschnitt bekommt, als Anteile
 * seiner Breite.
 *
 * <p>Datentabelle: eine Zeile je Vorlage; der Index ist der Zug {@code nextInt(5)} des Hauptstroms
 * in {@link LayoutGenerator}. Spalten je Steg sind Lage als Anteil der Abschnittsbreite, Höhe in
 * Welteinheiten und Breite als Anteil der Abschnittsbreite.
 *
 * @param ledges Stege in der Reihenfolge, in der sie entstehen
 */
record PlatformTemplate(List<PlatformTemplate.Ledge> ledges) {
    /** Vorlage 0: kein Steg. */
    static final PlatformTemplate EMPTY = new PlatformTemplate(List.of());

    /** Vorlage 1: ein breiter tiefer Steg in der Mitte. */
    static final PlatformTemplate SINGLE =
            new PlatformTemplate(List.of(new Ledge(.35, LayoutGenerator.LOW, .3)));

    /** Vorlage 2: zwei tiefe Stege. */
    static final PlatformTemplate PAIR =
            new PlatformTemplate(
                    List.of(
                            new Ledge(.15, LayoutGenerator.LOW, .2),
                            new Ledge(.62, LayoutGenerator.LOW, .2)));

    /** Vorlage 3: ein tiefer und ein hoher Steg als Treppe. */
    static final PlatformTemplate STAIRS =
            new PlatformTemplate(
                    List.of(
                            new Ledge(.22, LayoutGenerator.LOW, .22),
                            new Ledge(.5, LayoutGenerator.HIGH, .2)));

    /** Vorlage 4: zwei tiefe Stege mit einem hohen dazwischen. */
    static final PlatformTemplate ARCH =
            new PlatformTemplate(
                    List.of(
                            new Ledge(.1, LayoutGenerator.LOW, .17),
                            new Ledge(.4, LayoutGenerator.HIGH + 25, .2),
                            new Ledge(.72, LayoutGenerator.LOW, .17)));

    /** Alle Vorlagen in der Reihenfolge ihres Zugs; nie beschrieben. */
    private static final List<PlatformTemplate> BY_ROLL =
            List.of(EMPTY, SINGLE, PAIR, STAIRS, ARCH);

    /**
     * Ein Steg einer Vorlage.
     *
     * @param xShare linke Kante als Anteil der Abschnittsbreite (0 bis 1)
     * @param y Oberkante in Welteinheiten
     * @param widthShare Breite als Anteil der Abschnittsbreite (0 bis 1)
     */
    record Ledge(double xShare, double y, double widthShare) {}

    /**
     * Liefert die Plattformvorlage zu einem Zug.
     *
     * @param roll gezogene Vorlage 0 bis 4
     * @return Vorlage zu diesem Zug
     */
    static PlatformTemplate of(int roll) {
        return BY_ROLL.get(roll);
    }
}
