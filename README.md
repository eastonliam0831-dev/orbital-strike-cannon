# Orbital Strike Rod

Client-side Fabric mod for Minecraft Java 26.3. A fishing rod that calls down a Wemmbu-style orbital strike: a rolling column of TNT dropped from the sky onto your target.

## Use
1. Open **Mod Menu → Orbital Strike Rod → Configure**.
2. Press **Give Orbital Strike Rod** (uses `/give`, needs cheats / OP).
3. Hold the rod and **right-click** where you want the strike (or switch to *bobber landing* mode to really cast and strike where the bobber lands).

## Menu settings
- **Explosion size** – explosion power of every TNT (vanilla TNT = 4)
- **TNT amount** – how many TNT per strike (menu goes to 2000, the config file to 20000)
- **Spread radius** – 0 = a single column, higher = a wider disc
- **Drop height** – how high above the target the TNT starts
- **TNT per tick** – how fast the strike is sent (lower = smoother, higher = faster)
- **Cooldown**, **Target range**, **Trigger mode**

Config file: `config/orbital_rod.json`.

## How it works / limits
The mod is purely client side. It sends `/summon minecraft:tnt` commands (fused to detonate on landing), so it works in singleplayer with cheats on, or on servers where you are OP. Huge TNT counts will lag or freeze the game; start small.

## Build
Needs JDK 25. `gradle wrapper` once (or just push to GitHub, the included Action builds it), then `./gradlew build`. The jar is in `build/libs/`.
