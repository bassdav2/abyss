package ch.zhaw.abyss.domain;

import java.util.List;
import java.util.Map;

/**
 * Spielstand eines Raumeingangs, nicht eine beliebige Kampfmomentaufnahme. Alle Werte gelten
 * unmittelbar beim Betreten des Raums, vor dessen Belohnungen.
 *
 * <p>Muster: Memento, Urheber {@link GameRun}, Verwahrer {@code application.SaveKeeper}.
 *
 * <p>Die Anwendung liest daraus nur {@link #diver()}, um Waffenauswahl und Verstärkungen des
 * Profils zu bestimmen; alle übrigen Werte deutet allein {@link GameRun} beim Wiederherstellen.
 * Öffentliches Record, weil {@code infrastructure.CheckpointCodec} jede Komponente auf die Datei
 * abbildet.
 *
 * @param seed Seed der Route
 * @param cycle Durchlauf, ab 0
 * @param pressure Schwierigkeit, 0 bis {@value RunSetup#MAX_PRESSURE}
 * @param depth Raumposition, ab 0
 * @param branch gewählter Abzweig dieses Raums
 * @param diver Klasse
 * @param weapon Waffe
 * @param weaponLevel Waffenstufe aus der Werkstatt
 * @param module Fähigkeit
 * @param explorer Entdeckermodus
 * @param health Leben
 * @param energy Energie
 * @param salvage Schrott
 * @param repairKits Medkits
 * @param items Upgrades mit Stufen
 * @param kills Abschüsse des Tauchgangs
 * @param elapsed Tauchzeit in Sekunden
 * @param route gewählte Abzweige bis einschliesslich dieses Raums
 * @param cores im Tauchgang gesammelte Kerne
 * @param reviveUsed Notfallkapsel bereits verbraucht
 * @param rushStacks Stufen des Tiefenrauschs
 * @param healthPenalty dauerhaft geopfertes Leben aus Schreinen
 * @param bonusHealth dauerhaftes Zusatzleben aus Freischaltungen
 * @param level Level
 * @param xp XP zum nächsten Level
 * @param pendingLevelUps offene Level-Ups
 */
public record RunCheckpoint(
        long seed,
        int cycle,
        int pressure,
        int depth,
        int branch,
        DiverClass diver,
        Weapon weapon,
        int weaponLevel,
        ActiveModule module,
        boolean explorer,
        double health,
        double energy,
        int salvage,
        int repairKits,
        Map<Item, Integer> items,
        int kills,
        double elapsed,
        List<Integer> route,
        int cores,
        boolean reviveUsed,
        int rushStacks,
        double healthPenalty,
        double bonusHealth,
        int level,
        double xp,
        int pendingLevelUps) {
    /** Kopiert Upgrades und Route unveränderlich. */
    public RunCheckpoint {
        items = Map.copyOf(items);
        route = List.copyOf(route);
    }
}
