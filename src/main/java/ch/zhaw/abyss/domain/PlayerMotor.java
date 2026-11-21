package ch.zhaw.abyss.domain;

/**
 * Bewegung der spielenden Figur: Zeitgeber, Energie- und Schildregeneration, Blickrichtung, Sprünge
 * mit Koyotezeit und Sprungpuffer, Luftsprünge, Abtauchen durch Laufstege und Ausweichen.
 */
final class PlayerMotor {
    private final GameRun run;

    PlayerMotor(GameRun run) {
        this.run = run;
    }

    /**
     * Lässt Zeitgeber ablaufen und regeneriert Energie und Schild.
     *
     * @param dt Sekunden
     */
    void tick(double dt) {
        var p = run.player;
        var s = p.stats;
        advanceTimers(p, dt);
        p.addEnergy(s.energyRegen() * dt);
        boolean bastion = p.stacks(Item.BASTION) > 0;
        if ((p.shieldRegenDelay <= 0 || bastion && p.shieldRegenDelay <= 3)
                && p.shield < s.maxShield())
            p.shield = Math.min(s.maxShield(), p.shield + (bastion ? 40 : 6) * dt);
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
     * Setzt Eingaben in Bewegung um und integriert die Figur.
     *
     * @param dt Sekunden
     * @param input Eingaben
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
                * (p.overdriveTime > 0 ? 1.4 : 1)
                * p.statuses.slowFactor()
                * (p.statuses.active(Status.SHOCK) ? .55 : 1);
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
            p.vx = p.facing * 820 * speed;
            p.vy = 0;
        } else {
            double factor = committed && p.grounded ? .3 : 1;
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
        p.lungeVelocity *= Math.exp(-11 * dt);
        if (Math.abs(p.lungeVelocity) < 4) p.lungeVelocity = 0;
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
            else if (fallSpeed > 380)
                run.emit(new GameEvent(GameEvent.Type.LAND, p.x, p.y, fallSpeed, ""));
        }
    }

    /**
     * @return {@code true}, solange die Figur ausholt oder trifft und sich nicht drehen darf
     */
    static boolean committed(Player p) {
        return p.swing != null && p.swingTime < p.swing.windup() + p.swing.active();
    }

    private void jump(double dt, InputFrame input) {
        var p = run.player;
        p.moves.updateGroundContact(p.grounded, dt);
        p.moves.updateJumpBuffer(input.jump(), dt);
        if (p.moves.jumpBuffered() && p.dashTime <= 0 && !p.slamming) takeOff(p, input);
        if (!input.jumpHeld() && p.vy < -400 && !p.slamming) p.vy = -400;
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
            p.dropTime = .28;
            p.grounded = false;
            p.y += 2;
            p.moves.clearJumpBuffer();
        } else if (p.moves.withinCoyoteTime()) {
            p.vy = -GameRun.JUMP;
            p.moves.consumeGroundJump();
            p.grounded = false;
            run.emit(GameEvent.at(GameEvent.Type.JUMP, p.x, p.y));
        } else if (p.moves.airJumpLeft(p.stats.extraJumps())) {
            p.vy = -GameRun.JUMP * .92;
            p.moves.consumeAirJump();
            run.emit(GameEvent.at(GameEvent.Type.AIR_JUMP, p.x, p.y));
        }
    }

    private void startDash() {
        var p = run.player;
        p.dashTime = .18;
        p.dashCooldown = .9 * p.stats.cooldown() * (p.stacks(Item.PHASE_STORM) > 0 ? .5 : 1);
        p.invulnerableTime = Math.max(.26, p.invulnerableTime);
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
        for (int i = 0; i < (storm ? 4 : 1); i++) {
            var image =
                    run.shoot(
                            Projectile.Kind.AFTERIMAGE,
                            true,
                            p.x + p.facing * i * 40,
                            p.centerY(),
                            0,
                            0,
                            storm ? 60 : 34,
                            30,
                            .55 + i * .08);
            image.explosionRadius = 150 * (storm ? p.stats.area() : 1);
        }
    }

    private void dashBlade(Player p) {
        if (run.phase() != GameRun.Phase.RUNNING) return;
        for (int i = 0; i < run.enemies.size(); i++) {
            var e = run.enemies.get(i);
            if (e.alive() && !p.moves.hitByDash(e.id) && e.bounds().intersects(p.bounds())) {
                p.moves.rememberDashHit(e.id);
                run.combat.hitEnemy(
                        e, 18 * p.stacks(Item.DASH_BLADE), Combat.Source.DASH, 120, p.x);
            }
        }
    }
}
