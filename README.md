# MilitaryMod

Minecraft 1.18.2 Forge mod project (Java 17).

## Current development status

This repository currently contains an **initial Forge project scaffold**, not the complete Phase 1 release described in the project brief.

### Implemented
- Forge 40.x / Minecraft 1.18.2 Gradle project configuration.
- Java 17 toolchain configuration.
- Mod entry point and DeferredRegister item registry.
- Initial Field Repair Kit and Humvee Spawn Device item registrations (items only; no repair or vehicle behavior yet).
- Forge metadata, resource pack metadata, and initial English item names.
- GitHub Actions workflow intended to compile the project on pushes and pull requests.

### Not implemented yet
Weapons and firing/reloading, ammunition storage, blueprints, vehicle entities and 3D models, seats, turrets, helicopter flight, component damage, repair behavior, overheating, fire, explosions, HUD, lean-out/lowered-weapon behavior, datapack definitions, GeckoLib animations, and multiplayer gameplay networking.

No feature above should be considered functional until implemented and tested.

## Build

Requires JDK 17. Run:

```bash
gradle build
```

The Forge development environment uses Minecraft 1.18.2 and Forge 40.2.21. The current scaffold does not require GeckoLib; add a compatible GeckoLib dependency only when its API is actually used.

## Installation

There is no complete playable release yet. Do not install this scaffold expecting the Phase 1 feature set.

## Release verification

A JAR must only be published after a successful CI build and runtime checks. GitHub Actions has been configured, but no workflow run or compiled artifact has been verified yet.
