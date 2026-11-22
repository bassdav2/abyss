package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.application.Cosmetics;
import ch.zhaw.abyss.domain.Enemy;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.Player;
import ch.zhaw.abyss.ui.pixel.Frame;
import ch.zhaw.abyss.ui.pixel.PixelFont;
import ch.zhaw.abyss.ui.pixel.Sprite;

/**
 * Hält Animationszeit und Aussehen der Spielfigur eines Bildes und reicht das Zeichnen der Akteure
 * mit diesem Bildzustand an die zuständigen Zeichner weiter.
 *
 * <p>Nicht zuständig für das Zeichnen selbst. {@link WorldRenderer} setzt den Bildzustand mit
 * {@link #prepare} in seinem {@code update} und seinem {@code render}; {@link ProjectilePainter}
 * und {@link ActorEmitters} lesen über {@link #playerSprite} dasselbe Einzelbild der Figur.
 *
 * <p>Muster: Fassade, Mitspieler {@link EnemyPainter}, {@link PlayerPainter}, {@link
 * SwingSmearPainter}, {@link DiverAnimator}.
 */
final class ActorPainter {
    private final EnemyPainter enemies;
    private final DiverAnimator diverAnimator;
    private final PlayerPainter players;
    private final SwingSmearPainter smears;

    /** Animationszeit des Bildes in Sekunden, gesetzt von {@link #prepare}. */
    private double time;

    private Cosmetics look = Cosmetics.DEFAULT;

    /**
     * Baut die Zeichner der Akteure; beide Animatoren teilen sich die Grafiken der Ablage.
     *
     * @param frame Farbebene
     * @param emissive Leuchtebene
     * @param bank Ablage der gemalten Grafiken
     * @param font Schrift für das Ausrufezeichen beim Ausholen
     */
    ActorPainter(Frame frame, Frame emissive, SpriteBank bank, PixelFont font) {
        this.enemies = new EnemyPainter(frame, emissive, new EnemyAnimator(bank), font);
        this.diverAnimator = new DiverAnimator(bank);
        this.players = new PlayerPainter(frame, emissive, diverAnimator);
        this.smears = new SwingSmearPainter(frame, emissive);
    }

    /**
     * Merkt sich Zeit und Aussehen für die folgenden Zeichenaufrufe des Bildes.
     *
     * @param time Animationszeit in Sekunden
     * @param look Aussehen der Spielfigur
     */
    void prepare(double time, Cosmetics look) {
        this.time = time;
        this.look = look;
    }

    /**
     * Zeichnet einen Gegner mit der Animationszeit dieses Bildes. Siehe {@link EnemyPainter#draw}.
     *
     * @param e Gegner
     * @param camX linke Bildkante in Pixeln
     * @param camY senkrechter Kameraversatz in Pixeln
     */
    void drawEnemy(Enemy e, int camX, int camY) {
        enemies.draw(e, camX, camY, time);
    }

    /**
     * Liefert das Einzelbild der Spielfigur zu Zeit und Aussehen dieses Bildes. Siehe {@link
     * DiverAnimator#sprite}.
     *
     * @param run laufender Tauchgang
     * @return aktuelles Einzelbild der Spielfigur
     */
    Sprite playerSprite(GameRun run) {
        return diverAnimator.sprite(run, look, time);
    }

    /**
     * Zeichnet die Spielfigur mit Zeit und Aussehen dieses Bildes. Siehe {@link
     * PlayerPainter#draw}.
     *
     * @param run laufender Tauchgang
     * @param camX linke Bildkante in Pixeln
     * @param camY senkrechter Kameraversatz in Pixeln
     */
    void drawPlayer(GameRun run, int camX, int camY) {
        players.draw(run, camX, camY, time, look);
    }

    /**
     * Zeichnet die Klingen des Kreiselmessers auf ihrer Bahn um die Figur. Siehe {@link
     * PlayerPainter#drawOrbitals}.
     *
     * @param run laufender Tauchgang mit den Lagen der Klingen
     * @param view Kamera und Uhr dieses Bildes
     */
    void drawOrbitals(GameRun run, FrameView view) {
        players.drawOrbitals(run, view);
    }

    /**
     * Zeichnet die Hiebspur der Nahkampfwaffe der Spielfigur. Siehe {@link SwingSmearPainter#draw}.
     *
     * @param p Spielfigur
     * @param camX linke Bildkante in Pixeln
     * @param camY senkrechter Kameraversatz in Pixeln
     */
    void drawSmear(Player p, int camX, int camY) {
        smears.draw(p, camX, camY);
    }
}
