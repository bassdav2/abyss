package ch.zhaw.abyss.ui;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.imageio.ImageIO;

/**
 * Legt Bildschirmfotos als PNG ab und meldet sie im Startprotokoll.
 *
 * <p>Muster: Pure Fabrication (aus {@link GameWindow} gelöst).
 */
final class ScreenshotWriter {
    /** Takt des Fensters, dessen Bildzahl und letzte Bildzeit die Meldung nennt. */
    private final SimulationClock clock;

    /**
     * Legt die Ablage für ein Fenster an.
     *
     * @param clock Takt des Fensters für die Meldung im Startprotokoll
     */
    ScreenshotWriter(SimulationClock clock) {
        this.clock = clock;
    }

    /**
     * Liefert eine neue Datei auf dem Schreibtisch, benannt nach der aktuellen Uhrzeit.
     *
     * @return Pfad {@code ~/Desktop/Abyss-<Millisekunden seit 1970>.png}
     */
    static Path desktopFile() {
        return Path.of(
                System.getProperty("user.home"),
                "Desktop",
                "Abyss-" + System.currentTimeMillis() + ".png");
    }

    /**
     * Schreibt das Bild als PNG, legt fehlende Ordner an und meldet Datei, Bildzahl und letzte
     * Bildzeit als Zeile {@code ABYSS_CAPTURE} auf der Standardausgabe.
     *
     * @param buffered Bildschirmabzug des Fensters
     * @param file Zieldatei; eine bestehende Datei wird überschrieben
     * @throws IOException wenn Ordner oder Datei nicht geschrieben werden können
     */
    void write(BufferedImage buffered, Path file) throws IOException {
        if (file.toAbsolutePath().getParent() != null)
            Files.createDirectories(file.toAbsolutePath().getParent());
        ImageIO.write(buffered, "png", file.toFile());
        System.out.println(
                "ABYSS_CAPTURE " + file + " frames=" + clock.frames() + " dt=" + clock.lastDt());
    }
}
