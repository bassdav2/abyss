package ch.zhaw.abyss.domain;

import java.util.HashSet;
import java.util.Set;

/**
 * Nahkampf der Figur: laufender Schlag mit Merkern und Trefferlisten, Stand der Kombination.
 *
 * <p>Oberfläche und Tests sehen nur die öffentlichen Abfragen. Die Felder sind paketintern: {@link
 * ComboAttack} beginnt und beendet den Schlag und führt die Kombination, {@link StrikeZone} und
 * {@link MeleeStrike} führen Merker und Trefferlisten. Bitgenau: Die beiden Trefferlisten sind je
 * Figur dieselben Exemplare und werden nie durchlaufen, nur befragt, ergänzt und geleert.
 *
 * <p>Zustandsteil von {@link Player} ohne eigene Regeln: hält die Werte und setzt sie beim
 * Raumeintritt zurück; den Schlag führt {@link ComboAttack}.
 */
public final class MeleeState {
    /**
     * Erster Schritt der Schlagkombination ({@value}); mit ihm beginnen der Raumeintritt, eine
     * abgelaufene Kombination ({@link ComboAttack}) und eine neu ausgerüstete Waffe ({@link
     * EquipWeapon}).
     */
    static final int FIRST_COMBO_STEP = 0;

    /** Laufender Schlag oder {@code null}. */
    Swing swing;

    /** Verstrichene Zeit im laufenden Schlag in Sekunden, ab 0. */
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

    /** Index des nächsten Kombinationsschlags, ab {@value #FIRST_COMBO_STEP}. */
    int comboStep;

    /** Sekunden, in denen der nächste Schlag die Kombination fortsetzt; bei 0 beginnt sie neu. */
    double comboTimer;

    /**
     * Bricht beim Raumeintritt den laufenden Schlag ab und beginnt die Kombination von vorn. Die
     * Merker und Trefferlisten des Schlags bleiben stehen; der nächste Schlag setzt sie selbst.
     */
    void enterRoom() {
        swing = null;
        comboStep = FIRST_COMBO_STEP;
        comboTimer = 0;
    }

    /** Liefert den laufenden Schlag oder {@code null}. */
    public Swing swing() {
        return swing;
    }

    /** Liefert die verstrichene Zeit im laufenden Schlag in Sekunden. */
    public double swingTime() {
        return swingTime;
    }

    /** Liefert den Index des nächsten Kombinationsschlags, ab 0. */
    public int comboStep() {
        return comboStep;
    }

    /** Sagt, ob ein Schlag läuft. */
    public boolean attacking() {
        return swing != null;
    }
}
