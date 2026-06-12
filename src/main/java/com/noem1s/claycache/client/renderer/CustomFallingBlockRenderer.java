// File: src/main/java/com/noem1s/claycache/client/renderer/CustomFallingBlockRenderer.java
package com.noem1s.claycache.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.noem1s.claycache.block.FallingDecoratedPotBlock;
import com.noem1s.claycache.block.ModBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.FallingBlockRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture; // Import this for NO_OVERLAY
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class CustomFallingBlockRenderer extends EntityRenderer<FallingBlockEntity> {

    private final EntityRenderer<FallingBlockEntity> vanillaRenderer;
    private final BlockEntityRenderer<DecoratedPotBlockEntity> potRenderer;
    private final DecoratedPotBlockEntity fakePot; // A fake BE for rendering

    public CustomFallingBlockRenderer(EntityRendererProvider.Context pContext) {
        super(pContext);
        this.shadowRadius = 0.5F; // Inherited from vanilla FallingBlockRenderer
        this.vanillaRenderer = new FallingBlockRenderer(pContext);

        BlockEntityRenderDispatcher blockEntityRenderDispatcher = Minecraft.getInstance().getBlockEntityRenderDispatcher();

        // We still get the VANILLA pot renderer, as that's what we want to use
        this.potRenderer = blockEntityRenderDispatcher.getRenderer(new DecoratedPotBlockEntity(BlockPos.ZERO, Blocks.DECORATED_POT.defaultBlockState()));

        // We still use a VANILLA pot as our "dummy" for rendering
        this.fakePot = new DecoratedPotBlockEntity(BlockPos.ZERO, Blocks.DECORATED_POT.defaultBlockState());
    }

    @Override
    public void render(FallingBlockEntity pEntity, float pEntityYaw, float pPartialTicks, PoseStack pPoseStack, MultiBufferSource pBuffer, int pPackedLight) {
        BlockState blockstate = pEntity.getBlockState();

        // We check if the falling block is YOUR custom falling pot
        if (blockstate.is(ModBlocks.FALLING_DECORATED_POT.get()) && this.potRenderer != null) {

            // Check if the falling entity has our BlockEntity data
            CompoundTag blockData = pEntity.blockData;
            if (blockData != null) {
                // Load the sherd and inventory data into our fake pot
                this.fakePot.load(blockData);

                // Render the fake pot using its real renderer
                pPoseStack.pushPose();
                pPoseStack.translate(-0.5D, 0.0D, -0.5D);

                // --- THIS IS THE FIX ---
                if (blockstate.hasProperty(FallingDecoratedPotBlock.HORIZONTAL_FACING)) {
                    Direction facing = blockstate.getValue(FallingDecoratedPotBlock.HORIZONTAL_FACING);
                    // This logic mirrors the DecoratedPotBlockEntityRenderer to ensure the orientation is correct.
                    float rotation = 180.0F - facing.toYRot();
                    pPoseStack.translate(0.5, 0.5, 0.5); // Translate to the center of the block
                    pPoseStack.mulPose(Axis.YP.rotationDegrees(rotation)); // Rotate around the Y-axis
                    pPoseStack.translate(-0.5, -0.5, -0.5); // Translate back
                }
                // --- END OF FIX ---

                // --- FIX: Use OverlayTexture.NO_OVERLAY explicitly ---
                this.potRenderer.render(this.fakePot, pPartialTicks, pPoseStack, pBuffer, pPackedLight, OverlayTexture.NO_OVERLAY);
                pPoseStack.popPose();

                return; // We are done
            }
        }

        // --- FALLBACK ---
        // If it's not our pot, or if blockData was null, render as sand
        // Note: The vanillaRenderer will only render if its BlockState has RenderShape.MODEL,
        // which our FALLING_DECORATED_POT does not (it's INVISIBLE).
        // So this fallback will effectively do nothing for our custom pot if blockData is null.
        this.vanillaRenderer.render(pEntity, pEntityYaw, pPartialTicks, pPoseStack, pBuffer, pPackedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(FallingBlockEntity pEntity) {
        return this.vanillaRenderer.getTextureLocation(pEntity);
    }
}