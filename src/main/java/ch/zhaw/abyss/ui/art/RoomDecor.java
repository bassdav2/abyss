package ch.zhaw.abyss.ui.art;

import static ch.zhaw.abyss.ui.art.RoomArt.PX;

import ch.zhaw.abyss.domain.RoomPlan;
import ch.zhaw.abyss.domain.RoomTheme;

import java.util.Random;

/**
 * Stattet einen Raum nach seinem Thema aus: stellt Möbel entlang der Wand und das Schaustück des
 * Themas auf und legt fest, ob das Thema Panoramafenster bekommt.
 *
 * <p>Zeichnungsdaten: Koordinaten in Pixeln des Raumstreifens, Ursprung oben links.
 *
 * <p>Muster: Pure Fabrication (aus {@link RoomArtBuilder} gelöst), Mitspieler {@link RoomCanvas}.
 */
final class RoomDecor {
    /** Spielraum für die Lage des ersten Möbels in Pixeln. */
    private static final int FIRST_FURNITURE_RANGE_PX = 20;

    /** Abstand zum rechten Rand, ab dem kein Möbel mehr beginnt, in Pixeln. */
    private static final int FURNITURE_END_MARGIN_PX = 70;

    /** Abstand zur Belohnung, unter dem kein Möbel beginnt, in Pixeln. */
    private static final int REWARD_CLEARANCE_PX = 34;

    /** Sprung über die Belohnung hinweg in Pixeln. */
    private static final int REWARD_SKIP_PX = 40;

    /** Kleinster Abstand zweier Möbel in Pixeln. */
    private static final int FURNITURE_GAP_PX = 14;

    /** Spielraum des Abstands zweier Möbel in Pixeln. */
    private static final int FURNITURE_GAP_RANGE_PX = 40;

    /** Anzahl der Möbelplätze je Thema, aus denen ein Zug wählt. */
    private static final int FURNITURE_SLOTS = 4;

    /** Breite des Streifens in Pixeln. */
    private final int width;

    private final LivingFurniture living;
    private final GlowingFurniture glowing;
    private final CargoFurniture cargo;
    private final MachineFurniture machines;
    private final ComputerFurniture computers;
    private final LabFurniture lab;
    private final WorkFurniture work;
    private final Centerpieces centerpieces;

    /**
     * Legt die Möbelgruppen und die Schaustücke für ein Raumbild an.
     *
     * @param canvas Malkontext des Raumbilds
     */
    RoomDecor(RoomCanvas canvas) {
        width = canvas.width();
        living = new LivingFurniture();
        glowing = new GlowingFurniture(canvas);
        cargo = new CargoFurniture(canvas);
        machines = new MachineFurniture(canvas);
        computers = new ComputerFurniture(canvas);
        lab = new LabFurniture(canvas);
        work = new WorkFurniture(canvas);
        centerpieces = new Centerpieces(canvas);
    }

    /**
     * Sagt, ob ein Raum dieses Themas zwischen den Rippen Panoramafenster bekommen kann.
     *
     * @param theme Thema des Raums
     * @return {@code true} für Beobachtungsdeck, Probenbecken, Brücke, Brutkammer und
     *     Sauerstoffgarten
     */
    static boolean bigWindows(RoomTheme theme) {
        return theme == RoomTheme.OBSERVATORY
                || theme == RoomTheme.AQUARIUM
                || theme == RoomTheme.BRIDGE
                || theme == RoomTheme.HATCHERY
                || theme == RoomTheme.GARDEN;
    }

    /**
     * Stellt Möbel von links nach rechts entlang der Wand auf, springt dabei über die Lage der
     * Belohnung und stellt danach das Schaustück des Themas auf.
     *
     * <p>Zieht die Lage des ersten Möbels, dann je Möbel den Platz und die Züge des gewählten
     * Möbels und erst danach den Abstand zum nächsten; der Sprung über die Belohnung zieht nichts.
     *
     * @param p Leinwand
     * @param r Malstrom des Raumbilds
     * @param plan Raumplan; liefert Thema und Lage der Belohnung
     */
    void props(Painter p, Random r, RoomPlan plan) {
        int reward = (int) Math.round(plan.layout().rewardX() * PX);
        int x = 36 + r.nextInt(FIRST_FURNITURE_RANGE_PX);
        while (x < width - FURNITURE_END_MARGIN_PX) {
            if (Math.abs(x - reward) < REWARD_CLEARANCE_PX) {
                x += REWARD_SKIP_PX;
                continue;
            }
            int used = prop(p, r, plan.theme(), x);
            x += used + FURNITURE_GAP_PX + r.nextInt(FURNITURE_GAP_RANGE_PX);
        }
        switch (plan.theme()) {
            case REACTOR -> centerpieces.reactorCore(p, width / 2 - 20);
            case HATCHERY -> centerpieces.brokenTank(p, width / 2 - 36);
            case BULKHEAD -> {
                centerpieces.beacon(p, 60, 42);
                centerpieces.beacon(p, width - 70, 42);
            }
            case BRIDGE -> centerpieces.helm(p, width / 2 + 60);
            default -> {}
        }
    }

    /**
     * Wählt mit einem Zug einen von vier Möbelplätzen des Themas und malt nur das gewählte Möbel.
     *
     * @param p Leinwand
     * @param r Malstrom des Raumbilds; ein Zug für den Platz, danach die Züge des Möbels
     * @param theme Thema des Raums
     * @param x linke Kante in Pixeln des Streifens
     * @return belegte Breite des Möbels in Pixeln
     */
    private int prop(Painter p, Random r, RoomTheme theme, int x) {
        int choice = r.nextInt(FURNITURE_SLOTS);
        return switch (theme) {
            case QUARTERS, BRIG ->
                    choice < 2
                            ? living.bunk(p, x)
                            : choice == 2 ? living.locker(p, x, r) : living.table(p, x);
            case CARGO, STORAGE ->
                    choice < 2
                            ? cargo.crates(p, x, r)
                            : choice == 2 ? cargo.barrels(p, x, r) : living.shelf(p, x, r);
            case MESS -> choice < 3 ? living.table(p, x) : living.shelf(p, x, r);
            case TORPEDO, BULKHEAD -> choice < 2 ? cargo.torpedoRack(p, x) : cargo.crates(p, x, r);
            case ENGINE, PUMPS ->
                    choice < 2
                            ? machines.turbine(p, x, r)
                            : choice == 2 ? machines.pump(p, x) : cargo.barrels(p, x, r);
            case COOLING, BALLAST ->
                    choice < 2 ? lab.tank(p, x, Pal.TEAL_4, false) : machines.pump(p, x);
            case REACTOR -> choice < 2 ? machines.pump(p, x) : computers.console(p, x, Pal.GREEN_4);
            case LAB ->
                    choice < 2
                            ? lab.labBench(p, x, r)
                            : choice == 2
                                    ? computers.console(p, x, Pal.VIOLET_4)
                                    : lab.tank(p, x, Pal.VIOLET_4, true);
            case GARDEN -> choice < 3 ? lab.planter(p, x, r) : lab.tank(p, x, Pal.GREEN_4, true);
            case MEDBAY ->
                    choice < 2
                            ? living.medBed(p, x)
                            : choice == 2
                                    ? living.locker(p, x, r)
                                    : computers.console(p, x, Pal.TEAL_5);
            case AQUARIUM, HATCHERY ->
                    choice < 3 ? lab.tank(p, x, Pal.TEAL_5, true) : lab.labBench(p, x, r);
            case SECURITY ->
                    choice < 2 ? living.locker(p, x, r) : computers.console(p, x, Pal.RED_4);
            case OBSERVATORY, SIGNAL ->
                    choice < 3 ? computers.console(p, x, Pal.TEAL_5) : cargo.crates(p, x, r);
            case COMMAND_HALL, BRIDGE ->
                    choice < 2 ? computers.console(p, x, Pal.TEAL_5) : work.mapTable(p, x);
            case WORKSHOP ->
                    choice < 2
                            ? work.workbench(p, x)
                            : choice == 2 ? cargo.crates(p, x, r) : living.shelf(p, x, r);
            case MARKET -> choice < 2 ? cargo.crates(p, x, r) : glowing.lantern(p, x);
            case SHRINE -> choice < 2 ? glowing.candles(p, x, r) : living.pew(p, x);
            case GALLEY ->
                    choice < 2
                            ? glowing.stove(p, x)
                            : choice == 2 ? living.table(p, x) : living.shelf(p, x, r);
            case LAUNDRY -> choice < 3 ? glowing.washer(p, x) : cargo.barrels(p, x, r);
            case BOILER -> choice < 2 ? machines.boiler(p, x) : machines.pump(p, x);
            case GENERATOR ->
                    choice < 2 ? machines.generator(p, x) : computers.console(p, x, Pal.RUST_6);
            case ARCHIVE ->
                    choice < 3
                            ? computers.serverRack(p, x, r)
                            : computers.console(p, x, Pal.TEAL_5);
            case CRYO -> choice < 3 ? lab.cryoPod(p, x, r) : lab.labBench(p, x, r);
            case ARMORY -> choice < 2 ? cargo.weaponRack(p, x, r) : living.locker(p, x, r);
            case MAPROOM -> choice < 2 ? work.mapTable(p, x) : computers.console(p, x, Pal.GREEN_4);
        };
    }
}
