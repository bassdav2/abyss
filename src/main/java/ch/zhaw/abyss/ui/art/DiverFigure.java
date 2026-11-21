package ch.zhaw.abyss.ui.art;

import ch.zhaw.abyss.application.Cosmetics;
import ch.zhaw.abyss.domain.DiverClass;
import ch.zhaw.abyss.domain.Weapon;
import ch.zhaw.abyss.ui.art.DiverArt.Anim;
import ch.zhaw.abyss.ui.art.DiverLimbs.Limb;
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

    /** Helligkeit des hinteren Beins im Schatten, Faktor auf die dunkle Anzugstufe. */
    private static final double SHADOW_SIDE_SHADE_FACTOR = .9;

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

    /** Leinwand und Anker jedes Einzelbilds. */
    private static final SpriteSpec SPEC =
            new SpriteSpec(DiverArt.SIZE, DiverArt.SIZE, DiverArt.ANCHOR_X, DiverArt.ANCHOR_Y);

    /** Leinwand dieses Einzelbilds. */
    private final Painter p;

    /** Aussehen; liefert den Helmindex. */
    private final Cosmetics look;

    /** Waffe in der vorderen Hand. */
    private final Weapon weapon;

    /** Klasse; bestimmt Statur und Zubehör. */
    private final DiverClass diver;

    /** Pose dieses Einzelbilds. */
    private final Pose pose;

    /** Animation, zu der das Bild gehört. */
    private final Anim anim;

    /** Anzugrampe, vier Stufen von dunkel bis hell. */
    private final int[] suit;

    /** Rampe des Metalltons, vier Stufen von dunkel bis Glanz. */
    private final int[] trim;

    /** Visierfarbe (ARGB). */
    private final int visor;

    /** Schwere Statur des Kolosses: breitere Glieder, Flaschen und Rumpf. */
    private final boolean heavy;

    /** Maler der Gliedmassen auf derselben Leinwand. */
    private final DiverLimbs limbs;

    /**
     * Legt die Leinwand an und löst die Farben des Aussehens auf; Parameter wie {@link #paint(
     * Cosmetics, Weapon, DiverClass, Pose, Anim)}.
     */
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
        this.limbs = new DiverLimbs(p, heavy);
    }

    /**
     * Malt ein Einzelbild der Figur.
     *
     * @param look Aussehen
     * @param weapon Waffe in der Hand
     * @param diver Klasse, bestimmt Statur und Zubehör
     * @param pose Pose des Bilds
     * @param anim Animation; bei {@link Anim#DOWN} entsteht die zusammengesunkene Figur
     * @return fertiges Einzelbild mit Kontur und Anker in der Fussmitte
     */
    static Sprite paint(Cosmetics look, Weapon weapon, DiverClass diver, Pose pose, Anim anim) {
        return new DiverFigure(look, weapon, diver, pose, anim).paint();
    }

    /**
     * Malt die Teile in Übermalreihenfolge; die Niederlage verlässt die Methode vor allen anderen
     * Teilen und zeigt weder Waffe noch Zubehör.
     */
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

        limbs.leg(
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

    /** Malt hinteres Bein und hinteren Arm, die im Schatten liegen; Koordinaten in Pixeln. */
    private void shadowSide(
            double hipX, double hipY, double backShoulderX, double shoulderY, int legWidth) {
        limbs.leg(
                new Limb(hipX - 1.5, hipY, pose.backFootX(), pose.backFootY()),
                legWidth,
                Pal.shade(suit[0], SHADOW_SIDE_SHADE_FACTOR),
                Pal.STEEL_1,
                trim[0]);
        limbs.arm(
                new Limb(backShoulderX, shoulderY, pose.backHandX(), pose.backHandY()),
                suit[0],
                Pal.STEEL_1);
    }

    /** Malt die Atemflaschen auf dem Rücken, dann Antenne oder Schal der Klasse. */
    private void back(double hipX, double hipY) {
        double tankX = hipX - 9 + pose.tilt() * 5;
        tanks(tankX, hipY - 13);

        if (diver == DiverClass.SPARK) antenna(tankX + 2, hipY - 14);
        if (diver == DiverClass.HARPOONER) scarf(hipX - 4 + pose.tilt() * 6, hipY - 11);
    }

    /** Malt die Waffe hinter der vorderen Hand, danach Arm und Handschuh. */
    private void weaponHand(double frontShoulderX, double shoulderY) {
        WeaponStamps.paint(
                p,
                weapon,
                pose.frontHandX(),
                pose.frontHandY(),
                Math.toRadians(pose.weaponAngle()));
        limbs.arm(
                new Limb(frontShoulderX, shoulderY, pose.frontHandX(), pose.frontHandY()),
                suit[1],
                Pal.STEEL_2);
        if (weapon == Weapon.TESLA) limbs.teslaGlove(pose.frontHandX(), pose.frontHandY());
        else limbs.glove(pose.frontHandX(), pose.frontHandY());
    }

    /** Malt die zwei Atemflaschen ab ihrer linken oberen Ecke (gerundet). */
    private void tanks(double x, double y) {
        int tx = (int) Math.round(x), ty = (int) Math.round(y);
        int w = heavy ? 5 : 4;
        p.box(tx, ty + 1, w, 11, new int[] {Pal.STEEL_2, Pal.STEEL_4, Pal.STEEL_5});
        p.box(tx + 1, ty, w, 11, new int[] {Pal.STEEL_3, Pal.STEEL_5, Pal.STEEL_6});
        p.rect(tx + 1, ty - 1, 2, 1, trim[1]);
        p.px(tx + 2, ty - 2, Pal.RED_3);
        p.rect(tx, ty + 5, w + 1, 1, trim[0]);
    }

    /** Malt Rumpf, Brustplatte und Gürtel; {@code tilt} verschiebt den Rumpf als Faktor. */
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

    /** Malt die Funkantenne der Funkerin mit leuchtender Spitze ab ihrem Fuss. */
    private void antenna(double x, double y) {
        int ax = (int) Math.round(x), ay = (int) Math.round(y);
        p.line(ax, ay, ax - 2, ay - 11, Pal.STEEL_4);
        p.light(ax - 2, ay - 12, Pal.RED_4);
        p.px(ax - 1, ay - 6, Pal.STEEL_5);
        p.px(ax - 3, ay - 8, Pal.STEEL_5);
    }

    /** Malt den wehenden Schal des Harpuniers; die Welle folgt Wippen und Neigung der Pose. */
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

    /** Malt das Zubehör der Klasse vor dem Rumpf, bezogen auf die Hüfte. */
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

    /** Malt die zusammengesunkene Figur am Boden in festen Koordinaten und schliesst ab. */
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
}
