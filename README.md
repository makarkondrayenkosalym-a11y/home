# Genesis: Superpowers

An original Forge 1.20.1 superpower mod. Built for Minecraft 1.20.1 / Forge 47.2.0 / Java 17.

## Becoming a superhuman

1. Craft **Unstable Serum** from a glass bottle, ghast tear, blaze powder and fermented spider eye.
2. Craft a **Genetic Reactor** from iron blocks, redstone blocks, diamonds and a crafting table.
3. Put the reactor in the world. Hold the Unstable Serum and right-click the reactor while carrying a golden apple, amethyst shard and Nether Star.
4. Right-click the resulting **GENESIS Serum** to permanently unlock the powers.

The serum is a one-time permanent unlock and survives death. Unlocking it awards **I AM GOD**.

## Powers and controls

| Control | Power |
|---|---|
| `Left Ctrl` | Toggle flight |
| Double-tap `W` | Toggle speed boost; acceleration builds while sprinting |
| `R` | Toggle eye lasers |
| `G` | Toggle thermal vision; nearby living entities glow |
| `X` | Supersonic dash (short cooldown) |
| Space / Shift | Rise / descend while flying |
| Fast descent + landing | Automatic shockwave |

Jump height is doubled. Superhuman vitality gives 30 visible hearts and reduces incoming damage by 90%, for roughly 300 ordinary hearts of effective durability. Superpowered melee hits deal increased damage.

## Build

Use Java 17 and Gradle 8.8:

```bash
gradle build
```

The build output is in `build/libs/`. GitHub Actions also builds the JAR on every push and uploads it as a workflow artifact.

## Notes

- No external mod dependency or GeckoLib is required.
- The reactor and serum use original pixel-art textures included in this repository.
- Flight, damage, lasers, dash and shockwaves are processed server-side for multiplayer consistency.
- Shockwaves affect entities and particles but do not break blocks, protecting player builds.
