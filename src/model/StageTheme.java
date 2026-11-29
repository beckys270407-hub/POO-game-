package model;

import java.awt.Color;

/**
 * The three themed "levels / modes" of the arcade: one per enchanted gem.
 *
 * <p>Each stage of a run cycles through RUBY -> SAPPHIRE -> EMERALD, so the
 * palace palette changes as the difficulty rises. Colours are light, pastel
 * versions of the gem names ("light Emerald", etc.) to keep the candy-cute
 * look readable behind the notes.</p>
 */
public enum StageTheme {
    RUBY("Ruby Rose Palace",
            new Color(255, 246, 248),
            new Color(255, 222, 231),
            new Color(255, 232, 238),
            new Color(196, 42, 72),
            new Color(255, 238, 243)),

    SAPPHIRE("Sapphire Ballroom",
            new Color(246, 250, 255),
            new Color(214, 232, 255),
            new Color(228, 240, 255),
            new Color(42, 92, 198),
            new Color(234, 243, 255)),

    EMERALD("Emerald Garden",
            new Color(246, 255, 249),
            new Color(216, 246, 228),
            new Color(228, 250, 236),
            new Color(38, 158, 102),
            new Color(234, 250, 240));

    private final String name;
    private final Color backgroundTop;
    private final Color backgroundBottom;
    private final Color light;
    private final Color deep;
    private final Color floor;

    StageTheme(String name, Color backgroundTop, Color backgroundBottom,
               Color light, Color deep, Color floor) {
        this.name = name;
        this.backgroundTop = backgroundTop;
        this.backgroundBottom = backgroundBottom;
        this.light = light;
        this.deep = deep;
        this.floor = floor;
    }

    public String getName() {
        return name;
    }

    public Color getBackgroundTop() {
        return backgroundTop;
    }

    public Color getBackgroundBottom() {
        return backgroundBottom;
    }

    /** Pastel gem tint used for columns and the dancer's dress. */
    public Color getLight() {
        return light;
    }

    /** Saturated gem colour used for outlines and accents. */
    public Color getDeep() {
        return deep;
    }

    public Color getFloor() {
        return floor;
    }

    /** Cycles the three themes for stages 1, 2, 3, 1, 2, 3, ... */
    public static StageTheme forStage(int stage) {
        int index = Math.max(0, stage - 1) % values().length;
        return values()[index];
    }
}
