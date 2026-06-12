package com.noem1s.claycache.event;

import com.noem1s.claycache.ClayCache;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.items.ItemStackHandler;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = ClayCache.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ClientForgeEvents {

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();

        if (!stack.is(Blocks.DECORATED_POT.asItem())) {
            return;
        }

        CompoundTag blockEntityTag = stack.getTagElement(BlockItem.BLOCK_ENTITY_TAG);
        if (blockEntityTag == null) {
            return;
        }

        if (!blockEntityTag.contains("forge:capabilities", Tag.TAG_COMPOUND)) {
            return;
        }
        CompoundTag capabilitiesTag = blockEntityTag.getCompound("forge:capabilities");

        if (!capabilitiesTag.contains("claycache:inventory", Tag.TAG_COMPOUND)) {
            return;
        }
        CompoundTag inventoryNbt = capabilitiesTag.getCompound("claycache:inventory");

        ItemStackHandler handler = new ItemStackHandler();
        handler.deserializeNBT(inventoryNbt);

        List<ItemStack> items = new ArrayList<>();
        for (int i = 0; i < handler.getSlots(); i++) {
            ItemStack itemInSlot = handler.getStackInSlot(i);
            if (!itemInSlot.isEmpty()) {
                items.add(itemInSlot);
            }
        }

        if (items.isEmpty()) {
            // If the pot is empty, do nothing.
        } else {
            // If the pot has items, list them without the indent and in the default color.
            final int displayLimit = 5;
            for (int i = 0; i < Math.min(items.size(), displayLimit); i++) {
                ItemStack item = items.get(i);
                event.getToolTip().add(
                        item.getHoverName().copy().append(" x" + item.getCount())
                );
            }

            if (items.size() > displayLimit) {
                int remaining = items.size() - displayLimit;
                // --- THIS IS THE FIX ---
                // Removed ChatFormatting.GRAY to use the default text color.
                event.getToolTip().add(Component.translatable("container.shulkerBox.more", remaining).withStyle(ChatFormatting.ITALIC));
            }
        }
    }
}