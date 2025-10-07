package view;

import model.Feedback;
import model.WordleModel;

import javax.swing.*;
import java.awt.*;
import java.util.List;

// Word grid: shows past guesses, colors, and the live-typed row.
public class BoardPanel extends JPanel {
    // --- state ---
    private final WordleModel model;
    private String pendingGuess = "";

    // Fixed size; the frame packs around this.
    public BoardPanel(WordleModel model) {
        this.model = model;
        setPreferredSize(new Dimension(380, 460));
    }

    // Update the row being typed and repaint.
    public void setPendingGuess(String s) {
        this.pendingGuess = (s == null ? "" : s.toUpperCase());
        repaint();
    }

    // Paint the grid, filled guesses, and the active typing row.
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Layout math
        int rows = WordleModel.MAX_TURNS, cols = WordleModel.WORD_LENGTH;
        int cell = 58, pad = 8;
        int totalW = cols * cell + (cols - 1) * pad;
        int totalH = rows * cell + (rows - 1) * pad;
        int startX = (getWidth() - totalW) / 2;
        int startY = Math.max(10, (getHeight() - totalH) / 2);

        // Model data snapshots
        List<String> guesses = model.getGuesses();
        List<Feedback[]> feedbacks = model.getFeedbacks();

        // Draw each tile position
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                int x = startX + c * (cell + pad);
                int y = startY + r * (cell + pad);
                Color fill = new Color(0xECEFF1);
                Color border = new Color(0x90A4AE);

                if (r < guesses.size()) {
                    // Past guess: color from feedback and draw the letter
                    String word = guesses.get(r);
                    char ch = word.charAt(c);
                    Feedback fb = feedbacks.get(r)[c];
                    fill = (fb == Feedback.GREEN) ? new Color(0x2ECC71)
                         : (fb == Feedback.YELLOW) ? new Color(0xF1C40F)
                         : new Color(0x90A4AE);
                    drawTile(g2, x, y, cell, fill, Color.DARK_GRAY, ch, Color.BLACK);

                } else if (r == guesses.size()) {
                    // Active row: empty tiles but overlay typed letters
                    drawTile(g2, x, y, cell, fill, border, ' ', Color.BLACK);
                    if (c < pendingGuess.length()) {
                        drawLetter(g2, x, y, cell, pendingGuess.charAt(c), Color.BLACK);
                    }

                } else {
                    // Future rows: blank tiles
                    drawTile(g2, x, y, cell, fill, border, ' ', Color.BLACK);
                }
            }
        }
    }

    // Draw a rounded tile and (optionally) a letter inside it.
    private void drawTile(Graphics2D g2, int x, int y, int size, Color fill, Color border, char ch, Color text) {
        g2.setColor(fill);
        g2.fillRoundRect(x, y, size, size, 12, 12);
        g2.setColor(border);
        g2.drawRoundRect(x, y, size, size, 12, 12);
        if (Character.isLetter(ch)) drawLetter(g2, x, y, size, ch, text);
    }

    // Center a letter within a square tile.
    private void drawLetter(Graphics2D g2, int x, int y, int size, char ch, Color text) {
        g2.setColor(text);
        g2.setFont(getFont().deriveFont(Font.BOLD, 26f));
        FontMetrics fm = g2.getFontMetrics();
        int tx = x + (size - fm.charWidth(ch)) / 2;
        int ty = y + (size + fm.getAscent() - fm.getDescent()) / 2;
        g2.drawString(String.valueOf(ch), tx, ty);
    }
}
