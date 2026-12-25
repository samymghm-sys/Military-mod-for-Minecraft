package com.example.militarymod.registry;

import com.example.militarymod.MilitaryMod;
import com.example.militarymod.vehicle.HumveeEntity;
import com.example.militarymod.vehicle.MilitaryTruckEntity;
import com.example.militarymod.vehicle.MilitaryTrailerEntity;
import com.example.militarymod.vehicle.ApacheEntity;
import com.example.militarymod.vehicle.BlackHawkEntity;
import com.example.militarymod.vehicle.ChinookEntity;
import com.example.militarymod.vehicle.LittleBirdEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEntities {
    private static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITIES, MilitaryMod.MOD_ID);

    public static final RegistryObject<EntityType<MilitaryTruckEntity>> MILITARY_TRUCK = ENTITIES.register("military_truck",
            () -> EntityType.Builder.<MilitaryTruckEntity>of(MilitaryTruckEntity::new, MobCategory.MISC)
                    .sized(2.4F, 2.1F).clientTrackingRange(10).updateInterval(2).build("militarymod:military_truck"));

    public static final RegistryObject<EntityType<MilitaryTrailerEntity>> MILITARY_TRAILER = ENTITIES.register("military_trailer",
            () -> EntityType.Builder.<MilitaryTrailerEntity>of(MilitaryTrailerEntity::new, MobCategory.MISC)
                    .sized(2.1F, 1.5F).clientTrackingRange(10).updateInterval(2).build("militarymod:military_trailer"));

    public static final RegistryObject<EntityType<HumveeEntity>> HUMVEE = ENTITIES.register("humvee",
            () -> EntityType.Builder.<HumveeEntity>of(HumveeEntity::new, MobCategory.MISC)
                    .sized(2.0F, 1.6F).clientTrackingRange(10).updateInterval(2).build("militarymod:humvee"));

    public static final RegistryObject<EntityType<ApacheEntity>> APACHE = ENTITIES.register("apache",
            () -> EntityType.Builder.<ApacheEntity>of(ApacheEntity::new, MobCategory.MISC)
                    .sized(4.0F, 2.4F).clientTrackingRange(12).updateInterval(1).build("militarymod:apache"));

    public static final RegistryObject<EntityType<BlackHawkEntity>> BLACK_HAWK = ENTITIES.register("black_hawk",
            () -> EntityType.Builder.<BlackHawkEntity>of(BlackHawkEntity::new, MobCategory.MISC)
                    .sized(4.0F, 2.4F).clientTrackingRange(12).updateInterval(1).build("militarymod:black_hawk"));

    public static final RegistryObject<EntityType<ChinookEntity>> CHINOOK = ENTITIES.register("chinook",
            () -> EntityType.Builder.<ChinookEntity>of(ChinookEntity::new, MobCategory.MISC)
                    .sized(5.5F, 3.0F).clientTrackingRange(12).updateInterval(1).build("militarymod:chinook"));

    public static final RegistryObject<EntityType<LittleBirdEntity>> LITTLE_BIRD = ENTITIES.register("little_bird",
            () -> EntityType.Builder.<LittleBirdEntity>of(LittleBirdEntity::new, MobCategory.MISC)
                    .sized(2.6F, 1.8F).clientTrackingRange(12).updateInterval(1).build("militarymod:little_bird"));

    public static void register(IEventBus bus) { ENTITIES.register(bus); }
    private ModEntities() {}
}
