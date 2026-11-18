package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.RunSetup;
import ch.zhaw.abyss.domain.Weapon;
import ch.zhaw.abyss.qa.golden.TablesRuns.Build;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Ausstattungen und freigeschaltete Vorräte, mit denen die Belohnungs-Sollwerte ihre Raumeingänge
 * besetzen. Jede Ausstattung reizt eine Regel der Angebote aus: leere Figur, breite Streuung,
 * Module an ihrer Höchststufe (Grenzbrecher wird fällig), Entfesselungen bereit, zusätzliche Karten
 * durch den Kompass, Flüche aus der Kapelle, erhöhte Höchststufen und eine Figur, der nichts mehr
 * angeboten werden kann.
 */
final class TablesBuilds {
    /**
     * Eine benannte Ausstattung.
     *
     * @param name fester deutscher Name für Sollzeilen
     * @param items Module mit Stufen
     */
    record NamedBuild(String name, Build items) {}

    /**
     * Ein benannter Vorrat freigeschalteter Inhalte.
     *
     * @param name fester deutscher Name für Sollzeilen
     * @param items Module, die in Bergungen auftauchen dürfen
     * @param weapons Waffen, die in Waffenkisten auftauchen dürfen
     */
    record NamedPool(String name, Set<Item> items, Set<Weapon> weapons) {}

    private static final List<NamedBuild> BUILDS =
            List.of(
                    new NamedBuild("leer", TablesRuns.build()),
                    new NamedBuild("breit", wide()),
                    new NamedBuild("ausgereizt", capped()),
                    new NamedBuild("entfesselbar", evolvable()),
                    new NamedBuild("kompass", compass()),
                    new NamedBuild("verflucht", cursed()),
                    new NamedBuild("grenzbrecher", broken()),
                    new NamedBuild("satt", saturated()));

    private static final List<NamedPool> POOLS =
            List.of(
                    new NamedPool("anfang", RunSetup.defaultItems(), RunSetup.defaultWeapons()),
                    new NamedPool("alles", TablesRuns.everyItem(), TablesRuns.everyWeapon()),
                    new NamedPool(
                            "klein",
                            EnumSet.of(
                                    Item.SERVO,
                                    Item.PLATING,
                                    Item.LENS,
                                    Item.ARC_COIL,
                                    Item.COMPASS),
                            EnumSet.of(Weapon.WRENCH)),
                    new NamedPool("nichts", Set.of(), Set.of()));

    private TablesBuilds() {}

    /**
     * @param number laufende Nummer eines Szenarios
     * @return Ausstattung dieser Nummer; die Ausstattungen wechseln der Reihe nach
     */
    static NamedBuild build(int number) {
        return BUILDS.get(number % BUILDS.size());
    }

    /**
     * @param number laufende Nummer eines Szenarios
     * @return Vorrat dieser Nummer; die Vorräte wechseln der Reihe nach und rücken nach jedem
     *     Durchgang durch alle Ausstattungen um eins weiter, damit jede Ausstattung jeden Vorrat
     *     sieht
     */
    static NamedPool pool(int number) {
        return POOLS.get((number + number / BUILDS.size()) % POOLS.size());
    }

    /**
     * @param index Stelle in der Liste der Vorräte
     * @return Vorrat an dieser Stelle; die Liste beginnt mit dem Anfangsvorrat und allen Inhalten
     */
    static NamedPool poolAt(int index) {
        return POOLS.get(index % POOLS.size());
    }

    /** Je eine Stufe von Modulen aller Seltenheiten. */
    private static Build wide() {
        return TablesRuns.build()
                .with(Item.SERVO, 1)
                .with(Item.PLATING, 1)
                .with(Item.MEDICAL, 1)
                .with(Item.LENS, 1)
                .with(Item.MAGNET, 1)
                .with(Item.COOLANT, 1)
                .with(Item.THRUSTER, 1)
                .with(Item.ARC_COIL, 1)
                .with(Item.NANITES, 1)
                .with(Item.ORBITAL, 1)
                .with(Item.SECOND_HEART, 1);
    }

    /** Fünf Standardmodule an ihrer Höchststufe: Der Grenzbrecher wird fällig. */
    private static Build capped() {
        return TablesRuns.build()
                .with(Item.SERVO, Item.SERVO.maxStacks())
                .with(Item.PLATING, Item.PLATING.maxStacks())
                .with(Item.MEDICAL, Item.MEDICAL.maxStacks())
                .with(Item.OVERCLOCK, Item.OVERCLOCK.maxStacks())
                .with(Item.LENS, Item.LENS.maxStacks());
    }

    /** Drei Grundmodule ausgereizt und ihre Partner installiert: drei Entfesselungen bereit. */
    private static Build evolvable() {
        return TablesRuns.build()
                .with(Item.ORBITAL, Item.ORBITAL.maxStacks())
                .with(Item.AREA, 1)
                .with(Item.TESLA_FIELD, Item.TESLA_FIELD.maxStacks())
                .with(Item.ARC_COIL, 1)
                .with(Item.LENS, Item.LENS.maxStacks())
                .with(Item.CRIT_DAMAGE, 1);
    }

    /** Beide Kompasse: zwei Karten mehr bei jeder Bergung und jedem Aufstieg. */
    private static Build compass() {
        return TablesRuns.build().with(Item.COMPASS, Item.COMPASS.maxStacks()).with(Item.SERVO, 2);
    }

    /** Alle drei Flüche der Kapelle und die Notfallkapsel. */
    private static Build cursed() {
        return TablesRuns.build()
                .with(Item.GLASS_HULL, 1)
                .with(Item.GREED, 1)
                .with(Item.FEVER, 1)
                .with(Item.SECOND_HEART, 1);
    }

    /** Ein Grenzbrecher und drei Module an der dadurch erhöhten Höchststufe. */
    private static Build broken() {
        int raised = Item.SERVO.maxStacks() + 2;
        return TablesRuns.build()
                .with(Item.LIMIT_BREAK, 1)
                .with(Item.SERVO, raised)
                .with(Item.PLATING, raised)
                .with(Item.MEDICAL, raised);
    }

    /** Jedes Modul des Bergungsvorrats an seiner Höchststufe: Nichts ist mehr würfelbar. */
    private static Build saturated() {
        Build build = TablesRuns.build();
        for (Item item : Item.lootable()) build.with(item, item.maxStacks());
        return build;
    }
}
