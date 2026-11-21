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
 * <p>Zustandslos.
 *
 * <p>Muster: Pure Fabrication (aus {@link DiverArt} gelöst), Mitspieler {@link DiverPoses}, {@link
 * HelmetStyle}, {@link WeaponStamps}.
 */
final class DiverFigure {
    /** Stufe der Anzugrampe für die Lichtkante. */
    private static final int SUIT_LIGHT = 2;

    /** Stufe der Metallrampe für die helle Fläche. */
    private static final int TRIM_LIGHT = 2;

    /** Stufe der Metallrampe für den Glanz. */
    private static final int TRIM_GLOSS = 3;

    /** Hüfte in Ruhe, Spalte in Pixeln (unter dem Anker). */
    private static final int HIP_X_PX = 24;

    /** Hüfte in Ruhe, Zeile in Pixeln. */
    private static final int HIP_Y_PX = 31;

    /** Länge von Ober- und Unterschenkel in Pixeln. */
    private static final double LEG_SEGMENT_PX = 6.6;

    /** Beugerichtung des Knies: nach vorn. */
    private static final int KNEE_BEND = 1;

    /** Länge von Ober- und Unterarm in Pixeln. */
    private static final double ARM_SEGMENT_PX = 5.2;

    /** Beugerichtung des Ellbogens: nach hinten. */
    private static final int ELBOW_BEND = -1;

    /** Helligkeit des hinteren Beins im Schatten, Faktor auf die dunkle Anzugstufe. */
    private static final double SHADOW_SIDE_SHADE_FACTOR = .9;

    /** Helligkeit des Glanzpunkts auf dem Stiefel, Faktor auf die Stiefelfarbe. */
    private static final double BOOT_GLINT_SHADE_FACTOR = 1.6;

    /** Anteil Tinte im erloschenen Visier der zusammengesunkenen Figur. */
    private static final double DOWN_VISOR_INK_SHARE = .5;

    /** Zahl der Glieder des Schals. */
    private static final int SCARF_SEGMENT_COUNT = 9;

    /** Jedes wievielte Schalglied hell ist. */
    private static final int SCARF_STRIPE_PERIOD = 3;

    /** Phasenversatz der Schalwelle je Pixel Wippen in Radiant. */
    private static final double SCARF_WAVE_PER_BOB = .8;

    /** Phasenversatz der Schalwelle je Pixel Neigung in Radiant. */
    private static final double SCARF_WAVE_PER_LEAN = .5;

    /** Phasenversatz der Schalwelle je Glied in Radiant. */
    private static final double SCARF_WAVE_PER_SEGMENT = .9;

    private static final SpriteSpec SPEC =
            new SpriteSpec(DiverArt.SIZE, DiverArt.SIZE, DiverArt.ANCHOR_X, DiverArt.ANCHOR_Y);

    private final Painter p;
    private final Cosmetics look;
    private final Weapon weapon;
    private final DiverClass diver;
    private final Pose pose;
    private final Anim anim;
    private final int[] suit;
    private final int[] trim;
    private final int visor;
    private final boolean heavy;

    private DiverFigure(Cosmetics look, Weapon weapon, DiverClass diver, Pose pose, Anim anim) {
        this.look = look;
        this.weapon = weapon;
        this.diver = diver;
        this.pose = pose;
        this.anim = anim;
        this.p = SPEC.canvas();
        DiverLooks colors = DiverLooks.of(look);
        this.suit = colors.suit();
        this.trim = colors.trim();
        this.visor = colors.visor();
        this.heavy = diver == DiverClass.TITAN;
    }

    static Sprite paint(Cosmetics look, Weapon weapon, DiverClass diver, Pose pose, Anim anim) {
        return new DiverFigure(look, weapon, diver, pose, anim).paint();
    }

    private Sprite paint() {
        double hipX = HIP_X_PX + pose.lean(), hipY = HIP_Y_PX + pose.bob();
        if (anim == Anim.DOWN) return down();
        double shoulderY = hipY - 9;
        double frontShoulderX = hipX + 3 + pose.tilt() * 6,
                backShoulderX = hipX - 3 + pose.tilt() * 6;
        int legWidth = heavy ? 5 : 4;

        shadowSide(hipX, hipY, backShoulderX, shoulderY, legWidth);
        back(hipX, hipY);

        // Rumpf mit Brustplatte und Gürtel.
        torso(hipX, hipY, pose.tilt());
        accessory(hipX + pose.tilt() * 3, hipY);

        leg(
                new Limb(hipX + 1.5, hipY, pose.frontFootX(), pose.frontFootY()),
                legWidth,
                suit[1],
                Pal.STEEL_2,
                trim[1]);

        // Helm sitzt leicht vor der Körpermitte.
        double helmetX = hipX + 1 + pose.tilt() * 9, helmetY = hipY - 16;
        HelmetStyle.of(look.helmet()).paint(p, helmetX, helmetY, trim, visor);

        weaponHand(frontShoulderX, shoulderY);
        return SPEC.finish(p);
    }

    private void shadowSide(
            double hipX, double hipY, double backShoulderX, double shoulderY, int legWidth) {
        // Hinteres Bein und hinterer Arm liegen im Schatten.
        leg(
                new Limb(hipX - 1.5, hipY, pose.backFootX(), pose.backFootY()),
                legWidth,
                Pal.shade(suit[0], SHADOW_SIDE_SHADE_FACTOR),
                Pal.STEEL_1,
                trim[0]);
        arm(
                new Limb(backShoulderX, shoulderY, pose.backHandX(), pose.backHandY()),
                suit[0],
                Pal.STEEL_1);
    }

    private void back(double hipX, double hipY) {
        // Atemflaschen auf dem Rücken.
        double tankX = hipX - 9 + pose.tilt() * 5;
        tanks(tankX, hipY - 13);

        if (diver == DiverClass.SPARK) antenna(tankX + 2, hipY - 14);
        if (diver == DiverClass.HARPOONER) scarf(hipX - 4 + pose.tilt() * 6, hipY - 11);
    }

    private void weaponHand(double frontShoulderX, double shoulderY) {
        // Waffe hinter der vorderen Hand, danach Arm und Handschuh.
        WeaponStamps.paint(
                p,
                weapon,
                pose.frontHandX(),
                pose.frontHandY(),
                Math.toRadians(pose.weaponAngle()));
        arm(
                new Limb(frontShoulderX, shoulderY, pose.frontHandX(), pose.frontHandY()),
                suit[1],
                Pal.STEEL_2);
        if (weapon == Weapon.TESLA) teslaGlove(pose.frontHandX(), pose.frontHandY());
        else glove(pose.frontHandX(), pose.frontHandY());
    }

    private void leg(Limb limb, int width, int color, int boot, int trimColor) {
        double hipX = limb.rootX(), hipY = limb.rootY(), footX = limb.endX(), footY = limb.endY();
        double ankleX = footX, ankleY = footY - 3;
        double[] knee = new Kinematics(LEG_SEGMENT_PX, KNEE_BEND).joint(hipX, hipY, ankleX, ankleY);
        p.thick(hipX, hipY, knee[0], knee[1], width, color);
        p.thick(knee[0], knee[1], ankleX, ankleY, width - 1, color);
        // Taucherstiefel mit schwerer Sohle und Messingkappe.
        int bx = (int) Math.round(footX - 3), by = (int) Math.round(footY - 4);
        p.rect(bx, by, 6, 3, boot);
        p.rect(bx, by + 3, 7, 1, Pal.STEEL_0);
        p.rect(bx + 5, by + 1, 2, 2, trimColor);
        p.px(bx + 1, by, Pal.shade(boot, BOOT_GLINT_SHADE_FACTOR));
    }

    private void arm(Limb limb, int color, int cuff) {
        double shoulderX = limb.rootX(),
                shoulderY = limb.rootY(),
                handX = limb.endX(),
                handY = limb.endY();
        double[] elbow =
                new Kinematics(ARM_SEGMENT_PX, ELBOW_BEND)
                        .joint(shoulderX, shoulderY, handX, handY);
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

    private void glove(double x, double y) {
        p.ellipse(x, y, 1.8, 1.8, Pal.STEEL_2);
        p.px((int) Math.floor(x) - 1, (int) Math.floor(y) - 1, Pal.STEEL_4);
    }

    private void teslaGlove(double x, double y) {
        p.ellipse(x, y, 2.6, 2.4, Pal.STEEL_3);
        p.rect((int) x - 2, (int) y - 3, 5, 1, Pal.RUST_5);
        p.light((int) x + 2, (int) y - 1, Pal.TEAL_6);
        p.light((int) x + 3, (int) y + 1, Pal.TEAL_5);
        p.light((int) x, (int) y - 4, Pal.TEAL_5);
    }

    private void tanks(double x, double y) {
        int tx = (int) Math.round(x), ty = (int) Math.round(y);
        int w = heavy ? 5 : 4;
        p.box(tx, ty + 1, w, 11, new int[] {Pal.STEEL_2, Pal.STEEL_4, Pal.STEEL_5});
        p.box(tx + 1, ty, w, 11, new int[] {Pal.STEEL_3, Pal.STEEL_5, Pal.STEEL_6});
        p.rect(tx + 1, ty - 1, 2, 1, trim[1]);
        p.px(tx + 2, ty - 2, Pal.RED_3);
        p.rect(tx, ty + 5, w + 1, 1, trim[0]);
    }

    private void torso(double hipX, double hipY, double tilt) {
        int w = heavy ? 13 : 11;
        int x = (int) Math.round(hipX - w / 2.0 + tilt * 3), y = (int) Math.round(hipY - 11);
        p.rect(x + 1, y, w - 2, 12, suit[1]);
        p.rect(x, y + 1, w, 10, suit[1]);
        p.rect(x + 1, y + 1, 2, 8, suit[SUIT_LIGHT]);
        p.rect(x + w - 2, y + 2, 1, 9, suit[0]);
        // Brustplatte mit Nieten.
        p.box(x + 3, y + 2, w - 5, 5, trim);
        p.px(x + 4, y + 3, trim[TRIM_GLOSS]);
        p.px(x + w - 4, y + 3, trim[0]);
        if (heavy) p.rect(x + 2, y + 7, w - 4, 1, trim[0]);
        // Gürtel mit Schnalle.
        p.rect(x, y + 10, w, 2, Pal.RUST_1);
        p.rect(x + w / 2, y + 10, 2, 2, trim[TRIM_LIGHT]);
    }

    private void antenna(double x, double y) {
        int ax = (int) Math.round(x), ay = (int) Math.round(y);
        p.line(ax, ay, ax - 2, ay - 11, Pal.STEEL_4);
        p.light(ax - 2, ay - 12, Pal.RED_4);
        p.px(ax - 1, ay - 6, Pal.STEEL_5);
        p.px(ax - 3, ay - 8, Pal.STEEL_5);
    }

    private void scarf(double x, double y) {
        double wave = pose.bob() * SCARF_WAVE_PER_BOB + pose.lean() * SCARF_WAVE_PER_LEAN;
        for (int i = 0; i < SCARF_SEGMENT_COUNT; i++) {
            double sx = x - i * 1.1 - Math.max(0, pose.lean()) * i * .25;
            double sy = y + i * .55 + Math.sin(i * SCARF_WAVE_PER_SEGMENT + wave) * .8;
            p.rect(
                    (int) Math.round(sx),
                    (int) Math.round(sy),
                    2,
                    2,
                    i % SCARF_STRIPE_PERIOD == 0 ? Pal.RED_3 : Pal.RED_2);
        }
    }

    private void accessory(double hipX, double hipY) {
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

    private Sprite down() {
        // Zusammengesunkene Figur am Boden für die Niederlage.
        p.rect(12, 38, 18, 5, suit[1]);
        p.rect(12, 38, 18, 1, suit[SUIT_LIGHT]);
        p.rect(28, 39, 7, 4, Pal.STEEL_2);
        p.rect(8, 37, 6, 6, Pal.STEEL_4);
        p.sphere(34, 37, 6, 5.5, trim);
        p.light(37, 36, Pal.mix(visor, Pal.INK, DOWN_VISOR_INK_SHARE));
        return SPEC.finish(p);
    }

    private record Limb(double rootX, double rootY, double endX, double endY) {}
}
