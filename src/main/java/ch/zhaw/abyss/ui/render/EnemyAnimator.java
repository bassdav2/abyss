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
    /**
     * Grösse, ab der ein Gegner die Grafik in Kolossgrösse bekommt; trennt die Kolossgrösse 1.45 in
     * GameRun.
     */
    private static final double GIANT_SIZE_THRESHOLD = 1.2;

    /** Tempo, ab dem ein Gegner die Laufanimation zeigt, in Welteinheiten je Sekunde. */
    private static final int MOVE_MIN_SPEED = 8;

    /**
     * Treffernachwirkung, ab der ein gewöhnlicher Gegner die Trefferanimation zeigt, in Sekunden.
     */
    private static final double HURT_ANIMATION_MIN_SECONDS = .06;

    /** Bildrate der Laufanimation in Bildern je Sekunde. */
    private static final int MOVE_FRAMES_PER_SECOND = 10;

    /** Bildrate der Ausholanimation in Bildern je Sekunde. */
    private static final int WINDUP_FRAMES_PER_SECOND = 12;

    /** Bildrate aller übrigen Animationen in Bildern je Sekunde. */
    private static final int OTHER_FRAMES_PER_SECOND = 5;

    private final SpriteBank bank;

    /**
     * Merkt sich die Ablage der gemalten Grafiken.
     *
     * @param bank Ablage der Gegnergrafiken
     */
    EnemyAnimator(SpriteBank bank) {
        this.bank = bank;
    }

    /**
     * Wählt das Einzelbild eines Gegners: Animation nach Zustand und Tempo, bei frischem Treffer
     * die Trefferanimation (nicht bei Bossen), Bild nach Animationszeit und Bildrate.
     *
     * @param e Gegner
     * @return aktuelles Einzelbild, in Kolossgrösse ab Grösse {@value #GIANT_SIZE_THRESHOLD}
     */
    Sprite sprite(Enemy e) {
        var anims = e.size() > GIANT_SIZE_THRESHOLD ? bank.giant(e.kind()) : bank.enemy(e.kind());
        EnemyArt.Anim anim;
        switch (e.state()) {
            case WINDUP -> anim = EnemyArt.Anim.WINDUP;
            case STRIKE -> anim = EnemyArt.Anim.STRIKE;
            case RECOVER -> anim = EnemyArt.Anim.RECOVER;
            case STUNNED -> anim = EnemyArt.Anim.HURT;
            default ->
                    anim =
                            Math.abs(e.vx()) > MOVE_MIN_SPEED
                                    ? EnemyArt.Anim.MOVE
                                    : EnemyArt.Anim.IDLE;
        }
        if (e.hurtTime() > HURT_ANIMATION_MIN_SECONDS && !e.kind().boss())
            anim = EnemyArt.Anim.HURT;
        var frames = anims.get(anim);
        int index =
                (int)
                                (e.animationTime()
                                        * (anim == EnemyArt.Anim.MOVE
                                                ? MOVE_FRAMES_PER_SECOND
                                                : anim == EnemyArt.Anim.WINDUP
                                                        ? WINDUP_FRAMES_PER_SECOND
                                                        : OTHER_FRAMES_PER_SECOND))
                        % frames.size();
        var sprite = frames.get(index);
        return sprite;
    }
}
