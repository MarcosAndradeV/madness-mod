# Madness

A Minecraft **1.21.1** Fabric mod featuring eldritch obsidian-and-gold entities, a ritual boss fight, and a custom warhammer.

## Gameplay Loop

1. **Hunt Mad Eyes (`madness:mad_eye`)**
   - Floating hostile watchers that spawn naturally in dark Overworld areas (night and caves) as well as Nether Wastes and Soul Sand Valleys.
   - Fires a **Madness Gaze** ranged beam that deals magic damage and inflicts Nausea and Darkness.
   - Drops **Dark Essence** (`madness:dark_essence`) and Gold Nuggets.

2. **Craft & Use a Mad Core (`madness:mad_core`)**
   - Crafted in a shaped pattern:
     - Corners: 4x **Dark Essence**
     - Edges: 4x **Gold Ingot**
     - Center: 1x **Crying Obsidian**
   - Right-click **Crying Obsidian** or a **Block of Gold** with a **Mad Core** (outside Peaceful difficulty, with at least 3 blocks of vertical clearance above the block) to summon **The Madman**.

3. **Defeat The Madman (`madness:mad_man`)**
   - A 250 HP fire-immune boss with a boss bar, dramatic skyward melee uppercut, and a telegraphed **Ground-Pound Shockwave** AoE.
   - Enrages at 50% HP, increasing speed and summoning 2 **Mad Eye** minions.
   - Drops the **Madness Maul**, Crying Obsidian, Gold Ingots, and Mad Cores.

4. **Wield the Madness Maul (`madness:madness_maul`)**
   - Fireproof epic warhammer (`10` base attack damage, `0.9` attack speed) that pops targets upward on hit.
   - Right-click to unleash **Madness Slam** (6s cooldown), dealing AoE damage and launching nearby enemies skyward.
   - Repairable with Gold Ingots, Crying Obsidian, or Mad Cores.

## Requirements

- **Minecraft:** 1.21.1
- **Fabric Loader:** `>= 0.17.2` (project configured with `0.20.1`)
- **Fabric API:** `0.116.5+1.21.1`
- **Java:** `>= 21` (compiles to Java 21 bytecode)

## Building & Running

Build the mod JAR:

```bash
./gradlew build
```

The compiled JAR is generated in `build/libs/madness-1.0.0.jar`.

Launch the Minecraft client in development:

```bash
./gradlew runClient
```

## License

This project is licensed under [CC0-1.0](LICENSE).
