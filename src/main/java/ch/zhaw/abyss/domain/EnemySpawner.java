package ch.zhaw.abyss.domain;

/**
 * Erzeugt die Gegner eines Raums auf drei getrennten Wegen (Welle des Raumplans, Pulk eines
 * Schwarms, Beschwörung), panzert sie und meldet ihr Erscheinen.
 *
 * <p>Nicht zuständig dafür, wann eine Welle ({@link WaveSequence}) oder ein Pulk ({@link
 * HordeSpawner}) fällig ist. Die drei Wege unterscheiden sich in Ort, Lebensfaktor, Meldung und
 * Zufallszügen und bleiben deshalb getrennt. Jeder Gegner verbraucht genau eine Kennung des
 * Tauchgangs.
 *
 * <p>Muster: Creator (erzeugt die Gegner und reiht sie in den Raum ein), Mitspieler {@link
 * EnemyFactory}, {@link Enemy} und {@link ThreatRules}.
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

    /**
     * Tauchgang, dessen Raum, Figur, Zufallsstrom, Kennungen und Gegnerliste der Erzeuger nutzt.
     */
    private final GameRun run;

    /**
     * Legt nur den Verweis ab.
     *
     * @param run Tauchgang; beim Erzeugen sind Raum und Figur noch nicht gesetzt
     */
    EnemySpawner(GameRun run) {
        this.run = run;
    }

    /**
     * Erzeugt die Gegner einer Welle des Raumplans in der Folge des Plans.
     *
     * <p>Die erste Welle steht an den Plätzen des Plans. In jeder späteren Welle rücken bewegliche
     * Gegner ausser Wächtern abwechselnd rechts und links der Figur nach; wer weder fliegt noch
     * lauert ({@link EnemyKind#lurking}), steht dabei auf dem Boden. Je Gegner: eine Kennung,
     * Panzerung und Koloss nach der Bedrohung des Raums, dann {@link GameEvent.Type#SPAWN} und für
     * Wächter {@link GameEvent.Type#BOSS_INTRO}. Zieht keinen Zufall.
     *
     * @param wave Nummer der Welle im Raumplan ab 0
     */
    void spawnWave(int wave) {
        var spawns = run.view().room().waves().get(wave);
        for (int i = 0; i < spawns.size(); i++) {
            var spawn = spawns.get(i);
            double x = spawn.x(), y = spawn.y();
            double strength =
                    spawn.kind().boss() ? run.scaling.bossHealth() : run.scaling.coreHealth();
            if (wave > 0 && !spawn.kind().boss() && !spawn.kind().stationary()) {
                x = flankX(i);
                if (!spawn.kind().flying() && !spawn.kind().lurking()) y = WorldGeometry.FLOOR;
            }
            var enemy =
                    EnemyFactory.create(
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

    /**
     * Liefert den Platz eines Nachrückers: gerade Plätze rechts, ungerade links der Figur, je Paar
     * weiter aussen. Läge der Prüfpunkt dieser Seite ausserhalb des Raums, wechselt die Seite.
     *
     * @param index Platz des Gegners in der Welle ab 0
     * @return horizontale Position in Welteinheiten, auf den Raum begrenzt
     */
    private double flankX(int index) {
        int side = index % 2 == 0 ? 1 : -1;
        if (run.player.x + side * FLANK_PROBE_DISTANCE
                        > run.view().layout().width() - FLANK_WALL_MARGIN
                || run.player.x + side * FLANK_PROBE_DISTANCE < FLANK_WALL_MARGIN) side = -side;
        return WorldGeometry.clamp(
                run.player.x + side * (FLANK_BASE_DISTANCE + FLANK_DISTANCE_PER_PAIR * (index / 2)),
                FLANK_WALL_MARGIN,
                run.view().layout().width() - FLANK_WALL_MARGIN);
    }

    /**
     * Meldet einen Gegner der Welle mit {@link GameEvent.Type#SPAWN} und einen Wächter danach
     * zusätzlich mit {@link GameEvent.Type#BOSS_INTRO}.
     *
     * @param spawn Eintrag des Raumplans
     * @param x horizontale Position des Gegners in Welteinheiten
     * @param y Fusshöhe des Gegners in Welteinheiten
     */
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

    /**
     * Lässt einen Pulk Schwarmgegner aus einer Lüftung oder einem Schott quellen.
     *
     * <p>Zufallszüge für den Ort: fliegende Arten zwei (Position, Höhe); Arten am Boden einen für
     * die Wahl zwischen einem Raumende und einer freien Position und einen zweiten für das Ende
     * oder die Position. Der Ort hält Abstand zur Figur und bleibt im Raum. Danach genau ein {@link
     * GameEvent.Type#SPAWN} mit dem Text «vent» für den ganzen Pulk, dann die Mitglieder.
     *
     * @param kind Schwarmart
     * @param count Anzahl der Gegner im Pulk
     */
    void spawnPack(EnemyKind kind, int count) {
        double width = run.view().layout().width();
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

    /**
     * Erzeugt einen Schwarmgegner eines Pulks und panzert ihn nach der Bedrohung des Raums; er wird
     * nie zum Koloss und einzeln nicht gemeldet.
     *
     * <p>Reihenfolge der Züge und der Kennung: Zug für die Position, bei fliegenden Arten ein Zug
     * für die Höhe, dann die Kennung, dann ein Zug für die Verzögerung des ersten Angriffs.
     *
     * @param kind Schwarmart
     * @param packX horizontale Mitte des Pulks in Welteinheiten
     * @param packY Fusshöhe des Pulks in Welteinheiten
     * @param minX linke Grenze für Pulks in Welteinheiten
     * @param maxX rechte Grenze für Pulks in Welteinheiten
     */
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
                EnemyFactory.create(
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
     * Ruft einen Begleiter eines Gegners herbei, panzert ihn nach der Bedrohung des Raums, trägt
     * ihn beim Rufer als Kind ein und meldet ihn mit {@link GameEvent.Type#SPAWN}.
     *
     * <p>Verbraucht eine Kennung und zieht keinen Zufall. Der Begleiter hat {@value
     * #SUMMON_HEALTH_FACTOR} des Lebens seiner Art (Schwarmarten: des Schwarmlebens) und wird nie
     * zum Koloss.
     *
     * @param kind Art des Begleiters
     * @param x gewünschte horizontale Position in Welteinheiten; wird auf den Raum begrenzt
     * @param y Fusshöhe in Welteinheiten
     * @param parent rufender Gegner
     * @return neuer Gegner
     */
    Enemy summon(EnemyKind kind, double x, double y, Enemy parent) {
        var enemy =
                EnemyFactory.create(
                        run.nextId(),
                        kind,
                        Affix.NONE,
                        WorldGeometry.clamp(
                                x,
                                SUMMON_WALL_MARGIN,
                                run.view().layout().width() - SUMMON_WALL_MARGIN),
                        y,
                        (kind.swarm() ? run.scaling.swarmHealth() : run.scaling.enemyHealth())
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
