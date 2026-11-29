package audio;

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;

/**
 * All game audio, built with standard Java SE {@code javax.sound.sampled}.
 *
 * <p>Behaviour:</p>
 * <ol>
 *   <li>If {@code assets/music/background.wav} exists (on disk or on the
 *       classpath), it is loaded and looped - that is YOUR song.</li>
 *   <li>Otherwise an original, copyright-safe 8-bit style loop is synthesised
 *       in memory, so the arcade always has music out of the box.</li>
 * </ol>
 * <p>Short generated blips give PERFECT / GOOD / MISS feedback. If the machine
 * has no audio line, every method degrades silently and gameplay continues.</p>
 */
public final class SoundManager {
    private static final File MUSIC_FILE = new File("assets/music/background.wav");
    private static final String MUSIC_RESOURCE = "/assets/music/background.wav";
    private static final float NORMAL_VOLUME_DB = -9f;
    private static final float MUTED_VOLUME_DB = -80f;
    private static final int SAMPLE_RATE = 22050;

    // A cheerful C-major arcade arpeggio (C5 E5 G5 C6 ...).
    private static final double[] MELODY = {
            523.25, 659.25, 783.99, 1046.50,
            987.77, 783.99, 659.25, 783.99,
            880.00, 1046.50, 1318.51, 1046.50,
            987.77, 783.99, 698.46, 659.25
    };
    private static final double[] BASS = {
            130.81, 130.81, 110.00, 110.00,
            87.31, 87.31, 98.00, 98.00
    };

    private Clip musicClip;
    private Clip sfxClip;
    private boolean muted;
    private boolean customTrack;
    private float volumeDb = NORMAL_VOLUME_DB;

    /** Starts (or resumes) the looping background track. */
    public synchronized void startMusic() {
        if (musicClip == null) {
            musicClip = loadMusicClip();
        }
        if (musicClip == null) {
            return;
        }
        applyVolume(musicClip);
        if (!musicClip.isRunning()) {
            musicClip.setFramePosition(0);
            musicClip.loop(Clip.LOOP_CONTINUOUSLY);
        }
    }

    /** Stops the background track; {@link #startMusic()} resumes it. */
    public synchronized void stopMusic() {
        if (musicClip != null && musicClip.isRunning()) {
            musicClip.stop();
        }
    }

    /** Flips mute and returns the new muted state (handy for button labels). */
    public synchronized boolean toggleMute() {
        muted = !muted;
        applyVolume(musicClip);
        return muted;
    }

    public synchronized boolean isMuted() {
        return muted;
    }

    /** True when a user-supplied WAV is playing instead of the generated loop. */
    public synchronized boolean isUsingCustomTrack() {
        return customTrack;
    }

    /** Sets the playback volume in decibels; -80 is effectively silent. */
    public synchronized void setVolume(float decibels) {
        volumeDb = Math.max(-80f, Math.min(6f, decibels));
        applyVolume(musicClip);
    }

    /** Plays a short synthesized feedback sound for a hit or a miss. */
    public synchronized void playJudgment(String judgment) {
        if (muted) {
            return;
        }
        double frequency;
        double seconds;
        double amplitude;
        if ("PERFECT".equals(judgment)) {
            frequency = 1046.50;
            seconds = 0.14;
            amplitude = 0.30;
        } else if ("GOOD".equals(judgment)) {
            frequency = 783.99;
            seconds = 0.11;
            amplitude = 0.24;
        } else if ("MISS".equals(judgment)) {
            frequency = 174.61;
            seconds = 0.16;
            amplitude = 0.20;
        } else {
            return;
        }
        try {
            byte[] pcm = generateTone(frequency, seconds, amplitude);
            AudioFormat format = new AudioFormat(AudioFormat.Encoding.PCM_SIGNED,
                    SAMPLE_RATE, 16, 1, 2, SAMPLE_RATE, true);
            AudioInputStream tone = new AudioInputStream(
                    new ByteArrayInputStream(pcm), format, pcm.length / 2);
            // Reuse one line so a long run never exhausts the audio device.
            if (sfxClip == null) {
                sfxClip = AudioSystem.getClip();
            } else {
                if (sfxClip.isRunning()) {
                    sfxClip.stop();
                }
                sfxClip.close();
            }
            sfxClip.open(tone);
            applyVolume(sfxClip);
            sfxClip.start();
        } catch (LineUnavailableException | IOException e) {
            // No audio line: skip the blip, keep playing.
        }
    }

    /** Releases the audio line when the application closes. */
    public synchronized void dispose() {
        if (musicClip != null) {
            musicClip.stop();
            musicClip.close();
            musicClip = null;
        }
        if (sfxClip != null) {
            if (sfxClip.isRunning()) {
                sfxClip.stop();
            }
            sfxClip.close();
            sfxClip = null;
        }
    }

    // ------------------------------------------------------------------
    // Loading / synthesis helpers.
    // ------------------------------------------------------------------

    private Clip loadMusicClip() {
        AudioInputStream stream = null;
        try {
            InputStream resource = SoundManager.class.getResourceAsStream(MUSIC_RESOURCE);
            if (resource != null) {
                stream = AudioSystem.getAudioInputStream(new BufferedInputStream(resource));
            } else if (MUSIC_FILE.isFile()) {
                stream = AudioSystem.getAudioInputStream(MUSIC_FILE);
            }
            if (stream != null) {
                Clip clip = AudioSystem.getClip();
                clip.open(stream);
                customTrack = true;
                return clip;
            }
        } catch (IOException | UnsupportedAudioFileException | LineUnavailableException e) {
            customTrack = false;
        } finally {
            if (stream != null) {
                try {
                    stream.close();
                } catch (IOException ignored) {
                    // Nothing useful to do here.
                }
            }
        }
        // No usable song file: fall back to the built-in arcade loop.
        return createClip(generateMusicLoop());
    }

    private Clip createClip(byte[] pcm) {
        try {
            AudioFormat format = new AudioFormat(AudioFormat.Encoding.PCM_SIGNED,
                    SAMPLE_RATE, 16, 1, 2, SAMPLE_RATE, true);
            AudioInputStream stream = new AudioInputStream(
                    new ByteArrayInputStream(pcm), format, pcm.length / 2);
            Clip clip = AudioSystem.getClip();
            clip.open(stream);
            return clip;
        } catch (LineUnavailableException | IOException e) {
            return null; // Silent mode: no audio device available.
        }
    }

    private void applyVolume(Clip clip) {
        if (clip == null || !clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            return;
        }
        FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
        float desired = muted ? MUTED_VOLUME_DB : volumeDb;
        float safe = Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), desired));
        gain.setValue(safe);
    }

    private static byte[] generateMusicLoop() {
        double noteSeconds = 0.22;
        int framesPerNote = (int) (SAMPLE_RATE * noteSeconds);
        int totalFrames = framesPerNote * MELODY.length;
        byte[] pcm = new byte[totalFrames * 2];

        for (int i = 0; i < totalFrames; i++) {
            double time = i / (double) SAMPLE_RATE;
            int note = i / framesPerNote;
            double progress = (i % framesPerNote) / (double) framesPerNote;
            double envelope = Math.min(1.0, progress * 24) * Math.max(0.0, 1.0 - progress * 2.6);
            double lead = Math.signum(Math.sin(2 * Math.PI * MELODY[note] * time)) * 0.16 * envelope;
            double bass = Math.sin(2 * Math.PI * BASS[note / 2] * time) * 0.10;
            writeSample(pcm, i, lead + bass);
        }
        return pcm;
    }

    private static byte[] generateTone(double frequency, double seconds, double amplitude) {
        int frames = (int) (SAMPLE_RATE * seconds);
        byte[] pcm = new byte[frames * 2];
        for (int i = 0; i < frames; i++) {
            double progress = i / (double) frames;
            double envelope = Math.min(1.0, progress * 30) * (1.0 - progress);
            double value = Math.signum(Math.sin(2 * Math.PI * frequency * i / SAMPLE_RATE))
                    * amplitude * envelope;
            writeSample(pcm, i, value);
        }
        return pcm;
    }

    private static void writeSample(byte[] pcm, int frame, double value) {
        short sample = (short) (Math.max(-1.0, Math.min(1.0, value)) * 32767);
        pcm[frame * 2] = (byte) (sample & 0xFF);          // little-endian
        pcm[frame * 2 + 1] = (byte) ((sample >> 8) & 0xFF);
    }
}
