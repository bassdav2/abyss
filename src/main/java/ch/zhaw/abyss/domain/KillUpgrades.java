package ch.zhaw.abyss.domain;

/**
 * Löst die Upgrades aus, die bei einem Abschuss wirken: Energie, Heilung, Rausch, Höllenglut, Nova
 * und Kettenreaktion.
 *
 * <p>Muster: Pure Fabrication (aus {@link EnemyDefeat} gelöst), Mitspieler {@link EnemyDefeat},
 * {@link Combat}.
 */
final class KillUpgrades {
    private final GameRun run;
    private final Combat combat;

    KillUpgrades(GameRun run, Combat combat) {
        this.run = run;
        this.combat = combat;
    }

    /**
     * Löst die Upgrades aus, die bei jedem Abschuss wirken: Energie, Heilung, Blutpakt,
     * Phasensturm, Höllenglut, Tiefenrausch und Blutrausch.
     *
     * @param e besiegter Gegner
     * @param p Figur, einmal zu Beginn des Abschusses gelesen
     */
    void triggerKillUpgrades(Enemy e, Player p) {
        p.addEnergy(6 + 4 * p.stacks(Item.SIPHON));
        p.heal(3 * p.stacks(Item.RECOVERY));
        if (p.stacks(Item.BLOOD_PACT) > 0) p.heal(p.maxHealth * .01);
        if (p.stacks(Item.PHASE_STORM) > 0 && p.dashTime > 0) p.dashCooldown = 0;
        if (p.stacks(Item.INFERNO) > 0 && e.statuses.active(Status.BURN)) spread(e);
        if (p.stacks(Item.DEPTH_RUSH) > 0 && ++p.killsTowardRush >= 10) {
            p.killsTowardRush = 0;
            p.rushStacks += p.stacks(Item.DEPTH_RUSH);
        }
        if (p.stacks(Item.BLOODRUSH) > 0) {
            p.frenzy = Math.min(20, p.frenzy + 1);
            p.frenzyTime = 4;
        }
    }

    /**
     * Zählt die Abschüsse zur Nova und löst sie aus, wenn genug erreicht sind.
     *
     * @param p Figur, einmal zu Beginn des Abschusses gelesen
     * @param supernova {@code true}, wenn die Evolution Supernova aktiv ist
     */
    void triggerNova(Player p, boolean supernova) {
        int novaEvery = supernova ? 5 : 14 - 3 * p.stacks(Item.NOVA);
        if (p.stacks(Item.NOVA) > 0 && ++p.novaKills >= novaEvery) {
            p.novaKills = 0;
            double radius =
                    (260 + 50 * p.stacks(Item.NOVA)) * p.stats.area() * (supernova ? 1.5 : 1);
            run.emit(new GameEvent(GameEvent.Type.NOVA, p.x, p.centerY(), radius, ""));
            combat.explode(
                    p.x,
                    p.centerY(),
                    radius,
                    (30 + 25 * p.stacks(Item.NOVA)) * (supernova ? 2 : 1),
                    false,
                    true,
                    null);
        }
    }

    /**
     * Kettenreaktion: der besiegte Gegner explodiert gegen seine Nachbarn.
     *
     * @param e besiegter Gegner
     * @param p Figur, einmal zu Beginn des Abschusses gelesen
     * @param supernova {@code true}, wenn die Evolution Supernova aktiv ist
     */
    void triggerChainReaction(Enemy e, Player p, boolean supernova) {
        if (p.stacks(Item.CHAIN_REACTION) > 0)
            combat.explode(
                    e.x,
                    e.centerY(),
                    (100 + 15 * p.stacks(Item.CHAIN_REACTION))
                            * p.stats.area()
                            * (supernova ? 2 : 1),
                    20 * p.stacks(Item.CHAIN_REACTION) * (supernova ? 2 : 1),
                    false,
                    true,
                    null);
    }

    /** Höllenglut: ein brennender Gegner steckt beim Tod seine Nachbarn an. */
    private void spread(Enemy e) {
        var s = run.player.stats;
        int lit = 0;
        for (var other : run.grid().around(e.x, e.centerY(), 170)) {
            if (other == e || !other.alive() || lit >= 6) continue;
            if (Math.hypot(other.x - e.x, other.centerY() - e.centerY()) > 170) continue;
            other.statuses.ignite(3, 8 * s.burnPower());
            lit++;
        }
        if (lit > 0) run.emit(GameEvent.at(GameEvent.Type.FLAME, e.x, e.centerY()));
    }
}
