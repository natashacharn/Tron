# Tron Light-Cycle Battle

A two-player, top-down arcade Light-Cycle game built in **Java Swing** and **Java AWT** with persistent **MySQL** highscore tracking.

## Features

- **Two-Player Local Multiplayer:** Real-time grid-based movement where each cycle leaves behind a solid light trace.
- **Custom Match Setup:** Enter unique player names, pick custom neon light-trace colors, view rules/controls, and select from 10 predefined arena maps before starting.
- **10 File-Based Arena Levels:** Loads `30x40` grid layouts (`levels/level1.txt` – `levels/level10.txt`) featuring distinct obstacle patterns and player spawn points.
- **Procedural 2D Graphics:** Custom vector rendering via `Graphics2D` for light-cycle heads, glowing trails, arena walls, and a 3-second pre-round countdown overlay.
- **Persistent MySQL Highscores:** Automatically records round wins in a `highscores` table and displays a Top 10 leaderboard dialog.
- **Full Menu & Dialog Controls:** Includes options to start a new match, restart the current level, switch levels mid-session or post-game, inspect rules/controls, and confirm before exiting.

## Controls

| Player | Move Up | Move Down | Move Left | Move Right |
| :--- | :---: | :---: | :---: | :---: |
| **Player 1** | `W` | `S` | `A` | `D` |
| **Player 2** | `↑` (Up Arrow) | `↓` (Down Arrow) | `←` (Left Arrow) | `→` (Right Arrow) |

> **Rule Note:** Players cannot reverse 180° directly into their own neck. Colliding with arena boundaries, internal obstacles (`#`), your own trail, or your opponent's trail eliminates your cycle.

## Project Structure

```text
Tron/
├── levels/
│   ├── level1.txt ... level10.txt   # 30x40 grid map definitions (# = wall, 1 = P1 spawn, 2 = P2 spawn)
├── lib/
│   └── mysql-connector-j-*.jar      # MySQL Connector/J JDBC driver
└── src/tron/
    ├── Main.java                    # Application entry point (or Tron.java)
    ├── TronFrame.java               # Main JFrame window, menu bar, and exit confirmation
    ├── GamePanel.java               # Core game loop, key handling, collision checks, and Graphics2D rendering
    ├── Player.java                  # Player state, direction buffering, and light-trace coordinates
    ├── Direction.java               # Cardinal direction enum with opposite-direction validation
    ├── Level.java                   # Level file parser and wall/boundary collision queries
    ├── DatabaseManager.java         # JDBC connection, table initialization, win updates, and Top 10 queries
    ├── SetupDialog.java             # Pre-match rules banner and player/color/level configuration
    └── HighscoreDialog.java         # Modal JTable displaying the Top 10 players by wins
