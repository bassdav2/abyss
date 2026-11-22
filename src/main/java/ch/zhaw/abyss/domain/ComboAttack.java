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
    /** Schlagindex des Luftschlags, der nicht zur Kombination gehört ({@value}). */
    private static final int AIR_SWING_INDEX = -1;

    /** Kombinationsschritt, mit dem eine abgelaufene Kombination neu beginnt ({@value}). */
    private static final int FIRST_COMBO_STEP = 0;

    /**
     * Schlagindex des dritten Schlags einer Kombination; bei kürzeren Kombinationen nie erreicht
     * ({@value}).
     */
    static final int THIRD_SWING_INDEX = 2;

    /**
     * Faktor vom Vorstoss eines Schlags auf das Vorstosstempo der Figur in Einheiten pro Sekunde
     * ({@value}).
     */
    static final int LUNGE_SPEED_FACTOR = 11;

    /** Faktor auf das Angriffstempo während der Überlastung ({@value}). */
    private static final double OVERDRIVE_SPEED_FACTOR = 1.4;

    /**
     * Nachfrist nach dem Ende eines Schlags, in der die Kombination weiterläuft, in Sekunden
     * ({@value}).
     */
    private static final double COMBO_GRACE_SECONDS = .4;

    /** Fallgeschwindigkeit beim Start eines Stampfers in Einheiten pro Sekunde ({@value}). */
    private static final int SLAM_DIVE_SPEED = 1650;

    /** Abstand des Ereignisankers vor der Figur in Welteinheiten ({@value}). */
    private static final int EVENT_OFFSET_X = 50;

    /** Höhe des Ereignisankers über dem Fusspunkt der Figur in Welteinheiten ({@value}). */
    private static final int EVENT_HEIGHT = 60;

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
     * Ob die Figur jetzt einen neuen Schlag beginnen darf.
     *
     * @return {@code true}, wenn weder Ausweichen noch Stampfer laufen und der laufende Schlag
     *     fehlt oder sein Abbruchfenster erreicht hat
     */
    boolean canAttack() {
        var p = run.player;
        if (p.dashTime > 0 || p.slamming) return false;
        return p.melee.swing == null || p.melee.swingTime >= p.melee.swing.cancelTime();
    }

    /**
     * Angriffstempo der Figur aus Werten, Überlastung und Blutrausch, in dieser Reihenfolge
     * multipliziert.
     *
     * @return Faktor auf die Schlagzeit, 1 ist Grundtempo
     */
    private double attackSpeed() {
        var p = run.player;
        return p.build.stats.attackSpeed()
                * (p.abilities.overdriveTime > 0 ? OVERDRIVE_SPEED_FACTOR : 1)
                * (1 + Bloodrush.frenzyBonus(p));
    }

    /** Startet den nächsten Schlag der Kombination oder den Luftschlag und meldet ihn. */
    void startSwing() {
        var p = run.player;
        boolean air = !p.grounded;
        var combo = p.build.weapon.combo();
        Swing swing;
        if (air) {
            swing = p.build.weapon.air();
            p.melee.swingIndex = AIR_SWING_INDEX;
        } else {
            if (p.melee.comboTimer <= 0) p.melee.comboStep = FIRST_COMBO_STEP;
            p.melee.swingIndex = p.melee.comboStep % combo.size();
            swing = combo.get(p.melee.swingIndex);
            p.melee.comboStep = (p.melee.swingIndex + 1) % combo.size();
        }
        p.melee.swing = swing;
        p.melee.swingTime = 0;
        p.melee.swingHits.clear();
        p.melee.swingCrates.clear();
        p.melee.swingFired = false;
        p.melee.waveFired = false;
        p.melee.chainedThisSwing = false;
        p.melee.comboTimer = swing.duration() / attackSpeed() + COMBO_GRACE_SECONDS;
        if (!air && !swing.ranged())
            p.lungeVelocity = p.facing * swing.lunge() * LUNGE_SPEED_FACTOR;
        if (swing.style() == Swing.Style.SLAM) {
            p.slamming = true;
            p.vy = SLAM_DIVE_SPEED;
        }
        run.emit(
                new GameEvent(
                        GameEvent.Type.SWING,
                        p.x + p.facing * EVENT_OFFSET_X,
                        p.y - EVENT_HEIGHT,
                        p.melee.swingIndex,
                        swing.style().name()));
    }

    /**
     * Führt den laufenden Schlag um einen Schritt fort und beendet ihn nach seiner Dauer.
     *
     * @param dt Schrittweite in Sekunden
     */
    void updateSwing(double dt) {
        var p = run.player;
        var swing = p.melee.swing;
        if (swing == null) return;
        p.melee.swingTime += dt * attackSpeed();
        if (swing.style() == Swing.Style.SLAM) {
            slamStrike.update(swing);
        } else if (swing.ranged()) {
            if (!p.melee.swingFired && p.melee.swingTime >= swing.windup()) {
                p.melee.swingFired = true;
                harpoonVolley.fire(swing);
            }
        } else meleeStrike.update(swing);
        if (p.melee.swingTime >= swing.duration() && !p.slamming) p.melee.swing = null;
    }
}
