package ch.zhaw.abyss.domain;

import ch.zhaw.abyss.domain.Enemy.State;

/**
 * Katalog der zustandslosen Verhaltensstrategien regulärer Gegner. Bosse haben wegen ihrer Muster
 * eigene Klassen.
 */
final class Behaviors {
    static final EnemyBehavior SCUTTLER = EnemyBehaviors.SCUTTLER;
    static final EnemyBehavior DRONE = EnemyBehaviors.DRONE;
    static final EnemyBehavior SENTINEL = EnemyBehaviors.SENTINEL;
    static final EnemyBehavior BOMBER = EnemyBehaviors.BOMBER;
    static final EnemyBehavior WELDER = EnemyBehaviors.WELDER;
    static final EnemyBehavior TURRET = EnemyBehaviors.TURRET;
    static final EnemyBehavior MINELAYER = EnemyBehaviors.MINELAYER;
    static final EnemyBehavior JELLY = EnemyBehaviors.JELLY;
    static final EnemyBehavior EEL = EnemyBehaviors.EEL;
    static final EnemyBehavior SHIELDBEARER = EnemyBehaviors.SHIELDBEARER;
    static final EnemyBehavior ENFORCER = EnemyBehaviors.ENFORCER;
    static final EnemyBehavior SEEKER = EnemyBehaviors.SEEKER;
    static final EnemyBehavior SMUGGLER = EnemyBehaviors.SMUGGLER;
    static final EnemyBehavior MITE = EnemyBehaviors.MITE;
    static final EnemyBehavior GLOWFISH = EnemyBehaviors.GLOWFISH;
    static final EnemyBehavior NANODRONE = EnemyBehaviors.NANODRONE;
    static final EnemyBehavior SPITTER = EnemyBehaviors.SPITTER;
    static final EnemyBehavior FUSE = EnemyBehaviors.FUSE;
    static final EnemyBehavior PRISM = EnemyBehaviors.PRISM;
    static final EnemyBehavior LANCER = EnemyBehaviors.LANCER;
    static final EnemyBehavior CRAB = EnemyBehaviors.CRAB;
    static final EnemyBehavior HIVE = EnemyBehaviors.HIVE;
    static final EnemyBehavior EGG = EnemyBehaviors.EGG;
    static final EnemyBehavior WARDEN = EnemyBehaviors.WARDEN;
    static final EnemyBehavior REACTOR = EnemyBehaviors.REACTOR;
    static final EnemyBehavior BROOD = EnemyBehaviors.BROOD;
    static final EnemyBehavior CAPTAIN = EnemyBehaviors.CAPTAIN;
    static final EnemyBehavior EMPRESS = EnemyBehaviors.EMPRESS;

    private Behaviors() {}

    /** Vierbeiniger Schrottläufer: Ansturm aus kurzer Distanz, springt Stegen hinterher. */
    static final class Scuttler extends Brain {
        @Override
        void approach(Enemy e, GameRun run, double dt) {
            Brain.close(e, run, 190);
            if (e.grounded
                    && dy(e, run) < -90
                    && Math.abs(dx(e, run)) < 280
                    && run.rng.nextDouble() < dt * 1.6) e.vy = -830;
        }

        @Override
        boolean ready(Enemy e, GameRun run) {
            return Math.abs(dx(e, run)) < 240 && Math.abs(dy(e, run)) < 80 && e.grounded;
        }

        @Override
        double windupTime(Enemy e) {
            return .6;
        }

        @Override
        Telegraph telegraph(Enemy e, GameRun run) {
            return new Telegraph(Telegraph.Shape.FLOOR, e.x, e.y, e.x + e.facing * 270, e.y);
        }

        @Override
        double strikeTime(Enemy e) {
            return .32;
        }

        @Override
        void strike(Enemy e, GameRun run, double dt) {
            e.vx = e.facing * 680 * (e.affix == Affix.SWIFT ? 1.2 : 1);
            melee(e, run, 72, 60, 10);
        }
    }

    /** Schwebende Wachdrohne: hält Abstand und feuert gezielte Energiegeschosse. */
    static final class Drone extends Brain {
        @Override
        void approach(Enemy e, GameRun run, double dt) {
            face(e, run);
            double base =
                    run.player.y < GameRun.FLOOR - 60 ? run.player.y - 110 : GameRun.FLOOR - 112;
            double y = base + Math.sin(run.elapsed() * 2.4 + e.id) * 14;
            double d = Math.abs(dx(e, run));
            double targetX =
                    d > 470 ? run.player.x - e.facing * 400 : d < 250 ? e.x - e.facing * 200 : e.x;
            flyTo(e, targetX, y, speed(e));
        }

        @Override
        boolean ready(Enemy e, GameRun run) {
            return Math.abs(dx(e, run)) < 600;
        }

        @Override
        double windupTime(Enemy e) {
            return .7;
        }

        @Override
        Telegraph telegraph(Enemy e, GameRun run) {
            return new Telegraph(
                    Telegraph.Shape.AIM, e.x, e.y - e.height * .55, e.targetX, e.targetY);
        }

        @Override
        void strikeStart(Enemy e, GameRun run) {
            shootAt(e, run, 0, 560, 9, e.targetX, e.targetY);
        }

        @Override
        double recoverTime(Enemy e) {
            return .45;
        }

        @Override
        double cooldown(Enemy e) {
            return 1.6;
        }
    }

    /** Schwer gepanzerter Schottwächter mit weitem Überkopfschlag. */
    static final class Sentinel extends Brain {
        @Override
        void approach(Enemy e, GameRun run, double dt) {
            Brain.close(e, run, 125);
        }

        @Override
        boolean ready(Enemy e, GameRun run) {
            return Math.abs(dx(e, run)) < 155 && Math.abs(dy(e, run)) < 70;
        }

        @Override
        double windupTime(Enemy e) {
            return .8;
        }

        @Override
        Telegraph telegraph(Enemy e, GameRun run) {
            return new Telegraph(Telegraph.Shape.FLOOR, e.x, e.y, e.x + e.facing * 190, e.y);
        }

        @Override
        double strikeTime(Enemy e) {
            return .18;
        }

        @Override
        void strike(Enemy e, GameRun run, double dt) {
            melee(e, run, 185, 130, 14);
        }

        @Override
        double recoverTime(Enemy e) {
            return .9;
        }
    }

    /** Rollende Kugelbombe, die sich neben der Figur selbst sprengt. */
    static final class Bomber extends Brain {
        @Override
        void approach(Enemy e, GameRun run, double dt) {
            Brain.close(e, run, 40);
            e.animationTime += dt * 2;
        }

        @Override
        boolean ready(Enemy e, GameRun run) {
            return Math.abs(dx(e, run)) < 100 && Math.abs(dy(e, run)) < 80;
        }

        @Override
        double windupTime(Enemy e) {
            return .6;
        }

        @Override
        Telegraph telegraph(Enemy e, GameRun run) {
            return new Telegraph(Telegraph.Shape.CIRCLE, e.x, e.centerY(), 140, 0);
        }

        @Override
        double strikeTime(Enemy e) {
            return .05;
        }

        @Override
        void strikeStart(Enemy e, GameRun run) {
            run.combat.explode(e.x, e.centerY(), 140, 22 * run.enemyDamage(), true, false, null);
            e.health = 0;
        }
    }

    /** Schweissroboter mit kurzem Flammenstrahl, der entzündet. */
    static final class Welder extends Brain {
        @Override
        void approach(Enemy e, GameRun run, double dt) {
            Brain.close(e, run, 150);
        }

        @Override
        boolean ready(Enemy e, GameRun run) {
            return Math.abs(dx(e, run)) < 180 && Math.abs(dy(e, run)) < 70;
        }

        @Override
        double windupTime(Enemy e) {
            return .6;
        }

        @Override
        Telegraph telegraph(Enemy e, GameRun run) {
            return new Telegraph(Telegraph.Shape.FLOOR, e.x, e.y, e.x + e.facing * 215, e.y);
        }

        @Override
        double strikeTime(Enemy e) {
            return 1.0;
        }

        @Override
        void strikeStart(Enemy e, GameRun run) {
            run.emit(GameEvent.at(GameEvent.Type.FLAME, e.x + e.facing * 60, e.y - 50));
        }

        @Override
        void strike(Enemy e, GameRun run, double dt) {
            double left = e.facing > 0 ? e.x + 20 : e.x - 215;
            var flame = new Bounds(left, e.y - 80, 195, 60);
            if (flame.intersects(run.player.bounds())) {
                if (run.combat.hurtPlayer(6 * run.enemyDamage(), e.x, e, false))
                    run.player.statuses.ignite(2.5, 4 * run.enemyDamage());
            }
        }

        @Override
        double recoverTime(Enemy e) {
            return .9;
        }

        @Override
        double cooldown(Enemy e) {
            return 1.3;
        }
    }

    /** Deckenmontierter Geschützturm, feuert Dreiersalven. */
    static final class Turret extends Brain {
        @Override
        void idle(Enemy e, GameRun run, double dt) {
            e.vx = 0;
            e.vy = 0;
        }

        @Override
        void approach(Enemy e, GameRun run, double dt) {
            idle(e, run, dt);
            face(e, run);
        }

        @Override
        boolean ready(Enemy e, GameRun run) {
            return Math.abs(dx(e, run)) < 720;
        }

        @Override
        double windupTime(Enemy e) {
            return .8;
        }

        @Override
        Telegraph telegraph(Enemy e, GameRun run) {
            return new Telegraph(
                    Telegraph.Shape.AIM, e.x, e.y - e.height * .55, e.targetX, e.targetY);
        }

        @Override
        double strikeTime(Enemy e) {
            return .5;
        }

        @Override
        void strike(Enemy e, GameRun run, double dt) {
            idle(e, run, dt);
            if (e.burst < 3 && e.stateTime <= .5 - e.burst * .15) {
                face(e, run);
                shootAt(e, run, 0, 600, 8, run.player.x, run.player.centerY());
                e.burst++;
            }
        }

        @Override
        double recoverTime(Enemy e) {
            return .3;
        }

        @Override
        double cooldown(Enemy e) {
            return 1.9;
        }
    }

    /** Langsamer Minenleger, der scharfe Minen in die Laufwege wirft. */
    static final class MineLayer extends Brain {
        @Override
        void approach(Enemy e, GameRun run, double dt) {
            keepDistance(e, run, 260, 440);
        }

        @Override
        boolean ready(Enemy e, GameRun run) {
            return Math.abs(dx(e, run)) < 640 && e.grounded;
        }

        @Override
        double windupTime(Enemy e) {
            return .9;
        }

        @Override
        Telegraph telegraph(Enemy e, GameRun run) {
            double surface = run.layout().surfaceBelow(e.targetX, run.player.y - 5);
            return new Telegraph(Telegraph.Shape.CIRCLE, e.targetX, surface - 12, 80, 0);
        }

        @Override
        void strikeStart(Enemy e, GameRun run) {
            double time = .9;
            var mine =
                    run.shoot(
                            Projectile.Kind.MINE,
                            false,
                            e.x,
                            e.y - e.height,
                            (e.targetX - e.x) / time,
                            -680,
                            16 * run.enemyDamage(),
                            14,
                            8);
            mine.gravity = 1500;
            mine.armTime = .7;
            mine.explosionRadius = 110;
            run.emit(GameEvent.at(GameEvent.Type.SHOT, e.x, e.y - e.height));
        }

        @Override
        double recoverTime(Enemy e) {
            return .7;
        }

        @Override
        double cooldown(Enemy e) {
            return 2.2;
        }
    }

    /** Leuchtqualle: treibt heran und entlädt einen Stromstoss. */
    static final class Jelly extends Brain {
        @Override
        void approach(Enemy e, GameRun run, double dt) {
            face(e, run);
            double bob = Math.sin(run.elapsed() * 1.7 + e.id) * 20;
            flyTo(e, run.player.x, run.player.y - 40 + bob, speed(e));
        }

        @Override
        boolean ready(Enemy e, GameRun run) {
            return Math.hypot(dx(e, run), run.player.centerY() - e.centerY()) < 175;
        }

        @Override
        double windupTime(Enemy e) {
            return .8;
        }

        @Override
        Telegraph telegraph(Enemy e, GameRun run) {
            return new Telegraph(Telegraph.Shape.CIRCLE, e.x, e.centerY(), 165, 0);
        }

        @Override
        void strikeStart(Enemy e, GameRun run) {
            run.emit(new GameEvent(GameEvent.Type.SHOCK, e.x, e.centerY(), 165, ""));
            if (Math.hypot(dx(e, run), run.player.centerY() - e.centerY()) < 165
                    && run.combat.hurtPlayer(12 * run.enemyDamage(), e.x, e, false))
                run.player.statuses.apply(Status.SHOCK, 1.0);
        }

        @Override
        double strikeTime(Enemy e) {
            return .25;
        }

        @Override
        double recoverTime(Enemy e) {
            return 1.0;
        }

        @Override
        double cooldown(Enemy e) {
            return 1.4;
        }
    }

    /**
     * Sicherheitsautomat des Kommandodecks: hält mittleren Abstand und stösst dann mit dem
     * Schockstab weit nach vorn. Ein Treffer verlangsamt durch Schock.
     */
    static final class Enforcer extends Brain {
        @Override
        void approach(Enemy e, GameRun run, double dt) {
            Brain.close(e, run, 300);
            if (e.grounded
                    && dy(e, run) < -90
                    && Math.abs(dx(e, run)) < 320
                    && run.rng.nextDouble() < dt * 1.2) e.vy = -860;
        }

        @Override
        boolean ready(Enemy e, GameRun run) {
            return Math.abs(dx(e, run)) < 400 && Math.abs(dy(e, run)) < 90 && e.grounded;
        }

        @Override
        double windupTime(Enemy e) {
            return .65;
        }

        @Override
        Telegraph telegraph(Enemy e, GameRun run) {
            return new Telegraph(Telegraph.Shape.FLOOR, e.x, e.y, e.x + e.facing * 420, e.y);
        }

        @Override
        double strikeTime(Enemy e) {
            return .34;
        }

        @Override
        void strike(Enemy e, GameRun run, double dt) {
            e.vx = e.facing * 1100 * (e.affix == Affix.SWIFT ? 1.15 : 1);
            if (melee(e, run, 95, 115, 14)) run.player.statuses.apply(Status.SHOCK, .8);
        }

        @Override
        double recoverTime(Enemy e) {
            return .9;
        }

        @Override
        double cooldown(Enemy e) {
            return 1.5;
        }
    }

    /**
     * Suchlichtsonde: schwebt hoch unter der Decke, erfasst die Figur mit ihrem Scheinwerfer und
     * feuert eine schnelle Dreiersalve entlang der Ziellinie.
     */
    static final class Seeker extends Brain {
        @Override
        void approach(Enemy e, GameRun run, double dt) {
            face(e, run);
            double y = GameRun.FLOOR - 215 + Math.sin(run.elapsed() * 1.7 + e.id) * 18;
            double d = Math.abs(dx(e, run));
            double targetX =
                    d > 520 ? run.player.x - e.facing * 420 : d < 260 ? e.x - e.facing * 220 : e.x;
            flyTo(e, targetX, y, speed(e));
        }

        @Override
        boolean ready(Enemy e, GameRun run) {
            return Math.abs(dx(e, run)) < 650;
        }

        @Override
        double windupTime(Enemy e) {
            return .9;
        }

        @Override
        Telegraph telegraph(Enemy e, GameRun run) {
            return new Telegraph(
                    Telegraph.Shape.AIM, e.x, e.y - e.height * .55, e.targetX, e.targetY);
        }

        @Override
        double strikeTime(Enemy e) {
            return .42;
        }

        @Override
        void strike(Enemy e, GameRun run, double dt) {
            int due = e.stateTime > .3 ? 1 : e.stateTime > .16 ? 2 : 3;
            while (e.burst < due) {
                shootAt(e, run, (e.burst - 1) * .05, 900, 7, e.targetX, e.targetY);
                e.burst++;
            }
        }

        @Override
        double recoverTime(Enemy e) {
            return .6;
        }

        @Override
        double cooldown(Enemy e) {
            return 2.0;
        }
    }

    /**
     * Schmugglerdrohne mit Beute: greift nie an, hält Abstand und entkommt nach {@value
     * #ESCAPE_TIME} Sekunden durch einen Lüftungsschacht.
     */
    static final class Smuggler extends Brain {
        static final double ESCAPE_TIME = 15;

        @Override
        void approach(Enemy e, GameRun run, double dt) {
            double away = e.x >= run.player.x ? 1 : -1;
            double min = RoomLayout.WALL + 80, max = run.layout().width() - RoomLayout.WALL - 80;
            if (e.x < min + 60) away = 1;
            if (e.x > max - 60) away = -1;
            double targetX =
                    Math.abs(e.x - run.player.x) < 460
                            ? e.x + away * 220
                            : e.x + Math.sin(e.animationTime * 1.3) * 120;
            double y = GameRun.FLOOR - 190 + Math.sin(e.animationTime * 3.1 + e.id) * 40;
            flyTo(e, GameRun.clamp(targetX, min, max), y, speed(e));
            e.facing = e.vx >= 0 ? 1 : -1;
            if (e.animationTime > ESCAPE_TIME && !e.escaped) {
                e.escaped = true;
                run.emit(new GameEvent(GameEvent.Type.MACHINE, e.x, e.y, 0, "ESCAPE"));
            }
        }

        @Override
        boolean ready(Enemy e, GameRun run) {
            return false;
        }

        @Override
        double windupTime(Enemy e) {
            return 1;
        }
    }

    /** Tiefseeaal: lauert unter den Bodengittern und schnellt heraus. */
    static final class Eel extends Brain {
        @Override
        void spawned(Enemy e, GameRun run) {
            e.state = State.HIDDEN;
            e.stateTime = 1.0;
        }

        @Override
        void approach(Enemy e, GameRun run, double dt) {
            e.state = State.HIDDEN;
            e.stateTime = 1.2;
        }

        @Override
        boolean ready(Enemy e, GameRun run) {
            return false;
        }

        @Override
        void hidden(Enemy e, GameRun run, double dt) {
            e.stateTime -= dt;
            e.y = GameRun.FLOOR;
            e.vx = 0;
            double d = dx(e, run);
            e.x += Math.signum(d) * Math.min(Math.abs(d), 260 * dt);
            if (e.stateTime <= 0 && (Math.abs(d) < 90 || e.stateTime < -2.5)) beginWindup(e, run);
        }

        @Override
        double windupTime(Enemy e) {
            return .7;
        }

        @Override
        Telegraph telegraph(Enemy e, GameRun run) {
            return new Telegraph(Telegraph.Shape.FLOOR, e.x - 70, GameRun.FLOOR, e.x + 70, 0);
        }

        @Override
        double strikeTime(Enemy e) {
            return 2;
        }

        @Override
        void strikeStart(Enemy e, GameRun run) {
            e.vy = -990;
            e.grounded = false;
            run.emit(GameEvent.at(GameEvent.Type.SPAWN, e.x, GameRun.FLOOR));
        }

        @Override
        void strike(Enemy e, GameRun run, double dt) {
            e.vx = e.facing * 210;
            contact(e, run, 12);
            if (e.grounded && e.stateTime < 1.8) e.stateTime = 0;
        }

        @Override
        double recoverTime(Enemy e) {
            return 1.3;
        }
    }

    /** Schildträger: blockt frontal und rammt; nur von hinten oder nach dem Stoss verwundbar. */
    static final class ShieldBearer extends Brain {
        @Override
        void approach(Enemy e, GameRun run, double dt) {
            Brain.close(e, run, 140);
        }

        @Override
        boolean ready(Enemy e, GameRun run) {
            return Math.abs(dx(e, run)) < 180 && Math.abs(dy(e, run)) < 70;
        }

        @Override
        double windupTime(Enemy e) {
            return .9;
        }

        @Override
        Telegraph telegraph(Enemy e, GameRun run) {
            return new Telegraph(Telegraph.Shape.FLOOR, e.x, e.y, e.x + e.facing * 240, e.y);
        }

        @Override
        double strikeTime(Enemy e) {
            return .3;
        }

        @Override
        void strike(Enemy e, GameRun run, double dt) {
            e.vx = e.facing * 520;
            if (melee(e, run, 95, 115, 13)) run.player.vx += e.facing * 300;
        }

        @Override
        double recoverTime(Enemy e) {
            return 1.1;
        }

        @Override
        double cooldown(Enemy e) {
            return 1.0;
        }
    }

    // --- Schwarmgegner: einfache, günstige Verhaltensweisen für Horden --------------------------

    /**
     * Rostmilbe: rennt geradewegs auf die Figur zu, hüpft Stegen nach und beisst mit einem kurzen
     * Satz. Die Augen leuchten beim Ansetzen rot auf.
     */
    static final class Mite extends Brain {
        @Override
        void approach(Enemy e, GameRun run, double dt) {
            Brain.close(e, run, 26);
            if (e.grounded
                    && dy(e, run) < -80
                    && Math.abs(dx(e, run)) < 240
                    && run.rng.nextDouble() < dt * 2.2) e.vy = -760;
        }

        @Override
        boolean ready(Enemy e, GameRun run) {
            return Math.abs(dx(e, run)) < 75 && Math.abs(dy(e, run)) < 70 && e.grounded;
        }

        @Override
        double windupTime(Enemy e) {
            return .34;
        }

        @Override
        double strikeTime(Enemy e) {
            return .22;
        }

        @Override
        void strikeStart(Enemy e, GameRun run) {
            if (e.grounded) e.vy = -240;
        }

        @Override
        void strike(Enemy e, GameRun run, double dt) {
            e.vx = e.facing * speed(e) * 2.1;
            contact(e, run, 7);
        }

        @Override
        double recoverTime(Enemy e) {
            return .45;
        }

        @Override
        double cooldown(Enemy e) {
            return .55 + (e.id % 4) * .08;
        }
    }

    /** Glimmfisch: schwimmt in Wellenlinien heran und schiesst dann blitzartig auf die Figur. */
    static final class Glowfish extends Brain {
        @Override
        void approach(Enemy e, GameRun run, double dt) {
            double wobble = Math.sin(e.animationTime * 5 + e.id) * 55;
            flyTo(
                    e,
                    run.player.x - Math.signum(dx(e, run)) * 40,
                    run.player.centerY() + wobble,
                    speed(e));
            e.facing = e.vx >= 0 ? 1 : -1;
        }

        @Override
        boolean ready(Enemy e, GameRun run) {
            return Math.hypot(dx(e, run), run.player.centerY() - e.centerY()) < 110;
        }

        @Override
        double windupTime(Enemy e) {
            return .3;
        }

        @Override
        double strikeTime(Enemy e) {
            return .3;
        }

        @Override
        void strikeStart(Enemy e, GameRun run) {
            double angle = Math.atan2(e.targetY - e.centerY(), e.targetX - e.x);
            e.vx = Math.cos(angle) * speed(e) * 2.5;
            e.vy = Math.sin(angle) * speed(e) * 2.5;
        }

        @Override
        void strike(Enemy e, GameRun run, double dt) {
            contact(e, run, 6);
        }

        @Override
        double recoverTime(Enemy e) {
            return .5;
        }

        @Override
        double cooldown(Enemy e) {
            return .5 + (e.id % 3) * .1;
        }
    }

    /**
     * Nanodrohne: kreist im Pulk über der Figur und stürzt sich nacheinander herab. Der Versatz
     * über die Kennung verteilt die Drohnen gleichmässig auf dem Kreis.
     */
    static final class Nanodrone extends Brain {
        @Override
        void approach(Enemy e, GameRun run, double dt) {
            double angle = e.id * 1.713 + e.animationTime * 1.4;
            double tx = run.player.x + Math.cos(angle) * 170;
            double ty = run.player.centerY() - 90 + Math.sin(angle) * 70;
            flyTo(e, tx, ty, speed(e));
            face(e, run);
        }

        @Override
        boolean ready(Enemy e, GameRun run) {
            return Math.hypot(dx(e, run), run.player.centerY() - e.centerY()) < 260;
        }

        @Override
        double windupTime(Enemy e) {
            return .38;
        }

        @Override
        double strikeTime(Enemy e) {
            return .34;
        }

        @Override
        void strikeStart(Enemy e, GameRun run) {
            double angle = Math.atan2(e.targetY - e.centerY(), e.targetX - e.x);
            e.vx = Math.cos(angle) * speed(e) * 2.7;
            e.vy = Math.sin(angle) * speed(e) * 2.7;
        }

        @Override
        void strike(Enemy e, GameRun run, double dt) {
            contact(e, run, 8);
        }

        @Override
        double recoverTime(Enemy e) {
            return .6;
        }

        @Override
        double cooldown(Enemy e) {
            return 1.1 + (e.id % 5) * .22;
        }
    }

    // --- Endgame-Schwärme: jede Art greift anders an -------------------------------------------

    /** Säurespucker: hält Abstand und wirft Säureklumpen im hohen Bogen auf die Figur. */
    static final class Spitter extends Brain {
        static final double FLIGHT = .85, GRAVITY = 1500;

        @Override
        void approach(Enemy e, GameRun run, double dt) {
            keepDistance(e, run, 250, 460 + (e.id % 5) * 30);
        }

        @Override
        boolean ready(Enemy e, GameRun run) {
            return Math.abs(dx(e, run)) < 640 && Math.abs(dy(e, run)) < 280;
        }

        @Override
        double windupTime(Enemy e) {
            return .55;
        }

        @Override
        void strikeStart(Enemy e, GameRun run) {
            double x0 = e.x + e.facing * 14, y0 = e.y - e.height * .7;
            double vx = (run.player.x - x0) / FLIGHT;
            double vy = (run.player.centerY() - y0 - GRAVITY * FLIGHT * FLIGHT / 2) / FLIGHT;
            var glob =
                    run.shoot(
                            Projectile.Kind.GLOB,
                            false,
                            x0,
                            y0,
                            vx,
                            vy,
                            6 * run.enemyDamage(),
                            9,
                            3);
            glob.gravity = GRAVITY;
        }

        @Override
        double recoverTime(Enemy e) {
            return .5;
        }

        @Override
        double cooldown(Enemy e) {
            return 2.2 + (e.id % 5) * .2;
        }
    }

    /**
     * Zündmilbe: rennt heran, glüht auf und sprengt sich. Wer sie vorher erwischt, löst ihre Ladung
     * gegen die Nachbarn aus.
     */
    static final class Fuse extends Brain {
        static final double BLAST = 95;

        @Override
        void approach(Enemy e, GameRun run, double dt) {
            close(e, run, 20);
        }

        @Override
        boolean ready(Enemy e, GameRun run) {
            return Math.abs(dx(e, run)) < 70 && Math.abs(dy(e, run)) < 90;
        }

        @Override
        double windupTime(Enemy e) {
            return .5;
        }

        @Override
        Telegraph telegraph(Enemy e, GameRun run) {
            return new Telegraph(Telegraph.Shape.CIRCLE, e.x, e.centerY(), BLAST, 0);
        }

        @Override
        void strikeStart(Enemy e, GameRun run) {
            run.combat.explode(e.x, e.centerY(), BLAST, 13 * run.enemyDamage(), true, false, null);
            // Selbstzerstörung zählt nicht als Abschuss.
            e.health = 0;
        }
    }

    /** Prismaqualle: schwebt über dem Kampf und entlässt Ringe aus Prismageschossen. */
    static final class Prism extends Brain {
        static final int RING = 8;

        @Override
        void approach(Enemy e, GameRun run, double dt) {
            face(e, run);
            double side = e.x < run.player.x ? -1 : 1;
            double tx = run.player.x + side * (260 + (e.id % 4) * 45);
            double ty =
                    GameRun.FLOOR
                            - 250
                            - (e.id % 3) * 55
                            + Math.sin(run.elapsed() * 1.4 + e.id) * 20;
            flyTo(e, tx, ty, speed(e));
        }

        @Override
        boolean ready(Enemy e, GameRun run) {
            return Math.hypot(dx(e, run), run.player.centerY() - e.centerY()) < 680;
        }

        @Override
        double windupTime(Enemy e) {
            return .9;
        }

        @Override
        void strikeStart(Enemy e, GameRun run) {
            double offset = e.id * .37 + e.attacks * .39;
            for (int k = 0; k < RING; k++) {
                double angle = offset + k * Math.PI * 2 / RING;
                var bolt =
                        run.shoot(
                                Projectile.Kind.PRISM,
                                false,
                                e.x,
                                e.centerY(),
                                Math.cos(angle) * 165,
                                Math.sin(angle) * 165,
                                7 * run.enemyDamage(),
                                8,
                                5.5);
                bolt.hue = (k / (double) RING + run.elapsed() * .1) % 1;
            }
            run.emit(GameEvent.at(GameEvent.Type.SHOT, e.x, e.centerY()));
        }

        @Override
        double recoverTime(Enemy e) {
            return .6;
        }

        @Override
        double cooldown(Enemy e) {
            return 3.2 + (e.id % 4) * .35;
        }
    }

    /** Speerfisch: zielt mit einer sichtbaren Linie und schiesst geradlinig durch den Raum. */
    static final class Lancer extends Brain {
        static final double SPEED = 950;

        @Override
        void approach(Enemy e, GameRun run, double dt) {
            double side = e.x < run.player.x ? -1 : 1;
            double tx = run.player.x + side * (540 + (e.id % 4) * 50);
            double ty = run.player.centerY() + ((e.id % 3) - 1) * 90;
            flyTo(e, tx, Math.min(GameRun.FLOOR - 30, ty), speed(e));
            face(e, run);
        }

        @Override
        boolean ready(Enemy e, GameRun run) {
            return Math.hypot(dx(e, run), run.player.centerY() - e.centerY()) < 820;
        }

        @Override
        double windupTime(Enemy e) {
            return .75;
        }

        @Override
        Telegraph telegraph(Enemy e, GameRun run) {
            double angle = Math.atan2(e.targetY - e.centerY(), e.targetX - e.x);
            return new Telegraph(
                    Telegraph.Shape.AIM,
                    e.x,
                    e.centerY(),
                    e.x + Math.cos(angle) * 700,
                    e.centerY() + Math.sin(angle) * 700);
        }

        @Override
        double strikeTime(Enemy e) {
            return .75;
        }

        @Override
        void strikeStart(Enemy e, GameRun run) {
            double angle = Math.atan2(e.targetY - e.centerY(), e.targetX - e.x);
            e.vx = Math.cos(angle) * SPEED;
            e.vy = Math.sin(angle) * SPEED;
            e.facing = e.vx >= 0 ? 1 : -1;
        }

        @Override
        void strike(Enemy e, GameRun run, double dt) {
            contact(e, run, 9);
        }

        @Override
        void strikeEnd(Enemy e, GameRun run) {
            e.vx *= .2;
            e.vy *= .2;
        }

        @Override
        double recoverTime(Enemy e) {
            return .9;
        }

        @Override
        double cooldown(Enemy e) {
            return 1.8 + (e.id % 4) * .3;
        }
    }

    /** Panzerkrabbe: kneift im Nahkampf; ihre Schale fängt Treffer von vorn fast ganz ab. */
    static final class Crab extends Brain {
        @Override
        void approach(Enemy e, GameRun run, double dt) {
            close(e, run, 55);
        }

        @Override
        boolean ready(Enemy e, GameRun run) {
            return Math.abs(dx(e, run)) < 85 && Math.abs(dy(e, run)) < 70;
        }

        @Override
        double windupTime(Enemy e) {
            return .45;
        }

        @Override
        double strikeTime(Enemy e) {
            return .2;
        }

        @Override
        void strike(Enemy e, GameRun run, double dt) {
            melee(e, run, 80, 60, 9);
        }

        @Override
        double recoverTime(Enemy e) {
            return .55;
        }

        @Override
        double cooldown(Enemy e) {
            return .7 + (e.id % 3) * .1;
        }
    }

    /** Brutnest: speit im Takt Milben aus, bis es zerstört ist. */
    static final class Hive extends Brain {
        @Override
        void idle(Enemy e, GameRun run, double dt) {
            e.vx = 0;
        }

        @Override
        void approach(Enemy e, GameRun run, double dt) {
            face(e, run);
        }

        @Override
        boolean ready(Enemy e, GameRun run) {
            if (minions(e, run) < run.hiveBrood()) return true;
            e.actionCooldown = .6;
            return false;
        }

        @Override
        double windupTime(Enemy e) {
            return .9;
        }

        @Override
        void strikeStart(Enemy e, GameRun run) {
            var kind = run.escalation() > 0 && e.attacks % 3 == 2 ? EnemyKind.FUSE : EnemyKind.MITE;
            double side = e.attacks % 2 == 0 ? -1 : 1;
            run.summon(kind, e.x + side * 40, GameRun.FLOOR, e);
            run.emit(new GameEvent(GameEvent.Type.SPAWN, e.x, e.y - 20, kind.ordinal(), "vent"));
        }

        @Override
        double recoverTime(Enemy e) {
            return .4;
        }

        @Override
        double cooldown(Enemy e) {
            // aux hält die Eskalation beim Erscheinen: tiefe Nester brüten schneller.
            return e.aux > 10 ? 1.5 : 2.2;
        }

        @Override
        void spawned(Enemy e, GameRun run) {
            e.aux = run.escalation();
        }
    }

    /** Brutei: liegt am Boden und schlüpft nach kurzer Zeit zu drei Rostmilben. */
    static final class Egg extends Brain {
        @Override
        void approach(Enemy e, GameRun run, double dt) {}

        @Override
        boolean ready(Enemy e, GameRun run) {
            return false;
        }

        @Override
        double windupTime(Enemy e) {
            return 1;
        }

        @Override
        void spawned(Enemy e, GameRun run) {
            Enemy mother = null;
            for (var other : run.enemies)
                if (other.id == e.parentId && other.alive()) mother = other;
            var parent = mother != null ? mother : e;
            for (int i = -1; i <= 1; i++)
                run.summon(EnemyKind.MITE, e.x + i * 26, GameRun.FLOOR, parent);
            run.emit(
                    new GameEvent(
                            GameEvent.Type.SPAWN, e.x, e.y, EnemyKind.EGG.ordinal(), "hatch"));
            e.escaped = true;
        }
    }
}
