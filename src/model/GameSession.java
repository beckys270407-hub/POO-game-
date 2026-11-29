package model;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

/**
 * The heart of the game model: pure game state and rules, with no Swing code.
 *
 * <p>The session owns the score, combo, stage, Grace Meter, the live notes and
 * the dancer pose. All scoring decisions are made here by calling the polymorphic
 * hooks on the selected {@link EnchantedSlipper}, which keeps the controller
 * thin and the rules easy to test.</p>
 */
public class GameSession {
    /** Judge result for a successfully struck note. */
    public enum Judgment {
        PERFECT, GOOD, MISS
    }

    /** The geometric dancer's current pose. */
    public enum DancerPose {
        IDLE, LEAP, SPIN, CURTSY
    }

    public static final int GRACE_MAX = 100;
    public static final int GRACE_DRAIN = 20;

    private int score;
    private int combo;
    private int maxCombo;
    private int stage;
    private int grace;
    private final List<DanceNote> activeNotes = new ArrayList<>();
    private DancerPose dancerPose = DancerPose.IDLE;
    private EnchantedSlipper slipper;
    private Judgment lastFeedback;
    private int feedbackFrames;
    private int poseFrames;
    private int forgivenessRemaining;
    private int misses;
    private int perfects;
    private int goods;

    public GameSession() {
        slipper = new RubySlipper();
        reset(slipper);
    }

    /** Clears all state for a brand new run with the chosen slippers. */
    public final void reset(EnchantedSlipper chosen) {
        slipper = chosen;
        score = 0;
        combo = 0;
        maxCombo = 0;
        stage = 1;
        grace = GRACE_MAX;
        activeNotes.clear();
        dancerPose = DancerPose.IDLE;
        lastFeedback = null;
        feedbackFrames = 0;
        poseFrames = 0;
        misses = 0;
        perfects = 0;
        goods = 0;
        forgivenessRemaining = slipper.getForgivenessCount();
    }

    /** Prepares the model for a new stage (score and combo carry over). */
    public void startStage(int stageNumber) {
        stage = stageNumber;
        activeNotes.clear();
        forgivenessRemaining = slipper.getForgivenessCount();
        grace = Math.min(GRACE_MAX, grace + 10);
        lastFeedback = null;
        feedbackFrames = 0;
    }

    public void spawnNote(Direction direction, double y, double speed) {
        activeNotes.add(new DanceNote(direction, y, speed));
    }

    public List<DanceNote> getActiveNotes() {
        return activeNotes;
    }

    /**
     * Moves every note and discards those that scroll past the miss line.
     * Un-hit expired notes are resolved as misses (subject to forgiveness).
     */
    public void advanceNotes(double targetY, double missWindow) {
        List<DanceNote> expired = new ArrayList<>();
        for (DanceNote note : activeNotes) {
            note.move();
            if (note.getY() > targetY + missWindow) {
                expired.add(note);
            }
        }
        for (DanceNote note : expired) {
            activeNotes.remove(note);
            if (!note.isHit()) {
                applyMiss();
            }
        }
    }

    /**
     * Finds the closest un-hit note of a direction that is inside the GOOD
     * window around the target ring.
     */
    public DanceNote findClosestNote(Direction direction, double targetY, double goodWindow) {
        DanceNote best = null;
        double bestDistance = Double.MAX_VALUE;
        for (DanceNote note : activeNotes) {
            if (note.isHit() || note.getDirection() != direction) {
                continue;
            }
            double distance = Math.abs(note.getY() - targetY);
            if (distance <= goodWindow && distance < bestDistance) {
                best = note;
                bestDistance = distance;
            }
        }
        return best;
    }

    /** Classifies a note as PERFECT or GOOD using the slipper-modified window. */
    public Judgment judge(DanceNote note, double targetY, double perfectWindow) {
        return Math.abs(note.getY() - targetY) <= perfectWindow
                ? Judgment.PERFECT : Judgment.GOOD;
    }

    /** Applies a successful hit: note, score, combo, grace, pose and feedback. */
    public void applyHit(DanceNote note, Judgment judgment) {
        note.setHit(true);
        if (judgment == Judgment.MISS) {
            return;
        }
        combo++;
        maxCombo = Math.max(maxCombo, combo);
        int base = judgment == Judgment.PERFECT ? 100 : 50;
        score += base * slipper.getComboMultiplier(combo);
        grace = Math.min(GRACE_MAX,
                grace + (judgment == Judgment.PERFECT ? 2 : 1));
        if (judgment == Judgment.PERFECT) {
            perfects++;
        } else {
            goods++;
        }
        lastFeedback = judgment;
        feedbackFrames = 35;
        switch (note.getDirection()) {
            case UP:
                dancerPose = DancerPose.LEAP;
                break;
            case DOWN:
                dancerPose = DancerPose.CURTSY;
                break;
            default:
                dancerPose = DancerPose.SPIN;
                break;
        }
        poseFrames = 22;
    }

    /** Applies a missed note, honouring the slipper's forgiveness hook. */
    private void applyMiss() {
        misses++;
        lastFeedback = Judgment.MISS;
        feedbackFrames = 35;
        if (forgivenessRemaining > 0) {
            forgivenessRemaining--;
            return;
        }
        combo = 0;
        grace = Math.max(0, grace - GRACE_DRAIN);
    }

    /** Decrements the short-lived feedback and pose timers once per frame. */
    public void tick() {
        if (feedbackFrames > 0) {
            feedbackFrames--;
        }
        if (poseFrames > 0) {
            poseFrames--;
        }
        if (poseFrames == 0) {
            dancerPose = DancerPose.IDLE;
        }
    }

    public boolean isGameOver() {
        return grace <= 0;
    }

    public int getScore() {
        return score;
    }

    public int getCombo() {
        return combo;
    }

    public int getMaxCombo() {
        return maxCombo;
    }

    public int getStage() {
        return stage;
    }

    public int getGrace() {
        return grace;
    }

    public DancerPose getDancerPose() {
        return dancerPose;
    }

    public EnchantedSlipper getSlipper() {
        return slipper;
    }

    /** The gem-themed room for the current stage (Ruby / Sapphire / Emerald). */
    public StageTheme getStageTheme() {
        return StageTheme.forStage(stage);
    }

    public int getMisses() {
        return misses;
    }

    public int getPerfects() {
        return perfects;
    }

    public int getGoods() {
        return goods;
    }

    public int getFeedbackFrames() {
        return feedbackFrames;
    }

    public int getPoseFrames() {
        return poseFrames;
    }

    public int getForgivenessRemaining() {
        return forgivenessRemaining;
    }

    /** The feedback caption currently shown over the dance track. */
    public String getFeedbackText() {
        if (feedbackFrames <= 0 || lastFeedback == null) {
            return "";
        }
        switch (lastFeedback) {
            case PERFECT:
                return "PERFECT!";
            case GOOD:
                return "GOOD";
            default:
                return "MISS";
        }
    }

    public Color getFeedbackColor() {
        if (lastFeedback == Judgment.PERFECT) {
            return new Color(255, 209, 102);
        }
        if (lastFeedback == Judgment.GOOD) {
            return new Color(120, 220, 180);
        }
        return new Color(230, 110, 130);
    }
}
