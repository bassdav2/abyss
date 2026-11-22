package ch.zhaw.abyss.domain;

/**
 * Beurteilt, ob der Build einer Figur auf die Bedrohung eines Raums vorbereitet ist: je Bedrohung
 * eine benannte Regel mit eigenen Schwellen.
 *
 * <p>Nicht zuständig für die Anzeigetexte der Bedrohung ({@link Threat}) und für ihre Wirkung im
 * Raum. Zustandslos: Die Regeln lesen Figur und Kennwerte nur.
 *
 * <p>Muster: Pure Fabrication (trennt die Bereitschaftsregeln von den Anzeigedaten der Bedrohung),
 * Mitspieler {@link Threat}, {@link Player}.
 */
final class BuildReadiness {
    /** Panzerschwarm: kritische Trefferchance, ab der der Build vorbereitet ist ({@value}). */
    private static final double ARMORED_CRIT_CHANCE = .35;

    /** Panzerschwarm: Brandchance je Treffer, ab der der Build vorbereitet ist ({@value}). */
    private static final double ARMORED_BURN_CHANCE = .3;

    /** Panzerschwarm: Stufen der Kettenreaktion, ab denen der Build vorbereitet ist ({@value}). */
    private static final int ARMORED_CHAIN_REACTION_COUNT = 2;

    /** Panzerschwarm: Stufen der Teslaspule, ab denen der Build vorbereitet ist ({@value}). */
    private static final int ARMORED_ARC_COIL_COUNT = 3;

    /** Flutwelle: Stufen, als die jede Evolution in der Summe der Flächen-Upgrades zählt. */
    private static final int FLOOD_EVOLUTION_WEIGHT = 3;

    /** Flutwelle: Summe der Stufen der Flächen-Upgrades, ab der der Build vorbereitet ist. */
    private static final int FLOOD_AREA_COUNT = 5;

    /**
     * Kolosse: erwarteter Schadensfaktor je Treffer, kritische Treffer eingerechnet, ab dem der
     * Build vorbereitet ist ({@value}; 1 = Grundschaden).
     */
    private static final int COLOSSUS_EXPECTED_DAMAGE_FACTOR = 4;

    /** Luftschlag: Summe der Stufen der Reichweiten-Upgrades, ab der der Build vorbereitet ist. */
    private static final int SKY_REACH_COUNT = 4;

    /**
     * Brutnester: Schadensfaktor, ab dem der Build vorbereitet ist ({@value}; 1 = Grundschaden).
     */
    private static final int NESTS_DAMAGE_FACTOR = 3;

    /** Brutnester: Werkstattstufe der Waffe, ab der der Build vorbereitet ist ({@value}). */
    private static final int NESTS_WEAPON_LEVEL = 5;

    /** Sperrfeuer: Summe der Stufen der Schutz-Upgrades, ab der der Build vorbereitet ist. */
    private static final int BARRAGE_DEFENSE_COUNT = 5;

    /** Regeneration: Brandchance je Treffer, ab der der Build vorbereitet ist ({@value}). */
    private static final double REGEN_BURN_CHANCE = .3;

    /** Regeneration: Kältechance je Treffer, ab der der Build vorbereitet ist ({@value}). */
    private static final double REGEN_CHILL_CHANCE = .3;

    private BuildReadiness() {}

    /**
     * Prüft, ob ein Build auf die Bedrohung vorbereitet ist. Die Schwellen sind bewusst so gewählt,
     * dass ein breiter Allround-Build sie selten erfüllt. Die Kennwerte der Figur werden einmal
     * gelesen und an die Regeln gereicht, die sie brauchen.
     *
     * @param threat Bedrohung des Raums
     * @param player Figur mit aktuellem Build
     * @return {@code true}, wenn der Build die passende Stärke mitbringt
     */
    static boolean prepared(Threat threat, Player player) {
        var stats = player.build.stats();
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

    /**
     * Panzerschwarm: vorbereitet ist, wer oft kritisch trifft, oft entzündet oder genug Stufen der
     * Kettenreaktion oder der Teslaspule hat; diese Treffer wirken trotz Panzer voll.
     */
    private static boolean armored(Player player, StatSheet stats) {
        return stats.critChance() >= ARMORED_CRIT_CHANCE
                || stats.burnChance() >= ARMORED_BURN_CHANCE
                || player.build.stacks(Item.CHAIN_REACTION) >= ARMORED_CHAIN_REACTION_COUNT
                || player.build.stacks(Item.ARC_COIL) >= ARMORED_ARC_COIL_COUNT;
    }

    /**
     * Flutwelle: vorbereitet ist, wer genug Stufen der Flächen-Upgrades Kreiselmesser, Teslafeld,
     * Kettenreaktion, Druckwellenkern, Klingenwelle und Druckkammer hat; jede Evolution zählt
     * mehrfach.
     */
    private static boolean flood(Player player) {
        return player.build.stacks(Item.ORBITAL)
                        + player.build.stacks(Item.TESLA_FIELD)
                        + player.build.stacks(Item.CHAIN_REACTION)
                        + player.build.stacks(Item.NOVA)
                        + player.build.stacks(Item.BLADE_WAVE)
                        + player.build.stacks(Item.AREA)
                        + FLOOD_EVOLUTION_WEIGHT * evolved(player)
                >= FLOOD_AREA_COUNT;
    }

    /**
     * Kolosse: vorbereitet ist, wer je Treffer genug Schaden erwarten kann, gerechnet als
     * Schadensfaktor mal dem Mittel aus normalen und kritischen Treffern.
     */
    private static boolean colossus(StatSheet stats) {
        return stats.damage() * (1 + stats.critChance() * (stats.critDamage() - 1))
                >= COLOSSUS_EXPECTED_DAMAGE_FACTOR;
    }

    /**
     * Luftschlag: vorbereitet ist, wer Harpunenwerfer oder Plasmawerfer führt oder genug Stufen der
     * Upgrades Mehrfachlader, Zielsucher, Teslafeld, Kreiselmesser und Druckluftdüse hat.
     */
    private static boolean sky(Player player) {
        return player.build.weapon() == Weapon.HARPOON
                || player.build.weapon() == Weapon.PLASMA
                || player.build.stacks(Item.MULTISHOT)
                                + player.build.stacks(Item.HOMING)
                                + player.build.stacks(Item.TESLA_FIELD)
                                + player.build.stacks(Item.ORBITAL)
                                + player.build.stacks(Item.JETPACK)
                        >= SKY_REACH_COUNT;
    }

    /** Brutnester: vorbereitet ist, wer hohen Schaden oder eine weit ausgebaute Waffe hat. */
    private static boolean nests(Player player, StatSheet stats) {
        return stats.damage() >= NESTS_DAMAGE_FACTOR
                || player.build.weaponLevel() >= NESTS_WEAPON_LEVEL;
    }

    /**
     * Sperrfeuer: vorbereitet ist, wer genug Stufen der Upgrades Schildzelle, Barrierenfeld,
     * Verbundpanzerung, Strömungsantrieb und Kühlkreislauf hat oder die Fähigkeit Schildimpuls oder
     * Druckschild trägt.
     */
    private static boolean barrage(Player player) {
        return player.build.stacks(Item.SHIELD_CELL)
                                + player.build.stacks(Item.BARRIER)
                                + player.build.stacks(Item.PLATING)
                                + player.build.stacks(Item.THRUSTER)
                                + player.build.stacks(Item.COOLANT)
                        >= BARRAGE_DEFENSE_COUNT
                || player.build.module() == ActiveModule.PULSE
                || player.build.module() == ActiveModule.AEGIS;
    }

    /** Regeneration: vorbereitet ist, wer oft entzündet oder oft Kälte auslöst. */
    private static boolean regen(StatSheet stats) {
        return stats.burnChance() >= REGEN_BURN_CHANCE || stats.chillChance() >= REGEN_CHILL_CHANCE;
    }

    /**
     * Zählt die Evolutionen im Build.
     *
     * @param player Figur mit aktuellem Build
     * @return Zahl der Evolutionen mit mindestens einer Stufe
     */
    private static int evolved(Player player) {
        int count = 0;
        for (var item : Item.values())
            if (item.evolution() && player.build.stacks(item) > 0) count++;
        return count;
    }
}
