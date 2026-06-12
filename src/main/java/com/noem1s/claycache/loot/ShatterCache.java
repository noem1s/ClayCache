package com.noem1s.claycache.loot;

import com.noem1s.claycache.ClayCache;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Mod.EventBusSubscriber(modid = ClayCache.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ShatterCache {
    // We cache the NBT data, not the live capability, to avoid lifecycle issues.
    public static final Map<Long, CompoundTag> CACHE = new ConcurrentHashMap<>();

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        // Clear the cache at the end of the tick to prevent memory leaks 
        // from orphaned block breaks (e.g., breaking in Creative Mode)
        if (event.phase == TickEvent.Phase.END && !CACHE.isEmpty()) {
            CACHE.clear();
        }
    }
}