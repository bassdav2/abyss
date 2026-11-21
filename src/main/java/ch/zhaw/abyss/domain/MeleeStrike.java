package ch.zhaw.abyss.domain;

/**
 * Nahkampfschlag im Trefferfenster: Klingenwelle, Treffer in der Zone und die Bodenwellen des
 * zweiten Ankerschlags.
 *
 * <p>Muster: Pure Fabrication (aus {@link Arsenal} gelöst), Mitspieler {@link ComboAttack}, {@link
 * StrikeZone}, {@link BladeWaves}.
 */
final class MeleeStrike {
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
        if (p.swingTime >= swing.windup() && p.swingTime <= swing.windup() + swing.active()) {
            if (!p.waveFired && p.stacks(Item.BLADE_WAVE) > 0) {
                p.waveFired = true;
                bladeWaves.fire(swing, p.facing);
            }
            strikeZone.hit(swing, false);
            if (p.weapon == Weapon.ANCHOR && p.swingIndex == 1 && !p.swingFired) anchorWaves(swing);
        }
    }

    private void anchorWaves(Swing swing) {
        var p = run.player;
        p.swingFired = true;
        for (int side : new int[] {-1, 1}) {
            var wave =
                    run.shoot(
                            Projectile.Kind.SHOCKWAVE,
                            true,
                            p.x + side * 60,
                            p.y - 18,
                            side * 620,
                            0,
                            swing.damage() * .6,
                            24,
                            .7);
            wave.knockback = 300;
        }
        run.emit(new GameEvent(GameEvent.Type.SLAM, p.x + p.facing * 80, p.y, 120, "player"));
    }
}
