# MilitaryMod — Minecraft 1.18.2

Forge 40.x mod project targeting Java 17.

## Current implementation status

This is an actively developed early build. It is **not yet the complete Phase 1 release** requested in the project brief.

### Implemented in source
- ForgeGradle project configuration for Minecraft 1.18.2 / Forge 40.2.21.
- Java 17 toolchain.
- Mod entry point and DeferredRegister item registration.
- Dedicated MilitaryMod creative tab.
- Five ammunition item categories.
- Fourteen registered MVP weapon items with magazine sizes matching the requested list.
- Shared server-side hitscan weapon implementation: right-click fires, crouch + right-click reloads from matching ammunition in the player's inventory, and server-side cooldown/damage checks are used.
- Item localization and generated inventory model JSONs (currently reusing vanilla Minecraft textures; bespoke artwork is not included yet).
- GitHub Actions Java 17 / Gradle build workflow.

### Partial / not yet implemented
- Weapon data is currently hardcoded; weapon configuration, attachments, fire-mode switching, recoil, aiming, reload animation and custom weapon HUD are not implemented.
- reloadTicks is stored as weapon metadata but timed reload behavior is not implemented yet.
- The Repair Kit and Humvee Spawn Device are registered items only; they do not repair or spawn vehicles yet.
- Vehicle entities, 3D vehicle geometry, seats, turrets, helicopter flight, component damage, overheating, fire, explosions, vehicle HUD, lean-out, lowered-weapon transitions, blueprint crafting, and gameplay networking are not implemented.
- Dedicated-server and in-game runtime testing has not yet been verified.

## Controls currently available
- Right-click with a weapon: fire.
- Crouch + right-click with a weapon: transfer matching ammo from inventory into the magazine.
- There is no custom keybind layer yet.

## Build
Requires JDK 17. The GitHub Actions workflow is configured to run Gradle 7.5.1 and execute gradle build --no-daemon. Check the Actions tab for the latest run and its artifact.

## Dependencies
- Minecraft 1.18.2
- Minecraft Forge 40.2.21
- GeckoLib is not currently required because no GeckoLib API is used in this early implementation.

## Release status
No final Phase 1 release JAR is claimed at this stage. A successful CI run and client/server runtime validation are required before publishing an installable release.
