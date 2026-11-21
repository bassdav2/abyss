package ch.zhaw.abyss.ui.render;

import ch.zhaw.abyss.application.Settings;
import ch.zhaw.abyss.domain.EnemyKind;
import ch.zhaw.abyss.domain.GameEvent;
import ch.zhaw.abyss.domain.GameRun;
import ch.zhaw.abyss.domain.Synergy;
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
        reactions.put(GameEvent.Type.HIT, this::hit);
        reactions.put(GameEvent.Type.CRIT, this::crit);
        reactions.put(GameEvent.Type.PLAYER_HIT, this::playerHit);
        reactions.put(GameEvent.Type.SHIELD_HIT, this::block);
        reactions.put(GameEvent.Type.BLOCK, this::block);
        reactions.put(GameEvent.Type.ENEMY_DOWN, this::enemyDown);
        reactions.put(GameEvent.Type.ELITE_DOWN, this::enemyDown);
        reactions.put(GameEvent.Type.BOSS_DOWN, this::bossDown);
        reactions.put(GameEvent.Type.DASH, this::dash);
        reactions.put(GameEvent.Type.JUMP, this::jump);
        reactions.put(GameEvent.Type.AIR_JUMP, this::airJump);
        reactions.put(GameEvent.Type.LAND, this::land);
        reactions.put(GameEvent.Type.PULSE, this::pulse);
        reactions.put(GameEvent.Type.ARC, this::arc);
        reactions.put(GameEvent.Type.CHAIN, this::chain);
        reactions.put(GameEvent.Type.SHIELD, this::shield);
        reactions.put(GameEvent.Type.SHOT, this::shot);
        reactions.put(GameEvent.Type.HARPOON, this::shot);
        reactions.put(GameEvent.Type.TORPEDO, this::shot);
        reactions.put(GameEvent.Type.EXPLOSION, this::explosion);
        reactions.put(GameEvent.Type.FREEZE, this::freeze);
        reactions.put(GameEvent.Type.SONAR, this::sonar);
        reactions.put(GameEvent.Type.OVERDRIVE, this::overdrive);
        reactions.put(GameEvent.Type.DRONE, this::drone);
        reactions.put(GameEvent.Type.FLAME, this::flame);
        reactions.put(GameEvent.Type.SHOCK, this::shock);
        reactions.put(GameEvent.Type.SLAM, this::slam);
        reactions.put(GameEvent.Type.SPAWN, this::spawn);
        reactions.put(GameEvent.Type.LEVEL_UP, this::levelUp);
        reactions.put(GameEvent.Type.NOVA, this::nova);
        reactions.put(GameEvent.Type.ROOM_CLEAR, this::roomClear);
        reactions.put(GameEvent.Type.UPGRADE, this::equip);
        reactions.put(GameEvent.Type.WEAPON, this::equip);
        reactions.put(GameEvent.Type.SYNERGY, this::synergy);
        reactions.put(GameEvent.Type.HEAL, this::heal);
        reactions.put(GameEvent.Type.PURCHASE, this::purchase);
        reactions.put(GameEvent.Type.CURSE, this::curse);
        reactions.put(GameEvent.Type.DEFEAT, this::defeat);
        reactions.put(GameEvent.Type.VICTORY, this::victory);
        reactions.put(GameEvent.Type.REVIVE, this::revive);
        reactions.put(GameEvent.Type.BOSS_INTRO, this::bossIntro);
        reactions.put(GameEvent.Type.BOSS_PHASE, this::bossPhase);
        reactions.put(GameEvent.Type.SUPPLY, this::supply);
        reactions.put(GameEvent.Type.CRATE_BREAK, this::crateBreak);
        reactions.put(GameEvent.Type.PICKUP, this::pickup);
        reactions.put(GameEvent.Type.CORE, this::coreCollected);
        reactions.put(GameEvent.Type.REINFORCEMENTS, this::reinforcements);
        reactions.put(GameEvent.Type.MACHINE, this::machine);
        reactions.put(GameEvent.Type.CONDITION, this::condition);
        reactions.put(GameEvent.Type.DOOR, this::door);
        reactions.put(GameEvent.Type.THREAT, this::threat);
        reactions.put(GameEvent.Type.ESCALATION, this::escalation);
        reactions.put(GameEvent.Type.EVOLUTION, this::evolution);
        reactions.put(GameEvent.Type.SWING, EventReaction.NONE);
        reactions.put(GameEvent.Type.TELEGRAPH, EventReaction.NONE);
    }

    private void hit(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        var r = context.random();
        boolean burn = "BURN".equals(e.text());
        budget.countHit();
        if (!burn && budget.hits() <= 24) {
            fx.burst(
                    Effects.Kind.SPARK,
                    x,
                    y,
                    budget.hits() <= 8 ? 6 : 2,
                    110,
                    direction(context.run(), x),
                    1.6,
                    Pal.RUST_7);
            if (budget.hits() <= 2) {
                feel.hitStop = Math.max(feel.hitStop, .035);
                camera.shake(.06 * context.shake());
            }
        }
        // In riesigen Schwärmen nur ein Teil der Zahlen, sonst wird das Bild unlesbar.
        if (context.settings().damageNumbers() && (e.amount() >= 1 || !burn) && budget.hits() <= 14)
            fx.text(
                    number(e.amount()),
                    x + r.nextInt(7) - 3,
                    y - 6,
                    .6,
                    burn ? Pal.RUST_5 : Pal.BONE,
                    1);
    }

    private void crit(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        int tier = e.text().contains("#") ? e.text().charAt(e.text().length() - 1) - '0' : 1;
        int color =
                tier >= 3
                        ? Pal.prism(feel.time * 2 + x * .01)
                        : tier == 2 ? Pal.VIOLET_4 : Pal.RUST_6;
        if (budget.countHit() <= 30) {
            fx.burst(
                    Effects.Kind.SPARK,
                    x,
                    y,
                    12,
                    170,
                    direction(context.run(), x),
                    1.9,
                    Pal.RUST_7);
            fx.burst(Effects.Kind.STAR, x, y, 3 * tier, 40, -Math.PI / 2, 2, color);
            fx.flash(x, y, 40 + 14 * tier, color, .8, .12);
        }
        if (budget.hits() <= 6) {
            feel.hitStop = Math.max(feel.hitStop, .07);
            camera.shake(.14 * context.shake());
        }
        if (context.settings().damageNumbers() && budget.hits() <= 20)
            fx.text(
                    number(e.amount()) + (tier >= 3 ? "!!!" : tier == 2 ? "!!" : "!"),
                    x,
                    y - 8,
                    .8,
                    color,
                    2);
    }

    private void playerHit(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        fx.burst(Effects.Kind.SPARK, x, y, 10, 120, -Math.PI / 2, 3, Pal.RED_4);
        fx.burst(Effects.Kind.DEBRIS, x, y, 4, 90, -Math.PI / 2, 2, Pal.STEEL_4);
        camera.shake(.35 * context.shake());
        feel.aberration = .25;
        feel.flash = .18;
        feel.flashColor = Pal.RED_3;
        feel.hitStop = Math.max(feel.hitStop, .06);
        if (context.settings().damageNumbers())
            fx.text("-" + Math.round(e.amount()), x, y - 10, .8, Pal.RED_4, 1);
    }

    private void block(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        if (budget.countBlock() > 3) return;
        fx.burst(Effects.Kind.SPARK, x, y, 8, 100, -Math.PI / 2, 3, Pal.TEAL_5);
        fx.ring(x, y, 4, 16, .25, Pal.TEAL_5);
        if (e.type() == GameEvent.Type.BLOCK
                && budget.blocks() == 1
                && feel.time - budget.lastBlockLabelSeconds() > .35) {
            budget.rememberBlockLabel(feel.time);
            fx.text("GEBLOCKT", x, y - 12, .6, Pal.TEAL_5, 1);
        }
    }

    private void enemyDown(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        double shake = context.shake();
        var down = kind(e.amount());
        if (down.swarm() || down == EnemyKind.EGG) {
            swarmDown(context, down);
            return;
        }
        var kind = down;
        boolean organic =
                kind == EnemyKind.JELLY
                        || kind == EnemyKind.EEL
                        || kind == EnemyKind.BROOD
                        || kind == EnemyKind.HIVE
                        || kind == EnemyKind.EMPRESS;
        if (organic) {
            fx.burst(
                    Effects.Kind.GOO,
                    x,
                    y,
                    22,
                    150,
                    -Math.PI / 2,
                    2.6,
                    kind == EnemyKind.JELLY ? Pal.VIOLET_4 : Pal.TEAL_4);
            fx.burst(Effects.Kind.BUBBLE, x, y, 14, 50, -Math.PI / 2, 2, Pal.TEAL_6);
        } else {
            fx.burst(Effects.Kind.DEBRIS, x, y, 16, 170, -Math.PI / 2, 2.6, Pal.STEEL_4);
            fx.burst(Effects.Kind.DEBRIS, x, y, 8, 150, -Math.PI / 2, 2.6, Pal.RUST_3);
            fx.burst(Effects.Kind.SMOKE, x, y, 8, 30, -Math.PI / 2, 2, 0xFF3A3434);
            fx.explosion(x, y, e.type() == GameEvent.Type.ELITE_DOWN ? 18 : 9, false);
        }
        camera.shake((e.type() == GameEvent.Type.ELITE_DOWN ? .3 : .12) * shake);
        feel.hitStop = Math.max(feel.hitStop, .05);
        if (e.type() == GameEvent.Type.ELITE_DOWN)
            hud.toast("ELITE ZERSTÖRT · +1 KERN", Pal.TEAL_5);
    }

    /** Schwarmgegner und Eier zerplatzen klein; ab dem Budget je Bild gar nicht mehr. */
    private void swarmDown(EventContext context, EnemyKind down) {
        double x = context.x(), y = context.y();
        double shake = context.shake();
        // Schwarmgegner zerplatzen klein, damit hundert Abschüsse lesbar bleiben
        if (budget.countSwarmDown() > 40) return;
        int color =
                switch (down) {
                    case GLOWFISH -> Pal.VIOLET_4;
                    case PRISM -> Pal.prism(feel.time + x * .02);
                    case SPITTER -> Pal.GREEN_4;
                    case LANCER -> Pal.TEAL_5;
                    case CRAB -> Pal.STEEL_5;
                    case FUSE -> Pal.RUST_6;
                    default -> Pal.RUST_4;
                };
        fx.burst(
                Effects.Kind.DEBRIS,
                x,
                y,
                budget.swarmDowns() <= 12 ? 6 : 3,
                120,
                -Math.PI / 2,
                2.6,
                color);
        if (budget.swarmDowns() <= 6) fx.explosion(x, y, 5, false);
        if (budget.swarmDowns() <= 3) camera.shake(.04 * shake);
    }

    private void bossDown(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        var r = context.random();
        for (int i = 0; i < 6; i++)
            fx.explosion(x + r.nextInt(50) - 25, y + r.nextInt(40) - 20, 14 + r.nextInt(16), false);
        if ((int) e.amount() == EnemyKind.EMPRESS.ordinal())
            for (int i = 0; i < 12; i++)
                fx.ring(x, y, 3, 40 + i * 18, .6 + i * .08, Pal.prism(i / 12.0));
        fx.burst(Effects.Kind.DEBRIS, x, y, 40, 220, -Math.PI / 2, 3, Pal.STEEL_4);
        camera.shake(1.0 * context.shake());
        feel.slowMotion = 1.4;
        feel.flash = .8;
        feel.flashColor = Pal.WHITE;
        hud.banner(e.text().toUpperCase(), "BEZWUNGEN", Pal.RUST_6, 3);
    }

    private void dash(EventContext context) {
        double x = context.x(), y = context.y();
        feel.dashGhost = 0;
        fx.burst(Effects.Kind.DUST, x, y, 6, 60, Math.PI, 1, Pal.STEEL_6);
    }

    private void jump(EventContext context) {
        double x = context.x(), y = context.y();
        fx.burst(Effects.Kind.DUST, x, y, 5, 50, -Math.PI / 2, 2.5, Pal.STEEL_6);
    }

    private void airJump(EventContext context) {
        double x = context.x(), y = context.y();
        fx.ring(x, y, 2, 12, .3, Pal.TEAL_5);
        fx.burst(Effects.Kind.BUBBLE, x, y, 8, 40, Math.PI / 2, 2, Pal.TEAL_6);
    }

    private void land(EventContext context) {
        double x = context.x(), y = context.y();
        fx.burst(Effects.Kind.DUST, x - 3, y, 4, 60, Math.PI, .6, Pal.STEEL_6);
        fx.burst(Effects.Kind.DUST, x + 3, y, 4, 60, 0, .6, Pal.STEEL_6);
    }

    private void pulse(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        double radius = Math.abs(e.amount()) * PX;
        boolean hostile = e.amount() < 0;
        int color = hostile ? Pal.GREEN_4 : Pal.TEAL_5;
        fx.ring(x, y, 4, radius, .45, color);
        fx.ring(x, y, 2, radius * .7, .35, Pal.WHITE);
        fx.flash(x, y, radius * 1.4, color, 1, .3);
        camera.shake(.2 * context.shake());
    }

    private void arc(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        if ("beam".equals(e.text())) {
            fx.flash(x, y, 200, Pal.GREEN_4, 1.2, .45);
            camera.shake(.25 * context.shake());
        } else {
            fx.burst(Effects.Kind.SPARK, x, y, 10, 120, 0, 6.3, Pal.TEAL_6);
            fx.flash(x, y, 50, Pal.TEAL_5, .9, .2);
        }
    }

    private void chain(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        fx.bolt(e.x2() * PX, e.y2() * PX, x, y, .18, Pal.TEAL_5);
        fx.flash(x, y, 36, Pal.TEAL_5, .8, .15);
    }

    private void shield(EventContext context) {
        double x = context.x(), y = context.y();
        fx.ring(x, y, 6, 22, .4, Pal.TEAL_5);
    }

    private void shot(EventContext context) {
        double x = context.x(), y = context.y();
        fx.burst(Effects.Kind.SPARK, x, y, 4, 80, 0, 6.3, Pal.RUST_6);
        fx.flash(x, y, 30, Pal.RUST_6, .7, .08);
    }

    private void explosion(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        double radius = e.amount() * PX;
        boolean acid = "acid".equals(e.text());
        if (acid) {
            fx.burst(Effects.Kind.GOO, x, y, 10, 80, -Math.PI / 2, 2, Pal.GREEN_4);
            fx.burst(Effects.Kind.SMOKE, x, y, 5, 20, -Math.PI / 2, 1, Pal.GREEN_2);
        } else {
            fx.explosion(x, y, radius, false);
            camera.shake(Math.min(.8, radius / 60) * context.shake());
            feel.hitStop = Math.max(feel.hitStop, .04);
        }
    }

    private void freeze(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        double radius = Math.max(10, e.amount() * PX);
        if (e.amount() > 0) fx.explosion(x, y, radius, true);
        else fx.burst(Effects.Kind.ICE, x, y, 6, 60, -Math.PI / 2, 3, Pal.TEAL_6);
    }

    private void sonar(EventContext context) {
        double x = context.x(), y = context.y();
        fx.ring(x, y, 4, 320, 1.2, Pal.TEAL_5);
        fx.ring(x, y, 2, 220, .9, Pal.TEAL_6);
        hud.toast("SONAR · ALLE ZIELE MARKIERT", Pal.TEAL_5);
    }

    private void overdrive(EventContext context) {
        double x = context.x(), y = context.y();
        fx.burst(Effects.Kind.SPARK, x, y, 20, 150, 0, 6.3, Pal.RUST_6);
        fx.flash(x, y, 60, Pal.RUST_6, 1, .3);
        hud.toast("ÜBERLASTUNG", Pal.RUST_6);
    }

    private void drone(EventContext context) {
        double x = context.x(), y = context.y();
        fx.burst(Effects.Kind.STAR, x, y, 8, 40, 0, 6.3, Pal.TEAL_5);
    }

    private void flame(EventContext context) {
        double x = context.x(), y = context.y();
        fx.burst(Effects.Kind.FLAME, x, y, 6, 60, 0, 6.3, Pal.RUST_6);
    }

    private void shock(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        var r = context.random();
        double radius = e.amount() * PX;
        fx.ring(x, y, 4, radius, .3, Pal.TEAL_6);
        for (int i = 0; i < 5; i++) {
            double a = r.nextDouble() * Math.PI * 2;
            fx.bolt(x, y, x + Math.cos(a) * radius, y + Math.sin(a) * radius, .2, Pal.TEAL_5);
        }
        fx.flash(x, y, radius * 2, Pal.TEAL_5, 1, .25);
    }

    private void slam(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        double radius = e.amount() * PX;
        fx.burst(Effects.Kind.DUST, x, y, 16, 140, Math.PI, .5, Pal.STEEL_6);
        fx.burst(Effects.Kind.DUST, x, y, 16, 140, 0, .5, Pal.STEEL_6);
        fx.burst(Effects.Kind.DEBRIS, x, y, 6, 120, -Math.PI / 2, 1.5, Pal.STEEL_3);
        fx.ring(x, y - 2, 4, radius, .3, "player".equals(e.text()) ? Pal.TEAL_5 : Pal.RUST_5);
        camera.shake(.35 * context.shake());
    }

    private void nova(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        double radius = e.amount() * PX;
        fx.ring(x, y, 8, radius, .5, Pal.RUST_6);
        fx.ring(x, y, 4, radius * .7, .4, Pal.WHITE);
        fx.flash(x, y, radius, Pal.RUST_6, .9, .2);
        camera.shake(.3 * context.shake());
        feel.flash = Math.max(feel.flash, .12);
        feel.flashColor = Pal.RUST_6;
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

    private void levelUp(EventContext context) {
        GameEvent e = context.event();
        double px = context.playerX(), py = context.playerY();
        fx.ring(px, py, 6, 70, .6, Pal.VIOLET_4);
        fx.ring(px, py, 4, 40, .45, Pal.VIOLET_5);
        fx.burst(Effects.Kind.STAR, px, py, 24, 110, 0, 6.3, Pal.VIOLET_5);
        fx.flash(px, py, 60, Pal.VIOLET_4, 1, .25);
        feel.flash = Math.max(feel.flash, .2);
        feel.flashColor = Pal.VIOLET_4;
        hud.banner("LEVEL " + (int) e.amount(), "Wähle ein Upgrade", Pal.VIOLET_4, 1.6);
    }

    private void roomClear(EventContext context) {
        hud.banner("RAUM GESICHERT", "Beute im Raum · Tür rechts offen", Pal.TEAL_5, 2.4);
        feel.flash = .15;
        feel.flashColor = Pal.TEAL_5;
    }

    private void equip(EventContext context) {
        GameEvent e = context.event();
        double px = context.playerX(), py = context.playerY();
        fx.burst(Effects.Kind.STAR, px, py, 18, 70, 0, 6.3, Pal.RUST_6);
        fx.ring(px, py, 4, 26, .5, Pal.RUST_6);
        hud.toast(
                e.text() + (e.type() == GameEvent.Type.WEAPON ? " ausgerüstet" : " installiert"),
                Pal.RUST_6);
    }

    private void synergy(EventContext context) {
        GameEvent e = context.event();
        double px = context.playerX(), py = context.playerY();
        fx.burst(Effects.Kind.STAR, px, py, 30, 110, 0, 6.3, Pal.VIOLET_4);
        fx.ring(px, py, 6, 46, .7, Pal.VIOLET_4);
        fx.ring(px, py, 2, 30, .5, Pal.WHITE);
        feel.flash = Math.max(feel.flash, .12);
        feel.flashColor = Pal.VIOLET_4;
        String effect = "";
        for (var synergy : Synergy.values())
            if (synergy.title().equals(e.text())) effect = synergy.effect();
        hud.toast("SYNERGIE: " + e.text() + " · " + effect, Pal.VIOLET_4);
    }

    private void heal(EventContext context) {
        double px = context.playerX(), py = context.playerY();
        fx.burst(Effects.Kind.PLUS, px, py, 12, 40, -Math.PI / 2, 2, Pal.GREEN_4);
        hud.toast("Reserven aufgefüllt", Pal.GREEN_4);
    }

    private void purchase(EventContext context) {
        fx.burst(
                Effects.Kind.STAR,
                context.playerX(),
                context.playerY(),
                10,
                50,
                -Math.PI / 2,
                2,
                Pal.RUST_6);
    }

    private void curse(EventContext context) {
        GameEvent e = context.event();
        double px = context.playerX(), py = context.playerY();
        fx.burst(Effects.Kind.SMOKE, px, py, 16, 40, -Math.PI / 2, 3, Pal.VIOLET_2);
        fx.burst(Effects.Kind.STAR, px, py, 10, 60, 0, 6.3, Pal.VIOLET_4);
        hud.toast("FLUCH ANGENOMMEN · " + e.text(), Pal.VIOLET_4);
    }

    private void defeat(EventContext context) {
        feel.slowMotion = 1.2;
        feel.flash = .5;
        feel.flashColor = Pal.RED_2;
        camera.shake(.6 * context.shake());
    }

    private void victory(EventContext context) {
        feel.flash = .9;
        feel.flashColor = Pal.WHITE;
    }

    private void revive(EventContext context) {
        double x = context.x(), y = context.y();
        fx.ring(x, y, 4, 80, .8, Pal.RUST_6);
        fx.burst(Effects.Kind.STAR, x, y, 30, 120, 0, 6.3, Pal.RUST_6);
        feel.flash = .6;
        feel.flashColor = Pal.RUST_7;
        hud.banner("NOTFALLKAPSEL", "Zweiter Atemzug", Pal.RUST_6, 2);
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

    private void supply(EventContext context) {
        hud.toast(context.event().text(), Pal.GREEN_4);
    }

    private void crateBreak(EventContext context) {
        double x = context.x(), y = context.y();
        fx.burst(Effects.Kind.DEBRIS, x, y, 10, 120, -Math.PI / 2, 2.4, Pal.RUST_3);
        fx.burst(Effects.Kind.DUST, x, y, 6, 50, -Math.PI / 2, 2, Pal.STEEL_6);
    }

    private void pickup(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        int color =
                switch (e.text()) {
                    case "HEALTH" -> Pal.GREEN_4;
                    case "ENERGY" -> Pal.TEAL_5;
                    default -> Pal.RUST_6;
                };
        fx.burst(Effects.Kind.STAR, x, y, 2, 30, -Math.PI / 2, 2, color);
        hud.pickup(e.text(), e.amount());
    }

    private void coreCollected(EventContext context) {
        GameEvent e = context.event();
        double x = context.x(), y = context.y();
        fx.burst(Effects.Kind.STAR, x, y, 10, 60, 0, 6.3, Pal.TEAL_5);
        hud.toast("+" + Math.round(e.amount()) + " KERN", Pal.TEAL_5);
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

    private void evolution(EventContext context) {
        GameEvent e = context.event();
        double px = context.playerX(), py = context.playerY();
        for (int i = 0; i < 6; i++)
            fx.ring(px, py, 3, 20 + i * 16, .5 + i * .1, Pal.prism(i / 6.0));
        fx.burst(Effects.Kind.STAR, px, py, 40, 140, 0, 6.3, Pal.MYTHIC);
        feel.flash = Math.max(feel.flash, .5);
        feel.flashColor = Pal.MYTHIC;
        camera.shake(.4 * context.shake());
        hud.banner("EVOLUTION", e.text().toUpperCase(), Pal.MYTHIC, 2.8);
    }

    private static EnemyKind kind(double ordinal) {
        var kinds = EnemyKind.values();
        return kinds[(int) Math.max(0, Math.min(kinds.length - 1, ordinal))];
    }

    /** Kurze Schadenszahl: ab zehntausend mit K, ab einer Million mit M. */
    static String number(double amount) {
        long value = Math.round(amount);
        if (value >= 1_000_000) return String.format("%.1fM", value / 1e6);
        if (value >= 10_000) return (value / 1000) + "K";
        return Long.toString(value);
    }

    private double direction(GameRun run, double x) {
        return x >= run.player().x() * PX ? -.3 : Math.PI + .3;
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
