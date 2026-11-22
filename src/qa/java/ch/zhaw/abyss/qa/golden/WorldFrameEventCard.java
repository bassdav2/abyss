package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.application.Cosmetics;
import ch.zhaw.abyss.application.Settings;
import ch.zhaw.abyss.domain.EnemyKind;
import ch.zhaw.abyss.domain.GameEvent;
import ch.zhaw.abyss.domain.GameEvent.Type;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.Synergy;
import ch.zhaw.abyss.domain.Threat;
import ch.zhaw.abyss.ui.pixel.PixelFont;
import ch.zhaw.abyss.ui.render.SpriteBank;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;

/**
 * Musterkarte der Ereignisse: meldet der Darstellung jede Ereignisart einzeln, mit den Beträgen und
 * Texten, an denen sie verzweigt, und zeichnet die Bilder danach. Der Testspieler löst in den
 * Szenen nicht jedes Ereignis aus; hier ist jede Übersetzung eines Ereignisses in Funken, Ringe,
 * Blitze, Kamerawackeln, Trefferpause, Zeitlupe, Meldungen und Banner einmal festgehalten.
 *
 * <p>Alle Muster laufen nacheinander in einem ruhigen Raum (Händlerin) mit einer Darstellung; vor
 * jedem Muster werden die laufenden Effekte entfernt. Zufallsgenerator, Kamera und das Kontingent
 * der Trefferpausen laufen weiter: Weicht ein Muster ab, können spätere Zeilen mit abweichen, die
 * erste abweichende Zeile nennt aber das Ereignis.
 */
public final class WorldFrameEventCard {
    /** Art der Einheit am Anfang jeder Zeile der Musterkarte. */
    public static final String UNIT = "ereignis";

    /** Bilder je Muster: eine Drittelsekunde, in der Effekte entstehen und Meldungen einblenden. */
    private static final int FRAMES = 5;

    /** Bilder der Muster, deren Anzeige langsamer einblendet: Auftritt eines Wächters. */
    private static final int SLOW_FRAMES = 12;

    /** Bilder vor dem ersten Muster, bis das Schott des Raumwechsels offen ist. */
    private static final int WARM_UP_FRAMES = 9;

    /** Abstand der Ereignisse rechts von der Figur in Welteinheiten. */
    private static final double OFFSET = 120;

    /** Abstand des zweiten Punkts eines Kettenblitzes vom ersten in Welteinheiten. */
    private static final double LINK_LENGTH = 220;

    /** Zahl gleichzeitiger Ereignisse, die jedes Effektkontingent eines Bildes überschreitet. */
    private static final int FLOOD = 45;

    /**
     * Ein Muster der Karte.
     *
     * @param name Name in der Sollzeile
     * @param frames Zahl der Bilder nach dem Ereignis
     * @param events Ereignisse, die im ersten Bild gemeldet werden
     */
    private record Sample(String name, int frames, List<GameEvent> events) {}

    private final WorldFrameImages images;
    private final WorldFrameStage stage;
    private final GameRun run;
    private final double x;
    private final double y;
    private final List<Sample> samples = new ArrayList<>();
    private final EnumSet<Type> covered = EnumSet.noneOf(Type.class);

    /**
     * @param font Pixelschrift
     * @param bank Grafikspeicher
     * @param images Ablage für Soll- und Ist-Bilder
     */
    public WorldFrameEventCard(PixelFont font, SpriteBank bank, WorldFrameImages images) {
        this.images = images;
        this.stage = new WorldFrameStage(font, bank, Settings.DEFAULT, Cosmetics.DEFAULT);
        this.run = WorldFrameCatalog.Entry.of(0, 2, 1, WorldFrameCatalog.Gear.STARTER).run();
        this.x = run.view().player().x() + OFFSET;
        this.y = run.view().player().centerY();
    }

    /**
     * Meldet jedes Muster und zeichnet seine Bilder.
     *
     * @return eine Zeile je Muster
     * @throws IllegalStateException wenn eine Ereignisart in der Karte fehlt
     */
    public List<String> lines() {
        collect();
        var missing = EnumSet.complementOf(covered);
        if (!missing.isEmpty())
            throw new IllegalStateException("Musterkarte ohne Ereignisarten: " + missing);
        var lines = new ArrayList<String>();
        double frameSeconds = 1.0 / WorldFrameCatalog.STANDARD_RATE;
        stage.begin(run);
        var warmUp = track("anlauf", WARM_UP_FRAMES);
        new WorldFrameScript(stage, warmUp, frameSeconds)
                .play(run, WARM_UP_FRAMES, WorldFrameScript.IDLE);
        lines.add(warmUp.line(stage, ""));
        for (var sample : samples) {
            stage.resume();
            var track = track(sample.name(), sample.frames());
            var script = new WorldFrameScript(stage, track, frameSeconds);
            for (var event : sample.events()) script.report(event);
            script.play(run, sample.frames(), WorldFrameScript.IDLE);
            lines.add(track.line(stage, ""));
        }
        return lines;
    }

    private WorldFrameTrack track(String name, int frames) {
        return new WorldFrameTrack(UNIT + " " + name, UNIT + "-" + name, frames, images);
    }

    private void collect() {
        hits();
        downs();
        movement();
        weapons();
        progress();
        bosses();
        loot();
        machines();
        rooms();
    }

    private void hits() {
        add("treffer", at(Type.HIT, 12, ""));
        add("treffer-brand", at(Type.HIT, 3, "BURN"));
        add("treffer-brand-gering", at(Type.HIT, .4, "BURN"));
        add("treffer-zehntausend", at(Type.HIT, 12_345, ""));
        add("treffer-million", at(Type.HIT, 2_500_000, ""));
        flood("treffer-flut", at(Type.HIT, 7, ""));
        add("volltreffer", at(Type.CRIT, 40, ""));
        add("volltreffer-stufe-2", at(Type.CRIT, 40, "#2"));
        add("volltreffer-stufe-3", at(Type.CRIT, 40, "#3"));
        flood("volltreffer-flut", at(Type.CRIT, 25, "#2"));
        add("figur-getroffen", at(Type.PLAYER_HIT, 18, ""));
        add("schild-getroffen", at(Type.SHIELD_HIT, 0, ""));
        add("geblockt", at(Type.BLOCK, 0, ""));
        flood("geblockt-flut", at(Type.BLOCK, 0, ""));
    }

    private void downs() {
        for (var kind :
                List.of(
                        EnemyKind.SCUTTLER,
                        EnemyKind.JELLY,
                        EnemyKind.EEL,
                        EnemyKind.HIVE,
                        EnemyKind.MITE,
                        EnemyKind.GLOWFISH,
                        EnemyKind.PRISM,
                        EnemyKind.SPITTER,
                        EnemyKind.LANCER,
                        EnemyKind.CRAB,
                        EnemyKind.FUSE,
                        EnemyKind.EGG))
            add("abschuss-" + kind.ordinal(), at(Type.ENEMY_DOWN, kind.ordinal(), ""));
        flood("abschuss-flut", at(Type.ENEMY_DOWN, EnemyKind.MITE.ordinal(), ""));
        add("elite-abschuss", at(Type.ELITE_DOWN, EnemyKind.SENTINEL.ordinal(), ""));
        add(
                "waechter-bezwungen",
                at(Type.BOSS_DOWN, EnemyKind.WARDEN.ordinal(), EnemyKind.WARDEN.title()));
        add(
                "kaiserin-bezwungen",
                at(Type.BOSS_DOWN, EnemyKind.EMPRESS.ordinal(), EnemyKind.EMPRESS.title()));
    }

    private void movement() {
        add("ausweichen", at(Type.DASH, 0, ""));
        add("sprung", at(Type.JUMP, 0, ""));
        add("luftsprung", at(Type.AIR_JUMP, 0, ""));
        add("landung", at(Type.LAND, 0, ""));
        add("hieb", at(Type.SWING, 0, ""));
        add("vorwarnung", at(Type.TELEGRAPH, 0, ""));
    }

    private void weapons() {
        add("druckwelle", at(Type.PULSE, 180, ""));
        add("druckwelle-feindlich", at(Type.PULSE, -220, ""));
        add("lichtbogen", at(Type.ARC, 0, ""));
        add("lichtbogen-strahl", at(Type.ARC, 0, "beam"));
        add("kettenblitz", GameEvent.link(Type.CHAIN, x - LINK_LENGTH, y - LINK_LENGTH / 2, x, y));
        add("schild", at(Type.SHIELD, 0, ""));
        add("schuss", at(Type.SHOT, 0, ""));
        add("harpune", at(Type.HARPOON, 0, ""));
        add("torpedo", at(Type.TORPEDO, 0, ""));
        add("explosion", at(Type.EXPLOSION, 120, "friendly"));
        add("explosion-gross", at(Type.EXPLOSION, 400, "hostile"));
        add("explosion-saeure", at(Type.EXPLOSION, 80, "acid"));
        add("kaelte", at(Type.FREEZE, 150, ""));
        add("kaelte-treffer", at(Type.FREEZE, 0, ""));
        add("sonar", at(Type.SONAR, 0, ""));
        add("ueberlastung", at(Type.OVERDRIVE, 0, ""));
        add("drohne", at(Type.DRONE, 0, ""));
        add("flamme", at(Type.FLAME, 0, ""));
        add("schock", at(Type.SHOCK, 160, ""));
        add("stampfer", at(Type.SLAM, 170, "player"));
        add("stampfer-feindlich", at(Type.SLAM, 200, ""));
        add("nova", at(Type.NOVA, 260, ""));
    }

    private void progress() {
        add("levelaufstieg", at(Type.LEVEL_UP, 21, ""));
        add("raum-gesichert", at(Type.ROOM_CLEAR, 0, ""));
        add("modul", at(Type.UPGRADE, 0, "Servomotor"));
        add("waffe", at(Type.WEAPON, 0, "Harpune"));
        add("resonanz", at(Type.SYNERGY, 0, Synergy.FIRESTORM.title()));
        add("resonanz-unbekannt", at(Type.SYNERGY, 0, "Unbekannt"));
        add("heilung", at(Type.HEAL, 0, ""));
        add("kauf", at(Type.PURCHASE, 0, ""));
        add("fluch", at(Type.CURSE, 0, "Glasrumpf"));
        add("notfallkapsel", at(Type.REVIVE, 0, ""));
        add("entfesselung", at(Type.EVOLUTION, 0, "Sturmklingen"));
        add("eskalation", at(Type.ESCALATION, 1, ""));
        add("niederlage", at(Type.DEFEAT, 0, ""));
        add("sieg", at(Type.VICTORY, 0, ""));
    }

    private void bosses() {
        for (var kind :
                List.of(
                        EnemyKind.WARDEN,
                        EnemyKind.REACTOR,
                        EnemyKind.BROOD,
                        EnemyKind.CAPTAIN,
                        EnemyKind.EMPRESS))
            slow("auftritt-" + kind.ordinal(), at(Type.BOSS_INTRO, 0, kind.title()));
        add("notfallprotokoll", at(Type.BOSS_PHASE, 1, "Der Kern überhitzt"));
        add("letzte-phase", at(Type.BOSS_PHASE, 2, "Alles oder nichts"));
        add("verstaerkung", at(Type.REINFORCEMENTS, 2, ""));
    }

    private void loot() {
        add("vorrat", at(Type.SUPPLY, 0, "Reparaturset gefunden"));
        add("kiste", at(Type.CRATE_BREAK, 0, ""));
        add("fund-schrott", at(Type.PICKUP, 3, "SCRAP"));
        add("fund-leben", at(Type.PICKUP, 10, "HEALTH"));
        add("fund-energie", at(Type.PICKUP, 10, "ENERGY"));
        add("kern", at(Type.CORE, 1, ""));
        add("auftauchen", at(Type.SPAWN, EnemyKind.SCUTTLER.ordinal(), ""));
        add("schlupf", at(Type.SPAWN, EnemyKind.MITE.ordinal(), "hatch"));
        add("lueftung", at(Type.SPAWN, EnemyKind.MITE.ordinal(), "vent"));
        add("schmugglerdrohne", at(Type.SPAWN, EnemyKind.SMUGGLER.ordinal(), ""));
    }

    private void machines() {
        add("anlage-duese", at(Type.MACHINE, 0, "VENT"));
        add("anlage-duese-wurf", at(Type.MACHINE, 1, "VENT"));
        add("anlage-laser", at(Type.MACHINE, 0, "LASER"));
        add("anlage-dampfventil", at(Type.MACHINE, run.view().layout().width(), "STEAM"));
        add("anlage-entkommen", at(Type.MACHINE, 0, "ESCAPE"));
        add("anlage-flucht", at(Type.MACHINE, 0, "FLEE"));
        add("anlage-gefangen", at(Type.MACHINE, 0, "CAUGHT"));
        add("anlage-schlagseite-warnung", at(Type.MACHINE, 0, "LIST_WARN"));
        add("anlage-schlagseite", at(Type.MACHINE, 0, "LIST"));
        add("anlage-kern-frei", at(Type.MACHINE, 0, "EXPOSED"));
        add("anlage-abgedichtet", at(Type.MACHINE, 0, "SEALED"));
        add("anlage-kernschmelze", at(Type.MACHINE, 0, "MELTDOWN"));
        add("anlage-gekuehlt", at(Type.MACHINE, 0, "VENTED"));
        add("anlage-tinte", at(Type.MACHINE, 0, "INK"));
        add("anlage-enterkommando", at(Type.MACHINE, 0, "BOARDING"));
        add("anlage-raserei", at(Type.MACHINE, 0, "FURY"));
        for (int effect = 0; effect <= 3; effect++)
            add("anlage-notschalter-" + effect, at(Type.MACHINE, effect, "CONSOLE"));
        add("anlage-pruefung", at(Type.MACHINE, 0, "TRIAL:" + Threat.ARMORED.title()));
        add("anlage-unbekannt", at(Type.MACHINE, 0, "?"));
    }

    private void rooms() {
        add("alarm", at(Type.CONDITION, 0, "ALARM"));
        add("raumzustand", at(Type.CONDITION, 0, "LEAK"));
        add("tuer", at(Type.DOOR, 0, ""));
        add("tuer-verriegelt", at(Type.DOOR, -1, ""));
        for (var threat : Threat.values())
            if (threat != Threat.NONE)
                add("bedrohung-" + threat.ordinal(), at(Type.THREAT, 1, threat.name()));
        add("bedrohung-bestanden", at(Type.THREAT, 0, Threat.ARMORED.name()));
    }

    private GameEvent at(Type type, double amount, String text) {
        return new GameEvent(type, x, y, amount, text);
    }

    private void add(String name, GameEvent event) {
        covered.add(event.type());
        samples.add(new Sample(name, FRAMES, List.of(event)));
    }

    /** Ein Ereignis, dessen Anzeige langsam einblendet, mit entsprechend mehr Bildern. */
    private void slow(String name, GameEvent event) {
        covered.add(event.type());
        samples.add(new Sample(name, SLOW_FRAMES, List.of(event)));
    }

    /** Dasselbe Ereignis so oft im selben Bild, dass jedes Effektkontingent überschritten ist. */
    private void flood(String name, GameEvent event) {
        covered.add(event.type());
        samples.add(new Sample(name, FRAMES, Collections.nCopies(FLOOD, event)));
    }
}
