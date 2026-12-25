package com.example.militarymod.registry;

import com.example.militarymod.MilitaryMod;
import com.example.militarymod.item.SoldierSpawnItem;
import com.example.militarymod.item.APCSpawnItem;
import com.example.militarymod.item.TacticalArmorItem;
import com.example.militarymod.item.MedicalSupplyItem;
import com.example.militarymod.item.FieldRadioItem;
import com.example.militarymod.item.TacticalBinocularsItem;
import com.example.militarymod.item.StructureKitItem;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.food.FoodProperties;
import com.example.militarymod.item.HumveeSpawnItem;
import com.example.militarymod.item.MilitaryTruckSpawnItem;
import com.example.militarymod.item.MilitaryTrailerSpawnItem;
import com.example.militarymod.item.ApacheSpawnItem;
import com.example.militarymod.item.BlackHawkSpawnItem;
import com.example.militarymod.item.ChinookSpawnItem;
import com.example.militarymod.item.LittleBirdSpawnItem;
import com.example.militarymod.item.TankSpawnItem;
import com.example.militarymod.weapon.WeaponItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    private static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MilitaryMod.MOD_ID);

    public static final RegistryObject<Item> TACTICAL_HELMET = ITEMS.register("tactical_helmet", () -> new TacticalArmorItem(EquipmentSlot.HEAD, new Item.Properties().tab(ModTabs.MILITARY)));
    public static final RegistryObject<Item> TACTICAL_CHESTPLATE = ITEMS.register("tactical_chestplate", () -> new TacticalArmorItem(EquipmentSlot.CHEST, new Item.Properties().tab(ModTabs.MILITARY)));
    public static final RegistryObject<Item> TACTICAL_LEGGINGS = ITEMS.register("tactical_leggings", () -> new TacticalArmorItem(EquipmentSlot.LEGS, new Item.Properties().tab(ModTabs.MILITARY)));
    public static final RegistryObject<Item> TACTICAL_BOOTS = ITEMS.register("tactical_boots", () -> new TacticalArmorItem(EquipmentSlot.FEET, new Item.Properties().tab(ModTabs.MILITARY)));

    public static final RegistryObject<Item> SOLDIER_SPAWN = ITEMS.register("soldier_spawn", () -> new SoldierSpawnItem(new Item.Properties().tab(ModTabs.MILITARY)));
    public static final RegistryObject<Item> FIELD_REPAIR_KIT = register("field_repair_kit", 16);
    public static final RegistryObject<Item> FIELD_BANDAGE = ITEMS.register("field_bandage", () -> new MedicalSupplyItem(new Item.Properties().tab(ModTabs.MILITARY).stacksTo(32), 5.0F));
    public static final RegistryObject<Item> COMBAT_MEDKIT = ITEMS.register("combat_medkit", () -> new MedicalSupplyItem(new Item.Properties().tab(ModTabs.MILITARY).stacksTo(8), 12.0F));
    public static final RegistryObject<Item> COMBAT_RATION = ITEMS.register("combat_ration", () -> new Item(new Item.Properties().tab(ModTabs.MILITARY).stacksTo(16).food(new FoodProperties.Builder().nutrition(8).saturationMod(0.8F).alwaysEat().build())));
    public static final RegistryObject<Item> ENERGY_BAR = ITEMS.register("energy_bar", () -> new Item(new Item.Properties().tab(ModTabs.MILITARY).stacksTo(32).food(new FoodProperties.Builder().nutrition(4).saturationMod(0.6F).alwaysEat().build())));
    public static final RegistryObject<Item> CANNED_MEAL = ITEMS.register("canned_meal", () -> new Item(new Item.Properties().tab(ModTabs.MILITARY).stacksTo(16).food(new FoodProperties.Builder().nutrition(7).saturationMod(0.75F).alwaysEat().build())));
    public static final RegistryObject<Item> FIELD_RADIO = ITEMS.register("field_radio", () -> new FieldRadioItem(new Item.Properties().tab(ModTabs.MILITARY)));
    public static final RegistryObject<Item> TACTICAL_BINOCULARS = ITEMS.register("tactical_binoculars", () -> new TacticalBinocularsItem(new Item.Properties().tab(ModTabs.MILITARY)));
    public static final RegistryObject<Item> SOLDIER_DOG_TAGS = register("soldier_dog_tags", 1);
    public static final RegistryObject<Item> WATCHTOWER_KIT = ITEMS.register("watchtower_kit", () -> new StructureKitItem(new Item.Properties().tab(ModTabs.MILITARY), StructureKitItem.Structure.WATCHTOWER));
    public static final RegistryObject<Item> BUNKER_KIT = ITEMS.register("bunker_kit", () -> new StructureKitItem(new Item.Properties().tab(ModTabs.MILITARY), StructureKitItem.Structure.BUNKER));
    public static final RegistryObject<Item> CHECKPOINT_KIT = ITEMS.register("checkpoint_kit", () -> new StructureKitItem(new Item.Properties().tab(ModTabs.MILITARY), StructureKitItem.Structure.CHECKPOINT));
    public static final RegistryObject<Item> ROAD_KIT = ITEMS.register("road_kit", () -> new StructureKitItem(new Item.Properties().tab(ModTabs.MILITARY), StructureKitItem.Structure.ROAD));
    public static final RegistryObject<Item> BRIDGE_KIT = ITEMS.register("bridge_kit", () -> new StructureKitItem(new Item.Properties().tab(ModTabs.MILITARY), StructureKitItem.Structure.BRIDGE));
    public static final RegistryObject<Item> MILITARY_TRAILER_SPAWN = ITEMS.register("military_trailer_spawn", () -> new MilitaryTrailerSpawnItem(new Item.Properties().tab(ModTabs.MILITARY)));
    public static final RegistryObject<Item> MILITARY_TRUCK_SPAWN = ITEMS.register("military_truck_spawn", () -> new MilitaryTruckSpawnItem(new Item.Properties().tab(ModTabs.MILITARY)));
    public static final RegistryObject<Item> M113_APC_SPAWN = ITEMS.register("m113_apc_spawn", () -> new APCSpawnItem(new Item.Properties().tab(ModTabs.MILITARY), ModEntities.M113));
    public static final RegistryObject<Item> STRYKER_APC_SPAWN = ITEMS.register("stryker_apc_spawn", () -> new APCSpawnItem(new Item.Properties().tab(ModTabs.MILITARY), ModEntities.STRYKER));
    public static final RegistryObject<Item> HUMVEE_SPAWN = ITEMS.register("humvee_spawn", () -> new HumveeSpawnItem(new Item.Properties().tab(ModTabs.MILITARY)));
    public static final RegistryObject<Item> APACHE_SPAWN = ITEMS.register("apache_spawn", () -> new ApacheSpawnItem(new Item.Properties().tab(ModTabs.MILITARY)));
    public static final RegistryObject<Item> BLACK_HAWK_SPAWN = ITEMS.register("black_hawk_spawn", () -> new BlackHawkSpawnItem(new Item.Properties().tab(ModTabs.MILITARY)));
    public static final RegistryObject<Item> CHINOOK_SPAWN = ITEMS.register("chinook_spawn", () -> new ChinookSpawnItem(new Item.Properties().tab(ModTabs.MILITARY)));
    public static final RegistryObject<Item> LITTLE_BIRD_SPAWN = ITEMS.register("little_bird_spawn", () -> new LittleBirdSpawnItem(new Item.Properties().tab(ModTabs.MILITARY)));

    public static final RegistryObject<Item> M1_ABRAMS_SPAWN = ITEMS.register("m1_abrams_spawn", () -> new TankSpawnItem(new Item.Properties().tab(ModTabs.MILITARY), ModEntities.M1_ABRAMS));
    public static final RegistryObject<Item> T90_SPAWN = ITEMS.register("t90_spawn", () -> new TankSpawnItem(new Item.Properties().tab(ModTabs.MILITARY), ModEntities.T90));
    public static final RegistryObject<Item> LEOPARD_2A6_SPAWN = ITEMS.register("leopard_2a6_spawn", () -> new TankSpawnItem(new Item.Properties().tab(ModTabs.MILITARY), ModEntities.LEOPARD));
    public static final RegistryObject<Item> CHALLENGER_2_SPAWN = ITEMS.register("challenger_2_spawn", () -> new TankSpawnItem(new Item.Properties().tab(ModTabs.MILITARY), ModEntities.CHALLENGER));

    public static final RegistryObject<Item> HANDGUN_AMMO = register("handgun_ammo", 64);
    public static final RegistryObject<Item> RIFLE_AMMO = register("rifle_ammo", 64);
    public static final RegistryObject<Item> SNIPER_AMMO = register("sniper_ammo", 32);
    public static final RegistryObject<Item> SHOTGUN_AMMO = register("shotgun_ammo", 64);
    public static final RegistryObject<Item> HEAVY_AMMO = register("heavy_ammo", 16);

    public static final RegistryObject<Item> GLOCK_17 = weapon("glock_17", 17, 32, 6.0f, 8, WeaponItem.AmmoKind.HANDGUN, 28);
    public static final RegistryObject<Item> DESERT_EAGLE = weapon("desert_eagle", 7, 42, 11.0f, 18, WeaponItem.AmmoKind.HANDGUN, 34);
    public static final RegistryObject<Item> MP5 = weapon("mp5", 30, 40, 5.0f, 3, WeaponItem.AmmoKind.RIFLE, 32);
    public static final RegistryObject<Item> AK_47 = weapon("ak_47", 30, 48, 7.0f, 4, WeaponItem.AmmoKind.RIFLE, 42);
    public static final RegistryObject<Item> AK_74 = weapon("ak_74", 30, 45, 6.5f, 4, WeaponItem.AmmoKind.RIFLE, 44);
    public static final RegistryObject<Item> M4A1 = weapon("m4a1", 30, 40, 6.0f, 3, WeaponItem.AmmoKind.RIFLE, 48);
    public static final RegistryObject<Item> SCAR_H = weapon("scar_h", 20, 48, 9.0f, 6, WeaponItem.AmmoKind.RIFLE, 55);
    public static final RegistryObject<Item> M249 = weapon("m249", 200, 90, 5.5f, 2, WeaponItem.AmmoKind.RIFLE, 48);
    public static final RegistryObject<Item> PKM = weapon("pkm", 100, 85, 7.0f, 3, WeaponItem.AmmoKind.RIFLE, 52);
    public static final RegistryObject<Item> SVD = weapon("svd_dragunov", 10, 55, 14.0f, 22, WeaponItem.AmmoKind.SNIPER, 85);
    public static final RegistryObject<Item> L96 = weapon("l96", 5, 60, 19.0f, 28, WeaponItem.AmmoKind.SNIPER, 100);
    public static final RegistryObject<Item> BARRETT_M82 = weapon("barrett_m82", 10, 70, 24.0f, 35, WeaponItem.AmmoKind.SNIPER, 110);
    public static final RegistryObject<Item> MOSSBERG_500 = weapon("mossberg_500", 8, 65, 8.5f, 14, WeaponItem.AmmoKind.SHOTGUN, 18);
    public static final RegistryObject<Item> RPG_7 = weapon("rpg_7", 1, 80, 32.0f, 40, WeaponItem.AmmoKind.HEAVY, 65);
    public static final RegistryObject<Item> M72_LAW = weapon("m72_law", 1, 75, 28.0f, 38, WeaponItem.AmmoKind.HEAVY, 60);

    private static RegistryObject<Item> register(String id, int stackSize) {
        return ITEMS.register(id, () -> new Item(new Item.Properties().tab(ModTabs.MILITARY).stacksTo(stackSize)));
    }

    private static RegistryObject<Item> weapon(String id, int mag, int reload, float damage, int cooldown,
                                                WeaponItem.AmmoKind ammo, double range) {
        return ITEMS.register(id, () -> new WeaponItem(new Item.Properties().tab(ModTabs.MILITARY),
                mag, reload, damage, cooldown, ammo, range));
    }

    public static void register(IEventBus bus) { ITEMS.register(bus); }
    private ModItems() {}
}
