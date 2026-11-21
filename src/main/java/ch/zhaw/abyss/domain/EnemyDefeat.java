package ch.zhaw.abyss.domain;

/**
 * Wickelt die Folgen eines Abschusses ab: Zählung, Beute, Brut, Auslöser-Upgrades und
 * Todesexplosionen.
 *
 * <p>Muster: Pure Fabrication (aus {@link Combat} gelöst), Mitspieler {@link Combat}.
 */
final class EnemyDefeat {
    private final GameRun run;
    private final Combat combat;

    EnemyDefeat(GameRun run, Combat combat) {
        this.run = run;
        this.combat = combat;
    }

    void apply(Enemy e) {
        var p = run.player;
        countAndDropLoot(e, p);
        if (e.kind == EnemyKind.HIVE) killBrood(e);
        if (e.kind == EnemyKind.SMUGGLER) {
            run.smugglersCaught++;
            run.emit(new GameEvent(GameEvent.Type.MACHINE, e.x, e.centerY(), 0, "CAUGHT"));
        }
        e.onDefeated(run);
        triggerKillUpgrades(e, p);
        boolean supernova = p.stacks(Item.SUPERNOVA) > 0;
        triggerNova(p, supernova);
        triggerChainReaction(e, p, supernova);
        detonateOnDeath(e, p);
        run.emit(
                new GameEvent(
                        e.downEvent(), e.x, e.y - e.height * .5, e.kind.ordinal(), e.kind.title()));
    }

    /**
     * Zählt den Abschuss und lässt Schrott, Splitter und bei Elite oder Schmuggler einen Kern
     * fallen. Jedes Beutestück zieht Zufallswerte und verbraucht eine Kennung.
     *
     * @param e besiegter Gegner
     * @param p Figur, einmal zu Beginn des Abschusses gelesen
     */
    private void countAndDropLoot(Enemy e, Player p) {
        run.countKill();
        run.weaponKills.merge(p.weapon, 1, Integer::sum);
        boolean summoned = e.parentId != 0;
        int salvage = summoned ? 1 : e.kind.salvage() + (e.affix.elite() ? 8 : 0);
        if (salvage > 0) run.dropScrap(e.x, e.centerY(), salvage);
        run.drop(Pickup.Kind.SHARD, e.shardReward(), e.x, e.centerY());
        if (e.affix.elite() || e.kind == EnemyKind.SMUGGLER)
            run.drop(Pickup.Kind.CORE, 1, e.x, e.centerY());
    }

    /**
     * Fällt ein Nest, stirbt seine Brut mit; jedes lebende Brutmitglied meldet einen Abschuss mit
     * seiner Art als Betrag.
     *
     * @param e besiegtes Nest
     */
    private void killBrood(Enemy e) {
        for (var minion : run.enemies)
            if (e.children.contains(minion.id) && minion.alive()) {
                minion.health = 0;
                run.emit(
                        new GameEvent(
                                GameEvent.Type.ENEMY_DOWN,
                                minion.x,
                                minion.centerY(),
                                minion.kind.ordinal(),
                                ""));
            }
    }

    /**
     * Löst die Upgrades aus, die bei jedem Abschuss wirken: Energie, Heilung, Blutpakt,
     * Phasensturm, Höllenglut, Tiefenrausch und Blutrausch.
     *
     * @param e besiegter Gegner
     * @param p Figur, einmal zu Beginn des Abschusses gelesen
     */
    private void triggerKillUpgrades(Enemy e, Player p) {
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
    private void triggerNova(Player p, boolean supernova) {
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
    private void triggerChainReaction(Enemy e, Player p, boolean supernova) {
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

    /**
     * Todesexplosionen nach Gegnerart und Affix: Zündmilbe, Bomber und Affix Explosiv.
     *
     * @param e besiegter Gegner
     * @param p Figur, einmal zu Beginn des Abschusses gelesen
     */
    private void detonateOnDeath(Enemy e, Player p) {
        if (e.kind == EnemyKind.FUSE)
            // Eine erwischte Zündmilbe zündet gegen ihre Nachbarn.
            combat.explode(e.x, e.centerY(), 80 * p.stats.area(), 12, false, true, null);
        if (e.kind == EnemyKind.BOMBER)
            combat.explode(e.x, e.centerY(), 130, 30, false, true, null);
        if (e.affix == Affix.VOLATILE)
            combat.explode(e.x, e.centerY(), 125, 16 * run.enemyDamage(), true, false, null);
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
