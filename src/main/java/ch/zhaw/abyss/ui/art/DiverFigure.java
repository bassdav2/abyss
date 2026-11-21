package ch.zhaw.abyss.ui.art;

import ch.zhaw.abyss.application.Cosmetics;
import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.Weapon;
import ch.zhaw.abyss.ui.art.DiverArt.Anim;
import ch.zhaw.abyss.ui.pixel.Sprite;

/**
 * Malt ein Einzelbild der Taucherfigur in Malreihenfolge: hinteres Bein und hinterer Arm, Rücken,
 * Rumpf, vorderes Bein, Helm, Waffe und vorderer Arm.
 *
 * <p>Zeichnungsdaten: Raster 48 x 48 Pixel, Ursprung oben links.
 *
 * <p>Muster: Pure Fabrication (aus {@link DiverArt} gelöst), Mitspieler {@link DiverPoses}, {@link
 * HelmetStyle}, {@link WeaponStamps}.
 */
final class DiverFigure {
    private DiverFigure() {}

    static Sprite paint(Cosmetics look, Weapon weapon, DiverClass diver, Pose pose, Anim anim) {
        var p = new Painter(DiverArt.SIZE, DiverArt.SIZE);
        DiverLooks colors = DiverLooks.of(look);
        int[] suit = colors.suit();
        int[] trim = colors.trim();
        int visor = colors.visor();
        boolean heavy = diver == DiverClass.TITAN;
        double hipX = 24 + pose.lean(), hipY = 31 + pose.bob();
        if (anim == Anim.DOWN) return down(p, suit, trim, visor);
        double shoulderY = hipY - 9;
        double frontShoulderX = hipX + 3 + pose.tilt() * 6,
                backShoulderX = hipX - 3 + pose.tilt() * 6;
        int legWidth = heavy ? 5 : 4;

        // Hinteres Bein und hinterer Arm liegen im Schatten.
        leg(
                p,
                hipX - 1.5,
                hipY,
                pose.backFootX(),
                pose.backFootY(),
                legWidth,
                Pal.shade(suit[0], .9),
                Pal.STEEL_1,
                trim[0]);
        arm(
                p,
                backShoulderX,
                shoulderY,
                pose.backHandX(),
                pose.backHandY(),
                suit[0],
                Pal.STEEL_1,
                heavy);

        // Atemflaschen auf dem Rücken.
        double tankX = hipX - 9 + pose.tilt() * 5;
        tanks(p, tankX, hipY - 13, trim, heavy);

        if (diver == DiverClass.SPARK) antenna(p, tankX + 2, hipY - 14, anim);
        if (diver == DiverClass.HARPOONER) scarf(p, hipX - 4 + pose.tilt() * 6, hipY - 11, pose);

        // Rumpf mit Brustplatte und Gürtel.
        torso(p, hipX, hipY, suit, trim, pose.tilt(), heavy);
        accessory(p, diver, hipX + pose.tilt() * 3, hipY, trim);

        leg(
                p,
                hipX + 1.5,
                hipY,
                pose.frontFootX(),
                pose.frontFootY(),
                legWidth,
                suit[1],
                Pal.STEEL_2,
                trim[1]);

        // Helm sitzt leicht vor der Körpermitte.
        double helmetX = hipX + 1 + pose.tilt() * 9, helmetY = hipY - 16;
        HelmetStyle.of(look.helmet()).paint(p, helmetX, helmetY, trim, visor);

        // Waffe hinter der vorderen Hand, danach Arm und Handschuh.
        WeaponStamps.paint(
                p,
                weapon,
                pose.frontHandX(),
                pose.frontHandY(),
                Math.toRadians(pose.weaponAngle()));
        arm(
                p,
                frontShoulderX,
                shoulderY,
                pose.frontHandX(),
                pose.frontHandY(),
                suit[1],
                Pal.STEEL_2,
                heavy);
        if (weapon == Weapon.TESLA) teslaGlove(p, pose.frontHandX(), pose.frontHandY());
        else glove(p, pose.frontHandX(), pose.frontHandY());

        p.outline(Pal.OUTLINE);
        return p.sprite(DiverArt.ANCHOR_X, DiverArt.ANCHOR_Y);
    }

    private static void leg(
            Painter p,
            double hipX,
            double hipY,
            double footX,
            double footY,
            int width,
            int color,
            int boot,
            int trim) {
        double ankleX = footX, ankleY = footY - 3;
        double[] knee = new Kinematics(6.6, 1).joint(hipX, hipY, ankleX, ankleY);
        p.thick(hipX, hipY, knee[0], knee[1], width, color);
        p.thick(knee[0], knee[1], ankleX, ankleY, width - 1, color);
        // Taucherstiefel mit schwerer Sohle und Messingkappe.
        int bx = (int) Math.round(footX - 3), by = (int) Math.round(footY - 4);
        p.rect(bx, by, 6, 3, boot);
        p.rect(bx, by + 3, 7, 1, Pal.STEEL_0);
        p.rect(bx + 5, by + 1, 2, 2, trim);
        p.px(bx + 1, by, Pal.shade(boot, 1.6));
    }

    private static void arm(
            Painter p,
            double shoulderX,
            double shoulderY,
            double handX,
            double handY,
            int color,
            int cuff,
            boolean heavy) {
        double[] elbow = new Kinematics(5.2, -1).joint(shoulderX, shoulderY, handX, handY);
        p.thick(shoulderX, shoulderY, elbow[0], elbow[1], heavy ? 4 : 3, color);
        p.thick(elbow[0], elbow[1], handX, handY, heavy ? 4 : 3, color);
        p.thick(
                handX - (handX - elbow[0]) * .25,
                handY - (handY - elbow[1]) * .25,
                handX,
                handY,
                3,
                cuff);
    }

    private static void glove(Painter p, double x, double y) {
        p.ellipse(x, y, 1.8, 1.8, Pal.STEEL_2);
        p.px((int) Math.floor(x) - 1, (int) Math.floor(y) - 1, Pal.STEEL_4);
    }

    private static void teslaGlove(Painter p, double x, double y) {
        p.ellipse(x, y, 2.6, 2.4, Pal.STEEL_3);
        p.rect((int) x - 2, (int) y - 3, 5, 1, Pal.RUST_5);
        p.light((int) x + 2, (int) y - 1, Pal.TEAL_6);
        p.light((int) x + 3, (int) y + 1, Pal.TEAL_5);
        p.light((int) x, (int) y - 4, Pal.TEAL_5);
    }

    private static void tanks(Painter p, double x, double y, int[] trim, boolean heavy) {
        int tx = (int) Math.round(x), ty = (int) Math.round(y);
        int w = heavy ? 5 : 4;
        p.box(tx, ty + 1, w, 11, new int[] {Pal.STEEL_2, Pal.STEEL_4, Pal.STEEL_5});
        p.box(tx + 1, ty, w, 11, new int[] {Pal.STEEL_3, Pal.STEEL_5, Pal.STEEL_6});
        p.rect(tx + 1, ty - 1, 2, 1, trim[1]);
        p.px(tx + 2, ty - 2, Pal.RED_3);
        p.rect(tx, ty + 5, w + 1, 1, trim[0]);
    }

    private static void torso(
            Painter p,
            double hipX,
            double hipY,
            int[] suit,
            int[] trim,
            double tilt,
            boolean heavy) {
        int w = heavy ? 13 : 11;
        int x = (int) Math.round(hipX - w / 2.0 + tilt * 3), y = (int) Math.round(hipY - 11);
        p.rect(x + 1, y, w - 2, 12, suit[1]);
        p.rect(x, y + 1, w, 10, suit[1]);
        p.rect(x + 1, y + 1, 2, 8, suit[2]);
        p.rect(x + w - 2, y + 2, 1, 9, suit[0]);
        // Brustplatte mit Nieten.
        p.box(x + 3, y + 2, w - 5, 5, trim);
        p.px(x + 4, y + 3, trim[3]);
        p.px(x + w - 4, y + 3, trim[0]);
        if (heavy) p.rect(x + 2, y + 7, w - 4, 1, trim[0]);
        // Gürtel mit Schnalle.
        p.rect(x, y + 10, w, 2, Pal.RUST_1);
        p.rect(x + w / 2, y + 10, 2, 2, trim[2]);
    }

    private static void antenna(Painter p, double x, double y, Anim anim) {
        int ax = (int) Math.round(x), ay = (int) Math.round(y);
        p.line(ax, ay, ax - 2, ay - 11, Pal.STEEL_4);
        p.light(ax - 2, ay - 12, Pal.RED_4);
        p.px(ax - 1, ay - 6, Pal.STEEL_5);
        p.px(ax - 3, ay - 8, Pal.STEEL_5);
    }

    private static void scarf(Painter p, double x, double y, Pose pose) {
        double wave = pose.bob() * .8 + pose.lean() * .5;
        for (int i = 0; i < 9; i++) {
            double sx = x - i * 1.1 - Math.max(0, pose.lean()) * i * .25;
            double sy = y + i * .55 + Math.sin(i * .9 + wave) * .8;
            p.rect(
                    (int) Math.round(sx),
                    (int) Math.round(sy),
                    2,
                    2,
                    i % 3 == 0 ? Pal.RED_3 : Pal.RED_2);
        }
    }

    private static void accessory(
            Painter p, DiverClass diver, double hipX, double hipY, int[] trim) {
        int x = (int) Math.round(hipX), y = (int) Math.round(hipY);
        switch (diver) {
            case MECHANIC -> {
                p.rect(x - 6, y - 2, 3, 3, Pal.RUST_2);
                p.rect(x + 3, y - 2, 3, 3, Pal.RUST_2);
                p.px(x - 5, y - 2, Pal.RUST_3);
            }
            case WELDER -> {
                p.rect(x - 3, y - 7, 7, 9, Pal.RUST_1);
                p.rect(x - 3, y - 7, 7, 1, Pal.RUST_3);
                p.px(x, y - 4, Pal.RUST_5);
                p.px(x + 1, y - 3, Pal.RUST_4);
            }
            case TITAN -> {
                p.sphere(x - 5, y - 10, 3.5, 3, trim);
                p.sphere(x + 5, y - 10, 3.5, 3, trim);
            }
            case HARPOONER -> p.rect(x - 5, y - 9, 11, 1, Pal.RUST_2);
            case SPARK -> {
                p.rect(x + 2, y - 6, 3, 3, Pal.STEEL_2);
                p.light(x + 3, y - 5, Pal.TEAL_5);
            }
        }
    }

    private static Sprite down(Painter p, int[] suit, int[] trim, int visor) {
        // Zusammengesunkene Figur am Boden für die Niederlage.
        p.rect(12, 38, 18, 5, suit[1]);
        p.rect(12, 38, 18, 1, suit[2]);
        p.rect(28, 39, 7, 4, Pal.STEEL_2);
        p.rect(8, 37, 6, 6, Pal.STEEL_4);
        p.sphere(34, 37, 6, 5.5, trim);
        p.light(37, 36, Pal.mix(visor, Pal.INK, .5));
        p.outline(Pal.OUTLINE);
        return p.sprite(DiverArt.ANCHOR_X, DiverArt.ANCHOR_Y);
    }
}
