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
     * @param p Figur mit aktuellem Build
     * @return {@code true}, wenn der Build die passende Stärke mitbringt
     */
    static boolean prepared(Threat threat, Player p) {
        var s = p.stats();
        return switch (threat) {
            case NONE -> true;
            case ARMORED -> armored(p, s);
            case FLOOD -> flood(p);
            case COLOSSUS -> colossus(s);
            case SKY -> sky(p);
            case NESTS -> nests(p, s);
            case BARRAGE -> barrage(p);
            case REGEN -> regen(s);
        };
    }

    private static boolean armored(Player p, StatSheet s) {
        return s.critChance() >= .35
                || s.burnChance() >= .3
                || p.stacks(Item.CHAIN_REACTION) >= 2
                || p.stacks(Item.ARC_COIL) >= 3;
    }

    private static boolean flood(Player p) {
        return p.stacks(Item.ORBITAL)
                        + p.stacks(Item.TESLA_FIELD)
                        + p.stacks(Item.CHAIN_REACTION)
                        + p.stacks(Item.NOVA)
                        + p.stacks(Item.BLADE_WAVE)
                        + p.stacks(Item.AREA)
                        + 3 * evolved(p)
                >= 5;
    }

    private static boolean colossus(StatSheet s) {
        return s.damage() * (1 + s.critChance() * (s.critDamage() - 1)) >= 4;
    }

    private static boolean sky(Player p) {
        return p.weapon() == Weapon.HARPOON
                || p.weapon() == Weapon.PLASMA
                || p.stacks(Item.MULTISHOT)
                                + p.stacks(Item.HOMING)
                                + p.stacks(Item.TESLA_FIELD)
                                + p.stacks(Item.ORBITAL)
                                + p.stacks(Item.JETPACK)
                        >= 4;
    }

    private static boolean nests(Player p, StatSheet s) {
        return s.damage() >= 3 || p.weaponLevel() >= 5;
    }

    private static boolean barrage(Player p) {
        return p.stacks(Item.SHIELD_CELL)
                                + p.stacks(Item.BARRIER)
                                + p.stacks(Item.PLATING)
                                + p.stacks(Item.THRUSTER)
                                + p.stacks(Item.COOLANT)
                        >= 5
                || p.module() == ActiveModule.PULSE
                || p.module() == ActiveModule.AEGIS;
    }

    private static boolean regen(StatSheet s) {
        return s.burnChance() >= .3 || s.chillChance() >= .3;
    }

    private static int evolved(Player p) {
        int count = 0;
        for (var item : Item.values()) if (item.evolution() && p.stacks(item) > 0) count++;
        return count;
    }
}
