package view;

import model.Feedback;
import model.WordleModel;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// On-screen keyboard: color each key by the best feedback seen so far.
public class KeyboardPanel extends JPanel {
    // --- refs + layout ---
    private final WordleModel model;
    private static final String[] ROWS = {"QWERTYUIOP", "ASDFGHJKL", "ZXCVBNM"};

    // Fixed size so the board above can size around it.
    public KeyboardPanel(WordleModel model) {
        this.model = model;
        setPreferredSize(new Dimension(380, 160));
    }

    // Paint keys; choose fill color from GREEN / YELLOW / GRAY, else neutral.
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Compute the strongest status per letter across all guesses.
        Map<Character, Feedback> status = bestStatus(model.getGuesses(), model.getFeedbacks());

        // Simple layout: center each row; fixed key width/height and padding.
        int width = getWidth();
        int keyW = 30, keyH = 40, pad = 6;
        int y = 10;

        for (String row : ROWS) {
            int rowW = row.length() * keyW + (row.length() - 1) * pad;
            int x = (width - rowW) / 2;

            for (int i = 0; i < row.length(); i++) {
                char c = row.charAt(i);
                Feedback fb = status.get(c);

                Color fill = new Color(0xECEFF1);               // neutral
                if (fb == Feedback.GREEN)      fill = new Color(0x2ECC71);
                else if (fb == Feedback.YELLOW) fill = new Color(0xF1C40F);
                else if (fb == Feedback.GRAY)   fill = new Color(0x90A4AE);

                // Key capsule
                g2.setColor(fill);
                g2.fillRoundRect(x, y, keyW, keyH, 10, 10);
                g2.setColor(Color.DARK_GRAY);
                g2.drawRoundRect(x, y, keyW, keyH, 10, 10);

                // Letter
                g2.setColor(Color.BLACK);
                g2.setFont(getFont().deriveFont(Font.BOLD, 14f));
                FontMetrics fm = g2.getFontMetrics();
                int tx = x + (keyW - fm.charWidth(c)) / 2;
                int ty = y + (keyH + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(String.valueOf(c), tx, ty);

                x += keyW + pad;
            }
            y += keyH + pad;
        }
    }

    // For each letter, keep the highest-ranked feedback we've ever seen.
    private Map<Character, Feedback> bestStatus(List<String> guesses, List<Feedback[]> feedbacks) {
        Map<Character, Feedback> map = new HashMap<>();
        for (int i = 0; i < guesses.size(); i++) {
            String g = guesses.get(i);
            Feedback[] fb = feedbacks.get(i);
            for (int j = 0; j < fb.length; j++) {
                char c = g.charAt(j);
                Feedback f = fb[j];
                Feedback prev = map.get(c);
                if (prev == null || rank(f) > rank(prev)) {
                    map.put(c, f);
                }
            }
        }
        return map;
    }

    // Ranking: GREEN > YELLOW > GRAY.
    private static int rank(Feedback f) {
        return (f == Feedback.GREEN) ? 3 : (f == Feedback.YELLOW) ? 2 : 1;
    }
}
