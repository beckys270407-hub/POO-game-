package view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

import controller.GameController;

/** Title screen with Play, High Scores and How to Play actions. */
public final class MenuPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private static final Color TEXT = new Color(74, 52, 96);
    private static final Color GOLD = new Color(214, 170, 86);

    private transient GameController controller;
    private transient JButton musicButton;

    public MenuPanel() {
        setLayout(new GridBagLayout());
        setBackground(new Color(250, 244, 252));

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(new EmptyBorder(30, 30, 30, 30));

        JLabel title = new JLabel("Enchanted Slippers", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 46));
        title.setForeground(TEXT);
        title.setAlignmentX(CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Royal Dance Arcade", SwingConstants.CENTER);
        subtitle.setFont(new Font("SansSerif", Font.ITALIC, 26));
        subtitle.setForeground(GOLD);
        subtitle.setAlignmentX(CENTER_ALIGNMENT);

        JLabel tagline = new JLabel("A tiny rhythm adventure for one royal dancer",
                SwingConstants.CENTER);
        tagline.setFont(new Font("SansSerif", Font.PLAIN, 15));
        tagline.setForeground(new Color(120, 104, 136));
        tagline.setAlignmentX(CENTER_ALIGNMENT);

        JButton play = makeButton("Play");
        JButton highScores = makeButton("High Scores");
        JButton howTo = makeButton("How to Play");
        musicButton = makeButton("Music: ON");

        play.addActionListener(e -> controller.goToSlipperSelect());
        highScores.addActionListener(e -> controller.showHighScores());
        howTo.addActionListener(e -> showInstructions());
        musicButton.addActionListener(e -> {
            boolean muted = controller.toggleMusic();
            musicButton.setText(muted ? "Music: OFF" : "Music: ON");
        });

        content.add(title);
        content.add(Box.createVerticalStrut(6));
        content.add(subtitle);
        content.add(Box.createVerticalStrut(18));
        content.add(tagline);
        content.add(Box.createVerticalStrut(52));
        content.add(play);
        content.add(Box.createVerticalStrut(14));
        content.add(highScores);
        content.add(Box.createVerticalStrut(14));
        content.add(howTo);
        content.add(Box.createVerticalStrut(14));
        content.add(musicButton);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.CENTER;
        add(content, gbc);
    }

    public void setController(GameController controller) {
        this.controller = controller;
    }

    /** Reflects mute changes triggered from anywhere (e.g. the M key). */
    public void setMusicMuted(boolean muted) {
        if (musicButton != null) {
            musicButton.setText(muted ? "Music: OFF" : "Music: ON");
        }
    }

    private JButton makeButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 19));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(150, 108, 190));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setAlignmentX(CENTER_ALIGNMENT);
        button.setPreferredSize(new java.awt.Dimension(250, 48));
        button.setMaximumSize(new java.awt.Dimension(250, 48));
        return button;
    }

    private void showInstructions() {
        String message = "HOW TO PLAY\n\n"
                + "1. Press PLAY and choose a pair of Enchanted Slippers.\n"
                + "2. Arrows scroll down four lanes toward the Star Ring.\n"
                + "3. Tap the matching Arrow Key (or W/A/S/D) as a note "
                + "crosses the ring.\n\n"
                + "Scoring: PERFECT = 100 pts, GOOD = 50 pts. Consecutive hits "
                + "build a combo multiplier.\n"
                + "Missing a note drains the Royal Grace Meter - reach zero and "
                + "the run ends.\n\n"
                + "Ruby: forgives 1 miss per stage.\n"
                + "Sapphire: doubles points at 5+ combo.\n"
                + "Emerald: widens the PERFECT window.\n\n"
                + "On Game Over, enter three initials to join the binary "
                + "leaderboard.";
        JOptionPane.showMessageDialog(this, message, "How to Play",
                JOptionPane.INFORMATION_MESSAGE);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();
        g2.setPaint(new GradientPaint(0, 0, new Color(252, 246, 255),
                0, h, new Color(226, 236, 255)));
        g2.fillRect(0, 0, w, h);

        // A simple pastel "palace" skyline along the bottom.
        g2.setColor(new Color(232, 222, 244, 160));
        g2.fillRect(0, h - 120, w, 120);
        g2.setColor(new Color(214, 200, 236, 180));
        for (int x = 30; x < w; x += 130) {
            g2.fillRoundRect(x, h - 160, 70, 160, 16, 16);
            g2.fillRect(x - 8, h - 164, 86, 12);
        }

        // Twinkling stars.
        g2.setColor(GOLD);
        g2.setStroke(new BasicStroke(1.5f));
        int[][] stars = {{80, 70}, {170, 130}, {760, 80}, {820, 180}, {700, 40}, {60, 210}};
        for (int[] s : stars) {
            drawStar(g2, s[0], s[1], 6);
        }
        g2.dispose();
    }

    private void drawStar(Graphics2D g2, int x, int y, int r) {
        g2.drawLine(x - r, y, x + r, y);
        g2.drawLine(x, y - r, x, y + r);
    }
}
