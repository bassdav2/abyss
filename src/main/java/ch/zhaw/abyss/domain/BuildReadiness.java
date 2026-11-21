package ch.zhaw.abyss.domain;

/**
 * Beurteilt, ob der Build einer Figur auf die Bedrohung eines Raums vorbereitet ist.
 *
 * <p>Muster: Pure Fabrication (aus {@link Threat} gelöst), Mitspieler {@link Player}.
 */
final class BuildReadiness {
    private BuildReadiness() {}

    /**
     * Prüft, ob ein Build auf die Bedrohung vorbereitet ist. Die Schwellen sind bewusst so gewählt,
     * dass ein breiter Allround-Build sie selten erfüllt.
     *
     * @param threat Bedrohung des Raums
     * @param player Figur mit aktuellem Build
     * @return {@code true}, wenn der Build die passende Stärke mitbringt
     */
    static boolean prepared(Threat threat, Player player) {
        var stats = player.stats();
        return switch (threat) {
            case NONE -> true;
            case ARMORED -> armored(player, stats);
            case FLOOD -> flood(player);
            case COLOSSUS -> colossus(stats);
            case SKY -> sky(player);
            case NESTS -> nests(player, stats);
            case BARRAGE -> barrage(player);
            case REGEN -> regen(stats);
        };
    }

    private static boolean armored(Player player, StatSheet stats) {
        return stats.critChance() >= .35
                || stats.burnChance() >= .3
                || player.stacks(Item.CHAIN_REACTION) >= 2
                || player.stacks(Item.ARC_COIL) >= 3;
    }

    private static boolean flood(Player player) {
        return player.stacks(Item.ORBITAL)
                        + player.stacks(Item.TESLA_FIELD)
                        + player.stacks(Item.CHAIN_REACTION)
                        + player.stacks(Item.NOVA)
                        + player.stacks(Item.BLADE_WAVE)
                        + player.stacks(Item.AREA)
                        + 3 * evolved(player)
                >= 5;
    }

    private static boolean colossus(StatSheet stats) {
        return stats.damage() * (1 + stats.critChance() * (stats.critDamage() - 1)) >= 4;
    }

    private static boolean sky(Player player) {
        return player.weapon() == Weapon.HARPOON
                || player.weapon() == Weapon.PLASMA
                || player.stacks(Item.MULTISHOT)
                                + player.stacks(Item.HOMING)
                                + player.stacks(Item.TESLA_FIELD)
                                + player.stacks(Item.ORBITAL)
                                + player.stacks(Item.JETPACK)
                        >= 4;
    }

    private static boolean nests(Player player, StatSheet stats) {
        return stats.damage() >= 3 || player.weaponLevel() >= 5;
    }

    private static boolean barrage(Player player) {
        return player.stacks(Item.SHIELD_CELL)
                                + player.stacks(Item.BARRIER)
                                + player.stacks(Item.PLATING)
                                + player.stacks(Item.THRUSTER)
                                + player.stacks(Item.COOLANT)
                        >= 5
                || player.module() == ActiveModule.PULSE
                || player.module() == ActiveModule.AEGIS;
    }

    private static boolean regen(StatSheet stats) {
        return stats.burnChance() >= .3 || stats.chillChance() >= .3;
    }

    private static int evolved(Player player) {
        int count = 0;
        for (var item : Item.values()) if (item.evolution() && player.stacks(item) > 0) count++;
        return count;
    }
}
