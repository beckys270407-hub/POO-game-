package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

import controller.GameController;
import model.EmeraldSlipper;
import model.EnchantedSlipper;
import model.RubySlipper;
import model.SapphireSlipper;

/** Lets the player pick one of three polymorphic slipper pairs before dancing. */
public final class SlipperSelectPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private static final Color TEXT = new Color(74, 52, 96);
    private transient GameController controller;

    public SlipperSelectPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(250, 244, 252));
        setBorder(new EmptyBorder(24, 40, 24, 40));

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Choose Your Enchanted Slippers", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 32));
        title.setForeground(TEXT);
        title.setAlignmentX(CENTER_ALIGNMENT);
        JLabel subtitle = new JLabel("Each pair grants a different royal ability",
                SwingConstants.CENTER);
        subtitle.setFont(new Font("SansSerif", Font.ITALIC, 16));
        subtitle.setForeground(new Color(120, 104, 136));
        subtitle.setAlignmentX(CENTER_ALIGNMENT);
        header.add(title);
        header.add(Box.createVerticalStrut(6));
        header.add(subtitle);
        add(header, BorderLayout.NORTH);

        JPanel cards = new JPanel(new GridLayout(1, 3, 22, 0));
        cards.setOpaque(false);
        cards.setBorder(new EmptyBorder(24, 10, 12, 10));
        EnchantedSlipper[] slippers = {
                new RubySlipper(), new SapphireSlipper(), new EmeraldSlipper()
        };
        for (EnchantedSlipper slipper : slippers) {
            cards.add(createCard(slipper));
        }
        add(cards, BorderLayout.CENTER);

        JButton back = new JButton("<< Back to Menu");
        back.setFont(new Font("SansSerif", Font.BOLD, 15));
        back.setFocusPainted(false);
        back.addActionListener(e -> controller.showMenu());
        JPanel footer = new JPanel();
        footer.setOpaque(false);
        footer.add(back);
        add(footer, BorderLayout.SOUTH);
    }

    private JPanel createCard(EnchantedSlipper slipper) {
        final EnchantedSlipper chosen = slipper;
        JPanel card = new JPanel(new BorderLayout(8, 8));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(slipper.getColor(), 3, true),
                new EmptyBorder(0, 0, 16, 0)));

        JPanel strip = new JPanel() {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(chosen.getColor());
                g2.fillRect(0, 0, getWidth(), getHeight());
                drawLittleSlipper(g2, getWidth() / 2, getHeight() / 2 + 4, chosen.getColor());
                g2.dispose();
            }
        };
        strip.setPreferredSize(new java.awt.Dimension(10, 110));
        card.add(strip, BorderLayout.NORTH);

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setBorder(new EmptyBorder(6, 16, 6, 16));

        JLabel name = new JLabel("<html><center><b>" + chosen.getName() + "</b></center></html>",
                SwingConstants.CENTER);
        name.setFont(new Font("SansSerif", Font.BOLD, 18));
        name.setForeground(chosen.getColor());
        name.setAlignmentX(CENTER_ALIGNMENT);

        JLabel ability = new JLabel("<html><center>(" + chosen.getAbilityName() + ")</center></html>",
                SwingConstants.CENTER);
        ability.setFont(new Font("SansSerif", Font.ITALIC, 13));
        ability.setForeground(TEXT);
        ability.setAlignmentX(CENTER_ALIGNMENT);

        JLabel description = new JLabel(
                "<html><div style='text-align:center;width:200px;'>"
                        + chosen.getDescription() + "</div></html>",
                SwingConstants.CENTER);
        description.setFont(new Font("SansSerif", Font.PLAIN, 13));
        description.setForeground(new Color(90, 78, 104));
        description.setAlignmentX(CENTER_ALIGNMENT);

        JButton choose = new JButton("Dance in These");
        choose.setFont(new Font("SansSerif", Font.BOLD, 14));
        choose.setForeground(Color.WHITE);
        choose.setBackground(chosen.getColor());
        choose.setFocusPainted(false);
        choose.setBorderPainted(false);
        choose.setAlignmentX(CENTER_ALIGNMENT);
        choose.addActionListener(e -> controller.startGameWithSlipper(chosen));

        info.add(name);
        info.add(Box.createVerticalStrut(8));
        info.add(ability);
        info.add(Box.createVerticalStrut(14));
        info.add(description);
        info.add(Box.createVerticalStrut(18));
        info.add(choose);
        card.add(info, BorderLayout.CENTER);
        return card;
    }

    /** A tiny decorative slipper silhouette painted on each colour strip. */
    private void drawLittleSlipper(Graphics2D g2, int x, int y, Color color) {
        g2.setColor(Color.WHITE);
        int[] xs = {x - 26, x + 6, x + 30, x + 26, x - 22};
        int[] ys = {y - 18, y - 18, y + 10, y + 18, y + 18};
        g2.fillPolygon(xs, ys, xs.length);
        g2.setColor(color.darker());
        g2.drawPolygon(xs, ys, xs.length);
    }

    public void setController(GameController controller) {
        this.controller = controller;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setPaint(new GradientPaint(0, 0, new Color(252, 246, 255),
                0, getHeight(), new Color(228, 238, 255)));
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.dispose();
    }
}
