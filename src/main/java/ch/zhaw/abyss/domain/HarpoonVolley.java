package ch.zhaw.abyss.domain;

/**
 * Fernschuss eines Schlags: bestimmt Abschusspunkt, Zielhilfe und Anzahl und feuert eine Salve
 * Harpunen; bei der Plasmawaffe übernimmt {@link PlasmaVolley}.
 *
 * <p>Muster: Pure Fabrication (aus {@link Arsenal} gelöst), Mitspieler {@link PlasmaVolley}.
 */
final class HarpoonVolley {
    /** Abstand des Abschusspunkts vor der Figur in Welteinheiten ({@value}). */
    private static final int MUZZLE_OFFSET_X = 40;

    /** Höhe des Abschusspunkts über dem Fusspunkt der Figur in Welteinheiten ({@value}). */
    private static final int MUZZLE_HEIGHT = 62;

    /** Winkel zwischen benachbarten Harpunen in Radiant ({@value}). */
    private static final double FAN_STEP_RADIANS = .12;

    /** Tempo einer Harpune in Einheiten pro Sekunde ({@value}). */
    private static final int HARPOON_SPEED = 1150;

    /** Schadenszuschlag je Stufe des Zielsuchers als Anteil ({@value}). */
    private static final double HOMING_DAMAGE_PER_STACK_SHARE = .2;

    /** Trefferradius einer Harpune in Welteinheiten ({@value}). */
    private static final int HARPOON_RADIUS = 12;

    /** Lebensdauer einer Harpune in Sekunden ({@value}). */
    private static final double HARPOON_LIFE_SECONDS = 1.1;

    /** Durchschlag der Harpune im dritten Schlag ohne Klingenwelle ({@value}). */
    private static final int HEAVY_PIERCE_COUNT = 3;

    /** Durchschlag der Harpune sonst ohne Klingenwelle ({@value}). */
    private static final int BASE_PIERCE_COUNT = 1;

    /** Grösster waagrechter Zielabstand der Zielhilfe in Welteinheiten ({@value}). */
    private static final int AIM_RANGE = 900;

    /** Kleinster waagrechter Zielabstand der Zielhilfe in Welteinheiten ({@value}). */
    private static final int AIM_MIN_DISTANCE = 20;

    /** Grösster Neigungswinkel der Zielhilfe in Radiant, rund 35 Grad ({@value}). */
    private static final double AIM_MAX_ANGLE_RADIANS = .62;

    private final GameRun run;
    private final PlasmaVolley plasmaVolley;

    /**
     * Merkt sich Tauchgang und Plasmasalve; Figur und Gegner werden bei jedem Schuss neu gelesen.
     *
     * @param run laufender Tauchgang
     * @param plasmaVolley Salve der Plasmawaffe
     */
    HarpoonVolley(GameRun run, PlasmaVolley plasmaVolley) {
        this.run = run;
        this.plasmaVolley = plasmaVolley;
    }

    /**
     * Feuert die Salve des laufenden Fernschlags: bestimmt Abschusspunkt, Zielwinkel und Zahl der
     * Geschosse und übergibt bei der Plasmawaffe an {@link PlasmaVolley}; sonst feuert sie Harpunen
     * als Fächer, setzt den Vorstoss der Figur und meldet den Schuss. Verbraucht je Geschoss eine
     * Kennung.
     *
     * @param swing laufender Schlag; liefert Schaden, Rückstoss und Vorstoss
     */
    void fire(Swing swing) {
        var p = run.player;
        double originX = p.x + p.facing * MUZZLE_OFFSET_X, originY = p.y - MUZZLE_HEIGHT;
        double aim = aimAssist(originX, originY);
        int count = 1 + p.build.stats.extraProjectiles();
        if (p.build.weapon == Weapon.PLASMA) {
            plasmaVolley.fire(swing, originX, originY, aim, count);
            return;
        }
        for (int i = 0; i < count; i++) {
            double angle = aim + (i - (count - 1) / 2.0) * FAN_STEP_RADIANS;
            var harpoon =
                    run.projectileSpawner.shoot(
                            Projectile.Kind.HARPOON,
                            true,
                            originX,
                            originY,
                            p.facing * Math.cos(angle) * HARPOON_SPEED,
                            Math.sin(angle) * HARPOON_SPEED,
                            swing.damage()
                                    * (1
                                            + HOMING_DAMAGE_PER_STACK_SHARE
                                                    * p.build.stacks(Item.HOMING)),
                            HARPOON_RADIUS,
                            HARPOON_LIFE_SECONDS);
            harpoon.pierce =
                    (p.melee.swingIndex == ComboAttack.THIRD_SWING_INDEX
                                    ? HEAVY_PIERCE_COUNT
                                    : BASE_PIERCE_COUNT)
                            + p.build.stacks(Item.BLADE_WAVE);
            harpoon.knockback = swing.knockback();
            harpoon.homing = p.build.stacks(Item.HOMING) > 0;
        }
        p.moves.lungeVelocity = p.facing * swing.lunge() * ComboAttack.LUNGE_SPEED_FACTOR;
        run.emit(GameEvent.at(GameEvent.Type.HARPOON, originX, originY));
    }

    /**
     * Zielhilfe für Fernwaffen: neigt den Schuss bis 35 Grad zum nächsten Gegner in Blickrichtung.
     *
     * @param originX x-Lage des Abschusspunkts in Welteinheiten
     * @param originY y-Lage des Abschusspunkts in Welteinheiten
     * @return vertikaler Winkel in Radiant, positiv nach unten; 0 ohne Ziel
     */
    private double aimAssist(double originX, double originY) {
        var p = run.player;
        Enemy best = null;
        double bestDistance = AIM_RANGE;
        for (var e : run.enemies) {
            if (!e.alive() || e.untargetable()) continue;
            double dx = (e.x - originX) * p.facing;
            if (dx < AIM_MIN_DISTANCE || dx > AIM_RANGE) continue;
            double dy = e.centerY() - originY;
            if (Math.abs(Math.atan2(dy, dx)) > AIM_MAX_ANGLE_RADIANS) continue;
            if (dx < bestDistance) {
                bestDistance = dx;
                best = e;
            }
        }
        if (best == null) return 0;
        return Math.atan2(best.centerY() - originY, (best.x - originX) * p.facing);
    }
}
