package ch.zhaw.abyss.ui.render;

import static ch.zhaw.abyss.ui.render.WorldUnits.toPixels;

import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.Projectile;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.art.PropArt;
import ch.zhaw.abyss.ui.art.RoomArt;
import ch.zhaw.abyss.ui.pixel.Argb;
import ch.zhaw.abyss.ui.pixel.Frame;

/**
 * Zeichnet die Geschosse aller Arten; Blitzbogen, Druckwelle und Torpedo erzeugen dabei Effekte,
 * das Aussehen der übrigen Arten liefert {@link ProjectileLook}.
 *
 * <p>Muster: Pure Fabrication (aus {@link WorldRenderer} gelöst).
 */
final class ProjectilePainter {
    /** Anzahl der Funkenäste eines Blitzbogens je Bild. */
    private static final int ARC_SPARK_COUNT = 4;

    /** Spannweite, aus der das Ende eines Funkenasts gezogen wird, in Pixeln (Zuggrenze). */
    private static final int ARC_SPARK_SPAN_PX = 13;

    /** Versatz, der die gezogene Spannweite um die Mitte legt, in Pixeln. */
    private static final int ARC_SPARK_REACH_PX = 6;

    /** Leuchtstärke eines Funkenasts. */
    private static final int ARC_SPARK_GLOW_INTENSITY = 1;

    /** Radius des weissen Kerns des Blitzbogens in Pixeln. */
    private static final int ARC_CORE_RADIUS_PX = 3;

    /** Radius des Leuchtens um den Blitzbogen in Pixeln. */
    private static final int ARC_GLOW_RADIUS_PX = 9;

    /** Leuchtstärke um den Blitzbogen. */
    private static final int ARC_GLOW_INTENSITY = 1;

    /** Höhe über dem Boden, ab der eine Druckwelle als Sprungwelle gilt, in Welteinheiten. */
    private static final int JUMP_SHOCKWAVE_HEIGHT = 80;

    /** Wie weit eine Sprungwelle unter ihrem Mittelpunkt steht, in Pixeln. */
    private static final int JUMP_SHOCKWAVE_DROP_PX = 4;

    /** Anzahl der Spalten einer Druckwelle. */
    private static final int SHOCKWAVE_COLUMNS = 7;

    /** Höhe der höchsten Spalte einer Druckwelle in Pixeln. */
    private static final int SHOCKWAVE_PEAK_HEIGHT_PX = 8;

    /** Index der höchsten Spalte einer Druckwelle. */
    private static final int SHOCKWAVE_PEAK_COLUMN = 3;

    /** Leuchtstärke einer Druckwelle. */
    private static final double SHOCKWAVE_GLOW_INTENSITY = .8;

    /** Wahrscheinlichkeit je Bild, dass eine Druckwelle Staub aufwirbelt. */
    private static final double SHOCKWAVE_DUST_CHANCE = .5;

    /** Staubteilchen je Wirbel vor dem Effektbudget. */
    private static final int SHOCKWAVE_DUST_COUNT = 1;

    /** Grundtempo des Staubs in Pixeln je Sekunde. */
    private static final int SHOCKWAVE_DUST_SPEED_PX_PER_SECOND = 30;

    /** Streuung des Staubs in Bogenmass. */
    private static final int SHOCKWAVE_DUST_SPREAD_RADIANS = 1;

    /** Stärke der Leuchtgrafik des Torpedos. */
    private static final int TORPEDO_GLOW_INTENSITY = 1;

    /** Wahrscheinlichkeit je Bild, dass ein Torpedo eine Blase ausstösst. */
    private static final double TORPEDO_BUBBLE_CHANCE = .6;

    /** Abstand der Blasen hinter dem Torpedo in Pixeln. */
    private static final int TORPEDO_TAIL_OFFSET_PX = 5;

    /** Blasen je Ausstoss vor dem Effektbudget. */
    private static final int TORPEDO_BUBBLE_COUNT = 1;

    /** Grundtempo der Blasen in Pixeln je Sekunde. */
    private static final int TORPEDO_BUBBLE_SPEED_PX_PER_SECOND = 20;

    /** Streuung der Blasen in Bogenmass. */
    private static final int TORPEDO_BUBBLE_SPREAD_RADIANS = 1;

    /** Grundlebenszeit eines Nachbilds in Sekunden; die Domäne verlängert spätere Nachbilder. */
    private static final double AFTERIMAGE_LIFETIME_SECONDS = .55;

    /** Abstand der Füsse des Nachbilds unter seinem Mittelpunkt in Pixeln. */
    private static final int AFTERIMAGE_FOOT_OFFSET_PX = 17;

    /** Deckkraft eines frischen Nachbilds. */
    private static final double AFTERIMAGE_ALPHA = .5;

    /** Radius des Leuchtens um ein Nachbild in Pixeln. */
    private static final int AFTERIMAGE_GLOW_RADIUS_PX = 10;

    /** Leuchtstärke eines frischen Nachbilds. */
    private static final double AFTERIMAGE_GLOW_INTENSITY = .5;

    private final Frame frame;
    private final Frame emissive;
    private final Effects fx;
    private final ActorPainter actors;
    private final ProjectileLook look;

    /**
     * @param canvas Zeichenfläche des Renderers; Farb- und Leuchtebene werden geteilt
     * @param fx Effekte des Renderers; liefert den Zufallsstrom und nimmt Staub und Blasen auf
     * @param actors Figurenzeichner; liefert das Bild der Figur für die Nachbilder
     */
    ProjectilePainter(WorldCanvas canvas, Effects fx, ActorPainter actors) {
        this.frame = canvas.frame();
        this.emissive = canvas.emissive();
        this.fx = fx;
        this.actors = actors;
        this.look = new ProjectileLook(canvas);
    }

    /**
     * Zeichnet ein Geschoss nach seiner Art, ohne Sichtbarkeitsprüfung.
     *
     * <p>Zieht Zufall aus {@code Effects.random}: ARC zwei Züge je Funkenast, SHOCKWAVE und TORPEDO
     * je einen Zug je Bild und bei Erfolg die Züge von {@link Effects#burst}. Die übrigen Arten
     * zeichnet {@link ProjectileLook} ohne Zufall.
     *
     * @param q Geschoss mit Lage und Tempo in Welteinheiten
     * @param run Tauchgang; gebraucht für das Figurenbild der Nachbilder
     * @param view Kameraversatz und Uhr dieses Bildes
     */
    void draw(Projectile q, GameRun run, FrameView view) {
        int camX = view.camX(), camY = view.camY();
        int x = toPixels(q.x()) - camX, y = toPixels(q.y()) + camY;
        boolean right = q.vx() >= 0;
        switch (q.kind()) {
            case BOLT -> look.drawBolt(q, x, y);
            case DRONE_SHOT -> look.drawDroneShot(x, y, right);
            case PRISM -> look.drawPrism(q, x, y, view);
            case LANCE -> look.drawLance(q, x, y);
            case GLOB -> look.drawGlob(x, y);
            case MISSILE -> look.drawMissile(q, x, y);
            case PLASMA -> look.drawPlasma(q, x, y, view);
            case BLADE -> look.drawBlade(q, x, y, right);
            case ARC -> drawArc(x, y);
            case SHOCKWAVE -> drawShockwave(q, x, y, right, camY);
            case HARPOON, ENEMY_HARPOON -> look.drawHarpoon(q, x, y, right);
            case TORPEDO -> drawTorpedo(q, x, y, right);
            case MINE -> look.drawMine(q, x, y, view);
            case ACID -> look.drawAcid(x, y);
            case CRYO -> look.drawCryo(x, y);
            case AFTERIMAGE -> drawAfterimage(q, run, x, y);
        }
    }

    /**
     * Blitzbogen: {@value #ARC_SPARK_COUNT} Funkenäste mit je zwei Zügen aus {@code Effects.random}
     * für ihr Ende, dazu weisser Kern und Leuchten.
     *
     * @param x Lage im Bild in Pixeln
     * @param y Lage im Bild in Pixeln
     */
    private void drawArc(int x, int y) {
        var r = fx.random();
        for (int k = 0; k < ARC_SPARK_COUNT; k++) {
            int ex = x + r.nextInt(ARC_SPARK_SPAN_PX) - ARC_SPARK_REACH_PX,
                    ey = y + r.nextInt(ARC_SPARK_SPAN_PX) - ARC_SPARK_REACH_PX;
            frame.line(x, y, ex, ey, Pal.TEAL_6);
            emissive.lineAdd(x, y, ex, ey, Pal.TEAL_5, ARC_SPARK_GLOW_INTENSITY);
        }
        frame.disc(x, y, ARC_CORE_RADIUS_PX, Pal.WHITE);
        emissive.glow(x, y, ARC_GLOW_RADIUS_PX, Pal.TEAL_5, ARC_GLOW_INTENSITY);
    }

    /**
     * Druckwelle: Spalten, die zur Laufrichtung hin abfallen; wirbelt mit einem Zug je Bild Staub
     * auf.
     *
     * @param q Druckwelle
     * @param x Lage im Bild in Pixeln
     * @param y Lage im Bild in Pixeln
     * @param right läuft nach rechts
     * @param camY senkrechter Kameraversatz in Pixeln
     */
    private void drawShockwave(Projectile q, int x, int y, boolean right, int camY) {
        int color = q.friendly() ? Pal.TEAL_5 : Pal.RUST_5;
        // Druckwellen in Sprunghöhe laufen über dem Boden.
        int floor =
                q.y() < GameRun.FLOOR - JUMP_SHOCKWAVE_HEIGHT
                        ? y + JUMP_SHOCKWAVE_DROP_PX
                        : RoomArt.FLOOR + camY;
        for (int k = 0; k < SHOCKWAVE_COLUMNS; k++) {
            int h = SHOCKWAVE_PEAK_HEIGHT_PX - Math.abs(k - SHOCKWAVE_PEAK_COLUMN) * 2;
            int xx = x + (right ? -k : k);
            for (int yy = 0; yy < h; yy++) {
                frame.pixel(xx, floor - 1 - yy, yy == h - 1 ? Pal.WHITE : color);
                emissive.add(xx, floor - 1 - yy, color, SHOCKWAVE_GLOW_INTENSITY);
            }
        }
        if (fx.random().nextDouble() < SHOCKWAVE_DUST_CHANCE)
            fx.burst(
                    Effects.Kind.DUST,
                    toPixels(q.x()),
                    RoomArt.FLOOR - 1,
                    SHOCKWAVE_DUST_COUNT,
                    SHOCKWAVE_DUST_SPEED_PX_PER_SECOND,
                    -Math.PI / 2,
                    SHOCKWAVE_DUST_SPREAD_RADIANS,
                    Pal.STEEL_6);
    }

    /**
     * Torpedo in Flugrichtung gedreht; stösst mit einem Zug je Bild Blasen aus.
     *
     * @param q Torpedo
     * @param x Lage im Bild in Pixeln
     * @param y Lage im Bild in Pixeln
     * @param right fliegt nach rechts
     */
    private void drawTorpedo(Projectile q, int x, int y, boolean right) {
        var sprite = PropArt.small("torpedo");
        double angle = Math.atan2(q.vy(), q.vx());
        frame.draw(sprite, x, y, Math.cos(angle) < 0);
        emissive.drawAdd(sprite.glow(), x, y, Math.cos(angle) < 0, TORPEDO_GLOW_INTENSITY);
        if (fx.random().nextDouble() < TORPEDO_BUBBLE_CHANCE)
            fx.burst(
                    Effects.Kind.BUBBLE,
                    toPixels(q.x()) - (right ? TORPEDO_TAIL_OFFSET_PX : -TORPEDO_TAIL_OFFSET_PX),
                    toPixels(q.y()),
                    TORPEDO_BUBBLE_COUNT,
                    TORPEDO_BUBBLE_SPEED_PX_PER_SECOND,
                    right ? Math.PI : 0,
                    TORPEDO_BUBBLE_SPREAD_RADIANS,
                    Pal.TEAL_6);
    }

    /**
     * Nachbild der Figur, das über seine Grundlebenszeit verblasst.
     *
     * @param q Nachbild; sein Alter in Sekunden bestimmt die Deckkraft
     * @param run Tauchgang mit der Figur
     * @param x Lage im Bild in Pixeln
     * @param y Lage im Bild in Pixeln
     */
    private void drawAfterimage(Projectile q, GameRun run, int x, int y) {
        var sprite = actors.playerSprite(run);
        double a = Math.max(0, 1 - q.age() / AFTERIMAGE_LIFETIME_SECONDS);
        frame.silhouette(
                sprite,
                x,
                y + AFTERIMAGE_FOOT_OFFSET_PX,
                run.view().player().facing() < 0,
                Argb.alpha(Pal.VIOLET_4, AFTERIMAGE_ALPHA * a));
        emissive.glow(x, y, AFTERIMAGE_GLOW_RADIUS_PX, Pal.VIOLET_4, AFTERIMAGE_GLOW_INTENSITY * a);
    }
}
