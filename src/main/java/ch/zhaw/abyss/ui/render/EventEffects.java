package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.application.Settings;
import ch.zhaw.abyss.domain.EnemyKind;
import ch.zhaw.abyss.domain.GameEvent;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.ui.art.Pal;
import ch.zhaw.abyss.ui.art.RoomArt;

import java.util.EnumMap;
import java.util.Map;

/**
 * Übersetzt Domänenereignisse in sichtbare Rückmeldung: Funken, Trümmer, Explosionen, Ringe,
 * Kamerawackeln, Trefferpausen, Blitze, Meldungen und Banner. Wirkt nie auf die Spielregeln zurück.
 */
final class EventEffects {
    private static final double PX = RoomArt.PX;
    private final Effects fx;
    private final Camera camera;
    private final HudRenderer hud;
    private final ScreenFeel feel;

    /** Effektbudget pro Bild: im Schwarm bleiben Funken, Trümmer und Wackeln im Rahmen. */
    private final EffectBudget budget = new EffectBudget();

    /** Verteiltabelle: Reaktion je Ereignisart, für alle Arten eingetragen. */
    private final Map<GameEvent.Type, EventReaction> reactions =
            new EnumMap<>(GameEvent.Type.class);

    /** Setzt das Effektbudget für ein neues Bild zurück. */
    void frame() {
        budget.reset();
    }

    EventEffects(Effects fx, Camera camera, HudRenderer hud, ScreenFeel feel) {
        this.fx = fx;
        this.camera = camera;
        this.hud = hud;
        this.feel = feel;
        registerReactions();
    }

    /**
     * Übersetzt ein Domänenereignis in Effekte.
     *
     * @param e Ereignis
     * @param run laufender Tauchgang
     * @param settings Einstellungen
     */
    void apply(GameEvent e, GameRun run, Settings settings) {
        double x = e.x() * PX, y = e.y() * PX;
        double shake = settings.reducedMotion() ? 0 : settings.screenShake();
        reactions.get(e.type()).react(new EventContext(e, run, settings, x, y, shake, fx.random()));
    }

    /** Trägt für jede Ereignisart ihre Reaktion ein; Arten ohne Rückmeldung ausdrücklich leer. */
    private void registerReactions() {
        new ProgressFeedback(fx, camera, hud, feel).register(reactions);
        new AbilityFeedback(fx, camera, hud, feel).register(reactions);
        new MovementFeedback(fx, feel).register(reactions);
        new KillFeedback(fx, camera, hud, feel, budget).register(reactions);
        new HitFeedback(fx, camera, feel, budget).register(reactions);
        reactions.put(GameEvent.Type.SPAWN, this::spawn);
        reactions.put(GameEvent.Type.ROOM_CLEAR, this::roomClear);
        reactions.put(GameEvent.Type.BOSS_INTRO, this::bossIntro);
        reactions.put(GameEvent.Type.BOSS_PHASE, this::bossPhase);
        reactions.put(GameEvent.Type.REINFORCEMENTS, this::reinforcements);
        reactions.put(GameEvent.Type.MACHINE, this::machine);
        reactions.put(GameEvent.Type.CONDITION, this::condition);
        reactions.put(GameEvent.Type.DOOR, this::door);
        reactions.put(GameEvent.Type.THREAT, this::threat);
        reactions.put(GameEvent.Type.ESCALATION, this::escalation);
        reactions.put(GameEvent.Type.SWING, EventReaction.NONE);
        reactions.put(GameEvent.Type.TELEGRAPH, EventReaction.NONE);
    }

    private void spawn(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        if ("hatch".equals(e.text())) {
            fx.burst(Effects.Kind.GOO, x, y - 4, 10, 70, -Math.PI / 2, 2, Pal.TEAL_4);
            return;
        }
        if ("vent".equals(e.text())) {
            // Lüftung speit einen Schwarm aus
            fx.burst(Effects.Kind.SMOKE, x, y - 4, 8, 60, -Math.PI / 2, 2.2, 0xFF3A3434);
            fx.burst(Effects.Kind.DEBRIS, x, y - 4, 5, 110, -Math.PI / 2, 2, Pal.STEEL_4);
            fx.ring(x, y - 6, 2, 18, .3, Pal.RED_4);
            return;
        }
        fx.burst(Effects.Kind.BUBBLE, x, y - 6, 10, 40, -Math.PI / 2, 2.4, Pal.TEAL_6);
        fx.ring(x, y - 8, 2, 14, .35, Pal.RED_4);
        if ((int) e.amount() == EnemyKind.SMUGGLER.ordinal())
            hud.toast("SCHMUGGLERDROHNE MIT BEUTE · 15 SEKUNDEN", Pal.RUST_6);
    }

    private void roomClear(EventContext context) {
        hud.banner("RAUM GESICHERT", "Beute im Raum · Tür rechts offen", Pal.TEAL_5, 2.4);
        feel.flash = .15;
        feel.flashColor = Pal.TEAL_5;
    }

    private void bossIntro(EventContext context) {
        GameEvent e = context.event();
        hud.bossIntro(e.text(), bossSubtitle(e.text()));
    }

    private void bossPhase(EventContext context) {
        GameEvent e = context.event();
        feel.flash = .35;
        feel.flashColor = Pal.RED_3;
        camera.shake(.5 * context.shake());
        hud.banner(e.amount() >= 2 ? "LETZTE PHASE" : "NOTFALLPROTOKOLL", e.text(), Pal.RED_4, 1.8);
    }

    private void reinforcements(EventContext context) {
        GameEvent e = context.event();
        hud.banner("VERSTÄRKUNG", "Welle " + Math.round(e.amount()), Pal.RED_4, 1.6);
    }

    private void machine(EventContext context) {
        GameEvent e = context.event();
        switch (e.text()) {
            case "VENT" -> vent(context);
            case "LASER" -> laser(context);
            case "STEAM" -> steamValve(context);
            case "ESCAPE", "FLEE" -> smugglerGone(context);
            case "CAUGHT" -> smugglerCaught(context);
            case "LIST_WARN" -> listWarning(context);
            case "LIST" -> listing(context);
            case "EXPOSED" -> coreExposed(context);
            case "SEALED" -> leakSealed(context);
            case "MELTDOWN" -> meltdown(context);
            case "VENTED" -> coreVented(context);
            case "INK" -> ink(context);
            case "BOARDING" -> boarding(context);
            case "FURY" -> fury(context);
            case "CONSOLE" -> console(context);
            default -> trialPassed(context);
        }
    }

    private void vent(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        fx.burst(Effects.Kind.STEAM, x, y - 2, 14, 90, -Math.PI / 2, .8, 0xFFE0F0F8);
        fx.ring(x, y - 2, 3, 22, .35, Pal.TEAL_6);
        if (e.amount() > 0) camera.shake(.25 * context.shake());
    }

    private void laser(EventContext context) {
        double x = context.x(), y = context.y();
        fx.burst(Effects.Kind.SPARK, x, y, 10, 120, 0, 6.3, 0xFFFF6080);
        fx.flash(x, y, 18, 0xFFFF4070, .8, .12);
    }

    private void steamValve(EventContext context) {
        GameEvent e = context.event();
        double y = context.y();
        for (double sx = 20; sx < e.amount() * PX; sx += 22)
            fx.burst(Effects.Kind.STEAM, sx, y - 2, 3, 120, -Math.PI / 2, .6, 0xFFE8F4F8);
        camera.shake(.4 * context.shake());
        hud.toast("DAMPFVENTIL GEÖFFNET", 0xFFE8F4F8);
    }

    private void smugglerGone(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        fx.burst(Effects.Kind.SMOKE, x, y, 8, 40, -Math.PI / 2, 2, Pal.STEEL_5);
        if (e.text().equals("ESCAPE")) hud.toast("SCHMUGGLERDROHNE ENTKOMMEN", Pal.STEEL_6);
    }

    private void smugglerCaught(EventContext context) {
        double x = context.x(), y = context.y();
        fx.burst(Effects.Kind.STAR, x, y, 24, 110, 0, 6.3, Pal.RUST_6);
        fx.ring(x, y, 4, 34, .5, Pal.RUST_6);
        hud.toast("BEUTE GESICHERT · +1 KERN", Pal.RUST_6);
    }

    private void listWarning(EventContext context) {
        hud.toast("SCHLAGSEITE · FESTHALTEN!", Pal.RUST_6);
        camera.shake(.15 * context.shake());
    }

    private void listing(EventContext context) {
        var r = context.random();
        camera.shake(.7 * context.shake());
        for (int k = 0; k < 14; k++)
            fx.burst(
                    Effects.Kind.DUST,
                    camera.left() + r.nextInt(WorldRenderer.W),
                    24,
                    1,
                    40,
                    Math.PI / 2,
                    .6,
                    Pal.STEEL_6);
    }

    private void coreExposed(EventContext context) {
        double x = context.x(), y = context.y();
        fx.ring(x, y, 4, 40, .45, Pal.RUST_6);
        fx.burst(Effects.Kind.SPARK, x, y, 16, 140, 0, 6.3, Pal.RUST_6);
        hud.toast("KERN FREIGELEGT · JETZT ANGREIFEN", Pal.RUST_6);
    }

    private void leakSealed(EventContext context) {
        hud.banner("LECK ABGEDICHTET", "Die Pumpen laufen", Pal.TEAL_5, 2.2);
    }

    private void meltdown(EventContext context) {
        hud.banner(
                "KERNSCHMELZE",
                "Notschalter kühlt den Kern · sonst im letzten Moment ausweichen",
                Pal.RED_4,
                3.4);
        feel.flash = Math.max(feel.flash, .3);
        feel.flashColor = Pal.RED_3;
    }

    private void coreVented(EventContext context) {
        double x = context.x(), y = context.y();
        fx.burst(Effects.Kind.STEAM, x, y, 30, 140, -Math.PI / 2, 3, 0xFFE8F4F8);
        hud.banner("KERN GEKÜHLT", "Der Kern liegt frei · jetzt angreifen", Pal.TEAL_5, 2.4);
    }

    private void ink(EventContext context) {
        hud.toast("TINTENWOLKE · ACHTE AUF DEN KÖDER", Pal.TEAL_5);
    }

    private void boarding(EventContext context) {
        hud.toast("ENTERKOMMANDO", Pal.RED_4);
    }

    private void fury(EventContext context) {
        hud.banner("DAS LICHT RAST", "Die Kaiserin verliert die Geduld", Pal.MYTHIC, 3);
        feel.flash = .6;
        feel.flashColor = Pal.WHITE;
    }

    private void console(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        int color =
                switch ((int) e.amount()) {
                    case 0 -> Pal.RUST_6;
                    case 1 -> 0xFFE8F4F8;
                    case 2 -> Pal.TEAL_5;
                    default -> Pal.RED_4;
                };
        fx.ring(x, y - 12, 4, 40, .5, color);
        feel.flash = Math.max(feel.flash, .15);
        feel.flashColor = color;
        switch ((int) e.amount()) {
            case 0 -> hud.toast("TORPEDO ABGEFEUERT", color);
            case 2 -> hud.toast("KÄLTEKAMMER GEFLUTET", color);
            case 3 -> hud.toast("SICHERHEITSNETZ ÜBERLASTET", color);
            default -> {}
        }
    }

    private void trialPassed(EventContext context) {
        GameEvent e = context.event();
        if (e.text().startsWith("TRIAL:"))
            hud.toast(
                    "PRÜFUNG BESTANDEN · " + e.text().substring(6).toUpperCase() + " · +1 KERN",
                    Pal.TEAL_5);
    }

    private void condition(EventContext context) {
        GameEvent e = context.event();
        if ("ALARM".equals(e.text())) {
            feel.flash = Math.max(feel.flash, .22);
            feel.flashColor = Pal.RED_3;
        }
    }

    private void door(EventContext context) {
        GameEvent e = context.event();
        if (e.amount() >= 0) hud.roomCard(context.run().room());
    }

    private void threat(EventContext context) {
        GameEvent e = context.event();
        if (e.amount() > 0) {
            var threat = ch.zhaw.abyss.domain.Threat.valueOf(e.text());
            hud.banner(
                    "BEDROHUNG · " + threat.title().toUpperCase(),
                    "Hilft: " + threat.counter(),
                    Pal.RED_4,
                    2.2);
            feel.flash = Math.max(feel.flash, .15);
            feel.flashColor = Pal.RED_3;
        }
    }

    private void escalation(EventContext context) {
        hud.banner("DER ABGRUND ERWACHT", "Ab jetzt eskaliert jeder Raum", Pal.MYTHIC, 3.4);
        feel.flash = Math.max(feel.flash, .4);
        feel.flashColor = Pal.MYTHIC;
        camera.shake(.6 * context.shake());
    }

    private static String bossSubtitle(String name) {
        return switch (name) {
            case "Der Schottmeister" -> "Wächter der Hecksektion";
            case "Der Reaktorkern" -> "Herz des Maschinendecks";
            case "Die Brutmutter" -> "Was im Labor entkam";
            case "Die Prismenkaiserin" -> "Licht am Grund des Abgrunds";
            default -> "Herr über die Brücke";
        };
    }
}
