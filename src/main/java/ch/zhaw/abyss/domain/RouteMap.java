package ch.zhaw.abyss.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Legt den Aufbau der Route fest: Sektionen, feste Positionen und die Raumart jeder Position.
 *
 * <p>Nicht zuständig für den Inhalt der Räume ({@link RoomGenerator}).
 *
 * <p>Zustandslos.
 */
final class RouteMap {
    /** Anzahl Sektionen des Bootes: {@value}. */
    static final int SECTORS = 4;

    /** Räume je Sektion: {@value}. */
    static final int SECTOR_ROOMS = 6;

    /** Gesamtzahl der Raumpositionen vom Heck bis zur Brücke. */
    static final int ROOM_COUNT = SECTORS * SECTOR_ROOMS;

    /** Kennung des Hauptwegs; der Nebenabzweig hat die Kennung 1. */
    private static final int MAIN_BRANCH = 0;

    /** Platz im Sektor ab 0, ab dem die Räume fest sind (Wächter und Werkstatt). */
    private static final int FIRST_FIXED_SLOT = 4;

    /** Platz des Wächterraums im Sektor ab 0. */
    private static final int BOSS_SLOT = 4;

    /** Platz der Werkstatt im Sektor ab 0. */
    private static final int WORKSHOP_SLOT = 5;

    /**
     * Sektorindex des Kommandodecks, das statt Wächter und Werkstatt am Sektorende die Brücke hat.
     */
    private static final int BRIDGE_SECTOR = 3;

    /** Abstand der letzten Werkstatt vom Routenende in Räumen. */
    private static final int LAST_WORKSHOP_FROM_END = 2;

    /** Mischfaktor der Sektion im Seed der Sonderraumreihenfolge; Wert nie ändern. */
    private static final long SPECIALS_SECTOR_MIX_FACTOR = 104_729L;

    /** Mischfaktor des Durchlaufs im Seed der Sonderraumreihenfolge; Wert nie ändern. */
    private static final long SPECIALS_CYCLE_MIX_FACTOR = 17L;

    /**
     * Anzahl Plätze hinter dem vorgezogenen Schwarzmarkt der Hecksektion, mit denen der Seed ihn
     * tauscht: {@value}.
     */
    private static final long STERN_MERCHANT_SWAP_SLOTS = 2L;

    /** Routen-Seed. */
    private final long seed;

    /** Durchlauf ab 0. */
    private final int cycle;

    /**
     * @param seed Routen-Seed
     * @param cycle Durchlauf ab 0
     */
    RouteMap(long seed, int cycle) {
        this.seed = seed;
        this.cycle = cycle;
    }

    /**
     * Meldet, ob eine Raumposition keine Wahl zwischen zwei Räumen lässt.
     *
     * @param depth Raumposition ab 0
     * @return {@code true}, wenn es an dieser Position keine Wahl gibt
     */
    static boolean fixed(int depth) {
        return depth == 0 || depth % SECTOR_ROOMS >= FIRST_FIXED_SLOT;
    }

    /**
     * Meldet, ob auf einer Raumposition ein Wächterraum oder die Brücke liegt.
     *
     * @param depth Raumposition ab 0
     * @return {@code true} für Wächterräume und Brücke
     */
    static boolean bossDepth(int depth) {
        return depth == ROOM_COUNT - 1
                || depth % SECTOR_ROOMS == BOSS_SLOT && depth / SECTOR_ROOMS < BRIDGE_SECTOR;
    }

    /**
     * Meldet, ob auf einer Raumposition eine Werkstatt liegt.
     *
     * @param depth Raumposition ab 0
     * @return {@code true} für Werkstätten
     */
    static boolean workshopDepth(int depth) {
        return depth == ROOM_COUNT - LAST_WORKSHOP_FROM_END
                || depth % SECTOR_ROOMS == WORKSHOP_SLOT && depth / SECTOR_ROOMS < BRIDGE_SECTOR;
    }

    /**
     * Bestimmt die Raumart einer Position. Sonderräume des Nebenabzweigs folgen je Sektion einer
     * gemischten Reihenfolge aus einem eigenen {@link Random}; der Hauptstrom des Raums bleibt
     * unberührt.
     *
     * @param depth Raumposition ab 0
     * @param branch Abzweig 0 (Hauptweg) oder 1 (Nebenabzweig)
     * @return Raumart
     */
    RoomPlan.Kind kind(int depth, int branch) {
        if (depth == ROOM_COUNT - 1) return RoomPlan.Kind.BRIDGE;
        if (bossDepth(depth)) return RoomPlan.Kind.BOSS;
        if (workshopDepth(depth)) return RoomPlan.Kind.WORKSHOP;
        if (branch == MAIN_BRANCH) return RoomPlan.Kind.COMBAT;
        int sector = depth / SECTOR_ROOMS;
        var specials =
                new ArrayList<>(
                        List.of(
                                RoomPlan.Kind.ELITE,
                                RoomPlan.Kind.MERCHANT,
                                RoomPlan.Kind.SHRINE,
                                RoomPlan.Kind.CACHE));
        Collections.shuffle(
                specials,
                new Random(
                        seed
                                ^ sector * SPECIALS_SECTOR_MIX_FACTOR
                                ^ cycle * SPECIALS_CYCLE_MIX_FACTOR));
        if (sector == 0) {
            // Die erste Sektion hat nur drei Abzweige; der Schwarzmarkt soll früh erreichbar sein.
            specials.remove(RoomPlan.Kind.MERCHANT);
            specials.add(0, RoomPlan.Kind.MERCHANT);
            Collections.swap(specials, 0, 1 + (int) Math.floorMod(seed, STERN_MERCHANT_SWAP_SLOTS));
            return specials.get(depth % SECTOR_ROOMS - 1);
        }
        return specials.get(depth % SECTOR_ROOMS);
    }
}
