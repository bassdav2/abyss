package ch.zhaw.abyss.domain;

/**
 * Erzeugt die Gegner eines Raums auf drei getrennten Wegen (Welle des Raumplans, Pulk eines
 * Schwarms, Beschwörung), panzert sie und meldet ihr Erscheinen.
 *
 * <p>Nicht zuständig dafür, wann eine Welle oder ein Pulk fällig ist.
 *
 * <p>Muster: Creator (aus {@link GameRun} gelöst), Mitspieler {@link Enemy} und {@link
 * ThreatRules}.
 */
final class EnemySpawner {
    /** Verzögerung bis zum ersten Angriff des ersten Gegners einer Welle, in Sekunden. */
    private static final double WAVE_FIRST_ATTACK_DELAY_SECONDS = 1.1;

    /** Zusätzliche Verzögerung bis zum ersten Angriff je weiterem Gegner der Welle, in Sekunden. */
    private static final double WAVE_ATTACK_DELAY_STAGGER_SECONDS = .35;

    /**
     * Abstand zur Figur in Welteinheiten, an dem geprüft wird, ob die Seite eines Nachrückers noch
     * im Raum liegt.
     */
    private static final int FLANK_PROBE_DISTANCE = 400;

    /** Mindestabstand eines Nachrückers zu den Raumenden in Welteinheiten. */
    private static final int FLANK_WALL_MARGIN = 150;

    /** Abstand des ersten Nachrückerpaars zur Figur in Welteinheiten. */
    private static final int FLANK_BASE_DISTANCE = 380;

    /** Zusätzlicher Abstand zur Figur je weiterem Nachrückerpaar in Welteinheiten. */
    private static final int FLANK_DISTANCE_PER_PAIR = 95;

    /** Abstand eines Pulks zu den Raumwänden in Welteinheiten, zusätzlich zur Wandstärke. */
    private static final int PACK_WALL_MARGIN = 40;

    /** Geringste Höhe eines fliegenden Pulks über dem Boden in Welteinheiten. */
    private static final int FLYING_PACK_MIN_ALTITUDE = 190;

    /** Spanne der zufälligen Zusatzhöhe eines fliegenden Pulks in Welteinheiten. */
    private static final int FLYING_PACK_ALTITUDE_SPREAD = 230;

    /**
     * Grenze des Zufallszugs für den Ort eines Pulks am Boden: Bei 0 erscheint er irgendwo im Raum,
     * sonst an einem der beiden Raumenden.
     */
    private static final int PACK_ENTRY_ROLL_BOUND = 3;

    /** Mindestabstand eines Pulks zur Figur in Welteinheiten. */
    private static final int PACK_MIN_PLAYER_DISTANCE = 320;

    /** Breite in Welteinheiten, über die sich die Gegner eines Pulks zufällig verteilen. */
    private static final int PACK_SPREAD_WIDTH = 90;

    /** Höhe in Welteinheiten, über die sich die Gegner eines fliegenden Pulks verteilen. */
    private static final int FLYING_PACK_SPREAD_HEIGHT = 70;

    /** Kürzeste Verzögerung bis zum ersten Angriff eines Schwarmgegners, in Sekunden. */
    private static final double PACK_MIN_ATTACK_DELAY_SECONDS = .2;

    /** Spanne der zufälligen Zusatzverzögerung eines Schwarmgegners, in Sekunden. */
    private static final double PACK_ATTACK_DELAY_SPREAD_SECONDS = .6;

    /** Mindestabstand eines beschworenen Gegners zu den Raumenden in Welteinheiten. */
    private static final int SUMMON_WALL_MARGIN = 120;

    /** Faktor auf das Leben eines beschworenen Gegners (1 = unverändert). */
    private static final double SUMMON_HEALTH_FACTOR = .8;

    /** Verzögerung bis zum ersten Angriff eines beschworenen Gegners, in Sekunden. */
    private static final double SUMMON_ATTACK_DELAY_SECONDS = .9;

    private final GameRun run;

    EnemySpawner(GameRun run) {
        this.run = run;
    }

    void spawnWave(int wave) {
        var spawns = run.room().waves().get(wave);
        for (int i = 0; i < spawns.size(); i++) {
            var spawn = spawns.get(i);
            double x = spawn.x(), y = spawn.y();
            double strength =
                    spawn.kind().boss() ? run.scaling.bossHealth() : run.scaling.coreHealth();
            if (wave > 0 && !spawn.kind().boss() && !spawn.kind().stationary()) {
                x = flankX(i);
                if (!spawn.kind().flying() && spawn.kind() != EnemyKind.EEL)
                    y = WorldGeometry.FLOOR;
            }
            var enemy =
                    Enemy.create(
                            run.nextId(),
                            spawn.kind(),
                            spawn.affix(),
                            x,
                            y,
                            strength,
                            WAVE_FIRST_ATTACK_DELAY_SECONDS
                                    + i * WAVE_ATTACK_DELAY_STAGGER_SECONDS);
            run.threats.fortify(enemy);
            run.threats.enlargeColossus(enemy, spawn.kind());
            run.enemies.add(enemy);
            announce(spawn, x, y);
        }
    }

    private double flankX(int index) {
        int side = index % 2 == 0 ? 1 : -1;
        if (run.player.x + side * FLANK_PROBE_DISTANCE > run.layout().width() - FLANK_WALL_MARGIN
                || run.player.x + side * FLANK_PROBE_DISTANCE < FLANK_WALL_MARGIN) side = -side;
        return WorldGeometry.clamp(
                run.player.x + side * (FLANK_BASE_DISTANCE + FLANK_DISTANCE_PER_PAIR * (index / 2)),
                FLANK_WALL_MARGIN,
                run.layout().width() - FLANK_WALL_MARGIN);
    }

    private void announce(RoomPlan.Spawn spawn, double x, double y) {
        run.emit(new GameEvent(GameEvent.Type.SPAWN, x, y, spawn.kind().ordinal(), ""));
        if (spawn.kind().boss())
            run.emit(
                    new GameEvent(
                            GameEvent.Type.BOSS_INTRO,
                            x,
                            y,
                            spawn.kind().ordinal(),
                            spawn.kind().title()));
    }

    /** Ein Pulk Schwarmgegner quillt aus einer Lüftung oder einem Schott. */
    void spawnPack(EnemyKind kind, int count) {
        double width = run.layout().width();
        double minX = RoomLayout.WALL + PACK_WALL_MARGIN,
                maxX = width - RoomLayout.WALL - PACK_WALL_MARGIN;
        double x, y;
        if (kind.flying()) {
            x = minX + run.rng.nextDouble() * (maxX - minX);
            y =
                    WorldGeometry.FLOOR
                            - FLYING_PACK_MIN_ALTITUDE
                            - run.rng.nextDouble() * FLYING_PACK_ALTITUDE_SPREAD;
        } else if (run.rng.nextInt(PACK_ENTRY_ROLL_BOUND) > 0) {
            x = run.rng.nextBoolean() ? minX : maxX;
            y = WorldGeometry.FLOOR;
        } else {
            x = minX + run.rng.nextDouble() * (maxX - minX);
            y = WorldGeometry.FLOOR;
        }
        if (Math.abs(x - run.player.x) < PACK_MIN_PLAYER_DISTANCE) {
            double away = x < run.player.x ? -1 : 1;
            x = run.player.x + away * PACK_MIN_PLAYER_DISTANCE;
            if (x < minX || x > maxX) x = run.player.x - away * PACK_MIN_PLAYER_DISTANCE;
        }
        x = WorldGeometry.clamp(x, minX, maxX);
        run.emit(new GameEvent(GameEvent.Type.SPAWN, x, y, kind.ordinal(), "vent"));
        for (int i = 0; i < count; i++) spawnPackMember(kind, x, y, minX, maxX);
    }

    private void spawnPackMember(
            EnemyKind kind, double packX, double packY, double minX, double maxX) {
        double x =
                WorldGeometry.clamp(
                        packX + (run.rng.nextDouble() - .5) * PACK_SPREAD_WIDTH, minX, maxX);
        double y =
                kind.flying()
                        ? packY + (run.rng.nextDouble() - .5) * FLYING_PACK_SPREAD_HEIGHT
                        : packY;
        var enemy =
                Enemy.create(
                        run.nextId(),
                        kind,
                        Affix.NONE,
                        x,
                        y,
                        run.scaling.swarmHealth(),
                        PACK_MIN_ATTACK_DELAY_SECONDS
                                + run.rng.nextDouble() * PACK_ATTACK_DELAY_SPREAD_SECONDS);
        run.threats.fortify(enemy);
        run.enemies.add(enemy);
    }

    /**
     * Ruft einen Begleiter eines Gegners herbei.
     *
     * @param kind Art des Begleiters
     * @param x horizontale Position
     * @param y Fusshöhe
     * @param parent rufender Gegner
     * @return neuer Gegner
     */
    Enemy summon(EnemyKind kind, double x, double y, Enemy parent) {
        var enemy =
                Enemy.create(
                        run.nextId(),
                        kind,
                        Affix.NONE,
                        WorldGeometry.clamp(
                                x, SUMMON_WALL_MARGIN, run.layout().width() - SUMMON_WALL_MARGIN),
                        y,
                        (kind.swarm() ? run.scaling.swarmHealth() : run.enemyHealth())
                                * SUMMON_HEALTH_FACTOR,
                        SUMMON_ATTACK_DELAY_SECONDS);
        run.threats.fortify(enemy);
        enemy.parentId = parent.id;
        run.enemies.add(enemy);
        parent.children.add(enemy.id);
        run.emit(new GameEvent(GameEvent.Type.SPAWN, enemy.x, y, kind.ordinal(), ""));
        return enemy;
    }
}
