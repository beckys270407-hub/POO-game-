package model;

/**
 * A single scrolling rhythm note.
 *
 * <p>Encapsulates everything the game needs to know about one beat: which
 * direction it belongs to, its current vertical position, how fast it travels
 * and whether the player has already hit it. Notes only expose behaviour
 * ({@link #move()}); the rules that judge them live in {@link GameSession}.</p>
 */
public class DanceNote {
    private final Direction direction;
    private double y;
    private final double speed;
    private boolean hit;

    public DanceNote(Direction direction, double y, double speed) {
        this.direction = direction;
        this.y = y;
        this.speed = speed;
        this.hit = false;
    }

    /** Advances the note by one animation frame. */
    public void move() {
        y += speed;
    }

    public Direction getDirection() {
        return direction;
    }

    public double getY() {
        return y;
    }

    public double getSpeed() {
        return speed;
    }

    public boolean isHit() {
        return hit;
    }

    public void setHit(boolean hit) {
        this.hit = hit;
    }
}
