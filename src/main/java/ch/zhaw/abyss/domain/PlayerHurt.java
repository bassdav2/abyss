package ch.zhaw.abyss.domain;

/**
 * Wertet einen Treffer auf die spielende Figur aus: Barriere, Schild, Bollwerk, Unterbrechung,
 * Dornenpanzer, Ventil und Notfallkapsel.
 *
 * <p>Muster: Pure Fabrication (aus {@link Combat} gelöst), Mitspieler {@link Combat}.
 */
final class PlayerHurt {
    /** Unverwundbarkeit nach einer verbrauchten Barriere in Sekunden ({@value}). */
    private static final double BARRIER_INVULNERABLE_SECONDS = .6;

    /** Schadensfaktor, solange der Druckschild läuft ({@value}). */
    private static final double PRESSURE_SHIELD_DAMAGE_FACTOR = .25;

    /** Sperrzeit des Bollwerks nach dem Auslösen in Sekunden ({@value}). */
    private static final int BASTION_COOLDOWN_SECONDS = 6;

    /** Unverwundbarkeit nach dem Bollwerk in Sekunden ({@value}). */
    private static final double BASTION_INVULNERABLE_SECONDS = 1.2;

    /** Grundradius der Bollwerk-Explosion in Welteinheiten ({@value}). */
    private static final int BASTION_RADIUS = 320;

    /** Schaden der Bollwerk-Explosion ({@value}). */
    private static final int BASTION_DAMAGE = 60;

    /** Dauer des Trefferblinkens der Figur in Sekunden ({@value}). */
    private static final double HURT_FLASH_SECONDS = .25;

    /** Unverwundbarkeit nach einem Schwarmbiss in Sekunden ({@value}). */
    private static final double SWARM_INVULNERABLE_SECONDS = .5;

    /** Unverwundbarkeit nach einem anderen Treffer in Sekunden ({@value}). */
    private static final double HIT_INVULNERABLE_SECONDS = .8;

    /** Sperrzeit der Schildregeneration nach einem Treffer in Sekunden ({@value}). */
    private static final int SHIELD_REGEN_DELAY_SECONDS = 4;

    /** Rückstoss der Figur nach einem Treffer in Einheiten pro Sekunde ({@value}). */
    private static final int HIT_KNOCKBACK_SPEED = 420;

    /** Senkrechtes Tempo des Hüpfers nach einem Treffer in Einheiten pro Sekunde ({@value}). */
    private static final int HIT_HOP_VELOCITY = -260;

    /** Höhe der Trefferanzeige über den Füssen der Figur in Welteinheiten ({@value}). */
    private static final int HIT_EVENT_HEIGHT = 70;

    /** Schaden des Dornenpanzers je Stufe ({@value}). */
    private static final int SPIKES_DAMAGE_PER_STACK = 14;

    /** Abstoss eines Nahkämpfers durch den Druckschild in Einheiten pro Sekunde ({@value}). */
    private static final int PRESSURE_SHIELD_REPEL_SPEED = 520;

    /** Radius der Ventil-Explosion in Welteinheiten ({@value}). */
    private static final int VALVE_RADIUS = 160;

    /** Schaden der Ventil-Explosion je Stufe ({@value}). */
    private static final int VALVE_DAMAGE_PER_STACK = 25;

    /** Leben nach der Notfallkapsel als Anteil des maximalen Lebens ({@value}). */
    private static final double SECOND_HEART_HEALTH_SHARE = .5;

    /** Unverwundbarkeit nach der Notfallkapsel in Sekunden ({@value}). */
    private static final double SECOND_HEART_INVULNERABLE_SECONDS = 2.2;

    /** Radius der Explosion der Notfallkapsel in Welteinheiten ({@value}). */
    private static final int SECOND_HEART_RADIUS = 260;

    /** Schaden der Explosion der Notfallkapsel ({@value}). */
    private static final int SECOND_HEART_DAMAGE = 40;

    private final GameRun run;
    private final Combat combat;

    /**
     * Merkt sich Tauchgang und Fassade; die Figur wird bei jedem Treffer neu gelesen.
     *
     * @param run laufender Tauchgang
     * @param combat Fassade für Vergeltung und Explosionen
     */
    PlayerHurt(GameRun run, Combat combat) {
        this.run = run;
        this.combat = combat;
    }

    /**
     * Fügt der spielenden Figur Schaden zu. Abgelehnt wird der Treffer, wenn die Figur tot oder
     * unverwundbar ist, der Raum nicht läuft oder eine Barriere ihn schluckt. Bricht der Schild und
     * löst das Bollwerk aus, gilt der Treffer als angenommen, ohne Schaden, Trefferereignis und
     * Rückstoss.
     *
     * @param amount bereits skalierter Schaden
     * @param sourceX x-Lage der Trefferquelle in Welteinheiten, für den Rückstoss
     * @param source angreifender Gegner oder {@code null}
     * @param melee {@code true} für Nahkampf, relevant für Dornenpanzer und Druckschild
     * @return {@code true}, wenn der Treffer angenommen wurde
     */
    boolean apply(double amount, double sourceX, Enemy source, boolean melee) {
        var p = run.player;
        boolean swarm = source != null && source.kind.swarm();
        if (!p.alive()
                || p.protection.invulnerableTime > 0
                || run.view().phase() != GameRun.Phase.RUNNING) return false;
        if (p.protection.barrierCharges > 0) {
            useBarrier(p);
            return false;
        }
        double damage =
                amount
                        * p.build.stats.damageTaken()
                        * (p.abilities.shieldTime > 0 ? PRESSURE_SHIELD_DAMAGE_FACTOR : 1);
        if (p.protection.shield > 0) {
            damage = absorbByShield(p, damage);
            if (p.protection.shield <= 0
                    && p.build.stacks(Item.BASTION) > 0
                    && p.abilities.bastionTime <= 0) {
                // Bollwerk: der brechende Schild schlägt zurück und schützt kurz.
                p.abilities.bastionTime = BASTION_COOLDOWN_SECONDS;
                damage = 0;
                p.protection.invulnerableTime = BASTION_INVULNERABLE_SECONDS;
                double radius = BASTION_RADIUS * p.build.stats.area();
                run.emit(new GameEvent(GameEvent.Type.NOVA, p.x, p.centerY(), radius, "bastion"));
                combat.explode(p.x, p.centerY(), radius, BASTION_DAMAGE, false, true, null);
                return true;
            }
        }
        book(p, damage, swarm);
        double direction = p.x == sourceX ? -p.facing : Math.signum(p.x - sourceX);
        interruptUnlessSwarm(p, direction, swarm);
        run.emit(new GameEvent(GameEvent.Type.PLAYER_HIT, p.x, p.y - HIT_EVENT_HEIGHT, damage, ""));
        retaliate(p, source, melee, direction);
        ventValve(p);
        reviveWithSecondHeart(p);
        return true;
    }

    /**
     * Verbraucht eine Barrierenladung, macht die Figur kurz unverwundbar und meldet den Block.
     *
     * @param p getroffene Figur mit mindestens einer Barrierenladung
     */
    private void useBarrier(Player p) {
        p.protection.barrierCharges--;
        p.protection.invulnerableTime = BARRIER_INVULNERABLE_SECONDS;
        run.emit(GameEvent.at(GameEvent.Type.BLOCK, p.x, p.centerY()));
    }

    /**
     * Lässt den Energieschild so viel Schaden schlucken, wie er trägt, und meldet den
     * Schildtreffer.
     *
     * @param p getroffene Figur
     * @param damage Schaden vor dem Schild
     * @return Schaden, der durch den Schild geht
     */
    private double absorbByShield(Player p, double damage) {
        double absorbed = Math.min(p.protection.shield, damage);
        p.protection.shield -= absorbed;
        damage -= absorbed;
        run.emit(new GameEvent(GameEvent.Type.SHIELD_HIT, p.x, p.centerY(), absorbed, ""));
        return damage;
    }

    /**
     * Zieht den Schaden vom Leben ab und setzt Trefferblinken, Unverwundbarkeit und
     * Schildregenerationssperre.
     *
     * @param p getroffene Figur
     * @param damage Schaden nach dem Schild
     * @param swarm {@code true}, wenn ein Schwarmgegner getroffen hat
     */
    private static void book(Player p, double damage, boolean swarm) {
        p.health = Math.max(0, p.health - damage);
        p.hurtTime = HURT_FLASH_SECONDS;
        p.protection.invulnerableTime =
                swarm ? SWARM_INVULNERABLE_SECONDS : HIT_INVULNERABLE_SECONDS;
        p.protection.shieldRegenDelay = SHIELD_REGEN_DELAY_SECONDS;
    }

    /**
     * Bricht laufende Angriffe ab und stösst die Figur zurück, ausser bei Schwarmbissen.
     *
     * @param p getroffene Figur
     * @param direction Richtung des Rückstosses, -1 oder 1
     * @param swarm {@code true}, wenn ein Schwarmgegner getroffen hat
     */
    private static void interruptUnlessSwarm(Player p, double direction, boolean swarm) {
        if (!swarm) {
            // Schwarmbisse unterbrechen keine Angriffe, sonst wäre man in Horden wehrlos.
            p.melee.swing = null;
            p.moves.slamming = false;
            p.moves.lungeVelocity = direction * HIT_KNOCKBACK_SPEED;
            if (p.grounded) p.vy = HIT_HOP_VELOCITY;
        }
    }

    /**
     * Vergeltung gegen einen lebenden Nahkämpfer: Dornenpanzer trifft ihn, Druckschild stösst ihn
     * weg.
     *
     * @param p getroffene Figur
     * @param source angreifender Gegner oder {@code null}
     * @param melee {@code true} für Nahkampf
     * @param direction Richtung des Rückstosses der Figur, -1 oder 1
     */
    private void retaliate(Player p, Enemy source, boolean melee, double direction) {
        if (melee && source != null && source.alive()) {
            if (p.build.stacks(Item.SPIKES) > 0)
                combat.hitEnemy(
                        source,
                        SPIKES_DAMAGE_PER_STACK * p.build.stacks(Item.SPIKES),
                        Combat.Source.BURN,
                        0,
                        p.x);
            if (p.abilities.shieldTime > 0)
                source.knockVx = -direction * PRESSURE_SHIELD_REPEL_SPEED;
        }
    }

    /**
     * Ventil: jeder angenommene Treffer stösst eine Explosion um die Figur aus.
     *
     * @param p getroffene Figur
     */
    private void ventValve(Player p) {
        if (p.build.stacks(Item.VALVE) > 0)
            combat.explode(
                    p.x,
                    p.centerY(),
                    VALVE_RADIUS,
                    VALVE_DAMAGE_PER_STACK * p.build.stacks(Item.VALVE),
                    false,
                    true,
                    null);
    }

    /**
     * Notfallkapsel: belebt die gefallene Figur einmal je Tauchgang wieder und löst eine Explosion
     * aus.
     *
     * @param p getroffene Figur
     */
    private void reviveWithSecondHeart(Player p) {
        if (p.health <= 0 && p.build.stacks(Item.SECOND_HEART) > 0 && !p.supplies.reviveUsed) {
            p.supplies.reviveUsed = true;
            p.health = p.maxHealth * SECOND_HEART_HEALTH_SHARE;
            p.protection.invulnerableTime = SECOND_HEART_INVULNERABLE_SECONDS;
            run.emit(GameEvent.at(GameEvent.Type.REVIVE, p.x, p.centerY()));
            combat.explode(
                    p.x, p.centerY(), SECOND_HEART_RADIUS, SECOND_HEART_DAMAGE, false, true, null);
        }
    }
}
