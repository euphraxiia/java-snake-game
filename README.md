# Snake Game

A classic Snake game implementation in Java with clean architecture, pixel art aesthetics, and dual input controls.

## Overview

This project is a from-scratch implementation of the classic Snake game, built with a focus on clean object-oriented design, separation of concerns, and maintainable code. The game features a retro pixel art visual style and demonstrates practical application of data structures and game development principles.

## Features

- Clean separation between game logic and rendering
- Dual input controls (keyboard and mouse/trackpad)
- Authentic pixel art aesthetic with nearest-neighbour scaling
- Collision detection (walls and self-collision)
- Score tracking and game over detection
- High score tracking with player name persistence
- Consistent game loop with fixed tick rate
- Progressive difficulty: game speed increases as score increases
- Pause functionality (spacebar during gameplay)
- Comprehensive unit test suite with high code coverage

## Architecture

The project follows clean architecture principles with clear separation of concerns:

**Core Classes:**
- `GameEngine` - Manages game state, collisions, scoring, and game loop
- `Snake` - Represents the snake using a deque data structure for efficient head/tail operations
- `Food` - Handles food positioning and spawning logic
- `Board` - Represents the game grid and boundary checking
- `Direction` - Enum for movement directions
- `HighScoreManager` - Handles high score persistence and retrieval from file

**GUI Classes:**
- `GameFrame` - Main window and application entry point
- `GamePanel` - Custom JPanel handling rendering and input
- Rendering logic is completely separate from game logic

## Controls

**Keyboard:**
- Arrow keys (↑ ↓ ← →) to change direction
- Spacebar to pause/unpause during gameplay
- Spacebar to start game from menu
- Spacebar to restart after game over

**Mouse/Trackpad:**
- Move cursor in the direction you want the snake to go
- Snake head automatically turns towards cursor position
- Illegal 180-degree turns are prevented regardless of input method

## How to Run

**Prerequisites:**
- Java JDK 21 or higher (JavaSE-21 LTS)
- Maven 3.6+ (optional, for Maven build) OR manual compilation

### Using Maven (Recommended)

**Compile the project:**
```bash
mvn clean compile
```

**Run the game:**
```bash
mvn exec:java
```

**Run tests:**
```bash
mvn test
```

**Package as JAR:**
```bash
mvn package
```

### Manual Compilation (Without Maven)

**Compilation:**
```bash
javac -d bin src/main/java/src/*.java
```

**Run the game:**
```bash
java -cp bin src.GameFrame
```

Or use the provided script:
```bash
./run.sh
```

**Run tests:**

Using Maven (recommended):
```bash
mvn test
```

Or manually with JUnit Platform Console Launcher:
```bash
# Download JUnit 5 JAR and place in lib/ directory
java -jar lib/junit-platform-console-standalone-1.x.x.jar --class-path bin --scan-class-path
```

Alternatively, if you're using an IDE like IntelliJ IDEA or Eclipse, you can run the `GameFrame` class directly from the IDE.

## Pixel Art Rendering Technique

The game achieves its authentic retro pixel art look through a specialised rendering technique:

1. **Logical Resolution:** The game operates on a small grid (64×48 logical units)
2. **Pixel Buffer:** All rendering happens on a tiny BufferedImage at that exact resolution
3. **Nearest-Neighbour Scaling:** The small image is scaled up to the window size using `VALUE_INTERPOLATION_NEAREST_NEIGHBOR`
4. **Crisp Rendering Hints:** Antialiasing is disabled on both the buffer and main graphics context to ensure sharp, clear pixels

This approach ensures pixels remain sharp and chunky rather than blurry, creating an authentic retro aesthetic. Each logical pixel becomes a large, distinct square on screen without antialiasing or interpolation artefacts. The rendering pipeline uses multiple rendering hints to guarantee crystal-clear pixel art quality.

## Design Decisions

**Snake Data Structure:**
I chose a `Deque<Point>` to represent the snake because:
- Efficient O(1) operations for adding head and removing tail
- Natural representation of snake body as a sequence
- Easy to implement growth (just skip tail removal)

**Collision Detection:**
Implemented using simple coordinate comparison:
- Wall collision: check if head coordinates exceed grid boundaries
- Self-collision: check if head position matches any body segment position
- Food collision: equality check between head and food positions

**Game Loop:**
Uses a Swing Timer with fixed delay (150ms initial, decreases to 80ms minimum) to ensure consistent game speed across different systems. The timer only updates game state when in PLAYING state and not paused.

**Dual Input:**
Both keyboard and mouse controls are supported simultaneously, with logic to prevent illegal 180-degree turns regardless of input method. Direction changes are queued and processed once per game tick.

## Testing

The project includes comprehensive unit tests covering all game logic classes. The test suite demonstrates professional software development practices and ensures correctness of critical game mechanics.

### Test Structure

Tests are organised in `src/test/java/src/` mirroring the main package structure:

- **DirectionTest.java** - Tests direction enum logic and opposite direction checking
- **BoardTest.java** - Tests boundary checking and position validation
- **SnakeTest.java** - Tests snake movement, growth, body management, and collision detection
- **FoodTest.java** - Tests food spawning logic and position validation
- **GameEngineTest.java** - Tests game state management, collisions, scoring, and direction changes

### Test Coverage

The test suite aims for 80%+ code coverage on game logic classes with 100% coverage on critical methods:

- Collision detection (walls and self-collision)
- Food spawning (valid positions only)
- Direction change validation (prevent illegal turns)
- Score calculation
- Game state transitions
- Snake movement and growth

### Test Cases Covered

**Snake Behaviour:**
- Initialisation with correct starting position and length
- Movement in all four directions
- Growth when eating food (length increases by 1)
- Body position updates after movement
- Head always at front of deque
- Tail removal when not growing
- Self-collision detection

**Game Logic:**
- Initial game state setup
- Wall collision detection (all four walls)
- Self-collision detection
- Food consumption (score increase, snake growth, new food spawn)
- Direction change validation (legal and illegal turns)
- Game over state transitions
- Score calculation accuracy

**Food Logic:**
- Spawning in valid grid positions
- No spawning on snake body
- Random position generation
- Respawn after consumption

**Board Logic:**
- Initialisation with correct dimensions
- Boundary checking for all edge cases
- Position validation
- Grid coordinate system

**Edge Cases:**
- Snake at maximum length
- Food spawning when grid is nearly full
- Rapid direction changes
- Immediate collision scenarios
- Game state after collisions

### Running Tests

To run the complete test suite, ensure JUnit 5 is available and execute:

```bash
javac -d bin -cp lib/junit-platform-console-standalone-1.x.x.jar src/main/java/src/*.java src/test/java/src/*.java
java -jar lib/junit-platform-console-standalone-1.x.x.jar --class-path bin --scan-class-path
```

Or use your IDE's built-in test runner for JUnit 5.

## What This Project Demonstrates

- **Data Structures:** Practical use of deque/linked list for snake representation
- **OOP Design:** Clean class responsibilities and separation of concerns
- **Game Development:** State management, game loops, collision detection
- **Java Swing:** Custom rendering, input handling, double buffering
- **File I/O:** Persistent data storage and retrieval for high scores
- **User Input:** Name input handling and validation
- **Testing:** Comprehensive unit tests for game logic with high coverage
- **Software Architecture:** Maintainable, extensible code structure
- **Professional Practices:** Test-driven development, clean code principles

## High Score System

The game includes a comprehensive high score tracking system with persistent storage:

**Player Name Input:**
- When the game starts, players are prompted to enter their name
- The name is used for high score tracking and display
- Defaults to "Player" if no name is entered

**High Score Tracking:**
- High scores are automatically saved to `highscore.txt` in the game directory
- File format: `score,playerName` (e.g., `47,Boitumelo`)
- High score persists across game sessions
- Automatically updates when a new high score is achieved

**High Score Display:**
- During gameplay: Shows current score and high score with player name in the top-left corner
- Game over screen: Displays final score and high score information
- New high score celebration: Special screen shown when player achieves a new record

**File Management:**
- High score file is created automatically if it doesn't exist
- Handles file I/O errors gracefully
- Loads high score on game startup

## Possible Extensions

- Power-ups (speed boost, invincibility, extra points)
- Obstacles or maze-like levels
- Multiple difficulty levels with varying speeds
- Sound effects and background music
- Multiplayer mode (two snakes)
- Different game modes (timed challenge, survival mode)
- Custom themes with different colour palettes
- High score leaderboard (top 10 scores)

## Colour Palette

- Background: Black (#000000)
- Snake Body: Neon Green (#00FF00)
- Snake Head: Light Green (#00C800)
- Food: Bright Red (#FF0000)
- UI Text: White (#FFFFFF) or Cyan (#00FFFF)
- High Score Text: Gold (#FFD700)
- Decorative Elements: Pink, Purple, and Cyan accents

## Code Quality

The project follows these principles:

- **Single Responsibility Principle:** Each class has one clear purpose
- **Separation of Concerns:** Game logic completely independent of rendering
- **Clean Code:** Well-organised structure, minimal comments (one line maximum)
- **Object-Oriented Design:** Proper use of encapsulation, polymorphism, and abstraction
- **Maintainability:** Easy to extend with new features or modify existing behaviour
- **Testability:** Game logic classes are easily testable without GUI dependencies

## Technical Implementation Details

### Rendering Pipeline

1. Create small `BufferedImage` (64x48 pixels) at exact logical resolution
2. Get Graphics2D context from buffer
3. Disable antialiasing and text antialiasing on buffer
4. Set nearest-neighbour interpolation on buffer for crisp rendering
5. Render all game elements to buffer with solid colours
6. Dispose buffer graphics context
7. Set NEAREST_NEIGHBOR interpolation hint on main graphics
8. Disable antialiasing on main graphics context
9. Draw scaled buffer to screen with perfect pixel scaling

### Input Handling

- **Keyboard:** `KeyListener` interface with `keyPressed()` handling arrow keys and spacebar
- **Mouse:** `MouseMotionListener` interface with `mouseMoved()` calculating direction from cursor position relative to snake head
- Both input methods prevent illegal direction changes through the same validation mechanism

### State Management

- Game state managed by `GameEngine.GameState` enum
- State transitions: MENU → PLAYING → GAME_OVER → (restart) → PLAYING
- Each state has distinct rendering logic in `GamePanel`
- Update logic only processes when in PLAYING state

## Licence

This project is for educational purposes and portfolio demonstration.

---

*This project was built to demonstrate understanding of data structures, game development principles, clean software architecture, and comprehensive testing practices.*
