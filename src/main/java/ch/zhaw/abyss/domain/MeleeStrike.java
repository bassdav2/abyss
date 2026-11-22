package ch.zhaw.abyss.domain;

/**
 * Nahkampfschlag im Trefferfenster: Klingenwelle, Treffer in der Zone und die Bodenwellen des
 * zweiten Ankerschlags.
 *
 * <p>Muster: Pure Fabrication (aus {@link Arsenal} gelöst), Mitspieler {@link ComboAttack}, {@link
 * StrikeZone}, {@link BladeWaves}.
 */
final class MeleeStrike {
    /** Schlagindex des zweiten Schlags, mit dem der Ankerhammer Bodenwellen auslöst ({@value}). */
    private static final int SECOND_SWING_INDEX = 1;

    /** Abstand des Startpunkts einer Bodenwelle neben der Figur in Welteinheiten ({@value}). */
    private static final int WAVE_OFFSET_X = 60;

    /**
     * Höhe des Startpunkts einer Bodenwelle über dem Fusspunkt der Figur in Welteinheiten
     * ({@value}).
     */
    private static final int WAVE_HEIGHT = 18;

    /** Tempo einer Bodenwelle in Einheiten pro Sekunde ({@value}). */
    private static final int WAVE_SPEED = 620;

    /** Anteil am Schlagschaden je Bodenwelle ({@value}). */
    private static final double WAVE_DAMAGE_SHARE = .6;

    /** Trefferradius einer Bodenwelle in Welteinheiten ({@value}). */
    private static final int WAVE_RADIUS = 24;

    /** Lebensdauer einer Bodenwelle in Sekunden ({@value}). */
    private static final double WAVE_LIFE_SECONDS = .7;

    /** Rückstoss einer Bodenwelle in Einheiten pro Sekunde ({@value}). */
    private static final int WAVE_KNOCKBACK = 300;

    /** Abstand des Ereignisankers vor der Figur in Welteinheiten ({@value}). */
    private static final int EVENT_OFFSET_X = 80;

    /** Gemeldeter Radius der Bodenwellen in Welteinheiten ({@value}). */
    private static final int EVENT_RADIUS = 120;

    private final GameRun run;
    private final StrikeZone strikeZone;
    private final BladeWaves bladeWaves;

    /**
     * Merkt sich Tauchgang und Mitarbeiter; die Figur wird bei jedem Schritt neu gelesen.
     *
     * @param run laufender Tauchgang
     * @param strikeZone Trefferzone des Schlags
     * @param bladeWaves Klingenwelle
     */
    MeleeStrike(GameRun run, StrikeZone strikeZone, BladeWaves bladeWaves) {
        this.run = run;
        this.strikeZone = strikeZone;
        this.bladeWaves = bladeWaves;
    }

    /**
     * Wirkt den Schlag, solange die Schlagzeit im Trefferfenster liegt (beide Grenzen
     * eingeschlossen).
     *
     * @param swing laufender Schlag
     */
    void update(Swing swing) {
        var p = run.player;
        if (p.melee.swingTime >= swing.windup()
                && p.melee.swingTime <= swing.windup() + swing.active()) {
            if (!p.melee.waveFired && p.build.stacks(Item.BLADE_WAVE) > 0) {
                p.melee.waveFired = true;
                bladeWaves.fire(swing, p.facing);
            }
            strikeZone.hit(swing, false);
            if (p.build.weapon == Weapon.ANCHOR
                    && p.melee.swingIndex == SECOND_SWING_INDEX
                    && !p.melee.swingFired) anchorWaves(swing);
        }
    }

    /**
     * Ankerhammer: der zweite Schlag schickt je eine Bodenwelle nach links und rechts, zuerst
     * links, und meldet sie einmal. Setzt {@code swingFired} der Figur, damit die Wellen je Schlag
     * nur einmal kommen; verbraucht je Welle eine Kennung.
     *
     * @param swing laufender Schlag; liefert den Schaden
     */
    private void anchorWaves(Swing swing) {
        var p = run.player;
        p.melee.swingFired = true;
        for (int side : new int[] {-1, 1}) {
            var wave =
                    run.projectileSpawner.shoot(
                            Projectile.Kind.SHOCKWAVE,
                            true,
                            p.x + side * WAVE_OFFSET_X,
                            p.y - WAVE_HEIGHT,
                            side * WAVE_SPEED,
                            0,
                            swing.damage() * WAVE_DAMAGE_SHARE,
                            WAVE_RADIUS,
                            WAVE_LIFE_SECONDS);
            wave.knockback = WAVE_KNOCKBACK;
        }
        run.emit(
                new GameEvent(
                        GameEvent.Type.SLAM,
                        p.x + p.facing * EVENT_OFFSET_X,
                        p.y,
                        EVENT_RADIUS,
                        "player"));
    }
}
