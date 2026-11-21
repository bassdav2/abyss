package ch.zhaw.abyss.domain;

/**
 * Ablauf eines Waffenschlags: Start mit Kombinationszähler und Zeitfenstern, Angriffstempo und
 * Fortführen des laufenden Schlags bis zu seinem Ende.
 *
 * <p>Nicht zuständig für die Wirkung im Trefferfenster ({@link MeleeStrike}, {@link SlamStrike},
 * {@link HarpoonVolley}). Der laufende Schlag ist ein Feld von {@link Player}.
 *
 * <p>Muster: Pure Fabrication (aus {@link Arsenal} gelöst), Mitspieler {@link MeleeStrike}, {@link
 * SlamStrike}, {@link HarpoonVolley}.
 */
final class ComboAttack {
    private final GameRun run;
    private final MeleeStrike meleeStrike;
    private final SlamStrike slamStrike;
    private final HarpoonVolley harpoonVolley;

    /**
     * Merkt sich Tauchgang und Angriffsformen; die Figur wird bei jedem Schritt neu gelesen.
     *
     * @param run laufender Tauchgang
     * @param meleeStrike Nahkampfschlag
     * @param slamStrike Bodenstampfer
     * @param harpoonVolley Fernschuss
     */
    ComboAttack(
            GameRun run,
            MeleeStrike meleeStrike,
            SlamStrike slamStrike,
            HarpoonVolley harpoonVolley) {
        this.run = run;
        this.meleeStrike = meleeStrike;
        this.slamStrike = slamStrike;
        this.harpoonVolley = harpoonVolley;
    }

    /**
     * @return {@code true}, wenn weder Ausweichen noch Stampfer laufen und der laufende Schlag
     *     fehlt oder sein Abbruchfenster erreicht hat
     */
    boolean canAttack() {
        var p = run.player;
        if (p.dashTime > 0 || p.slamming) return false;
        return p.swing == null || p.swingTime >= p.swing.cancelTime();
    }

    private double attackSpeed() {
        var p = run.player;
        return p.stats.attackSpeed()
                * (p.overdriveTime > 0 ? 1.4 : 1)
                * (1 + Bloodrush.frenzyBonus(p));
    }

    /** Startet den nächsten Schlag der Kombination oder den Luftschlag und meldet ihn. */
    void startSwing() {
        var p = run.player;
        boolean air = !p.grounded;
        var combo = p.weapon.combo();
        Swing swing;
        if (air) {
            swing = p.weapon.air();
            p.swingIndex = -1;
        } else {
            if (p.comboTimer <= 0) p.comboStep = 0;
            p.swingIndex = p.comboStep % combo.size();
            swing = combo.get(p.swingIndex);
            p.comboStep = (p.swingIndex + 1) % combo.size();
        }
        p.swing = swing;
        p.swingTime = 0;
        p.swingHits.clear();
        p.swingCrates.clear();
        p.swingFired = false;
        p.waveFired = false;
        p.chainedThisSwing = false;
        p.comboTimer = swing.duration() / attackSpeed() + .4;
        if (!air && !swing.ranged()) p.lungeVelocity = p.facing * swing.lunge() * 11;
        if (swing.style() == Swing.Style.SLAM) {
            p.slamming = true;
            p.vy = 1650;
        }
        run.emit(
                new GameEvent(
                        GameEvent.Type.SWING,
                        p.x + p.facing * 50,
                        p.y - 60,
                        p.swingIndex,
                        swing.style().name()));
    }

    /**
     * Führt den laufenden Schlag um einen Schritt fort und beendet ihn nach seiner Dauer.
     *
     * @param dt Schrittweite in Sekunden
     */
    void updateSwing(double dt) {
        var p = run.player;
        var swing = p.swing;
        if (swing == null) return;
        p.swingTime += dt * attackSpeed();
        if (swing.style() == Swing.Style.SLAM) {
            slamStrike.update(swing);
        } else if (swing.ranged()) {
            if (!p.swingFired && p.swingTime >= swing.windup()) {
                p.swingFired = true;
                harpoonVolley.fire(swing);
            }
        } else meleeStrike.update(swing);
        if (p.swingTime >= swing.duration() && !p.slamming) p.swing = null;
    }
}
