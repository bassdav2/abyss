package ch.zhaw.abyss.domain;

/**
 * Schadensregeln des Tauchgangs: Treffer auf Gegner mit Kritik, Panzerung, Zuständen und
 * Modul-Auslösern; Treffer auf die Figur mit Schild, Barriere und Wiederbelebung; Explosionen und
 * Kettenblitze. Wird ausschliesslich von {@link GameRun} und den Gegnerstrategien benutzt.
 */
final class Combat {
    /** Herkunft eines Treffers. Bestimmt, welche Faktoren und Auslöser gelten. */
    enum Source {
        MELEE,
        PROJECTILE,
        ABILITY,
        CHAIN,
        EXPLOSION,
        BURN,
        DASH,
        DRONE,
        /** Raumtechnik: ohne Werte der Figur, durchschlägt Panzerung. */
        MACHINE,
        /** Kreiselmesser: Werkzeugschaden, aber ohne Kritik und Lebensraub. */
        ORBIT
    }

    private final GameRun run;
    private final ChainLightning chainLightning;
    private final BlastQueue blastQueue;
    private final EnemyDefeat enemyDefeat;
    private final PlayerHurt playerHurt;

    Combat(GameRun run) {
        this.run = run;
        this.chainLightning = new ChainLightning(run, this);
        this.blastQueue = new BlastQueue(run, this);
        this.enemyDefeat = new EnemyDefeat(run, this);
        this.playerHurt = new PlayerHurt(run, this);
    }

    /**
     * Fügt einem Gegner Schaden der spielenden Figur zu.
     *
     * @param e Ziel
     * @param base Grundschaden vor Faktoren
     * @param source Herkunft
     * @param knockback Rückstoss in Einheiten pro Sekunde
     * @param sourceX Herkunft des Treffers für Richtung und Frontalblock
     * @return tatsächlich zugefügter Schaden
     */
    double hitEnemy(Enemy e, double base, Source source, double knockback, double sourceX) {
        if (!e.alive() || e.untargetable() || base <= 0) return 0;
        var p = run.player;
        var s = p.stats;
        boolean direct = source == Source.MELEE || source == Source.PROJECTILE;
        double damage = base;
        switch (source) {
            case MELEE, PROJECTILE, CHAIN, DASH, ORBIT ->
                    damage *= s.damage() * (p.explorer ? 1.2 : 1);
            case ABILITY, EXPLOSION, DRONE -> damage *= s.abilityDamage();
            case BURN, MACHINE -> {}
        }
        int tier =
                direct || source == Source.DRONE
                        ? StatSheet.critTier(s.critChance(), run.rng.nextDouble())
                        : 0;
        boolean crit = tier > 0;
        if (crit) {
            // Überkritik: jede weitere Stufe legt 60 % des kritischen Schadens drauf.
            damage *= s.critDamage() * (1 + .6 * (tier - 1));
            if (tier > 1 && p.stacks(Item.DEATH_EYE) > 0) damage *= 1.5;
        }
        if (direct && p.afterburner) {
            damage *= 1.6;
            p.afterburner = false;
        }
        if (source != Source.BURN) damage *= situational(e);
        if (e.statuses.active(Status.MARK)) damage *= 1.5;
        if (source != Source.BURN && source != Source.MACHINE && blocksFront(e, sourceX)) {
            damage *= .15;
            run.emit(GameEvent.at(GameEvent.Type.BLOCK, e.x, e.centerY()));
        }
        if (e.armored() && source != Source.MACHINE) damage *= e.kind.armor();
        boolean plain =
                !crit
                        && (source == Source.MELEE
                                || source == Source.PROJECTILE
                                || source == Source.ORBIT
                                || source == Source.DASH
                                || source == Source.DRONE);
        if (e.plated && plain) damage *= .35;
        // Im Panzerschwarm ersetzt der Panzer die Schale, sonst wären Krabben fast unverwundbar.
        if (e.kind == EnemyKind.CRAB && plain && !e.plated && shellFront(e, sourceX)) {
            damage *= .2;
            if (run.rng.nextInt(4) == 0)
                run.emit(GameEvent.at(GameEvent.Type.BLOCK, e.x, e.centerY()));
        }
        if (p.stacks(Item.ABSOLUTE_ZERO) > 0 && e.statuses.active(Status.FREEZE)) damage *= 2;
        if (e.affix == Affix.ARMORED) damage *= .6;
        if (e.eliteShield > 0) {
            double absorbed = Math.min(e.eliteShield, damage);
            e.eliteShield -= absorbed;
            damage -= absorbed;
        }
        damage = e.limitDamage(damage);
        if (e.kind.guarded() && source != Source.MACHINE) {
            // Deckung: was über die offene Deckung hinausgeht, prallt ab. Eigene Torpedos und
            // Anlagen schlagen durch, das ist die Belohnung fürs Mitdenken.
            double allowed = Math.min(damage, Math.max(0, e.guard));
            e.guard -= allowed;
            if (allowed < damage * .5 && run.rng.nextInt(5) == 0)
                run.emit(GameEvent.at(GameEvent.Type.BLOCK, e.x, e.centerY()));
            damage = allowed;
            if (damage <= 0) return 0;
        }
        e.health = Math.max(0, e.health - damage);
        e.regenDelay = 4;
        if (source != Source.BURN) e.hurtTime = .14;
        run.emit(
                new GameEvent(
                        crit ? GameEvent.Type.CRIT : GameEvent.Type.HIT,
                        e.x,
                        e.y - e.height * .6,
                        damage,
                        tier > 1 ? source.name() + "#" + tier : source.name()));
        applyKnockback(e, knockback, sourceX, direct);
        if (direct) applyStatuses(e, base);
        if (direct && s.lifesteal() > 0) p.heal(damage * s.lifesteal());
        if (direct && p.overdriveTime > 0) p.addEnergy(2);
        if (crit && p.stacks(Item.LEVIATHAN_TOOTH) > 0) {
            p.heal(2);
            chain(e, 15, 300);
        }
        if (crit && p.stacks(Item.DEATH_EYE) > 0 && p.deathEyeTime <= 0) {
            p.deathEyeTime = .08;
            // Ohne erneute Faktoren: der kritische Schaden ist schon eingerechnet, Panzer wirkt.
            explode(e.x, e.centerY(), 70 * s.area(), damage * .3, false, true, null, Source.BURN);
        }
        if (!e.alive()) enemyDefeat.apply(e);
        return damage;
    }

    private double situational(Enemy e) {
        var p = run.player;
        double factor = 1 + .03 * p.rushStacks;
        if (p.health < p.maxHealth * .35) factor *= 1 + .3 * p.stacks(Item.ADRENALINE);
        boolean behind = e.facing == (int) Math.signum(e.x - p.x);
        if (behind) factor *= 1 + .35 * p.stacks(Item.AMBUSH);
        boolean lit =
                (e.x - p.x) * p.facing > 0
                        && Math.abs(e.x - p.x) < 340
                        && Math.abs(e.centerY() - (p.y - 100)) < 130;
        if (lit) factor *= 1 + .2 * p.stacks(Item.LANTERN);
        return factor;
    }

    /** Die Schale der Panzerkrabbe schützt vorn, solange sie nicht ausholt. */
    private static boolean shellFront(Enemy e, double sourceX) {
        return e.state != Enemy.State.STRIKE
                && e.state != Enemy.State.STUNNED
                && Math.signum(sourceX - e.x) == e.facing;
    }

    private static boolean blocksFront(Enemy e, double sourceX) {
        return e.kind == EnemyKind.SHIELDBEARER
                && e.state != Enemy.State.RECOVER
                && e.state != Enemy.State.STUNNED
                && Math.signum(sourceX - e.x) == e.facing;
    }

    /**
     * Negativer Rückstoss zieht den Gegner vor die Figur. Der Rückstoss klingt mit {@code e^-9t}
     * ab, daher legt ein Anfangstempo von 9 · d ungefähr die Strecke d zurück.
     */
    private void pull(Enemy e, double sourceX) {
        if (e.kind == EnemyKind.TURRET || e.state == Enemy.State.HIDDEN) return;
        double gap = Math.abs(e.x - sourceX) - e.width / 2 - 50;
        if (gap <= 0) return;
        e.knockVx = -Math.signum(e.x - sourceX) * 9 * gap * e.pullFactor();
        e.stun(.35);
    }

    private void applyKnockback(Enemy e, double knockback, double sourceX, boolean direct) {
        if (knockback < 0) {
            pull(e, sourceX);
            return;
        }
        if (knockback <= 0 || e.kind == EnemyKind.TURRET || e.state == Enemy.State.HIDDEN) return;
        double direction = e.x == sourceX ? run.player.facing : Math.signum(e.x - sourceX);
        e.knockVx = direction * knockback * run.player.stats.knockback() * e.knockbackFactor();
        if (!e.staggerable()) return;
        if (e.state == Enemy.State.APPROACH || e.state == Enemy.State.RECOVER) e.stun(.2);
        else if (direct
                && e.state == Enemy.State.WINDUP
                && run.rng.nextDouble() < .25 * run.player.stacks(Item.BALLAST)) e.stun(.4);
    }

    private void applyStatuses(Enemy e, double base) {
        var s = run.player.stats;
        if (s.burnChance() > 0 && run.rng.nextDouble() < s.burnChance())
            e.statuses.ignite(3, (5 + base * .15) * s.burnPower());
        if (s.chillChance() > 0 && run.rng.nextDouble() < s.chillChance()) {
            e.statuses.apply(Status.CHILL, 2.5);
            run.emit(GameEvent.at(GameEvent.Type.FREEZE, e.x, e.centerY()));
        }
    }

    /**
     * Wendet einen Zustand an; wie der Gegner reagiert, entscheidet er selbst (Wächter frieren
     * nicht ein, siehe {@link Boss}).
     *
     * @param e Ziel
     * @param status Zustand
     * @param seconds Dauer
     */
    void applyStatus(Enemy e, Status status, double seconds) {
        e.applyStatus(status, seconds);
    }

    /**
     * Leitet weiter an {@link PlayerHurt#apply(double, double, Enemy, boolean)}.
     *
     * @param amount bereits skalierter Schaden
     * @param sourceX Herkunft für den Rückstoss
     * @param source angreifender Gegner oder {@code null}
     * @param melee {@code true} für Nahkampf, relevant für Dornenpanzer und Druckschild
     * @return {@code true}, wenn der Treffer angenommen wurde
     */
    boolean hurtPlayer(double amount, double sourceX, Enemy source, boolean melee) {
        return playerHurt.apply(amount, sourceX, source, melee);
    }

    /**
     * Löst eine Explosion aus.
     *
     * @param x Mittelpunkt
     * @param y Mittelpunkt
     * @param radius Radius
     * @param damage Schaden
     * @param hurtsPlayer trifft die spielende Figur
     * @param hurtsEnemies trifft Gegner und Kisten
     * @param status optionaler Zustand für getroffene Gegner
     */
    void explode(
            double x,
            double y,
            double radius,
            double damage,
            boolean hurtsPlayer,
            boolean hurtsEnemies,
            Status status) {
        explode(x, y, radius, damage, hurtsPlayer, hurtsEnemies, status, Source.EXPLOSION);
    }

    /**
     * Leitet weiter an {@link BlastQueue#explode(double, double, double, double, boolean, boolean,
     * Status, Source)}.
     *
     * @param x Mittelpunkt
     * @param y Mittelpunkt
     * @param radius Radius
     * @param damage Grundschaden
     * @param hurtsPlayer trifft die Figur
     * @param hurtsEnemies trifft Gegner
     * @param status Zustand für getroffene Gegner oder {@code null}
     * @param source Herkunft der Treffer auf Gegner
     */
    void explode(
            double x,
            double y,
            double radius,
            double damage,
            boolean hurtsPlayer,
            boolean hurtsEnemies,
            Status status,
            Source source) {
        blastQueue.explode(x, y, radius, damage, hurtsPlayer, hurtsEnemies, status, source);
    }

    /** Leitet weiter an {@link BlastQueue#flush()}. */
    void flush() {
        blastQueue.flush();
    }

    /**
     * Springt vom Ursprung auf den nächsten weiteren Gegner über.
     *
     * @param origin Ausgangsgegner
     * @param damage Grundschaden
     * @param range maximale Reichweite
     */
    void chain(Enemy origin, double damage, double range) {
        chain(origin, damage, range, 1);
    }

    /**
     * Leitet weiter an {@link ChainLightning#chain(Enemy, double, double, int)}.
     *
     * @param origin Ausgangsgegner
     * @param damage Schaden je Sprung
     * @param range Sprungweite
     * @param jumps Anzahl Sprünge
     */
    void chain(Enemy origin, double damage, double range, int jumps) {
        chainLightning.chain(origin, damage, range, jumps);
    }
}
