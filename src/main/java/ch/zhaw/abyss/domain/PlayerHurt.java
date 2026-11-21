package ch.zhaw.abyss.domain;

/**
 * Wertet einen Treffer auf die spielende Figur aus: Barriere, Schild, Bollwerk, Unterbrechung,
 * Dornenpanzer, Ventil und Notfallkapsel.
 *
 * <p>Muster: Pure Fabrication (aus {@link Combat} gelöst), Mitspieler {@link Combat}.
 */
final class PlayerHurt {
    private final GameRun run;
    private final Combat combat;

    PlayerHurt(GameRun run, Combat combat) {
        this.run = run;
        this.combat = combat;
    }

    /**
     * Fügt der spielenden Figur Schaden zu.
     *
     * @param amount bereits skalierter Schaden
     * @param sourceX Herkunft für den Rückstoss
     * @param source angreifender Gegner oder {@code null}
     * @param melee {@code true} für Nahkampf, relevant für Dornenpanzer und Druckschild
     * @return {@code true}, wenn der Treffer angenommen wurde
     */
    boolean apply(double amount, double sourceX, Enemy source, boolean melee) {
        var p = run.player;
        boolean swarm = source != null && source.kind.swarm();
        if (!p.alive() || p.invulnerableTime > 0 || run.phase() != GameRun.Phase.RUNNING)
            return false;
        if (p.barrierCharges > 0) {
            p.barrierCharges--;
            p.invulnerableTime = .6;
            run.emit(GameEvent.at(GameEvent.Type.BLOCK, p.x, p.centerY()));
            return false;
        }
        double damage = amount * p.stats.damageTaken() * (p.shieldTime > 0 ? .25 : 1);
        if (p.shield > 0) {
            damage = absorbByShield(p, damage);
            if (p.shield <= 0 && p.stacks(Item.BASTION) > 0 && p.bastionTime <= 0) {
                // Bollwerk: der brechende Schild schlägt zurück und schützt kurz.
                p.bastionTime = 6;
                damage = 0;
                p.invulnerableTime = 1.2;
                double radius = 320 * p.stats.area();
                run.emit(new GameEvent(GameEvent.Type.NOVA, p.x, p.centerY(), radius, "bastion"));
                combat.explode(p.x, p.centerY(), radius, 60, false, true, null);
                return true;
            }
        }
        book(p, damage, swarm);
        double direction = p.x == sourceX ? -p.facing : Math.signum(p.x - sourceX);
        interruptUnlessSwarm(p, direction, swarm);
        run.emit(new GameEvent(GameEvent.Type.PLAYER_HIT, p.x, p.y - 70, damage, ""));
        retaliate(p, source, melee, direction);
        if (p.stacks(Item.VALVE) > 0)
            combat.explode(p.x, p.centerY(), 160, 25 * p.stacks(Item.VALVE), false, true, null);
        reviveWithSecondHeart(p);
        return true;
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
        double absorbed = Math.min(p.shield, damage);
        p.shield -= absorbed;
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
        p.hurtTime = .25;
        p.invulnerableTime = swarm ? .5 : .8;
        p.lastHitTime = 0;
        p.shieldRegenDelay = 4;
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
            p.swing = null;
            p.slamming = false;
            p.lungeVelocity = direction * 420;
            if (p.grounded) p.vy = -260;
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
            if (p.stacks(Item.SPIKES) > 0)
                combat.hitEnemy(source, 14 * p.stacks(Item.SPIKES), Combat.Source.BURN, 0, p.x);
            if (p.shieldTime > 0) source.knockVx = -direction * 520;
        }
    }

    /**
     * Notfallkapsel: belebt die gefallene Figur einmal je Tauchgang wieder und löst eine Explosion
     * aus.
     *
     * @param p getroffene Figur
     */
    private void reviveWithSecondHeart(Player p) {
        if (p.health <= 0 && p.stacks(Item.SECOND_HEART) > 0 && !p.reviveUsed) {
            p.reviveUsed = true;
            p.health = p.maxHealth * .5;
            p.invulnerableTime = 2.2;
            run.emit(GameEvent.at(GameEvent.Type.REVIVE, p.x, p.centerY()));
            combat.explode(p.x, p.centerY(), 260, 40, false, true, null);
        }
    }
}
