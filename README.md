# Pac-Man Game in Java
A desktop Pac-Man clone built in Java Swing, featuring a classic tile-based maze, keyboard controls, ghosts with simple AI, scoring, lives, pause, and game-over handling.

# Features
Classic Pac-Man grid rendered with a tile map using custom images for walls, Pac-Man, and ghosts.

Ghosts move automatically with randomized directions and simple collision logic against walls and the player.

Score system with food pellets, life tracking, and game-over screen with restart and quit options.

Fullscreen main menu with Pac-Man–themed background, centered UI, and Play/Quit buttons.

In-game pause menu with overlay text and controls (resume, quit).

# Tech Stack
Language: Java

GUI Framework: Swing (JFrame, JPanel, CardLayout, Timer, KeyListener)

Rendering: Custom painting with Graphics2D, scaling to fit screen resolution.

# Game Controls
Arrow Keys: Move Pac-Man (Up, Down, Left, Right).

ESC: Pause / Resume game.

Q: Quit (from pause or game over screen).

ENTER: Restart after game over.

# Project Structure
You can adapt this section to your actual package layout:

text
src/
├─ App.java                 # Entry point, main menu, fullscreen window
├─ PacMan.java              # Game logic, rendering, input handling
├─ wall.png
├─ pacmanUp.png
├─ pacmanDown.png
├─ pacmanLeft.png
├─ pacmanRight.png
├─ blueGhost.png
├─ orangeGhost.png
├─ pinkGhost.png
└─ redGhost.png
Update the paths inside PacMan if your resource folder structure differs.

# How to Run
Ensure you have Java 8+ installed.

Clone the repository:
git clone https://github.com/your-username/pacman-java.git
cd pacman-java

Compile the sources:
javac -d out src/*.java
Run the game:

java -cp out App
If you use an IDE (IntelliJ, Eclipse, NetBeans), create a project, add the src folder, mark image folder as resources, and set App as the main class.

# Implementation Details
The board is defined by a string tile map, where characters represent walls, empty spaces, Pac-Man start position, ghost spawn positions, and food pellets.

Each entity (Pac-Man, ghosts, walls, food) is represented by a Block object with position, size, and optional image.

Game updates run on a Swing Timer, which calls actionPerformed to update movement and repaint the board.

Collision detection is handled with axis-aligned bounding box checks between Block instances.

# Possible Improvements
Add power pellets and frightened ghost mode.

Implement accurate ghost AI behavior (chase, scatter modes).

Sound effects and background music.

High-score saving to a file or database.

Settings menu (change speed, windowed/fullscreen toggle).

# License
Specify your license here, for example:

MIT License

Copyright (c) 2025 jishnu vardhan kancharla
