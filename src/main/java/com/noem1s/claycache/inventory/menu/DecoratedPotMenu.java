package com.noem1s.claycache.inventory.menu;

//import com.noem1s.claycache.util.ItemHandlerInventory;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DecoratedPotBlock;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.SlotItemHandler;

public class DecoratedPotMenu extends AbstractContainerMenu {
    private static final int SLOTS = 9;


    // CLIENT-SIDE constructor
    public DecoratedPotMenu(int pContainerId, Inventory pPlayerInventory, FriendlyByteBuf pExtraData) {
        // Give the client a dummy ItemStackHandler instead of a SimpleContainer
        this(pContainerId, pPlayerInventory, new ItemStackHandler(SLOTS));
    }

    // This is the SERVER-SIDE constructor, called by the MenuProvider.
    public DecoratedPotMenu(int pContainerId, Inventory pPlayerInventory, IItemHandler itemHandler) {
        super(ModMenuTypes.DECORATED_POT_MENU.get(), pContainerId);

        // Add pot slots using your custom PotSlot (which now extends SlotItemHandler)
        // Notice the coordinates (62, 17) are EXACTLY the same as the Dispenser!
        for(int i = 0; i < 3; ++i) {
            for(int j = 0; j < 3; ++j) {
                this.addSlot(new PotSlot(itemHandler, j + i * 3, 62 + j * 18, 17 + i * 18));
            }
        }

        // Add player inventory slots (These still use vanilla Slot because the player's inventory IS a vanilla Container)
        for(int i = 0; i < 3; ++i) {
            for(int j = 0; j < 9; ++j) {
                this.addSlot(new Slot(pPlayerInventory, j + i * 9 + 9, 8 + j * 18, 84 + i * 18));
            }
        }

        // Add player hotbar slots
        for(int i = 0; i < 9; ++i) {
            this.addSlot(new Slot(pPlayerInventory, i, 8 + i * 18, 142));
        }
    }


    @Override
    public ItemStack quickMoveStack(net.minecraft.world.entity.player.Player pPlayer, int pIndex) {
        ItemStack itemstack = ItemStack.EMPTY;
        Slot slot = this.slots.get(pIndex);
        if (slot != null && slot.hasItem()) {
            ItemStack itemstack1 = slot.getItem();
            itemstack = itemstack1.copy();
            if (pIndex < SLOTS) {
                if (!this.moveItemStackTo(itemstack1, SLOTS, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.slots.get(0).mayPlace(itemstack1) || !this.moveItemStackTo(itemstack1, 0, SLOTS, false)) {
                return ItemStack.EMPTY;
            }

            if (itemstack1.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }

        return itemstack;
    }

    @Override
    public boolean stillValid(net.minecraft.world.entity.player.Player pPlayer) {
        // Since IItemHandler doesn't have a stillValid method, we just return true.
        // The BlockEntity distance check is handled by Forge automatically in most cases.
        return true;
    }

    @Override
    public void removed(net.minecraft.world.entity.player.Player pPlayer) {
        super.removed(pPlayer);

    }

    private static class PotSlot extends SlotItemHandler {
        public PotSlot(IItemHandler itemHandler, int pIndex, int pX, int pY) {
            super(itemHandler, pIndex, pX, pY);
        }

        @Override
        public boolean mayPlace(ItemStack pStack) {
            if (pStack.getItem() instanceof BlockItem blockItem) {
                if (blockItem.getBlock() instanceof ShulkerBoxBlock || blockItem.getBlock() instanceof DecoratedPotBlock) {
                    return false;
                }
            }
            return super.mayPlace(pStack);
        }
    }
}