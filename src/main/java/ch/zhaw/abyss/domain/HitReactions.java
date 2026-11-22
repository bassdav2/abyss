package ch.zhaw.abyss.domain;

/**
 * Wendet die Folgen eines Treffers auf einen Gegner an: Rückstoss, Sog, Taumeln und Zustände.
 *
 * <p>Nicht zuständig für den Schaden selbst ({@link EnemyHit}).
 *
 * <p>Muster: Pure Fabrication (trennt die Trefferfolge von der Schadensrechnung), Mitspieler {@link
 * EnemyHit}.
 */
final class HitReactions {
    /** Restabstand eines gezogenen Gegners zur Figur in Welteinheiten ({@value}). */
    private static final int PULL_STOP_DISTANCE = 50;

    /** Abklingrate des Rückstosses pro Sekunde; Anfangstempo = Rate · Strecke ({@value}). */
    private static final int PULL_DECAY_PER_SECOND = 9;

    /** Betäubung eines gezogenen Gegners in Sekunden ({@value}). */
    private static final double PULL_STUN_SECONDS = .35;

    /** Taumeln eines getroffenen Gegners beim Anlauf oder Erholen in Sekunden ({@value}). */
    private static final double STAGGER_STUN_SECONDS = .2;

    /** Chance je Stufe Ballastgurt, ein Ausholen zu unterbrechen ({@value}). */
    private static final double BALLAST_STUN_CHANCE_PER_STACK = .25;

    /** Betäubung durch den Ballastgurt in Sekunden ({@value}). */
    private static final double BALLAST_STUN_SECONDS = .4;

    /** Branddauer eines Treffers in Sekunden ({@value}). */
    private static final int BURN_SECONDS = 3;

    /** Grundschaden des Brandes pro Sekunde vor Brandkraft ({@value}). */
    private static final int BURN_BASE_DAMAGE_PER_SECOND = 5;

    /** Zusätzlicher Brandschaden pro Sekunde als Anteil des Grundschadens ({@value}). */
    private static final double BURN_SHARE_OF_HIT = .15;

    /** Dauer der Kälte in Sekunden ({@value}). */
    private static final double CHILL_SECONDS = 2.5;

    private final GameRun run;

    /**
     * Merkt sich den Tauchgang; Figur, Werte und Zufallsstrom werden bei jedem Aufruf neu gelesen.
     *
     * @param run laufender Tauchgang
     */
    HitReactions(GameRun run) {
        this.run = run;
    }

    /**
     * Negativer Rückstoss zieht den Gegner vor die Figur und betäubt ihn kurz; fest montierte
     * ({@link EnemyBehavior#immovable}) und versteckte Gegner bleiben stehen. Der Rückstoss klingt
     * mit {@code e^-9t} ab, daher legt ein Anfangstempo von {@value #PULL_DECAY_PER_SECOND} · d
     * ungefähr die Strecke d zurück.
     *
     * @param e gezogener Gegner
     * @param sourceX x-Lage der Trefferquelle in Welteinheiten
     */
    private void pull(Enemy e, double sourceX) {
        if (e.behavior.immovable() || e.state == Enemy.State.HIDDEN) return;
        double gap = Math.abs(e.x - sourceX) - e.width / 2 - PULL_STOP_DISTANCE;
        if (gap <= 0) return;
        e.knockVx = -Math.signum(e.x - sourceX) * PULL_DECAY_PER_SECOND * gap * e.pullFactor();
        e.stun(PULL_STUN_SECONDS);
    }

    /**
     * Stösst den Gegner vom Treffer weg und lässt ihn taumeln. Ein negativer Rückstoss zieht statt
     * zu stossen; fest montierte und versteckte Gegner bewegen sich nicht. Beim Anlauf und beim
     * Erholen taumelt der Gegner immer; beim Ausholen zieht ein direkter Treffer einen Zufallswert
     * für den Ballastgurt, auch ohne Ballastgurt.
     *
     * @param e getroffener Gegner
     * @param knockback Rückstoss in Welteinheiten je Sekunde, negativ für Sog
     * @param sourceX x-Lage der Trefferquelle in Welteinheiten
     * @param direct {@code true} für Nahkampf und Geschoss
     */
    void applyKnockback(Enemy e, double knockback, double sourceX, boolean direct) {
        if (knockback < 0) {
            pull(e, sourceX);
            return;
        }
        if (knockback <= 0 || e.behavior.immovable() || e.state == Enemy.State.HIDDEN) return;
        double direction = e.x == sourceX ? run.player.facing : Math.signum(e.x - sourceX);
        e.knockVx =
                direction * knockback * run.player.build.stats.knockback() * e.knockbackFactor();
        if (!e.staggerable()) return;
        if (e.state == Enemy.State.APPROACH || e.state == Enemy.State.RECOVER)
            e.stun(STAGGER_STUN_SECONDS);
        else if (direct
                && e.state == Enemy.State.WINDUP
                && run.rng.nextDouble()
                        < BALLAST_STUN_CHANCE_PER_STACK * run.player.build.stacks(Item.BALLAST))
            e.stun(BALLAST_STUN_SECONDS);
    }

    /**
     * Setzt Brand und Kälte nach den Chancen der Figur. Zieht je Zustand einen Zufallswert, aber
     * nur, wenn seine Chance über 0 liegt.
     *
     * @param e getroffener Gegner
     * @param base Grundschaden des Treffers vor Faktoren
     */
    void applyStatuses(Enemy e, double base) {
        var s = run.player.build.stats;
        if (s.burnChance() > 0 && run.rng.nextDouble() < s.burnChance())
            e.statuses.ignite(
                    BURN_SECONDS,
                    (BURN_BASE_DAMAGE_PER_SECOND + base * BURN_SHARE_OF_HIT) * s.burnPower());
        if (s.chillChance() > 0 && run.rng.nextDouble() < s.chillChance()) {
            e.statuses.apply(Status.CHILL, CHILL_SECONDS);
            run.emit(GameEvent.at(GameEvent.Type.FREEZE, e.x, e.centerY()));
        }
    }
}
