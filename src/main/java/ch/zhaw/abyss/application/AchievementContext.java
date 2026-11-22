package ch.zhaw.abyss.application;

import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.RoomGenerator;
import ch.zhaw.abyss.domain.RunView;

import java.util.Set;

/**
 * Was die Bedingung eines Erfolgs lesen darf: Tauchgang, verbuchtes Profil und die lebende Menge
 * der erreichten Erfolge.
 *
 * <p>Je Prüfung neu gebaut; die Bedingungen ({@link AchievementCondition}) lesen nur über ihn.
 * Abgeleitete Werte werden erst bei Bedarf aus dem Tauchgang gelesen. Die Menge {@code earned} wird
 * nicht kopiert: {@link Achievement#ALL_CLASSES} sieht so die Siege, die im selben Durchgang
 * dazukommen.
 *
 * @param run Leseseite des laufenden oder beendeten Tauchgangs
 * @param profile Profil nach Verbuchung des Fortschritts
 * @param earned bisher und in diesem Durchgang erreichte Erfolge; nicht kopiert
 */
record AchievementContext(RunView run, Profile profile, Set<Achievement> earned) {
    /**
     * Prüft, ob der Tauchgang gewonnen ist.
     *
     * @return {@code true} in der Phase {@code VICTORY}
     */
    boolean victory() {
        return run.phase() == GameRun.Phase.VICTORY;
    }

    /**
     * Zählt die geschafften Räume: alle nach einem Sieg oder ab dem zweiten Durchlauf, sonst die
     * Raumnummer, mit dem aktuellen Raum, wenn er gesichert ist.
     *
     * @return geschaffte Räume 0 bis {@link RoomGenerator#ROOM_COUNT}
     */
    int roomsPassed() {
        return run.cycle() > 0 || victory()
                ? RoomGenerator.ROOM_COUNT
                : run.phase() == GameRun.Phase.ROOM_CLEARED
                        ? run.room().depth() + 1
                        : run.room().depth();
    }

    /**
     * Liefert die getragenen Upgrades.
     *
     * @return Upgrades des Tauchgangs; die Folge wechselt je Programmstart
     */
    Set<Item> items() {
        return run.player().build().items().keySet();
    }
}
