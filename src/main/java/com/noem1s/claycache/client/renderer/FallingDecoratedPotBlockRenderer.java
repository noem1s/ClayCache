package com.noem1s.claycache.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.noem1s.claycache.block.FallingDecoratedPotBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.DecoratedPotRenderer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import org.jetbrains.annotations.NotNull;

public class FallingDecoratedPotBlockRenderer implements BlockEntityRenderer<FallingDecoratedPotBlockEntity> {

    private final DecoratedPotRenderer vanillaRenderer;
    private DecoratedPotBlockEntity dummyPot;

    public FallingDecoratedPotBlockRenderer(BlockEntityRendererProvider.Context pContext) {
        this.vanillaRenderer = new DecoratedPotRenderer(pContext);
    }

    @Override
    public void render(@NotNull FallingDecoratedPotBlockEntity pBlockEntity, float pPartialTick, @NotNull PoseStack pPoseStack, @NotNull MultiBufferSource pBufferSource, int pPackedLight, int pPackedOverlay) {
        // To prevent creating a new object every frame, we reuse a dummy entity.
        if (this.dummyPot == null) {
            this.dummyPot = new DecoratedPotBlockEntity(pBlockEntity.getBlockPos(), Blocks.DECORATED_POT.defaultBlockState());
        }
        // The level can change, so we should always set it.
        if (pBlockEntity.hasLevel()) {
            this.dummyPot.setLevel(pBlockEntity.getLevel());
        }

        // The core of the solution: we load the data from our temporary block entity
        // into a vanilla DecoratedPotBlockEntity. This makes it compatible with the vanilla renderer.
        if (pBlockEntity.potData != null) {
            this.dummyPot.load(pBlockEntity.potData);
        }

        // Delegate the actual rendering to an instance of the vanilla renderer.
        this.vanillaRenderer.render(this.dummyPot, pPartialTick, pPoseStack, pBufferSource, pPackedLight, pPackedOverlay);
    }
}