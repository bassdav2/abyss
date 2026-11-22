package ch.zhaw.abyss.domain;

/**
 * Verhalten der Nanodrohne, eines fliegenden Schwarmgegners: kreist im Pulk über der Figur und
 * stürzt sich einzeln auf den Ort herab, an dem sie beim Ausholen stand.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie von {@link EnemyBehavior}) und Schablonenmethode
 * (konkrete Haken von {@link Brain}).
 */
final class NanodroneBrain extends Brain {
    /**
     * Winkelversatz auf der Umlaufbahn je Kennung in Radiant ({@value}); verteilt den Pulk
     * gleichmässig auf der Bahn.
     */
    private static final double ORBIT_SPACING_RADIANS = 1.713;

    /** Umlauftempo in Radiant je Sekunde Animationszeit ({@value}). */
    private static final double ORBIT_RADIANS_PER_SECOND = 1.4;

    /** Halbe Breite der Umlaufbahn in Welteinheiten ({@value}). */
    private static final int ORBIT_HALF_WIDTH = 170;

    /** Höhe der Bahnmitte über der Mitte der Figur in Welteinheiten ({@value}). */
    private static final int ORBIT_HEIGHT_ABOVE_PLAYER = 90;

    /** Halbe Höhe der Umlaufbahn in Welteinheiten ({@value}). */
    private static final int ORBIT_HALF_HEIGHT = 70;

    /** Abstand zur Mitte der Figur in Welteinheiten, unter dem die Drohne ausholt ({@value}). */
    private static final int ATTACK_RANGE = 260;

    /** Ausholzeit in Sekunden ({@value}). */
    private static final double WINDUP_SECONDS = .38;

    /** Dauer des Sturzflugs in Sekunden ({@value}). */
    private static final double STRIKE_SECONDS = .34;

    /** Faktor auf das Flugtempo im Sturzflug ({@value}; 1 = unverändert). */
    private static final double DIVE_SPEED_FACTOR = 2.7;

    /** Schaden der Berührung vor dem Schadensfaktor des Tauchgangs ({@value}). */
    private static final int CONTACT_DAMAGE = 8;

    /** Erholungszeit in Sekunden ({@value}). */
    private static final double RECOVER_SECONDS = .6;

    /** Kürzeste Abklingzeit bis zum nächsten Ausholen in Sekunden ({@value}). */
    private static final double BASE_COOLDOWN_SECONDS = 1.1;

    /**
     * Anzahl der Staffeln, auf die die Kennung die Abklingzeiten des Schwarms verteilt ({@value}).
     */
    private static final int COOLDOWN_STAGGER_COUNT = 5;

    /** Zuschlag auf die Abklingzeit je Staffel in Sekunden ({@value}). */
    private static final double COOLDOWN_STAGGER_SECONDS = .22;

    /**
     * Fliegt ihren Platz auf der Umlaufbahn über der Figur an; der Platz wandert mit der
     * Animationszeit, die Kennung legt den Versatz fest. Danach blickt die Drohne zur Figur.
     */
    @Override
    void approach(Enemy enemy, GameRun run, double seconds) {
        double angle =
                enemy.id * ORBIT_SPACING_RADIANS + enemy.animationTime * ORBIT_RADIANS_PER_SECOND;
        double orbitX = run.player.x + Math.cos(angle) * ORBIT_HALF_WIDTH;
        double orbitY =
                run.player.centerY()
                        - ORBIT_HEIGHT_ABOVE_PLAYER
                        + Math.sin(angle) * ORBIT_HALF_HEIGHT;
        Steering.flyTo(enemy, orbitX, orbitY, Steering.speed(enemy));
        Steering.face(enemy, run);
    }

    /** Holt aus, sobald die Mitte der Figur nah genug ist. */
    @Override
    boolean ready(Enemy enemy, GameRun run) {
        return Math.hypot(Steering.dx(enemy, run), run.player.centerY() - enemy.centerY())
                < ATTACK_RANGE;
    }

    /** Ausholzeit in Sekunden. */
    @Override
    double windupTime(Enemy enemy) {
        return WINDUP_SECONDS;
    }

    /** Angriffsdauer in Sekunden. */
    @Override
    double strikeTime(Enemy enemy) {
        return STRIKE_SECONDS;
    }

    /**
     * Setzt zu Beginn des Angriffs das Tempo geradlinig auf das Ziel, das beim Ausholen gemerkt
     * wurde; danach lenkt die Drohne nicht mehr.
     */
    @Override
    void strikeStart(Enemy enemy, GameRun run) {
        double angle = Math.atan2(enemy.targetY - enemy.centerY(), enemy.targetX - enemy.x);
        enemy.vx = Math.cos(angle) * Steering.speed(enemy) * DIVE_SPEED_FACTOR;
        enemy.vy = Math.sin(angle) * Steering.speed(enemy) * DIVE_SPEED_FACTOR;
    }

    /** Prüft jeden Schritt den einmaligen Schaden bei Berührung. */
    @Override
    void strike(Enemy enemy, GameRun run, double seconds) {
        Strikes.contact(enemy, run, CONTACT_DAMAGE);
    }

    /** Erholungszeit in Sekunden. */
    @Override
    double recoverTime(Enemy enemy) {
        return RECOVER_SECONDS;
    }

    /**
     * Abklingzeit bis zum nächsten Ausholen in Sekunden; die Kennung staffelt sie, damit sich die
     * Drohnen nacheinander herabstürzen.
     */
    @Override
    double cooldown(Enemy enemy) {
        return BASE_COOLDOWN_SECONDS
                + (enemy.id % COOLDOWN_STAGGER_COUNT) * COOLDOWN_STAGGER_SECONDS;
    }
}
