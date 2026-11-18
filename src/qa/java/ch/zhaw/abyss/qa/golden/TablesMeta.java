package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.domain.MetaBonus;
import ch.zhaw.abyss.domain.Weapon;

import java.util.EnumMap;
import java.util.StringJoiner;

/**
 * Fest vorgegebene dauerhafte Verstärkungen für die Tabellen-Sollwerte. Golden-Werte dürfen
 * Verstärkungen nie aus einer gekauften Laufbahn mit drei oder mehr Knoten derselben Wirkung
 * berechnen lassen (diese Summe hängt von der Reihenfolge einer Menge ab und kann zwischen zwei
 * Programmstarts im letzten Bit kippen). Diese Klasse baut sie deshalb aus einzeln gesetzten Werten
 * und ist die einzige Stelle der Tabellen-Ziele mit dem Positionskonstruktor.
 */
final class TablesMeta {
    /** Die Werte einer Verstärkung in der Reihenfolge, in der sie gelesen und gebaut werden. */
    enum Field {
        /** Faktor auf Werkzeugschaden. */
        DAMAGE("schaden", true, 1.25),
        /** Faktor auf das Angriffstempo. */
        ATTACK_SPEED("tempo", true, 1.15),
        /** Faktor auf den Wirkungsbereich. */
        AREA("flaeche", true, 1.3),
        /** Faktor auf gesammelte Überladung. */
        XP("erfahrung", true, 1.2),
        /** Faktor auf den Sammelradius. */
        PICKUP("sammelradius", true, 1.5),
        /** Zusätzliche kritische Trefferchance. */
        CRIT("krit", false, .1),
        /** Zusätzliche Karten bei Levelaufstiegen. */
        CHOICES("karten", false, 1),
        /** Zusätzliche maximale Integrität. */
        HEALTH("leben", false, 25),
        /** Faktor auf erlittenen Schaden. */
        ARMOR("panzer", true, .85),
        /** Faktor auf das Lauftempo. */
        MOVE("lauf", true, 1.1),
        /** Zusätzliche maximale Energie. */
        ENERGY("energie", false, 30),
        /** Faktor auf Abklingzeiten. */
        COOLDOWN("abkling", true, .9),
        /** Faktor auf Modul- und Explosionsschaden. */
        ABILITY("modulschaden", true, 1.2),
        /** Zusätzlicher kritischer Schaden. */
        CRIT_DAMAGE("kritschaden", false, .5),
        /** Zusätzliche Brandchance. */
        BURN("brand", false, .1),
        /** Zusätzliche Geschosse. */
        PROJECTILES("geschosse", false, 1),
        /** Zusätzliche Kreiselmesser. */
        ORBITALS("kreiselmesser", false, 2),
        /** Zusätzliche Reparatursets beim Start. */
        KITS("sets", false, 1),
        /** Levelaufstiege zu Beginn. */
        START_LEVEL("startstufe", false, 2),
        /** Werkstattstufe der Waffe zu Beginn. */
        START_WEAPON("startwaffenstufe", false, 3),
        /** Seltene Module zu Beginn. */
        START_RARE("startmodule", false, 2),
        /** Faktor auf die Grösse der Schwärme. */
        HORDES("schwarmfaktor", true, 1.5);

        private final String label;
        private final boolean factor;
        private final double sample;

        Field(String label, boolean factor, double sample) {
            this.label = label;
            this.factor = factor;
            this.sample = sample;
        }

        /**
         * @return feste deutsche Bezeichnung für Sollzeilen
         */
        String label() {
            return label;
        }

        /**
         * @return {@code true} für Faktoren (neutral 1, müssen grösser als 0 sein), {@code false}
         *     für Zuschläge (neutral 0, dürfen nicht negativ sein)
         */
        boolean factor() {
            return factor;
        }

        /**
         * @return Wert ohne Wirkung
         */
        double neutral() {
            return factor ? 1 : 0;
        }

        /**
         * @return Beispielwert mit Wirkung
         */
        double sample() {
            return sample;
        }
    }

    private final double[] values = new double[Field.values().length];
    private final EnumMap<Weapon, Integer> mastery = new EnumMap<>(Weapon.class);

    /** Erzeugt eine Vorgabe ohne Wirkung. */
    TablesMeta() {
        for (Field field : Field.values()) values[field.ordinal()] = field.neutral();
    }

    /**
     * @param field Wert
     * @param value neue Stärke
     * @return diese Vorgabe
     */
    TablesMeta with(Field field, double value) {
        values[field.ordinal()] = value;
        return this;
    }

    /**
     * @param weapon Waffe
     * @param level Meisterschaftsstufe
     * @return diese Vorgabe
     */
    TablesMeta mastery(Weapon weapon, int level) {
        mastery.put(weapon, level);
        return this;
    }

    private double value(Field field) {
        return values[field.ordinal()];
    }

    private int count(Field field) {
        return (int) values[field.ordinal()];
    }

    /**
     * @return Verstärkungen mit genau den gesetzten Werten
     * @throws IllegalArgumentException wenn die Produktion einen Wert zurückweist
     */
    MetaBonus build() {
        return new MetaBonus(
                value(Field.DAMAGE),
                value(Field.ATTACK_SPEED),
                value(Field.AREA),
                value(Field.XP),
                value(Field.PICKUP),
                value(Field.CRIT),
                count(Field.CHOICES),
                value(Field.HEALTH),
                value(Field.ARMOR),
                value(Field.MOVE),
                value(Field.ENERGY),
                value(Field.COOLDOWN),
                value(Field.ABILITY),
                value(Field.CRIT_DAMAGE),
                value(Field.BURN),
                count(Field.PROJECTILES),
                count(Field.ORBITALS),
                count(Field.KITS),
                count(Field.START_LEVEL),
                count(Field.START_WEAPON),
                count(Field.START_RARE),
                value(Field.HORDES),
                mastery);
    }

    /**
     * Liest einen Wert einer Verstärkung.
     *
     * @param meta Verstärkungen
     * @param field Wert
     * @return Stärke
     */
    static double read(MetaBonus meta, Field field) {
        return switch (field) {
            case DAMAGE -> meta.damage();
            case ATTACK_SPEED -> meta.attackSpeed();
            case AREA -> meta.area();
            case XP -> meta.xpGain();
            case PICKUP -> meta.pickup();
            case CRIT -> meta.crit();
            case CHOICES -> meta.choices();
            case HEALTH -> meta.health();
            case ARMOR -> meta.armor();
            case MOVE -> meta.move();
            case ENERGY -> meta.energy();
            case COOLDOWN -> meta.cooldown();
            case ABILITY -> meta.abilityDamage();
            case CRIT_DAMAGE -> meta.critDamage();
            case BURN -> meta.burn();
            case PROJECTILES -> meta.projectiles();
            case ORBITALS -> meta.orbitals();
            case KITS -> meta.kits();
            case START_LEVEL -> meta.startLevel();
            case START_WEAPON -> meta.startWeaponLevel();
            case START_RARE -> meta.startRare();
            case HORDES -> meta.hordes();
        };
    }

    /**
     * Klartext aller Werte einer Verstärkung, die eine Wirkung haben, dazu die Meisterschaften.
     *
     * @param meta Verstärkungen
     * @return etwa {@code schaden=1.25 karten=1.0 meister=WRENCH:5} oder «-» ohne Wirkung
     */
    static String text(MetaBonus meta) {
        var text = new StringJoiner(" ");
        for (Field field : Field.values()) {
            double value = read(meta, field);
            if (value != field.neutral()) text.add(field.label() + "=" + value);
        }
        var levels = new StringJoiner(",");
        for (Weapon weapon : Weapon.values())
            if (meta.mastery(weapon) > 0) levels.add(weapon.name() + ":" + meta.mastery(weapon));
        if (levels.length() > 0) text.add("meister=" + levels);
        return TablesText.orNothing(text.toString());
    }

    /**
     * Klartext aller Werte einer Verstärkung, auch der neutralen.
     *
     * @param meta Verstärkungen
     * @return alle Werte in fester Reihenfolge
     */
    static String fullText(MetaBonus meta) {
        var text = new StringJoiner(" ");
        for (Field field : Field.values()) text.add(field.label() + "=" + read(meta, field));
        var levels = new StringJoiner(",");
        for (Weapon weapon : Weapon.values()) levels.add(Integer.toString(meta.mastery(weapon)));
        return text.add("meister=" + levels).toString();
    }
}
