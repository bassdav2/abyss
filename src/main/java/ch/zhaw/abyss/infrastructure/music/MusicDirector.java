package ch.zhaw.abyss.infrastructure.music;

import ch.zhaw.abyss.domain.Enemy;
import ch.zhaw.abyss.domain.EnemyKind;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.RoomPlan;
import ch.zhaw.abyss.domain.Threat;

/**
 * Wählt als Musikregie aus dem Spielzustand Stück, Intensität, Dämpfung und Tempo.
 *
 * <p>Rein lesend und ohne Ton, daher ohne Ausgabegerät testbar. Die Stückkennungen kommen aus
 * {@link SongIds}, unter denen auch der Katalog {@link Scores} die Stücke führt.
 *
 * <p>Muster: Pure Fabrication (trennt die Wahl der Musik aus dem Spielzustand von Spiel und
 * Klangerzeugung), Mitspieler {@link GameRun}. Zustandslos.
 */
public final class MusicDirector {
    /**
     * Musikalische Anweisung für einen Bildschirmmoment.
     *
     * @param song Stückkennung
     * @param intensity 0 Ruhe bis 1 volle Besetzung
     * @param muffle Unterwasserdämpfung 0 bis 1
     * @param tempo Tempofaktor
     */
    public record Cue(String song, double intensity, double muffle, double tempo) {}

    /** Stückkennung je Sektion des Tauchgangs, Index ist {@link RoomPlan#sector()}. */
    private static final String[] SECTORS = {
        SongIds.HOLD, SongIds.ENGINE, SongIds.RESEARCH, SongIds.COMMAND
    };

    /** Dämpfung der Musik nach einer Niederlage (0 bis 1). */
    private static final double DEFEAT_MUFFLE = .85;

    /** Tempofaktor nach einer Niederlage. */
    private static final double DEFEAT_TEMPO_FACTOR = .97;

    /** Lebensanteil, unter dem die Musik zunehmend gedämpft wird. */
    private static final double LOW_HEALTH_SHARE = .35;

    /** Dämpfung bei null Leben; dazwischen wächst sie linear (0 bis 1). */
    private static final double LOW_HEALTH_MAX_MUFFLE = .5;

    /** Intensität in der ersten Bossphase; abgestimmt auf die Schichtschwellen der Partituren. */
    private static final double FIRST_BOSS_PHASE_INTENSITY = .62;

    /** Intensität in der zweiten Bossphase. */
    private static final double SECOND_BOSS_PHASE_INTENSITY = .82;

    /** Intensität ab der dritten Bossphase. */
    private static final double LAST_BOSS_PHASE_INTENSITY = .97;

    /** Index der letzten Bossphase mit eigener Intensität. */
    private static final int LAST_BOSS_PHASE = 2;

    /**
     * Intensität je Bossphase, Index ist die Phase bis {@link #LAST_BOSS_PHASE}; nie beschrieben.
     */
    private static final double[] BOSS_PHASE_INTENSITIES = {
        FIRST_BOSS_PHASE_INTENSITY, SECOND_BOSS_PHASE_INTENSITY, LAST_BOSS_PHASE_INTENSITY
    };

    /** Tempofaktor der rasenden Kaiserin. */
    private static final double FURY_TEMPO_FACTOR = 1.06;

    /** Intensität ausserhalb des laufenden Kampfs, etwa nach dem Räumen. */
    private static final double CLEARED_INTENSITY = .3;

    /** Intensität im laufenden Raum ohne lebende Gegner. */
    private static final double EMPTY_ROOM_INTENSITY = .45;

    /** Gegnerzahl, bei der die Kampfintensität voll ist. */
    private static final int FULL_SWARM_COUNT = 120;

    /** Gegnerzahl für volle Intensität, sobald die Eskalation läuft. */
    private static final int FULL_SWARM_ESCALATED_COUNT = 500;

    /** Grundintensität im Kampf mit mindestens einem Gegner. */
    private static final double COMBAT_BASE_INTENSITY = .5;

    /** Intensität, die der Schwarm über der Grundintensität höchstens dazugibt. */
    private static final double COMBAT_RANGE_INTENSITY = .5;

    /** Zuschlag auf die Intensität bei einer Bedrohung oder in einem Elite-Raum. */
    private static final double THREAT_BONUS_INTENSITY = .08;

    private MusicDirector() {}

    /**
     * Leitet die Anweisung für diesen Moment ab: Titel, Sieg und Niederlage zuerst, dann Dämpfung,
     * Stück, Intensität und Tempo.
     *
     * @param run laufender Tauchgang oder {@code null}
     * @param title Titel und Menüs ausserhalb eines Tauchgangs
     * @param overlay Dämpfung durch einen Bordsystem-Bildschirm über dem Spiel, 0 bis 1
     * @return passende Anweisung
     */
    public static Cue cue(GameRun run, boolean title, double overlay) {
        if (title || run == null) return new Cue(SongIds.TITLE, 1, 0, 1);
        var phase = run.view().phase();
        if (phase == GameRun.Phase.VICTORY) return new Cue(SongIds.ENDING, 1, 0, 1);
        var room = run.view().room();
        String sector = sector(room);
        if (phase == GameRun.Phase.DEFEAT)
            return new Cue(song(run, sector), 0, DEFEAT_MUFFLE, DEFEAT_TEMPO_FACTOR);
        double muffle = muffle(run, overlay);
        String song = song(run, sector);
        var boss = run.view().boss();
        if (boss != null && phase == GameRun.Phase.RUNNING)
            return new Cue(song, bossIntensity(boss), muffle, bossTempo(boss));
        return new Cue(song, roomIntensity(run, room, phase), muffle, 1);
    }

    /**
     * Stückkennung der Sektion; Sektionen ausserhalb der Liste nehmen die nächste Grenze.
     *
     * @param room aktueller Raum
     * @return Stückkennung der Sektion
     */
    private static String sector(RoomPlan room) {
        return SECTORS[Math.max(0, Math.min(SECTORS.length - 1, room.sector()))];
    }

    /**
     * Dämpfung durch einen Bildschirm über dem Spiel, unter {@link #LOW_HEALTH_SHARE} Leben
     * zusätzlich bis {@link #LOW_HEALTH_MAX_MUFFLE}; der grössere Wert gilt.
     *
     * @param run laufender Tauchgang
     * @param overlay Dämpfung durch den Bildschirm, wird auf 0 bis 1 begrenzt
     * @return Dämpfung 0 bis 1
     */
    private static double muffle(GameRun run, double overlay) {
        double muffle = Math.max(0, Math.min(1, overlay));
        var player = run.view().player();
        double health = player.maxHealth() > 0 ? player.health() / player.maxHealth() : 1;
        if (health < LOW_HEALTH_SHARE)
            muffle =
                    Math.max(
                            muffle,
                            (LOW_HEALTH_SHARE - health) / LOW_HEALTH_SHARE * LOW_HEALTH_MAX_MUFFLE);
        return muffle;
    }

    /**
     * Intensität im Bosskampf: voll bei Raserei, sonst je Bossphase.
     *
     * @param boss kämpfender Boss
     * @return Intensität 0 bis 1
     */
    private static double bossIntensity(Enemy boss) {
        return boss.furious() ? 1 : BOSS_PHASE_INTENSITIES[Math.min(LAST_BOSS_PHASE, boss.phase())];
    }

    /**
     * Tempofaktor im Bosskampf: nur die rasende Kaiserin treibt an.
     *
     * @param boss kämpfender Boss
     * @return Tempofaktor, 1 ist das notierte Tempo
     */
    private static double bossTempo(Enemy boss) {
        return boss.kind() == EnemyKind.EMPRESS && boss.furious() ? FURY_TEMPO_FACTOR : 1;
    }

    /**
     * Intensität ohne Bosskampf: voll in Ruheräumen, sonst nach dem Kampfgeschehen.
     *
     * @param run laufender Tauchgang
     * @param room aktueller Raum
     * @param phase Phase des Tauchgangs
     * @return Intensität 0 bis 1
     */
    private static double roomIntensity(GameRun run, RoomPlan room, GameRun.Phase phase) {
        return switch (room.kind()) {
            case CACHE, MERCHANT, SHRINE, WORKSHOP -> 1;
            default -> combat(run, phase);
        };
    }

    /**
     * Stückwahl: Bossstück im laufenden Bosskampf, sonst Ruheraum, Eskalation oder Sektion.
     *
     * @param run laufender Tauchgang
     * @param sector Stückkennung der Sektion
     * @return Stückkennung
     */
    private static String song(GameRun run, String sector) {
        var room = run.view().room();
        var boss = run.view().boss();
        if (boss != null && run.view().phase() == GameRun.Phase.RUNNING)
            return bossSong(boss.kind());
        return switch (room.kind()) {
            case CACHE, MERCHANT, SHRINE, WORKSHOP -> SongIds.HAVEN;
            case COMBAT, ELITE -> run.view().escalation() > 0 ? SongIds.ABYSS : sector;
            default -> sector;
        };
    }

    /**
     * Stück eines Bosses; Kaiserin und Lotse haben eigene Stücke.
     *
     * @param kind Art des Bosses
     * @return Stückkennung
     */
    private static String bossSong(EnemyKind kind) {
        return switch (kind) {
            case EMPRESS -> SongIds.EMPRESS;
            case CAPTAIN -> SongIds.CAPTAIN;
            default -> SongIds.BOSS;
        };
    }

    /**
     * Ruhe nach dem Raum, sonst wächst die Intensität logarithmisch mit dem Schwarm; Bosse zählen
     * nicht mit.
     *
     * @param run laufender Tauchgang
     * @param phase Phase des Tauchgangs
     * @return Intensität 0 bis 1
     */
    private static double combat(GameRun run, GameRun.Phase phase) {
        if (phase != GameRun.Phase.RUNNING) return CLEARED_INTENSITY;
        int alive = 0;
        for (Enemy enemy : run.view().enemies()) if (enemy.alive() && !enemy.kind().boss()) alive++;
        if (alive == 0) return EMPTY_ROOM_INTENSITY;
        double full = run.view().escalation() > 0 ? FULL_SWARM_ESCALATED_COUNT : FULL_SWARM_COUNT;
        double value =
                COMBAT_BASE_INTENSITY
                        + COMBAT_RANGE_INTENSITY
                                * Math.min(1, Math.log1p(alive) / Math.log1p(full));
        if (run.view().room().threat() != Threat.NONE
                || run.view().room().kind() == RoomPlan.Kind.ELITE) value += THREAT_BONUS_INTENSITY;
        return Math.min(1, value);
    }
}
