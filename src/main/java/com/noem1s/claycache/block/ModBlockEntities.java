// File: src/main/java/com/noem1s/claycache/block/ModBlockEntities.java
package com.noem1s.claycache.block;

import com.noem1s.claycache.ClayCache;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, ClayCache.MODID);

    public static final RegistryObject<BlockEntityType<FallingDecoratedPotBlockEntity>> FALLING_DECORATED_POT_ENTITY = BLOCK_ENTITIES.register("falling_decorated_pot_entity",
            () -> BlockEntityType.Builder.of(FallingDecoratedPotBlockEntity::new, ModBlocks.FALLING_DECORATED_POT.get()).build(null));

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
    }
}
