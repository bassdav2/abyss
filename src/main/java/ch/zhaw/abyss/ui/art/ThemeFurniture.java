package ch.zhaw.abyss.ui.art;

import ch.zhaw.abyss.domain.RoomTheme;

import java.util.Random;

/** Wählt je Raumthema eines von vier Möbeln und malt es. */
final class ThemeFurniture {
    /** Anzahl der Möbelplätze je Thema, aus denen ein Zug wählt. */
    private static final int FURNITURE_SLOTS = 4;

    private final LivingFurniture living;
    private final GlowingFurniture glowing;
    private final CargoFurniture cargo;
    private final MachineFurniture machines;
    private final ComputerFurniture computers;
    private final LabFurniture lab;
    private final WorkFurniture work;

    ThemeFurniture(RoomCanvas canvas) {
        living = new LivingFurniture();
        glowing = new GlowingFurniture(canvas);
        cargo = new CargoFurniture(canvas);
        machines = new MachineFurniture(canvas);
        computers = new ComputerFurniture(canvas);
        lab = new LabFurniture(canvas);
        work = new WorkFurniture(canvas);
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
    int paint(Painter p, Random r, RoomTheme theme, int x) {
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
