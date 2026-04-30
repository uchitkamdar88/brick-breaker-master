# Brick Breaker Master

Brick Breaker Master is a modern Java Swing-based arcade game inspired by the classic brick breaker genre. This project focuses on smooth gameplay, clean architecture, and scalable design suitable for further enhancements.

## Features

- Smooth real-time gameplay (60 FPS using delta time)
- Modern UI with gradient rendering and anti-aliasing
- Infinite level system with increasing difficulty
- Life system (3 lives)
- Dynamic brick layout scaling with levels
- Paddle physics with angle-based reflection
- Clean and modular code structure

## Project Structure

```
BrickBreakerMaster/
│
├── src/
│   ├── Main.java
│   ├── GameGui.java
│   ├── Map.java
│   ├── GameState.java
│   ├── GameObject.java
│
├── assets/ (optional)
│   └── icon.png
│
├── README.md
```

## Requirements

- Java JDK 8 or higher
- Any Java IDE (IntelliJ IDEA, Eclipse, VS Code)

## How to Run

### Using Command Line

1. Navigate to the project directory:
   ```
   cd src
   ```

2. Compile all files:
   ```
   javac *.java
   ```

3. Run the game:
   ```
   java Main
   ```

### Using IDE

- Open the project folder
- Run `Main.java`

## Controls

- Left Arrow Key: Move paddle left
- Right Arrow Key: Move paddle right
- Enter Key: Restart game

## Gameplay Mechanics

- Break all bricks to progress to the next level
- Each level increases difficulty (more bricks + faster ball)
- Player starts with 3 lives
- Game ends when all lives are lost

## Future Improvements

- Power-up system (multi-ball, paddle expansion, slow motion)
- Sound effects and background music
- Particle effects for visual feedback
- Pause menu and settings
- High score system

## License

This project is open-source and available for personal and educational use.
