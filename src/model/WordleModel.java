package model;

import dictionary.DictionaryClient;
import util.ObservableModel;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class WordleModel extends ObservableModel {
    public static final int WORD_LENGTH = 5;
    public static final int MAX_TURNS = 6;

    private final Set<String> dictionary = new HashSet<>();
    private final List<String> guesses = new ArrayList<>();
    private final List<Feedback[]> feedbacks = new ArrayList<>();
    private String secret;
    private int turnsTaken = 0;
    private boolean gameOver = false;
    private boolean win = false;

    private DictionaryClient apiClient;

    // -------------------------- Constructors --------------------------
    public WordleModel() {
        loadDictionary();      // load local words (or defualt list)
        pickRandomSecret();    // secret always from local list
    }

    public WordleModel(String fixedSecret) {
        loadDictionary();
        this.secret = norm(fixedSecret);
    }

    // -------------------------- configuration --------------------------
    // Set an optional API dictionary client
    public void setDictionaryClient(DictionaryClient client) { this.apiClient = client; }

    // -------------------------- read API (for views) --------------------------
    public boolean isGameOver() { return gameOver; }
    public boolean isWin() { return win; }
    public int getTurnsTaken() { return turnsTaken; }
    public int getMaxTurns() { return MAX_TURNS; }
    public List<String> getGuesses() { return Collections.unmodifiableList(guesses); }
    public List<Feedback[]> getFeedbacks() { return Collections.unmodifiableList(feedbacks); }
    public String getSecretDebug() { return secret; } // dev-only

    // -------------------------- gameplay --------------------------
    // True if guess is 5 letters and allowed (
    public boolean isValidGuess(String guess) {
        String g = norm(guess);
        if (g.length() != WORD_LENGTH) return false;
        if (dictionary.contains(g)) return true;
        if (apiClient != null) {
            try { return apiClient.isValidEnglishWord(g); }
            catch (Exception ignored) { /* network issue */ }
        }
        return false;
    }

    // Apply a guess, score it, advance turn, update game flags
    public Feedback[] submitGuess(String guess) {
        if (gameOver) throw new IllegalStateException("Game over.");
        String g = norm(guess);
        if (!isValidGuess(g)) throw new IllegalArgumentException("Invalid guess.");

        Feedback[] fb = evaluate(g, secret);
        guesses.add(g);
        feedbacks.add(fb);
        turnsTaken++;

        boolean allGreen = true;
        for (Feedback f : fb) { if (f != Feedback.GREEN) { allGreen = false; break; } }
        if (allGreen) { gameOver = true; win = true; }
        else if (turnsTaken >= MAX_TURNS) { gameOver = true; }

        notifyListeners();
        return fb;
    }

    // Start a fresh round with a new secret
    public void reset() {
        guesses.clear();
        feedbacks.clear();
        turnsTaken = 0;
        gameOver = false;
        win = false;
        pickRandomSecret();
        notifyListeners();
    }

    // ----------------------- scoring --------------------------
    // Two-pass feedback: greens first, then yellows using letter counts
    static Feedback[] evaluate(String guess, String secret) {
        int n = guess.length();
        Feedback[] out = new Feedback[n];
        int[] freq = new int[26];

        for (int i = 0; i < n; i++) {
            char c = secret.charAt(i);
            if (c >= 'A' && c <= 'Z') freq[c - 'A']++;
        }
        for (int i = 0; i < n; i++) {
            char gc = guess.charAt(i);
            if (gc == secret.charAt(i)) {
                out[i] = Feedback.GREEN;
                int idx = gc - 'A';
                if (idx >= 0 && idx < 26) freq[idx]--;
            }
        }
        for (int i = 0; i < n; i++) {
            if (out[i] == Feedback.GREEN) continue;
            int idx = guess.charAt(i) - 'A';
            if (idx >= 0 && idx < 26 && freq[idx] > 0) {
                out[i] = Feedback.YELLOW; freq[idx]--;
            } else {
                out[i] = Feedback.GRAY;
            }
        }
        return out;
    }

    // -------------------------- save/load --------------------------
    // Serialize state to a tiny text format
    public String serialize() {
        StringBuilder sb = new StringBuilder();
        sb.append("secret=").append(secret).append('\n');
        sb.append("turns=").append(turnsTaken).append('\n');
        sb.append("gameOver=").append(gameOver).append('\n');
        sb.append("win=").append(win).append('\n');
        for (int i = 0; i < guesses.size(); i++) {
            sb.append("guess").append(i).append('=').append(guesses.get(i)).append('\n');
            sb.append("fb").append(i).append('=');
            for (Feedback f : feedbacks.get(i)) sb.append(f.name().charAt(0));
            sb.append('\n');
        }
        return sb.toString();
    }

    // Restore state from serialize() output (missing fields = defaults)
    public void deserialize(String data) {
        guesses.clear();
        feedbacks.clear();
        turnsTaken = 0;
        gameOver = false;
        win = false;

        Map<String, String> map = new HashMap<>();
        for (String line : data.split("\n")) {
            int k = line.indexOf('=');
            if (k > 0) map.put(line.substring(0, k), line.substring(k + 1));
        }
        secret = norm(map.getOrDefault("secret", "HELLO"));
        turnsTaken = parseInt(map.get("turns"), 0);
        gameOver = Boolean.parseBoolean(map.getOrDefault("gameOver", "false"));
        win = Boolean.parseBoolean(map.getOrDefault("win", "false"));

        for (int i = 0; i < MAX_TURNS; i++) {
            String g = map.get("guess" + i);
            String f = map.get("fb" + i);
            if (g == null || f == null) continue;

            guesses.add(norm(g));
            Feedback[] arr = new Feedback[f.length()];
            for (int j = 0; j < f.length(); j++) {
                char c = f.charAt(j);
                arr[j] = (c == 'G') ? Feedback.GREEN : (c == 'Y') ? Feedback.YELLOW : Feedback.GRAY;
            }
            feedbacks.add(arr);
        }
        notifyListeners();
    }

    // ----------------------- internals -----------------------
    // Uppercase, strip non-letters, clamp to 5 chars
    private String norm(String s) {
        if (s == null) return "";
        String t = s.trim().toUpperCase(Locale.ROOT).replaceAll("[^A-Z]", "");
        if (t.length() > WORD_LENGTH) t = t.substring(0, WORD_LENGTH);
        return t;
    }

    // Load allowed guesses from assets/words.txt or use a small fallback
    private void loadDictionary() {
        File f = new File("assets/words.txt");
        if (f.isFile()) {
            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8))) {
                String line;
                while ((line = br.readLine()) != null) {
                    line = line.trim().toUpperCase(Locale.ROOT);
                    if (line.length() == WORD_LENGTH) dictionary.add(line);
                }
            } catch (IOException ignored) { }
        }
        if (dictionary.isEmpty()) {
            dictionary.addAll(Arrays.asList(
                "TABLE","OTHER","ABOUT","POINT","CRANE","SLATE","ROAST","ARISE",
                "LEAST","TEETH","LEVEL","SMART","PLANT","BRAVE","CLEAN","BLOOM","SWEET",
                "HEART","MUSIC","PIZZA","LLAMA","TRAIL","STARE","RATES","SHARE","RAISE",
                "ALERT","ALTER","LATER","IRATE","SOARE"
            ));
        }
    }

    // Pick a secret from the local dictionary (never from the API)
    private void pickRandomSecret() {
        List<String> list = new ArrayList<>(dictionary);
        if (list.isEmpty()) { secret = "HELLO"; return; }
        secret = list.get(new Random().nextInt(list.size()));
    }

    // Safe int parse with default
    private static int parseInt(String s, int def) {
        try { return Integer.parseInt(s); } catch (Exception e) { return def; }
    }
}
