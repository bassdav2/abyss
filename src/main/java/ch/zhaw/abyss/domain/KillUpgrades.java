package ch.zhaw.abyss.domain;

/**
 * Löst die Upgrades aus, die bei einem Abschuss wirken: Energie, Heilung, Rausch, Höllenglut, Nova
 * und Kettenreaktion.
 *
 * <p>Muster: Information Expert (Abschusszähler von Tiefenrausch und Nova; aus {@link EnemyDefeat}
 * gelöst), Mitspieler {@link EnemyDefeat}, {@link Combat}.
 */
final class KillUpgrades {
    /** Energie je Abschuss ({@value}). */
    private static final int KILL_ENERGY = 6;

    /** Zusätzliche Energie je Abschuss und Stufe Energiesauger ({@value}). */
    private static final int SIPHON_ENERGY_PER_STACK = 4;

    /** Heilung je Abschuss und Stufe Erholung in Lebenspunkten ({@value}). */
    private static final int RECOVERY_HEAL_PER_STACK = 3;

    /** Heilung des Blutpakts je Abschuss als Anteil des maximalen Lebens ({@value}). */
    private static final double BLOOD_PACT_HEAL_SHARE = .01;

    /** Abschüsse je Tiefenrausch-Stapel ({@value}). */
    private static final int DEPTH_RUSH_KILLS = 10;

    /** Höchstzahl der Blutrausch-Stapel ({@value}). */
    private static final int BLOODRUSH_MAX_FRENZY = 20;

    /** Dauer des Blutrauschs nach dem letzten Abschuss in Sekunden ({@value}). */
    private static final int BLOODRUSH_SECONDS = 4;

    /** Abschüsse je Nova mit der Evolution Supernova ({@value}). */
    private static final int SUPERNOVA_KILLS_PER_NOVA = 5;

    /** Grundzahl der Abschüsse je Nova vor dem Abzug je Stufe ({@value}). */
    private static final int NOVA_BASE_KILLS = 14;

    /** Weniger nötige Abschüsse je Stufe Nova ({@value}). */
    private static final int NOVA_KILLS_SAVED_PER_STACK = 3;

    /** Grundradius der Nova in Welteinheiten ({@value}). */
    private static final int NOVA_BASE_RADIUS = 260;

    /** Zusätzlicher Radius der Nova je Stufe in Welteinheiten ({@value}). */
    private static final int NOVA_RADIUS_PER_STACK = 50;

    /** Radiusfaktor der Nova mit der Evolution Supernova ({@value}). */
    private static final double SUPERNOVA_RADIUS_FACTOR = 1.5;

    /** Grundschaden der Nova ({@value}). */
    private static final int NOVA_BASE_DAMAGE = 30;

    /** Zusätzlicher Schaden der Nova je Stufe ({@value}). */
    private static final int NOVA_DAMAGE_PER_STACK = 25;

    /** Schadensfaktor der Nova mit der Evolution Supernova ({@value}). */
    private static final int SUPERNOVA_DAMAGE_FACTOR = 2;

    /** Grundradius der Kettenreaktion in Welteinheiten ({@value}). */
    private static final int CHAIN_REACTION_BASE_RADIUS = 100;

    /** Zusätzlicher Radius der Kettenreaktion je Stufe in Welteinheiten ({@value}). */
    private static final int CHAIN_REACTION_RADIUS_PER_STACK = 15;

    /** Radiusfaktor der Kettenreaktion mit der Evolution Supernova ({@value}). */
    private static final int SUPERNOVA_CHAIN_RADIUS_FACTOR = 2;

    /** Schaden der Kettenreaktion je Stufe ({@value}). */
    private static final int CHAIN_REACTION_DAMAGE_PER_STACK = 20;

    /** Schadensfaktor der Kettenreaktion mit der Evolution Supernova ({@value}). */
    private static final int SUPERNOVA_CHAIN_DAMAGE_FACTOR = 2;

    /** Reichweite der Höllenglut in Welteinheiten ({@value}). */
    private static final int INFERNO_RADIUS = 170;

    /** Höchstzahl der Gegner, die die Höllenglut ansteckt ({@value}). */
    private static final int INFERNO_MAX_TARGETS = 6;

    /** Branddauer durch die Höllenglut in Sekunden ({@value}). */
    private static final int INFERNO_BURN_SECONDS = 3;

    /** Brandschaden pro Sekunde durch die Höllenglut vor Brandkraft ({@value}). */
    private static final int INFERNO_BURN_DAMAGE_PER_SECOND = 8;

    private final GameRun run;
    private final Combat combat;

    /** Tiefenrausch: Abschüsse zur nächsten Stufe, ab 0. */
    private int killsTowardRush;

    /** Druckwellenkern: Abschüsse seit der letzten Nova, ab 0. */
    private int novaKills;

    /**
     * Merkt sich Tauchgang und Fassade; Figur und Werte werden je Abschuss neu gelesen.
     *
     * @param run laufender Tauchgang
     * @param combat Fassade für Nova und Kettenreaktion
     */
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
    void trigger(Enemy e, Player p) {
        p.supplies.addEnergy(KILL_ENERGY + SIPHON_ENERGY_PER_STACK * p.build.stacks(Item.SIPHON));
        p.heal(RECOVERY_HEAL_PER_STACK * p.build.stacks(Item.RECOVERY));
        if (p.build.stacks(Item.BLOOD_PACT) > 0) p.heal(p.maxHealth * BLOOD_PACT_HEAL_SHARE);
        if (p.build.stacks(Item.PHASE_STORM) > 0 && p.moves.dashTime > 0) p.moves.dashCooldown = 0;
        if (p.build.stacks(Item.INFERNO) > 0 && e.statuses.active(Status.BURN)) spread(e);
        if (p.build.stacks(Item.DEPTH_RUSH) > 0 && ++killsTowardRush >= DEPTH_RUSH_KILLS) {
            killsTowardRush = 0;
            p.supplies.rushStacks += p.build.stacks(Item.DEPTH_RUSH);
        }
        if (p.build.stacks(Item.BLOODRUSH) > 0) {
            p.abilities.frenzy = Math.min(BLOODRUSH_MAX_FRENZY, p.abilities.frenzy + 1);
            p.abilities.frenzyTime = BLOODRUSH_SECONDS;
        }
    }

    /**
     * Zählt die Abschüsse zur Nova und löst sie aus, wenn genug erreicht sind.
     *
     * @param p Figur, einmal zu Beginn des Abschusses gelesen
     * @param supernova {@code true}, wenn die Evolution Supernova aktiv ist
     */
    void triggerNova(Player p, boolean supernova) {
        int novaEvery =
                supernova
                        ? SUPERNOVA_KILLS_PER_NOVA
                        : NOVA_BASE_KILLS - NOVA_KILLS_SAVED_PER_STACK * p.build.stacks(Item.NOVA);
        if (p.build.stacks(Item.NOVA) > 0 && ++novaKills >= novaEvery) {
            novaKills = 0;
            double radius =
                    (NOVA_BASE_RADIUS + NOVA_RADIUS_PER_STACK * p.build.stacks(Item.NOVA))
                            * p.build.stats.area()
                            * (supernova ? SUPERNOVA_RADIUS_FACTOR : 1);
            run.emit(new GameEvent(GameEvent.Type.NOVA, p.x, p.centerY(), radius, ""));
            combat.explode(
                    p.x,
                    p.centerY(),
                    radius,
                    (NOVA_BASE_DAMAGE + NOVA_DAMAGE_PER_STACK * p.build.stacks(Item.NOVA))
                            * (supernova ? SUPERNOVA_DAMAGE_FACTOR : 1),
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
        if (p.build.stacks(Item.CHAIN_REACTION) > 0)
            combat.explode(
                    e.x,
                    e.centerY(),
                    (CHAIN_REACTION_BASE_RADIUS
                                    + CHAIN_REACTION_RADIUS_PER_STACK
                                            * p.build.stacks(Item.CHAIN_REACTION))
                            * p.build.stats.area()
                            * (supernova ? SUPERNOVA_CHAIN_RADIUS_FACTOR : 1),
                    CHAIN_REACTION_DAMAGE_PER_STACK
                            * p.build.stacks(Item.CHAIN_REACTION)
                            * (supernova ? SUPERNOVA_CHAIN_DAMAGE_FACTOR : 1),
                    false,
                    true,
                    null);
    }

    /**
     * Höllenglut: ein brennender Gegner steckt beim Tod bis zu {@value #INFERNO_MAX_TARGETS}
     * lebende Nachbarn im Umkreis von {@value #INFERNO_RADIUS} Welteinheiten an.
     *
     * @param e besiegter, brennender Gegner
     */
    private void spread(Enemy e) {
        var s = run.player.build.stats;
        int lit = 0;
        for (var other : run.gridCache.current().around(e.x, e.centerY(), INFERNO_RADIUS)) {
            if (other == e || !other.alive() || lit >= INFERNO_MAX_TARGETS) continue;
            if (Math.hypot(other.x - e.x, other.centerY() - e.centerY()) > INFERNO_RADIUS) continue;
            other.statuses.ignite(
                    INFERNO_BURN_SECONDS, INFERNO_BURN_DAMAGE_PER_SECOND * s.burnPower());
            lit++;
        }
        if (lit > 0) run.emit(GameEvent.at(GameEvent.Type.FLAME, e.x, e.centerY()));
    }
}
