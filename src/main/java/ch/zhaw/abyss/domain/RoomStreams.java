package ch.zhaw.abyss.domain;

import java.util.Random;

/**
 * Leitet den Hauptstrom und die sechs Nebenströme eines Raums aus Routen-Seed, Zyklus, Druckstufe,
 * Raumposition und Abzweig ab; alle Ströme entstehen genau einmal je Aufruf von {@link
 * RoomGenerator#room(int, int)}.
 *
 * <p>Muster: Pure Fabrication (aus {@link RoomGenerator} gelöst), Mitspieler {@link RoomGenerator}.
 */
final class RoomStreams {
    private final Random main;
    private final Random condition;
    private final Random threat;
    private final Random smuggler;
    private final Random fixtures;
    private final Random hordes;
    private final Random skyDeck;

    RoomStreams(long seed, int cycle, int pressure, int depth, int branch) {
        main = random(seed, cycle, pressure, depth, branch);
        long side = random(seed, cycle, pressure, depth, branch).nextLong();
        condition = new Random(side ^ 0x5DEECE66DL);
        threat = new Random(side ^ 0x7E4EA7L);
        smuggler = new Random(side ^ 0x5A5A5A5AL);
        fixtures = new Random(side ^ 0xC0FFEE11L);
        hordes = new Random(side ^ 0x6D1E5A11L);
        skyDeck = new Random(side ^ 0x5CA1AB1EL);
    }

    private static Random random(long seed, int cycle, int pressure, int depth, int branch) {
        return new Random(
                seed
                        ^ 0x9E3779B97F4A7C15L * (depth + 1)
                        ^ branch * 8191L
                        ^ cycle * 31337L
                        ^ pressure * 7_777_777L);
    }

    Random main() {
        return main;
    }

    Random condition() {
        return condition;
    }

    Random threat() {
        return threat;
    }

    Random smuggler() {
        return smuggler;
    }

    Random fixtures() {
        return fixtures;
    }

    Random hordes() {
        return hordes;
    }

    Random skyDeck() {
        return skyDeck;
    }
}
