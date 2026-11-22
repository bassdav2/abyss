package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.domain.EnemyKind;
import ch.zhaw.abyss.domain.GameEvent;
import ch.zhaw.abyss.ui.art.Pal;

import java.util.Map;

/**
 * Rückmeldung auf Abschüsse: Wackeln, Trefferpause und Meldung für Gegner und Elite, kleine Trümmer
 * für Schwarmabschüsse im Effektbudget pro Bild ({@link EffectBudget}) und Explosionen, Ringe und
 * Zeitlupe beim Sieg über einen Wächter. Die Überreste der übrigen Gegner streut {@link
 * EnemyRemains}.
 *
 * <p>Muster: Strategie (konkrete Strategien je Ereignisart als Methodenverweise), Kontext {@link
 * EventEffects}, Schnittstelle {@link EventReaction}. Zustandslos.
 */
final class KillFeedback {
    /** Trauma (0 bis 1) beim Abschuss eines Elitegegners vor dem Wackelfaktor der Einstellungen. */
    private static final double ELITE_DOWN_SHAKE_TRAUMA = .3;

    /**
     * Trauma (0 bis 1) beim Abschuss eines gewöhnlichen Gegners vor dem Wackelfaktor der
     * Einstellungen.
     */
    private static final double ENEMY_DOWN_SHAKE_TRAUMA = .12;

    /** Trefferpause beim Abschuss eines Gegners ausserhalb des Schwarms in Sekunden. */
    private static final double ENEMY_DOWN_HIT_STOP_SECONDS = .05;

    /** Schwarmabschüsse pro Bild, bis zu denen überhaupt Trümmer erscheinen. */
    private static final int SWARM_DOWN_LIMIT_COUNT = 40;

    /** Phasenversatz der schillernden Trümmerfarbe je Pixel waagrechter Lage. */
    private static final double SWARM_PRISM_PHASE_PER_PX = .02;

    /** Schwarmabschüsse pro Bild, bis zu denen der Trümmerstoss voll ausfällt. */
    private static final int SWARM_DENSE_DEBRIS_LIMIT_COUNT = 12;

    /** Schwarmabschüsse pro Bild, bis zu denen eine kleine Explosion erscheint. */
    private static final int SWARM_EXPLOSION_LIMIT_COUNT = 6;

    /** Explosionsradius eines Schwarmabschusses in Pixeln. */
    private static final int SWARM_EXPLOSION_RADIUS_PX = 5;

    /** Schwarmabschüsse pro Bild, bis zu denen die Kamera wackelt. */
    private static final int SWARM_SHAKE_LIMIT_COUNT = 3;

    /** Trauma (0 bis 1) eines Schwarmabschusses vor dem Wackelfaktor der Einstellungen. */
    private static final double SWARM_DOWN_SHAKE_TRAUMA = .04;

    /** Explosionen beim Sieg über einen Wächter; je Explosion drei Zufallszüge. */
    private static final int BOSS_EXPLOSION_COUNT = 6;

    /** Waagrechte Streubreite der Wächterexplosionen in Pixeln (Grenze des Zufallszugs). */
    private static final int BOSS_EXPLOSION_RANGE_X_PX = 50;

    /** Halbe waagrechte Streubreite der Wächterexplosionen in Pixeln; zentriert den Zufallszug. */
    private static final int BOSS_EXPLOSION_HALF_RANGE_X_PX = 25;

    /** Senkrechte Streubreite der Wächterexplosionen in Pixeln (Grenze des Zufallszugs). */
    private static final int BOSS_EXPLOSION_RANGE_Y_PX = 40;

    /** Halbe senkrechte Streubreite der Wächterexplosionen in Pixeln; zentriert den Zufallszug. */
    private static final int BOSS_EXPLOSION_HALF_RANGE_Y_PX = 20;

    /** Kleinster Radius einer Wächterexplosion in Pixeln. */
    private static final int BOSS_EXPLOSION_MIN_RADIUS_PX = 14;

    /** Zufälliger Zuschlag zum Radius einer Wächterexplosion in Pixeln (Grenze des Zufallszugs). */
    private static final int BOSS_EXPLOSION_RADIUS_RANGE_PX = 16;

    /** Schillernde Ringe beim Sieg über die Kaiserin. */
    private static final int EMPRESS_RING_COUNT = 12;

    /**
     * {@link #EMPRESS_RING_COUNT} als Gleitkommazahl; verteilt die Farben der Ringe über das
     * Spektrum.
     */
    private static final double EMPRESS_RING_COUNT_D = EMPRESS_RING_COUNT;

    /** Trauma (0 bis 1) beim Sieg über einen Wächter vor dem Wackelfaktor der Einstellungen. */
    private static final double BOSS_DOWN_SHAKE_TRAUMA = 1.0;

    /** Dauer der Zeitlupe nach dem Sieg über einen Wächter in Sekunden. */
    private static final double BOSS_DOWN_SLOW_MOTION_SECONDS = 1.4;

    /** Stärke des weissen Bildblitzes nach dem Sieg über einen Wächter (0 bis 1). */
    private static final double BOSS_DOWN_FLASH_SHARE = .8;

    /** Anzeigedauer des Siegesbanners in Sekunden. */
    private static final int BOSS_DOWN_BANNER_SECONDS = 3;

    /** Trümmer eines Schwarmabschusses, solange das Bild wenige Schwarmabschüsse zählt. */
    private static final int SWARM_DENSE_DEBRIS_COUNT = 6;

    /** Trümmer eines Schwarmabschusses über dem Budget für volle Trümmerstösse. */
    private static final int SWARM_SPARSE_DEBRIS_COUNT = 3;

    /** Grundtempo der Trümmer eines Schwarmabschusses in Pixeln je Sekunde. */
    private static final int SWARM_DEBRIS_SPEED_PX_PER_SECOND = 120;

    /** Streuung der Trümmer eines Schwarmabschusses in Bogenmass. */
    private static final double SWARM_DEBRIS_SPREAD_RADIANS = 2.6;

    /** Startradius der schillernden Ringe beim Sieg über die Kaiserin in Pixeln. */
    private static final int EMPRESS_RING_START_PX = 3;

    /** Endradius des ersten Rings beim Sieg über die Kaiserin in Pixeln. */
    private static final int EMPRESS_RING_END_PX = 40;

    /** Zuwachs des Endradius von Ring zu Ring beim Sieg über die Kaiserin in Pixeln. */
    private static final int EMPRESS_RING_END_STEP_PX = 18;

    /** Dauer des ersten Rings beim Sieg über die Kaiserin in Sekunden. */
    private static final double EMPRESS_RING_SECONDS = .6;

    /** Zuwachs der Dauer von Ring zu Ring beim Sieg über die Kaiserin in Sekunden. */
    private static final double EMPRESS_RING_STEP_SECONDS = .08;

    /** Trümmer beim Sieg über einen Wächter. */
    private static final int BOSS_DEBRIS_COUNT = 40;

    /** Grundtempo der Wächtertrümmer in Pixeln je Sekunde. */
    private static final int BOSS_DEBRIS_SPEED_PX_PER_SECOND = 220;

    /** Streuung der Wächtertrümmer in Bogenmass. */
    private static final int BOSS_DEBRIS_SPREAD_RADIANS = 3;

    private final Effects fx;
    private final Camera camera;
    private final HudRenderer hud;
    private final ScreenFeel feel;
    private final EffectBudget budget;
    private final EnemyRemains remains;

    /**
     * Legt die Gruppe mit den Mitspielern an, auf die ihre Reaktionen wirken.
     *
     * @param fx Effekte der Pixelwelt
     * @param camera Kamera für das Wackeln
     * @param hud Anzeige für Meldungen und Banner
     * @param feel Bildwirkung (Blitz, Trefferpause, Zeitlupe)
     * @param budget gemeinsames Effektbudget pro Bild
     */
    KillFeedback(Effects fx, Camera camera, HudRenderer hud, ScreenFeel feel, EffectBudget budget) {
        this.fx = fx;
        this.camera = camera;
        this.hud = hud;
        this.feel = feel;
        this.budget = budget;
        this.remains = new EnemyRemains(fx);
    }

    /**
     * Trägt die Reaktionen dieser Gruppe in die Verteiltabelle ein.
     *
     * @param reactions Verteiltabelle Ereignisart zu Reaktion
     */
    void register(Map<GameEvent.Type, EventReaction> reactions) {
        reactions.put(GameEvent.Type.ENEMY_DOWN, this::enemyDown);
        reactions.put(GameEvent.Type.ELITE_DOWN, this::enemyDown);
        reactions.put(GameEvent.Type.BOSS_DOWN, this::bossDown);
    }

    /**
     * Reagiert auf den Abschuss eines Gegners; die Art steht als Ordnungszahl im Betrag.
     * Schwarmgegner und Eier gehen an {@code swarmDown}, organische Arten zerfliessen, die übrigen
     * zerbersten; ein Elitegegner explodiert grösser und meldet den Kern.
     */
    private void enemyDown(EventContext context) {
        GameEvent e = context.event();
        double shake = context.shake();
        var down = kind(e.amount());
        if (down.swarm() || down == EnemyKind.EGG) {
            swarmDown(context, down);
            return;
        }
        var kind = down;
        remains.scatterRemains(context, kind);
        camera.shake(
                (e.type() == GameEvent.Type.ELITE_DOWN
                                ? ELITE_DOWN_SHAKE_TRAUMA
                                : ENEMY_DOWN_SHAKE_TRAUMA)
                        * shake);
        feel.hitStop = Math.max(feel.hitStop, ENEMY_DOWN_HIT_STOP_SECONDS);
        if (e.type() == GameEvent.Type.ELITE_DOWN)
            hud.toast("ELITE ZERSTÖRT · +1 KERN", Pal.TEAL_5);
    }

    /** Schwarmgegner und Eier zerplatzen klein; ab dem Budget je Bild gar nicht mehr. */
    private void swarmDown(EventContext context, EnemyKind down) {
        double x = context.x(), y = context.y();
        double shake = context.shake();
        // Schwarmgegner zerplatzen klein, damit hundert Abschüsse lesbar bleiben
        if (budget.countSwarmDown() > SWARM_DOWN_LIMIT_COUNT) return;
        int color =
                switch (down) {
                    case GLOWFISH -> Pal.VIOLET_4;
                    case PRISM -> Pal.prism(feel.time + x * SWARM_PRISM_PHASE_PER_PX);
                    case SPITTER -> Pal.GREEN_4;
                    case LANCER -> Pal.TEAL_5;
                    case CRAB -> Pal.STEEL_5;
                    case FUSE -> Pal.RUST_6;
                    default -> Pal.RUST_4;
                };
        fx.burst(
                Effects.Kind.DEBRIS,
                x,
                y,
                budget.swarmDowns() <= SWARM_DENSE_DEBRIS_LIMIT_COUNT
                        ? SWARM_DENSE_DEBRIS_COUNT
                        : SWARM_SPARSE_DEBRIS_COUNT,
                SWARM_DEBRIS_SPEED_PX_PER_SECOND,
                -Math.PI / 2,
                SWARM_DEBRIS_SPREAD_RADIANS,
                color);
        if (budget.swarmDowns() <= SWARM_EXPLOSION_LIMIT_COUNT)
            fx.explosion(x, y, SWARM_EXPLOSION_RADIUS_PX, false);
        if (budget.swarmDowns() <= SWARM_SHAKE_LIMIT_COUNT)
            camera.shake(SWARM_DOWN_SHAKE_TRAUMA * shake);
    }

    /**
     * Reagiert auf den Sieg über einen Wächter. Zieht je Explosion drei Züge aus dem Zufallsstrom
     * (waagrechte Lage, senkrechte Lage, Radius) vor dem Aufruf; die Kaiserin bekommt zusätzlich
     * schillernde Ringe.
     */
    private void bossDown(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        var r = context.random();
        for (int i = 0; i < BOSS_EXPLOSION_COUNT; i++)
            fx.explosion(
                    x + r.nextInt(BOSS_EXPLOSION_RANGE_X_PX) - BOSS_EXPLOSION_HALF_RANGE_X_PX,
                    y + r.nextInt(BOSS_EXPLOSION_RANGE_Y_PX) - BOSS_EXPLOSION_HALF_RANGE_Y_PX,
                    BOSS_EXPLOSION_MIN_RADIUS_PX + r.nextInt(BOSS_EXPLOSION_RADIUS_RANGE_PX),
                    false);
        if ((int) e.amount() == EnemyKind.EMPRESS.ordinal())
            for (int i = 0; i < EMPRESS_RING_COUNT; i++)
                fx.ring(
                        x,
                        y,
                        EMPRESS_RING_START_PX,
                        EMPRESS_RING_END_PX + i * EMPRESS_RING_END_STEP_PX,
                        EMPRESS_RING_SECONDS + i * EMPRESS_RING_STEP_SECONDS,
                        Pal.prism(i / EMPRESS_RING_COUNT_D));
        fx.burst(
                Effects.Kind.DEBRIS,
                x,
                y,
                BOSS_DEBRIS_COUNT,
                BOSS_DEBRIS_SPEED_PX_PER_SECOND,
                -Math.PI / 2,
                BOSS_DEBRIS_SPREAD_RADIANS,
                Pal.STEEL_4);
        camera.shake(BOSS_DOWN_SHAKE_TRAUMA * context.shake());
        feel.slowMotion = BOSS_DOWN_SLOW_MOTION_SECONDS;
        feel.flash = BOSS_DOWN_FLASH_SHARE;
        feel.flashColor = Pal.WHITE;
        hud.banner(e.text().toUpperCase(), "BEZWUNGEN", Pal.RUST_6, BOSS_DOWN_BANNER_SECONDS);
    }

    /**
     * Liefert die Gegnerart zur Ordnungszahl, auf den gültigen Bereich geklemmt.
     *
     * @param ordinal Ordnungszahl aus dem Betrag des Ereignisses
     * @return Gegnerart
     */
    private static EnemyKind kind(double ordinal) {
        var kinds = EnemyKind.values();
        return kinds[(int) Math.max(0, Math.min(kinds.length - 1, ordinal))];
    }
}
