package view;

import control.WordleController;
import model.WordleModel;
import util.ModelListener;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.io.File;

// Main app window: connects model + controller to a simple Swing UI.
public class WordleFrame extends JFrame implements ModelListener {

    // --- MVC refs ---
    private final WordleModel model;
    private final WordleController controller;

    // --- UI widgets ---
    private final BoardPanel boardPanel;
    private final KeyboardPanel keyboardPanel;
    private final JTextField inputField = new JTextField(10);
    private final JButton submitBtn = new JButton("Submit");
    private final JLabel statusLabel = new JLabel("");

    // Build the frame, lay out components, and wire listeners.
    public WordleFrame(WordleModel model, WordleController controller) {
        super("Wordle — MVC + Online Dictionary");
        this.model = model;
        this.controller = controller;
        this.model.addListener(this);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        setJMenuBar(buildMenuBar()); // top menu: Save/Load/Reset/Quit

        // --- top bar: input + submit ---
        JPanel top = new JPanel(new FlowLayout(FlowLayout.CENTER));
        inputField.setHorizontalAlignment(SwingConstants.LEFT);
        inputField.setComponentOrientation(ComponentOrientation.LEFT_TO_RIGHT);
        top.add(new JLabel("Guess:"));
        top.add(inputField);
        top.add(submitBtn);
        add(top, BorderLayout.NORTH);

        // --- center: board ---
        boardPanel = new BoardPanel(model);
        add(boardPanel, BorderLayout.CENTER);

        // --- bottom: on-screen keyboard + status text ---
        JPanel bottom = new JPanel(new BorderLayout());
        keyboardPanel = new KeyboardPanel(model);
        bottom.add(keyboardPanel, BorderLayout.CENTER);
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        bottom.add(statusLabel, BorderLayout.SOUTH);
        add(bottom, BorderLayout.SOUTH);

        // Submit on button click or Enter in the field.
        submitBtn.addActionListener(e -> submitCurrent());
        inputField.addActionListener(e -> submitCurrent());

        // Live-validate typing and mirror pending guess on the board.
        inputField.getDocument().addDocumentListener(new DocumentListener() {
            private void update() {
                String s = sanitize(inputField.getText());
                boardPanel.setPendingGuess(s);
                submitBtn.setEnabled(s.length() == WordleModel.WORD_LENGTH && !model.isGameOver());
            }
            @Override public void insertUpdate(DocumentEvent e) { update(); }
            @Override public void removeUpdate(DocumentEvent e) { update(); }
            @Override public void changedUpdate(DocumentEvent e) { update(); }
        });

        setSize(460, 720);
        setLocationRelativeTo(null);
        refreshStatus(); // initial status text + button enable
    }

    // Keep only A–Z, uppercase it, and clamp to WORD_LENGTH.
    private String sanitize(String s) {
        if (s == null) return "";
        String t = s.replaceAll("[^a-zA-Z]", "").toUpperCase();
        if (t.length() > WordleModel.WORD_LENGTH) t = t.substring(0, WordleModel.WORD_LENGTH);
        return t;
    }

    // Try to submit the current guess; show reset dialog on game over.
    private void submitCurrent() {
        String g = sanitize(inputField.getText());
        if (g.length() != WordleModel.WORD_LENGTH) return;
        try {
            controller.onSubmitGuess(g);
            inputField.setText("");
            boardPanel.setPendingGuess("");
            refreshStatus();
            if (model.isGameOver()) {
                String msg = model.isWin() ? "You solved it!" : "Out of turns. Secret was: " + model.getSecretDebug();
                int choice = JOptionPane.showOptionDialog(
                        this, msg, "Game Over",
                        JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE,
                        null, new Object[]{"Reset", "Close"}, "Reset"
                );
                if (choice == 0) controller.onReset();
            }
        } catch (IllegalArgumentException ex) {
            // Invalid word (failed local/API validation).
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid Guess", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            // Anything unexpected during submit.
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Build the File menu: Save, Load, Reset, Quit.
    private JMenuBar buildMenuBar() {
        JMenuBar mb = new JMenuBar();
        JMenu file = new JMenu("File");

        JMenuItem save = new JMenuItem("Save...");
        save.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            fc.setSelectedFile(new File("save.txt"));
            if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                try {
                    io.GameSaver.save(model, fc.getSelectedFile());
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Save Failed", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        JMenuItem load = new JMenuItem("Load...");
        load.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                try {
                    io.GameLoader.loadInto(model, fc.getSelectedFile());
                    refreshStatus();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Load Failed", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        JMenuItem reset = new JMenuItem("Reset");
        reset.addActionListener(e -> controller.onReset());

        JMenuItem quit = new JMenuItem("Quit");
        quit.addActionListener(e -> System.exit(0));

        file.add(save);
        file.add(load);
        file.addSeparator();
        file.add(reset);
        file.addSeparator();
        file.add(quit);
        mb.add(file);
        return mb;
    }

    // ModelListener: repaint the panels and refresh the status line.
    @Override
    public void onModelChanged() {
        boardPanel.repaint();
        keyboardPanel.repaint();
        refreshStatus();
    }

    // Refresh the status label and enable/disable inputs appropriately.
    private void refreshStatus() {
        String msg = "Turn " + model.getTurnsTaken() + " / " + model.getMaxTurns();
        if (model.isGameOver()) msg += model.isWin() ? " — You win!" : " — You lose.";
        statusLabel.setText(msg);

        String s = sanitize(inputField.getText());
        submitBtn.setEnabled(s.length() == WordleModel.WORD_LENGTH && !model.isGameOver());
        inputField.setEnabled(!model.isGameOver());
    }
}
