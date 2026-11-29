package persistence;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import model.ScoreEntry;

/**
 * Binary persistence for the arcade leaderboard.
 *
 * <p>Stores the top 10 {@link ScoreEntry} objects in {@code data/highscores.dat}
 * using Java object serialization. Missing, empty or corrupted files are
 * handled gracefully, so the very first launch (or a damaged save) simply
 * yields an empty leaderboard instead of crashing the game.</p>
 */
public class BinaryScoreManager {
    private static final File DATA_DIR = new File("data");
    private static final File SCORE_FILE = new File(DATA_DIR, "highscores.dat");
    private static final int MAX_SCORES = 10;

    /**
     * Loads every valid score from disk, sorted best-first and trimmed to ten.
     *
     * @return a mutable list of scores (never {@code null})
     */
    @SuppressWarnings("unchecked")
    public List<ScoreEntry> loadScores() {
        List<ScoreEntry> scores = new ArrayList<>();
        if (!SCORE_FILE.isFile()) {
            return scores;
        }
        try (ObjectInputStream in = new ObjectInputStream(
                new BufferedInputStream(new FileInputStream(SCORE_FILE)))) {
            Object object = in.readObject();
            if (object instanceof List<?>) {
                for (Object item : (List<?>) object) {
                    if (item instanceof ScoreEntry) {
                        scores.add((ScoreEntry) item);
                    }
                }
            }
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            // Corrupted or unreadable save: start clean rather than fail.
            scores.clear();
        }
        sortAndTrim(scores);
        return scores;
    }

    /** Persists the given scores, keeping only the ten best. */
    public void saveScores(List<ScoreEntry> scores) {
        List<ScoreEntry> copy = new ArrayList<>();
        if (scores != null) {
            copy.addAll(scores);
        }
        sortAndTrim(copy);
        try {
            if (!DATA_DIR.exists() && !DATA_DIR.mkdirs()) {
                return;
            }
            try (ObjectOutputStream out = new ObjectOutputStream(
                    new BufferedOutputStream(new FileOutputStream(SCORE_FILE)))) {
                out.writeObject(copy);
            }
        } catch (IOException e) {
            // Saving is best-effort; gameplay must continue if disk access fails.
        }
    }

    /** Adds one score and rewrites the binary leaderboard. */
    public void addScore(ScoreEntry entry) {
        if (entry == null) {
            return;
        }
        List<ScoreEntry> scores = loadScores();
        scores.add(entry);
        saveScores(scores);
    }

    /** Convenience accessor used by the high score screen. */
    public List<ScoreEntry> getTopScores() {
        return loadScores();
    }

    /** Sorts descending and keeps at most {@link #MAX_SCORES} entries. */
    private void sortAndTrim(List<ScoreEntry> scores) {
        Collections.sort(scores);
        while (scores.size() > MAX_SCORES) {
            scores.remove(scores.size() - 1);
        }
    }
}
