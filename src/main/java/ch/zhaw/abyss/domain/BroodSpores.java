package ch.zhaw.abyss.domain;

/**
 * Leuchtsporen der Brutmutter ab dem zweiten Durchlauf: Ringe aus Prismageschossen aus dem Köder,
 * jeder Ring etwas verdreht und mit zwei Lücken zum Durchschlüpfen.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link BroodBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link BroodBrain}.
 */
final class BroodSpores implements BossAttack {
    /** Ausholzeit in Sekunden ({@value}). */
    private static final double WINDUP_SECONDS = .8;

    /** Angriffsdauer in Sekunden ({@value}). */
    private static final double STRIKE_SECONDS = 1.4;

    /** Abstand zwischen zwei Sporenringen in Sekunden ({@value}). */
    private static final double RING_INTERVAL_SECONDS = .45;

    /** Erholungszeit in Sekunden ({@value}). */
    private static final double RECOVER_SECONDS = .8;

    /** Anzahl Plätze je Ring, gleichmässig über den Vollkreis verteilt ({@value}). */
    private static final int RING_SLOT_COUNT = 14;

    /** Drehung des Rings je Sekunde der Angriffsuhr in Radiant ({@value}). */
    private static final double RING_TURN_RADIANS_PER_SECOND = 1.7;

    /** Abstand des Köders vor der Körpermitte in Welteinheiten ({@value}). */
    private static final int LURE_FORWARD_OFFSET = 60;

    /** Höhe des Köders über der Körperoberkante in Welteinheiten ({@value}). */
    private static final int LURE_HEIGHT_ABOVE_BODY = 10;

    /** Abstand der Lücken in Plätzen: Jeder so vielte Platz bleibt frei ({@value}). */
    private static final int GAP_SPACING_COUNT = 7;

    /** Erster freier Platz des Rings, gezählt ab 0 ({@value}). */
    private static final int FIRST_GAP_SLOT = 3;

    /** Tempo der Sporen in Welteinheiten je Sekunde ({@value}). */
    private static final int SPORE_SPEED = 210;

    /** Schaden einer Spore vor dem Schadensfaktor des Tauchgangs ({@value}). */
    private static final int SPORE_DAMAGE = 8;

    /** Radius einer Spore in Welteinheiten ({@value}). */
    private static final int SPORE_RADIUS = 8;

    /** Lebensdauer einer Spore in Sekunden ({@value}). */
    private static final int SPORE_LIFETIME_SECONDS = 5;

    /** Mittlerer Farbton der Sporen als Anteil des Farbkreises ({@value}). */
    private static final double SPORE_HUE = .45;

    /** Grösste Abweichung des Farbtons vom mittleren, je nach Flugrichtung ({@value}). */
    private static final double SPORE_HUE_SWING = .15;

    /** Ausholzeit in Sekunden. */
    @Override
    public double windupSeconds(Enemy enemy) {
        return WINDUP_SECONDS;
    }

    /** Angriffsdauer in Sekunden. */
    @Override
    public double strikeSeconds(Enemy enemy) {
        return STRIKE_SECONDS;
    }

    /**
     * Stösst einen Sporenring aus, wenn die Uhr des Angriffs eine Taktgrenze überschreitet.
     *
     * @param clockBefore Uhrstand in Sekunden vor dem Fortschreiben in diesem Schritt
     */
    @Override
    public void strike(
            BossBrain brain, Enemy enemy, GameRun run, double seconds, double clockBefore) {
        if (Math.floor(clockBefore / RING_INTERVAL_SECONDS)
                != Math.floor(enemy.clock / RING_INTERVAL_SECONDS)) sporeRing(enemy, run);
    }

    /** Erholungszeit in Sekunden. */
    @Override
    public double recoverSeconds(Enemy enemy) {
        return RECOVER_SECONDS;
    }

    /**
     * Stösst einen Ring aus Prismageschossen aus dem Köder: je besetztem Platz ein Geschoss und
     * eine Kennung, zwei gegenüberliegende Plätze bleiben frei. Der Ring ist um die Uhr des
     * Angriffs ({@code enemy.clock}) und um den Angriffszähler ({@code enemy.attacks}, je Angriff
     * ein Radiant) verdreht, sodass die Lücken von Ring zu Ring wandern.
     *
     * @param enemy gesteuerter Boss
     * @param run laufender Tauchgang
     */
    private static void sporeRing(Enemy enemy, GameRun run) {
        int count = RING_SLOT_COUNT;
        double offset = enemy.clock * RING_TURN_RADIANS_PER_SECOND + enemy.attacks;
        double lureX = enemy.x + enemy.facing * LURE_FORWARD_OFFSET,
                lureY = enemy.y - enemy.height - LURE_HEIGHT_ABOVE_BODY;
        for (int k = 0; k < count; k++) {
            if (k % GAP_SPACING_COUNT == FIRST_GAP_SLOT) continue;
            double angle = offset + k * Math.PI * 2 / count;
            var spore =
                    run.projectileSpawner.shoot(
                            Projectile.Kind.PRISM,
                            false,
                            lureX,
                            lureY,
                            Math.cos(angle) * SPORE_SPEED,
                            Math.sin(angle) * SPORE_SPEED,
                            SPORE_DAMAGE * run.scaling.enemyDamage(),
                            SPORE_RADIUS,
                            SPORE_LIFETIME_SECONDS);
            spore.hue = SPORE_HUE + SPORE_HUE_SWING * Math.sin(angle);
        }
    }
}
