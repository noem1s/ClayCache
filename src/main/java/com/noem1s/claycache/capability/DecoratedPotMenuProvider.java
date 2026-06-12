package com.noem1s.claycache.capability;

import com.noem1s.claycache.inventory.menu.DecoratedPotMenu;
//import com.noem1s.claycache.util.ItemHandlerInventory;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import net.minecraftforge.items.IItemHandler;

import javax.annotation.Nullable;

public class DecoratedPotMenuProvider implements MenuProvider {
    private final DecoratedPotBlockEntity blockEntity;

    public DecoratedPotMenuProvider(DecoratedPotBlockEntity blockEntity) {
        this.blockEntity = blockEntity;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.minecraft.decorated_pot");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int pContainerId, Inventory pPlayerInventory, Player pPlayer) {
        IItemHandler itemHandler = this.blockEntity.getCapability(ModCapabilities.INVENTORY).orElseThrow(() ->
                new IllegalStateException("Inventory capability is missing from DecoratedPotBlockEntity!")
        );

        // Pass the itemHandler directly!
        return new DecoratedPotMenu(pContainerId, pPlayerInventory, itemHandler);
    }
}