# ShalkerAirDefense

Anti-air defense system for Minecraft. Spawns stationary Shulkers that automatically detect and eliminate Phantoms within a 96-block radius.

![ShalkerAirDefense in action](https://raw.githubusercontent.com/DarkichJs/ShalkerAirDefense/master/screen.jpg)

---

## How It Works

```
    Phantom detected!
        |
   [ PVO Shulker ]
        |
   Bullet launches upward
        |
   Homes in on target
        |
   Red firework on hit
```

The Shulker acts as an automated turret:
1. Scans for Phantoms every second within **96 blocks**
2. Fires a homing bullet that **launches upward** first (clears nearby walls)
3. Bullet accelerates toward the Phantom at **5x vanilla speed**
4. On hit — **red firework explosion**
5. Completely ignores players and all other mobs

---

## Commands

```
/shalkerpvo spawn          — Place a PVO Shulker at your position
/shalkerpvo list           — Show all active PVO Shulkers with coordinates
/shalkerpvo kill x y z     — Remove a specific Shulker by coordinates
/shalkerpvo kill           — Interactive selection from active Shulkers
```

All commands support **tab-completion**.

---

## Features

| Feature | Details |
|---|---|
| Target | Phantoms only |
| Range | 96 blocks |
| Bullet speed | ~5x vanilla |
| Launch phase | Flies upward for 0.5s before homing |
| Hit effect | Red firework explosion (BALL_LARGE) |
| Sound | Completely silent |
| Teleport | Disabled — stays in place |
| Drops | None (no loot, no XP) |
| Color | Red |

---

## Permissions

| Permission | Default | Description |
|---|---|---|
| `shalkerpvo.use` | OP | Access to all commands |

---

## Installation

1. Download `ShalkerPVO-1.0.0.jar` from [Releases](../../releases)
2. Drop into your server's `plugins/` folder
3. Restart the server

---

## Build from Source

```bash
mvn clean package
```

Requires **Java 21+** and **Maven**. Output: `target/ShalkerPVO-1.0.0.jar`

---

## Requirements

- Paper 1.21+
- Java 21+

---

## License

MIT
