package model;

import java.io.Serializable;

/**
 * One leaderboard row. Serializable so {@code BinaryScoreManager} can write it
 * straight to disk, and {@link Comparable} so scores naturally sort from the
 * highest score down to the lowest.
 */
public class ScoreEntry implements Serializable, Comparable<ScoreEntry> {
    private static final long serialVersionUID = 1L;

    private final String initials;
    private final int score;
    private final int stage;
    private final String slipper;

    public ScoreEntry(String initials, int score, int stage, String slipper) {
        this.initials = initials;
        this.score = score;
        this.stage = stage;
        this.slipper = slipper;
    }

    public String getInitials() {
        return initials;
    }

    public int getScore() {
        return score;
    }

    public int getStage() {
        return stage;
    }

    public String getSlipper() {
        return slipper;
    }

    @Override
    public int compareTo(ScoreEntry other) {
        int byScore = Integer.compare(other.score, this.score);
        if (byScore != 0) {
            return byScore;
        }
        // Deterministic ordering for equal scores.
        return this.initials.compareTo(other.initials);
    }

    @Override
    public String toString() {
        return initials + " - " + score + " (Stage " + stage + ")";
    }
}
