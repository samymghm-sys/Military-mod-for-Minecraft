# MilitaryMod — Minecraft 1.18.2

Forge 40.2.21 mod targeting Java 17.

## Current project status

This is a playable-feature prototype, not a finished SBW-quality release. The repository contains the systems listed below. GitHub Actions verifies Java compilation and JAR packaging; it does **not** verify in-game behavior. Client, dedicated-server, and multiplayer testing are still required.

## Weapons and ammunition

- 15 handheld weapons: Glock 17, Desert Eagle, MP5, AK-47, AK-74, M4A1, SCAR-H, M249, PKM, SVD Dragunov, L96, Barrett M82, RPG-7, M72 LAW, and Mossberg 500.
- Five ammunition categories: handgun, rifle, sniper, shotgun, and heavy. Every category has at least one registered weapon.
- Each weapon has a custom cuboid 3D item model, magazine size, damage, cooldown, range, and reload duration. Models currently use vanilla Minecraft texture assets rather than bespoke high-resolution weapon textures.
- Right-click fires. Crouch + right-click begins a timed reload using matching ammunition from the player's inventory. Ammo is reserved at reload start to prevent concurrent reloads from claiming the same rounds. Firing is blocked during reload.
- Mossberg 500 uses a short-range seven-pellet spread. RPG-7 and M72 LAW are currently arcade hitscan weapons, not physical rocket projectiles.
- Firing uses muzzle particles and existing vanilla sound events selected by weapon type. Custom recorded sounds, weapon attachments, fire-mode switching, aiming optics, reload animations, and a dedicated weapon HUD are not implemented.

## Roads and urban infrastructure

- **Wide Military Road Kit** deploys a 47-block-long, 11-block-wide four-lane boulevard with sidewalks, curbs, dashed lane markings, double center divider, crosswalks and street lamps with asphalt, dashed lane markings, sidewalks, curbs and street lamps.
- Place multiple road kits end-to-end to create longer streets; the road kit checks overhead clearance before deployment.
- **Modular Military Bridge Kit** deploys a 33-block bridge deck with stone support piers, guard rails and lanterns. It is a player-placed structure; automatic world-wide road/bridge generation is not yet implemented.

## Field support and survival supplies

- Field Bandage restores 5 health; Combat Medkit restores 12 health. Both are consumed on use and have survival crafting recipes.
- Combat Ration, Field Energy Bar, and Canned Combat Meal are additional craftable food supplies.
- Tactical Field Radio broadcasts the user's coordinates and dimension to players within 64 blocks, with a short cooldown.
- Tactical Binoculars use Minecraft's spyglass zoom behavior. Soldier Dog Tags are a craftable collectible item.

## Infantry

- Persistent Infantry Soldier NPC with 24 health, a custom pixel-art tactical uniform skin, follow/guard behavior, hostile-mob awareness, and defensive-emplacement seeking. When a hostile mob is nearby, an unassigned soldier can pathfind to a free DShK tower, mount it and use its automated in-game defense behavior.
- Crouch + right-click an empty-handed soldier to toggle **HOLD POSITION** and **FOLLOW ME**. Normal right-click with an empty hand lets the player enlist in the **Coalition** faction; the player faction and reputation are stored in persistent player data.
- Soldiers occasionally exchange short ambient radio/patrol-style dialogue when another soldier and a nearby player are present. This is proximity-based ambient dialogue, not a generative language model.
- Soldiers stop follow/stroll movement while riding in a vehicle. Heavy hits and explosions trigger a temporary knockdown pose with independently posed limbs and a recovery timer; this is a visual ragdoll-style animation, not a full skeletal physics simulation. APC squad boarding can load nearby soldiers into rear troop seats.
- Persistent faction reputation, player enlistment and ambient NPC conversations are now implemented. Faction-specific diplomacy, squad formations, base-defense raid events, and world-generation road networks remain future work.

## Aegis tactical armor

- Four wearable pieces: Tactical Helmet, Reinforced Combat Vest, Armored Combat Pants, and Tactical Boots.
- All four pieces now have survival crafting recipes using iron and leather materials.
- Custom pixel-art armor layer textures and individual inventory icons.
- Set totals: 20 armor points, 2.5 toughness, 0.08 knockback resistance. Pieces support vanilla enchantments/trims and can be repaired with iron ingots.
- The armor atlas and UV alignment still need visual verification in Minecraft.

## Ground vehicles

### Humvee

- Rideable four-seat Humvee prototype with 160 condition, synchronized wheel rotation, basic forward/reverse driving, damage, NBT health persistence, and a custom low-poly renderer.
- Field Repair Kit restores up to 45 condition. Interact with the vehicle while holding the kit; one kit is consumed outside creative mode.
- Vehicle seat menu opens with Left Alt while riding. Steering is currently a simple look-direction prototype, not a full vehicle physics system.

### M939 military cargo truck

- Four-seat ground vehicle based on the Humvee driving/health framework.
- Dedicated low-poly cargo-bed renderer and a persistent 27-slot inventory.
- Crouch + right-click opens the cargo screen. Normal slot interactions and shift-click transfers are supported.
- Cargo changes mark the containing chunk dirty for saving. Field Repair Kit interactions continue to repair the truck.

### Military cargo trailer

- Towable flatbed trailer with its own persistent 27-slot cargo inventory.
- Right-click near an M939 to attach. Once attached, normal right-click opens trailer cargo; crouch + right-click detaches.
- Trailer follows behind the truck and saves its towing UUID and cargo contents.
- Towing is currently position-following rather than a physical hitch/constraint simulation; terrain response and multi-chunk persistence need in-game testing.

## Armored personnel carriers

Two APCs are registered:

| Vehicle | Condition | Seats |
|---|---:|---:|
| M113 tracked APC | 360 | 10 |
| Stryker 8×8 APC | 420 | 10 |

- Both have dedicated spawn items, localized names, low-poly renderers, and inventory icons.
- Seat 1 is the driver, seat 2 is the roof-station gunner, and seats 3–10 are troop positions. The eight rear troop seats are reserved for NPC boarding.
- Crouch + right-click with an empty hand near the APC boards nearby Infantry Soldier NPCs within 12 blocks. Repeat the command to unload the embarked soldiers.
- The second seat operates the server-validated arcade roof station: hold G to fire. It deals 12 damage, has an 8-tick cooldown, and a maximum range of 38 blocks.
- APCs use the ground-vehicle repair kit and save their condition. The roof weapon is a gameplay abstraction, not a physical weapon simulation.

## Main battle tanks

Four tank variants are registered with independent health, cannon damage, and cooldown:

| Tank | Condition | Cannon damage | Cooldown |
|---|---:|---:|---:|
| M1 Abrams | 900 | 95 | 80 ticks |
| T-90 | 820 | 88 | 75 ticks |
| Leopard 2A6 | 860 | 92 | 78 ticks |
| Challenger 2 | 940 | 98 | 84 ticks |

- Mouse movement aims the turret independently from the hull. W/S drives and A/D steers the hull. G fires the main cannon.
- Turret aim and firing use server-validated network packets. Only the controlling driver can fire; tank health is saved and turret pose is synchronized to clients.
- The Field Repair Kit repairs the tank's actual armor pool. Tank meshes and cannon behavior are arcade prototypes, not detailed simulation.

## Helicopters

Four variants are registered: AH-64 Apache, UH-60 Black Hawk, CH-47 Chinook, and MH-6 Little Bird.

- They share a flight/health core with variant-specific renderer geometry, rotor animation, seat roles/capacities, synchronized health, and basic pilot control.
- Pilot controls: W/S for forward/back pitch, A/D for lateral movement, look direction for yaw, and crouch to descend.
- Field Repair Kit restores up to 60 helicopter condition.
- Left Alt opens the seat menu. Gunner seats use G to fire and R to reload. Each configured station has its own 120-round magazine, 480 reserve rounds, and 60-tick reload timer, with ammunition state saved to NBT.
- Apache, Black Hawk, and Chinook have server-validated gunner gameplay; Chinook's right station uses an arcade area-effect launcher. These are gameplay abstractions, not physical projectile simulations.
- Flight physics, handling, rotor lift, and multiplayer behavior require in-game tuning/testing.

## Controls quick reference

| Action | Control |
|---|---|
| Fire handheld weapon | Right-click |
| Reload handheld weapon | Crouch + right-click |
| Spawn a vehicle / soldier | Right-click its spawn item |
| Open vehicle seat menu | Left Alt while riding |
| Tank turret aim | Mouse movement |
| Tank cannon | G |
| Helicopter gunner weapon | G |
| Helicopter gunner reload | R |
| APC roof station | G from seat 2 |
| Board/unload APC soldiers | Crouch + right-click empty hand |
| Open M939 cargo | Crouch + right-click truck |
| Attach trailer | Right-click near M939 |
| Open attached trailer cargo | Right-click trailer |
| Detach trailer | Crouch + right-click trailer |
| Soldier hold/follow toggle | Crouch + right-click empty hand |

## Build and release checks

- Minecraft 1.18.2
- Forge 40.2.21
- Java 17
- GitHub Actions runs Gradle build and uploads `build/libs/*.jar` on successful builds.
- A successful CI run confirms compilation and packaging only. No automated Minecraft client/server integration test suite is currently configured.
- Items are available through the Military creative tab. Dedicated survival crafting recipes and blueprint crafting are not yet implemented.

## Remaining work before a full release

- Run client and dedicated-server tests for every spawn item, seat transition, reload, damage/repair path, cargo save/reload, and multiplayer synchronization.
- Verify armor and soldier texture UVs and inspect all vehicle/item meshes in-game.
- Add survival recipes/blueprints, custom recorded sounds, weapon attachments/fire modes, and reload animations.
- Improve vehicle physics, trailer hitch simulation, vehicle-specific component damage, and helicopter flight tuning.
- Expand soldier factions, ranged equipment, squad formations, and command controls.
- Replace placeholder/vanilla texture usage with finished bespoke art where still needed.

## Operation progression

The mod includes a small advancement track for field operations:
- **Military Operations** — obtain the field radio to begin.
- **Wheels on the Ground** — deploy a Humvee.
- **Eyes in the Sky** — deploy an Apache support helicopter.
- **Field Ready** — obtain Aegis tactical armor.
- **First Response** — carry a field bandage.

## Build and package verification

The GitHub Actions build runs `gradle verifyModPackage`. In addition to compiling and reobfuscating the Forge mod, this task parses every resource JSON file and inspects the final distributable JAR for required metadata, textures, item models, and operation advancements. It also reports the packaged JAR size and enforces a 10 MiB ceiling; the size limit is a guardrail, not a reason to add filler assets.


## Iron Horizon campaign foundation (in progress)

- The story definition contains twelve missions across three chapters, four selectable protagonists, and five ending choices.
- Story progress is stored per player and validated by the server. Each story mission currently uses three generated field waypoints based on the player's briefing position and heading.
- The post-campaign board contains eleven assignments. Each assignment now has three server-tracked waypoint objectives, particle markers, progress messages, and a completion counter saved in player data.
- The operations board is gated until all twelve story missions are complete. A player must finish an active field assignment before accepting another.
- The campaign epilogue screen links to the post-campaign operations board.

**Still not complete:** the current waypoint objectives are a lightweight gameplay loop, not bespoke missions with authored maps, NPC squads, convoy AI, branching dialogue or scripted events. Cinematic in-world cutscenes, animated character rigs, convoy suspension/seat motion, a true 3D open-world operations map, detailed custom armor models, and full client/dedicated-server multiplayer playtesting remain outstanding. A successful CI build must be confirmed for the latest commits before this work is considered build-verified.
