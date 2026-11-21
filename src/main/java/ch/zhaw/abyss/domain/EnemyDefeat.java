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
    private final KillUpgrades upgrades;

    EnemyDefeat(GameRun run, Combat combat) {
        this.run = run;
        this.combat = combat;
        this.upgrades = new KillUpgrades(run, combat);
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
        upgrades.triggerKillUpgrades(e, p);
        boolean supernova = p.stacks(Item.SUPERNOVA) > 0;
        upgrades.triggerNova(p, supernova);
        upgrades.triggerChainReaction(e, p, supernova);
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
}
