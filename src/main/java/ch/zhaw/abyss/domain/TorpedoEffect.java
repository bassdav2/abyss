package ch.zhaw.abyss.domain;

/**
 * Minitorpedo: zielsuchende Torpedos, die in grossem Radius explodieren.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link AbilityEffects}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link AbilityEffect}.
 */
final class TorpedoEffect implements AbilityEffect {
    /** Abstand des Abschusspunkts vor der Figur in Welteinheiten ({@value}). */
    private static final int MUZZLE_OFFSET_X = 40;

    /** Höhe des ersten Abschusspunkts über dem Fusspunkt der Figur in Welteinheiten ({@value}). */
    private static final int MUZZLE_HEIGHT = 60;

    /**
     * Senkrechter Abstand zwischen den Abschusspunkten mehrerer Torpedos in Welteinheiten
     * ({@value}).
     */
    private static final int STACK_SPACING = 26;

    /** Waagrechtes Tempo eines Torpedos in Welteinheiten je Sekunde ({@value}). */
    private static final int TORPEDO_SPEED = 540;

    /** Senkrechtes Tempo je Fächerplatz in Welteinheiten je Sekunde ({@value}). */
    private static final int FAN_SPEED_STEP = 120;

    /** Schaden eines Torpedos ({@value}). */
    private static final int TORPEDO_DAMAGE = 60;

    /** Trefferradius eines Torpedos in Welteinheiten ({@value}). */
    private static final int TORPEDO_RADIUS = 16;

    /** Lebensdauer eines Torpedos in Sekunden ({@value}). */
    private static final int TORPEDO_LIFE_SECONDS = 3;

    /** Explosionsradius vor dem Flächenfaktor in Welteinheiten ({@value}). */
    private static final int EXPLOSION_RADIUS = 185;

    /** Höhe des Ereignisankers über dem Fusspunkt der Figur in Welteinheiten ({@value}). */
    private static final int EVENT_HEIGHT = 60;

    /**
     * Feuert einen Torpedo und je Zusatzgeschoss einen weiteren, senkrecht gestaffelt und
     * aufgefächert, alle zielsuchend mit Explosionsradius mal Flächenfaktor; meldet den Abschuss
     * einmal. Verbraucht je Torpedo eine Kennung.
     *
     * @param run laufender Tauchgang
     * @param p Figur, die die Fähigkeit auslöst
     */
    @Override
    public void apply(GameRun run, Player p) {
        int count = 1 + p.build.stats.extraProjectiles();
        for (int i = 0; i < count; i++) {
            var torpedo =
                    run.projectileSpawner.shoot(
                            Projectile.Kind.TORPEDO,
                            true,
                            p.x + p.facing * MUZZLE_OFFSET_X,
                            p.y - MUZZLE_HEIGHT - i * STACK_SPACING,
                            p.facing * TORPEDO_SPEED,
                            (i - (count - 1) / 2.0) * FAN_SPEED_STEP,
                            TORPEDO_DAMAGE,
                            TORPEDO_RADIUS,
                            TORPEDO_LIFE_SECONDS);
            torpedo.homing = true;
            torpedo.explosionRadius = EXPLOSION_RADIUS * p.build.stats.area();
        }
        run.emit(GameEvent.at(GameEvent.Type.TORPEDO, p.x, p.y - EVENT_HEIGHT));
    }
}
