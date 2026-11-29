package model;

import java.awt.Color;

/**
 * Sapphire Spin Slippers - "Royal Crescendo".
 *
 * <p>Double the points earned from every note once a 5-note streak is
 * reached.</p>
 */
public class SapphireSlipper extends EnchantedSlipper {
    private static final Color SAPPHIRE = new Color(42, 92, 198);

    public SapphireSlipper() {
        super("Sapphire Spin Slippers", SAPPHIRE,
                "Royal Crescendo: doubles combo points during 5+ note streaks.");
    }

    @Override
    public int getComboMultiplier(int combo) {
        return combo >= 5 ? 2 : 1;
    }

    @Override
    public String getAbilityName() {
        return "Royal Crescendo";
    }
}
