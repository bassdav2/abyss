package ch.zhaw.abyss.domain;

/**
 * Bewegung der spielenden Figur: Zeitgeber, Energie- und Schildregeneration, Blickrichtung, Sprünge
 * mit Koyotezeit und Sprungpuffer, Luftsprünge, Abtauchen durch Laufstege und Ausweichen.
 *
 * <p>Nicht zuständig für die Takte der Dauerwerkzeuge, der Drohne und des Blutrauschs; die zählen
 * ihre eigenen Klassen herunter. {@link GameRun} ruft je Schritt erst {@link #tick(double)}, dann
 * {@link #move(double, InputFrame)}. Der Motor hält nur {@code run} und liest die Figur bei jedem
 * Aufruf neu.
 *
 * <p>Muster: Pure Fabrication, Mitspieler {@link Player}, {@link MoveState}.
 */
final class PlayerMotor {
    /** Schildsperre in Sekunden, unter der das Bollwerk den Schild schon wieder lädt. */
    private static final int BASTION_REGEN_DELAY_SECONDS = 3;

    /** Schildladung je Sekunde mit Bollwerk. */
    private static final int BASTION_SHIELD_PER_SECOND = 40;

    /** Schildladung je Sekunde ohne Bollwerk. */
    private static final int SHIELD_PER_SECOND = 6;

    /**
     * Tempofaktor während der Überlastung; wertgleich mit dem Angriffstempo in {@link ComboAttack}.
     */
    private static final double OVERDRIVE_SPEED_FACTOR = 1.4;

    /** Tempofaktor unter Schock; wirkt neben {@link StatusSet#slowFactor()}. */
    private static final double SHOCK_SPEED_FACTOR = .55;

    /** Ausweichtempo in Welteinheiten je Sekunde vor dem Tempofaktor. */
    private static final int DASH_SPEED = 820;

    /** Lauftempofaktor am Boden, solange die Figur im Schlag gebunden ist. */
    private static final double COMMITTED_GROUND_SPEED_FACTOR = .3;

    /**
     * Abklingrate des Vorwärtsschubs je Sekunde; gleich dem Vorstossfaktor {@link
     * ComboAttack#LUNGE_SPEED_FACTOR}, damit ein Schub vom Tempo 11 · d die Strecke d zurücklegt.
     */
    private static final int LUNGE_DECAY_PER_SECOND = 11;

    /** Vorwärtsschub in Welteinheiten je Sekunde, unter dem der Rest auf 0 fällt. */
    private static final int MIN_LUNGE_SPEED = 4;

    /** Fallgeschwindigkeit in Welteinheiten je Sekunde, ab der eine Landung gemeldet wird. */
    private static final int LANDING_EVENT_MIN_FALL_SPEED = 380;

    /** Steigtempo in Welteinheiten je Sekunde, auf das ein losgelassener Sprung gekappt wird. */
    private static final int JUMP_CUT_SPEED = 400;

    /** Sperre gegen das Landen auf Stegen nach dem Abtauchen, in Sekunden. */
    private static final double DROP_THROUGH_SECONDS = .28;

    /** Versatz nach unten beim Abtauchen in Welteinheiten, damit die Füsse den Steg verlassen. */
    private static final int DROP_THROUGH_NUDGE = 2;

    /** Absprungtempo eines Luftsprungs als Anteil des Bodensprungs. */
    private static final double AIR_JUMP_FACTOR = .92;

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

    private final GameRun run;

    /**
     * Erzeugt den Motor; liest nichts aus {@code run}, weil {@link GameRun} ihn als
     * Feldinitialisierer vor der Figur baut.
     *
     * @param run Tauchgang, dessen Figur bewegt wird
     */
    PlayerMotor(GameRun run) {
        this.run = run;
    }

    /**
     * Lässt die Zeitgeber der Figur ablaufen und regeneriert Energie und Schild. Läuft in jeder
     * Phase des Tauchgangs. Mit Bollwerk lädt der Schild schon, sobald die Sperre unter {@value
     * #BASTION_REGEN_DELAY_SECONDS} Sekunden liegt, und schneller.
     *
     * @param dt Schrittweite in Sekunden
     */
    void tick(double dt) {
        var p = run.player;
        var s = p.stats;
        advanceTimers(p, dt);
        p.addEnergy(s.energyRegen() * dt);
        boolean bastion = p.stacks(Item.BASTION) > 0;
        if ((p.shieldRegenDelay <= 0
                        || bastion && p.shieldRegenDelay <= BASTION_REGEN_DELAY_SECONDS)
                && p.shield < s.maxShield())
            p.shield =
                    Math.min(
                            s.maxShield(),
                            p.shield
                                    + (bastion ? BASTION_SHIELD_PER_SECOND : SHIELD_PER_SECOND)
                                            * dt);
    }

    /**
     * Lässt die Zeitgeber der Figur bis 0 ablaufen und zählt die Zeit seit dem letzten Treffer
     * hoch.
     *
     * @param p Figur
     * @param dt Sekunden
     */
    private static void advanceTimers(Player p, double dt) {
        p.dashTime = Math.max(0, p.dashTime - dt);
        p.dashCooldown = Math.max(0, p.dashCooldown - dt);
        p.invulnerableTime = Math.max(0, p.invulnerableTime - dt);
        p.abilityCooldown = Math.max(0, p.abilityCooldown - dt);
        p.shieldTime = Math.max(0, p.shieldTime - dt);
        p.overdriveTime = Math.max(0, p.overdriveTime - dt);
        p.hurtTime = Math.max(0, p.hurtTime - dt);
        p.comboTimer = Math.max(0, p.comboTimer - dt);
        p.shieldRegenDelay = Math.max(0, p.shieldRegenDelay - dt);
        p.deathEyeTime = Math.max(0, p.deathEyeTime - dt);
        p.bastionTime = Math.max(0, p.bastionTime - dt);
        p.lastHitTime += dt;
    }

    /**
     * Setzt die Eingaben eines Schritts in Bewegung um: Drehen, Springen, Ausweichen,
     * Geschwindigkeit, Abklingen des Vorwärtsschubs, Integration mit Landung und zuletzt der
     * Klingenrumpf. Die Bindung im Schlag wird einmal am Anfang bestimmt, weil ein Ausweichen den
     * Schlag abbricht.
     *
     * @param dt Schrittweite in Sekunden
     * @param input Eingaben dieses Schritts
     */
    void move(double dt, InputFrame input) {
        var p = run.player;
        double speed = moveSpeed(p);
        int direction = (input.right() ? 1 : 0) - (input.left() ? 1 : 0);
        boolean committed = committed(p);
        turn(p, input, direction, committed);
        jump(dt, input);
        if (input.dash()
                && p.dashCooldown <= 0
                && !p.slamming
                && (p.grounded || !p.moves.airDashUsed())) startDash();
        applyVelocity(p, direction, speed, committed);
        decayLunge(p, dt);
        integrate(p, dt);
        if (p.dashTime > 0 && p.stacks(Item.DASH_BLADE) > 0) dashBlade(p);
    }

    /**
     * Grundtempo der Figur mit Überlastung, Verlangsamung und Schock, gelesen beim Aufruf.
     *
     * @param p Figur
     * @return Tempofaktor auf die Laufgeschwindigkeit
     */
    private static double moveSpeed(Player p) {
        return p.stats.moveSpeed()
                * (p.overdriveTime > 0 ? OVERDRIVE_SPEED_FACTOR : 1)
                * p.statuses.slowFactor()
                * (p.statuses.active(Status.SHOCK) ? SHOCK_SPEED_FACTOR : 1);
    }

    /**
     * Dreht die Figur zur Laufrichtung und danach zur Zielrichtung eines Angriffs, ausser sie
     * weicht aus oder ist im Schlag gebunden.
     *
     * @param p Figur
     * @param input Eingaben
     * @param direction Laufrichtung: 1 rechts, -1 links, 0 keine
     * @param committed vor dem Sprung und dem Ausweichen bestimmte Bindung im Schlag
     */
    private static void turn(Player p, InputFrame input, int direction, boolean committed) {
        if (direction != 0 && p.dashTime <= 0 && !committed) p.facing = direction;
        if (input.aimDirection() != 0
                && p.dashTime <= 0
                && !committed
                && (input.attack() || input.ability())) p.facing = input.aimDirection();
    }

    /**
     * Setzt die Geschwindigkeit: Ausweichtempo oder Lauftempo samt Vorwärtsschub, danach Strömung
     * und Sog, solange die Figur nicht ausweicht.
     *
     * @param p Figur
     * @param direction Laufrichtung: 1 rechts, -1 links, 0 keine
     * @param speed Tempofaktor aus {@link #moveSpeed(Player)}
     * @param committed vor dem Sprung und dem Ausweichen bestimmte Bindung im Schlag
     */
    private void applyVelocity(Player p, int direction, double speed, boolean committed) {
        if (p.dashTime > 0) {
            p.vx = p.facing * DASH_SPEED * speed;
            p.vy = 0;
        } else {
            double factor = committed && p.grounded ? COMMITTED_GROUND_SPEED_FACTOR : 1;
            p.vx = direction * GameRun.RUN * speed * factor + p.lungeVelocity;
        }
        if (p.dashTime <= 0) p.vx += run.machinery.push(p) + run.pullOn(p);
    }

    /**
     * Lässt den Vorwärtsschub exponentiell abklingen und setzt kleine Reste auf 0.
     *
     * @param p Figur
     * @param dt Sekunden
     */
    private static void decayLunge(Player p, double dt) {
        p.lungeVelocity *= Math.exp(-LUNGE_DECAY_PER_SECOND * dt);
        if (Math.abs(p.lungeVelocity) < MIN_LUNGE_SPEED) p.lungeVelocity = 0;
    }

    /**
     * Bewegt die Figur einen Schritt und meldet die Landung: Aufschlag des Stampfers oder ein
     * harter Aufprall.
     *
     * @param p Figur
     * @param dt Sekunden
     */
    private void integrate(Player p, double dt) {
        boolean wasGrounded = p.grounded;
        double fallSpeed = p.vy;
        p.move(run.layout(), dt);
        if (!wasGrounded && p.grounded) {
            if (p.slamming) run.arsenal.slamImpact();
            else if (fallSpeed > LANDING_EVENT_MIN_FALL_SPEED)
                run.emit(new GameEvent(GameEvent.Type.LAND, p.x, p.y, fallSpeed, ""));
        }
    }

    /**
     * Sagt, ob die Figur im Schlag gebunden ist: Sie holt aus oder trifft und darf sich nicht
     * drehen. Die Grenze {@code swingTime < windup + active} ist bewusst strenger als das
     * Trefferfenster.
     *
     * @param p Figur
     * @return {@code true}, solange Ausholen oder Trefferfenster des laufenden Schlags andauern
     */
    static boolean committed(Player p) {
        return p.swing != null && p.swingTime < p.swing.windup() + p.swing.active();
    }

    /**
     * Führt die Sprungregeln eines Schritts aus: Bodenkontakt und Puffer aktualisieren, einen
     * gepufferten Sprung auslösen und einen losgelassenen Sprung auf {@value #JUMP_CUT_SPEED}
     * Welteinheiten je Sekunde Steigtempo kappen.
     *
     * @param dt Schrittweite in Sekunden
     * @param input Eingaben dieses Schritts
     */
    private void jump(double dt, InputFrame input) {
        var p = run.player;
        p.moves.updateGroundContact(p.grounded, dt);
        p.moves.updateJumpBuffer(input.jump(), dt);
        if (p.moves.jumpBuffered() && p.dashTime <= 0 && !p.slamming) takeOff(p, input);
        if (!input.jumpHeld() && p.vy < -JUMP_CUT_SPEED && !p.slamming) p.vy = -JUMP_CUT_SPEED;
    }

    /**
     * Löst einen gepufferten Sprung aus: Abtauchen durch den Steg, Sprung vom Boden in der
     * Koyotezeit oder Luftsprung, in dieser Rangfolge.
     *
     * @param p Figur
     * @param input Eingaben
     */
    private void takeOff(Player p, InputFrame input) {
        if (input.down() && p.grounded && p.platform != null) {
            p.dropTime = DROP_THROUGH_SECONDS;
            p.grounded = false;
            p.y += DROP_THROUGH_NUDGE;
            p.moves.clearJumpBuffer();
        } else if (p.moves.withinCoyoteTime()) {
            p.vy = -GameRun.JUMP;
            p.moves.consumeGroundJump();
            p.grounded = false;
            run.emit(GameEvent.at(GameEvent.Type.JUMP, p.x, p.y));
        } else if (p.moves.airJumpLeft(p.stats.extraJumps())) {
            p.vy = -GameRun.JUMP * AIR_JUMP_FACTOR;
            p.moves.consumeAirJump();
            run.emit(GameEvent.at(GameEvent.Type.AIR_JUMP, p.x, p.y));
        }
    }

    /**
     * Beginnt ein Ausweichen: Dauer, Abklingzeit, Mindest-Unverwundbarkeit, Abbruch des Schlags,
     * Nachbrenner und Nachbilder des Phasenkerns (nur im laufenden Kampf), dann das Ereignis.
     */
    private void startDash() {
        var p = run.player;
        p.dashTime = DASH_SECONDS;
        p.dashCooldown =
                DASH_COOLDOWN_SECONDS
                        * p.stats.cooldown()
                        * (p.stacks(Item.PHASE_STORM) > 0 ? PHASE_STORM_COOLDOWN_FACTOR : 1);
        p.invulnerableTime = Math.max(DASH_INVULNERABLE_SECONDS, p.invulnerableTime);
        if (!p.grounded) p.moves.useAirDash();
        p.swing = null;
        p.moves.clearDashHits();
        if (p.stacks(Item.AFTERBURNER) > 0) p.afterburner = true;
        if (p.stacks(Item.PHASE_CORE) > 0 && run.phase() == GameRun.Phase.RUNNING)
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
        boolean storm = p.stacks(Item.PHASE_STORM) > 0;
        // Phasensturm: eine Spur aus Nachbildern entlang der Ausweichstrecke.
        for (int i = 0; i < (storm ? STORM_AFTERIMAGE_COUNT : AFTERIMAGE_COUNT); i++) {
            var image =
                    run.shoot(
                            Projectile.Kind.AFTERIMAGE,
                            true,
                            p.x + p.facing * i * AFTERIMAGE_SPACING,
                            p.centerY(),
                            0,
                            0,
                            storm ? STORM_AFTERIMAGE_DAMAGE : AFTERIMAGE_DAMAGE,
                            AFTERIMAGE_RADIUS,
                            AFTERIMAGE_LIFE_SECONDS + i * AFTERIMAGE_LIFE_STEP_SECONDS);
            image.explosionRadius = AFTERIMAGE_BLAST_RADIUS * (storm ? p.stats.area() : 1);
        }
    }

    /**
     * Trifft mit dem Klingenrumpf jeden lebenden Gegner, den die Figur während des Ausweichens
     * berührt, einmal je Ausweichen. Läuft über alle Gegner statt über das Raster und merkt sich
     * den Gegner vor dem Treffer; nur im laufenden Kampf.
     *
     * @param p Figur
     */
    private void dashBlade(Player p) {
        if (run.phase() != GameRun.Phase.RUNNING) return;
        for (int i = 0; i < run.enemies.size(); i++) {
            var e = run.enemies.get(i);
            if (e.alive() && !p.moves.hitByDash(e.id) && e.bounds().intersects(p.bounds())) {
                p.moves.rememberDashHit(e.id);
                run.combat.hitEnemy(
                        e,
                        DASH_BLADE_DAMAGE_PER_STACK * p.stacks(Item.DASH_BLADE),
                        Combat.Source.DASH,
                        DASH_BLADE_KNOCKBACK,
                        p.x);
            }
        }
    }
}
