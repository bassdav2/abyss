package ch.zhaw.abyss.ui;

import ch.zhaw.abyss.application.GameService;
import ch.zhaw.abyss.application.Loadout;
import ch.zhaw.abyss.application.Settings;
import ch.zhaw.abyss.application.SkillTree;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.qa.golden.Hash64;
import ch.zhaw.abyss.qa.golden.ScreenFixtures;
import ch.zhaw.abyss.qa.golden.ScreenState;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.pixel.PixelFont;
import ch.zhaw.abyss.ui.render.SpriteBank;
import ch.zhaw.abyss.ui.render.WorldRenderer;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.imageio.ImageIO;

/**
 * Bühne für die Bordsystem-Bildschirme ohne Fenster: Stellvertreter der Schnittstelle {@link
 * ScreenServices} mit einem Anwendungsdienst über einem Speicher im Arbeitsspeicher. Die Bühne baut
 * die Bildschirme genau so auf und zeichnet sie in genau der Folge, wie es das Hauptfenster je Bild
 * tut: Hintergrund (Titelszene, Welt des Tauchgangs oder Bootskarte), Abdunkeln, Bordsystem,
 * Meldungen, Mauszeiger.
 *
 * <p>Dies ist die einzige Klasse der Golden-Master-Tests, die {@code Screens} kennt. Wird die
 * Klasse umgebaut, zieht nur diese Klasse nach; Kataloge, Abläufe und Sollwerte bleiben.
 *
 * <p>Als Stellvertreter zeichnet die Bühne jeden Aufruf der Bildschirme mit einer festen deutschen
 * Bezeichnung auf und wechselt die Ansicht wie das Hauptfenster. Tauchgänge beginnt, setzt fort
 * oder verlängert sie dabei nicht selbst: Diese Aufrufe werden nur aufgezeichnet, weil ihr
 * Startwert im Spiel aus der Systemzeit stammen kann. Solche Startwerte erscheinen in keiner
 * Aufzeichnung ({@link #expectSeed(long)}, {@link #nameSeed(long, String)}).
 */
final class ScreenStage implements ScreenServices, ScreenNavigation {
    /** Ansichten des Hauptfensters mit ihrer festen Bezeichnung in den Solldateien. */
    enum View {
        /** Titelbild. */
        TITLE("titel"),
        /** Schleuse: Wahl von Klasse, Waffe, Fähigkeit und Schwierigkeit. */
        LOADOUT("vorbereitung"),
        /** Aussehen der Figur. */
        WARDROBE("garderobe"),
        /** Archiv-Terminal mit neun Reitern. */
        ARCHIVE("archiv"),
        /** Laufbahn mit Skill-Bäumen und Waffenmeisterschaft. */
        CAREER("laufbahn"),
        /** Einstellungen. */
        SETTINGS("optionen"),
        /** Übersicht der Steuerung. */
        HELP("steuerung"),
        /** Laufender Tauchgang ohne Bordsystem; diese Bühne zeichnet ihn nicht. */
        PLAY("spiel"),
        /** Pause. */
        PAUSE("pause"),
        /** Bergung, Schwarzmarkt und Werkstatt. */
        REWARD("bergung"),
        /** Auswahl nach einem Levelaufstieg. */
        LEVEL_UP("stufenaufstieg"),
        /** Druckkapelle. */
        SHRINE("kapelle"),
        /** Routenwahl. */
        ROUTE("route"),
        /** Ausrüstung. */
        INVENTORY("ausruestung"),
        /** Bootskarte. */
        MAP("karte"),
        /** Auswertung nach Sieg oder Niederlage. */
        OUTCOME("auswertung");

        private final String label;

        View(String label) {
            this.label = label;
        }

        /**
         * @return feste Bezeichnung der Ansicht in den Solldateien
         */
        String label() {
            return label;
        }
    }

    /** Dauer eines Bildes in Sekunden: 60 Bilder je Sekunde. */
    static final double FRAME_SECONDS = 1.0 / 60;

    /** Abdunklung der Titelszene hinter Menüs, wie im Hauptfenster. */
    private static final double MENU_DIM = .62;

    /** Abdunklung der Welt hinter Bildschirmen im Tauchgang, wie im Hauptfenster. */
    private static final double RUN_DIM = .6;

    /** Abdunklung der Welt hinter der Auswertung, wie im Hauptfenster. */
    private static final double OUTCOME_DIM = .78;

    /** Zustandstext, solange die Bühne einen Tauchgang hält. */
    private static final String DIVE_ON_BOARD = "anBord";

    /** Zustandstext ohne Tauchgang, etwa nach der Rückkehr zum Titel. */
    private static final String NO_DIVE = "keiner";

    /** Bezeichnung eines Startwerts, der im Spiel aus der Systemzeit stammt. */
    private static final String SEED_FROM_CLOCK = "systemzeit";

    private final ScreenFixtures.Memory memory;
    private final GameService service;
    private final SpriteBank bank;
    private final WorldRenderer renderer;
    private final Gui gui;
    private final Screens screens;
    private final Map<ScreenId, Screen> states;
    private final boolean pictures;
    private final List<String> calls = new ArrayList<>();
    private final Map<Long, String> seedNames = new HashMap<>();
    private GameRun run;
    private View view = View.TITLE;
    private boolean inGameModal;
    private int confirmations;

    /**
     * @param memory Speicher mit Profil und allenfalls einem Raumeingang
     * @param font Pixelschrift
     * @param bank Grafikspeicher; darf von mehreren Bühnen geteilt werden
     * @param pictures {@code true} zeichnet den Hintergrund wie das Hauptfenster; {@code false}
     *     lässt ihn weg, wenn nur das Verhalten der Bildschirme zählt
     */
    ScreenStage(ScreenFixtures.Memory memory, PixelFont font, SpriteBank bank, boolean pictures) {
        this.memory = memory;
        this.service = new GameService(memory);
        this.bank = bank;
        this.renderer = new WorldRenderer(font, bank);
        this.gui = new Gui(font);
        this.screens = new Screens(this, this);
        this.states = screens.byId();
        this.pictures = pictures;
        gui.onConfirm(() -> confirmations++);
        gui.cursor(true);
        renderer.look(service.profile().cosmetics());
    }

    // ---------------------------------------------------------------------------------------------
    // Aufbau: Ansicht öffnen, Tauchgang an Bord nehmen
    // ---------------------------------------------------------------------------------------------

    /**
     * Öffnet eine Ansicht wie das Hauptfenster, ohne den Wechsel aufzuzeichnen.
     *
     * @param next Ansicht; Einstellungen und Steuerung gelten als ausserhalb des Tauchgangs
     *     geöffnet
     */
    void open(View next) {
        switch (next) {
            case LOADOUT -> screens.loadout().open();
            case WARDROBE -> screens.wardrobe().open();
            case SETTINGS -> screens.settings().open();
            default -> {}
        }
        if (next == View.SETTINGS || next == View.HELP) inGameModal = false;
        setView(next);
    }

    /**
     * @param tab Reiter des Archivs ab 0
     */
    void openArchive(int tab) {
        screens.archive().open(tab);
        setView(View.ARCHIVE);
    }

    /**
     * @param tab Reiter der Laufbahn: Bäume in ihrer Reihenfolge, danach die Waffenmeisterschaft
     */
    void openCareer(int tab) {
        screens.career().open(tab);
        setView(View.CAREER);
    }

    /** Öffnet die Einstellungen aus der Pause heraus, über der Welt des Tauchgangs. */
    void openSettingsInGame() {
        inGameModal = true;
        screens.settings().open();
        setView(View.SETTINGS);
    }

    /** Öffnet die Steuerung aus der Pause heraus, über der Welt des Tauchgangs. */
    void openHelpInGame() {
        inGameModal = true;
        setView(View.HELP);
    }

    /**
     * Beginnt einen Tauchgang über den Anwendungsdienst und nimmt ihn an Bord.
     *
     * @param loadout Vorbereitung
     * @param seed Startwert
     * @return neuer Tauchgang
     */
    GameRun startDive(Loadout loadout, long seed) {
        ScreenFixtures.requireStableBonus(service.profile().career());
        board(service.start(loadout, seed));
        return run;
    }

    /**
     * Setzt den gespeicherten Raumeingang über den Anwendungsdienst fort und nimmt den Tauchgang an
     * Bord.
     *
     * @return fortgesetzter Tauchgang
     */
    GameRun resumeDive() {
        ScreenFixtures.requireStableBonus(service.profile().career());
        board(service.resume().orElseThrow());
        return run;
    }

    /**
     * Macht einen Tauchgang zum laufenden Tauchgang der Bühne, mit denselben Vorbereitungen der
     * Darstellung wie das Hauptfenster.
     *
     * @param value Tauchgang
     */
    void board(GameRun value) {
        run = value;
        renderer.look(service.profile().cosmetics());
        renderer.clearEffects();
        renderer.hud().roomCard(run.view().room());
        setView(View.PLAY);
        inGameModal = false;
    }

    /**
     * Erlaubt, dass ein bestimmter Startwert in der Aufzeichnung erscheint, etwa weil der Ablauf
     * ihn selbst ins Seed-Feld getippt hat. Alle anderen Startwerte gelten als Systemzeit.
     *
     * @param seed erwarteter Startwert
     */
    void expectSeed(long seed) {
        nameSeed(seed, Long.toString(seed));
    }

    /**
     * Gibt einem Startwert, der vom Kalendertag abhängt, eine feste Bezeichnung für die
     * Aufzeichnung.
     *
     * @param seed erwarteter Startwert
     * @param name Bezeichnung, die an seiner Stelle aufgezeichnet wird
     */
    void nameSeed(long seed, String name) {
        seedNames.put(seed, name);
    }

    // ---------------------------------------------------------------------------------------------
    // Bildablauf
    // ---------------------------------------------------------------------------------------------

    /**
     * Zeichnet ein Bild der aktuellen Ansicht in der Folge des Hauptfensters und verarbeitet dabei
     * die seit dem letzten Bild gesammelten Eingaben.
     *
     * @throws IllegalStateException in der Ansicht des laufenden Tauchgangs
     */
    void frame() {
        if (view == View.PLAY)
            throw new IllegalStateException("Die Bühne zeichnet den laufenden Tauchgang nicht");
        if (pictures) background(service.profile().settings());
        drawScreen();
        announce();
    }

    private void background(Settings settings) {
        if (run != null && inGameScreen()) {
            if (view == View.MAP) {
                renderer.update(FRAME_SECONDS, null, settings);
                renderer.renderMap(run);
            } else {
                renderer.update(FRAME_SECONDS, run, settings);
                renderer.render(run, settings, false);
                renderer.dim(view == View.OUTCOME ? OUTCOME_DIM : RUN_DIM);
            }
        } else {
            renderer.update(FRAME_SECONDS, null, settings);
            renderer.renderTitle(settings, view == View.TITLE);
            if (view != View.TITLE) renderer.dim(MENU_DIM);
        }
    }

    private void drawScreen() {
        gui.begin(renderer.ui(), FRAME_SECONDS);
        switch (view) {
            case TITLE -> states.get(ScreenId.TITLE).draw(gui, inGameModal);
            case LOADOUT -> states.get(ScreenId.LOADOUT).draw(gui, inGameModal);
            case WARDROBE -> states.get(ScreenId.WARDROBE).draw(gui, inGameModal);
            case ARCHIVE -> states.get(ScreenId.ARCHIVE).draw(gui, inGameModal);
            case CAREER -> states.get(ScreenId.CAREER).draw(gui, inGameModal);
            case SETTINGS -> states.get(ScreenId.SETTINGS).draw(gui, inGameModal);
            case HELP -> states.get(ScreenId.HELP).draw(gui, inGameModal);
            case PAUSE -> states.get(ScreenId.PAUSE).draw(gui, inGameModal);
            case REWARD -> states.get(ScreenId.REWARD).draw(gui, inGameModal);
            case LEVEL_UP -> states.get(ScreenId.LEVEL_UP).draw(gui, inGameModal);
            case SHRINE -> states.get(ScreenId.SHRINE).draw(gui, inGameModal);
            case ROUTE -> states.get(ScreenId.ROUTE).draw(gui, inGameModal);
            case INVENTORY -> states.get(ScreenId.INVENTORY).draw(gui, inGameModal);
            case MAP -> states.get(ScreenId.MAP).draw(gui, inGameModal);
            case OUTCOME -> states.get(ScreenId.OUTCOME).draw(gui, inGameModal);
            case PLAY -> {}
        }
        if (view == View.TITLE) renderer.hud().drawMessagesOnly(renderer.ui());
        else renderer.hud().drawMessagesCompact(renderer.ui());
        gui.end();
    }

    /** Meldungen des Dienstes nach jedem Bild, wie im Hauptfenster. */
    private void announce() {
        String message = service.takeStorageMessage();
        if (!message.isBlank()) renderer.hud().toast(message, Pal.TEAL_5);
        for (var achievement : service.takeAchievements())
            renderer.hud()
                    .toast(
                            "ERFOLG: "
                                    + achievement.title()
                                    + " · +"
                                    + achievement.reward()
                                    + " KERNE",
                            Pal.RUST_6);
    }

    /**
     * Speichert das zuletzt gezeichnete Bild als PNG, damit sich eine abweichende Zeile der
     * Sollwerte ansehen lässt.
     *
     * @param file Zieldatei; fehlende Verzeichnisse werden angelegt
     */
    void savePicture(Path file) {
        var ui = renderer.ui();
        var image = new BufferedImage(ui.width(), ui.height(), BufferedImage.TYPE_INT_ARGB);
        image.setRGB(0, 0, ui.width(), ui.height(), ui.pixels(), 0, ui.width());
        try {
            Files.createDirectories(file.toAbsolutePath().getParent());
            ImageIO.write(image, "png", file.toFile());
        } catch (IOException e) {
            throw new UncheckedIOException("Bild nicht speicherbar: " + file, e);
        }
    }

    /**
     * @return Hash über alle Pixel des zuletzt gezeichneten Bildes (960 × 540)
     */
    long pixels() {
        return new Hash64().add(renderer.ui().pixels()).value();
    }

    /**
     * Wählt eine Karte per Zifferntaste, wie es das Hauptfenster in Bergung, Levelaufstieg,
     * Druckkapelle und Routenwahl tut. In anderen Ansichten geschieht nichts.
     *
     * @param index Index der Karte ab 0
     */
    void digit(int index) {
        switch (view) {
            case REWARD -> screens.reward().choose(index);
            case LEVEL_UP -> screens.levelUp().chooseLevel(index);
            case SHRINE -> screens.shrine().acceptDeal(index);
            case ROUTE -> screens.route().chooseRoute(index);
            default -> {}
        }
    }

    // ---------------------------------------------------------------------------------------------
    // Beobachtung
    // ---------------------------------------------------------------------------------------------

    /**
     * @return Eingabeseite des Bordsystems für simulierte Tasten und Mausbewegungen
     */
    Gui gui() {
        return gui;
    }

    /**
     * @return aktuelle Ansicht
     */
    View view() {
        return view;
    }

    /**
     * @return seit dem letzten Aufruf aufgezeichnete Aufrufe der Bildschirme, in ihrer Reihenfolge
     */
    List<String> takeCalls() {
        var result = List.copyOf(calls);
        calls.clear();
        return result;
    }

    /**
     * @return Anzahl der bisher gemeldeten Bestätigungen (im Spiel je ein Klickgeräusch)
     */
    int confirmations() {
        return confirmations;
    }

    /**
     * @return Zustand von Profil, Speicher, Dienst und Tauchgang als geordnete Abbildung von festen
     *     Bezeichnungen auf Werte
     */
    Map<String, String> state() {
        var facets = new LinkedHashMap<String, String>();
        facets.putAll(ScreenState.profile(service.profile()));
        facets.put("speicher", memory.writes());
        facets.putAll(ScreenState.service(service));
        facets.put("tauchgang", run == null ? NO_DIVE : DIVE_ON_BOARD);
        facets.putAll(ScreenState.run(run));
        return facets;
    }

    // ---------------------------------------------------------------------------------------------
    // Stellvertreter des Hauptfensters
    // ---------------------------------------------------------------------------------------------

    /** Wechselt die Ansicht mit denselben Nebenwirkungen wie das Hauptfenster. */
    private void setView(View next) {
        boolean wasInRun = view == View.PLAY || inGameScreen();
        view = next;
        if (wasInRun != (view == View.PLAY || inGameScreen())) renderer.hud().clearToasts();
        gui.reset();
        gui.cursor(next != View.PLAY);
    }

    private boolean inGameScreen() {
        return switch (view) {
            case PAUSE, REWARD, LEVEL_UP, SHRINE, ROUTE, INVENTORY, MAP, OUTCOME -> true;
            case SETTINGS, HELP -> inGameModal;
            default -> false;
        };
    }

    @Override
    public GameService service() {
        return service;
    }

    @Override
    public GameRun run() {
        return run;
    }

    @Override
    public SpriteBank bank() {
        return bank;
    }

    @Override
    public void title() {
        calls.add(View.TITLE.label());
        setView(View.TITLE);
        inGameModal = false;
        run = null;
        renderer.clearEffects();
    }

    @Override
    public void loadout() {
        calls.add(View.LOADOUT.label());
        open(View.LOADOUT);
    }

    @Override
    public void wardrobe() {
        calls.add(View.WARDROBE.label());
        open(View.WARDROBE);
    }

    @Override
    public void archive(int tab) {
        calls.add(View.ARCHIVE.label() + "(reiter=" + tab + ")");
        openArchive(tab);
        run = null;
    }

    @Override
    public void career() {
        calls.add(View.CAREER.label());
        int tab = 0;
        if (run != null && view == View.OUTCOME)
            for (var tree : SkillTree.values())
                if (tree.diver() == run.view().player().build().diver()) tab = tree.ordinal();
        openCareer(tab);
    }

    @Override
    public void settings(boolean inGame) {
        calls.add(View.SETTINGS.label() + "(imTauchgang=" + inGame + ")");
        if (inGame) openSettingsInGame();
        else open(View.SETTINGS);
    }

    @Override
    public void help(boolean inGame) {
        calls.add(View.HELP.label() + "(imTauchgang=" + inGame + ")");
        if (inGame) openHelpInGame();
        else open(View.HELP);
    }

    @Override
    public void play() {
        calls.add(View.PLAY.label());
        if (run == null) return;
        setView(View.PLAY);
        inGameModal = false;
    }

    @Override
    public void pause() {
        calls.add(View.PAUSE.label());
        if (run == null) return;
        setView(View.PAUSE);
    }

    @Override
    public void route() {
        calls.add(View.ROUTE.label());
        setView(View.ROUTE);
    }

    @Override
    public void reward() {
        calls.add(View.REWARD.label());
        setView(View.REWARD);
    }

    @Override
    public void shrine() {
        calls.add(View.SHRINE.label());
        setView(View.SHRINE);
    }

    @Override
    public void inventory() {
        calls.add(View.INVENTORY.label());
        setView(View.INVENTORY);
    }

    @Override
    public void map() {
        calls.add(View.MAP.label());
        setView(View.MAP);
    }

    @Override
    public void outcome() {
        calls.add(View.OUTCOME.label());
        setView(View.OUTCOME);
    }

    @Override
    public void startRun(Loadout loadout, long seed) {
        calls.add(
                "tauchgang(klasse="
                        + loadout.diver().name()
                        + " waffe="
                        + loadout.weapon().name()
                        + " modul="
                        + loadout.module().name()
                        + " druckstufe="
                        + loadout.pressure()
                        + " entdecker="
                        + loadout.explorer()
                        + " startwert="
                        + seedNames.getOrDefault(seed, SEED_FROM_CLOCK)
                        + ")");
    }

    @Override
    public void resume() {
        calls.add("fortsetzen");
    }

    @Override
    public void nextCycle() {
        calls.add("naechsterDurchlauf");
    }

    @Override
    public void applySettings(Settings settings) {
        calls.add("einstellungen(" + ScreenState.settings(settings) + ")");
        service.settings(settings);
    }

    @Override
    public void toast(String text) {
        calls.add("meldung(" + text + ")");
        renderer.hud().toast(text, Pal.TEAL_5);
    }

    @Override
    public void quit() {
        calls.add("beenden");
    }
}
