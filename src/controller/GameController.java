package controller;

import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.Locale;
import java.util.Random;

import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.KeyStroke;
import javax.swing.Timer;

import audio.SoundManager;
import model.DanceNote;
import model.Direction;
import model.EnchantedSlipper;
import model.GameSession;
import model.GameState;
import model.ScoreEntry;
import persistence.BinaryScoreManager;
import view.MainFrame;

/**
 * The "C" of MVC: a 60 FPS {@link Timer} loop plus keyboard input. It decides
 * when notes spawn, delegates every rule to {@link GameSession}, drives screen
 * transitions through {@link MainFrame} and persists scores on Game Over.
 */
public final class GameController {
    private static final int DELAY_MS = 16;
    public static final double TARGET_Y = 500;
    private static final double PERFECT_WINDOW = 14;
    private static final double GOOD_WINDOW = 30;
    private static final double MISS_WINDOW = 45;
    private static final double SPAWN_Y = -30;
    private static final int STAGE_CLEAR_FRAMES = 240;

    private final MainFrame frame;
    private final GameSession session;
    private final BinaryScoreManager manager;
    private final SoundManager sound;
    private final Timer timer;
    private final Random random = new Random();

    private GameState state = GameState.MENU;
    private int framesSinceSpawn;
    private int notesSpawned;
    private int notesThisStage;
    private double noteSpeed;
    private int spawnInterval;
    private int stageClearCountdown;

    public GameController(MainFrame frame, GameSession session, BinaryScoreManager manager,
                          SoundManager sound) {
        this.frame = frame;
        this.session = session;
        this.manager = manager;
        this.sound = sound;
        this.timer = new Timer(DELAY_MS, e -> tick());
        installKeyBindings();
    }

    private void installKeyBindings() {
        JComponent panel = frame.getGamePanel();
        InputMap input = panel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actions = panel.getActionMap();

        for (Direction direction : Direction.values()) {
            bind(input, actions, KeyStroke.getKeyStroke(direction.getArrowKey(), 0),
                    "arrow_" + direction.name(), direction);
            bind(input, actions, KeyStroke.getKeyStroke(vkFor(direction.getWasdKey()), 0),
                    "wasd_" + direction.name(), direction);
        }
        input.put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), "advanceStage");
        actions.put("advanceStage", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                onAdvanceStage();
            }
        });
        input.put(KeyStroke.getKeyStroke(KeyEvent.VK_M, 0), "toggleMusic");
        actions.put("toggleMusic", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                toggleMusic();
            }
        });
    }

    private void bind(InputMap input, ActionMap actions, KeyStroke stroke,
                      String name, Direction direction) {
        input.put(stroke, name);
        actions.put(name, new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                onDirection(direction);
            }
        });
    }

    private int vkFor(char letter) {
        switch (Character.toUpperCase(letter)) {
            case 'W':
                return KeyEvent.VK_W;
            case 'A':
                return KeyEvent.VK_A;
            case 'S':
                return KeyEvent.VK_S;
            case 'D':
                return KeyEvent.VK_D;
            default:
                return KeyEvent.VK_UNDEFINED;
        }
    }

    // ------------------------------------------------------------------
    // Audio controls.
    // ------------------------------------------------------------------

    /** Starts the looping background track (called once at startup). */
    public void startMusic() {
        sound.startMusic();
    }

    /** Toggles mute; returns true when music is now muted. */
    public boolean toggleMusic() {
        boolean muted = sound.toggleMute();
        frame.updateMusicButton(muted);
        return muted;
    }

    public boolean isMusicMuted() {
        return sound.isMuted();
    }

    /** True when a user-supplied WAV is playing instead of the built-in loop. */
    public boolean isUsingCustomTrack() {
        return sound.isUsingCustomTrack();
    }

    // ------------------------------------------------------------------
    // Screen navigation (called by the view's buttons).
    // ------------------------------------------------------------------

    public void showMenu() {
        timer.stop();
        setState(GameState.MENU);
        frame.showMenu();
    }

    public void goToSlipperSelect() {
        timer.stop();
        setState(GameState.SLIPPER_SELECT);
        frame.showSlipperSelect();
    }

    public void showHighScores() {
        timer.stop();
        setState(GameState.HIGH_SCORES);
        frame.showHighScores();
    }

    public void startGameWithSlipper(EnchantedSlipper slipper) {
        session.reset(slipper);
        startStage(1);
        setState(GameState.PLAYING);
        frame.showGame();
        sound.startMusic();
        timer.start();
    }

    // ------------------------------------------------------------------
    // Game loop.
    // ------------------------------------------------------------------

    private void tick() {
        if (state == GameState.PLAYING) {
            session.tick();
            framesSinceSpawn++;
            if (notesSpawned < notesThisStage && framesSinceSpawn >= spawnInterval) {
                framesSinceSpawn = 0;
                Direction direction = Direction.values()[random.nextInt(Direction.values().length)];
                session.spawnNote(direction, SPAWN_Y, noteSpeed);
                notesSpawned++;
            }
            int missesBefore = session.getMisses();
            session.advanceNotes(TARGET_Y, MISS_WINDOW);
            if (session.getMisses() > missesBefore) {
                sound.playJudgment("MISS");
            }

            if (session.isGameOver()) {
                endGame();
                return;
            }
            if (notesSpawned >= notesThisStage && session.getActiveNotes().isEmpty()) {
                setState(GameState.STAGE_CLEAR);
                stageClearCountdown = STAGE_CLEAR_FRAMES;
            }
            frame.repaintGame();
        } else if (state == GameState.STAGE_CLEAR) {
            session.tick();
            stageClearCountdown--;
            if (stageClearCountdown <= 0) {
                advanceStage();
            }
            frame.repaintGame();
        }
    }

    private void startStage(int stageNumber) {
        session.startStage(stageNumber);
        notesThisStage = 7 + stageNumber * 2;
        noteSpeed = 3.2 + (stageNumber - 1) * 0.6;
        spawnInterval = Math.max(22, 54 - (stageNumber - 1) * 3);
        framesSinceSpawn = spawnInterval;
        notesSpawned = 0;
        stageClearCountdown = 0;
    }

    private void advanceStage() {
        startStage(session.getStage() + 1);
        setState(GameState.PLAYING);
    }

    private void onAdvanceStage() {
        if (state == GameState.STAGE_CLEAR) {
            advanceStage();
        }
    }

    private void onDirection(Direction direction) {
        if (state != GameState.PLAYING) {
            return;
        }
        DanceNote note = session.findClosestNote(direction, TARGET_Y, GOOD_WINDOW);
        if (note == null) {
            return;
        }
        double perfectWindow = PERFECT_WINDOW + session.getSlipper().getPerfectWindowBonus();
        GameSession.Judgment judgment = session.judge(note, TARGET_Y, perfectWindow);
        session.applyHit(note, judgment);
        sound.playJudgment(judgment.name());
        frame.repaintGame();
    }

    private void endGame() {
        timer.stop();
        setState(GameState.GAME_OVER);
        String input = JOptionPane.showInputDialog(frame,
                "Enter your 3-letter initials:",
                "Royal Grace - Game Over", JOptionPane.QUESTION_MESSAGE);
        ScoreEntry entry = new ScoreEntry(sanitize(input), session.getScore(),
                session.getStage(), session.getSlipper().getName());
        manager.addScore(entry);
        showHighScores();
    }

    private String sanitize(String raw) {
        if (raw == null) {
            return "AAA";
        }
        String cleaned = raw.toUpperCase(Locale.ROOT).replaceAll("[^A-Z]", "");
        if (cleaned.isEmpty()) {
            return "AAA";
        }
        if (cleaned.length() > 3) {
            cleaned = cleaned.substring(0, 3);
        }
        while (cleaned.length() < 3) {
            cleaned += "A";
        }
        return cleaned;
    }

    private void setState(GameState newState) {
        state = newState;
        frame.setGameState(newState);
    }
}
