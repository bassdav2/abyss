package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.application.Career;
import ch.zhaw.abyss.application.Cosmetics;
import ch.zhaw.abyss.application.Loadout;
import ch.zhaw.abyss.application.Profile;
import ch.zhaw.abyss.application.Settings;
import ch.zhaw.abyss.application.SkillTree;
import ch.zhaw.abyss.application.SkillTree.SkillNode;
import ch.zhaw.abyss.application.Unlock;
import ch.zhaw.abyss.domain.ActiveModule;
import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.InputFrame;
import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.MetaBonus;
import ch.zhaw.abyss.domain.Player;
import ch.zhaw.abyss.domain.RoomGenerator;
import ch.zhaw.abyss.domain.RoomLayout;
import ch.zhaw.abyss.domain.RoomTheme;
import ch.zhaw.abyss.domain.RunSetup;
import ch.zhaw.abyss.domain.StatSheet;
import ch.zhaw.abyss.domain.Synergy;
import ch.zhaw.abyss.domain.Weapon;
import ch.zhaw.abyss.qa.golden.TablesRuns.Build;
import ch.zhaw.abyss.qa.golden.TablesText.Row;
import ch.zhaw.abyss.ui.art.DiverArt;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.StringJoiner;

/**
 * Kataloge, Regeln über Aufzählungen, Konstanten und Vorgaben für die Solldatei der Datentabellen:
 * der Freischaltkatalog des Archivs, die Knoten der Skill-Bäume, der Bergungsvorrat, die
 * Entfesselungen, Kampfthemen, Resonanzregeln, Preise der Werkstattstufen, die Garderobe sowie die
 * öffentlichen Konstanten und Vorgabewerte von Domäne und Anwendung.
 *
 * <p>Knoten der Skill-Bäume werden einzeln in Verstärkungen umgerechnet (eine Laufbahn mit genau
 * einem Knoten). Summen über mehrere Knoten derselben Wirkung stehen bewusst in keinem Sollwert.
 */
final class TablesCatalogs {
    /** Kennung, die in keinem Katalog vorkommt. */
    private static final String UNKNOWN_ID = "unbekannt";

    /** Sektionen der Themenabfrage: je eine vor und nach den gültigen. */
    private static final int FIRST_SECTOR = -1, LAST_SECTOR = RoomGenerator.SECTORS;

    /** Werkstattstufen der Preistabelle: je eine unter und über dem gültigen Bereich. */
    private static final int FIRST_LEVEL = -1, LAST_LEVEL = Weapon.MAX_LEVEL + 1;

    /** Startwert der Standard-Startbedingungen in der Tabelle der Vorgaben. */
    private static final long STANDARD_SEED = 7_919;

    private final List<String> lines = new ArrayList<>();

    private TablesCatalogs() {}

    /**
     * @return Zeilen der Kataloge, Konstanten und Vorgaben
     */
    static List<String> lines() {
        var catalogs = new TablesCatalogs();
        catalogs.lines.add(TablesText.section("kataloge"));
        catalogs.unlocks();
        catalogs.skillNodes();
        catalogs.pools();
        catalogs.synergyRules();
        catalogs.weaponLevels();
        catalogs.wardrobe();
        catalogs.lines.add(TablesText.section("konstanten"));
        catalogs.constants();
        catalogs.lines.add(TablesText.section("vorgaben"));
        catalogs.defaults();
        catalogs.freshProfile();
        return catalogs.lines;
    }

    private static String index(String table, int index) {
        return String.format(Locale.ROOT, "%s #%03d", table, index);
    }

    private void unlocks() {
        var catalog = Unlock.catalog();
        for (int index = 0; index < catalog.size(); index++) {
            Unlock unlock = catalog.get(index);
            lines.add(
                    new Row(index("Archiv", index))
                            .put("kennung", unlock.id())
                            .put("kategorie", unlock.category())
                            .put("titel", unlock.title())
                            .put("text", unlock.description())
                            .put("kerne", unlock.cost())
                            .put("setzt_voraus", unlock.requires())
                            .put("auffindbar", Unlock.find(unlock.id()).isPresent())
                            .line());
        }
        lines.add(
                "Archiv unbekannte kennung auffindbar="
                        + TablesText.yesNo(Unlock.find(UNKNOWN_ID).isPresent()));
    }

    private void skillNodes() {
        var catalog = SkillNode.catalog();
        for (int index = 0; index < catalog.size(); index++)
            lines.add(node(index("Knoten", index), catalog.get(index)));
        lines.add(
                "Knoten unbekannte kennung auffindbar="
                        + TablesText.yesNo(SkillNode.find(UNKNOWN_ID).isPresent()));
    }

    private static String node(String head, SkillNode node) {
        DiverClass own = node.tree().classTree() ? node.tree().diver() : DiverClass.MECHANIC;
        DiverClass other = DiverClass.values()[(own.ordinal() + 1) % DiverClass.values().length];
        Career career = Career.NEW.with(node);
        return new Row(head)
                .put("kennung", node.id())
                .put("baum", node.tree())
                .put("titel", node.title())
                .put("wirkung", node.effect())
                .put("punkte", node.cost())
                .put("setzt_voraus", TablesText.orNothing(String.join(",", node.requires())))
                .put("spalte", node.column())
                .put("zeile", node.row())
                .put("art", node.perk())
                .put("staerke", node.amount())
                .put("waffe", node.weapon())
                .put("auffindbar", SkillNode.find(node.id()).isPresent())
                .put("im_tauchgang", TablesMeta.text(career.bonus(own)))
                .put("andere_klasse", TablesMeta.text(career.bonus(other)))
                .line();
    }

    private void pools() {
        lines.add("Bergungsvorrat: " + TablesText.names(Item.lootable()));
        lines.add("Entfesselungen: " + TablesText.names(Item.evolutions()));
        lines.add("Module anfangs im Vorrat: " + members(Item.values(), RunSetup.defaultItems()));
        lines.add(
                "Waffen anfangs im Vorrat: " + members(Weapon.values(), RunSetup.defaultWeapons()));
        lines.add("Modul unbekannter name lesbar=" + TablesText.name(Item.parse(UNKNOWN_ID)));
        lines.add("Modul kleingeschriebener name lesbar=" + TablesText.name(Item.parse("servo")));
        for (int sector = FIRST_SECTOR; sector <= LAST_SECTOR; sector++)
            lines.add(
                    "Kampfthemen sektion="
                            + sector
                            + ": "
                            + TablesText.names(Arrays.asList(RoomTheme.combatThemes(sector))));
    }

    /**
     * Mitglieder einer Menge in der Reihenfolge der Aufzählung, nie in der Reihenfolge der Menge.
     */
    private static <E extends Enum<E>> String members(E[] constants, Set<E> set) {
        var text = new StringJoiner(",");
        for (E constant : constants) if (set.contains(constant)) text.add(constant.name());
        return TablesText.orNothing(text.toString());
    }

    private void synergyRules() {
        Build everything = TablesRuns.build();
        for (Item item : Item.values()) everything.with(item, 1);
        lines.add("Resonanzregel alle module: " + TablesText.names(Synergy.activeIn(everything)));
        for (Synergy synergy : Synergy.values()) {
            Item first = synergy.first(), second = synergy.second();
            Map<Item, Integer> both = Map.of(first, 1, second, 1);
            lines.add(
                    new Row("Resonanzregel " + synergy.name())
                            .put("beide", TablesText.names(Synergy.activeIn(both)))
                            .put("nur_erstes", TablesText.names(Synergy.activeIn(Map.of(first, 1))))
                            .put("zweites_fehlt_noch", completed(Map.of(first, 1), second))
                            .put("erstes_fehlt_noch", completed(Map.of(second, 1), first))
                            .put("schon_aktiv", completed(both, first))
                            .put("ohne_module", completed(Map.of(), first))
                            .put("stufe_null", synergy.active(Map.of(first, 0, second, 1)))
                            .line());
        }
    }

    private static String completed(Map<Item, Integer> items, Item candidate) {
        return TablesText.names(Synergy.completedBy(items, candidate));
    }

    private void weaponLevels() {
        for (int level = FIRST_LEVEL; level <= LAST_LEVEL; level++)
            lines.add(
                    "Werkstattstufe "
                            + level
                            + " schadensfaktor="
                            + Weapon.levelMultiplier(level)
                            + " preis_der_naechsten="
                            + Weapon.upgradePrice(level));
    }

    private void wardrobe() {
        look("Anzugfarbe", "suit", DiverArt.SUIT_NAMES, DiverArt.SUITS);
        look("Helmform", "helmet", DiverArt.HELMET_NAMES, null);
        look("Visierfarbe", "visor", DiverArt.VISOR_NAMES, DiverArt.VISORS);
        look("Metallton", "trim", DiverArt.TRIM_NAMES, null);
    }

    private void look(String table, String category, String[] names, int[] colors) {
        for (int index = 0; index < names.length; index++) {
            var row = new Row(table + " #" + index).put("name", names[index]);
            if (colors != null) row.put("farbe", EnumGolden.color(colors[index]));
            row.put("freischaltung", Cosmetics.unlockId(category, index));
            lines.add(row.line());
        }
    }

    private void constants() {
        constant("sektionen", RoomGenerator.SECTORS);
        constant("raeume_je_sektion", RoomGenerator.SECTOR_ROOMS);
        constant("raeume", RoomGenerator.ROOM_COUNT);
        constant("eskalation_ab_raum", RoomGenerator.ESCALATION_START);
        constant("bildschirmbreite", GameRun.VIEW_WIDTH);
        constant("raumhoehe", GameRun.HEIGHT);
        constant("boden", GameRun.FLOOR);
        constant("dauer_huellenbruch", GameRun.BREACH_TIME);
        constant("hoechstens_lebende_gegner", GameRun.MAX_ALIVE);
        constant("wandabstand", RoomLayout.WALL);
        constant("figurenhoehe", Player.HEIGHT);
        constant("hoechste_druckstufe", RunSetup.MAX_PRESSURE);
        constant("hoechste_werkstattstufe", Weapon.MAX_LEVEL);
        constant("hoechste_meisterschaft", MetaBonus.MAX_MASTERY);
        constant("hoechste_krit_chance", StatSheet.MAX_CRIT);
        constant("hoechste_flaeche", StatSheet.MAX_AREA);
        constant("hoechstes_angriffstempo", StatSheet.MAX_ATTACK_SPEED);
        constant("knoten_bis_zum_arsenal", SkillTree.ARSENAL_GATE);
        constant("anzugfarben", Cosmetics.SUITS);
        constant("helmformen", Cosmetics.HELMETS);
        constant("visierfarben", Cosmetics.VISORS);
        constant("metalltoene", Cosmetics.TRIMS);
    }

    private void constant(String label, double value) {
        lines.add("Konstante " + label + "=" + value);
    }

    private void constant(String label, int value) {
        lines.add("Konstante " + label + "=" + value);
    }

    private void defaults() {
        lines.add("Vorgabe verstaerkungen: " + TablesMeta.fullText(MetaBonus.NONE));
        Loadout loadout = Loadout.DEFAULT;
        lines.add("Vorgabe vorbereitung: " + loadout(loadout));
        lines.add("Vorgabe einstellungen: " + settings(Settings.DEFAULT));
        lines.add("Vorgabe aussehen: " + cosmetics(Cosmetics.DEFAULT));
        lines.add("Vorgabe eingabe: " + input(InputFrame.NONE));
        for (DiverClass diver : DiverClass.values())
            lines.add("Vorgabe start " + diver.name() + ": " + setup(diver));
    }

    private static String loadout(Loadout loadout) {
        return "klasse="
                + loadout.diver().name()
                + " waffe="
                + loadout.weapon().name()
                + " modul="
                + loadout.module().name()
                + " druckstufe="
                + loadout.pressure()
                + " entdecker="
                + TablesText.yesNo(loadout.explorer());
    }

    private static String settings(Settings settings) {
        var text = new StringJoiner(" ");
        text.add("lautstaerke=" + settings.masterVolume()).add("musik=" + settings.musicVolume());
        text.add("ruhig=" + TablesText.yesNo(settings.reducedMotion()));
        text.add("vollbild=" + TablesText.yesNo(settings.fullscreen()));
        text.add("entdecker=" + TablesText.yesNo(settings.explorer()));
        text.add("wackeln=" + settings.screenShake());
        text.add("roehrenfilter=" + TablesText.yesNo(settings.retroFilter()));
        text.add("schadenszahlen=" + TablesText.yesNo(settings.damageNumbers()));
        return text.toString();
    }

    private static String cosmetics(Cosmetics look) {
        return "anzug="
                + look.suit()
                + " helm="
                + look.helmet()
                + " visier="
                + look.visor()
                + " metall="
                + look.trim();
    }

    private static String input(InputFrame input) {
        var text = new StringJoiner(" ");
        text.add("links=" + TablesText.yesNo(input.left()));
        text.add("rechts=" + TablesText.yesNo(input.right()));
        text.add("unten=" + TablesText.yesNo(input.down()));
        text.add("sprung=" + TablesText.yesNo(input.jump()));
        text.add("sprung_gehalten=" + TablesText.yesNo(input.jumpHeld()));
        text.add("ausweichen=" + TablesText.yesNo(input.dash()));
        text.add("angriff=" + TablesText.yesNo(input.attack()));
        text.add("modul=" + TablesText.yesNo(input.ability()));
        text.add("blick=" + input.aimDirection());
        text.add("heilen=" + TablesText.yesNo(input.heal()));
        return text.toString();
    }

    private static String setup(DiverClass diver) {
        RunSetup setup = RunSetup.standard(STANDARD_SEED, diver);
        var text = new StringJoiner(" ");
        text.add("startwert=" + setup.seed()).add("waffe=" + setup.weapon().name());
        text.add("modul=" + setup.module().name());
        text.add("entdecker=" + TablesText.yesNo(setup.explorer()));
        text.add("druckstufe=" + setup.pressure()).add("zusatzleben=" + setup.bonusHealth());
        text.add("zusatzsets=" + setup.bonusKits()).add("startschrott=" + setup.startSalvage());
        text.add("module=" + members(Item.values(), setup.itemPool()));
        text.add("waffen=" + members(Weapon.values(), setup.weaponPool()));
        text.add("verstaerkungen=" + TablesMeta.text(setup.meta()));
        return text.toString();
    }

    /** Was ein neues Profil freigibt und mitbringt. */
    private void freshProfile() {
        Profile profile = Profile.fresh();
        var text = new StringJoiner(" ");
        text.add("tauchgaenge=" + profile.runs()).add("siege=" + profile.wins());
        text.add("bester_raum=" + profile.bestRoom()).add("bester_zyklus=" + profile.bestCycle());
        text.add("abschuesse=" + profile.totalKills()).add("kerne=" + profile.cores());
        text.add("hoechste_druckstufe=" + profile.maxPressure());
        text.add("zusatzleben=" + profile.bonusHealth()).add("zusatzsets=" + profile.bonusKits());
        text.add("startschrott=" + profile.startSalvage());
        lines.add("Neues Profil: " + text);
        lines.add("Neues Profil vorbereitung: " + loadout(profile.loadout()));
        lines.add("Neues Profil einstellungen: " + settings(profile.settings()));
        lines.add("Neues Profil aussehen: " + cosmetics(profile.cosmetics()));
        lines.add("Neues Profil module: " + members(Item.values(), profile.itemPool()));
        freshOwnership(profile);
    }

    /** Was ein neues Profil besitzt, kaufen kann und wie es sich mit Einstellungen kopiert. */
    private void freshOwnership(Profile profile) {
        for (DiverClass diver : DiverClass.values())
            lines.add(
                    "Neues Profil klasse "
                            + diver.name()
                            + ": spielbar="
                            + TablesText.yesNo(profile.owns(diver))
                            + " waffen="
                            + members(Weapon.values(), profile.weaponPool(diver))
                            + " verstaerkungen="
                            + TablesMeta.text(profile.meta(diver)));
        var modules = new StringJoiner(",");
        for (ActiveModule module : ActiveModule.values())
            if (profile.owns(module)) modules.add(module.name());
        lines.add("Neues Profil aktive module: " + modules);
        lines.add("Neues Profil kaufbar: " + buyable(profile));
        Profile changed = profile.withSettings(Settings.DEFAULT.withExplorer(true));
        lines.add(
                "Neues Profil mit anderen einstellungen: "
                        + settings(changed.settings())
                        + " tauchgaenge="
                        + changed.runs());
        lines.add(
                "Neues Profil besitzt: ohne_kennung="
                        + TablesText.yesNo(profile.owns((String) null))
                        + " unbekannte_kennung="
                        + TablesText.yesNo(profile.owns(UNKNOWN_ID))
                        + " verfluchtes_modul="
                        + TablesText.yesNo(profile.owns(Item.GLASS_HULL))
                        + " gesperrtes_modul="
                        + TablesText.yesNo(profile.owns(Item.COMPASS)));
    }

    private static String buyable(Profile profile) {
        var text = new StringJoiner(",");
        for (Unlock unlock : Unlock.catalog()) if (profile.canBuy(unlock)) text.add(unlock.id());
        return TablesText.orNothing(text.toString());
    }
}
