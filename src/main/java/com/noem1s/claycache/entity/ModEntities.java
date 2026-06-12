// File: src/main/java/com/noem1s/claycache/entity/ModEntities.java
package com.noem1s.claycache.entity;

import com.noem1s.claycache.ClayCache;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ClayCache.MODID);

    // Register our new entity
    public static final RegistryObject<EntityType<CustomFallingBlockEntity>> CUSTOM_FALLING_BLOCK =
            ENTITIES.register("custom_falling_block",
                    () -> EntityType.Builder.<CustomFallingBlockEntity>of(CustomFallingBlockEntity::new, MobCategory.MISC)
                            .sized(0.98F, 0.98F) // Same size as a block
                            .clientTrackingRange(10) // Standard tracking
                            .updateInterval(20) // Standard update
                            .build("custom_falling_block"));

    public static void register(IEventBus eventBus) {
        ENTITIES.register(eventBus);
    }
}