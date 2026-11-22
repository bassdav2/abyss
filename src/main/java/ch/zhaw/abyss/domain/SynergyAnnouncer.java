package ch.zhaw.abyss.domain;

import java.util.EnumSet;
import java.util.Set;

/**
 * Meldet jede vervollständigte Synergie der Figur genau einmal und merkt sich, welche gemeldet
 * sind.
 *
 * <p>Nicht zuständig für die Regel, wann eine Synergie vollständig ist ({@link Synergy}).
 *
 * <p>Muster: Information Expert (gemeldete Synergien), Mitspieler {@link Synergy}.
 */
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
     * Meldet jede neu vervollständigte Synergie genau einmal als {@code SYNERGY} mit ihrem Titel am
     * Ort der Figur, in Katalogreihenfolge. Gerufen nach jedem Kommando, das Upgrades ändern kann:
     * {@link GameRun#take}, {@link GameRun#acceptDeal} und {@link LevelUps#choose(Offer)}.
     */
    void announceNew() {
        for (var synergy : Synergy.activeIn(run.player.build.items))
            if (announced.add(synergy))
                run.emit(
                        new GameEvent(
                                GameEvent.Type.SYNERGY,
                                run.player.x,
                                run.player.y,
                                GameEvent.NO_AMOUNT,
                                synergy.title()));
    }

    /**
     * Merkt die schon vollständigen Synergien als gemeldet, ohne sie zu melden. Gerufen von {@link
     * GameRun#restore(RunCheckpoint, Set, Set, MetaBonus)} direkt nach dem Einsetzen der
     * gespeicherten Upgrades.
     */
    void markActive() {
        announced.addAll(Synergy.activeIn(run.player.build.items));
    }
}
