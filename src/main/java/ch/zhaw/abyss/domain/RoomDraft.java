package ch.zhaw.abyss.domain;

import java.util.ArrayList;
import java.util.List;

/**
 * Sammelt die Teile eines Raumplans, während {@link RoomGenerator} sie Schritt für Schritt erzeugt
 * und nachträglich ändert, und baut daraus den unveränderlichen {@link RoomPlan}.
 *
 * <p>Muster: Erbauer (nach Bloch, ohne Direktor), Produkt {@link RoomPlan}, Mitspieler {@link
 * RoomContext}.
 */
final class RoomDraft {
    private final RoomContext context;
    private final List<RoomPlan.HazardSlot> hazards = new ArrayList<>();
    private RoomTheme theme;
    private RoomLayout layout;
    private RoomCondition condition;
    private Threat threat;
    private List<List<RoomPlan.Spawn>> waves;
    private List<RoomPlan.CrateSlot> crates;
    private int salvage;

    RoomDraft(RoomContext context) {
        this.context = context;
    }

    RoomContext context() {
        return context;
    }

    RoomTheme theme() {
        return theme;
    }

    void theme(RoomTheme theme) {
        this.theme = theme;
    }

    RoomLayout layout() {
        return layout;
    }

    void layout(RoomLayout layout) {
        this.layout = layout;
    }

    RoomCondition condition() {
        return condition;
    }

    void condition(RoomCondition condition) {
        this.condition = condition;
    }

    Threat threat() {
        return threat;
    }

    void threat(Threat threat) {
        this.threat = threat;
    }

    List<List<RoomPlan.Spawn>> waves() {
        return waves;
    }

    void waves(List<List<RoomPlan.Spawn>> waves) {
        this.waves = waves;
    }

    List<RoomPlan.HazardSlot> hazards() {
        return hazards;
    }

    List<RoomPlan.CrateSlot> crates() {
        return crates;
    }

    void crates(List<RoomPlan.CrateSlot> crates) {
        this.crates = crates;
    }

    int salvage() {
        return salvage;
    }

    void salvage(int salvage) {
        this.salvage = salvage;
    }

    RoomPlan build(
            int variant,
            String description,
            List<RoomPlan.FixtureSlot> fixtures,
            List<List<RoomPlan.Horde>> hordes) {
        return new RoomPlan(
                context.depth(),
                context.branch(),
                context.sector(),
                variant,
                context.kind(),
                theme,
                description,
                waves,
                layout,
                hazards,
                crates,
                salvage,
                condition,
                fixtures,
                hordes,
                threat);
    }
}
