package com.example.militarymod.registry;

import com.example.militarymod.MilitaryMod;
import com.example.militarymod.vehicle.HumveeEntity;
import com.example.militarymod.vehicle.ApacheEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEntities {
    private static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITIES, MilitaryMod.MOD_ID);

    public static final RegistryObject<EntityType<HumveeEntity>> HUMVEE = ENTITIES.register("humvee",
            () -> EntityType.Builder.<HumveeEntity>of(HumveeEntity::new, MobCategory.MISC)
                    .sized(2.0F, 1.6F).clientTrackingRange(10).updateInterval(2).build("militarymod:humvee"));

    public static final RegistryObject<EntityType<ApacheEntity>> APACHE = ENTITIES.register("apache",
            () -> EntityType.Builder.<ApacheEntity>of(ApacheEntity::new, MobCategory.MISC)
                    .sized(4.0F, 2.4F).clientTrackingRange(12).updateInterval(1).build("militarymod:apache"));

    public static void register(IEventBus bus) { ENTITIES.register(bus); }
    private ModEntities() {}
}
