/**
 * Oberfläche: {@code GameWindow} ist die JavaFX-Hülle und verteilt die Arbeit an Bildschleife,
 * Sitzung, Bildschirmfluss und Tasten; die 16 Bildschirmklassen sind die Zustände der Navigation.
 *
 * <p>Erlaubte Abhängigkeiten: {@code application}, {@code domain}, die Unterpakete der Darstellung
 * und JavaFX; aus {@code infrastructure} importieren nur {@code AbyssApplication} und {@code
 * GameWindow}, weil sie die Adapter beim Start erzeugen.
 */
package ch.zhaw.abyss.ui;
