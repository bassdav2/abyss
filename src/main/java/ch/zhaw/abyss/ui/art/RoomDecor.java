package ch.zhaw.abyss.ui.art;

import static ch.zhaw.abyss.ui.art.RoomArt.FLOOR;
import static ch.zhaw.abyss.ui.art.RoomArt.PX;

import ch.zhaw.abyss.domain.RoomPlan;
import ch.zhaw.abyss.domain.RoomTheme;
import ch.zhaw.abyss.ui.art.RoomArt.Light;
import ch.zhaw.abyss.ui.art.RoomArt.Prop;
import ch.zhaw.abyss.ui.art.RoomArt.PropKind;
import ch.zhaw.abyss.ui.art.RoomArt.Window;

import java.util.List;
import java.util.Random;

/**
 * Möbliert einen Raum nach seinem Thema: stellt Möbel entlang der Wand und das Schaustück des
 * Themas auf.
 *
 * <p>Muster: Pure Fabrication (aus {@link RoomArtBuilder} gelöst), Mitspieler {@link RoomCanvas}.
 */
final class RoomDecor {
    private final RoomScheme scheme;
    private final int width;
    private final LivingFurniture living;
    private final CargoFurniture cargo;
    private final MachineFurniture machines;
    private final LabFurniture lab;
    private final List<Light> lights;
    private final List<Prop> props;
    private final List<Window> windows;

    RoomDecor(RoomCanvas canvas) {
        scheme = canvas.scheme();
        width = canvas.width();
        lights = canvas.lights();
        props = canvas.props();
        windows = canvas.windows();
        living = new LivingFurniture(canvas);
        cargo = new CargoFurniture(canvas);
        machines = new MachineFurniture(canvas);
        lab = new LabFurniture(canvas);
    }

    void props(Painter p, Random r, RoomPlan plan) {
        int reward = (int) Math.round(plan.layout().rewardX() * PX);
        int x = 36 + r.nextInt(20);
        while (x < width - 70) {
            if (Math.abs(x - reward) < 34) {
                x += 40;
                continue;
            }
            int used = prop(p, r, plan.theme(), x);
            x += used + 14 + r.nextInt(40);
        }
        switch (plan.theme()) {
            case REACTOR -> reactorCore(p, width / 2 - 20);
            case HATCHERY -> brokenTank(p, width / 2 - 36);
            case BULKHEAD -> {
                beacon(p, 60, 42);
                beacon(p, width - 70, 42);
            }
            case BRIDGE -> helm(p, width / 2 + 60);
            default -> {}
        }
    }

    private int prop(Painter p, Random r, RoomTheme theme, int x) {
        int choice = r.nextInt(4);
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
            case REACTOR -> choice < 2 ? machines.pump(p, x) : machines.console(p, x, Pal.GREEN_4);
            case LAB ->
                    choice < 2
                            ? lab.labBench(p, x, r)
                            : choice == 2
                                    ? machines.console(p, x, Pal.VIOLET_4)
                                    : lab.tank(p, x, Pal.VIOLET_4, true);
            case GARDEN -> choice < 3 ? lab.planter(p, x, r) : lab.tank(p, x, Pal.GREEN_4, true);
            case MEDBAY ->
                    choice < 2
                            ? living.medBed(p, x)
                            : choice == 2
                                    ? living.locker(p, x, r)
                                    : machines.console(p, x, Pal.TEAL_5);
            case AQUARIUM, HATCHERY ->
                    choice < 3 ? lab.tank(p, x, Pal.TEAL_5, true) : lab.labBench(p, x, r);
            case SECURITY ->
                    choice < 2 ? living.locker(p, x, r) : machines.console(p, x, Pal.RED_4);
            case OBSERVATORY, SIGNAL ->
                    choice < 3 ? machines.console(p, x, Pal.TEAL_5) : cargo.crates(p, x, r);
            case COMMAND_HALL, BRIDGE ->
                    choice < 2 ? machines.console(p, x, Pal.TEAL_5) : lab.mapTable(p, x);
            case WORKSHOP ->
                    choice < 2
                            ? lab.workbench(p, x)
                            : choice == 2 ? cargo.crates(p, x, r) : living.shelf(p, x, r);
            case MARKET -> choice < 2 ? cargo.crates(p, x, r) : living.lantern(p, x);
            case SHRINE -> choice < 2 ? living.candles(p, x, r) : living.pew(p, x);
            case GALLEY ->
                    choice < 2
                            ? living.stove(p, x)
                            : choice == 2 ? living.table(p, x) : living.shelf(p, x, r);
            case LAUNDRY -> choice < 3 ? living.washer(p, x) : cargo.barrels(p, x, r);
            case BOILER -> choice < 2 ? machines.boiler(p, x) : machines.pump(p, x);
            case GENERATOR ->
                    choice < 2 ? machines.generator(p, x) : machines.console(p, x, Pal.RUST_6);
            case ARCHIVE ->
                    choice < 3 ? machines.serverRack(p, x, r) : machines.console(p, x, Pal.TEAL_5);
            case CRYO -> choice < 3 ? lab.cryoPod(p, x, r) : lab.labBench(p, x, r);
            case ARMORY -> choice < 2 ? cargo.weaponRack(p, x, r) : living.locker(p, x, r);
            case MAPROOM -> choice < 2 ? lab.mapTable(p, x) : machines.console(p, x, Pal.GREEN_4);
        };
    }

    private void reactorCore(Painter p, int x) {
        p.box(x - 6, FLOOR - 20, 52, 20, new int[] {Pal.STEEL_1, Pal.STEEL_2, Pal.STEEL_4});
        p.box(x - 6, 36, 52, 16, new int[] {Pal.STEEL_1, Pal.STEEL_2, Pal.STEEL_4});
        p.rect(x, 52, 40, FLOOR - 72, Pal.GREEN_0);
        for (int y = 52; y < FLOOR - 20; y += 10) p.rect(x, y, 40, 2, Pal.STEEL_2);
        props.add(new Prop(PropKind.CORE, x, 52, 40, FLOOR - 72, Pal.GREEN_4));
        lights.add(new Light(x + 20, 110, 150, Pal.GREEN_4, 1.1, 2));
    }

    private void brokenTank(Painter p, int x) {
        int w = 72, h = 120;
        p.box(x - 4, FLOOR - 10, w + 8, 10, new int[] {Pal.STEEL_1, Pal.STEEL_3, Pal.STEEL_4});
        p.box(x - 4, FLOOR - h - 10, w + 8, 10, new int[] {Pal.STEEL_1, Pal.STEEL_3, Pal.STEEL_4});
        p.rect(x, FLOOR - h, w, h - 10, 0);
        for (int y = FLOOR - h; y < FLOOR - 10; y++) {
            p.px(x, y, Pal.TEAL_3);
            p.px(x + w - 1, y, Pal.TEAL_2);
        }
        int[][] shards = {{8, 30}, {20, 18}, {44, 40}, {60, 22}};
        for (int[] s : shards)
            p.line(x + s[0], FLOOR - h + s[1], x + s[0] + 6, FLOOR - h + s[1] + 14, Pal.TEAL_5);
        windows.add(new Window(x, FLOOR - h, w, h - 10));
    }

    private void beacon(Painter p, int x, int y) {
        p.rect(x - 3, y - 2, 7, 3, Pal.STEEL_2);
        p.ellipse(x + .5, y + 3, 3, 3, Pal.RED_1);
        props.add(new Prop(PropKind.BEACON, x - 2, y, 5, 6, Pal.RED_4));
        lights.add(new Light(x, y + 3, 70, Pal.RED_4, .9, 2));
    }

    private void helm(Painter p, int x) {
        p.rect(x - 2, FLOOR - 30, 5, 30, Pal.RUST_2);
        for (int k = 0; k < 48; k++) {
            double a = k * Math.PI / 24;
            p.px(
                    (int) Math.round(x + Math.cos(a) * 9),
                    (int) Math.round(FLOOR - 34 + Math.sin(a) * 9),
                    Pal.RUST_3);
        }
        for (int k = 0; k < 8; k++) {
            double a = k * Math.PI / 4;
            p.line(
                    x,
                    FLOOR - 34,
                    (int) Math.round(x + Math.cos(a) * 12),
                    (int) Math.round(FLOOR - 34 + Math.sin(a) * 12),
                    Pal.RUST_4);
        }
        p.ellipse(x, FLOOR - 34, 2, 2, Pal.RUST_5);
    }
}
