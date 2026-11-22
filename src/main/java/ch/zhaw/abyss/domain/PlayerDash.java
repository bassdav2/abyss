package ch.zhaw.abyss.domain;

/**
 * Ausweichen der Figur: Beginn mit Dauer, Abklingzeit und Unverwundbarkeit, Nachbilder des
 * Phasenkerns und Treffer des Klingenrumpfs.
 *
 * <p>Nicht zuständig für Ausweichtempo und Ablauf der Ausweichzeit; die setzt {@link PlayerMotor}.
 *
 * <p>Muster: Pure Fabrication (aus {@link PlayerMotor} gelöst), Mitspieler {@link Player}, {@link
 * MoveState}.
 */
final class PlayerDash {
    /** Dauer des Ausweichens in Sekunden. */
    private static final double DASH_SECONDS = .18;

    /** Grundabklingzeit des Ausweichens in Sekunden vor den Faktoren. */
    private static final double DASH_COOLDOWN_SECONDS = .9;

    /** Abklingfaktor des Ausweichens mit Phasensturm. */
    private static final double PHASE_STORM_COOLDOWN_FACTOR = .5;

    /** Unverwundbarkeit, die ein Ausweichen mindestens gibt, in Sekunden. */
    private static final double DASH_INVULNERABLE_SECONDS = .26;

    /** Nachbilder je Ausweichen mit Phasensturm. */
    private static final int STORM_AFTERIMAGE_COUNT = 4;

    /** Nachbilder je Ausweichen ohne Phasensturm. */
    private static final int AFTERIMAGE_COUNT = 1;

    /** Abstand der Nachbilder entlang der Ausweichrichtung in Welteinheiten. */
    private static final int AFTERIMAGE_SPACING = 40;

    /** Schaden eines Nachbilds mit Phasensturm. */
    private static final int STORM_AFTERIMAGE_DAMAGE = 60;

    /** Schaden eines Nachbilds ohne Phasensturm. */
    private static final int AFTERIMAGE_DAMAGE = 34;

    /** Trefferradius eines Nachbilds in Welteinheiten. */
    private static final int AFTERIMAGE_RADIUS = 30;

    /** Lebensdauer des ersten Nachbilds in Sekunden. */
    private static final double AFTERIMAGE_LIFE_SECONDS = .55;

    /** Zusätzliche Lebensdauer je weiterem Nachbild in Sekunden. */
    private static final double AFTERIMAGE_LIFE_STEP_SECONDS = .08;

    /** Explosionsradius eines Nachbilds in Welteinheiten vor dem Flächenfaktor. */
    private static final int AFTERIMAGE_BLAST_RADIUS = 150;

    /** Schaden des Klingenrumpfs je Stufe. */
    private static final int DASH_BLADE_DAMAGE_PER_STACK = 18;

    /** Rückstoss des Klingenrumpfs in Welteinheiten je Sekunde. */
    private static final int DASH_BLADE_KNOCKBACK = 120;

    /** Tauchgang, dessen Figur ausweicht; die Figur wird bei jedem Aufruf neu gelesen. */
    private final GameRun run;

    /**
     * Erzeugt den Mitarbeiter; liest nichts aus {@code run}, weil {@link PlayerMotor} ihn vor der
     * Figur baut.
     *
     * @param run Tauchgang
     */
    PlayerDash(GameRun run) {
        this.run = run;
    }

    /**
     * Beginnt ein Ausweichen: Dauer, Abklingzeit, Mindest-Unverwundbarkeit, Abbruch des Schlags,
     * Nachbrenner und Nachbilder des Phasenkerns (nur im laufenden Kampf), dann das Ereignis.
     */
    void startDash() {
        var p = run.player;
        p.moves.dashTime = DASH_SECONDS;
        p.moves.dashCooldown =
                DASH_COOLDOWN_SECONDS
                        * p.build.stats.cooldown()
                        * (p.build.stacks(Item.PHASE_STORM) > 0 ? PHASE_STORM_COOLDOWN_FACTOR : 1);
        p.protection.invulnerableTime =
                Math.max(DASH_INVULNERABLE_SECONDS, p.protection.invulnerableTime);
        if (!p.grounded) p.moves.useAirDash();
        p.melee.swing = null;
        p.moves.clearDashHits();
        if (p.build.stacks(Item.AFTERBURNER) > 0) p.moves.afterburner = true;
        if (p.build.stacks(Item.PHASE_CORE) > 0 && run.view().phase() == GameRun.Phase.RUNNING)
            spawnAfterimages(p);
        run.emit(GameEvent.at(GameEvent.Type.DASH, p.x, p.y));
    }

    /**
     * Legt Nachbilder des Phasenkerns entlang der Ausweichstrecke; verbraucht je Nachbild eine
     * Kennung.
     *
     * @param p Figur
     */
    private void spawnAfterimages(Player p) {
        boolean storm = p.build.stacks(Item.PHASE_STORM) > 0;
        // Phasensturm: eine Spur aus Nachbildern entlang der Ausweichstrecke.
        for (int i = 0; i < (storm ? STORM_AFTERIMAGE_COUNT : AFTERIMAGE_COUNT); i++) {
            var image =
                    run.projectileSpawner.shoot(
                            Projectile.Kind.AFTERIMAGE,
                            true,
                            p.x + p.facing * i * AFTERIMAGE_SPACING,
                            p.centerY(),
                            0,
                            0,
                            storm ? STORM_AFTERIMAGE_DAMAGE : AFTERIMAGE_DAMAGE,
                            AFTERIMAGE_RADIUS,
                            AFTERIMAGE_LIFE_SECONDS + i * AFTERIMAGE_LIFE_STEP_SECONDS);
            image.explosionRadius = AFTERIMAGE_BLAST_RADIUS * (storm ? p.build.stats.area() : 1);
        }
    }

    /**
     * Trifft mit dem Klingenrumpf jeden lebenden Gegner, den die Figur während des Ausweichens
     * berührt, einmal je Ausweichen. Läuft über alle Gegner statt über das Raster und merkt sich
     * den Gegner vor dem Treffer; nur im laufenden Kampf.
     *
     * @param p Figur
     */
    void dashBlade(Player p) {
        if (run.view().phase() != GameRun.Phase.RUNNING) return;
        for (int i = 0; i < run.enemies.size(); i++) {
            var e = run.enemies.get(i);
            if (e.alive() && !p.moves.hitByDash(e.id) && e.bounds().intersects(p.bounds())) {
                p.moves.rememberDashHit(e.id);
                run.combat.hitEnemy(
                        e,
                        DASH_BLADE_DAMAGE_PER_STACK * p.build.stacks(Item.DASH_BLADE),
                        Combat.Source.DASH,
                        DASH_BLADE_KNOCKBACK,
                        p.x);
            }
        }
    }
}
