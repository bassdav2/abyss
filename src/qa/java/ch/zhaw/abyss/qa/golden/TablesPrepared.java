package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.domain.ActiveModule;
import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.Weapon;
import ch.zhaw.abyss.qa.golden.TablesRuns.Entry;

import java.util.ArrayList;
import java.util.List;

/**
 * Ausstattungen für die Tabelle «vorbereitet auf Bedrohungen». Jede Bedrohung fragt eine Schwelle
 * ab (Krit-Chance, Brandchance, Summe bestimmter Module, Schaden, Waffe oder aktives Modul). Die
 * Ausstattungen liegen paarweise knapp unter und genau auf einer Schwelle, damit eine um eins
 * verschobene Grenze eine Zeile ändert.
 *
 * <p>Grundlage ist der Koloss mit Ankerhammer und Minitorpedo: Ohne Module erfüllt er keine einzige
 * Schwelle, also zeigt jede Zeile genau die Wirkung der genannten Module.
 */
final class TablesPrepared {
    /**
     * Eine Ausstattung der Tabelle.
     *
     * @param label lesbare Beschreibung für die Sollzeile
     * @param entry Raumeingang mit dieser Ausstattung
     */
    record Probe(String label, Entry entry) {}

    private final List<Probe> probes = new ArrayList<>();

    private TablesPrepared() {}

    /**
     * @return alle Ausstattungen in fester Reihenfolge
     */
    static List<Probe> probes() {
        var table = new TablesPrepared();
        table.add("ohne module", base());
        table.armored();
        table.flood();
        table.colossus();
        table.sky();
        table.nests();
        table.barrage();
        table.regen();
        return table.probes;
    }

    private static Entry base() {
        return TablesRuns.entry().diver(DiverClass.TITAN);
    }

    private void add(String label, Entry entry) {
        probes.add(new Probe(label, entry));
    }

    /** Fügt ein Paar hinzu: dasselbe Modul knapp unter und auf der Schwelle. */
    private void pair(Item item, int below) {
        add(item.name() + ":" + below, base().item(item, below));
        add(item.name() + ":" + (below + 1), base().item(item, below + 1));
    }

    private void armored() {
        pair(Item.LENS, 4);
        pair(Item.IGNITER, 1);
        pair(Item.CHAIN_REACTION, 1);
        pair(Item.ARC_COIL, 2);
    }

    private void flood() {
        Entry four = base().item(Item.ORBITAL, 2).item(Item.TESLA_FIELD, 2);
        add("ORBITAL:2,TESLA_FIELD:2", four);
        add(
                "ORBITAL:2,TESLA_FIELD:2,AREA:1",
                base().item(Item.ORBITAL, 2).item(Item.TESLA_FIELD, 2).item(Item.AREA, 1));
        add(
                "THUNDERHEAD:1,BLADE_WAVE:1",
                base().item(Item.THUNDERHEAD, 1).item(Item.BLADE_WAVE, 1));
        add(
                "THUNDERHEAD:1,BLADE_WAVE:1,NOVA:1",
                base().item(Item.THUNDERHEAD, 1).item(Item.BLADE_WAVE, 1).item(Item.NOVA, 1));
    }

    private void colossus() {
        add("SERVO:8", base().item(Item.SERVO, 8));
        add("SERVO:8 waffenstufe=2", base().item(Item.SERVO, 8).weapon(Weapon.ANCHOR, 2));
        add(
                "SERVO:6,LENS:8,CRIT_DAMAGE:5",
                base().item(Item.SERVO, 6).item(Item.LENS, 8).item(Item.CRIT_DAMAGE, 5));
    }

    private void sky() {
        add("waffe=HARPOON", base().weapon(Weapon.HARPOON, 0));
        add("waffe=PLASMA", base().weapon(Weapon.PLASMA, 0));
        add("MULTISHOT:2,HOMING:1", base().item(Item.MULTISHOT, 2).item(Item.HOMING, 1));
        add(
                "MULTISHOT:2,HOMING:1,JETPACK:1",
                base().item(Item.MULTISHOT, 2).item(Item.HOMING, 1).item(Item.JETPACK, 1));
    }

    private void nests() {
        pair(Item.SERVO, 7);
        add("waffenstufe=4", base().weapon(Weapon.ANCHOR, 4));
        add("waffenstufe=5", base().weapon(Weapon.ANCHOR, 5));
    }

    private void barrage() {
        Entry four = base().item(Item.SHIELD_CELL, 2).item(Item.BARRIER, 1).item(Item.PLATING, 1);
        add("SHIELD_CELL:2,BARRIER:1,PLATING:1", four);
        add(
                "SHIELD_CELL:2,BARRIER:1,PLATING:1,THRUSTER:1",
                base().item(Item.SHIELD_CELL, 2)
                        .item(Item.BARRIER, 1)
                        .item(Item.PLATING, 1)
                        .item(Item.THRUSTER, 1));
        add("COOLANT:5", base().item(Item.COOLANT, 5));
        add("modul=PULSE", base().module(ActiveModule.PULSE));
        add("modul=AEGIS", base().module(ActiveModule.AEGIS));
        add("modul=SONAR", base().module(ActiveModule.SONAR));
    }

    private void regen() {
        pair(Item.CRYO_COIL, 1);
        add("klasse=WELDER", TablesRuns.entry().diver(DiverClass.WELDER));
    }
}
