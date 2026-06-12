// File: src/main/java/com/noem1s/claycache/entity/CustomFallingBlockEntity.java
package com.noem1s.claycache.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.entity.IEntityAdditionalSpawnData;
import net.minecraftforge.network.NetworkHooks;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class CustomFallingBlockEntity extends FallingBlockEntity implements IEntityAdditionalSpawnData {

    private float realFallDistance;

    public CustomFallingBlockEntity(EntityType<? extends FallingBlockEntity> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
    }

    public CustomFallingBlockEntity(Level pLevel, double pX, double pY, double pZ, BlockState pBlockState, @Nullable CompoundTag pBlockData) {
        super(ModEntities.CUSTOM_FALLING_BLOCK.get(), pLevel);

        CompoundTag tempNbt = new CompoundTag();
        tempNbt.put("BlockState", NbtUtils.writeBlockState(pBlockState));
        if (pBlockData != null) {
            tempNbt.put("TileEntityData", pBlockData);
        }
        this.readAdditionalSaveData(tempNbt); // This sets this.blockState

        this.blocksBuilding = true;
        this.setPos(pX, pY, pZ);

        // Let the game handle creating the bounding box lazily.
        // Explicitly setting it here can sometimes interfere with entity initialization.
        this.setBoundingBox(new AABB(pX - 0.5, pY, pZ - 0.5, pX + 0.5, pY + 1.0, pZ + 0.5));

        this.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
        this.xo = pX;
        this.yo = pY;
        this.zo = pZ;
        this.setStartPos(this.blockPosition());
    }

    public float getRealFallDistance() {
        return this.realFallDistance;
    }

    @Override
    protected void checkFallDamage(double yDistance, boolean onGround, BlockState state, BlockPos pos) {
        this.realFallDistance = this.fallDistance;
        super.checkFallDamage(yDistance, onGround, state, pos);
    }

    @Override
    public @NotNull EntityType<?> getType() {
        return ModEntities.CUSTOM_FALLING_BLOCK.get();
    }

    @Override
    public @NotNull Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    @Override
    public void writeSpawnData(FriendlyByteBuf buffer) {
        buffer.writeNbt(NbtUtils.writeBlockState(this.getBlockState()));
        if (this.blockData != null) {
            buffer.writeBoolean(true);
            buffer.writeNbt(this.blockData);
        } else {
            buffer.writeBoolean(false);
        }
    }

    @Override
    public void readSpawnData(FriendlyByteBuf buffer) {
        CompoundTag tempNbt = new CompoundTag();
        tempNbt.put("BlockState", buffer.readNbt());
        if (buffer.readBoolean()) {
            tempNbt.put("TileEntityData", buffer.readNbt());
        }
        this.readAdditionalSaveData(tempNbt);
    }

    @Override
    protected void addAdditionalSaveData(@NotNull CompoundTag pCompound) {
        super.addAdditionalSaveData(pCompound);
        pCompound.putFloat("RealFallDistance", this.realFallDistance);
    }

    @Override
    protected void readAdditionalSaveData(@NotNull CompoundTag pCompound) {
        super.readAdditionalSaveData(pCompound);
        this.realFallDistance = pCompound.getFloat("RealFallDistance");
    }
}