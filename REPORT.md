# Project Report

## Design Decisions

### Architecture
- **Model (`model/WordleModel`)**
  - Holds all game state (secret, guesses, per-letter feedback, turn count, win/lose).
  - Implements rules: input normalization, API validation, two-pass feedback, serialize/deserialize.
  - Emits change events via `util.ObservableModel` → `util.ModelListener`. No Swing imports.
- **View (`view/WordleFrame`, `BoardPanel`, `KeyboardPanel`)**
  - Renders the board grid, live typing row, on-screen keyboard, and status text.
  - Listens to model updates and repaints. Makes no game decisions.
- **Controller (`control/WordleController`)**
  - Thin routing layer from UI events to model methods (submit/reset) and IO helpers.
- **IO (`io/GameSaver`, `io/GameLoader`)**
  - Plaintext save/load to keep persistence out of the model and controller.
- **Abstractions**
  - `dictionary/DictionaryClient` interface decouples word validation from any specific HTTP API (`DictionaryApiDevClient` is a swappable implementation).
- **Why Swing vs JavaFX**
  - Zero module setup; trivial to run in common IDEs; `Graphics2D` is sufficient for a 2D board/keyboard.

### Data Structures
- `Set<String>` for the dictionary (uppercase five-letter words) → O(1) membership checks.
- `List<String>` for guesses, paired with `List<Feedback[]>` for per-letter results.
- `Feedback` enum (`GREEN`, `YELLOW`, `GRAY`) for compact, clear scoring.
- Save format: small key/value plaintext for easy debugging and portability.

### Algorithms
- **Word Validation**
  - Normalize to A–Z uppercase; must be length 5.
  - Any network error → treated as “invalid now” (game stays responsive).
  - Complexity: O(1) local; network cost if API is consulted.
- **Feedback (Wordle scoring)**
  - Two-pass, frequency-aware:
    - Pass 1: mark **GREEN** for exact matches; decrement secret letter counts.
    - Pass 2: remaining letters become **YELLOW** if count > 0, else **GRAY**.
  - Complexity: O(n) per guess (n = 5).
- **Secret Selection**
  - Always from local `assets/words.txt` (or built-in fallback if missing). No network dependency.

## Challenges Faced
1. **JDK mismatch in IDE leading to `UnsupportedClassVersionError`**
   - **Solution:** Standardized on **Java 21** for compile/run, cleaned VS Code/IDE caches, and verified PATH/JAVA_HOME.
2. **Input glitches (direction/clamping) and inconsistent submission**
   - **Solution:** Forced left-to-right input, sanitized to A–Z uppercase, clamped to 5 chars, and enabled submit only when length == 5.
3. **Online dictionary reliability/latency**
   - **Solution:** Secrets are always local; API used only for guesses. On failure, guesses fall back to “invalid” without breaking the loop.

## What We Learned
- Enforcing MVC in Swing keeps UI and rules cleanly separated.
- A tiny observer pattern is enough to synchronize multiple views.
- The two-pass frequency method is simple, fast, and handles duplicate letters correctly.

## If We Had More Time
- Add a stats screen (games played, win %, guess distribution, streak).
- Implement “Hard Mode” (must use revealed letters/positions).
- Improve accessibility (high-contrast palette and non-color markers).
- Split `answers.txt` vs `allowed.txt` for finer curation.
- Daily seed mode for a shared puzzle; package as a runnable JAR.
- pick secrets from a random word API instead words.txt
