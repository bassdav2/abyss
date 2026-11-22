package ch.zhaw.abyss.domain;

import java.util.HashSet;
import java.util.Set;

/**
 * Nahkampf der Figur: laufender Schlag mit Merkern und Trefferlisten, Stand der Kombination.
 *
 * <p>Muster: Information Expert (Nahkampf der Figur), Mitspieler {@link Player}, {@link
 * ComboAttack}.
 */
final class MeleeState {
    /** Laufender Schlag oder {@code null}. */
    Swing swing;

    /** Verstrichene Zeit im laufenden Schlag in Sekunden. */
    double swingTime;

    /** Index des laufenden Schlags in der Kombination; -1 steht für den Luftangriff. */
    int swingIndex;

    /** {@code true}, sobald der laufende Schlag Fernschuss oder Bodenwellen ausgelöst hat. */
    boolean swingFired;

    /** {@code true}, sobald die Klingenwelle des laufenden Schlags ausgelöst ist. */
    boolean waveFired;

    /** {@code true}, sobald der laufende Schlag einen Kettenblitz ausgelöst hat. */
    boolean chainedThisSwing;

    /** Kennungen der Gegner, die der laufende Schlag schon getroffen hat. */
    final Set<Long> swingHits = new HashSet<>();

    /** Kisten, die der laufende Schlag schon getroffen hat. */
    final Set<SupplyCrate> swingCrates = new HashSet<>();
}
