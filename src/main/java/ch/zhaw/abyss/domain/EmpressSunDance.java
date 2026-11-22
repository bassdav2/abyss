package ch.zhaw.abyss.domain;

/**
 * Sonnentanz der Prismenkaiserin: Strahlen drehen sich um sie. Unter ihr sind die Lücken am
 * langsamsten; wer mit der Drehung läuft, bleibt heil.
 *
 * <p>Zustandslos. Das eine, geteilte Exemplar hält {@link EmpressBrain}.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link BossAttack}, {@link EmpressBrain}.
 */
final class EmpressSunDance implements BossAttack {
    /** Ausholzeit in Sekunden ({@value}). */
    private static final double WINDUP_SECONDS = 1.3;

    /** Höhe der Körpermitte über dem Boden beim Tanz in Welteinheiten ({@value}). */
    private static final int DANCE_HEIGHT = 380;

    /** Flugtempo zum Tanzplatz in Welteinheiten je Sekunde ({@value}). */
    private static final int APPROACH_SPEED = 900;

    /** Angriffsdauer in der letzten Phase in Sekunden ({@value}). */
    private static final int FINAL_PHASE_STRIKE_SECONDS = 4;

    /** Angriffsdauer vor der letzten Phase in Sekunden ({@value}). */
    private static final double STRIKE_SECONDS = 3.4;

    /** Faktor je Schritt, mit dem die Kaiserin während des Tanzes ausgleitet ({@value}). */
    private static final double DRIFT_FACTOR_PER_STEP = .9;

    /** Anzahl der Strahlen in der ersten Phase; jede weitere Phase bringt einen dazu ({@value}). */
    private static final int BEAM_COUNT = 6;

    /** Drehtempo der Strahlen in Radiant je Sekunde in der ersten Phase ({@value}). */
    private static final double TURN_RADIANS_PER_SECOND = .55;

    /** Zusätzliches Drehtempo je weiterer Phase in Radiant je Sekunde ({@value}). */
    private static final double EXTRA_TURN_RADIANS_PER_SECOND_PER_PHASE = .15;

    /** Faktor auf das Drehtempo, wenn die Kaiserin rast ({@value}). */
    private static final double FURIOUS_TURN_FACTOR = 1.3;

    /** Zeit nach Angriffsbeginn in Sekunden, in der die Strahlen noch stehen und nicht schaden. */
    private static final double ARMING_SECONDS = .3;

    /** Beiwert des quadratischen Anteils der Drehung in Radiant je Quadratsekunde ({@value}). */
    private static final double TURN_ACCELERATION_TERM = .04;

    /** Länge eines Strahls in Welteinheiten ({@value}). */
    private static final int BEAM_LENGTH = 1250;

    /** Breite der Trefferzone eines scharfen Strahls in Welteinheiten ({@value}). */
    private static final int LIVE_BEAM_WIDTH = 26;

    /** Breite eines Strahls der Vorschau in Welteinheiten ({@value}). */
    private static final int PREVIEW_BEAM_WIDTH = 6;

    /** Wanderung des Farbtons in Umläufen des Farbkreises je Sekunde ({@value}). */
    private static final double HUE_TURNS_PER_SECOND = .1;

    /** Radius des Trefferkreises um die Körpermitte der Figur in Welteinheiten ({@value}). */
    private static final int TORSO_HIT_RADIUS = 18;

    /** Höhe des unteren Trefferkreises über den Füssen der Figur in Welteinheiten ({@value}). */
    private static final int LEG_PROBE_HEIGHT = 20;

    /** Radius des unteren Trefferkreises der Figur in Welteinheiten ({@value}). */
    private static final int LEG_HIT_RADIUS = 16;

    /** Tiefe des oberen Trefferkreises unter dem Scheitel der Figur in Welteinheiten ({@value}). */
    private static final int HEAD_PROBE_DEPTH = 16;

    /** Radius des oberen Trefferkreises der Figur in Welteinheiten ({@value}). */
    private static final int HEAD_HIT_RADIUS = 16;

    /** Schaden eines Strahls je Treffer vor Schadensfaktor und Raserei ({@value}). */
    private static final int BEAM_DAMAGE = 16;

    /** Erholungszeit in Sekunden ({@value}). */
    private static final double RECOVER_SECONDS = 1.5;

    /** Ausholzeit in Sekunden. */
    @Override
    public double windupSeconds(Enemy enemy) {
        return WINDUP_SECONDS;
    }

    /** Fliegt über die Raummitte auf Tanzhöhe und zeigt die Strahlen als stehende Vorschau. */
    @Override
    public void windup(BossBrain brain, Enemy enemy, GameRun run, double seconds) {
        double center = run.view().layout().width() / 2;
        Steering.flyTo(
                enemy,
                center,
                WorldGeometry.FLOOR - DANCE_HEIGHT + enemy.height / 2,
                APPROACH_SPEED);
        sunBeams(enemy, run, 0, false);
    }

    /** Angriffsdauer in Sekunden; länger in der letzten Phase. */
    @Override
    public double strikeSeconds(Enemy enemy) {
        return enemy.phase >= BossBrain.FINAL_PHASE ? FINAL_PHASE_STRIKE_SECONDS : STRIKE_SECONDS;
    }

    /** Gleitet aus und dreht die Strahlen mit der Uhr des Angriffs weiter. */
    @Override
    public void strike(
            BossBrain brain, Enemy enemy, GameRun run, double seconds, double clockBefore) {
        enemy.vx *= DRIFT_FACTOR_PER_STEP;
        enemy.vy *= DRIFT_FACTOR_PER_STEP;
        sunBeams(enemy, run, enemy.clock, true);
    }

    /**
     * Legt die Strahlen für diesen Schritt neu an (der Tauchgang leert sie jeden Schritt) und
     * prüft, ob ein scharfer Strahl die Figur trifft. Die Strahlen stehen gleichmässig verteilt um
     * die Kaiserin; ihre Drehung folgt der Drehrichtung in {@code aux} und wird mit der Zeit
     * schneller. Als Vorschau und in der Scharfzeit zu Beginn des Angriffs stehen sie still und
     * schaden nicht. Jeder scharfe Strahl, der einen der drei Trefferkreise der Figur berührt,
     * trifft für sich.
     *
     * @param enemy die Kaiserin
     * @param run laufender Tauchgang
     * @param time Uhr des Angriffs in Sekunden; 0 für die Vorschau
     * @param live {@code false} für die Vorschau im Ausholen, {@code true} im Angriff
     */
    private static void sunBeams(Enemy enemy, GameRun run, double time, boolean live) {
        int count = BEAM_COUNT + enemy.phase;
        double speed =
                (TURN_RADIANS_PER_SECOND + EXTRA_TURN_RADIANS_PER_SECOND_PER_PHASE * enemy.phase)
                        * (enemy.furious ? FURIOUS_TURN_FACTOR : 1);
        double start = live ? Math.max(0, time - ARMING_SECONDS) : 0;
        double base =
                enemy.aux * (start * speed + start * start * TURN_ACCELERATION_TERM)
                        + Math.PI / 2 / count;
        double length = BEAM_LENGTH, cx = enemy.x, cy = enemy.centerY();
        var player = run.player;
        for (int k = 0; k < count; k++) {
            double angle = base + k * Math.PI * 2 / count;
            var beam =
                    new Beam(
                            cx,
                            cy,
                            cx + Math.cos(angle) * length,
                            cy + Math.sin(angle) * length,
                            live ? LIVE_BEAM_WIDTH : PREVIEW_BEAM_WIDTH,
                            live && time > ARMING_SECONDS,
                            (k / (double) count + time * HUE_TURNS_PER_SECOND) % 1);
            run.beams.add(beam);
            if (beam.live()
                    && (beam.touches(player.x, player.centerY(), TORSO_HIT_RADIUS)
                            || beam.touches(player.x, player.y - LEG_PROBE_HEIGHT, LEG_HIT_RADIUS)
                            || beam.touches(
                                    player.x,
                                    player.y - player.height + HEAD_PROBE_DEPTH,
                                    HEAD_HIT_RADIUS)))
                run.combat.hurtPlayer(
                        BEAM_DAMAGE * EmpressBrain.power(enemy, run), cx, enemy, false);
        }
    }

    /** Erholungszeit in Sekunden. */
    @Override
    public double recoverSeconds(Enemy enemy) {
        return RECOVER_SECONDS;
    }
}
