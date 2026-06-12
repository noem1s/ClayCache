// File: src/main/java/com/noem1s/claycache/datagen/DataGenerators.java
// (This file is MODIFIED)
package com.noem1s.claycache.datagen;

import com.noem1s.claycache.ClayCache;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.concurrent.CompletableFuture;

@Mod.EventBusSubscriber(modid = ClayCache.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class DataGenerators {

    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput packOutput = generator.getPackOutput();
        ExistingFileHelper existingFileHelper = event.getExistingFileHelper();
        CompletableFuture<HolderLookup.Provider> lookupProvider = event.getLookupProvider();
        // We add our new providers to the data generator.
        // The 'event.includeClient()' boolean ensures they only run for the client-side assets.
        ModBlockStateProvider blockStateProvider = new ModBlockStateProvider(packOutput, existingFileHelper);
        generator.addProvider(event.includeClient(), blockStateProvider);
        generator.addProvider(event.includeClient(), new ModItemModelProvider(packOutput, existingFileHelper));
        // generator.addProvider(event.includeServer(), new ModGlobalLootModifierProvider(packOutput)); // You can uncomment this if you have loot modifiers
    }
}