package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.application.Cosmetics;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.ui.art.DiverArt;
import ch.zhaw.abyss.ui.pixel.Sprite;

/**
 * Wählt Animation und Einzelbild der Spielfigur aus ihrem Zustand: Niederlage, Treffer, Ausweichen,
 * Hieb, Sprung, Lauf oder Stand.
 */
final class DiverAnimator {
    /** Treffernachwirkung, ab der die Figur die Trefferanimation zeigt, in Sekunden. */
    private static final double HURT_ANIMATION_MIN_SECONDS = .08;

    /** Treffernachwirkung, ab der das erste Trefferbild gilt, in Sekunden. */
    private static final double HURT_FIRST_FRAME_MIN_SECONDS = .17;

    /** Bildrate der Ausweichanimation in Bildern je Sekunde. */
    private static final int DASH_FRAMES_PER_SECOND = 20;

    /** Index des letzten Bilds eines Hiebs (Ausklang). */
    private static final int SWING_RECOVERY_FRAME_INDEX = 2;

    /** Tempo, ab dem die Figur die Laufanimation zeigt, in Welteinheiten je Sekunde. */
    private static final int RUN_MIN_SPEED = 20;

    /** Bildrate der Laufanimation in Bildern je Sekunde. */
    private static final int RUN_FRAMES_PER_SECOND = 14;

    /**
     * Bildrate der Standanimation in Bildern je Sekunde, aus {@link
     * DiverArt#IDLE_FRAMES_PER_SECOND}.
     */
    private static final int IDLE_FRAMES_PER_SECOND = DiverArt.IDLE_FRAMES_PER_SECOND;

    private final SpriteBank bank;

    /**
     * Merkt sich die Ablage der gemalten Grafiken.
     *
     * @param bank Ablage der Figurgrafiken
     */
    DiverAnimator(SpriteBank bank) {
        this.bank = bank;
    }

    /**
     * Wählt das Einzelbild der Spielfigur in dieser Rangfolge: Niederlage, Treffer, Ausweichen,
     * Hieb, Sprung oder Fall, Lauf, Stand.
     *
     * @param run laufender Tauchgang
     * @param look Aussehen der Spielfigur
     * @param time Animationszeit in Sekunden für das Ausweichen
     * @return aktuelles Einzelbild
     */
    Sprite sprite(GameRun run, Cosmetics look, double time) {
        var p = run.view().player();
        var anims = bank.diver(look, p.build().weapon(), p.build().diver());
        DiverArt.Anim anim;
        int index = 0;
        if (run.view().phase() == GameRun.Phase.DEFEAT) anim = DiverArt.Anim.DOWN;
        else if (p.hurtTime() > HURT_ANIMATION_MIN_SECONDS) {
            anim = DiverArt.Anim.HURT;
            index = p.hurtTime() > HURT_FIRST_FRAME_MIN_SECONDS ? 0 : 1;
        } else if (p.moves().dashTime() > 0) {
            anim = DiverArt.Anim.DASH;
            index = ((int) (time * DASH_FRAMES_PER_SECOND)) % 2;
        } else if (p.melee().swing() != null) {
            var swing = p.melee().swing();
            anim = DiverArt.of(swing.style());
            double t = p.melee().swingTime();
            int count = anims.get(anim).size();
            index =
                    t < swing.windup()
                            ? 0
                            : t < swing.windup() + swing.active()
                                    ? 1
                                    : Math.min(count - 1, SWING_RECOVERY_FRAME_INDEX);
        } else if (!p.grounded()) anim = p.vy() < 0 ? DiverArt.Anim.JUMP : DiverArt.Anim.FALL;
        else if (Math.abs(p.vx()) > RUN_MIN_SPEED) {
            anim = DiverArt.Anim.RUN;
            index = (int) (p.animationTime() * RUN_FRAMES_PER_SECOND);
        } else {
            anim = DiverArt.Anim.IDLE;
            index = (int) (p.animationTime() * IDLE_FRAMES_PER_SECOND);
        }
        var frames = anims.get(anim);
        return frames.get(Math.floorMod(index, frames.size()));
    }
}
