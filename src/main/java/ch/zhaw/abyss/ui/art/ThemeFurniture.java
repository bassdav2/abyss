package ch.zhaw.abyss.ui.art;

import ch.zhaw.abyss.domain.RoomTheme;

import java.util.EnumMap;
import java.util.Map;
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

    /** Möbelwahl je Raumthema; jedes Thema hat genau einen Eintrag. */
    private final Map<RoomTheme, FurniturePicker> pickers = new EnumMap<>(RoomTheme.class);

    ThemeFurniture(RoomCanvas canvas) {
        living = new LivingFurniture();
        glowing = new GlowingFurniture(canvas);
        cargo = new CargoFurniture(canvas);
        machines = new MachineFurniture(canvas);
        computers = new ComputerFurniture(canvas);
        lab = new LabFurniture(canvas);
        work = new WorkFurniture(canvas);
        addCrewThemes();
        addServiceThemes();
        addCargoThemes();
        addMachineThemes();
        addScienceThemes();
        addCommandThemes();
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
        return pickers.get(theme).paint(p, r, x, choice);
    }

    /** Trägt die Möbelwahl der Wohn-, Speise- und Krankenräume in die Tabelle ein. */
    private void addCrewThemes() {
        put(
                RoomTheme.QUARTERS,
                RoomTheme.BRIG,
                (p, r, x, choice) ->
                        choice < 2
                                ? living.bunk(p, x)
                                : choice == 2 ? living.locker(p, x, r) : living.table(p, x));
        put(
                RoomTheme.MESS,
                (p, r, x, choice) -> choice < 3 ? living.table(p, x) : living.shelf(p, x, r));
        put(
                RoomTheme.MEDBAY,
                (p, r, x, choice) ->
                        choice < 2
                                ? living.medBed(p, x)
                                : choice == 2
                                        ? living.locker(p, x, r)
                                        : computers.console(p, x, Pal.TEAL_5));
    }

    /** Trägt die Möbelwahl der Versorgungs- und Andachtsräume in die Tabelle ein. */
    private void addServiceThemes() {
        put(
                RoomTheme.MARKET,
                (p, r, x, choice) -> choice < 2 ? cargo.crates(p, x, r) : glowing.lantern(p, x));
        put(
                RoomTheme.SHRINE,
                (p, r, x, choice) -> choice < 2 ? glowing.candles(p, x, r) : living.pew(p, x));
        put(
                RoomTheme.GALLEY,
                (p, r, x, choice) ->
                        choice < 2
                                ? glowing.stove(p, x)
                                : choice == 2 ? living.table(p, x) : living.shelf(p, x, r));
        put(
                RoomTheme.LAUNDRY,
                (p, r, x, choice) -> choice < 3 ? glowing.washer(p, x) : cargo.barrels(p, x, r));
    }

    /** Trägt die Möbelwahl der Lager-, Waffen- und Werkräume in die Tabelle ein. */
    private void addCargoThemes() {
        put(
                RoomTheme.CARGO,
                RoomTheme.STORAGE,
                (p, r, x, choice) ->
                        choice < 2
                                ? cargo.crates(p, x, r)
                                : choice == 2 ? cargo.barrels(p, x, r) : living.shelf(p, x, r));
        put(
                RoomTheme.TORPEDO,
                RoomTheme.BULKHEAD,
                (p, r, x, choice) -> choice < 2 ? cargo.torpedoRack(p, x) : cargo.crates(p, x, r));
        put(
                RoomTheme.WORKSHOP,
                (p, r, x, choice) ->
                        choice < 2
                                ? work.workbench(p, x)
                                : choice == 2 ? cargo.crates(p, x, r) : living.shelf(p, x, r));
        put(
                RoomTheme.ARMORY,
                (p, r, x, choice) ->
                        choice < 2 ? cargo.weaponRack(p, x, r) : living.locker(p, x, r));
    }

    /** Trägt die Möbelwahl der Maschinenräume in die Tabelle ein. */
    private void addMachineThemes() {
        put(
                RoomTheme.ENGINE,
                RoomTheme.PUMPS,
                (p, r, x, choice) ->
                        choice < 2
                                ? machines.turbine(p, x, r)
                                : choice == 2 ? machines.pump(p, x) : cargo.barrels(p, x, r));
        put(
                RoomTheme.COOLING,
                RoomTheme.BALLAST,
                (p, r, x, choice) ->
                        choice < 2 ? lab.tank(p, x, Pal.TEAL_4, false) : machines.pump(p, x));
        put(
                RoomTheme.REACTOR,
                (p, r, x, choice) ->
                        choice < 2 ? machines.pump(p, x) : computers.console(p, x, Pal.GREEN_4));
        put(
                RoomTheme.BOILER,
                (p, r, x, choice) -> choice < 2 ? machines.boiler(p, x) : machines.pump(p, x));
        put(
                RoomTheme.GENERATOR,
                (p, r, x, choice) ->
                        choice < 2
                                ? machines.generator(p, x)
                                : computers.console(p, x, Pal.RUST_6));
    }

    /** Trägt die Möbelwahl der Labor-, Garten- und Beckenräume in die Tabelle ein. */
    private void addScienceThemes() {
        put(
                RoomTheme.LAB,
                (p, r, x, choice) ->
                        choice < 2
                                ? lab.labBench(p, x, r)
                                : choice == 2
                                        ? computers.console(p, x, Pal.VIOLET_4)
                                        : lab.tank(p, x, Pal.VIOLET_4, true));
        put(
                RoomTheme.GARDEN,
                (p, r, x, choice) ->
                        choice < 3 ? lab.planter(p, x, r) : lab.tank(p, x, Pal.GREEN_4, true));
        put(
                RoomTheme.AQUARIUM,
                RoomTheme.HATCHERY,
                (p, r, x, choice) ->
                        choice < 3 ? lab.tank(p, x, Pal.TEAL_5, true) : lab.labBench(p, x, r));
        put(
                RoomTheme.CRYO,
                (p, r, x, choice) -> choice < 3 ? lab.cryoPod(p, x, r) : lab.labBench(p, x, r));
    }

    /** Trägt die Möbelwahl der Leit-, Wach- und Datenräume in die Tabelle ein. */
    private void addCommandThemes() {
        put(
                RoomTheme.SECURITY,
                (p, r, x, choice) ->
                        choice < 2 ? living.locker(p, x, r) : computers.console(p, x, Pal.RED_4));
        put(
                RoomTheme.OBSERVATORY,
                RoomTheme.SIGNAL,
                (p, r, x, choice) ->
                        choice < 3 ? computers.console(p, x, Pal.TEAL_5) : cargo.crates(p, x, r));
        put(
                RoomTheme.COMMAND_HALL,
                RoomTheme.BRIDGE,
                (p, r, x, choice) ->
                        choice < 2 ? computers.console(p, x, Pal.TEAL_5) : work.mapTable(p, x));
        put(
                RoomTheme.ARCHIVE,
                (p, r, x, choice) ->
                        choice < 3
                                ? computers.serverRack(p, x, r)
                                : computers.console(p, x, Pal.TEAL_5));
        put(
                RoomTheme.MAPROOM,
                (p, r, x, choice) ->
                        choice < 2 ? work.mapTable(p, x) : computers.console(p, x, Pal.GREEN_4));
    }

    /**
     * Trägt die Möbelwahl eines Themas in die Tabelle ein.
     *
     * @param theme Thema des Raums
     * @param picker Möbelwahl des Themas
     */
    private void put(RoomTheme theme, FurniturePicker picker) {
        pickers.put(theme, picker);
    }

    /**
     * Trägt eine gemeinsame Möbelwahl für zwei Themen in die Tabelle ein.
     *
     * @param first erstes Thema
     * @param second zweites Thema
     * @param picker gemeinsame Möbelwahl beider Themen
     */
    private void put(RoomTheme first, RoomTheme second, FurniturePicker picker) {
        pickers.put(first, picker);
        pickers.put(second, picker);
    }
}
