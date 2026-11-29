package model;

import java.awt.Color;
import java.awt.event.KeyEvent;

/**
 * The four dance directions of the rhythm track.
 *
 * <p>Each enum constant carries its own keyboard mappings, colour and label.
 * This is a small, type-safe lookup table: no magic integers or strings are
 * scattered through the controller and the view.</p>
 */
public enum Direction {
    UP(KeyEvent.VK_UP, 'W', new Color(255, 107, 157), "UP"),
    DOWN(KeyEvent.VK_DOWN, 'S', new Color(78, 205, 196), "DOWN"),
    LEFT(KeyEvent.VK_LEFT, 'A', new Color(255, 209, 102), "LEFT"),
    RIGHT(KeyEvent.VK_RIGHT, 'D', new Color(155, 140, 255), "RIGHT");

    private final int arrowKey;
    private final char wasdKey;
    private final Color color;
    private final String label;

    Direction(int arrowKey, char wasdKey, Color color, String label) {
        this.arrowKey = arrowKey;
        this.wasdKey = wasdKey;
        this.color = color;
        this.label = label;
    }

    public int getArrowKey() {
        return arrowKey;
    }

    public char getWasdKey() {
        return wasdKey;
    }

    public Color getColor() {
        return color;
    }

    public String getLabel() {
        return label;
    }

    /**
     * Maps a raw AWT key event to a direction.
     *
     * @param keyCode the {@code KeyEvent#getKeyCode()} value
     * @param keyChar the {@code KeyEvent#getKeyChar()} value
     * @return the matching direction, or {@code null} when the key is unrelated
     */
    public static Direction fromKey(int keyCode, char keyChar) {
        char upper = Character.toUpperCase(keyChar);
        for (Direction direction : values()) {
            if (direction.arrowKey == keyCode || direction.wasdKey == upper) {
                return direction;
            }
        }
        return null;
    }
}
