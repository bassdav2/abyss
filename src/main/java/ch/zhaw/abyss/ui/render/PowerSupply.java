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
    private final HudRenderer hud;

    /** Stromversorgung im Raum: 0 bei Stromausfall, steigt nach dem Sichern wieder auf 1. */
    private double power = 1;

    PowerSupply(HudRenderer hud) {
        this.hud = hud;
    }

    static boolean blackout(GameRun run) {
        return run.room().condition() == RoomCondition.BLACKOUT
                && run.phase() == GameRun.Phase.RUNNING;
    }

    void reset(boolean dark) {
        power = dark ? 0 : 1;
    }

    void update(boolean dark, double dt) {
        if (!dark && power < 1) {
            if (power == 0) hud.toast("Strom wiederhergestellt", Pal.RUST_6);
            power = Math.min(1, power + dt * .7);
        }
    }

    double level(double t, boolean calm) {
        // Beim Wiederherstellen flackert das Licht, bevor es ruhig brennt.
        return power < 1 && power > 0 && !calm && Math.sin(t * 31) < -.3 ? power * .3 : power;
    }
}
