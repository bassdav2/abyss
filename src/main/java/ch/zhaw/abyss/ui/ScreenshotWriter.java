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
    private final SimulationClock clock;

    ScreenshotWriter(SimulationClock clock) {
        this.clock = clock;
    }

    static Path desktopFile() {
        return Path.of(
                System.getProperty("user.home"),
                "Desktop",
                "Abyss-" + System.currentTimeMillis() + ".png");
    }

    void write(BufferedImage buffered, Path file) throws IOException {
        if (file.toAbsolutePath().getParent() != null)
            Files.createDirectories(file.toAbsolutePath().getParent());
        ImageIO.write(buffered, "png", file.toFile());
        System.out.println(
                "ABYSS_CAPTURE " + file + " frames=" + clock.frames() + " dt=" + clock.lastDt());
    }
}
