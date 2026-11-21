package ch.zhaw.abyss.domain;

/**
 * Feste Eckdaten des Raums, den {@link RoomGenerator} gerade erzeugt; reist als Parameterobjekt
 * durch die Schritte der Raumerzeugung.
 *
 * <p>Muster: Erbauer (Parameterobjekt der Schritte), Mitspieler {@link RoomGenerator}.
 *
 * @param depth Raumposition ab 0
 * @param branch Abzweig 0 oder 1
 * @param sector Sektorindex aus der Raumposition
 * @param cycle Zyklus ab 0
 * @param escalation Eskalationsstufe ab 0
 * @param kind Raumart an dieser Position
 */
record RoomContext(
        int depth, int branch, int sector, int cycle, int escalation, RoomPlan.Kind kind) {

    static RoomContext create(RouteMap route, int cycle, int depth, int branch) {
        return new RoomContext(
                depth,
                branch,
                depth / RouteMap.SECTOR_ROOMS,
                cycle,
                Escalation.level(cycle, depth),
                route.kind(depth, branch));
    }
}
