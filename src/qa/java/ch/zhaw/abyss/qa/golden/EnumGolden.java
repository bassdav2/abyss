package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.application.Achievement;
import ch.zhaw.abyss.application.Profile;
import ch.zhaw.abyss.application.SkillTree;
import ch.zhaw.abyss.application.Unlock;
import ch.zhaw.abyss.domain.ActiveModule;
import ch.zhaw.abyss.domain.Affix;
import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.Enemy;
import ch.zhaw.abyss.domain.EnemyKind;
import ch.zhaw.abyss.domain.Fixture;
import ch.zhaw.abyss.domain.GameEvent;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.Hazard;
import ch.zhaw.abyss.domain.Interaction;
import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.Lance;
import ch.zhaw.abyss.domain.Offer;
import ch.zhaw.abyss.domain.Pickup;
import ch.zhaw.abyss.domain.Projectile;
import ch.zhaw.abyss.domain.Rarity;
import ch.zhaw.abyss.domain.RoomCondition;
import ch.zhaw.abyss.domain.RoomPlan;
import ch.zhaw.abyss.domain.RoomTheme;
import ch.zhaw.abyss.domain.ShrineDeal;
import ch.zhaw.abyss.domain.Status;
import ch.zhaw.abyss.domain.SupplyCrate;
import ch.zhaw.abyss.domain.Swing;
import ch.zhaw.abyss.domain.Synergy;
import ch.zhaw.abyss.domain.Telegraph;
import ch.zhaw.abyss.domain.Threat;
import ch.zhaw.abyss.domain.Weapon;
import ch.zhaw.abyss.qa.golden.TablesText.Row;
import ch.zhaw.abyss.ui.art.DiverArt;
import ch.zhaw.abyss.ui.art.EnemyArt;
import ch.zhaw.abyss.ui.art.RoomArt;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.render.Effects;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

/**
 * Sollwerte der Datentabellen: jede öffentlich erreichbare Aufzählung der Produktion mit ihren
 * Konstanten, deren Ordnungszahl und den Werten, die Verhalten tragen. Ordnungszahlen wandern als
 * Beträge in Ereignisse und entscheiden Reihenfolgen; Namen stehen in Spielständen. Beides ist
 * heute durch nichts anderes festgehalten.
 *
 * <p>Die Tabellen sind hier ausgeschrieben: je Aufzählung eine Zeile im Quelltext dieser Klasse,
 * die genau die verhaltenstragenden Abfragen nennt. Es gibt keine Reflexion; eine umbenannte
 * Abfrage bricht die Übersetzung dieser Klasse, nicht den Sollwert. Die Abschnittsnamen in der
 * Solldatei sind feste deutsche Wörter, damit Aufzählungen umbenannt und verschoben werden können.
 *
 * <p>Danach folgen die Kataloge und Vorgaben ({@link TablesCatalogs}), das Profil mit
 * Freischaltungen ({@link TablesProfile}), die Regeln der Laufbahn ({@link TablesCareer}), die
 * Wertegrenzen der Datensätze ({@link TablesLimits}) und die Grenzen des Fortsetzens ({@link
 * TablesRestore}).
 */
public final class EnumGolden {
    /** Name der Solldatei in der portablen Stufe. */
    public static final String FILE = "enums.txt";

    /**
     * Aufzählungen der Produktion, die von aussen nicht erreichbar sind und deshalb in keiner
     * Tabelle stehen: die Schadensquelle der Kampfregeln (paketintern in der Domäne), Schlagzeug,
     * Wellenform und Spielweise der Klangerzeugung (paketintern in der Musik) und die Bildschirme
     * des Hauptfensters (privat). Ihr Verhalten sichern die Läufe, der Ton und die Bildschirme.
     */
    public static final int UNREACHABLE_ENUMS = 5;

    /** Stellen einer Farbe in Hexadezimalschreibweise (Alpha, Rot, Grün, Blau). */
    private static final int COLOR_HEX_DIGITS = 8;

    private final List<String> lines = new ArrayList<>();
    private final Map<Object, String> listed = new IdentityHashMap<>();

    private EnumGolden() {}

    /**
     * @return alle Zeilen der Solldatei
     */
    public static List<String> lines() {
        var golden = new EnumGolden();
        golden.build();
        golden.lines.addAll(TablesCatalogs.lines());
        golden.lines.addAll(TablesProfile.lines());
        golden.lines.addAll(TablesCareer.lines());
        golden.lines.addAll(TablesLimits.lines());
        golden.lines.addAll(TablesRestore.lines());
        return golden.lines;
    }

    /**
     * @return Zahl der Aufzählungen, die eine eigene Tabelle haben; zusammen mit {@link
     *     #UNREACHABLE_ENUMS} muss sie der Zahl der Aufzählungen im Quelltext der Produktion
     *     entsprechen
     */
    public static int enumTableCount() {
        var golden = new EnumGolden();
        golden.build();
        return golden.listed.size();
    }

    private void build() {
        lines.add(TablesText.section("aufzaehlungen der domaene"));
        figures();
        equipment();
        enemies();
        rooms();
        rewards();
        runState();
        lines.add(TablesText.section("aufzaehlungen der anwendung"));
        application();
        lines.add(TablesText.section("aufzaehlungen der oberflaeche"));
        presentation();
    }

    /**
     * Schreibt die Tabelle einer Aufzählung: eine Zeile je Konstante mit Ordnungszahl und Name,
     * danach die genannten Werte.
     */
    private <E extends Enum<E>> void table(String title, E[] constants, BiConsumer<Row, E> values) {
        if (constants.length > 0 && listed.put(constants[0], title) != null)
            throw new IllegalStateException("Aufzählung doppelt in der Liste: " + title);
        for (E constant : constants) {
            var row = Row.of(title, constant);
            values.accept(row, constant);
            lines.add(row.line());
        }
    }

    /** Tabelle einer Aufzählung ohne eigene Werte: Ordnungszahl und Name tragen das Verhalten. */
    private <E extends Enum<E>> void table(String title, E[] constants) {
        table(title, constants, (row, constant) -> {});
    }

    private void figures() {
        table(
                "Klasse",
                DiverClass.values(),
                (row, diver) ->
                        row.put("titel", diver.title())
                                .put("text", diver.description())
                                .put("leben", diver.health())
                                .put("tempo", diver.speed())
                                .put("waffe", diver.weapon())
                                .put("modul", diver.module())
                                .put("kerne", diver.unlockCost())
                                .put("kennung", Unlock.of(diver)));
        table(
                "Aktives Modul",
                ActiveModule.values(),
                (row, module) ->
                        row.put("titel", module.title())
                                .put("text", module.description())
                                .put("energie", module.cost())
                                .put("abklingzeit", module.cooldown())
                                .put("anfangs_frei", module.startsUnlocked())
                                .put("kerne", module.unlockCost())
                                .put("kennung", Unlock.of(module)));
        table("Zustand", Status.values());
    }

    private void equipment() {
        table("Waffe", Weapon.values(), EnumGolden::weapon);
        for (Weapon weapon : Weapon.values()) swings(weapon);
        table("Schlagart", Swing.Style.values());
        table(
                "Seltenheit",
                Rarity.values(),
                (row, rarity) ->
                        row.put("titel", rarity.title())
                                .put("preis", rarity.price())
                                .put("gewicht", rarity.weight()));
        table("Modul", Item.values(), EnumGolden::item);
        table(
                "Resonanz",
                Synergy.values(),
                (row, synergy) ->
                        row.put("titel", synergy.title())
                                .put("erstes", synergy.first())
                                .put("zweites", synergy.second())
                                .put("wirkung", synergy.effect()));
    }

    private static void weapon(Row row, Weapon weapon) {
        row.put("titel", weapon.title())
                .put("text", weapon.description())
                .put("schlaege", weapon.combo().size())
                .put("krit", weapon.critBonus())
                .put("brand", weapon.burnChance())
                .put("anfangs_frei", weapon.startsUnlocked())
                .put("kettenblitz", weapon.chains())
                .put("laufbahn", weapon.career())
                .put("kerne", weapon.unlockCost())
                .put("kennung", Unlock.of(weapon));
    }

    /** Je Schlag der Bodenkombination und für den Luftangriff eine Zeile mit allen Werten. */
    private void swings(Weapon weapon) {
        for (int index = 0; index < weapon.combo().size(); index++)
            lines.add(swing("Waffe " + weapon.name() + " schlag " + (index + 1), weapon, index));
        lines.add(swing("Waffe " + weapon.name() + " luft", weapon, -1));
    }

    private static String swing(String head, Weapon weapon, int index) {
        Swing swing = index < 0 ? weapon.air() : weapon.combo().get(index);
        return new Row(head)
                .put("art", swing.style())
                .put("ausholen", swing.windup())
                .put("treffer", swing.active())
                .put("nachlauf", swing.recovery())
                .put("reichweite", swing.reach())
                .put("hoehe", swing.height())
                .put("schaden", swing.damage())
                .put("rueckstoss", swing.knockback())
                .put("vorstoss", swing.lunge())
                .put("dauer", swing.duration())
                .put("abbruch", swing.cancelTime())
                .put("geschoss", swing.ranged())
                .line();
    }

    private static void item(Row row, Item item) {
        row.put("titel", item.title())
                .put("wirkung", item.effect())
                .put("text", item.description())
                .put("seltenheit", item.rarity())
                .put("stufen", item.maxStacks())
                .put("anfangs_frei", item.startsUnlocked())
                .put("verflucht", item.cursed())
                .put("kerne", item.unlockCost())
                .put("entfesselung", item.evolution())
                .put("grundlage", item.base())
                .put("partner", item.partner())
                .put("entfesselt_zu", Item.evolutionOf(item))
                .put("kennung", Unlock.of(item))
                .put("lesbar", Item.parse(item.name()) == item);
    }

    private void enemies() {
        table("Gegnerart", EnemyKind.values(), EnumGolden::enemyKind);
        table(
                "Elite-Eigenschaft",
                Affix.values(),
                (row, affix) ->
                        row.put("titel", affix.title())
                                .put("text", affix.description())
                                .put("elite", affix.elite()));
        table("Gegnerzustand", Enemy.State.values());
        table("Vorwarnung", Telegraph.Shape.values());
        table("Geschoss", Projectile.Kind.values());
        table("Lanze", Lance.Style.values());
    }

    private static void enemyKind(Row row, EnemyKind kind) {
        row.put("titel", kind.title())
                .put("leben", kind.baseHealth())
                .put("breite", kind.baseWidth())
                .put("hoehe", kind.baseHeight())
                .put("bedrohung", kind.threat())
                .put("ab_sektion", kind.minSector())
                .put("schrott", kind.salvage())
                .put("waechter", kind.boss())
                .put("schwarm", kind.swarm())
                .put("ortsfest", kind.stationary())
                .put("fliegt", kind.flying())
                .put("gedeckt", kind.guarded())
                .put("panzer", kind.armor());
    }

    private void rooms() {
        table("Raumart", RoomPlan.Kind.values());
        table(
                "Raumthema",
                RoomTheme.values(),
                (row, theme) -> row.put("titel", theme.title()).put("sektion", theme.sector()));
        table(
                "Raumzustand",
                RoomCondition.values(),
                (row, condition) ->
                        row.put("titel", condition.title()).put("text", condition.description()));
        table(
                "Bedrohung",
                Threat.values(),
                (row, threat) ->
                        row.put("titel", threat.title())
                                .put("text", threat.description())
                                .put("hilft", threat.counter()));
        table(
                "Anlage",
                Fixture.Kind.values(),
                (row, kind) -> row.put("titel", kind.title()).put("breite", kind.width()));
        table("Gefahr", Hazard.Kind.values());
        table("Kiste", SupplyCrate.Kind.values());
    }

    private void rewards() {
        table("Angebotsart", Offer.Type.values(), EnumGolden::offerType);
        table(
                "Kapellenhandel",
                ShrineDeal.values(),
                (row, deal) ->
                        row.put("titel", deal.title())
                                .put("opfer", deal.cost())
                                .put("lohn", deal.reward()));
        table("Fundstueck", Pickup.Kind.values());
    }

    /** Titel und Wirkung je Angebotsart; Modul und Waffe mit je einer Beispiel-Nutzlast. */
    private static void offerType(Row row, Offer.Type type) {
        Offer offer =
                switch (type) {
                    case ITEM -> Offer.item(Item.SERVO, 0);
                    case WEAPON -> Offer.weapon(Weapon.KNIVES, 0);
                    default -> Offer.service(type, 0);
                };
        row.put("titel", offer.title()).put("wirkung", offer.effect());
    }

    private void runState() {
        table("Phase", GameRun.Phase.values());
        table(
                "Interaktion",
                Interaction.values(),
                (row, interaction) ->
                        row.put("taste", interaction.key()).put("text", interaction.label()));
        table("Ereignis", GameEvent.Type.values());
    }

    private void application() {
        table(
                "Logbuch",
                Achievement.values(),
                (row, entry) ->
                        row.put("titel", entry.title())
                                .put("text", entry.description())
                                .put("kerne", entry.reward()));
        var fresh = Profile.fresh();
        table(
                "Skill-Baum",
                SkillTree.values(),
                (row, tree) ->
                        row.put("reiter", tree.tab())
                                .put("titel", tree.title())
                                .put("klasse", tree.diver())
                                .put("klassenbaum", tree.classTree())
                                .put("bedingung", tree.requirement())
                                .put("knoten", tree.nodes().size())
                                .put("offen_im_neuen_profil", tree.open(fresh)));
        table("Knotenwirkung", SkillTree.Perk.values());
        table(
                "Archivkategorie",
                Unlock.Category.values(),
                (row, category) -> row.put("titel", category.title()));
    }

    private void presentation() {
        table("Figurenanimation", DiverArt.Anim.values());
        table(
                "Gegneranimation",
                EnemyArt.Anim.values(),
                (row, animation) -> row.put("bilder", animation.frames()));
        table("Requisit", RoomArt.PropKind.values());
        table(
                "Farbfamilie",
                Gui.Tone.values(),
                (row, tone) -> row.put("leuchtfarbe", color(tone.glow())));
        table("Tastaturrichtung", Gui.Nav.values());
        table("Partikel", Effects.Kind.values());
    }

    /**
     * @param argb Farbe mit Deckkraft
     * @return acht Hexadezimalziffern
     */
    static String color(int argb) {
        String digits = Integer.toHexString(argb);
        return "0".repeat(COLOR_HEX_DIGITS - digits.length()) + digits;
    }
}
