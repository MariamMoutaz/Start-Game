Snake Game | Start the Game

A snake game design built using Java Swing.

--- What Makes It Special

Instead of the basic square-to-square movement, Start the Game is designed for a modern and responsive gameplay experience:

Smooth Movement: The snake doesn't move abruptly from square to square. The display runs in a separate loop at 60 frames per second, independent of the game's logic cycle, ensuring smooth movement.

Combo System: Eating quickly multiplies your score up to 9 times.

Surprise Events: Extra gold stars appear intermittently for a limited time, awarding you valuable bonus points.

Stunning Visual Effects:
Neon Explosion: Neon lights explode every time you eat.

Shock Reaction: Collision with walls or your own body causes the entire screen to shake and flash with a crimson light.

Save High Scores: Your best performance is saved between gameplay sessions.

Controls:

Arrow Keys: Change the direction of movement.

Spacebar: Start/Restart Game

P: Pause/Resume

---
Game Structure

The project is lightweight and consists of two main components:

App.java: The entry point. It handles window creation, lifecycle management, and game panel operation.

SnakeGame.java: The game engine. This program manages state logic, motion physics, color palettes, and all visual effects such as particles and screen vibration.

Tip: Want a different look? You can easily switch from the cyberpunk purple/cyan theme by modifying the panel constants at the top of the SnakeGame.java file.

--- Prerequisites

Java 17 or later is required, as the code relies on modern Java features such as switch expressions and registers.

Compilation and Operation

Open the command prompt in the project folder and execute the following commands:
Bash
Compile source files
javac
SnakeGame.java
App.java

Run the application
Java application
---
