package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.application.Cosmetics;
import ch.zhaw.abyss.application.Settings;
import ch.zhaw.abyss.domain.Enemy;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.InputFrame;
import ch.zhaw.abyss.domain.Interaction;
import ch.zhaw.abyss.qa.CampaignPilot;
import ch.zhaw.abyss.qa.golden.WorldFrameCatalog.Drill;
import ch.zhaw.abyss.qa.golden.WorldFrameCatalog.Fight;
import ch.zhaw.abyss.qa.golden.WorldFrameCatalog.Stay;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.pixel.PixelFont;
import ch.zhaw.abyss.ui.render.SpriteBank;

import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;
import java.util.TreeSet;

/**
 * Feste Szenen der Weltbild-Sollwerte aus Raumeingängen, gezeichnet in der Folge der Spielschleife.
 * Je Szene entsteht eine Zeile mit einem Hash je Sekunde. Die Szenen decken ab, was der eine
 * Tauchgang der Raumzeilen nicht zeigt:
 *
 * <ul>
 *   <li>Kämpfe des Testspielers: alle Muster der Wächter samt Prismenkaiserin, der grösste Schwarm,
 *       jede Bedrohung, jeder Raumzustand, jede Anlagenart, die Einstellungsvarianten.
 *   <li>Aufenthalte nach Drehbuch: gesicherte Räume mit Bergung, Händlerin, Druckkapelle und
 *       Werkstatt, Rückkehr des Stroms, Abpumpen nach dem Hüllenbruch.
 *   <li>Waffenübungen nach Drehbuch: jede Waffe, jedes Modul, jede Klasse.
 *   <li>Sieg, Auswertung und Beginn des nächsten Durchlaufs.
 * </ul>
 *
 * <p>Jede Szene hat einen eigenen Tauchgang und eine eigene Darstellung; nur Schrift und
 * Grafikspeicher teilen sich alle Szenen, wie im Spiel über einen ganzen Abend hinweg. Eine
 * Abweichung in einer Szene verändert deshalb keine andere Zeile.
 */
public final class SceneGolden {
    /** Art der Einheit am Anfang jeder Szenenzeile. */
    public static final String UNIT = "szene";

    /** Abzweig, den der Testspieler wählt, falls ein Raum im Ausschnitt gesichert wird. */
    private static final int BRANCH = 0;

    /** Obergrenze in simulierten Sekunden, bis der Testspieler einen Raum gesichert haben muss. */
    private static final double SECURE_LIMIT_SECONDS = 240;

    /** Vorlauf vor dem Sieg über den Lotsen in simulierten Sekunden. */
    private static final double VICTORY_LEAD_SECONDS = 40;

    /** Obergrenze des Ausschnitts bis zum Sieg in simulierten Sekunden. */
    private static final double VICTORY_SHOWN_SECONDS = 10;

    /** Sekunden, die das Fenster nach einem Sieg wartet, bevor die Auswertung erscheint. */
    private static final double VICTORY_WAIT_SECONDS = 2.2;

    /** Gezeigte Sekunden der Auswertung über dem abgedunkelten Tauchgang. */
    private static final double OUTCOME_SECONDS = 1;

    /** Gezeigte simulierte Sekunden des ersten Raums im nächsten Durchlauf. */
    private static final double NEXT_CYCLE_SECONDS = 4;

    /** Dauer des Banners zum nächsten Durchlauf in Sekunden, wie im Fenster. */
    private static final double NEXT_CYCLE_BANNER_SECONDS = 2.5;

    private static final Replay.Observer SILENT = new Replay.Observer() {};

    private final PixelFont font;
    private final SpriteBank bank;
    private final WorldFrameImages images;

    /**
     * @param font Pixelschrift aller Szenen
     * @param bank Grafikspeicher aller Szenen
     * @param images Ablage für Soll- und Ist-Bilder
     */
    public SceneGolden(PixelFont font, SpriteBank bank, WorldFrameImages images) {
        this.font = font;
        this.bank = bank;
        this.images = images;
    }

    /**
     * Spielt und zeichnet alle Szenen in fester Reihenfolge.
     *
     * @return eine Zeile je Szene
     */
    public List<String> lines() {
        var lines = new ArrayList<String>();
        for (var fight : WorldFrameCatalog.bosses()) lines.add(fight(fight));
        for (var fight : WorldFrameCatalog.rooms()) lines.add(fight(fight));
        for (var fight : WorldFrameCatalog.settings()) lines.add(fight(fight));
        for (var stay : WorldFrameCatalog.stays()) lines.add(stay(stay));
        for (var drill : WorldFrameCatalog.drills()) lines.add(drill(drill));
        lines.addAll(victory());
        return lines;
    }

    /**
     * Spielt den Vorlauf einer Szene ohne Darstellung und zeichnet dann ihren Ausschnitt.
     *
     * @param fight Ausschnitt aus dem Katalog
     * @return Zeile der Szene
     */
    public String fight(Fight fight) {
        var run = fight.entry().run();
        var stage = new WorldFrameStage(font, bank, fight.settings(), fight.look());
        if (fight.leadSeconds() > 0) {
            Replay.play(run, options(fight.leadSeconds()), SILENT);
            stage.resume();
        } else stage.begin(run);
        var track = track(fight.name(), fight.rate());
        var witness = new Witness(run);
        play(run, stage, track, witness, fight.shownSeconds(), fight.rate());
        return track.line(stage, witness.text());
    }

    /**
     * Zeichnet das Ende eines Kampfes und den Aufenthalt im gesicherten Raum.
     *
     * @param stay Aufenthalt aus dem Katalog
     * @return Zeile der Szene
     */
    public String stay(Stay stay) {
        long secured = secure(stay.entry().run(), Long.MAX_VALUE);
        long lead =
                Math.max(0, secured - Math.round(stay.fightSeconds() * Replay.STEPS_PER_SECOND));
        var run = stay.entry().run();
        secure(run, lead);
        var stage = new WorldFrameStage(font, bank, Settings.DEFAULT, Cosmetics.DEFAULT);
        if (lead > 0) stage.resume();
        else stage.begin(run);
        int rate = WorldFrameCatalog.STANDARD_RATE;
        var track = track(stay.name(), rate);
        var witness = new Witness(run);
        double seconds = (double) (secured - lead) / Replay.STEPS_PER_SECOND + stay.staySeconds();
        new WorldFrameScript(stage, track, 1.0 / rate)
                .play(run, frames(seconds, rate), new Visit());
        witness.look(run);
        return track.line(stage, witness.text());
    }

    /**
     * Zeichnet eine Waffenübung nach Drehbuch.
     *
     * @param drill Übung aus dem Katalog
     * @return Zeile der Szene
     */
    public String drill(Drill drill) {
        var run = drill.entry().run();
        var stage = new WorldFrameStage(font, bank, Settings.DEFAULT, Cosmetics.DEFAULT);
        stage.begin(run);
        var track = track(drill.name(), drill.rate());
        var witness = new Witness(run);
        new WorldFrameScript(stage, track, 1.0 / drill.rate())
                .play(run, frames(drill.seconds(), drill.rate()), new Exercise());
        witness.look(run);
        return track.line(stage, witness.text());
    }

    /**
     * Lässt den Testspieler ohne Darstellung kämpfen, bis der Raum gesichert ist oder die Zahl der
     * Schritte erreicht ist. Der gemeinsame Treiber kann nicht am Raumende anhalten, weil der
     * Testspieler dort sofort den nächsten Raum wählt.
     *
     * @param run Tauchgang
     * @param limit Höchstzahl der Schritte
     * @return ausgeführte Schritte
     */
    private static long secure(GameRun run, long limit) {
        long cap = Math.min(limit, Math.round(SECURE_LIMIT_SECONDS * Replay.STEPS_PER_SECOND));
        long steps = 0;
        while (steps < cap && run.view().phase() == GameRun.Phase.RUNNING) {
            run.update(Replay.STEP_SECONDS, CampaignPilot.input(run));
            run.drainEvents();
            steps++;
        }
        return steps;
    }

    /**
     * Sieg über den Lotsen und Beginn des nächsten Durchlaufs, wie das Fenster ihn zeigt: letzte
     * Sekunden des Kampfes samt Zeitlupe, Wartezeit, Auswertung über dem abgedunkelten Bild, danach
     * Banner und erster Raum des zweiten Durchlaufs.
     */
    private List<String> victory() {
        var entry = WorldFrameCatalog.Entry.of(0, 23, 0, WorldFrameCatalog.Gear.VETERAN);
        var run = entry.run();
        var stage = new WorldFrameStage(font, bank, Settings.DEFAULT, Cosmetics.DEFAULT);
        int rate = WorldFrameCatalog.STANDARD_RATE;
        Replay.play(run, options(VICTORY_LEAD_SECONDS), SILENT);
        stage.resume();
        var lines = new ArrayList<String>();
        var won = track("sieg", rate);
        var witness = new Witness(run);
        play(run, stage, won, witness, VICTORY_SHOWN_SECONDS, rate);
        new WorldFrameScript(stage, won, 1.0 / rate)
                .play(run, frames(VICTORY_WAIT_SECONDS, rate), WorldFrameScript.IDLE);
        lines.add(won.line(stage, witness.text()));
        var outcome = track("sieg-auswertung", rate);
        new WorldFrameScript(stage, outcome, 1.0 / rate)
                .overlay(run, frames(OUTCOME_SECONDS, rate), WorldFrameStage.OUTCOME_DIM);
        lines.add(outcome.line(stage, new Witness(run).text()));
        lines.add(nextCycle(run, stage, rate));
        return lines;
    }

    private String nextCycle(GameRun run, WorldFrameStage stage, int rate) {
        if (!run.nextCycle()) throw new IllegalStateException("Kein Sieg vor dem Durchlauf");
        stage.resume();
        stage.hud()
                .banner(
                        "DURCHLAUF " + (run.view().cycle() + 1),
                        "Das Boot taucht tiefer",
                        Pal.RUST_6,
                        NEXT_CYCLE_BANNER_SECONDS);
        var track = track("naechster-durchlauf", rate);
        var witness = new Witness(run);
        play(run, stage, track, witness, NEXT_CYCLE_SECONDS, rate);
        return track.line(stage, witness.text());
    }

    private void play(
            GameRun run,
            WorldFrameStage stage,
            WorldFrameTrack track,
            Witness witness,
            double seconds,
            int rate) {
        var observer =
                new Replay.Observer() {
                    @Override
                    public void frame(GameRun current, Replay.Frame frame) {
                        track.frame(stage, current, frame);
                        witness.look(current);
                    }
                };
        Replay.playFrames(run, options(seconds), 1.0 / rate, stage, observer);
    }

    private WorldFrameTrack track(String name, int rate) {
        return new WorldFrameTrack(UNIT + " " + name, UNIT + "-" + name, rate, images);
    }

    private static Replay.Options options(double seconds) {
        return Replay.Options.standard()
                .withMaxSeconds(seconds)
                .withBranching(Replay.always(BRANCH));
    }

    private static int frames(double seconds, int rate) {
        return (int) Math.round(seconds * rate);
    }

    /**
     * Drehbuch eines Aufenthalts: Solange gekämpft wird, spielt der Testspieler. Im gesicherten
     * Raum läuft die Figur nach rechts und benutzt die erste Station, an der sie vorbeikommt, genau
     * einmal, nachdem der Tastenhinweis eine halbe Sekunde zu sehen war: Bergung nehmen, bei der
     * Händlerin kaufen, in der Werkstatt reparieren und kaufen, in der Druckkapelle den ersten
     * Handel annehmen.
     */
    private static final class Visit implements WorldFrameScript.Act {
        /** Schritte in Reichweite einer Station, bevor sie benutzt wird: eine halbe Sekunde. */
        private static final int HESITATION_STEPS = 60;

        private int inReach;
        private boolean used;

        @Override
        public InputFrame input(GameRun run) {
            if (run.view().phase() == GameRun.Phase.RUNNING) return CampaignPilot.input(run);
            if (!used && station(run.view().interaction()) && ++inReach > HESITATION_STEPS) {
                use(run);
                used = true;
            }
            return WorldFrameScript.WALK_RIGHT.input(run);
        }

        private static boolean station(Interaction interaction) {
            return switch (interaction) {
                case REWARD, MERCHANT, WORKSHOP, SHRINE -> true;
                default -> false;
            };
        }

        private static void use(GameRun run) {
            switch (run.view().interaction()) {
                case REWARD -> run.take(run.view().offers().getFirst());
                case MERCHANT -> buy(run);
                case WORKSHOP -> {
                    run.repair();
                    buy(run);
                }
                case SHRINE -> run.acceptDeal(run.view().deals().getFirst());
                default -> {}
            }
        }

        /** Kauft das erste Angebot, das der Schrott der Figur bezahlt. */
        private static void buy(GameRun run) {
            for (var offer : run.view().offers())
                if (offer.price() <= run.view().player().supplies().salvage()) {
                    run.take(offer);
                    return;
                }
        }
    }

    /**
     * Drehbuch einer Waffenübung in Runden von einer Sekunde: Absprung mit gehaltener Sprungtaste,
     * nahe am Scheitel beginnt der Angriff nach rechts und dauert an, bis die Figur wieder am Boden
     * einige Schläge ausgeführt hat; danach ruht die Waffe bis zum nächsten Absprung. Das Modul ist
     * durchgehend gedrückt, dazu kommt in festen Abständen ein Ausweichschritt. So sind
     * Luftschläge, Stampfer, Bodenschläge, Geschosse, Module und Nachbilder zu sehen.
     */
    private static final class Exercise implements WorldFrameScript.Act {
        /** Schritte einer Runde: eine Sekunde. */
        private static final int ROUND_STEPS = 120;

        /** Schritte nach dem Absprung ohne Angriff: eine Viertelsekunde bis nahe zum Scheitel. */
        private static final int RISE_STEPS = 30;

        /** Schritte mit gedrücktem Angriff je Runde: eine Drittelsekunde. */
        private static final int ATTACK_STEPS = 40;

        /** Schritte zwischen zwei Ausweichschritten: 1,25 Sekunden. */
        private static final int DASH_PERIOD_STEPS = 150;

        /** Schritt innerhalb der Periode, in dem ausgewichen wird: nach 0,5 Sekunden. */
        private static final int DASH_STEP = 60;

        private long step;

        @Override
        public InputFrame input(GameRun run) {
            var input = InputFrame.builder().aim(1).ability();
            long inRound = step % ROUND_STEPS;
            if (inRound == 0) input.jump();
            if (inRound < RISE_STEPS) input.holdJump();
            else if (inRound < RISE_STEPS + ATTACK_STEPS) input.attack();
            if (step % DASH_PERIOD_STEPS == DASH_STEP) input.dash();
            step++;
            return input.build();
        }
    }

    /**
     * Lesbarer Kontext einer Szene: Raum zu Beginn, Raumzustand und Bedrohung, die Muster des
     * Wächters, die in den Bildern vorkamen, die grösste Zahl lebender Gegner und die Phase des
     * Tauchgangs am Ende.
     */
    private static final class Witness {
        private final String start;
        private final TreeSet<Integer> patterns = new TreeSet<>();
        private int alive;
        private String end;

        Witness(GameRun run) {
            var room = run.view().room();
            start =
                    StateDigest.roomText(room, run.view().cycle())
                            + " lage="
                            + room.condition().name()
                            + "/"
                            + room.threat().name();
            end = run.view().phase().name();
        }

        /**
         * @param run Tauchgang nach einem Bild
         */
        void look(GameRun run) {
            Enemy boss = run.view().boss();
            if (boss != null) patterns.add(boss.pattern());
            int living = 0;
            for (var enemy : run.view().enemies()) if (enemy.alive()) living++;
            alive = Math.max(alive, living);
            end = run.view().phase().name();
        }

        String text() {
            var list = new StringJoiner(",");
            for (int pattern : patterns) list.add(Integer.toString(pattern));
            String seen = patterns.isEmpty() ? WorldFrameTrack.NOTHING : list.toString();
            return start + " muster=" + seen + " lebend=" + alive + " ende=" + end;
        }
    }
}
