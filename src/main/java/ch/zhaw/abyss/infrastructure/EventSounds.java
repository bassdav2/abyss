package ch.zhaw.abyss.infrastructure;

import ch.zhaw.abyss.domain.GameEvent;

/**
 * Ordnet jedem Domänenereignis den Namen seines Klangs zu.
 *
 * <p>Der äussere {@code switch} hat kein {@code default}: Eine neue Ereignisart bricht die
 * Übersetzung, bis sie einen Klang hat. Vier Arten hängen zusätzlich am Text des Ereignisses.
 * {@code "BURN"} und {@code "ALARM"} sind Enum-Namen der Domäne; ein Brandtreffer ab Stufe 2
 * ({@code "BURN#2"}) spielt deshalb «hit».
 *
 * <p>Muster: Pure Fabrication (trennt die Zuordnung Ereignis zu Klangname vom Ansteuern des
 * Bordaudios in {@link AudioSystem}). Zustandslos.
 */
final class EventSounds {
    private EventSounds() {}

    /**
     * Klangname zu einem Ereignis. Der Zweig {@code SPAWN} mit Text {@code "swarm"} ist heute
     * unerreicht (die Domäne sendet den Text nie) und bleibt.
     *
     * @param event Domänenereignis
     * @return Name aus der Klangbank oder {@code null} für «kein Klang»
     */
    static String soundFor(GameEvent event) {
        return switch (event.type()) {
            case SWING -> "swing";
            case HIT -> "BURN".equals(event.text()) ? null : "hit";
            case CRIT -> "crit";
            case PLAYER_HIT -> "hurt";
            case SHIELD_HIT, BLOCK -> "block";
            case ENEMY_DOWN -> "down";
            case ELITE_DOWN, BOSS_DOWN -> "explosion";
            case DASH -> "dash";
            case JUMP, AIR_JUMP -> "jump";
            case LAND -> "land";
            case PULSE, SHIELD, SONAR, OVERDRIVE -> "pulse";
            case ARC, CHAIN, SHOCK -> "zap";
            case SHOT, TORPEDO, FLAME -> "shot";
            case HARPOON -> "harpoon";
            case EXPLOSION, SLAM -> "explosion";
            case FREEZE -> "freeze";
            case DRONE -> "spawn";
            case SPAWN -> "swarm".equals(event.text()) ? null : "spawn";
            case LEVEL_UP -> "upgrade";
            case NOVA -> "explosion";
            case TELEGRAPH, REINFORCEMENTS -> "warning";
            case ROOM_CLEAR -> "clear";
            case UPGRADE, WEAPON, HEAL, SUPPLY, PURCHASE, SYNERGY -> "upgrade";
            case CURSE -> "curse";
            case DEFEAT -> "defeat";
            case VICTORY -> "victory";
            case REVIVE, BOSS_PHASE -> "roar";
            case BOSS_INTRO -> "roar";
            case CRATE_BREAK -> "crate";
            case PICKUP -> "pickup";
            case CORE -> "core";
            case DOOR -> "door";
            case THREAT, ESCALATION -> "warning";
            case EVOLUTION -> "victory";
            case CONDITION -> "ALARM".equals(event.text()) ? "warning" : "down";
            case MACHINE -> machineSound(event.text());
        };
    }

    /**
     * Klangname zum Text eines Maschinenereignisses. Unbekannte Texte, auch die tatsächlich
     * gesendeten {@code "ORDER"}, {@code "CONSOLE"} und {@code "TRIAL:…"}, spielen «pulse».
     *
     * @param text Text des Ereignisses
     * @return Name aus der Klangbank
     */
    private static String machineSound(String text) {
        return switch (text) {
            case "VENT" -> "jump";
            case "LASER" -> "zap";
            case "STEAM" -> "explosion";
            case "ESCAPE", "FLEE" -> "dash";
            case "CAUGHT" -> "core";
            case "SEALED" -> "clear";
            case "LIST_WARN" -> "warning";
            case "LIST" -> "down";
            case "EXPOSED", "VENTED" -> "crit";
            case "MELTDOWN", "FURY", "INK", "BOARDING" -> "roar";
            default -> "pulse";
        };
    }
}
