package ch.zhaw.abyss.domain;

/**
 * Erzeugt Geschosse und fügt sie unter den Obergrenzen des Raums ein, dazu das Paar feindlicher
 * Druckwellen am Boden.
 *
 * <p>Nicht zuständig für Flug und Treffer ({@link Ballistics}, {@link ProjectileHits}). Liest
 * Kennungszähler und Geschossliste bei jedem Aufruf aus dem Tauchgang und führt selbst den Zähler
 * der feindlichen Geschosse.
 *
 * <p>Muster: Creator (erzeugt Geschosse und trägt sie in die Geschossliste des Raums ein),
 * Mitspieler {@link Projectile}.
 */
final class ProjectileSpawner {
    /** Höchstzahl feindlicher Geschosse gleichzeitig; weitere verwirft {@link #shoot}. */
    static final int MAX_HOSTILE_SHOTS = 650;

    /**
     * Höchstzahl aller Geschosse gleichzeitig; darüber verwirft {@link #shoot} weitere Geschosse
     * der Figur.
     */
    private static final int MAX_SHOTS = 2400;

    /** Abstand der beiden Druckwellen von ihrem Ursprung beim Entstehen in Welteinheiten. */
    private static final int SHOCKWAVE_OFFSET = 70;

    /** Höhe der Druckwellen über dem Boden in Welteinheiten. */
    private static final int SHOCKWAVE_HEIGHT = 18;

    /** Radius einer Druckwelle in Welteinheiten. */
    private static final int SHOCKWAVE_RADIUS = 22;

    /** Lebensdauer einer Druckwelle in Sekunden. */
    private static final int SHOCKWAVE_LIFE_SECONDS = 4;

    /** Laufender Tauchgang mit Kennungszähler und Geschossliste. */
    private final GameRun run;

    /**
     * Anzahl feindlicher Geschosse in {@link GameRun#projectiles}, 0 bis {@value
     * #MAX_HOSTILE_SHOTS}; begrenzt das Sperrfeuer riesiger Schwärme. {@link #shoot} zählt hoch,
     * {@link Ballistics} zählt in jedem Schritt neu, {@link GameRun} setzt beim Raumeintritt und
     * beim Sichern des Raums auf 0.
     */
    int hostileShots;

    /**
     * Merkt sich den Tauchgang; liest beim Aufbau nichts aus ihm.
     *
     * @param run laufender Tauchgang
     */
    ProjectileSpawner(GameRun run) {
        this.run = run;
    }

    /**
     * Erzeugt ein Geschoss und fügt es in den Raum ein.
     *
     * <p>Bitgenau (V2): Die Kennung wird immer verbraucht, auch wenn das Geschoss wegen einer
     * Obergrenze verworfen wird. Der Aufrufer erhält dann ein Geschoss, das in keiner Liste steht;
     * er darf es weiter ausstatten, es fliegt aber nie.
     *
     * @param kind Art des Geschosses
     * @param friendly {@code true} für ein Geschoss der Figur
     * @param x Startposition, horizontal
     * @param y Startposition, vertikal
     * @param vx Geschwindigkeit in Welteinheiten je Sekunde, horizontal
     * @param vy Geschwindigkeit in Welteinheiten je Sekunde, vertikal
     * @param damage Schaden bei einem Treffer
     * @param radius Trefferradius in Welteinheiten
     * @param life Lebensdauer in Sekunden
     * @return das neue Geschoss, eingefügt oder verworfen
     */
    Projectile shoot(
            Projectile.Kind kind,
            boolean friendly,
            double x,
            double y,
            double vx,
            double vy,
            double damage,
            double radius,
            double life) {
        var projectile =
                new Projectile(run.nextId(), kind, friendly, x, y, vx, vy, damage, radius, life);
        // Riesige Schwärme dürfen den Raum nicht unbegrenzt mit Geschossen fluten.
        if (!friendly && hostileShots >= MAX_HOSTILE_SHOTS) return projectile;
        if (friendly && run.projectiles.size() >= MAX_SHOTS) return projectile;
        if (!friendly) hostileShots++;
        run.projectiles.add(projectile);
        return projectile;
    }

    /**
     * Schickt zwei feindliche Druckwellen am Boden los, eine nach links und eine nach rechts.
     * Verbraucht zwei Kennungen, zuerst für die linke Welle.
     *
     * @param x Ursprung, horizontal
     * @param damage Schaden je Welle
     * @param speed Tempo in Welteinheiten je Sekunde
     */
    void shockwaves(double x, double damage, double speed) {
        for (int side : new int[] {-1, 1})
            shoot(
                    Projectile.Kind.SHOCKWAVE,
                    false,
                    x + side * SHOCKWAVE_OFFSET,
                    WorldGeometry.FLOOR - SHOCKWAVE_HEIGHT,
                    side * speed,
                    0,
                    damage,
                    SHOCKWAVE_RADIUS,
                    SHOCKWAVE_LIFE_SECONDS);
    }
}
