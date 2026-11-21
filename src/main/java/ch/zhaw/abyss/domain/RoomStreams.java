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
    private static final long CONDITION_SALT = 0x5DEECE66DL;
    private static final long THREAT_SALT = 0x7E4EA7L;
    private static final long SMUGGLER_SALT = 0x5A5A5A5AL;
    private static final long FIXTURES_SALT = 0xC0FFEE11L;
    private static final long HORDES_SALT = 0x6D1E5A11L;
    private static final long SKY_DECK_SALT = 0x5CA1AB1EL;
    private static final long DEPTH_MIX_FACTOR = 0x9E3779B97F4A7C15L;
    private static final long BRANCH_MIX_FACTOR = 8191L;
    private static final long CYCLE_MIX_FACTOR = 31337L;
    private static final long PRESSURE_MIX_FACTOR = 7_777_777L;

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
        condition = new Random(side ^ CONDITION_SALT);
        threat = new Random(side ^ THREAT_SALT);
        smuggler = new Random(side ^ SMUGGLER_SALT);
        fixtures = new Random(side ^ FIXTURES_SALT);
        hordes = new Random(side ^ HORDES_SALT);
        skyDeck = new Random(side ^ SKY_DECK_SALT);
    }

    private static Random random(long seed, int cycle, int pressure, int depth, int branch) {
        return new Random(
                seed
                        ^ DEPTH_MIX_FACTOR * (depth + 1)
                        ^ branch * BRANCH_MIX_FACTOR
                        ^ cycle * CYCLE_MIX_FACTOR
                        ^ pressure * PRESSURE_MIX_FACTOR);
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
