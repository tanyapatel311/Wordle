
import control.WordleController;
import dictionary.DictionaryApiDevClient;
import model.WordleModel;
import view.WordleFrame;

import javax.swing.*;

public class Main {
    private static final boolean USE_ONLINE_DICTIONARY = true;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            WordleModel model = new WordleModel();
            if (USE_ONLINE_DICTIONARY) {
                model.setDictionaryClient(new DictionaryApiDevClient());
            }
            WordleController controller = new WordleController(model);
            WordleFrame frame = new WordleFrame(model, controller);
            frame.setVisible(true);
        });
    }
}
