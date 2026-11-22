/**
 * Wurzel des Spiels ABYSS: {@code Launcher} startet die Anwendung, die Unterpakete bilden vier
 * Schichten.
 *
 * <p>Abhängigkeiten zeigen nach innen: {@code ui} → {@code application} → {@code domain}; {@code
 * infrastructure} setzt den Port der Anwendung um. Zwischen den Paketen gibt es keine Zyklen.
 *
 * <p>Ein Kommentar «Bitgenau:» markiert eine Stelle, an der Reihenfolge oder Rechenweg Verhalten
 * ist: die Folge der Zufallszüge und Ereignisse, die Form einer Schleife oder die Klammerung einer
 * Gleitkommarechnung. Der Satz hinter der Marke nennt, was dort festliegt.
 */
package ch.zhaw.abyss;
