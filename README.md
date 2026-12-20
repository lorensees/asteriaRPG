# ASTERIA

ASTERIA is an experimental Minecraft Forge RPG mod for **Minecraft Java 1.16.5**.

## Required environment

- Minecraft Java Edition 1.16.5
- Minecraft Forge 36.2.39
- Java 8 (64-bit)

## Current features

- Persistent player progression stored server-side in player NBT.
- XP and level progression with bounded rewards and a level ceiling.
- Four upgradeable attributes: Vitality, Dexterity, Strength and Endurance.
- Progression screen (default key: **P**) and server-authoritative upgrade packets.
- Boss encounter rules and sword mastery progression.
- Custom weapons, armor, relics, rarity tooltips and relic infusion.
- Custom item models and textures for ASTERIA equipment, vanilla tools and selected utility items.
- Custom elytra appearance.
- Client-side health overlay and relic visuals.

The project is under active development. A successful build confirms that the code compiles; it does **not** replace testing in a real Minecraft client. Models, balance, multiplayer behavior and compatibility still need gameplay verification.

## Install a build

1. Install Minecraft Java 1.16.5.
2. Install Forge **36.2.39** for Minecraft 1.16.5.
3. Start the Forge profile once, then close Minecraft.
4. Download the `ASTERIA-Forge-1.16.5` artifact from the latest successful [Build ASTERIA workflow](https://github.com/lorensees/asteriaRPG/actions/workflows/build.yml).
5. Open the artifact ZIP and place the mod `.jar` in `.minecraft/mods`.
6. Launch the Forge 1.16.5 profile.

The custom assets are bundled inside the mod JAR; no separate resource-pack download is currently required.

## First gameplay smoke test

Use a **new test world** and check:

- The game reaches the title screen without a mod-loading error.
- Open the progression screen with **P**.
- Gain XP and verify that level/XP persist after leaving and rejoining.
- Allocate each attribute and confirm the displayed values update.
- Equip ASTERIA armor and inspect it in first- and third-person views.
- Inspect custom weapons and vanilla tools in inventory and in hand.
- Check bow/crossbow draw states, shield blocking and elytra visuals.
- Test relic visuals, rarity tooltips and infusion.
- If testing multiplayer, repeat progression and equipment checks on a dedicated server.

If something fails, attach `.minecraft/logs/latest.log` and any crash report.

## Build from source

Use Java 8 and Gradle 6.8.3, then run:

```bash
gradle --no-daemon build
```

The GitHub Actions workflow builds the Forge mod and uploads the resulting JAR as a downloadable artifact.

## Development status

This is an early development build, not a finished or guaranteed bug-free release. In-game rendering and gameplay testing are still required.
