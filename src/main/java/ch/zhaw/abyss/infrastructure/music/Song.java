package ch.zhaw.abyss.infrastructure.music;

import java.util.ArrayList;
import java.util.List;

/**
 * Ein Musikstück: Tempo, Länge, Harmonie, Stimmen und Raumklang. Die Hilfsmethoden erzeugen
 * Begleitungen aus der Harmonie, damit die Partituren kurz und lesbar bleiben.
 *
 * <p>Die Partituren schreiben Raumklang, Swing und Pegel direkt in die Felder; danach wird das
 * Stück nur noch gelesen. Die Begleitmethoden brauchen eine vorher gesetzte {@link
 * #harmony(String)}.
 */
final class Song {
    /** Schläge je Takt. */
    static final double BAR = 4;

    /** Vorgaben des Echos: Verzögerung in Schlägen und Rückkopplung. */
    private static final double DEFAULT_DELAY_BEATS = .75, DEFAULT_DELAY_FEEDBACK = .38;

    /** Vorgaben des Halls: Raumgrösse, Nachhallzeit in Sekunden, Helligkeit 0 dunkel bis 1 hell. */
    private static final double DEFAULT_REVERB_SIZE = 1.2,
            DEFAULT_REVERB_SECONDS = 3.2,
            DEFAULT_REVERB_BRIGHTNESS = .45;

    /** Erlaubte Abweichung zwischen Harmonie- und Stücklänge in Schlägen. */
    private static final double LENGTH_TOLERANCE_BEATS = 1e-6;

    /** Anschlagstärken der Akkordflächen und der Grundtöne. */
    private static final double PAD_VELOCITY = .8, ROOT_VELOCITY = .85;

    /** Vorgabe der Rasterauflösung: Schritte je Takt (Sechzehntel). */
    private static final int SIXTEENTH_RESOLUTION = 16;

    /** Tonhöhe der Anstiegsnoten (C4, beim Schlagzeug ohne Bedeutung). */
    private static final int SWELL_PITCH = 60;

    /** Anschlagstärke der Anstiegsnoten. */
    private static final double SWELL_VELOCITY = .9;

    /** Stückkennung und Titel; den Titel liest heute niemand. */
    final String id, title;

    /** Tempo in Schlägen je Minute. */
    final double bpm;

    /** Länge in Takten. */
    final int bars;

    /** Stimmen in Eintragsreihenfolge; sie bestimmt Rauschsaat und Mischreihenfolge. */
    final List<Part> parts = new ArrayList<>();

    /** Swing in Schlägen, Echoverzögerung in Schlägen und Echorückkopplung. */
    double swing, delayBeats = DEFAULT_DELAY_BEATS, delayFeedback = DEFAULT_DELAY_FEEDBACK;

    /** Raumgrösse, Nachhallzeit in Sekunden, Helligkeit 0 bis 1 und Gesamtpegel. */
    double reverbSize = DEFAULT_REVERB_SIZE,
            reverbSeconds = DEFAULT_REVERB_SECONDS,
            reverbBrightness = DEFAULT_REVERB_BRIGHTNESS,
            gain = 1;

    /** Akkordfolge über das ganze Stück. */
    private List<Notation.Span> harmony = List.of();

    /**
     * Baut ein leeres Stück.
     *
     * @param id Stückkennung
     * @param title Titel
     * @param bpm Tempo in Schlägen je Minute
     * @param bars Länge in Takten
     */
    Song(String id, String title, double bpm, int bars) {
        this.id = id;
        this.title = title;
        this.bpm = bpm;
        this.bars = bars;
    }

    /**
     * Rechnet die Länge in Schlägen.
     *
     * @return Takte mal {@link #BAR}
     */
    double beats() {
        return bars * BAR;
    }

    /**
     * Liefert die Akkordfolge.
     *
     * @return Akkordfolge, leer vor {@link #harmony(String)}
     */
    List<Notation.Span> harmony() {
        return harmony;
    }

    /**
     * Liest die Akkordfolge und prüft, dass sie das ganze Stück füllt.
     *
     * @param text Akkordsymbole in Notenschrift
     * @return dieses Stück
     * @throws IllegalArgumentException wenn die Harmonie nicht so lang wie das Stück ist
     */
    Song harmony(String text) {
        harmony = Notation.harmony(text, BAR);
        double length = harmony.getLast().beat() + harmony.getLast().length();
        if (Math.abs(length - beats()) > LENGTH_TOLERANCE_BEATS)
            throw new IllegalArgumentException(
                    id + ": Harmonie dauert " + length / BAR + " statt " + bars + " Takte");
        return this;
    }

    /**
     * Legt eine Synthesizerstimme am Ende an.
     *
     * @param name Name der Stimme
     * @param patch Klang
     * @return neue Stimme
     */
    Part synth(String name, Patch patch) {
        var part = new Part(name, patch, null, BAR);
        parts.add(part);
        return part;
    }

    /**
     * Legt eine Schlagzeugstimme am Ende an.
     *
     * @param name Name der Stimme
     * @param kind Schlagzeugart
     * @return neue Stimme
     */
    Part drum(String name, DrumVoice.Kind kind) {
        var part = new Part(name, null, kind, BAR);
        parts.add(part);
        return part;
    }

    /**
     * Akkordflächen um die Tonhöhe {@code center}.
     *
     * @param center MIDI-Tonhöhe der Lage
     * @return Noten über das ganze Stück
     */
    List<Note> pad(double center) {
        return Notation.pad(harmony, center, PAD_VELOCITY);
    }

    /**
     * Grundtöne ab {@code base}.
     *
     * @param base tiefste MIDI-Tonhöhe
     * @return Noten über das ganze Stück
     */
    List<Note> roots(int base) {
        return Notation.roots(harmony, base, ROOT_VELOCITY);
    }

    /** Bassfigur in Sechzehnteln; wie {@link #bass(int, String, int)}. */
    List<Note> bass(int base, String figure) {
        return bass(base, figure, SIXTEENTH_RESOLUTION);
    }

    /**
     * Bassfigur in frei gewähltem Raster, taktweise wiederholt.
     *
     * @param base tiefste MIDI-Tonhöhe
     * @param figure Figur in Notenschrift
     * @param res Rasterschritte je Takt
     * @return Noten über das ganze Stück
     */
    List<Note> bass(int base, String figure, int res) {
        return Notation.follow(
                harmony, figure, res, BAR, beats(), (t, c) -> Notation.bassStep(t, c, base));
    }

    /** Arpeggio in Sechzehnteln; wie {@link #arp(int, String, int)}. */
    List<Note> arp(int center, String figure) {
        return arp(center, figure, SIXTEENTH_RESOLUTION);
    }

    /**
     * Arpeggio über die Akkordtöne in frei gewähltem Raster.
     *
     * @param center MIDI-Tonhöhe der Lage
     * @param figure Figur in Notenschrift
     * @param res Rasterschritte je Takt
     * @return Noten über das ganze Stück
     */
    List<Note> arp(int center, String figure, int res) {
        return Notation.follow(
                harmony, figure, res, BAR, beats(), (t, c) -> Notation.arpStep(t, c, center));
    }

    /** Akkordschläge in Sechzehnteln; wie {@link #stabs(double, String, int)}. */
    List<Note> stabs(double center, String rhythm) {
        return stabs(center, rhythm, SIXTEENTH_RESOLUTION);
    }

    /**
     * Akkordschläge in frei gewähltem Raster; jeder Aufruf beginnt eine eigene Stimmführung.
     *
     * @param center MIDI-Tonhöhe der Lage
     * @param rhythm Rhythmus; {@code X} betont
     * @param res Rasterschritte je Takt
     * @return Noten über das ganze Stück
     */
    List<Note> stabs(double center, String rhythm, int res) {
        int[][] previous = {null};
        return Notation.follow(
                harmony,
                rhythm.replace("X", "s!").replace("x", "s"),
                res,
                BAR,
                beats(),
                (t, c) -> {
                    int[] voicing = Notation.voicing(c, center, previous[0]);
                    previous[0] = voicing;
                    double[] pitches = new double[voicing.length];
                    for (int i = 0; i < voicing.length; i++) pitches[i] = voicing[i];
                    return pitches;
                });
    }

    /** Melodie in Sechzehnteln; wie {@link #melody(int, String, int)}. */
    List<Note> melody(int fromBar, String text) {
        return melody(fromBar, text, SIXTEENTH_RESOLUTION);
    }

    /**
     * Melodie ab Takt {@code fromBar} in frei gewähltem Raster.
     *
     * @param fromBar erster Takt ab 1
     * @param text Melodie in Notenschrift
     * @param res Rasterschritte je Takt
     * @return Noten
     */
    List<Note> melody(int fromBar, String text, int res) {
        return Notation.melody(text, res, BAR).stream()
                .map(note -> note.shifted((fromBar - 1) * BAR))
                .toList();
    }

    /**
     * Wiederholt ein Muster von {@code bars} Takten bis zum Stückende.
     *
     * @param bars Länge des Musters in Takten
     * @param pattern Noten des Musters
     * @return Noten über das ganze Stück
     */
    List<Note> loop(int bars, List<Note> pattern) {
        return Notation.tile(pattern, bars * BAR, beats());
    }

    /**
     * Je eine taktlange Note in den angegebenen Takten, etwa für Rauschanstiege.
     *
     * @param bars Taktbereiche wie {@code "8,16"}
     * @return Noten
     */
    List<Note> swells(String bars) {
        var notes = new ArrayList<Note>();
        for (int bar = 1; bar <= this.bars; bar++)
            notes.add(new Note((bar - 1) * BAR, BAR, SWELL_PITCH, SWELL_VELOCITY));
        return Notation.only(notes, bars, BAR);
    }

    /** Schlagzeugmuster in Sechzehnteln; wie {@link #hits(String, int)}. */
    List<Note> hits(String text) {
        return hits(text, SIXTEENTH_RESOLUTION);
    }

    /**
     * Schlagzeugmuster in frei gewähltem Raster, bis zum Stückende wiederholt.
     *
     * @param text Muster in Notenschrift
     * @param res Rasterschritte je Takt
     * @return Noten über das ganze Stück
     */
    List<Note> hits(String text, int res) {
        var pattern = Notation.hits(text, res, BAR);
        double length = Notation.tokens(text, res).size() / (double) res * BAR;
        return Notation.tile(pattern, length, beats());
    }

    /**
     * Schlagzeugmuster in Sechzehnteln, nur in bestimmten Takten.
     *
     * @param bars Taktbereiche wie {@code "9-16"}
     * @param text Muster in Notenschrift
     * @return Noten
     */
    List<Note> hits(String bars, String text) {
        return Notation.only(hits(text), bars, BAR);
    }
}
