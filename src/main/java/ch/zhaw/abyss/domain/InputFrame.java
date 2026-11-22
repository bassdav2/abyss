package ch.zhaw.abyss.domain;

/**
 * Eingaben eines Simulationsschritts; unabhängig von JavaFX und Tastencodes. Gedrückt-Felder
 * ({@code jump}, {@code dash}, {@code ability}, {@code heal}) gelten nur für den ersten Schritt
 * nach dem Tastendruck, Gehalten-Felder solange die Taste unten ist. Unveränderlich; {@link
 * #builder()} baut Eingaben für Tests und Bots lesbar zusammen.
 *
 * @param left links gehalten
 * @param right rechts gehalten
 * @param down unten gehalten (mit Sprung: vom Steg fallen lassen)
 * @param jump Sprung gedrückt
 * @param jumpHeld Sprung gehalten (höherer Sprung)
 * @param dash Ausweichen gedrückt
 * @param attack Angriff gehalten
 * @param ability Fähigkeit gedrückt
 * @param aimDirection Blickrichtung der Maus: -1 links, 1 rechts, 0 ohne Vorgabe
 * @param heal Medkit gedrückt
 */
public record InputFrame(
        boolean left,
        boolean right,
        boolean down,
        boolean jump,
        boolean jumpHeld,
        boolean dash,
        boolean attack,
        boolean ability,
        int aimDirection,
        boolean heal) {
    /** Keine Eingabe: nichts gedrückt, nichts gehalten, Blickrichtung ohne Vorgabe. */
    public static final InputFrame NONE = builder().build();

    /** Blickrichtung nach links; kleinster erlaubter Wert. */
    private static final int AIM_LEFT = -1;

    /** Blickrichtung nach rechts; grösster erlaubter Wert. */
    private static final int AIM_RIGHT = 1;

    /**
     * Prüft die Blickrichtung.
     *
     * @throws IllegalArgumentException mit «Ungültige Blickrichtung» ausserhalb von -1 bis 1
     */
    public InputFrame {
        if (aimDirection < AIM_LEFT || aimDirection > AIM_RIGHT)
            throw new IllegalArgumentException("Ungültige Blickrichtung");
    }

    /**
     * Beginnt eine Eingabe ohne gedrückte oder gehaltene Taste.
     *
     * @return leerer Baukasten für lesbare Tests und Bots
     */
    public static Builder builder() {
        return new Builder();
    }

    /**
     * Baukasten für Eingaben: jede Methode setzt eine Taste und gibt den Baukasten zurück, {@link
     * #build()} liefert die unveränderliche Eingabe.
     *
     * <p>Muster: Erbauer, Mitspieler {@link InputFrame} als Produkt.
     */
    public static final class Builder {
        private boolean left, right, down, jump, jumpHeld, dash, attack, ability, heal;
        private int aim;

        private Builder() {}

        /**
         * Setzt Links als gehalten.
         *
         * @return Baukasten mit gehaltenem Links
         */
        public Builder left() {
            left = true;
            return this;
        }

        /**
         * Setzt Rechts als gehalten.
         *
         * @return Baukasten mit gehaltenem Rechts
         */
        public Builder right() {
            right = true;
            return this;
        }

        /**
         * Setzt Links und Rechts aus einem Vorzeichen und überschreibt beide.
         *
         * @param direction negativ links, positiv rechts, 0 keine Bewegung
         * @return Baukasten
         */
        public Builder move(int direction) {
            left = direction < 0;
            right = direction > 0;
            return this;
        }

        /**
         * Setzt Unten als gehalten.
         *
         * @return Baukasten mit gehaltenem Unten
         */
        public Builder down() {
            down = true;
            return this;
        }

        /**
         * Setzt den Sprung als gedrückt und gehalten.
         *
         * @return Baukasten mit gedrücktem und gehaltenem Sprung
         */
        public Builder jump() {
            jump = true;
            jumpHeld = true;
            return this;
        }

        /**
         * Setzt den Sprung als gehalten, ohne neuen Druck.
         *
         * @return Baukasten mit gehaltenem Sprung ohne neuen Druck
         */
        public Builder holdJump() {
            jumpHeld = true;
            return this;
        }

        /**
         * Setzt das Ausweichen als gedrückt.
         *
         * @return Baukasten mit gedrücktem Ausweichen
         */
        public Builder dash() {
            dash = true;
            return this;
        }

        /**
         * Setzt den Angriff als gehalten.
         *
         * @return Baukasten mit gehaltenem Angriff
         */
        public Builder attack() {
            attack = true;
            return this;
        }

        /**
         * Setzt die Fähigkeit als gedrückt.
         *
         * @return Baukasten mit gedrückter Fähigkeit
         */
        public Builder ability() {
            ability = true;
            return this;
        }

        /**
         * Setzt das Medkit als gedrückt.
         *
         * @return Baukasten mit gedrücktem Medkit
         */
        public Builder heal() {
            heal = true;
            return this;
        }

        /**
         * Setzt die Blickrichtung der Maus; geprüft wird sie erst in {@link #build()}.
         *
         * @param direction -1 links, 1 rechts, 0 ohne Vorgabe
         * @return Baukasten
         */
        public Builder aim(int direction) {
            aim = direction;
            return this;
        }

        /**
         * Baut die Eingabe aus den gesetzten Tasten.
         *
         * @return unveränderliche Eingabe
         * @throws IllegalArgumentException bei einer Blickrichtung ausserhalb von -1 bis 1
         */
        public InputFrame build() {
            return new InputFrame(
                    left, right, down, jump, jumpHeld, dash, attack, ability, aim, heal);
        }
    }
}
