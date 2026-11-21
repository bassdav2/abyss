package ch.zhaw.abyss.infrastructure.music;

import ch.zhaw.abyss.infrastructure.music.Notation.Chord;
import ch.zhaw.abyss.infrastructure.music.Notation.StepMapper;

/**
 * Übersetzt einen Schritt einer Bassfigur in den Basston zum aktuellen Akkord: {@code x} Grundton,
 * {@code o} Oktave, {@code 5} Quinte, {@code 3} Terz, {@code 7} Septime; Grossbuchstaben sind
 * Akzente.
 *
 * <p>Muster: Strategie (konkrete Strategie), Mitspieler {@link Notation}, {@link StepMapper}.
 *
 * <p>Zustandslos.
 */
final class BassFigure implements StepMapper {
    private final int base;

    BassFigure(int base) {
        this.base = base;
    }

    @Override
    public double[] pitches(String token, Chord chord) {
        int root = VoiceLeading.bassNote(chord, base);
        int[] iv = chord.intervals();
        int value =
                switch (token.toLowerCase()) {
                    case "x" -> root;
                    case "o" -> root + 12;
                    case "5" -> root + (iv.length > 2 ? iv[2] : 7);
                    case "3" -> root + (iv.length > 1 ? iv[1] : 4);
                    case "7" -> root + (iv.length > 3 ? iv[3] : 10);
                    default -> throw new IllegalArgumentException("Unbekannter Basston: " + token);
                };
        return new double[] {value};
    }
}
