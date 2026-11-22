package ch.zhaw.abyss.domain;

import java.util.EnumSet;
import java.util.Set;

/** Meldet jede vervollständigte Synergie der Figur genau einmal. */
final class SynergyAnnouncer {
    /** Tauchgang, dessen Figur die Upgrades trägt und der die Ereignisse annimmt. */
    private final GameRun run;

    /**
     * Synergien, die schon gemeldet sind; nach dem Fortsetzen gelten die bereits vollständigen als
     * gemeldet.
     */
    private final Set<Synergy> announced = EnumSet.noneOf(Synergy.class);

    /**
     * Legt nur den Verweis ab.
     *
     * @param run Tauchgang; beim Erzeugen ist die Figur noch nicht gesetzt
     */
    SynergyAnnouncer(GameRun run) {
        this.run = run;
    }

    /**
     * Meldet jede neu vervollständigte Synergie genau einmal als {@code SYNERGY} mit ihrem Titel.
     *
     * <p>Paketintern, weil {@link LevelUps} damit das Einlösen eines Level-Ups abschliesst. Der
     * Name stammt aus der früheren Bezeichnung «Resonanz».
     */
    void announceNew() {
        for (var synergy : Synergy.activeIn(run.player.items))
            if (announced.add(synergy))
                run.emit(
                        new GameEvent(
                                GameEvent.Type.SYNERGY,
                                run.player.x,
                                run.player.y,
                                GameEvent.NO_AMOUNT,
                                synergy.title()));
    }

    /** Merkt die schon vollständigen Synergien als gemeldet, ohne sie zu melden. */
    void markActive() {
        announced.addAll(Synergy.activeIn(run.player.items));
    }
}
