package view;

import java.awt.CardLayout;
import java.awt.Dimension;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import controller.GameController;
import model.GameSession;
import model.GameState;
import persistence.BinaryScoreManager;

/**
 * Top-level Swing container. It owns a {@link CardLayout} with one card per
 * screen and exposes a tiny navigation API that the controller drives.
 */
public final class MainFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    public static final int WINDOW_WIDTH = 900;
    public static final int WINDOW_HEIGHT = 620;

    public static final String MENU = "menu";
    public static final String SLIPPER_SELECT = "slipperSelect";
    public static final String GAME = "game";
    public static final String HIGH_SCORES = "highScores";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cards = new JPanel(cardLayout);
    private final MenuPanel menuPanel;
    private final SlipperSelectPanel slipperPanel;
    private final GamePanel gamePanel;
    private final HighScorePanel highScorePanel;

    public MainFrame(GameSession session, BinaryScoreManager manager) {
        super("Enchanted Slippers: Royal Dance Arcade");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        menuPanel = new MenuPanel();
        slipperPanel = new SlipperSelectPanel();
        gamePanel = new GamePanel(session);
        highScorePanel = new HighScorePanel(manager);

        Dimension size = new Dimension(WINDOW_WIDTH, WINDOW_HEIGHT);
        menuPanel.setPreferredSize(size);
        slipperPanel.setPreferredSize(size);
        gamePanel.setPreferredSize(size);
        highScorePanel.setPreferredSize(size);

        cards.add(menuPanel, MENU);
        cards.add(slipperPanel, SLIPPER_SELECT);
        cards.add(gamePanel, GAME);
        cards.add(highScorePanel, HIGH_SCORES);
        add(cards);

        pack();
        setLocationRelativeTo(null);
        showMenu();
    }

    /** Wires every screen's buttons to the single controller instance. */
    public void setController(GameController controller) {
        menuPanel.setController(controller);
        slipperPanel.setController(controller);
        highScorePanel.setController(controller);
    }

    public void showMenu() {
        cardLayout.show(cards, MENU);
    }

    public void showSlipperSelect() {
        cardLayout.show(cards, SLIPPER_SELECT);
    }

    public void showGame() {
        cardLayout.show(cards, GAME);
        gamePanel.requestFocusInWindow();
    }

    public void showHighScores() {
        highScorePanel.refresh();
        cardLayout.show(cards, HIGH_SCORES);
    }

    /** Updates the game overlay state and makes sure the game card is visible. */
    public void setGameState(GameState state) {
        gamePanel.setState(state);
        if (state == GameState.PLAYING || state == GameState.STAGE_CLEAR
                || state == GameState.GAME_OVER) {
            showGame();
        }
    }

    public GamePanel getGamePanel() {
        return gamePanel;
    }

    /** Keeps the menu's music toggle label in sync when M is pressed. */
    public void updateMusicButton(boolean muted) {
        menuPanel.setMusicMuted(muted);
    }

    /** Forces a repaint on the event dispatch thread. */
    public void repaintGame() {
        SwingUtilities.invokeLater(gamePanel::repaint);
    }
}
