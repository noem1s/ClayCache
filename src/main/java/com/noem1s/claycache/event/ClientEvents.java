package com.noem1s.claycache.event;

import com.noem1s.claycache.ClayCache;
import com.noem1s.claycache.block.ModBlockEntities;
import com.noem1s.claycache.client.gui.DecoratedPotScreen;
import com.noem1s.claycache.client.renderer.CustomFallingBlockRenderer;
import com.noem1s.claycache.client.renderer.FallingDecoratedPotBlockRenderer;
import com.noem1s.claycache.entity.ModEntities;
import com.noem1s.claycache.inventory.menu.ModMenuTypes;
import com.noem1s.claycache.item.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Mod.EventBusSubscriber(modid = ClayCache.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientEvents {

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            MenuScreens.register(ModMenuTypes.DECORATED_POT_MENU.get(), DecoratedPotScreen::new);

            EntityRenderers.register(
                    ModEntities.CUSTOM_FALLING_BLOCK.get(),
                    CustomFallingBlockRenderer::new
            );
        });
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(
                ModBlockEntities.FALLING_DECORATED_POT_ENTITY.get(),
                FallingDecoratedPotBlockRenderer::new
        );
    }

    @SubscribeEvent
    public static void buildCreativeModeTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(ModItems.UNFIRED_DECORATED_POT);
        }
    }

    @Mod.EventBusSubscriber(modid = ClayCache.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
    public static class ForgeEvents {
        @SubscribeEvent(priority = EventPriority.LOWEST) // Run LAST to have the final say.
        public static void onItemTooltip(ItemTooltipEvent event) {
            ItemStack stack = event.getItemStack();
            if (!stack.is(Items.DECORATED_POT)) {
                return;
            }

            List<Component> tooltip = event.getToolTip();
            if (tooltip.isEmpty()) {
                return;
            }

            // 1. Preserve item name and load decorations
            Component itemName = tooltip.get(0);
            CompoundTag blockEntityTag = BlockItem.getBlockEntityData(stack);
            DecoratedPotBlockEntity.Decorations decorations = (blockEntityTag != null)
                    ? DecoratedPotBlockEntity.Decorations.load(blockEntityTag)
                    : DecoratedPotBlockEntity.Decorations.EMPTY;

            if (decorations.equals(DecoratedPotBlockEntity.Decorations.EMPTY)) {
                return;
            }

            // 2. Identify vanilla sherd tooltips to filter them out
            Set<String> vanillaSherdStrings = decorations.sorted()
                    .map(Item::getDescription)
                    .map(Component::getString)
                    .collect(Collectors.toSet());

            // 3. Preserve non-sherd, non-empty tooltips (like "Contents:")
            List<Component> preservedTooltips = new ArrayList<>();
            // Start at 1 to skip the item name
            for (int i = 1; i < tooltip.size(); i++) {
                Component line = tooltip.get(i);
                Integer color = line.getStyle().getColor() != null ? line.getStyle().getColor().getValue() : null;
                boolean isGray = color != null && color.equals(ChatFormatting.GRAY.getColor());
                boolean isVanillaSherd = isGray && vanillaSherdStrings.contains(line.getString());

                // Also check if the line is empty, to remove the vanilla spacing.
                if (!isVanillaSherd && !line.getString().isEmpty()) {
                    preservedTooltips.add(line);
                }
            }

            // 4. Generate our custom, unique, sorted, gold sherd list
            Set<Item> uniqueSherds = new HashSet<>();
            uniqueSherds.add(decorations.front());
            uniqueSherds.add(decorations.back());
            uniqueSherds.add(decorations.left());
            uniqueSherds.add(decorations.right());
            uniqueSherds.remove(Items.BRICK);

            List<Component> customSherdTooltips = uniqueSherds.stream()
                    .sorted(Comparator.comparing(item -> Component.translatable(item.getDescriptionId()).getString()))
                    .map(sherd -> sherd.getDescription().copy().withStyle(ChatFormatting.GOLD))
                    .collect(Collectors.toList());

            // 5. Nuke and rebuild the main tooltip in the correct order
            tooltip.clear();
            tooltip.add(itemName);
            tooltip.addAll(customSherdTooltips);
            tooltip.addAll(preservedTooltips);
        }
    }
}
