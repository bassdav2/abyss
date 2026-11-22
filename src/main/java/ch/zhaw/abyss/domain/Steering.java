package ch.zhaw.abyss.domain;

/**
 * Bewegung eines Gegners relativ zur Figur: Tempo, Blickrichtung, Annähern, Abstand halten,
 * Anfliegen und Wandkontakt.
 *
 * <p>Nicht zuständig für Angriffe ({@link Strikes}). Zustandslos: nur statische Bausteine, die den
 * übergebenen Gegner verändern. Abstände und Lagen sind Welteinheiten.
 *
 * <p>Muster: Pure Fabrication (trennt die gemeinsamen Bewegungsbausteine von den Verhalten der
 * einzelnen Arten), Mitspieler {@link Brain}, {@link BossAttack}.
 */
final class Steering {
    /** Tempofaktor eines Elitegegners «Flink» ({@value}; 1 = unverändert). */
    private static final double SWIFT_SPEED_FACTOR = 1.4;

    /** Tempofaktor eines Bosses ab dem ersten Phasenwechsel ({@value}; 1 = unverändert). */
    private static final double ENRAGED_SPEED_FACTOR = 1.15;

    /** Höhenunterschied in Welteinheiten, ab dem ein Bodengegner der Figur nach unten folgt. */
    private static final int DROP_THROUGH_HEIGHT_GAP = 90;

    /** Dauer in Sekunden, für die der Gegner beim Nachfolgen durch den Steg fällt ({@value}). */
    private static final double DROP_THROUGH_SECONDS = .3;

    /** Anteil des Tempos, mit dem ein Gegner vor der zu nahen Figur zurückweicht ({@value}). */
    private static final double RETREAT_SPEED_FACTOR = .8;

    /** Abstand zum Flugziel in Welteinheiten, unter dem der Anflug abbremst ({@value}). */
    private static final int BRAKING_DISTANCE = 60;

    /** Anteil, um den sich das Flugtempo je Schritt (nicht je Sekunde) dem Wunschtempo nähert. */
    private static final double VELOCITY_BLEND_SHARE_PER_STEP = .08;

    /** Spielraum in Welteinheiten, innerhalb dessen ein Gegner als an der Wand gilt ({@value}). */
    private static final int WALL_TOLERANCE = 2;

    private Steering() {}

    /**
     * Rechnet das Tempo eines Gegners aus dem Grundtempo der Art, der Elite-Eigenschaft «Flink» und
     * dem Zuschlag für Bosse ab dem ersten Phasenwechsel, in dieser Faktorfolge.
     *
     * @param enemy Gegner, dessen Tempo gefragt ist
     * @return Tempo in Welteinheiten je Sekunde
     */
    static double speed(Enemy enemy) {
        return enemy.kind.speed
                * (enemy.affix == Affix.SWIFT ? SWIFT_SPEED_FACTOR : 1)
                * (enemy.enraged ? ENRAGED_SPEED_FACTOR : 1);
    }

    /**
     * Misst den waagrechten Abstand zur Figur.
     *
     * @param enemy Gegner, von dem aus gemessen wird
     * @param run laufender Tauchgang
     * @return Abstand in Welteinheiten; positiv, wenn die Figur rechts vom Gegner steht
     */
    static double dx(Enemy enemy, GameRun run) {
        return run.player.x - enemy.x;
    }

    /**
     * Misst den senkrechten Abstand der Fusspunkte von Gegner und Figur.
     *
     * @param enemy Gegner, von dem aus gemessen wird
     * @param run laufender Tauchgang
     * @return Abstand in Welteinheiten; positiv, wenn die Figur tiefer steht
     */
    static double dy(Enemy enemy, GameRun run) {
        return run.player.y - enemy.y;
    }

    /**
     * Dreht den Gegner zur Figur; steht sie genau über oder unter ihm, blickt er nach rechts.
     *
     * @param enemy Gegner, dessen Blickrichtung gesetzt wird
     * @param run laufender Tauchgang
     */
    static void face(Enemy enemy, GameRun run) {
        enemy.facing = run.player.x >= enemy.x ? 1 : -1;
    }

    /**
     * Läuft auf die Figur zu, bis der gewünschte Abstand erreicht ist. Dreht den Gegner zuerst zur
     * Figur und lässt ihn bei Bedarf durch den Steg fallen ({@link #followDown}).
     *
     * @param enemy Gegner, der sich annähert
     * @param run laufender Tauchgang
     * @param distance waagrechter Abstand in Welteinheiten, ab dem der Gegner stehen bleibt
     */
    static void close(Enemy enemy, GameRun run, double distance) {
        face(enemy, run);
        followDown(enemy, run);
        if (Math.abs(dx(enemy, run)) > distance) enemy.vx = enemy.facing * speed(enemy);
    }

    /**
     * Lässt einen Bodengegner durch den Steg fallen, wenn die Figur deutlich tiefer steht. Wirkt
     * nur, solange er auf einem Steg steht.
     *
     * @param enemy Gegner, der der Figur nach unten folgen soll
     * @param run laufender Tauchgang
     */
    static void followDown(Enemy enemy, GameRun run) {
        if (!enemy.flying()
                && enemy.platform != null
                && enemy.grounded
                && dy(enemy, run) > DROP_THROUGH_HEIGHT_GAP) enemy.dropTime = DROP_THROUGH_SECONDS;
    }

    /**
     * Hält einen Abstandskorridor zur Figur: läuft heran, wenn sie zu weit weg ist, und weicht
     * langsamer zurück, wenn sie zu nah ist. Dreht den Gegner zuerst zur Figur und lässt ihn bei
     * Bedarf durch den Steg fallen ({@link #followDown}).
     *
     * @param enemy Gegner, der den Abstand hält
     * @param run laufender Tauchgang
     * @param min waagrechter Abstand in Welteinheiten, unter dem der Gegner zurückweicht
     * @param max waagrechter Abstand in Welteinheiten, über dem der Gegner heranläuft
     */
    static void keepDistance(Enemy enemy, GameRun run, double min, double max) {
        face(enemy, run);
        followDown(enemy, run);
        double distance = Math.abs(dx(enemy, run));
        if (distance > max) enemy.vx = enemy.facing * speed(enemy);
        else if (distance < min) enemy.vx = -enemy.facing * speed(enemy) * RETREAT_SPEED_FACTOR;
    }

    /**
     * Fliegt weich auf eine Zielposition zu: Das Tempo nähert sich je Schritt um einen festen
     * Anteil dem Wunschtempo, das nahe am Ziel abnimmt. Die Glättung hängt nicht von der
     * Schrittweite ab.
     *
     * @param enemy fliegender Gegner
     * @param x Ziel waagrecht in Welteinheiten
     * @param y Ziel senkrecht in Welteinheiten
     * @param speed Wunschtempo fern vom Ziel in Welteinheiten je Sekunde
     */
    static void flyTo(Enemy enemy, double x, double y, double speed) {
        double offsetX = x - enemy.x, offsetY = y - enemy.y;
        double length = Math.max(1, Math.hypot(offsetX, offsetY));
        double scale = Math.min(1, length / BRAKING_DISTANCE);
        enemy.vx += (offsetX / length * speed * scale - enemy.vx) * VELOCITY_BLEND_SHARE_PER_STEP;
        enemy.vy += (offsetY / length * speed * scale - enemy.vy) * VELOCITY_BLEND_SHARE_PER_STEP;
    }

    /**
     * Prüft, ob der Gegner in Blickrichtung an einer Raumwand steht.
     *
     * @param enemy geprüfter Gegner
     * @param run laufender Tauchgang
     * @return {@code true}, wenn der Gegner an eine Raumwand stösst
     */
    static boolean atWall(Enemy enemy, GameRun run) {
        double min = RoomLayout.WALL + enemy.width / 2, max = run.view().layout().width() - min;
        return enemy.x <= min + WALL_TOLERANCE && enemy.facing < 0
                || enemy.x >= max - WALL_TOLERANCE && enemy.facing > 0;
    }
}
