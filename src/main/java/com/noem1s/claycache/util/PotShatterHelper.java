package com.noem1s.claycache.util;

import com.noem1s.claycache.capability.ModCapabilities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.ItemStackHandler;

public class PotShatterHelper {

    public static void shatterPot(Level level, BlockPos pos) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        BlockState blockState = level.getBlockState(pos);
        if (!blockState.is(Blocks.DECORATED_POT)) return;

        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof DecoratedPotBlockEntity potBE) {
            serverLevel.playSound(null, pos, SoundEvents.DECORATED_POT_SHATTER, SoundSource.BLOCKS, 1.0f, 1.0f);
            level.levelEvent(2001, pos, Block.getId(blockState));

            CompoundTag potData = potBE.saveWithFullMetadata();
            potBE.getCapability(ModCapabilities.INVENTORY).ifPresent(handler -> {
                CompoundTag inventoryNbt = ((ItemStackHandler) handler).serializeNBT();
                if (!inventoryNbt.isEmpty()) {
                    CompoundTag capabilitiesTag = potData.contains("forge:capabilities", Tag.TAG_COMPOUND)
                            ? potData.getCompound("forge:capabilities")
                            : new CompoundTag();
                    capabilitiesTag.put("claycache:inventory", inventoryNbt);
                    potData.put("forge:capabilities", capabilitiesTag);
                }
            });

            DecoratedPotBlockEntity.Decorations decorations = DecoratedPotBlockEntity.Decorations.load(potData);
            Block.popResource(serverLevel, pos, decorations.back().getDefaultInstance());
            Block.popResource(serverLevel, pos, decorations.left().getDefaultInstance());
            Block.popResource(serverLevel, pos, decorations.right().getDefaultInstance());
            Block.popResource(serverLevel, pos, decorations.front().getDefaultInstance());

            if (potData.contains("forge:capabilities", CompoundTag.TAG_COMPOUND)) {
                CompoundTag capabilitiesTag = potData.getCompound("forge:capabilities");
                if (capabilitiesTag.contains("claycache:inventory", CompoundTag.TAG_COMPOUND)) {
                    CompoundTag inventoryTag = capabilitiesTag.getCompound("claycache:inventory");
                    ItemStackHandler handler = new ItemStackHandler();
                    handler.deserializeNBT(inventoryTag);
                    for (int i = 0; i < handler.getSlots(); i++) {
                        ItemStack stack = handler.getStackInSlot(i);
                        if (!stack.isEmpty()) {
                            Block.popResource(serverLevel, pos, stack);
                        }
                    }
                }
            }

            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        }
    }
}
