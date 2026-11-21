package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.application.Cosmetics;
import ch.zhaw.abyss.domain.Enemy;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.Player;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.PixelFont;
import ch.zhaw.abyss.ui.pixel.Sprite;

/**
 * Zeichnet Figuren: Animationswahl aus dem Domänenzustand, Trefferblitze, Elite-Umrisse,
 * Zustandsanzeigen, Lebensbalken, Schild, Begleitdrohne und die Hiebspuren der Waffen.
 */
final class ActorPainter {
    private final EnemyPainter enemies;
    private final DiverAnimator diverAnimator;
    private final PlayerPainter players;
    private final SwingSmearPainter smears;
    private double time;
    private Cosmetics look = Cosmetics.DEFAULT;

    ActorPainter(Frame frame, Frame emissive, SpriteBank bank, PixelFont font) {
        this.enemies = new EnemyPainter(frame, emissive, new EnemyAnimator(bank), font);
        this.diverAnimator = new DiverAnimator(bank);
        this.players = new PlayerPainter(frame, emissive, diverAnimator);
        this.smears = new SwingSmearPainter(frame, emissive);
    }

    /**
     * @param time Animationszeit
     * @param look Aussehen der Spielfigur
     */
    void prepare(double time, Cosmetics look) {
        this.time = time;
        this.look = look;
    }

    /**
     * Leitet weiter an {@link EnemyPainter#draw}.
     *
     * @param e Gegner
     * @param camX linke Bildkante in Pixeln
     * @param camY senkrechter Kameraversatz in Pixeln
     */
    void drawEnemy(Enemy e, int camX, int camY) {
        enemies.draw(e, camX, camY, time);
    }

    /**
     * Leitet weiter an {@link EnemyPainter#affixColor}.
     *
     * @param e Gegner
     * @return Farbe seines Affixes ARGB
     */
    static int affixColor(Enemy e) {
        return EnemyPainter.affixColor(e);
    }

    /**
     * Leitet weiter an {@link DiverAnimator#sprite}.
     *
     * @param run laufender Tauchgang
     * @return aktuelles Einzelbild der Spielfigur
     */
    Sprite playerSprite(GameRun run) {
        return diverAnimator.sprite(run, look, time);
    }

    /**
     * Leitet weiter an {@link PlayerPainter#draw}.
     *
     * @param run laufender Tauchgang
     * @param camX linke Bildkante in Pixeln
     * @param camY senkrechter Kameraversatz in Pixeln
     */
    void drawPlayer(GameRun run, int camX, int camY) {
        players.draw(run, camX, camY, time, look);
    }

    /**
     * Leitet weiter an {@link SwingSmearPainter#draw}.
     *
     * @param p Spielfigur
     * @param camX linke Bildkante in Pixeln
     * @param camY senkrechter Kameraversatz in Pixeln
     */
    void drawSmear(Player p, int camX, int camY) {
        smears.draw(p, camX, camY);
    }
}
