package ch.zhaw.abyss.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Legt den Aufbau der Route fest: Sektionen, feste Positionen und die Raumart jeder Position.
 *
 * <p>Muster: Pure Fabrication (aus {@link RoomGenerator} gelöst), Mitspieler {@link RoomGenerator}.
 */
final class RouteMap {
    static final int SECTORS = 4;

    static final int SECTOR_ROOMS = 6;

    static final int ROOM_COUNT = SECTORS * SECTOR_ROOMS;

    private final long seed;
    private final int cycle;

    RouteMap(long seed, int cycle) {
        this.seed = seed;
        this.cycle = cycle;
    }

    static boolean fixed(int depth) {
        return depth == 0 || depth % SECTOR_ROOMS >= 4;
    }

    static boolean bossDepth(int depth) {
        return depth == ROOM_COUNT - 1 || depth % SECTOR_ROOMS == 4 && depth / SECTOR_ROOMS < 3;
    }

    static boolean workshopDepth(int depth) {
        return depth == ROOM_COUNT - 2 || depth % SECTOR_ROOMS == 5 && depth / SECTOR_ROOMS < 3;
    }

    RoomPlan.Kind kind(int depth, int branch) {
        if (depth == ROOM_COUNT - 1) return RoomPlan.Kind.BRIDGE;
        if (bossDepth(depth)) return RoomPlan.Kind.BOSS;
        if (workshopDepth(depth)) return RoomPlan.Kind.WORKSHOP;
        if (branch == 0) return RoomPlan.Kind.COMBAT;
        int sector = depth / SECTOR_ROOMS;
        var specials =
                new ArrayList<>(
                        List.of(
                                RoomPlan.Kind.ELITE,
                                RoomPlan.Kind.MERCHANT,
                                RoomPlan.Kind.SHRINE,
                                RoomPlan.Kind.CACHE));
        Collections.shuffle(specials, new Random(seed ^ sector * 104_729L ^ cycle * 17L));
        if (sector == 0) {
            // Die erste Sektion hat nur drei Abzweige; der Schwarzmarkt soll früh erreichbar sein.
            specials.remove(RoomPlan.Kind.MERCHANT);
            specials.add(0, RoomPlan.Kind.MERCHANT);
            Collections.swap(specials, 0, 1 + (int) Math.floorMod(seed, 2L));
            return specials.get(depth % SECTOR_ROOMS - 1);
        }
        return specials.get(depth % SECTOR_ROOMS);
    }
}
