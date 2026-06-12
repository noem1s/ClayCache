package com.noem1s.claycache;

import com.mojang.logging.LogUtils;
import com.noem1s.claycache.block.ModBlockEntities;
import com.noem1s.claycache.block.ModBlocks;
import com.noem1s.claycache.config.ModCommonConfig; // <-- IMPORT
import com.noem1s.claycache.entity.ModEntities;
import com.noem1s.claycache.inventory.menu.ModMenuTypes;
import com.noem1s.claycache.item.ModItems;
import com.noem1s.claycache.loot.ModGlobalLootModifiers;
import com.noem1s.claycache.recipe.ModRecipes;
import com.noem1s.claycache.util.SoundRegistry;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext; // <-- IMPORT
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig; // <-- IMPORT
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(ClayCache.MODID)
public class ClayCache {
    public static final String MODID = "claycache";
    private static final Logger LOGGER = LogUtils.getLogger();

    public ClayCache() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        // Register the Common Config
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, ModCommonConfig.SPEC);

        // Register Deferred Registers
        ModRecipes.register(modEventBus);
        ModBlocks.register(modEventBus);
        ModItems.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModGlobalLootModifiers.register(modEventBus);
        ModEntities.register(modEventBus);
        ModMenuTypes.register(modEventBus);
        SoundRegistry.register(modEventBus);

        // Register the commonSetup method for modloading
        modEventBus.addListener(this::commonSetup);

        MinecraftForge.EVENT_BUS.register(this);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        LOGGER.info("ClayCache common setup complete.");
    }
}