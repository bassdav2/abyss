package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.domain.EnemyKind;
import ch.zhaw.abyss.domain.GameEvent;
import ch.zhaw.abyss.ui.art.Pal;

import java.util.Map;

/**
 * Rückmeldung auf Abschüsse: Trümmer, Schleim, Explosionen, Wackeln und Meldungen für Gegner, Elite
 * und Wächter; Schwarmabschüsse bleiben im Effektbudget pro Bild ({@link EffectBudget}).
 *
 * <p>Muster: Strategie (konkrete Strategien je Ereignisart als Methodenverweise), Kontext {@link
 * EventEffects}, Schnittstelle {@link EventReaction}. Zustandslos.
 */
final class KillFeedback {
    /**
     * Farbe des Rauchs zerstörter Maschinen; derselbe Wert wie der Lüftungsrauch in {@link
     * RoomFeedback}.
     */
    private static final int SMOKE_COLOR = 0xFF3A3434;

    /** Explosionsradius beim Abschuss eines Elitegegners in Pixeln. */
    private static final int ELITE_EXPLOSION_RADIUS_PX = 18;

    /** Explosionsradius beim Abschuss eines gewöhnlichen Gegners in Pixeln. */
    private static final int ENEMY_EXPLOSION_RADIUS_PX = 9;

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

    private final Effects fx;
    private final Camera camera;
    private final HudRenderer hud;
    private final ScreenFeel feel;
    private final EffectBudget budget;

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
        scatterRemains(context, kind);
        camera.shake(
                (e.type() == GameEvent.Type.ELITE_DOWN
                                ? ELITE_DOWN_SHAKE_TRAUMA
                                : ENEMY_DOWN_SHAKE_TRAUMA)
                        * shake);
        feel.hitStop = Math.max(feel.hitStop, ENEMY_DOWN_HIT_STOP_SECONDS);
        if (e.type() == GameEvent.Type.ELITE_DOWN)
            hud.toast("ELITE ZERSTÖRT · +1 KERN", Pal.TEAL_5);
    }

    /**
     * Lässt einen Gegner ausserhalb des Schwarms zerfliessen (organische Arten) oder mit Trümmern,
     * Rauch und Explosion zerbersten; ein Elitegegner explodiert grösser.
     */
    private void scatterRemains(EventContext context, EnemyKind kind) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        boolean organic =
                kind == EnemyKind.JELLY
                        || kind == EnemyKind.EEL
                        || kind == EnemyKind.BROOD
                        || kind == EnemyKind.HIVE
                        || kind == EnemyKind.EMPRESS;
        if (organic) {
            fx.burst(
                    Effects.Kind.GOO,
                    x,
                    y,
                    22,
                    150,
                    -Math.PI / 2,
                    2.6,
                    kind == EnemyKind.JELLY ? Pal.VIOLET_4 : Pal.TEAL_4);
            fx.burst(Effects.Kind.BUBBLE, x, y, 14, 50, -Math.PI / 2, 2, Pal.TEAL_6);
        } else {
            fx.burst(Effects.Kind.DEBRIS, x, y, 16, 170, -Math.PI / 2, 2.6, Pal.STEEL_4);
            fx.burst(Effects.Kind.DEBRIS, x, y, 8, 150, -Math.PI / 2, 2.6, Pal.RUST_3);
            fx.burst(Effects.Kind.SMOKE, x, y, 8, 30, -Math.PI / 2, 2, SMOKE_COLOR);
            fx.explosion(
                    x,
                    y,
                    e.type() == GameEvent.Type.ELITE_DOWN
                            ? ELITE_EXPLOSION_RADIUS_PX
                            : ENEMY_EXPLOSION_RADIUS_PX,
                    false);
        }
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
                budget.swarmDowns() <= SWARM_DENSE_DEBRIS_LIMIT_COUNT ? 6 : 3,
                120,
                -Math.PI / 2,
                2.6,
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
                fx.ring(x, y, 3, 40 + i * 18, .6 + i * .08, Pal.prism(i / EMPRESS_RING_COUNT_D));
        fx.burst(Effects.Kind.DEBRIS, x, y, 40, 220, -Math.PI / 2, 3, Pal.STEEL_4);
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
