package model;

import java.awt.Color;

/**
 * Emerald Wind Slippers - "Breezy Timing".
 *
 * <p>Widen the PERFECT timing window, making rhythm hits noticeably easier.</p>
 */
public class EmeraldSlipper extends EnchantedSlipper {
    private static final Color EMERALD = new Color(38, 158, 102);
    private static final int WINDOW_BONUS = 8;

    public EmeraldSlipper() {
        super("Emerald Wind Slippers", EMERALD,
                "Breezy Timing: widens the PERFECT window for easier hits.");
    }

    @Override
    public int getPerfectWindowBonus() {
        return WINDOW_BONUS;
    }

    @Override
    public String getAbilityName() {
        return "Breezy Timing";
    }
}
