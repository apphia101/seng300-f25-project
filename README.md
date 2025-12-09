# Online Multiplayer Board Game Platform (OMG)
**SENG 300 – Fall 2025**  
Repository: `seng300-f25-project`

## 1. Project Overview

This project implements a prototype **online multiplayer board game platform (OMG)**.  
The platform lets users:

- Log in / register and manage a basic profile
- Join or create multiplayer matches
- Play turn-based board games through a JavaFX GUI
- Be matched against other players through a simple matchmaking system
- View basic statistics / leaderboard information

The system is designed with **stubs** for networking and database integration (no real remote server or DB is used), as required by the course project specification.

---

## 2. Game Objectives



The platform currently supports the following games:

### Chess ♔ ♚
- Two-player, turn-based game.
- Objective: Checkmate the opponent’s king by placing it under attack with no legal escape moves.
- Core rules implemented:
    - Legal movement for all pieces
    - Turn-based movement (White → Black → White → …)
    - Basic check / checkmate detection (as implemented by our team)

### Go ⚫ ⚪
- Two-player territory control game.
- Objective: Control more territory on the board than your opponent.
- Core rules implemented:
    - Placing stones on an empty intersection
    - Capturing groups of stones with no remaining liberties
    - Ending the game after consecutive passes and computing territory

### Tic-Tac-Toe ❌ ⭕
- Two-player, 3x3 grid game.
- Objective: Place three of your marks in a row (horizontally, vertically, or diagonally).
- Implemented as a lightweight game to validate core platform functionality.

---

## 3. Technologies & Requirements

- **Language:** Java
- **Build Tool:** Maven
- **GUI:** JavaFX 21.0.1
- **Testing:**
    - JUnit 5 (`junit-jupiter-engine:5.14.0`)
    - Mockito (`mockito-core:5.20.0`)
    - JUnit 4 (`junit:4.13.1`) – for simple tests

---

## 4. How to Build and Run

You can run the project either via **IntelliJ** or from the **command line** using Maven.

### 4.1. Clone the Repository

```bash
git clone https://gitlab.cpsc.ucalgary.ca/ryan.nguyen3/seng300-f25-project.git
cd seng300-f25-project
```

### 4.2. Import into IntelliJ IDEA
1. Open IntelliJ IDEA.
2. Choose Open and select the seng300-f25-project folder.
3. IntelliJ should detect it as a Maven project and download dependencies automatically.
4. Make sure the Project SDK is set to a compatible JDK (22 or 23).

### 4.3. Run from Command Line with Maven
The ```javafx-maven-plugin``` is configured in ```pom.xml```, so you can run:

```bash
mvn clean javafx:run
```

### 4.3. Install Maven (Command Line Installation)
If your terminal shows mvn: command not found, install Maven first using one of the following methods:

macOS (Homebrew)
```bash
brew update
brew install maven
```

Windows (Chocolatey)
```bash
choco update
choco install maven
```

Linux (Debian/Ubuntu)
```bash
sudo apt update
sudo apt install maven
```
Verify:
```bash
mvn -v
```


---

## 5. Running Tests
We use JUnit and Mockito for unit testing. Tests are under the standard Maven test directory:
- ```src/test/java/...```
  To run all tests:

```bash
mvn clean test
```

You can also run individual tests from IntelliJ by right-clicking on a test class or method and selecting Run….

---

## 6. Project Structure

The project follows a layered, modular design that separates **core game logic**, **networking/matchmaking**, **authentication**, and **GUI**.\
Typical high-level structure:

```text
src/
├─ main/
│  ├─ java/
│  │  ├─ auth/                               # Authentication + User model
│  │  │  ├─ AuthenticationSystem.java
│  │  │  └─ User.java
│  │  │
│  │  ├─ Controllers/                        # JavaFX controllers + entry point
│  │  │  ├─ ChessPageController.java
│  │  │  ├─ GoController.java
│  │  │  ├─ LeaderboardController.java
│  │  │  ├─ LoginController.java
│  │  │  ├─ Main.java                        # JavaFX Application entry point
│  │  │  ├─ MPController.java
│  │  │  ├─ ProfileController.java
│  │  │  ├─ TicTacToeController.java
│  │  │  └─ UserSession.java                 # Stores logged-in user session
│  │  │
│  │  ├─ core_logic/                         # Shared core game logic
│  │  │  ├─ Board.java
│  │  │  ├─ BoardCell.java
│  │  │  ├─ Game.java                         # Game interface
│  │  │  ├─ Main.java                         # Core-logic entry
│  │  │  ├─ Move.java
│  │  │  ├─ Piece.java
│  │  │  ├─ Player.java
│  │  │  ├─ Position.java
│  │  │  └─ Rank.java
│  │  │
│  │  ├─ games/                              # Game-specific implementations
│  │  │  ├─ chess/                           # Chess game logic
│  │  │  ├─ go/                              # Go game logic
│  │  │  ├─ tictactoe/                       # TicTacToe logic
│  │  │  ├─ GameLibrary.java                 # Factory for game selection
│  │  │  └─ PieceColour.java                 # Colour enum shared by games
│  │  │
│  │  ├─ leaderboard/
│  │  │  ├─ Leaderboard.java                 # Tracking player wins/losses
│  │  │  └─ MatchmakingSystem.java           # Match creation / pairing logic
│  │  │
│  │  └─ network/                            # Networking / server stubs
│  │     ├─ Client.java
│  │     ├─ ClentState.java          
│  │     ├─ Database.java                    # In-memory data store
│  │     ├─ GameServer.java                  # Session + coordination manager
│  │     ├─ GameSession.java                 # Represents a running game
│  │     ├─ Listeners.java                   # Event/observer hooks
│  │     └─ ServerResponse.java
│  │  
│  └─ resources/                             # Any icons and board assets
│     └─ ...
│
└─ test/
   └─ java/
      └─ ...                                 # JUnit + Mockito tests

```

Additional project files:
- ```team.md``` – Team members, names, UCIDs.
- ```All_Class_Diagrams.png``` – High-level class diagram.
- ```use_case_descriptions.pdf``` – Use case diagram and descriptions.
- ```git_log.csv``` – Exported git log for contribution tracking.
- ```gitlab_link.txt``` – Link to the GitLab repository.
- ```changes_made.pdf``` - Summary of peer feedback and implemented changes.
- ```SENG-300_Development_Strategy.pdf``` - Team’s development workflow.
- ```SENG-300_Team_Contract``` - Team agreement and roles.

---

## 7. How the Platform Works (High Level)
### Multiplayer & Matchmaking
- ```GameServer``` manages:
    - Connected clients
    - Active GameSession instances
- ```MatchmakingSystem```:
    - Receives match requests
    - Pairs players based on simple criteria
- ```Leaderboard```:
    - Stores win/loss statistics and can be queried to show top players.

> Note: Networking and database communication are simulated via in-memory stubs. There is no real remote server or persistent storage in this prototype.

### Authentication & Profiles
- ```AuthenticationSystem```:
    - Handles registration and login.
    - Validates credentials, checks for duplicate usernames
- ```Database``` holds:
    - User records (username, password)
    - Player statistics.

### GUI (JavaFX)

- The GUI is built using JavaFX and FXML, with controllers for each major screen:
    - **Login Screen** (`LoginController`)
    - **Main Menu / Lobby** (`Main`)
    - **Profile Page** (`ProfileController`)
    - **Leaderboard Page** (`LeaderboardController`)
    - **Matchmaking / Multiplayer Menu** (`MPController`)
    - **Game Screens:**
        - Chess (`ChessPageController`)
        - Go (`GoController`)
        - Tic-Tac-Toe (`TicTacToeController`)
    - `Controllers.Main` serves as the JavaFX application entry point and loads the initial scene.

---

## 8. Limitations & Future Work
- No real networking or hosting – all gameplay is local / simulated.
- No persistent **database** – all user data and stats live only in memory for the duration of the run.
- Limited **error handling** and resilience against invalid inputs.
- Spectator mode, advanced chat, and large-scale matchmaking can be extended in future iterations.

Potential future improvements:
- Spectator mode.
- Replace in-memory ```Database with``` a real DB layer.
- Implement actual client–server networking.
- Enhanced AI opponents and add more games.
- Improve visual design and animations in the JavaFX GUI.

---

## 9. How to Contact / Credits
- Course: **SENG 300 – Introduction to Software Engineering**
- Project: **Online Multiplayer Board Game Platform (OMG)**
- Team: Listed in ```team.md``` in the repository.