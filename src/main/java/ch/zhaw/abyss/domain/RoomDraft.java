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

    /** Feste Eckdaten des Raums. */
    RoomContext context() {
        return context;
    }

    /** Raumthema. */
    RoomTheme theme() {
        return theme;
    }

    /**
     * Setzt das Raumthema.
     *
     * @param theme Raumthema
     */
    void theme(RoomTheme theme) {
        this.theme = theme;
    }

    /** Begehbare Geometrie. */
    RoomLayout layout() {
        return layout;
    }

    /**
     * Setzt die begehbare Geometrie.
     *
     * @param layout begehbare Geometrie
     */
    void layout(RoomLayout layout) {
        this.layout = layout;
    }

    /** Raumzustand. */
    RoomCondition condition() {
        return condition;
    }

    /**
     * Setzt den Raumzustand.
     *
     * @param condition Raumzustand
     */
    void condition(RoomCondition condition) {
        this.condition = condition;
    }

    /** Bedrohung. */
    Threat threat() {
        return threat;
    }

    /**
     * Setzt die Bedrohung.
     *
     * @param threat Bedrohung
     */
    void threat(Threat threat) {
        this.threat = threat;
    }

    /** Gegnerwellen, die aktuelle Liste. */
    List<List<RoomPlan.Spawn>> waves() {
        return waves;
    }

    /**
     * Ersetzt die Gegnerwellen.
     *
     * @param waves Gegnerwellen; ersetzt die bisherige Liste
     */
    void waves(List<List<RoomPlan.Spawn>> waves) {
        this.waves = waves;
    }

    /** Veränderliche Liste der Gefahren. */
    List<RoomPlan.HazardSlot> hazards() {
        return hazards;
    }

    /** Veränderliche Liste der Kisten. */
    List<RoomPlan.CrateSlot> crates() {
        return crates;
    }

    /**
     * Ersetzt die Liste der Kisten.
     *
     * @param crates veränderliche Liste der Kisten
     */
    void crates(List<RoomPlan.CrateSlot> crates) {
        this.crates = crates;
    }

    /** Schrott beim Sichern. */
    int salvage() {
        return salvage;
    }

    /**
     * Setzt den Schrott beim Sichern.
     *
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
