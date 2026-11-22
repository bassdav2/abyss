package ch.zhaw.abyss.domain;

import java.util.List;

/**
 * Wendet die aktiven Synergien auf die berechneten Werte an und kappt sie zum fertigen {@link
 * StatSheet}.
 *
 * <p>Ein Exemplar entsteht je Berechnung und hält nur die zwölf Werte, die eine Synergie ändern
 * kann (Parameterobjekt, V28). Jede Synergie ändert jeden Wert höchstens einmal und wirkt hinter
 * dem Grundausdruck; die Kappungen kommen zuletzt.
 *
 * <p>Muster: Pure Fabrication (trennt Synergien und Kappungen von der Rechnung der Grundwerte),
 * Mitspieler {@link StatCalculator}, {@link AttackStatCalculator}.
 */
final class StatAdjustments {
    /** Faktor des Feuersturms auf den Brandschaden ({@value}). */
    private static final double FIRESTORM_BURN_POWER_FACTOR = 1.5;

    /** Zusätzliche Kältechance des Permafrosts ({@value}). */
    private static final double PERMAFROST_CHILL_CHANCE = .15;

    /** Zusätzliche kritische Chance des Scharfschützen ({@value}). */
    private static final double MARKSMAN_CRIT_CHANCE = .08;

    /** Zusätzlicher Energieschild der Festung ({@value}). */
    private static final int FORTRESS_SHIELD = 20;

    /** Zusätzlicher Lebensraub des Blutkreislaufs ({@value}). */
    private static final double BLOODLINE_LIFESTEAL_SHARE = .03;

    /** Zusätzliche Höchstenergie des Energiekreislaufs ({@value}). */
    private static final int POWER_LOOP_ENERGY = 20;

    /** Zusätzliche Energie je Sekunde des Energiekreislaufs ({@value}). */
    private static final int POWER_LOOP_ENERGY_REGEN_PER_SECOND = 2;

    /** Faktor des Sturmläufers auf alle Abklingzeiten ({@value}). */
    private static final double SLIPSTREAM_COOLDOWN_FACTOR = .9;

    /** Faktor des Sturmläufers auf das Lauftempo ({@value}). */
    private static final double SLIPSTREAM_MOVE_FACTOR = 1.05;

    /** Schrott-Zuschlag des Schrotthändlers ({@value}). */
    private static final double SCRAPPER_SCRAP_SHARE = .2;

    /** Zusätzliche Medkit-Plätze des Schrotthändlers ({@value}). */
    private static final int SCRAPPER_MEDKIT_BONUS = 1;

    /** Schadensfaktor des Schwergewichts ({@value}). */
    private static final double HEAVYWEIGHT_DAMAGE_FACTOR = 1.1;

    /** Obergrenze des Lebensraubs mit Blutsauger ({@value}). */
    private static final double BLOOD_PACT_MAX_LIFESTEAL_SHARE = .4;

    /** Obergrenze des Lebensraubs ohne Blutsauger ({@value}). */
    private static final double MAX_LIFESTEAL_SHARE = .25;

    /** Obergrenze der Brandchance ({@value}). */
    private static final double MAX_BURN_CHANCE = .9;

    /** Obergrenze der Kältechance ({@value}). */
    private static final double MAX_CHILL_CHANCE = .9;

    /** Höchstenergie in Energiepunkten. */
    private double energy;

    /** Schadensfaktor für Waffe und Geschosse. */
    private double damage;

    /** Lauftempofaktor. */
    private double move;

    /** Faktor aller Abklingzeiten. */
    private double cooldown;

    /** Kritische Trefferchance vor der Kappung. */
    private double crit;

    /** Lebensraub als Anteil des Schadens vor der Kappung. */
    private double lifesteal;

    /** Energie je Sekunde vor der Untergrenze 0. */
    private double regen;

    /** Schrottfaktor. */
    private double scrap;

    /** Kältechance je Treffer vor der Kappung. */
    private double chill;

    /** Faktor für Brandschaden. */
    private double burnPower;

    /** Plätze für Medkits. */
    private int kits;

    /** Höchstwert des Energieschilds in Schildpunkten. */
    private double shield;

    /**
     * Übernimmt die Grundwerte, die eine Synergie ändern kann.
     *
     * @param values Grundwerte der Figur dieser Berechnung
     * @param attack Angriffswerte dieser Berechnung
     */
    StatAdjustments(StatCalculator values, AttackStatCalculator attack) {
        energy = values.energy();
        damage = attack.damage();
        move = values.moveSpeed();
        cooldown = values.cooldown();
        crit = attack.critChance();
        lifesteal = values.lifesteal();
        regen = values.energyRegen();
        scrap = values.scrapGain();
        chill = attack.chillChance();
        burnPower = attack.burnPower();
        kits = values.maxRepairKits();
        shield = values.maxShield();
    }

    /**
     * Wendet die Zuschläge der aktiven Synergien an.
     *
     * @param resonance aktive Synergien in Enum-Reihenfolge ({@link Synergy#activeIn})
     */
    void applySynergies(List<Synergy> resonance) {
        for (var synergy : resonance)
            switch (synergy) {
                case FIRESTORM -> burnPower *= FIRESTORM_BURN_POWER_FACTOR;
                case PERMAFROST -> chill += PERMAFROST_CHILL_CHANCE;
                case MARKSMAN -> crit += MARKSMAN_CRIT_CHANCE;
                case FORTRESS -> shield += FORTRESS_SHIELD;
                case BLOODLINE -> lifesteal += BLOODLINE_LIFESTEAL_SHARE;
                case POWER_LOOP -> {
                    energy += POWER_LOOP_ENERGY;
                    regen += POWER_LOOP_ENERGY_REGEN_PER_SECOND;
                }
                case SLIPSTREAM -> {
                    cooldown *= SLIPSTREAM_COOLDOWN_FACTOR;
                    move *= SLIPSTREAM_MOVE_FACTOR;
                }
                case SCRAPPER -> {
                    scrap += SCRAPPER_SCRAP_SHARE;
                    kits += SCRAPPER_MEDKIT_BONUS;
                }
                case HEAVYWEIGHT -> damage *= HEAVYWEIGHT_DAMAGE_FACTOR;
            }
    }

    /**
     * Baut das fertige Wertblatt und kappt dabei Angriffstempo, Kritik, Lebensraub, Energieladung,
     * Brand, Kälte und Fläche. Die übrigen Werte liest es unverändert aus den Rechnern.
     *
     * @param values Grundwerte der Figur dieser Berechnung
     * @param attack Angriffswerte dieser Berechnung
     * @param bonusHealth dauerhaftes Zusatzleben aus den Talenten in Lebenspunkten
     * @return unveränderliche Kampfwerte
     */
    StatSheet sheet(StatCalculator values, AttackStatCalculator attack, double bonusHealth) {
        return new StatSheet(
                values.health(bonusHealth),
                energy,
                damage,
                attack.abilityDamage(),
                Math.min(StatSheet.MAX_ATTACK_SPEED, attack.attackSpeed()),
                attack.reach(),
                move,
                cooldown,
                values.abilityCooldown(),
                values.damageTaken(),
                // Über 100 % hinaus wird Kritik zur Überkritik mit bis zu drei Stufen.
                Math.min(StatSheet.MAX_CRIT, crit),
                attack.critDamage(),
                attack.knockback(),
                Math.min(
                        values.has(Item.BLOOD_PACT)
                                ? BLOOD_PACT_MAX_LIFESTEAL_SHARE
                                : MAX_LIFESTEAL_SHARE,
                        lifesteal),
                values.extraJumps(),
                Math.max(0, regen),
                scrap,
                Math.min(MAX_BURN_CHANCE, attack.burnChance()),
                Math.min(MAX_CHILL_CHANCE, chill),
                burnPower,
                shield,
                kits,
                values.magnetRadius(),
                Math.min(StatSheet.MAX_AREA, attack.area()),
                values.xpGain(),
                attack.extraProjectiles());
    }
}
