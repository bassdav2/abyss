package ch.zhaw.abyss.domain;

import java.util.Random;

/**
 * Leitet den Hauptstrom und die sechs Nebenströme eines Raums aus Routen-Seed, Durchlauf,
 * Schwierigkeit, Raumposition und Abzweig ab; alle Ströme entstehen genau einmal je Aufruf von
 * {@link RoomGenerator#room(int, int)}.
 *
 * <p>Muster: Pure Fabrication (trennt die Ableitung der Zufallsströme von den Schritten der
 * Raumerzeugung), Mitspieler {@link RoomGenerator}.
 */
final class RoomStreams {
    /** Obergrenze eines Prozentzugs aus einem Raumstrom. */
    static final int PERCENT = 100;

    /** Salz des Stroms für Raumzustand, Alarmverstärkung und Lecks; Wert nie ändern. */
    private static final long CONDITION_SALT = 0x5DEECE66DL;

    /** Salz des Stroms für die Bedrohung; Wert nie ändern. */
    private static final long THREAT_SALT = 0x7E4EA7L;

    /** Salz des Stroms für die Schmugglerdrohne; Wert nie ändern. */
    private static final long SMUGGLER_SALT = 0x5A5A5A5AL;

    /**
     * Salz des Stroms für die Raumtechnik; als {@code long} deklariert, damit das XOR nicht
     * vorzeichenerweitert. Wert nie ändern.
     */
    private static final long FIXTURES_SALT = 0xC0FFEE11L;

    /** Salz des Stroms für die Schwarmkontingente; Wert nie ändern. */
    private static final long HORDES_SALT = 0x6D1E5A11L;

    /** Salz des Stroms für das Oberdeck; Wert nie ändern. */
    private static final long SKY_DECK_SALT = 0x5CA1AB1EL;

    /** Mischfaktor der Raumposition im Raum-Seed; Wert nie ändern. */
    private static final long DEPTH_MIX_FACTOR = 0x9E3779B97F4A7C15L;

    /** Mischfaktor des Abzweigs im Raum-Seed; Wert nie ändern. */
    private static final long BRANCH_MIX_FACTOR = 8191L;

    /** Mischfaktor des Durchlaufs im Raum-Seed; Wert nie ändern. */
    private static final long CYCLE_MIX_FACTOR = 31337L;

    /** Mischfaktor der Schwierigkeit im Raum-Seed; Wert nie ändern. */
    private static final long PRESSURE_MIX_FACTOR = 7_777_777L;

    /** Hauptstrom: Thema, Breite, Stegvorlagen, Wellen, Gefahren, Kisten, Variante. */
    private final Random main;

    /** Strom des Raumzustands; zieht Wahl und Regeln des Zustands. */
    private final Random condition;

    /** Strom der Bedrohung. */
    private final Random threat;

    /** Strom der Schmugglerdrohne. */
    private final Random smuggler;

    /** Strom der Raumtechnik. */
    private final Random fixtures;

    /** Strom der Schwarmkontingente, einer für alle Wellen des Raums. */
    private final Random hordes;

    /** Strom des Oberdecks. */
    private final Random skyDeck;

    /**
     * Erzeugt alle Ströme eines Raums. Die Nebenströme entstehen aus dem ersten {@code nextLong}
     * einer frischen Instanz des Hauptstroms, nie aus dem Hauptstrom selbst.
     *
     * @param seed Routen-Seed
     * @param cycle Durchlauf ab 0
     * @param pressure Schwierigkeit ab 0
     * @param depth Raumposition ab 0
     * @param branch Abzweig 0 oder 1
     */
    RoomStreams(long seed, int cycle, int pressure, int depth, int branch) {
        main = random(seed, cycle, pressure, depth, branch);
        long side = random(seed, cycle, pressure, depth, branch).nextLong();
        condition = new Random(side ^ CONDITION_SALT);
        threat = new Random(side ^ THREAT_SALT);
        smuggler = new Random(side ^ SMUGGLER_SALT);
        fixtures = new Random(side ^ FIXTURES_SALT);
        hordes = new Random(side ^ HORDES_SALT);
        skyDeck = new Random(side ^ SKY_DECK_SALT);
    }

    /**
     * @return frischer Strom aus dem Raum-Seed; {@code *} bindet stärker als {@code ^}
     */
    private static Random random(long seed, int cycle, int pressure, int depth, int branch) {
        return new Random(
                seed
                        ^ DEPTH_MIX_FACTOR * (depth + 1)
                        ^ branch * BRANCH_MIX_FACTOR
                        ^ cycle * CYCLE_MIX_FACTOR
                        ^ pressure * PRESSURE_MIX_FACTOR);
    }

    /**
     * @return Hauptstrom des Raums, je Raum dasselbe Objekt
     */
    Random main() {
        return main;
    }

    /**
     * @return Strom des Raumzustands, je Raum dasselbe Objekt
     */
    Random condition() {
        return condition;
    }

    /**
     * @return Strom der Bedrohung, je Raum dasselbe Objekt
     */
    Random threat() {
        return threat;
    }

    /**
     * @return Strom der Schmugglerdrohne, je Raum dasselbe Objekt
     */
    Random smuggler() {
        return smuggler;
    }

    /**
     * @return Strom der Raumtechnik, je Raum dasselbe Objekt
     */
    Random fixtures() {
        return fixtures;
    }

    /**
     * @return Strom der Schwarmkontingente, je Raum dasselbe Objekt
     */
    Random hordes() {
        return hordes;
    }

    /**
     * @return Strom des Oberdecks, je Raum dasselbe Objekt
     */
    Random skyDeck() {
        return skyDeck;
    }
}
