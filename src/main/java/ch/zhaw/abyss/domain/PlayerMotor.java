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
 * <p>Muster: Pure Fabrication, Mitspieler {@link Player}, {@link MoveState}, {@link PlayerDash}.
 */
final class PlayerMotor {
    /** Sprunggeschwindigkeit der spielenden Figur in Welteinheiten je Sekunde. */
    static final double JUMP = 880;

    /** Lauftempo der spielenden Figur ohne Upgrades in Welteinheiten je Sekunde. */
    static final double RUN = 320;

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

    /** Tauchgang, dessen Figur bewegt wird; die Figur wird bei jedem Aufruf neu gelesen. */
    private final GameRun run;

    /** Beginn des Ausweichens, Nachbilder und Klingenrumpf. */
    private final PlayerDash dash;

    /**
     * Erzeugt den Motor; liest nichts aus {@code run}, weil {@link GameRun} ihn als
     * Feldinitialisierer vor der Figur baut.
     *
     * @param run Tauchgang, dessen Figur bewegt wird
     */
    PlayerMotor(GameRun run) {
        this.run = run;
        this.dash = new PlayerDash(run);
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
        var s = p.build.stats;
        advanceTimers(p, dt);
        p.supplies.addEnergy(s.energyRegen() * dt);
        boolean bastion = p.build.stacks(Item.BASTION) > 0;
        if ((p.protection.shieldRegenDelay <= 0
                        || bastion && p.protection.shieldRegenDelay <= BASTION_REGEN_DELAY_SECONDS)
                && p.protection.shield < s.maxShield())
            p.protection.shield =
                    Math.min(
                            s.maxShield(),
                            p.protection.shield
                                    + (bastion ? BASTION_SHIELD_PER_SECOND : SHIELD_PER_SECOND)
                                            * dt);
    }

    /**
     * Lässt die Zeitgeber der Figur bis 0 ablaufen.
     *
     * @param p Figur
     * @param dt Sekunden
     */
    private static void advanceTimers(Player p, double dt) {
        p.moves.dashTime = Math.max(0, p.moves.dashTime - dt);
        p.moves.dashCooldown = Math.max(0, p.moves.dashCooldown - dt);
        p.protection.invulnerableTime = Math.max(0, p.protection.invulnerableTime - dt);
        p.abilities.abilityCooldown = Math.max(0, p.abilities.abilityCooldown - dt);
        p.abilities.shieldTime = Math.max(0, p.abilities.shieldTime - dt);
        p.abilities.overdriveTime = Math.max(0, p.abilities.overdriveTime - dt);
        p.hurtTime = Math.max(0, p.hurtTime - dt);
        p.melee.comboTimer = Math.max(0, p.melee.comboTimer - dt);
        p.protection.shieldRegenDelay = Math.max(0, p.protection.shieldRegenDelay - dt);
        p.abilities.deathEyeTime = Math.max(0, p.abilities.deathEyeTime - dt);
        p.abilities.bastionTime = Math.max(0, p.abilities.bastionTime - dt);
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
                && p.moves.dashCooldown <= 0
                && !p.moves.slamming
                && (p.grounded || !p.moves.airDashUsed())) dash.startDash();
        applyVelocity(p, direction, speed, committed);
        decayLunge(p, dt);
        integrate(p, dt);
        if (p.moves.dashTime > 0 && p.build.stacks(Item.DASH_BLADE) > 0) dash.dashBlade(p);
    }

    /**
     * Grundtempo der Figur mit Überlastung, Verlangsamung und Schock, gelesen beim Aufruf.
     *
     * @param p Figur
     * @return Tempofaktor auf die Laufgeschwindigkeit
     */
    private static double moveSpeed(Player p) {
        return p.build.stats.moveSpeed()
                * (p.abilities.overdriveTime > 0 ? OVERDRIVE_SPEED_FACTOR : 1)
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
        if (direction != 0 && p.moves.dashTime <= 0 && !committed) p.facing = direction;
        if (input.aimDirection() != 0
                && p.moves.dashTime <= 0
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
        if (p.moves.dashTime > 0) {
            p.vx = p.facing * DASH_SPEED * speed;
            p.vy = 0;
        } else {
            double factor = committed && p.grounded ? COMMITTED_GROUND_SPEED_FACTOR : 1;
            p.vx = direction * RUN * speed * factor + p.moves.lungeVelocity;
        }
        if (p.moves.dashTime <= 0) p.vx += run.machinery.push(p) + run.roomEffects.pullOn(p);
    }

    /**
     * Lässt den Vorwärtsschub exponentiell abklingen und setzt kleine Reste auf 0.
     *
     * @param p Figur
     * @param dt Sekunden
     */
    private static void decayLunge(Player p, double dt) {
        p.moves.lungeVelocity *= Math.exp(-LUNGE_DECAY_PER_SECOND * dt);
        if (Math.abs(p.moves.lungeVelocity) < MIN_LUNGE_SPEED) p.moves.lungeVelocity = 0;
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
        p.move(run.view().layout(), dt);
        if (!wasGrounded && p.grounded) {
            if (p.moves.slamming) run.arsenal.slamImpact();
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
        return p.melee.swing != null
                && p.melee.swingTime < p.melee.swing.windup() + p.melee.swing.active();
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
        if (p.moves.jumpBuffered() && p.moves.dashTime <= 0 && !p.moves.slamming) takeOff(p, input);
        if (!input.jumpHeld() && p.vy < -JUMP_CUT_SPEED && !p.moves.slamming)
            p.vy = -JUMP_CUT_SPEED;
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
            p.vy = -JUMP;
            p.moves.consumeGroundJump();
            p.grounded = false;
            run.emit(GameEvent.at(GameEvent.Type.JUMP, p.x, p.y));
        } else if (p.moves.airJumpLeft(p.build.stats.extraJumps())) {
            p.vy = -JUMP * AIR_JUMP_FACTOR;
            p.moves.consumeAirJump();
            run.emit(GameEvent.at(GameEvent.Type.AIR_JUMP, p.x, p.y));
        }
    }
}
