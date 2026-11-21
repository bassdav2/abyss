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
                            1.1 + i * .35);
            run.threats.fortify(enemy);
            run.threats.enlargeColossus(enemy, spawn.kind());
            run.enemies.add(enemy);
            announce(spawn, x, y);
        }
    }

    private double flankX(int i) {
        int side = i % 2 == 0 ? 1 : -1;
        if (run.player.x + side * 400 > run.layout().width() - 150
                || run.player.x + side * 400 < 150) side = -side;
        return WorldGeometry.clamp(
                run.player.x + side * (380 + 95 * (i / 2)), 150, run.layout().width() - 150);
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
        double min = RoomLayout.WALL + 40, max = width - RoomLayout.WALL - 40;
        double x, y;
        if (kind.flying()) {
            x = min + run.rng.nextDouble() * (max - min);
            y = WorldGeometry.FLOOR - 190 - run.rng.nextDouble() * 230;
        } else if (run.rng.nextInt(3) > 0) {
            x = run.rng.nextBoolean() ? min : max;
            y = WorldGeometry.FLOOR;
        } else {
            x = min + run.rng.nextDouble() * (max - min);
            y = WorldGeometry.FLOOR;
        }
        if (Math.abs(x - run.player.x) < 320) {
            double away = x < run.player.x ? -1 : 1;
            x = run.player.x + away * 320;
            if (x < min || x > max) x = run.player.x - away * 320;
        }
        x = WorldGeometry.clamp(x, min, max);
        run.emit(new GameEvent(GameEvent.Type.SPAWN, x, y, kind.ordinal(), "vent"));
        for (int i = 0; i < count; i++) spawnPackMember(kind, x, y, min, max);
    }

    private void spawnPackMember(EnemyKind kind, double x, double y, double min, double max) {
        double ex = WorldGeometry.clamp(x + (run.rng.nextDouble() - .5) * 90, min, max);
        double ey = kind.flying() ? y + (run.rng.nextDouble() - .5) * 70 : y;
        var enemy =
                Enemy.create(
                        run.nextId(),
                        kind,
                        Affix.NONE,
                        ex,
                        ey,
                        run.scaling.swarmHealth(),
                        .2 + run.rng.nextDouble() * .6);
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
                        WorldGeometry.clamp(x, 120, run.layout().width() - 120),
                        y,
                        (kind.swarm() ? run.scaling.swarmHealth() : run.enemyHealth()) * .8,
                        .9);
        run.threats.fortify(enemy);
        enemy.parentId = parent.id;
        run.enemies.add(enemy);
        parent.children.add(enemy.id);
        run.emit(new GameEvent(GameEvent.Type.SPAWN, enemy.x, y, kind.ordinal(), ""));
        return enemy;
    }
}
