package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.application.Cosmetics;
import ch.zhaw.abyss.domain.ActiveModule;
import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.EnemyKind;
import ch.zhaw.abyss.domain.Item;
import ch.zhaw.abyss.domain.Rarity;
import ch.zhaw.abyss.domain.RoomGenerator;
import ch.zhaw.abyss.domain.RoomPlan;
import ch.zhaw.abyss.domain.SupplyCrate;
import ch.zhaw.abyss.domain.Swing;
import ch.zhaw.abyss.domain.Weapon;
import ch.zhaw.abyss.ui.art.DiverArt;
import ch.zhaw.abyss.ui.art.EnemyArt;
import ch.zhaw.abyss.ui.art.IconArt;
import ch.zhaw.abyss.ui.art.PropArt;
import ch.zhaw.abyss.ui.art.RoomArt;
import ch.zhaw.abyss.ui.pixel.Sprite;

import java.util.ArrayList;
import java.util.List;

/**
 * Golden-Master-Ziel «Grafiken»: hält jede prozedural gemalte Pixelgrafik fest. Je Animation
 * entsteht eine Zeile mit Breite, Höhe, Ankerpunkt und je einem Hash der Farbebene und der
 * Leuchtebene jedes Einzelbilds: die Taucherfigur für alle Klassen und Waffen sowie für jedes
 * Aussehen, alle Gegner und Wächter samt der vergrösserten Kolosse, alle Symbole, alle Requisiten
 * und die Raumhintergründe mit Lichtern, animierten Elementen, Vordergrund und Fenstern.
 *
 * <p>Die Grafiken rechnen mit Winkelfunktionen; die Sollwerte gehören deshalb in die Referenzstufe.
 * Die erste abweichende Zeile nennt die betroffene Grafik.
 */
public final class ArtGolden {
    /** Solldatei: alle gemalten Grafiken, Referenzstufe. */
    public static final String FILE = "art.txt";

    /** Vergrösserung der Kolosse gegenüber der gewöhnlichen Gegnergrafik. */
    public static final double GIANT_FACTOR = 1.45;

    /** Startwerte der Routen, deren Räume gemalt werden. */
    private static final List<Long> ROOM_SEEDS = List.of(7919L, 2024L, 31337L);

    /** Ordnungszahl der Klasse, die jede Kombination von Visier und Metallton durchläuft. */
    private static final int FULL_LOOK_DIVER = 0;

    /** Versatz des Metalltons je Helm bei den Klassen mit wechselnder Kombination. */
    private static final int TRIM_STRIDE = 3;

    /** Zahl der Zyklen je Startwert, ab Zyklus 0. */
    private static final int ROOM_CYCLES = 2;

    /** Druckstufe der gemalten Routen. */
    private static final int ROOM_PRESSURE = 0;

    /**
     * Zahl der geprüften Animationsbilder je Requisit: die vier, die das Spiel zeigt, und vier
     * darüber hinaus, weil die Bildnummer beim Malen gefaltet wird.
     */
    private static final int PROP_FRAMES = 8;

    /** Zahl der geprüften Öffnungsgrade des Ausgangsschotts: 0 bis 4 und einer darüber hinaus. */
    private static final int DOOR_STEPS = 6;

    /** Name, für den es weder ein Symbol noch eine kleine Grafik gibt (Ersatzgrafik). */
    private static final String UNKNOWN_NAME = "unbekannt";

    /** Benannte Symbole für Ressourcen und Raumarten. */
    private static final List<String> SYMBOL_NAMES =
            List.of(
                    "scrap",
                    "core",
                    "kit",
                    "heart",
                    "energy",
                    "dash",
                    "lock",
                    "skull",
                    "chest",
                    "combat",
                    "elite",
                    "boss",
                    "shop",
                    "shrine",
                    "workshop",
                    "cache",
                    UNKNOWN_NAME);

    /** Benannte kleine Grafiken für Beute und Geschosse. */
    private static final List<String> SMALL_NAMES =
            List.of(
                    "scrap0",
                    "scrap1",
                    "health",
                    "energy",
                    "core",
                    "harpoon",
                    "eharpoon",
                    "torpedo",
                    "mine",
                    "cryo",
                    "drone0",
                    "drone1",
                    UNKNOWN_NAME);

    private ArtGolden() {}

    /**
     * @return alle Zeilen der Solldatei {@link #FILE}
     */
    public static List<String> lines() {
        var lines = new ArrayList<String>();
        lines.addAll(diverCatalog());
        lines.addAll(divers());
        lines.addAll(diverLooks());
        lines.addAll(enemies());
        lines.addAll(icons());
        lines.addAll(props());
        lines.addAll(rooms());
        return lines;
    }

    /**
     * @return Masse der Taucherfigur, Kataloge der Garderobe und Zuordnung der Angriffsarten
     */
    public static List<String> diverCatalog() {
        var lines = new ArrayList<String>();
        lines.add(
                "taucher mass kante="
                        + DiverArt.SIZE
                        + " anker="
                        + DiverArt.ANCHOR_X
                        + ","
                        + DiverArt.ANCHOR_Y);
        lines.addAll(wardrobe("anzug", DiverArt.SUITS, DiverArt.SUIT_NAMES));
        lines.addAll(wardrobe("visier", DiverArt.VISORS, DiverArt.VISOR_NAMES));
        lines.add("taucher helme " + String.join(",", DiverArt.HELMET_NAMES));
        lines.add("taucher metalle " + String.join(",", DiverArt.TRIM_NAMES));
        for (var style : Swing.Style.values())
            lines.add("taucher angriff " + style.name() + " zeigt " + DiverArt.of(style).name());
        return lines;
    }

    private static List<String> wardrobe(String part, int[] colors, String[] names) {
        var lines = new ArrayList<String>();
        for (int index = 0; index < colors.length; index++)
            lines.add(
                    "taucher "
                            + part
                            + " "
                            + index
                            + " farbe="
                            + ArtGoldenSprites.colorText(colors[index])
                            + " name="
                            + names[index]);
        return lines;
    }

    /**
     * @return je Klasse, Waffe und Animation eine Zeile mit dem Standardaussehen
     */
    public static List<String> divers() {
        var lines = new ArrayList<String>();
        for (var diver : DiverClass.values())
            for (var weapon : Weapon.values()) {
                var animations = DiverArt.build(Cosmetics.DEFAULT, weapon, diver);
                for (var anim : DiverArt.Anim.values())
                    lines.add(
                            "taucher klasse="
                                    + diver.name()
                                    + " waffe="
                                    + weapon.name()
                                    + " anim="
                                    + anim.name()
                                    + " "
                                    + ArtGoldenSprites.framesText(animations.get(anim)));
            }
        return lines;
    }

    /**
     * @return je Klasse, Helm und Anzug eine Zeile mit einem Hash über alle Animationen je Visier
     *     und Metallton. Die erste Klasse durchläuft jede Kombination von Visier und Metallton, die
     *     übrigen eine wechselnde; jede Klasse trägt dabei ihre Startwaffe
     */
    public static List<String> diverLooks() {
        var lines = new ArrayList<String>();
        for (var diver : DiverClass.values())
            for (int helmet = 0; helmet < Cosmetics.HELMETS; helmet++)
                for (int suit = 0; suit < Cosmetics.SUITS; suit++)
                    lines.add(lookLine(diver, helmet, suit));
        return lines;
    }

    private static String lookLine(DiverClass diver, int helmet, int suit) {
        var line =
                new StringBuilder("aussehen klasse=")
                        .append(diver.name())
                        .append(" waffe=")
                        .append(diver.weapon().name())
                        .append(" helm=")
                        .append(helmet)
                        .append(" anzug=")
                        .append(suit);
        for (var look : looks(diver, helmet, suit)) {
            var hash = new Hash64();
            ArtGoldenSprites.digest(
                    hash, DiverArt.build(look, diver.weapon(), diver), DiverArt.Anim.values());
            line.append(" v").append(look.visor()).append("m").append(look.trim()).append("=");
            line.append(hash.hex());
        }
        return line.toString();
    }

    /**
     * @return für die erste Klasse alle Kombinationen von Visier und Metallton, sonst genau eine,
     *     die mit Helm und Anzug wechselt, damit jede Klasse jedes Visier und jeden Metallton trägt
     */
    private static List<Cosmetics> looks(DiverClass diver, int helmet, int suit) {
        if (diver.ordinal() != FULL_LOOK_DIVER)
            return List.of(
                    new Cosmetics(
                            suit,
                            helmet,
                            (helmet + suit) % Cosmetics.VISORS,
                            (helmet * TRIM_STRIDE + suit) % Cosmetics.TRIMS));
        var looks = new ArrayList<Cosmetics>();
        for (int visor = 0; visor < Cosmetics.VISORS; visor++)
            for (int trim = 0; trim < Cosmetics.TRIMS; trim++)
                looks.add(new Cosmetics(suit, helmet, visor, trim));
        return looks;
    }

    /**
     * @return Bildzahl je Animation, dann je Gegnerart und Animation eine Zeile für die gewöhnliche
     *     Grafik und eine für den Koloss
     */
    public static List<String> enemies() {
        var lines = new ArrayList<String>();
        for (var anim : EnemyArt.Anim.values())
            lines.add("gegner animation " + anim.name() + " bilder=" + anim.frames());
        for (var kind : EnemyKind.values()) {
            var animations = EnemyArt.build(kind);
            for (var anim : EnemyArt.Anim.values()) {
                String context = " art=" + kind.name() + " anim=" + anim.name() + " ";
                var frames = animations.get(anim);
                lines.add("gegner" + context + ArtGoldenSprites.framesText(frames));
                lines.add("koloss" + context + ArtGoldenSprites.framesText(giants(frames)));
            }
        }
        return lines;
    }

    private static List<Sprite> giants(List<Sprite> frames) {
        var scaled = new ArrayList<Sprite>();
        for (var frame : frames) scaled.add(frame.scaled(GIANT_FACTOR));
        return scaled;
    }

    /**
     * @return je Modul, Waffe, Fähigkeit und benanntem Symbol eine Zeile, dazu die Rahmenfarben der
     *     Seltenheiten
     */
    public static List<String> icons() {
        var lines = new ArrayList<String>();
        lines.add("symbol mass kante=" + IconArt.SIZE);
        for (var item : Item.values())
            lines.add(iconLine("modul", item.name(), IconArt.item(item), IconArt.item(item)));
        for (var weapon : Weapon.values())
            lines.add(
                    iconLine(
                            "waffe",
                            weapon.name(),
                            IconArt.weapon(weapon),
                            IconArt.weapon(weapon)));
        for (var module : ActiveModule.values())
            lines.add(
                    iconLine(
                            "faehigkeit",
                            module.name(),
                            IconArt.module(module),
                            IconArt.module(module)));
        for (String name : SYMBOL_NAMES)
            lines.add(iconLine("zeichen", name, IconArt.misc(name), IconArt.misc(name)));
        for (var rarity : Rarity.values())
            lines.add(
                    "symbol rahmenfarbe "
                            + rarity.name()
                            + " "
                            + ArtGoldenSprites.colorText(IconArt.rarityColor(rarity)));
        return lines;
    }

    private static String iconLine(String group, String name, Sprite first, Sprite second) {
        return "symbol " + group + " " + name + " " + cachedText(first, second);
    }

    /**
     * @param first Ergebnis des ersten Aufrufs
     * @param second Ergebnis des zweiten Aufrufs mit denselben Angaben
     * @return Klartext des Einzelbilds und ob der zweite Aufruf dasselbe Objekt geliefert hat
     */
    private static String cachedText(Sprite first, Sprite second) {
        return ArtGoldenSprites.spriteText(first)
                + " zwischengespeichert="
                + (first == second ? "ja" : "nein");
    }

    /**
     * @return je Requisit und Animationsbild eine Zeile: Kisten, Bergungskapsel, Händlerin, Altar,
     *     Werkbank, Ausgangsschott und die kleinen Grafiken für Beute und Geschosse
     */
    public static List<String> props() {
        var lines = new ArrayList<String>();
        for (var kind : SupplyCrate.Kind.values())
            lines.add(
                    "requisit kiste "
                            + kind.name()
                            + " "
                            + cachedText(PropArt.crate(kind), PropArt.crate(kind)));
        for (int frame = 0; frame < PROP_FRAMES; frame++) lines.addAll(animatedProps(frame));
        for (int open = 0; open < DOOR_STEPS; open++)
            lines.add(
                    "requisit schott offen="
                            + open
                            + " "
                            + cachedText(PropArt.door(open), PropArt.door(open)));
        for (String name : SMALL_NAMES)
            lines.add(
                    "requisit klein "
                            + name
                            + " "
                            + cachedText(PropArt.small(name), PropArt.small(name)));
        return lines;
    }

    private static List<String> animatedProps(int frame) {
        String at = " bild=" + frame + " ";
        return List.of(
                "requisit kapsel zu" + at + ArtGoldenSprites.spriteText(PropArt.pod(false, frame)),
                "requisit kapsel offen"
                        + at
                        + ArtGoldenSprites.spriteText(PropArt.pod(true, frame)),
                "requisit haendlerin" + at + ArtGoldenSprites.spriteText(PropArt.merchant(frame)),
                "requisit altar bereit"
                        + at
                        + ArtGoldenSprites.spriteText(PropArt.shrine(frame, false)),
                "requisit altar verbraucht"
                        + at
                        + ArtGoldenSprites.spriteText(PropArt.shrine(frame, true)),
                "requisit werkbank" + at + ArtGoldenSprites.spriteText(PropArt.workbench(frame)));
    }

    /**
     * @return Masse der Raumstreifen, dann je Raum der festen Routen eine Zeile mit Pixeln,
     *     Lichtern, animierten Elementen, Vordergrund, Fenstern und Farbstimmung
     */
    public static List<String> rooms() {
        var lines = new ArrayList<String>();
        lines.add(
                "raum mass hoehe="
                        + RoomArt.HEIGHT
                        + " boden="
                        + RoomArt.FLOOR
                        + " massstab="
                        + Hash64.bits(RoomArt.PX));
        for (long seed : ROOM_SEEDS)
            for (int cycle = 0; cycle < ROOM_CYCLES; cycle++) {
                var generator = new RoomGenerator(seed, cycle, ROOM_PRESSURE);
                for (int depth = 0; depth < RoomGenerator.ROOM_COUNT; depth++)
                    for (var plan : generator.choices(depth))
                        lines.add(roomLine(seed, cycle, plan));
            }
        return lines;
    }

    private static String roomLine(long seed, int cycle, RoomPlan plan) {
        var art = RoomArt.build(plan, seed);
        var planHash = new Hash64();
        StateDigest.plan(planHash, plan);
        return "raum startwert="
                + seed
                + " "
                + StateDigest.roomText(plan, cycle)
                + " thema="
                + plan.theme().name()
                + " plan="
                + planHash.hex()
                + " breite="
                + art.width()
                + " pixel="
                + new Hash64().add(art.pixels()).hex()
                + " lichter="
                + lightsText(art)
                + " elemente="
                + propsText(art)
                + " vordergrund="
                + foregroundText(art)
                + " fenster="
                + windowsText(art)
                + " stimmung="
                + moodText(art);
    }

    private static String lightsText(RoomArt art) {
        var hash = new Hash64();
        for (var light : art.lights())
            hash.add(light.x())
                    .add(light.y())
                    .add(light.radius())
                    .add(light.color())
                    .add(light.intensity())
                    .add(light.flicker());
        return art.lights().size() + ":" + hash.hex();
    }

    private static String propsText(RoomArt art) {
        var hash = new Hash64();
        for (var prop : art.props())
            hash.ordinal(prop.kind())
                    .add(prop.x())
                    .add(prop.y())
                    .add(prop.w())
                    .add(prop.h())
                    .add(prop.color());
        return art.props().size() + ":" + hash.hex();
    }

    private static String foregroundText(RoomArt art) {
        var hash = new Hash64();
        for (var shape : art.foreground()) hash.add(shape.kind()).add(shape.x()).add(shape.size());
        return art.foreground().size() + ":" + hash.hex();
    }

    private static String windowsText(RoomArt art) {
        var hash = new Hash64();
        for (var window : art.windows())
            hash.add(window.x()).add(window.y()).add(window.w()).add(window.h());
        return art.windows().size() + ":" + hash.hex();
    }

    private static String moodText(RoomArt art) {
        return ArtGoldenSprites.colorText(art.ambient())
                + "/"
                + Hash64.bits(art.ambientLevel())
                + "/"
                + ArtGoldenSprites.colorText(art.accent())
                + "/"
                + ArtGoldenSprites.colorText(art.lamp());
    }
}
