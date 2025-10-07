package control;

import model.Feedback;
import model.WordleModel;

// Controller for Wordle game, mediates between view and model
public class WordleController {
    private final WordleModel model;

    //Constructor
    public WordleController(WordleModel model) { this.model = model; }

    // Handle guess submission
    public Feedback[] onSubmitGuess(String guess) { return model.submitGuess(guess); }

    // Handle game reset
    public void onReset() { model.reset();}
}
