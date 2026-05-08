# CS 151 Project 3 — Game Manager
### CS 151-06 | Spring 2026 | San Jose State University

---

## Overview

This project is a **JavaFX Game Manager** that hosts two fully playable games — **Blackjack** and **Snake** — with persistent user accounts and high score tracking across sessions.

Key features:
- User login and account creation with encrypted password storage
- High score leaderboard for both games, stored in a single `high_scores.txt` file
- Fully playable Blackjack with 1 human player, 2 automated players, and 1 dealer
- Save and load Blackjack game state via an encrypted save string
- Fully playable Snake game with real-time scoring, pause, and game over handling
- Persistent toolbar that remains visible across all scenes
- Background music for both games (extra credit)
- Symmetric encryption for save states and user accounts (extra credit)

---

## Design

### Package Structure

```
cs151.project3
├── app/                  # Application entry, scene routing, login, main menu, toolbar
│   ├── MainApp.java
│   ├── AppState.java
│   ├── SceneRouter.java
│   ├── LoginView.java
│   ├── MainMenuView.java
│   ├── ToolbarView.java
│   └── EmptyGameView.java
│
├── blackjack/
│   ├── controller/       # BlackjackGameController — wires view to engine
│   ├── logic/            # BlackjackEngine — pure game logic, no JavaFX
│   ├── model/            # Card, Player, HumanPlayer, ComputerPlayer, Dealer,
│   │                     # Bettable, PlayerState, Rank, Suit
│   ├── persistence/      # BlackjackSaveCodec, BlackjackSaveManager,
│   │                     # DecodedBlackjackState
│   └── view/             # BlackjackGameView, BlackjackMenuView, PlayerPane, CardView
│
├── snake/
│   ├── controller/       # SnakeGameController
│   ├── interfaces/       # Updatable, Collidable
│   ├── logic/            # SnakeEngine — pure game logic, no JavaFX
│   ├── model/            # Snake, Food, Wall, Position, Direction
│   └── view/             # GameView, BoardView
│
├── manager/
│   ├── model/            # ScoreEntry, User
│   └── service/          # HighScoreService, AuthService
│
├── persistence/          # Legacy file utilities (FileManager, ScoreEntry)
│
└── utils/                # AudioManager, EncryptionUtils, JsonUtils
```

### Key Design Decisions

**1. Separation of Logic and UI**
Every game follows a strict separation between the engine (pure Java logic) and the view (JavaFX rendering). `BlackjackEngine` and `SnakeEngine` contain no JavaFX imports. This makes the logic independently testable and keeps controllers concise.

**2. Encryption (Extra Credit)**
A shared `EncryptionUtils` class in the `utils` package provides a symmetric cipher used across the application. User passwords in `user_accounts.txt`, Blackjack save state strings, and high score entries in `high_scores.txt` are all encrypted before being written to disk. This means raw card values like "Queen of Hearts" and plaintext passwords are never readable in the files.

**3. Centralized Scene Routing**
`SceneRouter` acts as the single source of truth for navigation. It holds the current logged-in user and handles all scene transitions. This ensures the toolbar persists across every scene without being re-created.

**4. High Score Architecture**
`HighScoreService` handles all reading and writing to `high_scores.txt`. It is called directly from `BlackjackGameController` at the end of each round and from `SnakeEngine` on game over. The service only updates a score if it beats the user's existing best, keeping one entry per user per game.

**5. Save State Design**
Blackjack save states encode every relevant piece of game state — player hands, money, current bets, whose turn it is, and the remaining deck — into a single copyable string. The codec uses keyword delimiters (`CURRENT=`, `DECK=`, `PLAYER=`) and defensively re-inserts newlines on decode to handle clipboard copy/paste behavior across platforms. The final string is then encrypted before being shown to the user.

**6. Inheritance and Polymorphism**
- Blackjack: `Player` is the base class. `HumanPlayer`, `ComputerPlayer`, and `Dealer` extend it. `Bettable` is an interface implemented by `HumanPlayer` and `ComputerPlayer`.
- Snake: `Updatable` and `Collidable` are interfaces implemented by the engine and model classes.

---

## Installation Instructions

### Requirements
- Java JDK 17 or higher

### How to Run (Recommended)
This project includes a Maven wrapper so **no Maven installation is required**.

From the project root directory (where `pom.xml` is located):

**macOS / Linux**
```bash
./mvnw clean javafx:run
```

**Windows**
```bash
mvnw.cmd clean javafx:run
```

On the first run, Maven and all dependencies will be downloaded automatically.

### Alternative (If Maven is Already Installed)
```bash
mvn clean javafx:run
```

### Notes
- JavaFX dependencies are managed automatically by Maven — no manual JavaFX SDK setup required.
- Verify Java is installed before running:
```bash
java -version
```

---

## Running Unit Tests

The project uses **JUnit 5** for unit testing. All tests live under `src/test/java/`.

### Run all tests

**macOS / Linux**
```bash
./mvnw test
```

**Windows**
```bash
mvnw.cmd test
```

### What you should see

```
[INFO] Tests run: 22, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

### Test Coverage

| Test Class | Tests | What it covers |
|---|---|---|
| `HighScoreServiceTest` | 9 | File persistence, sorting, top scores |
| `ScoreEntryTest` | 3 | Model correctness |
| `CardTest` | 2 | Card properties and values |
| `PlayerHandValueTest` | 4 | Hand value calculation, ace handling |
| `HumanPlayerBetTest` | 6 | Betting logic, win/lose/push |
| `DealerTest` | 2 | Dealer decision logic |
| `BlackjackEngineRoundTest` | 3 | Round initialization and dealing |
| `BlackjackEngineTurnTest` | 3 | Turn progression and validation |
| `BlackjackEngineSettlementTest` | 4 | Outcome and payout logic |
| `BlackjackSaveCodecTest` | 4 | Save/load encoding and decoding |
| `SnakeTest` | 2 | Snake model behavior |
| `SnakeEngineTest` | 2 | Game loop logic |
| `GameViewTest` | 6 | Snake UI rendering |
| **Total** | **50** | |

---

---

## Usage

### Login / Create Account
- On launch, choose **Log In** or **Create Account**
- Credentials are saved to `user_accounts.txt` (encrypted)
- Previously created accounts and their high scores persist across sessions

### Main Menu
- After logging in, the main menu shows:
  - **Left panel:** Top 5 high scores for Blackjack and Snake, sorted highest to lowest
  - **Right panel:** Buttons to launch Blackjack, Snake, or two placeholder game slots
- The **toolbar** at the top persists across all scenes with a **Main Menu** button

### Blackjack
1. Click **Play Blackjack** from the main menu
2. Choose **Start New Game** or **Load Saved Game**
3. Place your bet using the text input, then click **Place Bet**
4. Use **Hit** to draw a card or **Stand** to hold
5. Bots and the dealer play automatically after your turn
6. To save your game, click **Save Game** — copy the string that appears
7. To load, click **Load Saved Game** from the Blackjack menu and paste the string

### Snake
1. Click **Play Snake Game** from the main menu
2. Use **arrow keys** to control the snake's direction
3. Press **Escape** to pause or resume
4. Collect food to grow and increase your score
5. The game ends when the snake hits a wall or itself
6. Click **Restart** to play again

---

## Contributions

| Team Member | Area of Ownership |
|---|---|
| **Thao Huynh** | Blackjack UI (PlayerPane, CardView, BlackjackGameView, BlackjackMenuView), BlackjackGameController wiring, Save/Load dialog and bug fixes, High Score system (HighScoreService, ScoreEntry), Main menu redesign with two-column layout, Unit tests for manager classes |
| **Jhomar Luna** | Blackjack engine and model (BlackjackEngine, Card, Player hierarchy, Deck), Save state codec (BlackjackSaveCodec, BlackjackSaveManager), Animated bot turns and resume-on-load logic, Audio integration in Blackjack (AudioManager wiring), Applied encryption to Blackjack save strings, Soft-17 dealer logic |
| **Kevin Tran** | Snake game engine and model (SnakeEngine, Snake, Food, Wall, Position), Snake game pause overlay, Updatable Snake scoring, Wall Collisions, Snake game view (GameView) - Snake Game UI (Colored walls, Red Color Animation among Game Over, Light + Dark Mode toggle,  Snake controller (SnakeGameController), Login and authentication (AuthService, User, LoginView), User account creation, Main Menu Game buttons to Snake game and blackjack, Toolbar and scene infrastructure (ToolbarView, AppState), Encryption utility - Symmetric Key Encryption (EncryptionUtils), Save State, Audio support (AudioManager + Snake Game music), Unit tests for Snake (SnakeTest, SnakeEngineTest, GameViewTest) |
| **Zahid Khan** | Snake UI improvements and bug fixes, Empty game view placeholders (EmptyGameView for Game 3 / Game 4), Snake game polish |

### Video Demo
> 📹 ** https://www.youtube.com/watch?v=6oV2d6XF_fk&t=432s **

---

## Extra Credit

- ✅ **Music (3 pts):** Background music added for both Blackjack and Snake using locally stored `.mp3` files via `AudioManager`
- ✅ **Encryption (3 pts):** Symmetric cipher in `EncryptionUtils` applied to `user_accounts.txt` passwords, `high_scores.txt` entries, and Blackjack save state strings
