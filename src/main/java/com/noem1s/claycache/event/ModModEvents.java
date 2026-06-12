package com.noem1s.claycache.event;

import com.noem1s.claycache.ClayCache;
import com.noem1s.claycache.item.ModItems;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ClayCache.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModModEvents {

    @SubscribeEvent
    public static void addCreative(BuildCreativeModeTabContentsEvent event) {
        // Check if the current tab being built is the Ingredients tab
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            // Add our unfired pot to the tab
            event.accept(ModItems.UNFIRED_DECORATED_POT);
        }
    }
}
