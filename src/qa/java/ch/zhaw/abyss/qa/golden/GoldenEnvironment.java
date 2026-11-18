package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.qa.CampaignPilot;

import java.util.Locale;

/**
 * Feste Umgebung für Golden-Master-Läufe. Zwei Dinge ausserhalb der Eingaben beeinflussen die
 * Sollwerte: die Sprache der JVM (Dezimaltrennzeichen und Grossschreibung in Texten der
 * Darstellung) und der Schalter des Testspielers für Levelaufstiege. Beides wird beim Öffnen
 * festgelegt und beim Schliessen auf den vorherigen Stand zurückgestellt, weil sich alle Tests eine
 * JVM teilen.
 *
 * <pre>{@code
 * try (var _ = GoldenEnvironment.open()) {
 *     // Sollwerte erzeugen
 * }
 * }</pre>
 */
public final class GoldenEnvironment implements AutoCloseable {
    /** Sprache aller Golden-Master-Läufe: Deutsch (Schweiz), wie auf dem Referenzrechner. */
    public static final Locale LOCALE = Locale.forLanguageTag("de-CH");

    /** Stellung des Testspielers in allen Referenzläufen: Levelaufstiege wählt er selbst. */
    public static final boolean PILOT_AUTO_LEVEL = true;

    private final Locale previousDefault;
    private final Locale previousDisplay;
    private final Locale previousFormat;
    private final boolean previousAutoLevel;
    private boolean closed;

    private GoldenEnvironment() {
        previousDefault = Locale.getDefault();
        previousDisplay = Locale.getDefault(Locale.Category.DISPLAY);
        previousFormat = Locale.getDefault(Locale.Category.FORMAT);
        previousAutoLevel = CampaignPilot.autoLevel;
        Locale.setDefault(LOCALE);
        CampaignPilot.autoLevel = PILOT_AUTO_LEVEL;
    }

    /**
     * Legt Sprache und Testspieler fest und merkt sich den vorherigen Stand.
     *
     * @return geöffnete Umgebung; {@link #close()} stellt den vorherigen Stand wieder her
     */
    public static GoldenEnvironment open() {
        return new GoldenEnvironment();
    }

    /** Stellt Sprache und Testspieler auf den Stand vor dem Öffnen zurück. Mehrfach erlaubt. */
    @Override
    public void close() {
        if (closed) return;
        closed = true;
        Locale.setDefault(previousDefault);
        Locale.setDefault(Locale.Category.DISPLAY, previousDisplay);
        Locale.setDefault(Locale.Category.FORMAT, previousFormat);
        CampaignPilot.autoLevel = previousAutoLevel;
    }
}
