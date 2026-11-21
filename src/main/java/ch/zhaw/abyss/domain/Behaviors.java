package ch.zhaw.abyss.domain;

/**
 * Hält die 28 bisherigen Namen der Verhaltensstrategien als Verweis auf dieselben Exemplare in
 * {@link EnemyBehaviors} und beherbergt die Verhalten, die noch nicht in eine eigene Datei gezogen
 * sind: Schildträger sowie die Schwarm- und Brutarten.
 *
 * <p>Übergang: Der Katalog ist {@link EnemyBehaviors}. Die Namen hier bleiben, solange {@link
 * EnemyKind#behavior()} und Tests sie lesen; sie erzeugen kein eigenes Exemplar.
 */
final class Behaviors {
    // --- Übergang: Verweise auf die geteilten Exemplare des Katalogs -----------------------------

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

    // --- Endgame-Schwärme: jede Art greift anders an -------------------------------------------

    /**
     * Übergang: hält den von Tests gelesenen Namen der Ringgrösse als Verweis auf {@link
     * PrismBrain#RING}.
     */
    static final class Prism {
        static final int RING = PrismBrain.RING;

        private Prism() {}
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
