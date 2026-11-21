package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.RoomCondition;
import ch.zhaw.abyss.ui.art.Pal;

/**
 * Führt die Stromversorgung eines Raums im Stromausfall: dunkel beim Betreten, langsame Rückkehr
 * mit Meldung nach dem Sichern und Flackern des Lichts während der Rückkehr.
 *
 * <p>Muster: Pure Fabrication (aus {@link WorldRenderer} gelöst).
 */
final class PowerSupply {
    /** Volle Stromversorgung. */
    private static final int FULL_POWER = 1;

    /** Anstieg der Stromversorgung nach dem Sichern je Sekunde (Anteil von 1). */
    private static final double RESTORE_PER_SECOND = .7;

    /** Kreisfrequenz des Flackerns während der Rückkehr in Bogenmass je Sekunde. */
    private static final int FLICKER_RADIANS_PER_SECOND = 31;

    /** Sinuswert, unter dem das Licht beim Flackern einbricht. */
    private static final double FLICKER_DARK_THRESHOLD = -.3;

    /** Faktor auf die Stromversorgung, solange das Licht beim Flackern einbricht. */
    private static final double FLICKER_DIM_FACTOR = .3;

    private final HudRenderer hud;

    /** Stromversorgung im Raum: 0 bei Stromausfall, steigt nach dem Sichern wieder auf 1. */
    private double power = FULL_POWER;

    PowerSupply(HudRenderer hud) {
        this.hud = hud;
    }

    static boolean blackout(GameRun run) {
        return run.room().condition() == RoomCondition.BLACKOUT
                && run.phase() == GameRun.Phase.RUNNING;
    }

    void reset(boolean dark) {
        power = dark ? 0 : FULL_POWER;
    }

    void update(boolean dark, double dt) {
        if (!dark && power < FULL_POWER) {
            if (power == 0) hud.toast("Strom wiederhergestellt", Pal.RUST_6);
            power = Math.min(FULL_POWER, power + dt * RESTORE_PER_SECOND);
        }
    }

    double level(double t, boolean calm) {
        // Beim Wiederherstellen flackert das Licht, bevor es ruhig brennt.
        return power < FULL_POWER
                        && power > 0
                        && !calm
                        && Math.sin(t * FLICKER_RADIANS_PER_SECOND) < FLICKER_DARK_THRESHOLD
                ? power * FLICKER_DIM_FACTOR
                : power;
    }
}
