package model;

/**
 * The screens / phases the application can be in. The controller uses this
 * enum to decide which behaviour is active and the frame uses it to switch
 * cards in its {@code CardLayout}.
 */
public enum GameState {
    MENU,
    SLIPPER_SELECT,
    PLAYING,
    STAGE_CLEAR,
    GAME_OVER,
    HIGH_SCORES
}
