package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.domain.Enemy;
import ch.zhaw.abyss.ui.art.EnemyArt;
import ch.zhaw.abyss.ui.pixel.Sprite;

/**
 * Wählt Animation und Einzelbild eines Gegners aus Zustand, Tempo, Treffer und Grösse.
 *
 * <p>Muster: Pure Fabrication (aus {@link ActorPainter} gelöst).
 */
final class EnemyAnimator {
    private final SpriteBank bank;

    EnemyAnimator(SpriteBank bank) {
        this.bank = bank;
    }

    Sprite sprite(Enemy e) {
        var anims = e.size() > 1.2 ? bank.giant(e.kind()) : bank.enemy(e.kind());
        EnemyArt.Anim anim;
        switch (e.state()) {
            case WINDUP -> anim = EnemyArt.Anim.WINDUP;
            case STRIKE -> anim = EnemyArt.Anim.STRIKE;
            case RECOVER -> anim = EnemyArt.Anim.RECOVER;
            case STUNNED -> anim = EnemyArt.Anim.HURT;
            default -> anim = Math.abs(e.vx()) > 8 ? EnemyArt.Anim.MOVE : EnemyArt.Anim.IDLE;
        }
        if (e.hurtTime() > .06 && !e.kind().boss()) anim = EnemyArt.Anim.HURT;
        var frames = anims.get(anim);
        int index =
                (int)
                                (e.animationTime()
                                        * (anim == EnemyArt.Anim.MOVE
                                                ? 10
                                                : anim == EnemyArt.Anim.WINDUP ? 12 : 5))
                        % frames.size();
        var sprite = frames.get(index);
        return sprite;
    }
}
