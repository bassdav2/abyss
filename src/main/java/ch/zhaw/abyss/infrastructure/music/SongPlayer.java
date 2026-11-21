package ch.zhaw.abyss.infrastructure.music;

/**
 * Spielt ein Stück in Endlosschleife: Sequenzer, Schichten nach Intensität, Sidechain-Pumpen, Echo,
 * Hall und Überblendung.
 *
 * <p>Schichten wechseln nur auf Taktgrenzen, damit Einsätze musikalisch klingen. Die Reihenfolge
 * der Spuren folgt den Stimmen der Partitur und bestimmt Rauschsaat und Summationsfolge. Nach dem
 * Aufbau teilt der Abspieler keinen Speicher mehr zu.
 *
 * <p>Nicht zuständig für das Anschlagen und Rendern der Stimmen einer Spur ({@link TrackVoices}).
 *
 * <p>Muster: Information Expert, Mitspieler {@link Track}, {@link TrackVoices}.
 */
final class SongPlayer {
    /** Sekunden je Minute, für Tempoangaben in Schlägen je Minute. */
    static final int SECONDS_PER_MINUTE = 60;

    /** Rauschsaat der ersten Spur; Wert nie ändern. */
    private static final int SONG_SEED = 0x5EED;

    /** Abstand der Rauschsaat zwischen zwei Spuren (Primzahl); Wert nie ändern. */
    private static final long TRACK_SEED_STEP = 977L;

    /** Abklingzeit des Pumpens in Schlägen. */
    private static final double DUCK_RELEASE_BEATS = .24;

    /** Ansprechzeit des Pumpens in Sekunden. */
    private static final double DUCK_ATTACK_SECONDS = .004;

    /** Hysterese der Schichten: eine klingende Spur bleibt bis so viel unter ihrer Schwelle an. */
    private static final double LAYER_HYSTERESIS = .05;

    /** Toleranz in Schlägen, damit eine Note genau auf dem Schleifenanfang nicht verloren geht. */
    private static final double BEAT_EPSILON = 1e-9;

    /** Einblenden einer Schicht in Schlägen. */
    private static final double FADE_IN_BEATS = .25;

    /** Ausblenden einer Schicht in Schlägen. */
    private static final double FADE_OUT_BEATS = 1.5;

    /** Gespieltes Stück; {@link Soundtrack} liest seine Kennung. */
    final Song song;

    /** Spuren in der Reihenfolge der Stimmen der Partitur. */
    private final Track[] tracks;

    private final PingPong delay;
    private final Reverb reverb;

    /** Mischbus einer Spur für einen Steuerblock, links und rechts. */
    private final double[] busL = new double[Dsp.CONTROL], busR = new double[Dsp.CONTROL];

    /** Trockensumme und Sendewege für Echo und Hall, je Kapazität des Abspielers lang. */
    private final double[] dryL, dryR, delayL, delayR, reverbL, reverbR;

    /**
     * Schlagposition in der Schleife, fortlaufende Schläge seit dem Start, geglättetes Pumpen und
     * sein Spitzenwert (0 bis 1).
     */
    private double position, clock, duck, duckHold;

    /** Falsch bis zum ersten Steuerblock; dann setzen die Schichten ohne Blende ein. */
    private boolean primed;

    /** Pegel der Überblendung, ihr Ziel (0 bis 1) und die Änderung je Abtastwert. */
    private double gain, gainTarget, gainStep;

    /** Tempofaktor, 1 ist das notierte Tempo; {@link Soundtrack} setzt ihn je Block. */
    double tempo = 1;

    /**
     * Baut den Abspieler mit einer Spur je Stimme; jede Spur bekommt ihre eigene Rauschsaat.
     *
     * @param song Stück
     * @param capacity grösste Zahl Abtastwerte je {@link #render(double[], double[], int, double)}
     */
    SongPlayer(Song song, int capacity) {
        this.song = song;
        tracks = new Track[song.parts.size()];
        for (int i = 0; i < tracks.length; i++) {
            var part = song.parts.get(i);
            tracks[i] = new Track(part, part.sorted(song.swing), SONG_SEED + TRACK_SEED_STEP * i);
        }
        delay = new PingPong(song.delayBeats * SECONDS_PER_MINUTE / song.bpm, song.delayFeedback);
        reverb = new Reverb(song.reverbSize, song.reverbSeconds, song.reverbBrightness);
        dryL = new double[capacity];
        dryR = new double[capacity];
        delayL = new double[capacity];
        delayR = new double[capacity];
        reverbL = new double[capacity];
        reverbR = new double[capacity];
    }

    /**
     * Blendet linear auf einen Pegel.
     *
     * @param value Zielpegel 0 bis 1
     * @param seconds Dauer in Sekunden; 0 oder weniger setzt den Pegel sofort
     */
    void fade(double value, double seconds) {
        gainTarget = value;
        gainStep = Math.abs(value - gain) / Math.max(1, seconds * Dsp.RATE);
        if (seconds <= 0) gain = value;
    }

    /**
     * Sagt, ob der Abspieler ausgeblendet ist.
     *
     * @return {@code true}, wenn Pegel und Ziel bei 0 liegen
     */
    boolean silent() {
        return gain <= 0 && gainTarget <= 0;
    }

    /**
     * Schlagposition innerhalb der Schleife (für Tests).
     *
     * @return Position in Schlägen ab Schleifenanfang
     */
    double position() {
        return position;
    }

    /**
     * Rendert n Abtastwerte (höchstens die Kapazität) additiv in die Ausgänge. Je Steuerblock:
     * Schichten an Taktgrenzen, Noten auslösen, fällige Töne loslassen, Pumpen, Spuren mischen;
     * danach Echo, Hall und Überblendung.
     *
     * @param outL linker Ausgang, wird aufaddiert
     * @param outR rechter Ausgang, wird aufaddiert
     * @param n Abtastwerte
     * @param intensity geglättete Intensität 0 bis 1, entscheidet über die Schichten
     */
    void render(double[] outL, double[] outR, int n, double intensity) {
        java.util.Arrays.fill(dryL, 0, n, 0);
        java.util.Arrays.fill(dryR, 0, n, 0);
        java.util.Arrays.fill(delayL, 0, n, 0);
        java.util.Arrays.fill(delayR, 0, n, 0);
        java.util.Arrays.fill(reverbL, 0, n, 0);
        java.util.Arrays.fill(reverbR, 0, n, 0);
        double beatsPerSample = song.bpm * tempo / SECONDS_PER_MINUTE * Dsp.DT;
        double duckRelease =
                Math.exp(
                        -Dsp.CONTROL
                                * Dsp.DT
                                / (DUCK_RELEASE_BEATS * SECONDS_PER_MINUTE / song.bpm));
        double duckAttack = Dsp.smoothing(DUCK_ATTACK_SECONDS, Dsp.CONTROL);
        for (int offset = 0; offset < n; offset += Dsp.CONTROL) {
            int m = Math.min(Dsp.CONTROL, n - offset);
            double beats = m * beatsPerSample;
            boolean barLine =
                    !primed
                            || Math.floor(position / Song.BAR)
                                    != Math.floor((position + beats) / Song.BAR)
                            || position + beats >= song.beats();
            if (barLine) layers(intensity);
            primed = true;
            sequence(beats);
            release();
            duck += (duckHold - duck) * duckAttack;
            duckHold *= duckRelease;
            for (var track : tracks) mix(track, offset, m, beats);
        }
        delay.process(delayL, delayR, dryL, dryR, n);
        reverb.process(reverbL, reverbR, dryL, dryR, n);
        double g = song.gain;
        for (int s = 0; s < n; s++) {
            if (gain < gainTarget) gain = Math.min(gainTarget, gain + gainStep);
            else if (gain > gainTarget) gain = Math.max(gainTarget, gain - gainStep);
            outL[s] += dryL[s] * gain * g;
            outR[s] += dryR[s] * gain * g;
        }
    }

    /**
     * Schaltet die Schichten nach der Intensität; eine klingende Spur bleibt bis {@link
     * #LAYER_HYSTERESIS} unter ihrer Schwelle an. Vor dem ersten Block setzen die Pegel sofort.
     *
     * @param intensity Intensität 0 bis 1
     */
    private void layers(double intensity) {
        for (var track : tracks) {
            boolean on =
                    track.target > 0
                            ? intensity >= track.part.layer - LAYER_HYSTERESIS
                            : intensity >= track.part.layer;
            track.target = on ? 1 : 0;
            if (!primed) track.level = track.applied = track.target;
        }
    }

    /**
     * Löst die Noten des Steuerblocks aus, am Schleifenende in zwei Teilen; {@code clock} wächst
     * erst nach dem Auslösen.
     *
     * @param beats Länge des Steuerblocks in Schlägen
     */
    private void sequence(double beats) {
        double end = position + beats;
        double loop = song.beats();
        trigger(position, Math.min(end, loop));
        if (end >= loop) {
            for (var track : tracks) track.cursor = 0;
            end -= loop;
            trigger(0, end);
        }
        position = end;
        clock += beats;
    }

    /**
     * Löst die Noten aller Spuren im Schlagbereich aus; stumme Spuren überspringen ihre Noten.
     *
     * @param from Anfang in Schlägen, einschliesslich
     * @param to Ende in Schlägen, ausschliesslich
     */
    private void trigger(double from, double to) {
        for (var track : tracks) {
            var notes = track.notes;
            while (track.cursor < notes.length && notes[track.cursor].beat() < to) {
                var note = notes[track.cursor++];
                if (note.beat() < from - BEAT_EPSILON) continue;
                if (track.target <= 0 && track.level <= 0) continue;
                play(track, note);
            }
        }
    }

    /**
     * Schlägt eine Note auf den Stimmen der Spur an.
     *
     * @param track Spur der Note
     * @param note Note
     */
    private void play(Track track, Note note) {
        track.voices.play(track, note, this);
    }

    /**
     * Fortlaufende Schläge seit dem Start, Stand am Anfang des laufenden Steuerblocks.
     *
     * @return Schläge
     */
    double clock() {
        return clock;
    }

    /**
     * Hebt den Spitzenwert des Pumpens an; ein schwächerer Anschlag senkt ihn nicht.
     *
     * @param amount Pumpstärke 0 bis 1
     */
    void pump(double amount) {
        duckHold = Math.max(duckHold, amount);
    }

    /** Lässt alle Töne los, deren Ende bis zum aktuellen Schlag erreicht ist. */
    private void release() {
        for (var track : tracks) track.voices.releaseDue(clock);
    }

    /**
     * Mischt eine Spur in die Summe: Schichtpegel nachführen, unhörbare Spur stilllegen, Stimmen in
     * den Bus rendern, Pegelrampe mit Pumpen, dann Panorama und Sendewege aufaddieren.
     *
     * @param track Spur
     * @param offset Lage des Steuerblocks in den Puffern
     * @param m Abtastwerte im Steuerblock
     * @param beats Länge des Steuerblocks in Schlägen
     */
    private void mix(Track track, int offset, int m, double beats) {
        double fadeIn = beats / FADE_IN_BEATS, fadeOut = beats / FADE_OUT_BEATS;
        if (track.level < track.target) track.level = Math.min(track.target, track.level + fadeIn);
        else if (track.level > track.target)
            track.level = Math.max(track.target, track.level - fadeOut);
        if (track.level <= 0 && track.applied <= 0) {
            if (track.voices.sounding()) track.voices.silence();
            return;
        }
        java.util.Arrays.fill(busL, 0, m, 0);
        java.util.Arrays.fill(busR, 0, m, 0);
        boolean any = track.voices.render(busL, busR, m);
        var part = track.part;
        double next = part.gain * track.level * (1 - part.duck * duck);
        double previous = track.applied;
        track.applied = next;
        if (!any) return;
        boolean mono = track.voices.mono();
        double step = (next - previous) / m;
        for (int s = 0; s < m; s++) {
            double g = previous + step * (s + 1);
            double l = busL[s] * g * track.panL;
            double r = (mono ? busL[s] : busR[s]) * g * track.panR;
            int i = offset + s;
            dryL[i] += l;
            dryR[i] += r;
            delayL[i] += l * part.delay;
            delayR[i] += r * part.delay;
            reverbL[i] += l * part.reverb;
            reverbR[i] += r * part.reverb;
        }
    }
}
