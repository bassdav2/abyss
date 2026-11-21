package ch.zhaw.abyss.ui.art;

import ch.zhaw.abyss.domain.RoomPlan;
import ch.zhaw.abyss.domain.RoomTheme;

/**
 * Farbstimmung eines Raums: Farbrampen für Wand, Rippen, Rohre und Boden samt Lampen-, Akzent- und
 * Grundlichtfarbe.
 *
 * <p>Muster: Information Expert (aus {@link RoomArt} gelöst), Mitspieler {@link RoomArt}.
 */
record RoomScheme(
        int[] wall,
        int[] rib,
        int[] pipe,
        int[] floor,
        int lamp,
        int accent,
        int grime,
        int ambient,
        double ambientLevel) {

    static RoomScheme forPlan(RoomPlan plan) {
        int sector = plan.theme().sector() >= 0 ? plan.theme().sector() : plan.sector();
        if (plan.theme() == RoomTheme.SHRINE)
            return new RoomScheme(
                    ramp(0xFF2A1E2E),
                    ramp(0xFF1C1420),
                    ramp(0xFF5A3A2A),
                    ramp(0xFF3C3238),
                    0xFFFFB35C,
                    Pal.VIOLET_4,
                    0xFF140C14,
                    0xFF6A4A8A,
                    .26);
        if (plan.theme() == RoomTheme.MARKET)
            return new RoomScheme(
                    ramp(0xFF2B2A28),
                    ramp(0xFF1D1C1B),
                    ramp(0xFF6B4A2A),
                    ramp(0xFF3E3A34),
                    0xFFFF9E4A,
                    Pal.RUST_6,
                    0xFF100E0C,
                    0xFF7A5A40,
                    .3);
        return switch (sector) {
            case 0 ->
                    new RoomScheme(
                            ramp(0xFF3A2E27),
                            ramp(0xFF261C17),
                            ramp(0xFF6B4A33),
                            ramp(0xFF453A33),
                            0xFFFFC27A,
                            Pal.RUST_5,
                            0xFF1A100A,
                            0xFF7C5A48,
                            .33);
            case 1 ->
                    new RoomScheme(
                            ramp(0xFF28342F),
                            ramp(0xFF1A2320),
                            ramp(0xFF4F6B3A),
                            ramp(0xFF34403A),
                            0xFFB8FF9A,
                            Pal.GREEN_4,
                            0xFF0C1410,
                            0xFF4E7A62,
                            .31);
            case 2 ->
                    new RoomScheme(
                            ramp(0xFF3C4250),
                            ramp(0xFF272B38),
                            ramp(0xFF5A6A80),
                            ramp(0xFF3E4452),
                            0xFFD4B8FF,
                            Pal.VIOLET_4,
                            0xFF10121C,
                            0xFF6A5A9A,
                            .31);
            default ->
                    new RoomScheme(
                            ramp(0xFF26344A),
                            ramp(0xFF182233),
                            ramp(0xFF4A5E7A),
                            ramp(0xFF2E3A50),
                            0xFF9AD8FF,
                            Pal.TEAL_5,
                            0xFF0A0E18,
                            0xFF4A6A9A,
                            .31);
        };
    }

    static int[] ramp(int base) {
        return new int[] {
            Pal.shade(base, .55),
            Pal.shade(base, .78),
            base,
            Pal.shade(base, 1.25),
            Pal.shade(base, 1.55)
        };
    }
}
