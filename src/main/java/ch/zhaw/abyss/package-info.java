/**
 * Wurzel des Spiels ABYSS: {@code Launcher} startet die Anwendung, die Unterpakete bilden vier
 * Schichten.
 *
 * <p>Abhängigkeiten zeigen nach innen: {@code ui} → {@code application} → {@code domain}; {@code
 * infrastructure} setzt den Port der Anwendung um. Zwischen den Paketen gibt es keine Zyklen.
 */
package ch.zhaw.abyss;
