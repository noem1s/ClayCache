package com.noem1s.claycache.capability;

import com.mojang.logging.LogUtils;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.INBTSerializable;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class DecoratedPotInventoryProvider implements ICapabilityProvider, INBTSerializable<CompoundTag> {

    private final BlockEntity blockEntity;
    // --- THIS IS THE REVERT ---
    // We are back to using a standard ItemStackHandler. The validation is now in the GUI Slot.
    private final ItemStackHandler itemHandler;
    private LazyOptional<IItemHandler> optional;
    private boolean hasLoadedFromStash = false;

    public DecoratedPotInventoryProvider(BlockEntity blockEntity) {
        this.blockEntity = blockEntity;
        this.itemHandler = new ItemStackHandler(9) {
            @Override
            protected void onContentsChanged(int slot) {
                if (DecoratedPotInventoryProvider.this.blockEntity != null) {
                    DecoratedPotInventoryProvider.this.blockEntity.setChanged();
                }
                super.onContentsChanged(slot);
            }
        };
        this.optional = LazyOptional.of(() -> this.itemHandler);

        if (this.blockEntity != null && this.blockEntity.getLevel() != null && !this.blockEntity.getLevel().isClientSide()) {
            CompoundTag persistentData = this.blockEntity.getPersistentData();
            CompoundTag tempNbt = persistentData.getCompound("claycache_temp_inventory_nbt");
            if (!tempNbt.isEmpty()) {
                this.loadFromStash(tempNbt);
            }
        }
    }

    public void loadFromStash(CompoundTag tempNbt) {
        if (hasLoadedFromStash) return;

        if (!tempNbt.isEmpty()) {
            deserializeNBT(tempNbt);
            this.hasLoadedFromStash = true;
            if (this.blockEntity != null) {
                this.blockEntity.getPersistentData().remove("claycache_temp_inventory_nbt");
                this.blockEntity.setChanged();
            }
        }
    }

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (cap == ModCapabilities.INVENTORY) {
            if (!this.optional.isPresent()) {
                this.optional = LazyOptional.of(() -> this.itemHandler);
            }
            return optional.cast();
        }
        return LazyOptional.empty();
    }

    @Override
    public CompoundTag serializeNBT() {
        return itemHandler.serializeNBT();
    }

    @Override
    public void deserializeNBT(CompoundTag nbt) {
        itemHandler.deserializeNBT(nbt);
    }

    public void invalidate() {
        optional.invalidate();
    }
}
