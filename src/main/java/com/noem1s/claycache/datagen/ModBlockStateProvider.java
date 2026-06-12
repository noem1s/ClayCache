// File: src/main/java/com/noem1s/claycache/datagen/ModBlockStateProvider.java
package com.noem1s.claycache.datagen;

import com.noem1s.claycache.ClayCache;
import com.noem1s.claycache.block.ModBlocks;
import net.minecraft.data.PackOutput;
import net.minecraftforge.client.model.generators.BlockModelBuilder;
import net.minecraftforge.client.model.generators.BlockStateProvider;
import net.minecraftforge.client.model.generators.ConfiguredModel;
import net.minecraftforge.common.data.ExistingFileHelper;

public class ModBlockStateProvider extends BlockStateProvider {
    public ModBlockStateProvider(PackOutput output, ExistingFileHelper exFileHelper) {
        super(output, ClayCache.MODID, exFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        // This block is rendered by a BlockEntity, so it needs an empty block model and NO item model.
        // Using `getVariantBuilder` instead of `simpleBlock` ensures that NO item model is automatically generated for this block,
        // which was causing the conflict with our actual item.

        // 1. Create an empty model file for the block itself.
        BlockModelBuilder emptyModel = models().getBuilder("block/falling_decorated_pot");

        // 2. Create the blockstate file that points to this empty model.
        getVariantBuilder(ModBlocks.FALLING_DECORATED_POT.get())
                .partialState().addModels(new ConfiguredModel(emptyModel));
    }
}