package model;

import java.awt.Color;

/**
 * Ruby Leap Slippers - "Graceful Recovery".
 *
 * <p>Forgive the first missed beat of every stage: no Grace Meter damage and
 * the combo streak survives.</p>
 */
public class RubySlipper extends EnchantedSlipper {
    private static final Color RUBY = new Color(196, 42, 72);

    public RubySlipper() {
        super("Ruby Leap Slippers", RUBY,
                "Graceful Recovery: forgives 1 missed beat per stage.");
    }

    @Override
    public int getForgivenessCount() {
        return 1;
    }

    @Override
    public String getAbilityName() {
        return "Graceful Recovery";
    }
}
