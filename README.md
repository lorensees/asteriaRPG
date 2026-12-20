# ASTERIA

ASTERIA is an experimental Minecraft Forge RPG mod for **Minecraft Java 1.16.5**.

## Required environment

- Minecraft Java Edition 1.16.5
- Minecraft Forge 36.2.39
- Java 8 (64-bit)

## Current features

- Persistent player progression stored in server-side player NBT.
- XP and level progression with bounded rewards and a level ceiling.
- Four upgradeable attributes: Vitality, Dexterity, Strength and Endurance.
- ASTERIA progression hub (default key: **P**) with overview, a live quest journal, guides, boss notes, relics, crafting, stats and a dedicated arsenal catalogue.
- Four persistent introductory quests: defeat 10 hostile mobs, craft ASTERIA equipment/altar, defeat a boss, and infuse an item at the Relic Altar; completions award XP and survive death/relogin.
- Starting character health set to **2 hearts**; reduced baseline movement speed and jump height.
- Boss encounter tracking, boss health bars, damage contribution display and relic drops.
- Sword mastery progression.
- Custom ASTERIA weapons, astral armor, relics and relic infusion at the Relic Altar.
- Custom ASTERIA item/block models and pixel textures. Vanilla Minecraft assets are left untouched to avoid global texture/model conflicts.
- ASTERIA equipment is kept out of vanilla creative tabs; the P hub contains a separate visual arsenal catalogue. Weapons, armor and the altar have survival crafting recipes; relics are boss rewards.

## Install a build

1. Install Minecraft Java 1.16.5.
2. Install Forge **36.2.39** for Minecraft 1.16.5.
3. Start the Forge profile once, then close Minecraft.
4. Download the `.jar` directly from the public [ASTERIA Releases page](https://github.com/lorensees/asteriaRPG/releases) — no GitHub account is required.
5. Place the downloaded mod `.jar` in `.minecraft/mods`.
6. Launch the Forge 1.16.5 profile.

All ASTERIA textures and models are bundled inside the mod JAR; no separate resource-pack download is required.

## First gameplay smoke test

Use a **new test world** and check:

- The game reaches the title screen without a mod-loading error.
- Open the progression hub with **P** and browse every page.
- Confirm the starting health is 2 hearts.
- Gain XP and verify that level/XP and quest progress persist after leaving and rejoining.
- Complete the four introductory quests and verify their live counters, completion states and XP rewards.
- Allocate each attribute and confirm the displayed values update.
- Craft ASTERIA weapons, astral armor and the Relic Altar.
- Inspect weapons in first- and third-person views and armor while equipped.
- Equip Vital/Swift relics in the offhand and test their effects.
- Infuse armor/weapons at the altar.
- Fight a high-health boss and check its health bar, contribution messages and relic reward.
- If testing multiplayer, repeat progression and equipment checks on a dedicated server.

## Build from source

Use Java 8 and Gradle 6.8.3, then run:

```bash
gradle --no-daemon build
```

The GitHub Actions workflow builds the Forge mod, stores a short-lived CI artifact, and publishes a public release download for main-branch builds.

## Development status

A successful CI build confirms that the code compiles and packages; it does **not** replace testing in a real Minecraft client. In-game rendering, balance, multiplayer behavior and compatibility still need gameplay verification.
