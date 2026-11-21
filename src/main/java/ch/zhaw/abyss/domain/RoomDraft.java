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
    /** Feste Eckdaten des Raums. */
    private final RoomContext context;

    /** Dauerhafte Gefahren; Rohrgefahren und Lecks werden angehängt. */
    private final List<RoomPlan.HazardSlot> hazards = new ArrayList<>();

    /** Fachliches Raumthema. */
    private RoomTheme theme;

    /** Begehbare Geometrie. */
    private RoomLayout layout;

    /** Besonderer Raumzustand. */
    private RoomCondition condition;

    /** Bedrohung des Raums. */
    private Threat threat;

    /** Gegnerwellen in Reihenfolge; Schmugglerdrohne und Alarm ersetzen die Liste. */
    private List<List<RoomPlan.Spawn>> waves;

    /** Vorratskisten; Lecks hängen Notkisten an. */
    private List<RoomPlan.CrateSlot> crates;

    /** Schrott beim Sichern, ab 0. */
    private int salvage;

    /**
     * @param context feste Eckdaten des Raums
     */
    RoomDraft(RoomContext context) {
        this.context = context;
    }

    /**
     * @return feste Eckdaten des Raums
     */
    RoomContext context() {
        return context;
    }

    /**
     * @return Raumthema
     */
    RoomTheme theme() {
        return theme;
    }

    /**
     * @param theme Raumthema
     */
    void theme(RoomTheme theme) {
        this.theme = theme;
    }

    /**
     * @return begehbare Geometrie
     */
    RoomLayout layout() {
        return layout;
    }

    /**
     * @param layout begehbare Geometrie
     */
    void layout(RoomLayout layout) {
        this.layout = layout;
    }

    /**
     * @return Raumzustand
     */
    RoomCondition condition() {
        return condition;
    }

    /**
     * @param condition Raumzustand
     */
    void condition(RoomCondition condition) {
        this.condition = condition;
    }

    /**
     * @return Bedrohung
     */
    Threat threat() {
        return threat;
    }

    /**
     * @param threat Bedrohung
     */
    void threat(Threat threat) {
        this.threat = threat;
    }

    /**
     * @return Gegnerwellen, die aktuelle Liste
     */
    List<List<RoomPlan.Spawn>> waves() {
        return waves;
    }

    /**
     * @param waves Gegnerwellen; ersetzt die bisherige Liste
     */
    void waves(List<List<RoomPlan.Spawn>> waves) {
        this.waves = waves;
    }

    /**
     * @return veränderliche Liste der Gefahren
     */
    List<RoomPlan.HazardSlot> hazards() {
        return hazards;
    }

    /**
     * @return veränderliche Liste der Kisten
     */
    List<RoomPlan.CrateSlot> crates() {
        return crates;
    }

    /**
     * @param crates veränderliche Liste der Kisten
     */
    void crates(List<RoomPlan.CrateSlot> crates) {
        this.crates = crates;
    }

    /**
     * @return Schrott beim Sichern
     */
    int salvage() {
        return salvage;
    }

    /**
     * @param salvage Schrott beim Sichern, ab 0
     */
    void salvage(int salvage) {
        this.salvage = salvage;
    }

    /**
     * Baut den unveränderlichen Plan aus dem Entwurf; die Argumente werden vom Aufrufer in dieser
     * Reihenfolge ausgewertet.
     *
     * @param variant Darstellungsvariante
     * @param description Kurzbeschreibung für die Routenwahl
     * @param fixtures eingebaute Raumtechnik
     * @param hordes Schwarmkontingente je Welle
     * @return Raumplan
     */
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
