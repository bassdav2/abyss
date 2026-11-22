package ch.zhaw.abyss.domain;

/**
 * Kryogranate: eine geworfene Granate, die beim Aufprall einfriert.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link AbilityEffects}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link AbilityEffect}.
 */
final class CryoEffect implements AbilityEffect {
    /** Abstand des Abwurfpunkts vor der Figur in Welteinheiten ({@value}). */
    private static final int MUZZLE_OFFSET_X = 30;

    /** Höhe des Abwurfpunkts über dem Fusspunkt der Figur in Welteinheiten ({@value}). */
    private static final int MUZZLE_HEIGHT = 90;

    /** Waagrechtes Wurftempo in Welteinheiten je Sekunde ({@value}). */
    private static final int THROW_SPEED = 620;

    /** Senkrechtes Wurftempo in Welteinheiten je Sekunde, negativ nach oben ({@value}). */
    private static final int THROW_LIFT_SPEED = -520;

    /** Schaden der Granate beim Aufprall ({@value}). */
    private static final int GRENADE_DAMAGE = 20;

    /** Trefferradius der Granate in Welteinheiten ({@value}). */
    private static final int GRENADE_RADIUS = 12;

    /** Lebensdauer der Granate in Sekunden ({@value}). */
    private static final int GRENADE_LIFE_SECONDS = 3;

    /** Schwerkraft der Granate in Welteinheiten je Quadratsekunde ({@value}). */
    private static final int GRENADE_GRAVITY = 1500;

    /** Explosionsradius vor dem Flächenfaktor in Welteinheiten ({@value}). */
    private static final int EXPLOSION_RADIUS = 175;

    /** Höhe des Ereignisankers über dem Fusspunkt der Figur in Welteinheiten ({@value}). */
    private static final int EVENT_HEIGHT = 90;

    /**
     * Wirft eine Kryogranate in Blickrichtung, die unter Schwerkraft fällt und beim Aufprall im
     * Explosionsradius mal Flächenfaktor einfriert, und meldet den Wurf; verbraucht eine Kennung.
     *
     * @param run laufender Tauchgang
     * @param p Figur, die die Fähigkeit auslöst
     */
    @Override
    public void apply(GameRun run, Player p) {
        var grenade =
                run.projectileSpawner.shoot(
                        Projectile.Kind.CRYO,
                        true,
                        p.x + p.facing * MUZZLE_OFFSET_X,
                        p.y - MUZZLE_HEIGHT,
                        p.facing * THROW_SPEED,
                        THROW_LIFT_SPEED,
                        GRENADE_DAMAGE,
                        GRENADE_RADIUS,
                        GRENADE_LIFE_SECONDS);
        grenade.gravity = GRENADE_GRAVITY;
        grenade.explosionRadius = EXPLOSION_RADIUS * p.build.stats.area();
        grenade.status = Status.FREEZE;
        run.emit(GameEvent.at(GameEvent.Type.SHOT, p.x, p.y - EVENT_HEIGHT));
    }
}
