package ch.zhaw.abyss.domain;

/**
 * Verhalten des Glimmfischs, eines fliegenden Schwarmgegners: schwimmt in Wellenlinien an die Figur
 * heran und schiesst dann blitzartig auf den Ort zu, an dem sie beim Ausholen stand.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EnemyBehaviors}.
 *
 * <p>Muster: Strategie (konkrete Strategie von {@link EnemyBehavior}) und Schablonenmethode
 * (konkrete Haken von {@link Brain}).
 */
final class GlowfishBrain extends Brain {
    /** Tempo der Wellenlinie in Radiant je Sekunde Animationszeit ({@value}). */
    private static final int WOBBLE_RADIANS_PER_SECOND = 5;

    /** Ausschlag der Wellenlinie nach oben und unten in Welteinheiten ({@value}). */
    private static final int WOBBLE_AMPLITUDE = 55;

    /**
     * Waagrechter Abstand zur Figur in Welteinheiten, auf den der Fisch von seiner Seite her
     * zusteuert ({@value}).
     */
    private static final int APPROACH_DISTANCE = 40;

    /** Abstand zur Mitte der Figur in Welteinheiten, unter dem der Fisch ausholt ({@value}). */
    private static final int ATTACK_RANGE = 110;

    /** Ausholzeit in Sekunden ({@value}). */
    private static final double WINDUP_SECONDS = .3;

    /** Dauer des Vorschnellens in Sekunden ({@value}). */
    private static final double STRIKE_SECONDS = .3;

    /** Faktor auf das Flugtempo beim Vorschnellen ({@value}; 1 = unverändert). */
    private static final double DART_SPEED_FACTOR = 2.5;

    /** Schaden der Berührung vor dem Schadensfaktor des Tauchgangs ({@value}). */
    private static final int CONTACT_DAMAGE = 6;

    /** Erholungszeit in Sekunden ({@value}). */
    private static final double RECOVER_SECONDS = .5;

    /** Kürzeste Abklingzeit bis zum nächsten Ausholen in Sekunden ({@value}). */
    private static final double BASE_COOLDOWN_SECONDS = .5;

    /**
     * Anzahl der Staffeln, auf die die Kennung die Abklingzeiten des Schwarms verteilt ({@value}).
     */
    private static final int COOLDOWN_STAGGER_COUNT = 3;

    /** Zuschlag auf die Abklingzeit je Staffel in Sekunden ({@value}). */
    private static final double COOLDOWN_STAGGER_SECONDS = .1;

    /**
     * Fliegt auf einen Punkt knapp vor der Figur zu, der mit der Animationszeit auf und ab
     * schwingt; die Kennung verschiebt die Welle je Fisch. Der Blick folgt danach der Flugrichtung.
     */
    @Override
    void approach(Enemy enemy, GameRun run, double seconds) {
        double wobble =
                Math.sin(enemy.animationTime * WOBBLE_RADIANS_PER_SECOND + enemy.id)
                        * WOBBLE_AMPLITUDE;
        Steering.flyTo(
                enemy,
                run.player.x - Math.signum(Steering.dx(enemy, run)) * APPROACH_DISTANCE,
                run.player.centerY() + wobble,
                Steering.speed(enemy));
        enemy.facing = enemy.vx >= 0 ? 1 : -1;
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
     * wurde; danach lenkt der Fisch nicht mehr.
     */
    @Override
    void strikeStart(Enemy enemy, GameRun run) {
        double angle = Math.atan2(enemy.targetY - enemy.centerY(), enemy.targetX - enemy.x);
        enemy.vx = Math.cos(angle) * Steering.speed(enemy) * DART_SPEED_FACTOR;
        enemy.vy = Math.sin(angle) * Steering.speed(enemy) * DART_SPEED_FACTOR;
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
     * Abklingzeit bis zum nächsten Ausholen in Sekunden; die Kennung staffelt sie, damit ein
     * Schwarm nicht im Gleichtakt angreift.
     */
    @Override
    double cooldown(Enemy enemy) {
        return BASE_COOLDOWN_SECONDS
                + (enemy.id % COOLDOWN_STAGGER_COUNT) * COOLDOWN_STAGGER_SECONDS;
    }
}
