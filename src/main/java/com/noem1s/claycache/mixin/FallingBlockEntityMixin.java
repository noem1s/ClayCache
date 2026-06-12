package com.noem1s.claycache.mixin;

import com.noem1s.claycache.util.PotShatterHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FallingBlockEntity.class)
public abstract class FallingBlockEntityMixin {

    @Shadow private BlockState blockState; // This is private in FallingBlockEntity

    // Inject before the move method to shatter the pot
    @Inject(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/item/FallingBlockEntity;move(Lnet/minecraft/world/entity/MoverType;Lnet/minecraft/world/phys/Vec3;)V", shift = At.Shift.BEFORE))
    private void claycache_shatterPotBeforeMove(CallbackInfo ci) {
        FallingBlockEntity self = (FallingBlockEntity)(Object)this;
        Level level = self.level();

        // Check if the falling block is an Anvil
        if (this.blockState.getBlock() instanceof AnvilBlock) {

            // Calculate the exact 3D area the anvil will occupy during THIS tick's downward movement
            AABB nextBox = self.getBoundingBox().expandTowards(self.getDeltaMovement());

            // Get the integer grid bounds of that area
            int minX = Mth.floor(nextBox.minX);
            int maxX = Mth.floor(nextBox.maxX);
            int minY = Mth.floor(nextBox.minY);
            int maxY = Mth.floor(nextBox.maxY);
            int minZ = Mth.floor(nextBox.minZ);
            int maxZ = Mth.floor(nextBox.maxZ);

            // Check all blocks inside that projected movement area
            for (int x = minX; x <= maxX; x++) {
                for (int y = minY; y <= maxY; y++) {
                    for (int z = minZ; z <= maxZ; z++) {
                        BlockPos pos = new BlockPos(x, y, z);
                        BlockState state = level.getBlockState(pos);

                        // If the anvil's hitbox is going to touch a pot this tick, shatter it!
                        if (claycache_isPot(state)) {
                            if (!level.isClientSide) {
                                PotShatterHelper.shatterPot(level, pos);
                            } else {
                                // Predictively remove on the client to prevent ghost collisions (stuttering)
                                level.removeBlock(pos, false);
                            }
                        }
                    }
                }
            }
        }
    }

    // Redirect the call to FallingBlockEntity#onGround() within the tick method
    // (This acts as a failsafe just in case the AABB math barely missed a corner case)
    @Redirect(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/item/FallingBlockEntity;onGround()Z"))
    private boolean claycache_redirectFallingBlockEntityOnGround(FallingBlockEntity instance) {
        Level level = instance.level();

        if (this.blockState.getBlock() instanceof AnvilBlock) {
            BlockPos currentPos = instance.blockPosition();
            BlockPos belowPos = currentPos.below();

            if (claycache_isPot(level.getBlockState(belowPos))) {
                return false;
            }
        }
        return instance.onGround();
    }

    /**
     * Checks if the given BlockState represents a Decorated Pot.
     */
    @Unique
    private boolean claycache_isPot(BlockState state) {
        return state.is(Blocks.DECORATED_POT);
    }
}