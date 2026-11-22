package ch.zhaw.abyss.domain;

/**
 * Lichtbogen: ein durchschlagendes Geschoss in Blickrichtung.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link AbilityEffects}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link AbilityEffect}.
 */
final class ArcEffect implements AbilityEffect {
    /** Abstand des Abschusspunkts vor der Figur in Welteinheiten ({@value}). */
    private static final int MUZZLE_OFFSET_X = 45;

    /** Höhe des Abschusspunkts über dem Fusspunkt der Figur in Welteinheiten ({@value}). */
    private static final int MUZZLE_HEIGHT = 55;

    /** Tempo des Lichtbogens in Welteinheiten je Sekunde ({@value}). */
    private static final int ARC_SPEED = 960;

    /** Schaden des Lichtbogens ({@value}). */
    private static final int ARC_DAMAGE = 39;

    /** Trefferradius des Lichtbogens in Welteinheiten ({@value}). */
    private static final int ARC_RADIUS = 20;

    /** Lebensdauer des Lichtbogens in Sekunden ({@value}). */
    private static final int ARC_LIFE_SECONDS = 2;

    /** Höhe des Ereignisankers über dem Fusspunkt der Figur in Welteinheiten ({@value}). */
    private static final int EVENT_HEIGHT = 70;

    /**
     * Feuert einen durchschlagenden Lichtbogen in Blickrichtung und meldet ihn; verbraucht eine
     * Kennung.
     *
     * @param run laufender Tauchgang
     * @param p Figur, die die Fähigkeit auslöst
     */
    @Override
    public void apply(GameRun run, Player p) {
        run.projectileSpawner.shoot(
                Projectile.Kind.ARC,
                true,
                p.x + p.facing * MUZZLE_OFFSET_X,
                p.y - MUZZLE_HEIGHT,
                p.facing * ARC_SPEED,
                0,
                ARC_DAMAGE,
                ARC_RADIUS,
                ARC_LIFE_SECONDS);
        run.emit(GameEvent.at(GameEvent.Type.ARC, p.x, p.y - EVENT_HEIGHT));
    }
}
