package WizardTD;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;
import java.io.ByteArrayOutputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Generates and plays short synthesized sound effects for game events, so the game has audio
 * feedback without bundling any audio assets or adding a new dependency (just javax.sound).
 * Playback failures (e.g. no audio device available) are swallowed: sound is a nice-to-have,
 * never something that should crash or block gameplay.
 */
public class SoundManager {
    private static final float SAMPLE_RATE = 44100f;
    private static final AudioFormat FORMAT = new AudioFormat(SAMPLE_RATE, 16, 1, true, false);
    private static final Map<String, byte[]> SOUNDS = new HashMap<>();
    private static boolean enabled = true;

    static {
        SOUNDS.put("shoot", tone(880, 55, 0.22));
        SOUNDS.put("place", chord(new double[] { 523.25, 659.25, 783.99 }, 90, 0.28));
        SOUNDS.put("error", tone(180, 150, 0.28));
        SOUNDS.put("death", sweep(620, 120, 150, 0.28));
        SOUNDS.put("wave", chord(new double[] { 440.0, 554.37, 659.25 }, 180, 0.24));
        SOUNDS.put("victory", melody(new double[] { 523.25, 659.25, 783.99, 1046.50 }, 140, 0.28));
        SOUNDS.put("defeat", melody(new double[] { 392.00, 349.23, 293.66, 261.63 }, 220, 0.28));
    }

    private SoundManager() {
    }

    public static void setEnabled(boolean value) {
        enabled = value;
    }

    public static void play(String name) {
        if (!enabled) {
            return;
        }
        byte[] data = SOUNDS.get(name);
        if (data == null) {
            return;
        }
        try {
            Clip clip = AudioSystem.getClip();
            clip.open(FORMAT, data, 0, data.length);
            clip.addLineListener(event -> {
                if (event.getType() == LineEvent.Type.STOP) {
                    clip.close();
                }
            });
            clip.start();
        } catch (Exception noAudioDevice) {
            // Headless environment, no mixer available, etc: sound is cosmetic, so stay silent.
        }
    }

    private static byte[] tone(double freqHz, int durationMs, double volume) {
        int n = (int) (SAMPLE_RATE * durationMs / 1000.0);
        byte[] buf = new byte[n * 2];
        int fade = Math.max(1, Math.min(n / 8, (int) (SAMPLE_RATE * 0.005)));
        for (int i = 0; i < n; i++) {
            double t = i / SAMPLE_RATE;
            double sample = Math.sin(2 * Math.PI * freqHz * t) * volume * envelope(i, n, fade);
            writeSample(buf, i, sample);
        }
        return buf;
    }

    private static byte[] sweep(double startFreqHz, double endFreqHz, int durationMs, double volume) {
        int n = (int) (SAMPLE_RATE * durationMs / 1000.0);
        byte[] buf = new byte[n * 2];
        int fade = Math.max(1, Math.min(n / 8, (int) (SAMPLE_RATE * 0.005)));
        double phase = 0;
        for (int i = 0; i < n; i++) {
            double frac = (double) i / n;
            double freq = startFreqHz + (endFreqHz - startFreqHz) * frac;
            phase += 2 * Math.PI * freq / SAMPLE_RATE;
            double sample = Math.sin(phase) * volume * envelope(i, n, fade);
            writeSample(buf, i, sample);
        }
        return buf;
    }

    private static byte[] chord(double[] freqsHz, int durationMs, double volume) {
        int n = (int) (SAMPLE_RATE * durationMs / 1000.0);
        byte[] buf = new byte[n * 2];
        int fade = Math.max(1, Math.min(n / 8, (int) (SAMPLE_RATE * 0.005)));
        for (int i = 0; i < n; i++) {
            double t = i / SAMPLE_RATE;
            double sample = 0;
            for (double f : freqsHz) {
                sample += Math.sin(2 * Math.PI * f * t);
            }
            sample = sample / freqsHz.length * volume * envelope(i, n, fade);
            writeSample(buf, i, sample);
        }
        return buf;
    }

    private static byte[] melody(double[] noteFreqsHz, int noteDurationMs, double volume) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        for (double f : noteFreqsHz) {
            byte[] note = tone(f, noteDurationMs, volume);
            out.write(note, 0, note.length);
        }
        return out.toByteArray();
    }

    private static double envelope(int i, int n, int fade) {
        if (i < fade) {
            return (double) i / fade;
        }
        if (i > n - fade) {
            return (double) (n - i) / fade;
        }
        return 1.0;
    }

    private static void writeSample(byte[] buf, int index, double sample) {
        short s = (short) Math.round(sample * Short.MAX_VALUE);
        buf[2 * index] = (byte) (s & 0xff);
        buf[2 * index + 1] = (byte) ((s >> 8) & 0xff);
    }
}
