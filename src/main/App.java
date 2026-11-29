package main;

import java.awt.EventQueue;

import audio.SoundManager;
import controller.GameController;
import model.GameSession;
import persistence.BinaryScoreManager;
import view.MainFrame;

/** Entry point: builds the model, view and controller and shows the window. */
public final class App {
    private App() {
        // Utility class - no instances.
    }

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            GameSession session = new GameSession();
            BinaryScoreManager manager = new BinaryScoreManager();
            SoundManager sound = new SoundManager();
            MainFrame frame = new MainFrame(session, manager);
            GameController controller = new GameController(frame, session, manager, sound);
            frame.setController(controller);
            frame.setVisible(true);
            controller.startMusic();
        });
    }
}
