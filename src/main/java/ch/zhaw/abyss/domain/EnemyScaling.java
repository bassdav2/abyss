package ch.zhaw.abyss.domain;

/**
 * Rechnet Stärke, Schaden und Höchstzahlen der Gegner aus Raumtiefe, Zyklus, Eskalation und
 * Druckstufe des Tauchgangs.
 *
 * <p>Muster: Pure Fabrication (aus {@link GameRun} gelöst), Mitspieler {@link ThreatRules}.
 */
final class EnemyScaling {
    /** Absolute Obergrenze gleichzeitig lebender Gegner. */
    static final int MAX_ALIVE = 1600;

    private final GameRun run;

    EnemyScaling(GameRun run) {
        this.run = run;
    }

    /**
     * @return Höchstzahl gleichzeitig lebender Gegner, bis zu der Schwärme nachströmen
     */
    int hordeCap() {
        int e = run.escalation();
        return (int)
                Math.min(
                        MAX_ALIVE,
                        30
                                + 4.4 * run.globalDepth()
                                + 14 * e
                                + .35 * e * e
                                + 20 * run.setup.pressure());
    }

    /**
     * @return Höchstzahl lebender Milben je Brutnest
     */
    int hiveBrood() {
        return Math.min(14, 4 + run.escalation() / 6);
    }

    double enemyHealth() {
        // Exponentiell mit der Raumtiefe, damit Gegner mit dem wachsenden Build Schritt halten.
        return Math.pow(1.075, run.room().depth())
                * Math.min(400, 1 + run.cycle() * 3.5 + run.cycle() * run.cycle() * 1.2)
                * (1 + run.setup.pressure() * .15);
    }

    /**
     * @return Stärke fest platzierter Gegner: im Endgame deutlich zäher als der Schwarm
     */
    double coreHealth() {
        return enemyHealth() * (1 + .05 * run.escalation());
    }

    /**
     * @return Stärke der Schwarmgegner; die Flutwelle halbiert sie
     */
    double swarmHealth() {
        return enemyHealth() * (1 + .015 * run.escalation()) * run.threats.swarmHealthFactor();
    }

    /**
     * @return Stärke der Wächter; im Endgame deutlich zäher als der Rest
     */
    double bossHealth() {
        // Wächter halten lange genug, damit jede Phase und Mechanik zu sehen ist.
        int e = run.escalation();
        // Ganz tief wachsen perfekte Builds schneller als quadratisch: dort legen Wächter zu.
        double deep = 1 + .002 * Math.pow(Math.max(0, e - 40), 2);
        return enemyHealth() * (1.35 + .1 * e + .006 * e * e) * deep;
    }

    double enemyDamage() {
        return Math.pow(1.045, run.room().depth())
                * Math.min(10, 1 + run.cycle() * .7 + run.cycle() * run.cycle() * .1)
                * (1 + .02 * run.escalation())
                * (1 + run.setup.pressure() * .1)
                * (run.player.stacks(Item.GREED) > 0 ? 1.15 : 1)
                * (run.player.explorer ? .75 : 1);
    }
}
