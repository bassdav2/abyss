package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.application.Cosmetics;
import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.EnemyKind;
import ch.zhaw.abyss.domain.RoomPlan;
import ch.zhaw.abyss.domain.Weapon;
import ch.zhaw.abyss.ui.art.DiverArt;
import ch.zhaw.abyss.ui.art.EnemyArt;
import ch.zhaw.abyss.ui.art.RoomArt;
import ch.zhaw.abyss.ui.pixel.Sprite;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Zwischenspeicher für prozedural gemalte Grafiken. Figuren werden pro Aussehen und Waffe einmal
 * gemalt, Räume pro Raumplan.
 *
 * <p>Muster: Pure Fabrication (trennt das Zwischenspeichern der Grafiken vom Malen in {@link
 * DiverArt}, {@link EnemyArt} und {@link RoomArt}).
 */
public final class SpriteBank {
    /**
     * Vergrösserung der Gegnergrafik in Kolossgrösse; Kopie von {@code
     * ThreatRules.COLOSSUS_SIZE_FACTOR} (paketintern in domain): {@value}.
     */
    private static final double GIANT_SCALE_FACTOR = 1.45;

    private final Map<String, Map<DiverArt.Anim, List<Sprite>>> divers = new HashMap<>();
    private final Map<EnemyKind, Map<EnemyArt.Anim, List<Sprite>>> enemies =
            new EnumMap<>(EnemyKind.class);
    private final Map<EnemyKind, Map<EnemyArt.Anim, List<Sprite>>> giants =
            new EnumMap<>(EnemyKind.class);
    private RoomPlan roomPlan;
    private long roomSeed;
    private RoomArt room;

    /** Baut eine leere Ablage; gemalt wird erst beim ersten Zugriff. */
    public SpriteBank() {}

    /**
     * Liefert die Animationen der Spielfigur und malt sie beim ersten Zugriff je Aussehen, Waffe
     * und Klasse.
     *
     * @param look Aussehen
     * @param weapon Waffe
     * @param diver Klasse
     * @return alle Animationen der Figur
     */
    public Map<DiverArt.Anim, List<Sprite>> diver(Cosmetics look, Weapon weapon, DiverClass diver) {
        return divers.computeIfAbsent(
                look + "|" + weapon + "|" + diver, key -> DiverArt.build(look, weapon, diver));
    }

    /**
     * Liefert die Animationen einer Gegnerart und malt sie beim ersten Zugriff.
     *
     * @param kind Gegnerart
     * @return alle Animationen
     */
    public Map<EnemyArt.Anim, List<Sprite>> enemy(EnemyKind kind) {
        return enemies.computeIfAbsent(kind, EnemyArt::build);
    }

    /**
     * Liefert die Animationen einer Gegnerart in Kolossgrösse, beim ersten Zugriff aus den normalen
     * Bildern um den Kolossfaktor vergrössert.
     *
     * @param kind Gegnerart
     * @return alle Animationen in Kolossgrösse
     */
    public Map<EnemyArt.Anim, List<Sprite>> giant(EnemyKind kind) {
        return giants.computeIfAbsent(
                kind,
                key -> {
                    var result = new EnumMap<EnemyArt.Anim, List<Sprite>>(EnemyArt.Anim.class);
                    enemy(key)
                            .forEach(
                                    (anim, frames) ->
                                            result.put(
                                                    anim,
                                                    frames.stream()
                                                            .map(f -> f.scaled(GIANT_SCALE_FACTOR))
                                                            .toList()));
                    return result;
                });
    }

    /**
     * Liefert das Raumbild; gemerkt wird nur der zuletzt gemalte Raum.
     *
     * @param plan Raumplan
     * @param seed Routen-Seed
     * @return gemalter Raum, bei gleichem Plan zwischengespeichert
     */
    public RoomArt room(RoomPlan plan, long seed) {
        if (plan != roomPlan || seed != roomSeed) {
            roomPlan = plan;
            roomSeed = seed;
            room = RoomArt.build(plan, seed);
        }
        return room;
    }

    /** Malt alle Gegner vorab, damit der erste Kampf nicht ruckelt. */
    public void warmUp() {
        for (var kind : EnemyKind.values()) enemy(kind);
    }
}
