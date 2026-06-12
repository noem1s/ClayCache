// File: src/main/java/com/noem1s/claycache/block/FallingDecoratedPotBlockEntity.java
package com.noem1s.claycache.block;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class FallingDecoratedPotBlockEntity extends BlockEntity {
    // This will hold the NBT data of the original DecoratedPotBlockEntity
    public CompoundTag potData;

    public FallingDecoratedPotBlockEntity(BlockPos pPos, BlockState pBlockState) {
        super(ModBlockEntities.FALLING_DECORATED_POT_ENTITY.get(), pPos, pBlockState);
        this.potData = new CompoundTag();
    }

    @Override
    protected void saveAdditional(CompoundTag pTag) {
        super.saveAdditional(pTag);
        if (this.potData != null) {
            pTag.put("PotData", this.potData);
        }
    }

    @Override
    public void load(CompoundTag pTag) {
        super.load(pTag);
        if (pTag.contains("PotData")) {
            this.potData = pTag.getCompound("PotData");
        }
    }
}