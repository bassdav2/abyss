package ch.zhaw.abyss.domain;

/**
 * Wickelt die Folgen eines Abschusses ab: Zählung, Beute, Brut, Schmuggler, Upgrade-Wirkungen und
 * Todesexplosionen.
 *
 * <p>Muster: Pure Fabrication (aus {@link Combat} gelöst), Mitspieler {@link EnemyHit}, {@link
 * KillUpgrades}, {@link Combat}.
 */
final class EnemyDefeat {
    /** Schrott eines beschworenen Gegners ({@value}). */
    private static final int SUMMONED_SALVAGE = 1;

    /** Zusätzlicher Schrott eines Elitegegners ({@value}). */
    private static final int ELITE_BONUS_SALVAGE = 8;

    /** Kerne von Elitegegnern und Schmugglern ({@value}). */
    private static final int CORE_DROP_COUNT = 1;

    /** Grundradius der Explosion einer Zündmilbe in Welteinheiten ({@value}). */
    private static final int FUSE_BLAST_RADIUS = 80;

    /** Schaden der Explosion einer Zündmilbe ({@value}). */
    private static final int FUSE_BLAST_DAMAGE = 12;

    /** Radius der Explosion eines Bombers in Welteinheiten ({@value}). */
    private static final int BOMBER_BLAST_RADIUS = 130;

    /** Schaden der Explosion eines Bombers ({@value}). */
    private static final int BOMBER_BLAST_DAMAGE = 30;

    /** Radius der Explosion des Affixes Explosiv in Welteinheiten ({@value}). */
    private static final int VOLATILE_BLAST_RADIUS = 125;

    /** Grundschaden der Explosion des Affixes Explosiv vor Gegnerstärke ({@value}). */
    private static final int VOLATILE_BLAST_DAMAGE = 16;

    private final GameRun run;
    private final Combat combat;
    private final KillUpgrades upgrades;

    /**
     * Merkt sich Tauchgang und Fassade und baut die Upgrade-Wirkungen.
     *
     * @param run laufender Tauchgang
     * @param combat Fassade für Explosionen
     */
    EnemyDefeat(GameRun run, Combat combat) {
        this.run = run;
        this.combat = combat;
        this.upgrades = new KillUpgrades(run, combat);
    }

    /**
     * Wickelt einen Abschuss ab. Nicht gegen Wiederholung geschützt: stirbt ein Gegner an einer
     * Folge des eigenen Treffers, läuft der Abschuss heute zweimal, mit doppelter Beute, doppelten
     * Zufallszügen und Kennungen. Explosionen, die hier entstehen, werden sofort ausgewertet, wenn
     * keine Auswertung läuft; ihre Ereignisse liegen dann vor dem Abschussereignis.
     *
     * @param e besiegter Gegner
     */
    void apply(Enemy e) {
        var p = run.player;
        countAndDropLoot(e, p);
        if (e.kind == EnemyKind.HIVE) killBrood(e);
        if (e.kind == EnemyKind.SMUGGLER) {
            run.smugglersCaught++;
            run.emit(new GameEvent(GameEvent.Type.MACHINE, e.x, e.centerY(), 0, "CAUGHT"));
        }
        e.onDefeated(run);
        upgrades.trigger(e, p);
        boolean supernova = p.build.stacks(Item.SUPERNOVA) > 0;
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
        run.weaponKills.merge(p.build.weapon, 1, Integer::sum);
        boolean summoned = e.parentId != 0;
        int salvage =
                summoned
                        ? SUMMONED_SALVAGE
                        : e.kind.salvage() + (e.affix.elite() ? ELITE_BONUS_SALVAGE : 0);
        if (salvage > 0) run.loot.dropScrap(e.x, e.centerY(), salvage);
        run.loot.drop(Pickup.Kind.SHARD, e.shardReward(), e.x, e.centerY());
        if (e.affix.elite() || e.kind == EnemyKind.SMUGGLER)
            run.loot.drop(Pickup.Kind.CORE, CORE_DROP_COUNT, e.x, e.centerY());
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
            combat.explode(
                    e.x,
                    e.centerY(),
                    FUSE_BLAST_RADIUS * p.build.stats.area(),
                    FUSE_BLAST_DAMAGE,
                    false,
                    true,
                    null);
        if (e.kind == EnemyKind.BOMBER)
            combat.explode(
                    e.x, e.centerY(), BOMBER_BLAST_RADIUS, BOMBER_BLAST_DAMAGE, false, true, null);
        if (e.affix == Affix.VOLATILE)
            combat.explode(
                    e.x,
                    e.centerY(),
                    VOLATILE_BLAST_RADIUS,
                    VOLATILE_BLAST_DAMAGE * run.scaling.enemyDamage(),
                    true,
                    false,
                    null);
    }
}
