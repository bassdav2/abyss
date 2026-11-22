package ch.zhaw.abyss.domain;

/**
 * Verhalten des Brutnests, eines ortsfesten Gegners: speit im Takt Rostmilben aus, in eskalierten
 * Tauchgängen auch Zündmilben, bis seine Brut vollzählig ist oder es zerstört wird.
 *
 * <p>Fällt das Nest, stirbt seine Brut mit ({@link #defeated}).
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}. Das Mehrzweckfeld {@code
 * aux} des Gegners hält für das Nest die Eskalation des Tauchgangs beim Erscheinen.
 *
 * <p>Muster: Strategie (konkrete Strategie von {@link EnemyBehavior}) und Schablonenmethode
 * (konkrete Haken von {@link Brain}).
 */
final class HiveBrain extends Brain {
    /** Wartezeit in Sekunden, bis ein Nest mit vollzähliger Brut wieder nachzählt ({@value}). */
    private static final double FULL_BROOD_RETRY_SECONDS = .6;

    /** Ausholzeit in Sekunden ({@value}). */
    private static final double WINDUP_SECONDS = .9;

    /** Länge des Takts in Angriffen, in dem das Nest einmal eine Zündmilbe ausspeit ({@value}). */
    private static final int FUSE_EVERY_ATTACKS = 3;

    /** Stelle im Takt, an der die Zündmilbe kommt: Rest des Angriffszählers ({@value}). */
    private static final int FUSE_ATTACK_REMAINDER = 2;

    /** Waagrechter Abstand des Schlupforts vom Nest in Welteinheiten ({@value}). */
    private static final int HATCH_OFFSET = 40;

    /** Höhe des gemeldeten Auswurfs über dem Fusspunkt des Nests in Welteinheiten ({@value}). */
    private static final int VENT_HEIGHT = 20;

    /** Erholungszeit in Sekunden ({@value}). */
    private static final double RECOVER_SECONDS = .4;

    /** Eskalation beim Erscheinen, über der ein Nest schneller brütet ({@value}). */
    private static final int FAST_BROOD_ABOVE_ESCALATION = 10;

    /** Abklingzeit eines schnell brütenden Nests in Sekunden ({@value}). */
    private static final double FAST_COOLDOWN_SECONDS = 1.5;

    /** Abklingzeit bis zum nächsten Ausholen in Sekunden ({@value}). */
    private static final double COOLDOWN_SECONDS = 2.2;

    /** Hält das Nest in jedem Ruhezustand waagrecht an. */
    @Override
    void idle(Enemy enemy, GameRun run, double seconds) {
        enemy.vx = 0;
    }

    /** Dreht das Nest zur Figur; es bewegt sich nicht. */
    @Override
    void approach(Enemy enemy, GameRun run, double seconds) {
        Steering.face(enemy, run);
    }

    /**
     * Holt aus, solange weniger eigene Brut lebt, als der Tauchgang erlaubt. Ist die Brut
     * vollzählig, setzt die Abfrage als Nebenwirkung eine kurze Abklingzeit, damit das Nest nicht
     * jeden Schritt nachzählt.
     */
    @Override
    boolean ready(Enemy enemy, GameRun run) {
        if (minions(enemy, run) < run.scaling.hiveBrood()) return true;
        enemy.actionCooldown = FULL_BROOD_RETRY_SECONDS;
        return false;
    }

    /** Ausholzeit in Sekunden. */
    @Override
    double windupTime(Enemy enemy) {
        return WINDUP_SECONDS;
    }

    /**
     * Speit zu Beginn des Angriffs einen Gegner neben das Nest auf den Boden, abwechselnd links und
     * rechts: eine Rostmilbe, in eskalierten Tauchgängen bei jedem dritten Angriff eine Zündmilbe.
     * Das Beschwören verbraucht eine Kennung des Tauchgangs und meldet selbst {@code SPAWN}; danach
     * meldet das Nest ein zweites {@code SPAWN} mit dem Zusatz {@code "vent"} für den Auswurf.
     */
    @Override
    void strikeStart(Enemy enemy, GameRun run) {
        var kind =
                run.view().escalation() > 0
                                && enemy.attacks % FUSE_EVERY_ATTACKS == FUSE_ATTACK_REMAINDER
                        ? EnemyKind.FUSE
                        : EnemyKind.MITE;
        double side = enemy.attacks % 2 == 0 ? -1 : 1;
        run.spawner.summon(kind, enemy.x + side * HATCH_OFFSET, WorldGeometry.FLOOR, enemy);
        run.emit(
                new GameEvent(
                        GameEvent.Type.SPAWN,
                        enemy.x,
                        enemy.y - VENT_HEIGHT,
                        kind.ordinal(),
                        "vent"));
    }

    /** Erholungszeit in Sekunden. */
    @Override
    double recoverTime(Enemy enemy) {
        return RECOVER_SECONDS;
    }

    /**
     * Abklingzeit bis zum nächsten Ausholen in Sekunden; Nester, die bei hoher Eskalation
     * erschienen sind, brüten schneller.
     */
    @Override
    double cooldown(Enemy enemy) {
        // aux hält die Eskalation beim Erscheinen: tiefe Nester brüten schneller.
        return enemy.aux > FAST_BROOD_ABOVE_ESCALATION ? FAST_COOLDOWN_SECONDS : COOLDOWN_SECONDS;
    }

    /** Merkt sich am Ende des Auftritts die Eskalation des Tauchgangs im Feld {@code aux}. */
    @Override
    void spawned(Enemy enemy, GameRun run) {
        enemy.aux = run.view().escalation();
    }

    /**
     * Fällt das Nest, stirbt seine Brut mit: Jedes lebende Brutmitglied verliert sein Leben und
     * meldet {@code ENEMY_DOWN} mit seiner Art als Betrag, in der Reihenfolge der Gegnerliste. Das
     * geht am Kampfsystem vorbei und zählt deshalb nicht als Abschuss.
     */
    @Override
    public void defeated(Enemy enemy, GameRun run) {
        for (var minion : run.enemies)
            if (enemy.children.contains(minion.id) && minion.alive()) {
                minion.health = 0;
                run.emit(
                        new GameEvent(
                                GameEvent.Type.ENEMY_DOWN,
                                minion.x,
                                minion.centerY(),
                                minion.kind.ordinal(),
                                ""));
            }
    }
}
