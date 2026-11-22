package ch.zhaw.abyss.ui;

import static ch.zhaw.abyss.ui.RunScreenLayout.MARGIN_UI_PX;
import static ch.zhaw.abyss.ui.RunScreenLayout.SECONDS_PER_MINUTE;

import ch.zhaw.abyss.application.GameService;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.RoomGenerator;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.gui.Gui;
import ch.zhaw.abyss.ui.gui.Gui.Tone;
import ch.zhaw.abyss.ui.pixel.Frame;

import java.util.ArrayList;

/**
 * Zeichnet das Ergebnis eines beendeten Tauchgangs: Kennzahlen, Build, Bericht der Talente und die
 * Wege zurück ins Menü oder in den nächsten Tauchgang.
 *
 * <p>Muster: State (konkreter Zustand), Kontext {@link ScreenFlow}, Mitspieler {@link OutcomeBuild}
 * und {@link OutcomeFooter}.
 */
final class OutcomeScreen implements Screen {
    /** Oberkante der Tafel mit den Kennzahlen in Oberflächenpixeln: {@value}. */
    private static final int STATS_PANEL_Y_UI_PX = 66;

    /** Breite der Tafel mit den Kennzahlen in Oberflächenpixeln: {@value}. */
    private static final int STATS_PANEL_WIDTH_UI_PX = 928;

    /** Höhe der Tafel mit den Kennzahlen in Oberflächenpixeln: {@value}. */
    private static final int STATS_PANEL_HEIGHT_UI_PX = 112;

    /** Anzahl der grossen Kennzahlen: {@value}. */
    private static final int STAT_COUNT = 4;

    /** Linke Kante der ersten Kennzahl und der Unterzeile in Oberflächenpixeln: {@value}. */
    private static final int STAT_X_UI_PX = 40;

    /** Abstand der linken Kanten zweier Kennzahlen in Oberflächenpixeln: {@value}. */
    private static final int STAT_SPACING_UI_PX = 228;

    /** Oberkante der Kennzahlwerte in Oberflächenpixeln: {@value}. */
    private static final int STAT_VALUE_Y_UI_PX = 86;

    /** Vergrösserung der Kennzahlwerte: {@value}. */
    private static final int STAT_VALUE_SCALE = 4;

    /** Oberkante der Kennzahlnamen in Oberflächenpixeln: {@value}. */
    private static final int STAT_NAME_Y_UI_PX = 128;

    /** Abstand der Trennlinie links vor einer Kennzahl in Oberflächenpixeln: {@value}. */
    private static final int DIVIDER_OFFSET_UI_PX = 16;

    /** Oberkante der Trennlinien zwischen den Kennzahlen in Oberflächenpixeln: {@value}. */
    private static final int DIVIDER_Y_UI_PX = 82;

    /** Breite der Trennlinien zwischen den Kennzahlen in Oberflächenpixeln: {@value}. */
    private static final int DIVIDER_WIDTH_UI_PX = 1;

    /** Höhe der Trennlinien zwischen den Kennzahlen in Oberflächenpixeln: {@value}. */
    private static final int DIVIDER_HEIGHT_UI_PX = 80;

    /** Trennlinie zwischen den Kennzahlen (ARGB). */
    private static final int DIVIDER = 0xFF2A3440;

    /**
     * Oberkante der Unterzeile mit Durchlauf, Schwierigkeit und Level in Oberflächenpixeln:
     * {@value}.
     */
    private static final int SUMMARY_Y_UI_PX = 150;

    /** Oberkante der Zeile mit Rang-XP und Rängen in Oberflächenpixeln: {@value}. */
    private static final int CAREER_LINE_Y_UI_PX = 336;

    /** Vergrösserung der Zeile mit Rang-XP und Rängen: {@value}. */
    private static final int CAREER_LINE_SCALE = 1;

    /** Oberkante der Zeile mit gestiegener Meisterschaft in Oberflächenpixeln: {@value}. */
    private static final int MASTERY_LINE_Y_UI_PX = 354;

    /** Oberkante der Zeile mit den Kernen zum Freischalten in Oberflächenpixeln: {@value}. */
    private static final int CORES_LINE_Y_UI_PX = 384;

    /** Vergrösserung der Zeile mit den Kernen zum Freischalten: {@value}. */
    private static final int CORES_LINE_SCALE = 2;

    private final ScreenNavigation navigation;
    private final ScreenServices services;
    private final OutcomeFooter footer;

    /**
     * Erzeugt den Ergebnisbildschirm mit seiner Fusszeile.
     *
     * @param navigation Wechsel zwischen den Bildschirmen
     * @param services Dienst, Tauchgang, Grafikbank und Meldungen des Fensters
     */
    OutcomeScreen(ScreenNavigation navigation, ScreenServices services) {
        this.navigation = navigation;
        this.services = services;
        this.footer = new OutcomeFooter(navigation, services);
    }

    /**
     * Zeichnet das Ergebnis. Tauchgang und Dienst werden einmal am Anfang gelesen; die Tasten
     * stehen am Ende, weil sie den Bildschirm sofort wechseln.
     *
     * @param g Oberfläche des Bildes
     * @param inGameModal ohne Bedeutung für diesen Bildschirm
     */
    @Override
    public void draw(Gui g, boolean inGameModal) {
        var run = services.run();
        var service = services.service();
        var f = g.frame();
        boolean won = run.view().phase() == GameRun.Phase.VICTORY;
        g.header(
                won ? "BRÜCKE EROBERT" : "SIGNAL VERLOREN",
                won ? "DU BESTIMMST DEN KURS." : "DAS BOOT FÄHRT WEITER. DU AUCH.",
                won ? Tone.AMBER : Tone.RED);
        drawStats(g, f, run, service, won);
        OutcomeBuild.drawBuild(g, f, run);
        drawCareer(g, run, service);
        g.big(
                MARGIN_UI_PX,
                CORES_LINE_Y_UI_PX,
                "♦ " + service.profile().cores() + " KERNE ZUM FREISCHALTEN",
                Pal.TEAL_5,
                CORES_LINE_SCALE);
        footer.drawFooter(g, service, won);
    }

    /**
     * Zeichnet die vier grossen Kennzahlen und die Unterzeile.
     *
     * @param g Oberfläche des Bildes
     * @param f Zielbild der Oberfläche, am Anfang des Bildes gelesen
     * @param run Tauchgang, am Anfang des Bildes gelesen
     * @param service Anwendungsdienst, am Anfang des Bildes gelesen
     * @param won ob der Tauchgang mit dem Sieg endete
     */
    private static void drawStats(Gui g, Frame f, GameRun run, GameService service, boolean won) {
        g.panel(
                MARGIN_UI_PX,
                STATS_PANEL_Y_UI_PX,
                STATS_PANEL_WIDTH_UI_PX,
                STATS_PANEL_HEIGHT_UI_PX);
        String[] values = {
            String.format("%02d/%d", run.view().room().depth() + 1, RoomGenerator.ROOM_COUNT),
            "" + run.view().kills(),
            String.format(
                    "%02d:%02d",
                    (int) run.view().elapsed() / SECONDS_PER_MINUTE,
                    (int) run.view().elapsed() % SECONDS_PER_MINUTE),
            "+" + service.lastCoreReward()
        };
        String[] names = {"ERREICHTER RAUM", "GEGNER BESIEGT", "TAUCHZEIT", "KERNE"};
        for (int i = 0; i < STAT_COUNT; i++) {
            int x = STAT_X_UI_PX + i * STAT_SPACING_UI_PX;
            g.big(x, STAT_VALUE_Y_UI_PX, values[i], won ? Pal.RUST_6 : Gui.TEXT, STAT_VALUE_SCALE);
            g.text(x, STAT_NAME_Y_UI_PX, names[i], Gui.DIM);
            if (i > 0)
                f.fill(
                        x - DIVIDER_OFFSET_UI_PX,
                        DIVIDER_Y_UI_PX,
                        DIVIDER_WIDTH_UI_PX,
                        DIVIDER_HEIGHT_UI_PX,
                        DIVIDER);
        }
        drawSummary(g, run);
    }

    /**
     * Zeichnet die Unterzeile mit Durchlauf, Schwierigkeit, Eskalation und Level.
     *
     * @param g Oberfläche des Bildes
     * @param run Tauchgang, am Anfang des Bildes gelesen
     */
    private static void drawSummary(Gui g, GameRun run) {
        g.text(
                STAT_X_UI_PX,
                SUMMARY_Y_UI_PX,
                "DURCHLAUF "
                        + (run.view().cycle() + 1)
                        + "  ·  SCHWIERIGKEIT "
                        + run.view().pressure()
                        + (run.view().escalation() > 0
                                ? "  ·  ESKALATION " + run.view().escalation()
                                : "")
                        + "  ·  LEVEL "
                        + run.view().player().level(),
                Gui.MUTED);
    }

    /**
     * Zeichnet den Bericht der Talente, falls der Tauchgang Rang-XP gebracht hat.
     *
     * @param g Oberfläche des Bildes
     * @param run Tauchgang, am Anfang des Bildes gelesen
     * @param service Anwendungsdienst, am Anfang des Bildes gelesen
     */
    private static void drawCareer(Gui g, GameRun run, GameService service) {
        var report = service.lastCareer();
        if (report.xp() > 0) {
            String line =
                    "+"
                            + report.xp()
                            + " RANG-XP  ·  RANG "
                            + report.rank()
                            + (report.rankUps() > 0 ? " (+" + report.rankUps() + ")" : "")
                            + "  ·  "
                            + run.view().player().build().diver().title().toUpperCase()
                            + " RANG "
                            + report.classRank()
                            + (report.classRankUps() > 0
                                    ? " (+" + report.classRankUps() + ")"
                                    : "");
            g.big(
                    MARGIN_UI_PX,
                    CAREER_LINE_Y_UI_PX,
                    line,
                    report.rankUps() + report.classRankUps() > 0 ? Pal.VIOLET_5 : Pal.VIOLET_4,
                    CAREER_LINE_SCALE);
            if (!report.masteryUps().isEmpty()) {
                var upgraded = new ArrayList<String>();
                for (var weapon : report.masteryUps()) upgraded.add(weapon.title());
                g.text(
                        MARGIN_UI_PX,
                        MASTERY_LINE_Y_UI_PX,
                        "MEISTERSCHAFT ↑ " + String.join(", ", upgraded),
                        Pal.RUST_6);
            }
        }
    }

    /**
     * Liegt immer über der angehaltenen Welt des Tauchgangs.
     *
     * @param inGameModal {@code true}, wenn Optionen oder Steuerung aus der Pause eines Tauchgangs
     *     geöffnet wurden
     * @return {@code true}, wenn der Bildschirm über der angehaltenen Welt liegt
     */
    @Override
    public boolean overPausedRun(boolean inGameModal) {
        return true;
    }

    /**
     * Beendet die Siegesszene, solange sie läuft; sonst geschieht nichts.
     *
     * @param context Bildschirmwechsel, Tauchgang und Dienst des Fensters
     */
    @Override
    public void escape(KeyContext context) {
        if (context.session().endingPlaying()) context.session().finishEnding();
    }

    /**
     * Überspringt mit einer Bestätigungstaste die Siegesszene oder startet nach einer Niederlage
     * mit der Neustarttaste einen neuen Tauchgang mit der zuletzt gewählten Ausrüstung.
     *
     * @param key gedrückte Taste
     * @param digit vor dem Bordsystem gelesene Nummer, Index ab 0; negativ ohne Nummer
     * @param context Bildschirmwechsel, Tauchgang und Dienst des Fensters
     */
    @Override
    public void key(KeyRouter.Press key, int digit, KeyContext context) {
        if (context.session().endingPlaying() && key.skipsEnding())
            context.session().finishEnding();
        else if (key.restarts()
                && context.session().run() != null
                && context.session().run().view().phase() == GameRun.Phase.DEFEAT)
            context.session().startRun(context.service().profile().loadout(), System.nanoTime());
    }

    /**
     * Ist das Ergebnis eines Tauchgangs.
     *
     * @return immer {@code true}
     */
    @Override
    public boolean showsOutcome() {
        return true;
    }
}
