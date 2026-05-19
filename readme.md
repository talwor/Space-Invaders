
A Java-based Space Invaders clone built with JavaFX, implementing several classic Gang of Four design patterns.

## Requirements

- Java 17+
- Gradle (wrapper included)

## Running the Game

```bash
./gradlew run
```

The game launches in easy mode by default. To change difficulty, edit `App.java` and swap the config path:

```java
// Options: config_easy.json | config_medium.json | config_hard.json
GameEngine model = new GameEngine("src/main/resources/config_easy.json");
```

## Controls

| Key | Action |
|-----|--------|
| `←` | Move left |
| `→` | Move right |
| `Space` | Shoot (rate-limited) |

## Project Structure

```
src/main/
├── java/invaders/
│   ├── App.java                  # Entry point
│   ├── ConfigReader.java         # JSON config parser
│   ├── builder/                  # Builder pattern — constructs Enemies & Bunkers
│   ├── engine/                   # Game loop, window, keyboard input
│   ├── entities/                 # Player, background, renderable views
│   ├── factory/                  # Factory pattern — creates Projectiles
│   ├── gameobject/               # Enemy, Bunker, GameObject interface
│   ├── physics/                  # Collision, movement, 2D vectors
│   ├── rendering/                # Renderable interface, Animator, Animation
│   ├── state/                    # State pattern — Bunker health states
│   └── strategy/                 # Strategy pattern — projectile movement
└── resources/
    ├── config_easy.json
    ├── config_medium.json
    ├── config_hard.json
    └── *.png / *.wav             # Sprites and sound effects
```

## Design Patterns

**Builder** (`builder/`) — `Director` orchestrates `BunkerBuilder` and `EnemyBuilder` to assemble game objects step-by-step from JSON config data, keeping construction logic separate from the objects themselves.

**Factory** (`factory/`) — `PlayerProjectileFactory` and `EnemyProjectileFactory` both implement `ProjectileFactory`, allowing projectile creation to vary by source without changing the calling code.

**State** (`state/`) — Bunkers cycle through three health states (`GreenState` → `YellowState` → `RedState`), each swapping the sprite and transitioning to the next state on hit.

**Strategy** (`strategy/`) — Enemy projectiles use interchangeable movement strategies (`SlowProjectileStrategy`, `NormalProjectileStrategy`, `FastProjectileStrategy`) assigned at construction time via the config file.

## Configuration

Each difficulty JSON file configures the game window, player, bunkers, and enemies. Enemy projectile behaviour is set per-enemy via the `"projectile"` field:

```json
{
  "Game":    { "size": { "x": 600, "y": 800 } },
  "Player":  { "speed": 1, "lives": 3, "position": { "x": 300, "y": 750 } },
  "Bunkers": [ { "position": { "x": 100, "y": 700 }, "size": { "x": 100, "y": 25 } } ],
  "Enemies": [
    { "position": { "x": 100, "y": 100 }, "projectile": "slow_straight" },
    { "position": { "x": 500, "y": 100 }, "projectile": "fast_straight" }
  ]
}
```

Supported projectile types: `slow_straight`, `fast_straight` (normal speed inferred from builder logic).

## Dependencies

| Library | Version | Purpose |
|---------|---------|---------|
| JavaFX | 17.0.2 | Rendering & input |
| json-simple | 1.1.1 | JSON config parsing |
| JUnit Jupiter | 5.8.1 | Unit testing |
