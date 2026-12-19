# ASTERIA

A Minecraft Forge 1.16.5 RPG mod foundation.

## Target environment
- Minecraft 1.16.5
- Forge 36.2.39
- Java 8
- Gradle 6.8.3

## Current implementation
- Forge mod entry point and common configuration.
- Server-side player progression data persisted in player NBT.
- XP awarded for player kills, with bounded rewards and a hard level ceiling.
- Progression data copied on player clone/death.

## Build
Use a Java 8 installation and Gradle 6.8.3, then run `gradle build`.

This is an early development build. GUI, attribute allocation, equipment, relics, quests, bosses, networking and automated tests remain to be implemented. No claim of bug-free behavior is made before compilation and gameplay testing.
