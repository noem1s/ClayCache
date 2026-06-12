// File: src/main/java/com/noem1s/claycache/block/ModBlocks.java
package com.noem1s.claycache.block;

import com.noem1s.claycache.ClayCache;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ClayCache.MODID);

    // This is an internal block used to handle the falling logic for the decorated pot.
    // It is not intended to be placed by players, so it will not have a corresponding item.
    public static final RegistryObject<Block> FALLING_DECORATED_POT = registerBlock("falling_decorated_pot",
            () -> new FallingDecoratedPotBlock(BlockBehaviour.Properties.copy(Blocks.DECORATED_POT)));

    private static <T extends Block> RegistryObject<T> registerBlock(String name, Supplier<T> block) {
        return BLOCKS.register(name, block);
    }

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}
