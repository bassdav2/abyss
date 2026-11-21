package ch.zhaw.abyss.application;

import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.RoomGenerator;

import java.util.Set;

/**
 * Was die Bedingung eines Erfolgs lesen darf: Tauchgang, verbuchtes Profil und die lebende Menge
 * der erreichten Erfolge.
 *
 * <p>Je Prüfung neu gebaut; die Bedingungen ({@link AchievementCondition}) lesen nur über ihn.
 *
 * @param run laufender oder beendeter Tauchgang
 * @param profile Profil nach Verbuchung des Fortschritts
 * @param earned bisher und in diesem Durchgang erreichte Erfolge; nicht kopiert
 */
record AchievementContext(GameRun run, Profile profile, Set<Achievement> earned) {
    boolean victory() {
        return run.phase() == GameRun.Phase.VICTORY;
    }

    int roomsPassed() {
        return run.cycle() > 0 || victory()
                ? RoomGenerator.ROOM_COUNT
                : run.phase() == GameRun.Phase.ROOM_CLEARED
                        ? run.room().depth() + 1
                        : run.room().depth();
    }

    Set<Item> items() {
        return run.player().items().keySet();
    }
}
