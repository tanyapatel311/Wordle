# Wordle Remake (with Swing)

## Developer
-Tanya Patel

## DEMO VIDEO
https://youtu.be/aIYu9iKVlmo

## How to Run
1. Clone repository: 
2. Open in preferred IDE. Ensure **Java 21 (JDK)** is selected as the project SDK.
4. Run `Main.java` (make sure you use the dropdown and click "Run Java")

## Features Implemented
- 6×5 Wordle gameplay (green/yellow/gray feedback per letter)
- Local secret word from `assets/words.txt`
- Guess validation online dictionary API (`DictionaryClient`)
- On-screen keyboard that aggregates letter status across guesses
- Save/Load game state (plaintext), Reset
- Clean MVC architecture

## Controls
- Type a 5-letter word → **Enter** or click **Submit**
- **File → Save...** to write a save file
- **File → Load...** to restore a saved game
- **File → Reset** to start a new round
- **File → Quit** to exit

## Known Issues
- If the online dictionary service is unavailable, words not in `assets/words.txt` are rejected.
- Run path matters: the model looks for `assets/words.txt` relative to the project root.

## External Libraries
- Java Standard Library + Swing only.