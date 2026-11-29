package view;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

import javax.swing.JPanel;

import model.DanceNote;
import model.Direction;
import model.EnchantedSlipper;
import model.GameSession;
import model.GameState;
import model.StageTheme;

/**
 * Custom {@code Graphics2D} canvas: the dance track, scrolling notes, glowing
 * Star Ring, geometric dancer, hit feedback and the HUD. All rendering lives
 * here; the model never touches Swing.
 */
public final class GamePanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private static final int TRACK_X = 55;
    private static final int LANE_W = 82;
    private static final int TARGET_Y = 500;
    private static final int NOTE_RADIUS = 24;
    private static final int STAGE_CX = 645;
    private static final int STAGE_GROUND = 505;

    private final transient GameSession session;
    private GameState state = GameState.MENU;

    public GamePanel(GameSession session) {
        this.session = session;
        setBackground(new Color(250, 244, 252));
        setDoubleBuffered(true);
    }

    public void setState(GameState state) {
        this.state = state;
    }

    public GameState getState() {
        return state;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        drawBackdrop(g2);
        drawTrack(g2);
        drawTargetRings(g2);
        drawNotes(g2);
        drawDancer(g2);
        drawFeedback(g2);
        drawHud(g2);
        if (state == GameState.STAGE_CLEAR) {
            drawStageClearOverlay(g2);
        }
        g2.dispose();
    }

    private void drawBackdrop(Graphics2D g2) {
        int w = getWidth();
        int h = getHeight();
        StageTheme theme = session.getStageTheme();
        g2.setPaint(new GradientPaint(0, 0, theme.getBackgroundTop(),
                0, h, theme.getBackgroundBottom()));
        g2.fillRect(0, 0, w, h);

        // Pastel palace columns behind the dancer, tinted to the current gem.
        g2.setColor(withAlpha(theme.getLight(), 210));
        for (int x = 430; x < w - 20; x += 105) {
            g2.fillRoundRect(x, 95, 62, 400, 14, 14);
            g2.fillRect(x - 8, 90, 78, 16);
            g2.fillRect(x - 8, 488, 78, 16);
        }

        // Ballroom floor.
        g2.setColor(withAlpha(theme.getFloor(), 220));
        g2.fillRect(0, STAGE_GROUND, w, h - STAGE_GROUND);
        g2.setColor(withAlpha(theme.getDeep(), 130));
        g2.drawLine(0, STAGE_GROUND, w, STAGE_GROUND);

        // A few twinkles.
        g2.setColor(withAlpha(theme.getDeep(), 150));
        drawStar(g2, 470, 60, 5);
        drawStar(g2, 840, 140, 6);
        drawStar(g2, 770, 55, 4);
    }

    private void drawTrack(Graphics2D g2) {
        int x = TRACK_X - 12;
        int y = 84;
        int w = LANE_W * 4 + 24;
        int h = 500;
        g2.setColor(new Color(255, 255, 255, 190));
        g2.fill(new RoundRectangle2D.Float(x, y, w, h, 24, 24));
        g2.setColor(withAlpha(session.getStageTheme().getDeep(), 150));
        g2.setStroke(new BasicStroke(2f));
        g2.draw(new RoundRectangle2D.Float(x, y, w, h, 24, 24));

        g2.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT,
                BasicStroke.JOIN_MITER, 10f, new float[]{7, 7}, 0f));
        for (int i = 1; i < 4; i++) {
            int lx = TRACK_X + LANE_W * i;
            g2.drawLine(lx, y + 8, lx, y + h - 8);
        }
        g2.setStroke(new BasicStroke(1f));

        // Key hints under the target rings: arrow glyph AND WASD letter.
        g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g2.setColor(new Color(120, 104, 136));
        for (Direction d : Direction.values()) {
            int cx = laneCenter(d);
            drawArrow(g2, cx - 16, 562, 6, d, new Color(120, 104, 136));
            g2.drawString("/ " + d.getWasdKey(), cx - 4, 566);
        }
    }

    private void drawTargetRings(Graphics2D g2) {
        for (Direction d : Direction.values()) {
            int cx = laneCenter(d);
            Color color = d.getColor();
            g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 60));
            g2.fillOval(cx - NOTE_RADIUS - 7, TARGET_Y - NOTE_RADIUS - 7,
                    (NOTE_RADIUS + 7) * 2, (NOTE_RADIUS + 7) * 2);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(4f));
            g2.drawOval(cx - NOTE_RADIUS, TARGET_Y - NOTE_RADIUS,
                    NOTE_RADIUS * 2, NOTE_RADIUS * 2);
            g2.setStroke(new BasicStroke(1f));
            g2.setColor(new Color(255, 255, 255, 200));
            g2.drawOval(cx - NOTE_RADIUS + 5, TARGET_Y - NOTE_RADIUS + 5,
                    (NOTE_RADIUS - 5) * 2, (NOTE_RADIUS - 5) * 2);
        }
    }

    private void drawNotes(Graphics2D g2) {
        for (DanceNote note : session.getActiveNotes()) {
            int cx = laneCenter(note.getDirection());
            int cy = (int) note.getY();
            Color color = note.getDirection().getColor();

            if (note.isHit()) {
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.35f));
            }
            g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 90));
            g2.fillOval(cx - NOTE_RADIUS - 5, cy - NOTE_RADIUS - 5,
                    (NOTE_RADIUS + 5) * 2, (NOTE_RADIUS + 5) * 2);
            g2.setColor(color);
            g2.fillOval(cx - NOTE_RADIUS, cy - NOTE_RADIUS,
                    NOTE_RADIUS * 2, NOTE_RADIUS * 2);
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(2.5f));
            g2.drawOval(cx - NOTE_RADIUS, cy - NOTE_RADIUS,
                    NOTE_RADIUS * 2, NOTE_RADIUS * 2);
            drawArrow(g2, cx, cy, 13, note.getDirection(), Color.WHITE);
            g2.setStroke(new BasicStroke(1f));
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
        }
    }

    private void drawArrow(Graphics2D g2, int cx, int cy, int s,
                           Direction direction, Color color) {
        Polygon arrow;
        switch (direction) {
            case UP:
                arrow = new Polygon(new int[]{cx, cx - s, cx - s / 2, cx + s / 2, cx + s},
                        new int[]{cy - s, cy, cy, cy, cy}, 5);
                break;
            case DOWN:
                arrow = new Polygon(new int[]{cx, cx - s, cx - s / 2, cx + s / 2, cx + s},
                        new int[]{cy + s, cy, cy, cy, cy}, 5);
                break;
            case LEFT:
                arrow = new Polygon(new int[]{cx - s, cx, cx, cx, cx},
                        new int[]{cy, cy - s, cy - s / 2, cy + s / 2, cy + s}, 5);
                break;
            default:
                arrow = new Polygon(new int[]{cx + s, cx, cx, cx, cx},
                        new int[]{cy, cy - s, cy - s / 2, cy + s / 2, cy + s}, 5);
                break;
        }
        g2.setColor(color);
        g2.fill(arrow);
    }

    private void drawDancer(Graphics2D g2) {
        // Glowing stage disc, tinted to the current gem-themed room.
        StageTheme theme = session.getStageTheme();
        g2.setColor(withAlpha(theme.getDeep(), 50));
        g2.fillOval(STAGE_CX - 130, STAGE_GROUND - 18, 260, 44);
        g2.setColor(theme.getDeep());
        g2.setStroke(new BasicStroke(2f));
        g2.drawOval(STAGE_CX - 130, STAGE_GROUND - 18, 260, 44);
        g2.setStroke(new BasicStroke(1f));

        EnchantedSlipper slipper = session.getSlipper();
        GameSession.DancerPose pose = session.getDancerPose();

        // A copied Graphics2D keeps the shared transform isolated; Java has no
        // Android-style save()/restore(), so create() + dispose() is used here.
        Graphics2D d = (Graphics2D) g2.create();
        d.translate(STAGE_CX, STAGE_GROUND - 10);
        if (pose == GameSession.DancerPose.SPIN) {
            double angle = Math.sin(session.getPoseFrames() * 0.45) * 0.35;
            d.rotate(angle);
        }

        // Legs and slippers.
        d.setColor(new Color(244, 214, 224));
        d.setStroke(new BasicStroke(9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        drawLeg(d, pose, -1);
        drawLeg(d, pose, 1);
        d.setStroke(new BasicStroke(1f));

        // Ballet dress.
        Polygon dress = new Polygon(new int[]{-28, 28, 48, -48},
                new int[]{-118, -118, -32, -32}, 4);
        d.setColor(theme.getLight());
        d.fill(dress);
        d.setColor(theme.getDeep());
        d.setStroke(new BasicStroke(2f));
        d.draw(dress);
        d.setStroke(new BasicStroke(1f));
        d.setColor(new Color(255, 255, 255, 180));
        d.fillOval(-10, -92, 20, 20);

        // Arms.
        d.setColor(new Color(244, 214, 224));
        d.setStroke(new BasicStroke(8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        drawArm(d, pose, -1);
        drawArm(d, pose, 1);
        d.setStroke(new BasicStroke(1f));

        // Head, face and crown.
        d.setColor(new Color(250, 222, 196));
        d.fillOval(-20, -160, 40, 40);
        d.setColor(new Color(90, 70, 80));
        d.fillOval(-8, -146, 4, 4);
        d.fillOval(5, -146, 4, 4);
        d.setColor(new Color(214, 170, 86));
        Polygon crown = new Polygon(new int[]{-18, -10, 0, 10, 18},
                new int[]{-166, -178, -168, -178, -166}, 5);
        d.fill(crown);
        d.setColor(slipper.getColor());
        d.fillOval(-3, -172, 6, 6);
        d.dispose();

        // Magical slipper sparkles.
        g2.setColor(slipper.getColor());
        drawStar(g2, STAGE_CX - 70, STAGE_GROUND - 6, 5);
        drawStar(g2, STAGE_CX + 72, STAGE_GROUND - 14, 6);
    }

    private void drawLeg(Graphics2D g2, GameSession.DancerPose pose, int side) {
        int hipX = side * 14;
        int footX;
        int footY;
        switch (pose) {
            case LEAP:
                footX = side * 46;
                footY = -8;
                break;
            case SPIN:
                footX = side * 24;
                footY = 0;
                break;
            case CURTSY:
                footX = side < 0 ? -32 : 12;
                footY = side < 0 ? 0 : -6;
                break;
            default:
                footX = side * 16;
                footY = 0;
                break;
        }
        g2.drawLine(hipX, -32, footX, footY);
        g2.setColor(session.getSlipper().getColor());
        g2.fillOval(footX - 9, footY - 2, 20, 9);
        g2.setColor(new Color(244, 214, 224));
    }

    private void drawArm(Graphics2D g2, GameSession.DancerPose pose, int side) {
        int shoulderX = side * 26;
        int handX;
        int handY;
        switch (pose) {
            case LEAP:
                handX = side * 56;
                handY = -70;
                break;
            case SPIN:
                handX = side * 72;
                handY = -112;
                break;
            case CURTSY:
                handX = side < 0 ? -52 : 48;
                handY = side < 0 ? -85 : -60;
                break;
            default:
                handX = side * 38;
                handY = -62;
                break;
        }
        g2.drawLine(shoulderX, -112, handX, handY);
    }

    private void drawFeedback(Graphics2D g2) {
        String text = session.getFeedbackText();
        int frames = session.getFeedbackFrames();
        if (text.isEmpty() || frames <= 0) {
            return;
        }
        float alpha = Math.min(1f, frames / 18f);
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
        g2.setFont(new Font("SansSerif", Font.BOLD, 30));
        int cx = TRACK_X + LANE_W * 2;
        int textW = g2.getFontMetrics().stringWidth(text);
        g2.setColor(new Color(70, 50, 90, 120));
        g2.drawString(text, cx - textW / 2f + 2, 442);
        g2.setColor(session.getFeedbackColor());
        g2.drawString(text, cx - textW / 2f, 440);
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
    }

    private void drawHud(Graphics2D g2) {
        StageTheme theme = session.getStageTheme();
        g2.setColor(new Color(255, 255, 255, 205));
        g2.fill(new RoundRectangle2D.Float(12, 10, getWidth() - 24, 58, 16, 16));
        g2.setColor(withAlpha(theme.getDeep(), 150));
        g2.draw(new RoundRectangle2D.Float(12, 10, getWidth() - 24, 58, 16, 16));

        g2.setColor(new Color(74, 52, 96));
        g2.setFont(new Font("SansSerif", Font.BOLD, 18));
        g2.drawString("SCORE  " + session.getScore(), 28, 47);
        g2.drawString("COMBO  x" + session.getCombo(), 208, 47);
        g2.drawString("STAGE  " + session.getStage(), 366, 43);
        g2.setFont(new Font("SansSerif", Font.ITALIC, 10));
        g2.setColor(theme.getDeep());
        g2.drawString(theme.getName(), 366, 58);

        g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g2.setColor(session.getSlipper().getColor());
        g2.drawString(session.getSlipper().getName(), 472, 33);
        g2.setColor(new Color(120, 104, 136));
        g2.drawString("[" + session.getSlipper().getAbilityName() + "]", 472, 52);

        // Grace Meter.
        int barX = 706;
        int barY = 44;
        int barW = 160;
        int barH = 14;
        g2.setColor(new Color(74, 52, 96));
        g2.setFont(new Font("SansSerif", Font.BOLD, 12));
        g2.drawString("ROYAL GRACE", barX, 34);
        g2.setColor(new Color(230, 222, 238));
        g2.fill(new RoundRectangle2D.Float(barX, barY, barW, barH, 7, 7));
        int grace = Math.max(0, Math.min(GameSession.GRACE_MAX, session.getGrace()));
        int fillW = (int) (barW * grace / (float) GameSession.GRACE_MAX);
        if (fillW > 0) {
            g2.setColor(grace > 40 ? new Color(110, 195, 140) : new Color(220, 100, 110));
            g2.fill(new RoundRectangle2D.Float(barX, barY, fillW, barH, 7, 7));
        }
        g2.setColor(new Color(150, 130, 170));
        g2.draw(new RoundRectangle2D.Float(barX, barY, barW, barH, 7, 7));
    }

    private void drawStageClearOverlay(Graphics2D g2) {
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.72f));
        g2.setColor(new Color(60, 42, 82));
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));

        StageTheme theme = session.getStageTheme();
        g2.setFont(new Font("SansSerif", Font.BOLD, 44));
        g2.setColor(theme.getLight());
        String title = "STAGE " + session.getStage() + " CLEAR!";
        int titleW = g2.getFontMetrics().stringWidth(title);
        g2.drawString(title, getWidth() / 2f - titleW / 2f, 250);

        g2.setFont(new Font("SansSerif", Font.ITALIC, 18));
        g2.setColor(Color.WHITE);
        String room = theme.getName() + " dances beautifully tonight.";
        int roomW = g2.getFontMetrics().stringWidth(room);
        g2.drawString(room, getWidth() / 2f - roomW / 2f, 282);

        g2.setFont(new Font("SansSerif", Font.BOLD, 20));
        String score = "Score: " + session.getScore() + "     Best combo: x" + session.getMaxCombo();
        int scoreW = g2.getFontMetrics().stringWidth(score);
        g2.drawString(score, getWidth() / 2f - scoreW / 2f, 320);

        g2.setFont(new Font("SansSerif", Font.PLAIN, 17));
        g2.setColor(new Color(220, 210, 240));
        String next = "Next room: " + StageTheme.forStage(session.getStage() + 1).getName();
        int nextW = g2.getFontMetrics().stringWidth(next);
        g2.drawString(next, getWidth() / 2f - nextW / 2f, 354);

        String hint = "Press SPACE to dance on...";
        int hintW = g2.getFontMetrics().stringWidth(hint);
        g2.drawString(hint, getWidth() / 2f - hintW / 2f, 386);
    }

    private int laneCenter(Direction direction) {
        return TRACK_X + LANE_W * direction.ordinal() + LANE_W / 2;
    }

    private Color withAlpha(Color color, int alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
    }

    private void drawStar(Graphics2D g2, int x, int y, int r) {
        g2.drawLine(x - r, y, x + r, y);
        g2.drawLine(x, y - r, x, y + r);
    }
}
