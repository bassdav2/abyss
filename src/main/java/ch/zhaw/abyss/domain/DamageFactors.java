package ch.zhaw.abyss.domain;

import ch.zhaw.abyss.domain.Combat.Source;

/**
 * Rechnet den Schaden eines Treffers auf einen Gegner Schritt für Schritt aus: Herkunft, Kritik,
 * Angriffsboni, Block und Panzer, Zustand des Ziels und Deckung.
 *
 * <p>Muster: Pure Fabrication (trennt die Schadensrechnung von der Trefferfolge), Mitspieler {@link
 * EnemyHit}.
 */
final class DamageFactors {
    /** Zuschlag je weiterer Überkritikstufe als Anteil des kritischen Schadens ({@value}). */
    private static final double OVERCRIT_SHARE_PER_TIER = .6;

    /** Schadensfaktor des Todesblicks bei Überkritik ({@value}). */
    private static final double DEATH_EYE_OVERCRIT_FACTOR = 1.5;

    /** Schadensfaktor eines geladenen Nachbrenners ({@value}). */
    private static final double AFTERBURNER_DAMAGE_FACTOR = 1.6;

    /** Schadensfaktor gegen markierte Gegner ({@value}). */
    private static final double MARK_DAMAGE_FACTOR = 1.5;

    /** Schadensfaktor, wenn ein Schildträger frontal blockt ({@value}). */
    private static final double FRONT_BLOCK_DAMAGE_FACTOR = .15;

    /** Schadensfaktor gegen Panzerschwarm-Gegner bei normalen Treffern ({@value}). */
    private static final double PLATED_DAMAGE_FACTOR = .35;

    /** Schadensfaktor gegen die Schale der Panzerkrabbe von vorn ({@value}). */
    private static final double CRAB_SHELL_DAMAGE_FACTOR = .2;

    /** Die Krabbenschale meldet einen Block nur bei einem von so vielen Treffern ({@value}). */
    private static final int CRAB_BLOCK_EVENT_ONE_IN = 4;

    /** Schadensfaktor von Nullpunkt gegen eingefrorene Gegner ({@value}). */
    private static final int ABSOLUTE_ZERO_DAMAGE_FACTOR = 2;

    /** Schadensfaktor gegen Gegner mit dem Affix Gepanzert ({@value}). */
    private static final double ARMORED_AFFIX_DAMAGE_FACTOR = .6;

    /** Prallt mehr als dieser Anteil ab, kann die Deckung einen Block melden ({@value}). */
    private static final double GUARD_BLOCK_EVENT_SHARE = .5;

    /** Die Deckung meldet einen Block nur bei einem von so vielen Treffern ({@value}). */
    private static final int GUARD_BLOCK_EVENT_ONE_IN = 5;

    /** Schadenszuschlag je Tiefenrausch-Stapel ({@value}). */
    private static final double DEPTH_RUSH_SHARE_PER_STACK = .03;

    /** Unter diesem Anteil am maximalen Leben wirkt Adrenalin ({@value}). */
    private static final double ADRENALINE_HEALTH_SHARE = .35;

    /** Schadenszuschlag je Stufe Adrenalin ({@value}). */
    private static final double ADRENALINE_SHARE_PER_STACK = .3;

    /** Schadenszuschlag je Stufe Hinterhalt bei Treffern in den Rücken ({@value}). */
    private static final double AMBUSH_SHARE_PER_STACK = .35;

    /** Reichweite des Laternenkegels vor der Figur in Welteinheiten ({@value}). */
    private static final int LANTERN_REACH = 340;

    /** Höhe der Kegelmitte über den Füssen der Figur in Welteinheiten ({@value}). */
    private static final int LANTERN_HEIGHT = 100;

    /** Halbe Höhe des Laternenkegels in Welteinheiten ({@value}). */
    private static final int LANTERN_HALF_HEIGHT = 130;

    /** Schadenszuschlag je Stufe Laterne im Lichtkegel ({@value}). */
    private static final double LANTERN_SHARE_PER_STACK = .2;

    private final GameRun run;

    /**
     * Merkt sich den Tauchgang für Ereignisse, Zufallsstrom und Figur.
     *
     * @param run laufender Tauchgang
     */
    DamageFactors(GameRun run) {
        this.run = run;
    }

    /**
     * Multipliziert den Schaden mit dem Wert der Figur, der zur Herkunft passt.
     *
     * @param hit laufender Treffer
     * @param damage Schaden vor diesem Schritt
     * @return Schaden nach diesem Schritt
     */
    static double scaleBySource(EnemyHit.Hit hit, double damage) {
        var p = hit.player();
        var s = hit.stats();
        switch (hit.source()) {
            case MELEE, PROJECTILE, CHAIN, DASH, ORBIT ->
                    damage *= s.damage() * (p.build.explorer ? Build.EXPLORER_DAMAGE_FACTOR : 1);
            case ABILITY, EXPLOSION, DRONE -> damage *= s.abilityDamage();
            case BURN, MACHINE -> {}
        }
        return damage;
    }

    /**
     * Rechnet den kritischen Schaden samt Überkritik und Todesblick ein.
     *
     * @param hit laufender Treffer
     * @param damage Schaden vor diesem Schritt
     * @param tier gewürfelte Kritikstufe, 0 ohne Kritik
     * @param crit {@code true} bei kritischem Treffer
     * @return Schaden nach diesem Schritt
     */
    static double scaleByCrit(EnemyHit.Hit hit, double damage, int tier, boolean crit) {
        var p = hit.player();
        var s = hit.stats();
        if (crit) {
            // Überkritik: jede weitere Stufe legt 60 % des kritischen Schadens drauf.
            damage *= s.critDamage() * (1 + OVERCRIT_SHARE_PER_TIER * (tier - 1));
            if (tier > 1 && p.build.stacks(Item.DEATH_EYE) > 0) damage *= DEATH_EYE_OVERCRIT_FACTOR;
        }
        return damage;
    }

    /**
     * Rechnet Nachbrenner, Lagezuschläge und Markierung ein; verbraucht einen geladenen
     * Nachbrenner.
     *
     * @param hit laufender Treffer
     * @param damage Schaden vor diesem Schritt
     * @return Schaden nach diesem Schritt
     */
    double scaleByAttackBonuses(EnemyHit.Hit hit, double damage) {
        var e = hit.target();
        var p = hit.player();
        if (hit.direct() && p.moves.afterburner) {
            damage *= AFTERBURNER_DAMAGE_FACTOR;
            p.moves.afterburner = false;
        }
        if (hit.source() != Source.BURN) damage *= situational(e);
        if (e.statuses.active(Status.MARK)) damage *= MARK_DAMAGE_FACTOR;
        return damage;
    }

    /**
     * Rechnet Frontalblock, Bosspanzer, Panzerschwarm und Krabbenschale ein. Zieht bei der
     * Krabbenschale einen Zufallswert für das Blockereignis.
     *
     * @param hit laufender Treffer
     * @param damage Schaden vor diesem Schritt
     * @param crit {@code true} bei kritischem Treffer
     * @return Schaden nach diesem Schritt
     */
    double reduceByBlockAndArmor(EnemyHit.Hit hit, double damage, boolean crit) {
        var e = hit.target();
        var source = hit.source();
        if (source != Source.BURN && source != Source.MACHINE && blocksFront(e, hit.sourceX())) {
            damage *= FRONT_BLOCK_DAMAGE_FACTOR;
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
        if (e.plated && plain) damage *= PLATED_DAMAGE_FACTOR;
        // Im Panzerschwarm ersetzt der Panzer die Schale, sonst wären Krabben fast unverwundbar.
        if (e.behavior.bearsShell() && plain && !e.plated && shellFront(e, hit.sourceX())) {
            damage *= CRAB_SHELL_DAMAGE_FACTOR;
            if (run.rng.nextInt(CRAB_BLOCK_EVENT_ONE_IN) == 0)
                run.emit(GameEvent.at(GameEvent.Type.BLOCK, e.x, e.centerY()));
        }
        return damage;
    }

    /**
     * Rechnet Nullpunkt, das Affix Gepanzert, den Eliteschild und die Phasengrenze des Ziels ein.
     *
     * @param hit laufender Treffer
     * @param damage Schaden vor diesem Schritt
     * @return Schaden nach diesem Schritt
     */
    static double scaleByTargetState(EnemyHit.Hit hit, double damage) {
        var e = hit.target();
        var p = hit.player();
        if (p.build.stacks(Item.ABSOLUTE_ZERO) > 0 && e.statuses.active(Status.FREEZE))
            damage *= ABSOLUTE_ZERO_DAMAGE_FACTOR;
        if (e.affix == Affix.ARMORED) damage *= ARMORED_AFFIX_DAMAGE_FACTOR;
        if (e.eliteShield > 0) {
            double absorbed = Math.min(e.eliteShield, damage);
            e.eliteShield -= absorbed;
            damage -= absorbed;
        }
        damage = e.limitDamage(damage);
        return damage;
    }

    /**
     * Lässt nur so viel Schaden durch, wie die offene Deckung des Ziels erlaubt, und verbraucht
     * sie. Zieht einen Zufallswert für das Blockereignis, wenn mehr als die Hälfte abprallt.
     *
     * @param hit laufender Treffer
     * @param damage Schaden vor diesem Schritt
     * @return durchgelassener Schaden
     */
    double throughGuard(EnemyHit.Hit hit, double damage) {
        var e = hit.target();
        // Deckung: was über die offene Deckung hinausgeht, prallt ab. Eigene Torpedos und
        // Anlagen schlagen durch, das ist die Belohnung fürs Mitdenken.
        double allowed = Math.min(damage, Math.max(0, e.guard));
        e.guard -= allowed;
        if (allowed < damage * GUARD_BLOCK_EVENT_SHARE
                && run.rng.nextInt(GUARD_BLOCK_EVENT_ONE_IN) == 0)
            run.emit(GameEvent.at(GameEvent.Type.BLOCK, e.x, e.centerY()));
        return allowed;
    }

    /**
     * Lagefaktor aus Tiefenrausch, Adrenalin, Hinterhalt und Laternenkegel, in dieser Folge.
     *
     * @param e getroffener Gegner
     * @return Faktor auf den Schaden, 1 ohne Zuschlag
     */
    private double situational(Enemy e) {
        var p = run.player;
        double factor = 1 + DEPTH_RUSH_SHARE_PER_STACK * p.supplies.rushStacks;
        if (p.health < p.maxHealth * ADRENALINE_HEALTH_SHARE)
            factor *= 1 + ADRENALINE_SHARE_PER_STACK * p.build.stacks(Item.ADRENALINE);
        boolean behind = e.facing == (int) Math.signum(e.x - p.x);
        if (behind) factor *= 1 + AMBUSH_SHARE_PER_STACK * p.build.stacks(Item.AMBUSH);
        boolean lit =
                (e.x - p.x) * p.facing > 0
                        && Math.abs(e.x - p.x) < LANTERN_REACH
                        && Math.abs(e.centerY() - (p.y - LANTERN_HEIGHT)) < LANTERN_HALF_HEIGHT;
        if (lit) factor *= 1 + LANTERN_SHARE_PER_STACK * p.build.stacks(Item.LANTERN);
        return factor;
    }

    /**
     * Eine Schale schützt vorn, solange ihr Träger nicht zuschlägt oder betäubt ist.
     *
     * @param e Gegner mit Schale ({@link EnemyBehavior#bearsShell})
     * @param sourceX x-Lage der Trefferquelle in Welteinheiten
     * @return {@code true}, wenn der Treffer von vorn auf die Schale geht
     */
    private static boolean shellFront(Enemy e, double sourceX) {
        return e.state != Enemy.State.STRIKE
                && e.state != Enemy.State.STUNNED
                && Math.signum(sourceX - e.x) == e.facing;
    }

    /**
     * Ein Gegner mit Schild ({@link EnemyBehavior#bearsShield}) blockt von vorn, solange er sich
     * nicht erholt oder betäubt ist.
     *
     * @param e getroffener Gegner
     * @param sourceX x-Lage der Trefferquelle in Welteinheiten
     * @return {@code true}, wenn der Gegner einen Schild trägt und den Treffer frontal blockt
     */
    private static boolean blocksFront(Enemy e, double sourceX) {
        return e.behavior.bearsShield()
                && e.state != Enemy.State.RECOVER
                && e.state != Enemy.State.STUNNED
                && Math.signum(sourceX - e.x) == e.facing;
    }
}
