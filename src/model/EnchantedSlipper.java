package model;

import java.awt.Color;

/**
 * Abstract base class for the three pairs of Enchanted Slippers.
 *
 * <p>This is the polymorphism showcase of the project. Every concrete pair
 * shares the same identity (name, colour, description) and offers the same
 * gameplay hooks, but each subclass overrides only the hook that matches its
 * magical ability. The rest of the game talks exclusively to this type, so a
 * new slipper can be added without touching the controller or the view.</p>
 */
public abstract class EnchantedSlipper {
    private final String name;
    private final Color color;
    private final String description;

    protected EnchantedSlipper(String name, Color color, String description) {
        this.name = name;
        this.color = color;
        this.description = description;
    }

    /**
     * Hook: extra pixels granted to the PERFECT timing window.
     *
     * @return bonus width in pixels (zero by default)
     */
    public int getPerfectWindowBonus() {
        return 0;
    }

    /**
     * Hook: how many missed beats are forgiven at the start of each stage.
     *
     * @return forgiven misses per stage (zero by default)
     */
    public int getForgivenessCount() {
        return 0;
    }

    /**
     * Hook: score multiplier applied to a hit at the given combo streak.
     *
     * @param combo the player's current combo after the hit
     * @return the multiplier (one by default)
     */
    public int getComboMultiplier(int combo) {
        return 1;
    }

    public String getName() {
        return name;
    }

    public Color getColor() {
        return color;
    }

    public String getDescription() {
        return description;
    }

    /** Short name of the passive ability, used by the HUD and menus. */
    public abstract String getAbilityName();

    @Override
    public String toString() {
        return name;
    }
}
