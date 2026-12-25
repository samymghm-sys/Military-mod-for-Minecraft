package com.example.militarymod.registry;

import com.example.militarymod.MilitaryMod;
import com.example.militarymod.infantry.SoldierEntity;
import com.example.militarymod.vehicle.HumveeEntity;
import com.example.militarymod.vehicle.M113Entity;
import com.example.militarymod.vehicle.StrykerEntity;
import com.example.militarymod.vehicle.MilitaryTruckEntity;
import com.example.militarymod.vehicle.MilitaryTrailerEntity;
import com.example.militarymod.vehicle.ApacheEntity;
import com.example.militarymod.vehicle.BlackHawkEntity;
import com.example.militarymod.vehicle.ChinookEntity;
import com.example.militarymod.vehicle.LittleBirdEntity;
import com.example.militarymod.vehicle.AbramsTankEntity;
import com.example.militarymod.vehicle.T90TankEntity;
import com.example.militarymod.vehicle.LeopardTankEntity;
import com.example.militarymod.vehicle.ChallengerTankEntity;\nimport com.example.militarymod.vehicle.DshKEmplacementEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEntities {
    private static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITIES, MilitaryMod.MOD_ID);

    public static final RegistryObject<EntityType<SoldierEntity>> SOLDIER = ENTITIES.register("soldier",
            () -> EntityType.Builder.<SoldierEntity>of(SoldierEntity::new, MobCategory.CREATURE)
                    .sized(0.6F, 1.95F).clientTrackingRange(8).updateInterval(3).build("militarymod:soldier"));

    public static final RegistryObject<EntityType<MilitaryTruckEntity>> MILITARY_TRUCK = ENTITIES.register("military_truck",
            () -> EntityType.Builder.<MilitaryTruckEntity>of(MilitaryTruckEntity::new, MobCategory.MISC)
                    .sized(2.4F, 2.1F).clientTrackingRange(10).updateInterval(2).build("militarymod:military_truck"));

    public static final RegistryObject<EntityType<MilitaryTrailerEntity>> MILITARY_TRAILER = ENTITIES.register("military_trailer",
            () -> EntityType.Builder.<MilitaryTrailerEntity>of(MilitaryTrailerEntity::new, MobCategory.MISC)
                    .sized(2.1F, 1.5F).clientTrackingRange(10).updateInterval(2).build("militarymod:military_trailer"));

    public static final RegistryObject<EntityType<M113Entity>> M113 = ENTITIES.register("m113_apc",
            () -> EntityType.Builder.<M113Entity>of(M113Entity::new, MobCategory.MISC)
                    .sized(2.5F, 2.0F).clientTrackingRange(12).updateInterval(2).build("militarymod:m113_apc"));
    public static final RegistryObject<EntityType<StrykerEntity>> STRYKER = ENTITIES.register("stryker_apc",
            () -> EntityType.Builder.<StrykerEntity>of(StrykerEntity::new, MobCategory.MISC)
                    .sized(2.6F, 2.0F).clientTrackingRange(12).updateInterval(2).build("militarymod:stryker_apc"));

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

    public static final RegistryObject<EntityType<AbramsTankEntity>> M1_ABRAMS = ENTITIES.register("m1_abrams",
            () -> EntityType.Builder.<AbramsTankEntity>of(AbramsTankEntity::new, MobCategory.MISC)
                    .sized(3.0F, 2.4F).clientTrackingRange(12).updateInterval(2).build("militarymod:m1_abrams"));
    public static final RegistryObject<EntityType<T90TankEntity>> T90 = ENTITIES.register("t90",
            () -> EntityType.Builder.<T90TankEntity>of(T90TankEntity::new, MobCategory.MISC)
                    .sized(3.0F, 2.4F).clientTrackingRange(12).updateInterval(2).build("militarymod:t90"));
    public static final RegistryObject<EntityType<LeopardTankEntity>> LEOPARD = ENTITIES.register("leopard_2a6",
            () -> EntityType.Builder.<LeopardTankEntity>of(LeopardTankEntity::new, MobCategory.MISC)
                    .sized(3.0F, 2.4F).clientTrackingRange(12).updateInterval(2).build("militarymod:leopard_2a6"));
    public static final RegistryObject<EntityType<DshKEmplacementEntity>> DSHK_TURRET = ENTITIES.register("dshk_turret",
            () -> EntityType.Builder.<DshKEmplacementEntity>of(DshKEmplacementEntity::new, MobCategory.MISC)
                    .sized(0.9F, 1.5F).clientTrackingRange(10).updateInterval(1).build("militarymod:dshk_turret"));

    public static final RegistryObject<EntityType<ChallengerTankEntity>> CHALLENGER = ENTITIES.register("challenger_2",
            () -> EntityType.Builder.<ChallengerTankEntity>of(ChallengerTankEntity::new, MobCategory.MISC)
                    .sized(3.0F, 2.4F).clientTrackingRange(12).updateInterval(2).build("militarymod:challenger_2"));

    public static void register(IEventBus bus) { ENTITIES.register(bus); }
    private ModEntities() {}
}
