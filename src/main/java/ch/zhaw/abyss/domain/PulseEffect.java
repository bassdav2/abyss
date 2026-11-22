package ch.zhaw.abyss.domain;

/**
 * Schildimpuls: trifft und betäubt Gegner im Umkreis und löscht feindliche Geschosse.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link AbilityEffects}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link AbilityEffect}.
 */
final class PulseEffect implements AbilityEffect {
    /** Grundradius des Impulses in Welteinheiten vor dem Flächenfaktor ({@value}). */
    private static final int PULSE_RADIUS = 300;

    /** Abzug vom Radius für das gemeldete Ereignis in Welteinheiten ({@value}). */
    private static final int EVENT_RADIUS_INSET = 10;

    /** Zuschlag auf den Radius für die Rastersuche in Welteinheiten ({@value}). */
    private static final int GRID_SEARCH_MARGIN = 100;

    /** Schaden des Impulses an jedem Gegner ({@value}). */
    private static final int PULSE_DAMAGE = 34;

    /** Rückstoss des Impulses in Welteinheiten je Sekunde ({@value}). */
    private static final int PULSE_KNOCKBACK = 380;

    /** Betäubung überlebender, nicht versteckter Gegner in Sekunden ({@value}). */
    private static final double STUN_SECONDS = 1.1;

    /**
     * Fester Radius, in dem feindliche Geschosse verschwinden, in Welteinheiten, ohne Flächenfaktor
     * ({@value}).
     */
    private static final int SHOT_CLEAR_RADIUS = 300;

    /**
     * Meldet den Impuls, trifft jeden lebenden Gegner im Radius mal Flächenfaktor mit Schaden und
     * Rückstoss und betäubt ihn gleich danach, wenn er überlebt und nicht versteckt ist; löscht
     * zuletzt feindliche Geschosse im festen Radius. Die Treffer können in {@link Combat} Zufall
     * ziehen.
     *
     * @param run laufender Tauchgang
     * @param p Figur, die die Fähigkeit auslöst
     */
    @Override
    public void apply(GameRun run, Player p) {
        double radius = PULSE_RADIUS * p.build.stats.area();
        run.emit(
                new GameEvent(
                        GameEvent.Type.PULSE, p.x, p.centerY(), radius - EVENT_RADIUS_INSET, ""));
        for (var e :
                run.gridCache.current().around(p.x, p.centerY(), radius + GRID_SEARCH_MARGIN)) {
            if (!e.alive() || Math.hypot(e.x - p.x, e.centerY() - p.centerY()) > radius) continue;
            run.combat.hitEnemy(e, PULSE_DAMAGE, Combat.Source.ABILITY, PULSE_KNOCKBACK, p.x);
            if (e.alive() && e.state != Enemy.State.HIDDEN) e.stun(STUN_SECONDS);
        }
        run.projectiles.removeIf(
                q -> !q.friendly && Math.hypot(q.x - p.x, q.y - p.centerY()) < SHOT_CLEAR_RADIUS);
    }
}
