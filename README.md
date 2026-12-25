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
- Shared server-side hitscan weapon implementation: right-click fires, crouch + right-click starts a timed reload using matching ammunition in the player's inventory, and server-side cooldown/damage checks are used. Weapon tooltips show magazine count, ammunition category, damage, reload duration, and active reload progress.
- Item localization and custom 3D cuboid item models for all fourteen firearms/launchers. The models now have visible receiver, barrel, stock, grip, magazine, sight and launcher-body geometry where appropriate. They still use vanilla texture assets and are an early geometry pass, not bespoke high-resolution weapon textures.
- GitHub Actions Java 17 / Gradle build workflow.

### Partial / not yet implemented
- Weapon data is currently hardcoded; attachments, fire-mode switching, aiming, custom weapon HUD, bespoke reload animations and dedicated authored sound files are not implemented. Firing now triggers a client hand-swing, muzzle particles and per-weapon sound profiles selected from existing vanilla sound events; these are distinct placeholders, not custom recorded gun audio. Reloading uses each weapon's configured reloadTicks; matching ammo is reserved when reload starts and added to the magazine when the timer completes. Firing is blocked during reload. Tooltips show reload progress.
- The Humvee Spawn Device creates a basic rideable Humvee entity. The current vehicle is a prototype with a custom faceted polygon mesh (sloped body panels, cabin glass, grille, lights, segmented tires and hubs), movement-driven synchronized wheel rotation, four seat positions (driver, gunner, and two passengers), and basic forward/reverse movement. The mesh is an initial in-code model, not yet a fully textured production asset or SBW-level vehicle.
- Humvee now has synchronized condition (160 HP), accepts damage, saves its condition, and can be repaired by interacting with it while holding a Field Repair Kit (restores up to 45 HP). While driving, a compact action-bar HUD displays condition and basic driving/exit controls.
- Four helicopter variants are registered: AH-64 Apache, UH-60 Black Hawk, CH-47 Chinook, and MH-6 Little Bird. They share the prototype flight/health core but have variant-specific mesh details and seat capacities/roles. Black Hawk has pilot plus two gunner seats; Chinook has pilot, two gunner seats, and cargo passenger; Little Bird has pilot and co-pilot. Apache has pilot and gunner seats. The in-code meshes are an early geometry pass, not finished SBW-quality textured assets.
- Helicopter gunner weapons are server-authoritative arcade mechanics. Press/hold G from a valid gunner seat to fire; Chinook's right station uses an area-effect grenade launcher while the left station uses a hitscan gun. Black Hawk has two separate gunner stations. Each station has its own synchronized 120-round magazine, 480 reserve rounds, 3-second reload, and saved ammunition state. Press R to reload; firing is blocked during reload and when the magazine is empty. These are gameplay abstractions, not custom physical projectile simulations.
- Additional vehicles (tank, Jeep), additional vehicle families, functional vehicle-mounted weapon/turret systems, component-specific damage, overheating, fire, explosions, lean-out, lowered-weapon transitions, blueprint crafting, and detailed bespoke weapon meshes/textures remain outstanding.
- Dedicated-server and in-game runtime testing has not yet been verified. The seat menu reads synchronized occupant-name data from the vehicle entities and seat changes are validated server-side, but actual multiplayer behavior, reconnects, and rapid seat-change races still require in-game validation.

## Controls currently available
- Right-click with a weapon: fire.
- Crouch + right-click with a weapon: start a timed reload from matching ammo in inventory. Hover over a weapon in the inventory to view its stats and magazine state.
- Right-click with the Humvee Spawn Device: spawn and mount the Humvee.
- Right-click with the AH-64 Apache Helicopter item: spawn and mount the Apache. W/S controls forward/reverse pitch, A/D strafes, and sneak descends; the rotor animates while airborne. Look in the direction you want to steer; hold forward/back to drive. Sneak to dismount.
- Interact with the Humvee while holding a Field Repair Kit to restore up to 45 vehicle condition (consumes one kit outside creative). The Humvee has 160 condition and can be damaged.
- While riding a Humvee or helicopter, press Left Alt to open the vehicle seat menu. It lists role names and occupied/free status; selecting an available position requests the seat change on the server. Pilot position controls helicopter movement. From a helicopter gunner seat, hold G to fire and press R to reload. Each gunner station has independent ammunition. Seat menu and gunner behavior still need in-game multiplayer testing.

## Main battle tank collection

Four rideable tank variants are now registered: M1 Abrams, T-90, Leopard 2A6, and Challenger 2. They share a tracked low-poly hull/turret renderer and the existing ground-vehicle driving and seat framework. Each has its own arcade armor pool, cannon damage, and reload cooldown. Right-click a spawn item to create and mount a tank; crouch + right-click the tank to fire its main cannon. Tank armor values are saved with the entity. These are early gameplay/mesh prototypes; turret aiming, dedicated track animation, separate gunner controls, custom textures, and in-game balancing/testing remain future work.

## Build
Requires JDK 17. The GitHub Actions workflow is configured to run Gradle 7.5.1 and execute gradle build --no-daemon. Check the Actions tab for the latest run and its artifact.

## Dependencies
- Minecraft 1.18.2
- Minecraft Forge 40.2.21
- GeckoLib is not currently required because no GeckoLib API is used in this early implementation.

## Release status
A CI-compiled MVP JAR is available from the successful GitHub Actions run linked below. This confirms Java/Forge compilation and packaging only; it does not confirm in-game client/server behavior. The complete Phase 1 feature set is not finished. The Apache implementation is a flight-and-rendering prototype and still requires in-game testing and visual polish. The latest CI build should be checked from the Actions tab; a successful build confirms compilation and packaging only, not runtime correctness.

### Recent development notes
- Added four helicopter variants, role-specific seats, server-validated gunner firing, separate gunner ammunition pools, timed reloads, synchronized ammo counters, and NBT persistence for ammunition.
- Fixed duplicate Apache renderer registration.
- Seat switching checks the requested seat before dismounting, rejects remote seat-change packets, and synchronizes occupant names to clients. The menu displays occupied/free status from that synchronized data; multiplayer testing remains outstanding.
- Weapon reload now reserves the required ammo count and consumes it only when the timed reload completes. This prevents ammo from being lost merely because the weapon is moved or temporarily stops receiving inventory ticks. Loaded-ammo NBT is also clamped to the configured magazine size.
- Apache rotor speed now ramps up/down rather than jumping instantly to a fixed spin rate; available lift is tied to rotor speed. Both current vehicle prototypes emit smoke when badly damaged and an explosion cue when destroyed.
- Humvee wheel rotation is synchronized and driven by vehicle movement.
- All fourteen handheld weapons now have individual 3D item geometry. Visual inspection and in-game hand-position tuning remain outstanding.

### Previous verified baseline build
- Workflow run: https://github.com/samymghm-sys/Military-mod-for-Minecraft/actions/runs/51823754134
- Artifact: `MilitaryMod-1.18.2` (contains `MilitaryMod-1.18.2-0.1.0.jar`)
- Commit: `bda6684aea61cbde1f4f3fdd729181417e8a0044`


## Ground truck platform

- Added the first M939-style military cargo truck entity and spawn item.
- Reuses the existing server-authoritative ground driving, four-seat passenger, vehicle health, repair-kit, and wheel animation systems.
- Includes a dedicated low-poly renderer with an extended cargo bed, sideboards, rear gate, and canvas cover.
- Spawn item: `military_truck_spawn`.

### Truck cargo inventory

- The M939 cargo truck has 27 persistent cargo slots.
- Crouch + right-click opens a dedicated 27-slot cargo screen.
- Supports normal item pickup/placement and shift-click transfers between the truck and player inventory.
- Cargo is stored in the truck entity's NBT and persists across world saves and reloads.
- The menu closes when the player moves more than 8 blocks from the truck or the truck is removed.
- Field Repair Kit interactions still repair the truck instead of opening the cargo screen.

### Towable military cargo trailer

- Added a separate military cargo trailer entity and spawn item.
- Right-click the trailer while an M939 truck is nearby to attach it.
- Crouch + right-click the trailer to detach it.
- The trailer follows the truck behind its rear hitch and saves its towing relationship.
- Trailer model is a low-poly flatbed with sideboards and two wheels.
- The trailer is currently a towable visual/transport prototype; a separate trailer cargo inventory is a later step.


### Tank controls update

- Mouse movement aims the turret independently from the hull.
- W/S drives forward and backward; A/D steers the tank hull.
- Press G to fire the main cannon.
- Cannon firing and turret aim are handled by server-validated packets; only the tank's controlling driver can use them.
- Turret yaw and elevation are synchronized for other players to see.


## Infantry soldier NPC

- Added a spawn item for a persistent infantry soldier NPC.
- Soldiers have 24 health, basic wandering and look behavior, and follow the nearest non-spectator player within their follow range.
- The soldier is registered as a creature entity and uses a temporary vanilla humanoid texture/model placeholder.
- Spawn soldiers with the Infantry Soldier item from the Military creative tab.
- This is the first infantry prototype; team/faction logic, equipment, combat roles, and custom soldier visuals are planned as later steps.


## Aegis tactical armor set

- Added a complete four-piece wearable armor set: Aegis Tactical Helmet, Reinforced Combat Vest, Armored Combat Pants, and Tactical Boots.
- Includes custom pixel-art armor-layer textures with layered olive plates, dark tactical fabric, metallic trim, visor accents, reinforced knee/shin guards, and small amber details.
- Each piece has its own custom inventory icon and can be equipped in the normal Minecraft armor slots.
- Set stats: 20 total armor points, 2.5 toughness, 0.08 knockback resistance, and enhanced durability. Pieces can be repaired with iron ingots and support vanilla enchantments and armor trims.
- The custom texture pass is an initial 64x32 pixel-art atlas; in-game fit and UV alignment still need visual testing.


## Armored personnel carriers (APCs)

- Added two separate APC vehicle prototypes: tracked M113 and eight-wheeled Stryker.
- Both reuse the existing four-seat vehicle framework: driver plus three passengers; the driver steers with W/S and A/D, and passengers can ride in the troop compartment.
- Both have dedicated spawn items, entity registrations, localized names, and custom low-poly armored hull renderers.
- The M113 renderer includes continuous tracks and road wheels; the Stryker renderer includes eight road wheels, reinforced side armor, vision blocks, and rear ramp details.
- These are first-pass transport prototypes. Their current driving and vehicle durability are inherited from the Humvee base; dedicated APC balancing, troop capacity expansion, and optional roof weapon stations are planned follow-ups.


### APC transport upgrade

- M113 and Stryker now have a shared APC transport base with 10 total passenger positions (driver plus up to nine riders), independent of the Humvee's four-seat capacity.
- APC health is now vehicle-specific: M113 360 condition; Stryker 420 condition. Damage, repair, and saved health use each APC's own maximum.
- Crouch + empty-hand right-click commands nearby infantry soldiers within 12 blocks to board available troop seats. Repeating the command unloads the soldiers.
- Enter the second seat to operate the roof station; hold G to fire its server-validated arcade burst. The driver remains in seat one and controls movement.
- Both renderers include a roof-mounted remote station. A player in the second (gunner) seat can hold G to fire a server-validated arcade burst (12 damage, short cooldown, 38-block maximum range); the weapon is a gameplay abstraction.
- Added dedicated 32×32 pixel-art inventory icons for both APC spawn items.
- APC troop boarding reserves the driver and roof-gunner positions for players; NPCs use the eight rear troop seats.
