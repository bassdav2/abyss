package ch.zhaw.abyss.infrastructure;

import ch.zhaw.abyss.domain.GameEvent;

/**
 * Ordnet jedem Domänenereignis den Namen seines Klangs zu.
 *
 * <p>Muster: Pure Fabrication (aus {@link AudioSystem} gelöst). Zustandslos.
 */
final class EventSounds {
    private EventSounds() {}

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
            case MACHINE ->
                    switch (event.text()) {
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
        };
    }
}
