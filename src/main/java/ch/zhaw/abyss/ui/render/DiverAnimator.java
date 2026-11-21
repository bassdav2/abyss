package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.application.Cosmetics;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.ui.art.DiverArt;
import ch.zhaw.abyss.ui.pixel.Sprite;

/**
 * Wählt Animation und Einzelbild der Spielfigur aus ihrem Zustand: Niederlage, Treffer, Ausweichen,
 * Hieb, Sprung, Lauf oder Stand.
 *
 * <p>Muster: Pure Fabrication (aus {@link ActorPainter} gelöst).
 */
final class DiverAnimator {
    private final SpriteBank bank;

    DiverAnimator(SpriteBank bank) {
        this.bank = bank;
    }

    Sprite sprite(GameRun run, Cosmetics look, double time) {
        var p = run.player();
        var anims = bank.diver(look, p.weapon(), p.diver());
        DiverArt.Anim anim;
        int index = 0;
        if (run.phase() == GameRun.Phase.DEFEAT) anim = DiverArt.Anim.DOWN;
        else if (p.hurtTime() > .08) {
            anim = DiverArt.Anim.HURT;
            index = p.hurtTime() > .17 ? 0 : 1;
        } else if (p.dashTime() > 0) {
            anim = DiverArt.Anim.DASH;
            index = ((int) (time * 20)) % 2;
        } else if (p.swing() != null) {
            var swing = p.swing();
            anim = DiverArt.of(swing.style());
            double t = p.swingTime();
            int count = anims.get(anim).size();
            index =
                    t < swing.windup()
                            ? 0
                            : t < swing.windup() + swing.active() ? 1 : Math.min(count - 1, 2);
        } else if (!p.grounded()) anim = p.vy() < 0 ? DiverArt.Anim.JUMP : DiverArt.Anim.FALL;
        else if (Math.abs(p.vx()) > 20) {
            anim = DiverArt.Anim.RUN;
            index = (int) (p.animationTime() * 14);
        } else {
            anim = DiverArt.Anim.IDLE;
            index = (int) (p.animationTime() * 4);
        }
        var frames = anims.get(anim);
        return frames.get(Math.floorMod(index, frames.size()));
    }
}
