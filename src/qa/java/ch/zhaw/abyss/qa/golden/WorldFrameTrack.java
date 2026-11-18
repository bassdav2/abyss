package ch.zhaw.abyss.qa.golden;

import ch.zhaw.abyss.domain.GameRun;

import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;

/**
 * Sammelt die Bilder einer Einheit der Weltbild-Sollwerte (ein Raum des Tauchgangs oder eine Szene)
 * und liefert ihre Zeile. Je Bild gehen die Pixel beider Ebenen, der Zeitfaktor und die
 * Trefferpause der Darstellung ein. Die Zeile nennt neben dem Gesamt-Hash das erste Bild (Raumkunst
 * ohne Dynamik) und Teil-Hashes über je eine feste Zahl von Bildern, damit eine Abweichung auf den
 * Abschnitt genau eingegrenzt ist.
 *
 * <p>Zwei weitere Hashes trennen die Ursachen: {@code takt} enthält nur, was die Darstellung an die
 * Spielschleife zurückmeldet (Zeitfaktor, Trefferpause, Züge je Bild, Bildposition der Figur),
 * {@code zustand} nur den Tauchgang nach jedem Bild samt Ereignissen. Bleibt {@code zustand} gleich
 * und die Bilder weichen ab, rechnet die Simulation wie bisher und die Darstellung zeichnet anders.
 */
public final class WorldFrameTrack {
    /** Platzhalter für einen Wert, den es in dieser Einheit nicht gibt. */
    public static final String NOTHING = "-";

    /** Zeitfaktor eines Bildes ausserhalb der Spielschleife: keine Zeitlupe. */
    private static final double NO_SLOW_MOTION = 1;

    private final String key;
    private final String imageName;
    private final int partFrames;
    private final WorldFrameImages images;
    private final Hash64 all = new Hash64();
    private final Hash64 pace = new Hash64();
    private final Hash64 state = new Hash64();
    private final List<String> parts = new ArrayList<>();
    private Hash64 part = new Hash64();
    private int partFill;
    private long frames;
    private long moves;
    private String first = NOTHING;
    private boolean stateful;

    /**
     * @param key Anfang der Zeile, der die Einheit eindeutig benennt, etwa {@code szene titel}
     * @param imageName Dateiname der Bilder dieser Einheit ohne Endung
     * @param partFrames Zahl der Bilder je Teil-Hash
     * @param images Ablage für Soll- und Ist-Bilder
     */
    public WorldFrameTrack(String key, String imageName, int partFrames, WorldFrameImages images) {
        if (partFrames <= 0) throw new IllegalArgumentException("Ungültige Teillänge");
        this.key = key;
        this.imageName = imageName;
        this.partFrames = partFrames;
        this.images = images;
    }

    /**
     * Nimmt ein Bild der Spielschleife auf.
     *
     * @param stage Darstellung mit dem eben gezeichneten Bild
     * @param run Tauchgang nach den Zügen des Bildes
     * @param frame Rückmeldungen der Darstellung, Züge und Ereignisse dieses Bildes
     */
    public void frame(WorldFrameStage stage, GameRun run, Replay.Frame frame) {
        pace.add(stage.aimX(run));
        StateDigest.events(state, frame.events());
        StateDigest.state(state, run);
        stateful = true;
        picture(stage, frame.timeScale(), frame.hitStop(), frame.moves());
    }

    /**
     * Nimmt ein Bild ausserhalb der Spielschleife auf: Bordsystem über dem Tauchgang, Karte, Titel,
     * Auftakt oder Abspann. Dort fragt das Fenster weder Zeitfaktor noch Trefferpause ab und führt
     * keine Züge aus.
     *
     * @param stage Darstellung mit dem eben gezeichneten Bild
     */
    public void still(WorldFrameStage stage) {
        picture(stage, NO_SLOW_MOTION, 0, 0);
    }

    private void picture(WorldFrameStage stage, double timeScale, double hitStop, int frameMoves) {
        long picture = stage.pictureHash();
        if (frames == 0) first = Hash64.hex(picture);
        all.add(picture).add(timeScale).add(hitStop);
        pace.add(timeScale).add(hitStop).add(frameMoves);
        part.add(picture).add(timeScale).add(hitStop).add(frameMoves);
        frames++;
        moves += frameMoves;
        if (++partFill == partFrames) closePart(stage);
    }

    private void closePart(WorldFrameStage stage) {
        String hash = part.hex();
        images.part(key, imageName, parts.size(), hash, stage.picture());
        parts.add(hash);
        part = new Hash64();
        partFill = 0;
    }

    /**
     * Schliesst die Einheit ab.
     *
     * @param stage Darstellung mit dem letzten Bild der Einheit
     * @param context lesbarer Kontext hinter dem Namen der Einheit; leer, wenn es keinen gibt
     * @return Zeile der Einheit mit den Zügen aller aufgenommenen Bilder
     */
    public String line(WorldFrameStage stage, String context) {
        return line(stage, context, moves);
    }

    /**
     * Schliesst die Einheit ab und nennt eine eigene Zahl von Zügen, etwa die eines Raums, dessen
     * erste Züge noch in das letzte Bild des Vorraums fielen.
     *
     * @param stage Darstellung mit dem letzten Bild der Einheit
     * @param context lesbarer Kontext hinter dem Namen der Einheit; leer, wenn es keinen gibt
     * @param unitMoves Züge der Einheit
     * @return Zeile der Einheit
     */
    public String line(WorldFrameStage stage, String context, long unitMoves) {
        if (partFill > 0) closePart(stage);
        if (frames > 0) images.end(key, imageName, parts.size() - 1, stage.picture());
        var text = new StringJoiner(" ");
        text.add(key);
        if (!context.isEmpty()) text.add(context);
        text.add("bilder=" + frames).add("zuege=" + unitMoves);
        text.add("takt=" + (frames == 0 ? NOTHING : pace.hex()));
        text.add("zustand=" + (stateful ? state.hex() : NOTHING));
        text.add("erstes=" + first);
        text.add("alle=" + (frames == 0 ? NOTHING : all.hex()));
        text.add(
                WorldFrameImages.PARTS_FIELD
                        + (parts.isEmpty() ? NOTHING : String.join(",", parts)));
        return text.toString();
    }
}
