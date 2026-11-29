package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;

import controller.GameController;
import model.ScoreEntry;
import persistence.BinaryScoreManager;

/** Reads the binary leaderboard and displays the top ten in a clean table. */
public final class HighScorePanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private static final String[] COLUMNS = {"#", "Initials", "Score", "Stage", "Slippers"};
    private final transient BinaryScoreManager manager;
    private final transient DefaultTableModel tableModel;
    private transient GameController controller;

    public HighScorePanel(BinaryScoreManager manager) {
        this.manager = manager;
        setLayout(new BorderLayout(10, 12));
        setBackground(new Color(250, 244, 252));
        setBorder(new javax.swing.border.EmptyBorder(28, 60, 28, 60));

        JLabel title = new JLabel("Royal High Scores", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 34));
        title.setForeground(new Color(74, 52, 96));
        add(title, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(COLUMNS, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(tableModel);
        table.setFont(new Font("SansSerif", Font.PLAIN, 15));
        table.setRowHeight(28);
        table.setSelectionBackground(new Color(232, 218, 250));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 14));
        table.getTableHeader().setReorderingAllowed(false);

        int[] widths = {40, 100, 110, 70, 300};
        for (int i = 0; i < widths.length; i++) {
            TableColumn column = table.getColumnModel().getColumn(i);
            column.setPreferredWidth(widths[i]);
        }

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(214, 200, 236), 2, true));
        add(scrollPane, BorderLayout.CENTER);

        JButton back = new JButton("<< Back to Menu");
        back.setFont(new Font("SansSerif", Font.BOLD, 15));
        back.setFocusPainted(false);
        back.setMargin(new Insets(8, 18, 8, 18));
        back.addActionListener(e -> controller.showMenu());
        JPanel footer = new JPanel();
        footer.setOpaque(false);
        footer.add(back);
        add(footer, BorderLayout.SOUTH);

        refresh();
    }

    /** Reloads entries from disk and rebuilds the table rows. */
    public void refresh() {
        tableModel.setRowCount(0);
        java.util.List<ScoreEntry> scores = manager.getTopScores();
        if (scores.isEmpty()) {
            tableModel.addRow(new Object[]{"-", "NO SCORES YET", 0, "-",
                    "Be the first royal dancer!"});
            return;
        }
        int rank = 1;
        for (ScoreEntry entry : scores) {
            tableModel.addRow(new Object[]{rank++, entry.getInitials(),
                    entry.getScore(), entry.getStage(), entry.getSlipper()});
        }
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
