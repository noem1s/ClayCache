// File: src/main/java/com/noem1s/claycache/loot/ModGlobalLootModifiers.java
package com.noem1s.claycache.loot;

import com.noem1s.claycache.ClayCache;
import com.mojang.serialization.Codec;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModGlobalLootModifiers {
    public static final DeferredRegister<Codec<? extends IGlobalLootModifier>> GLM =
            DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, ClayCache.MODID);

    public static final RegistryObject<Codec<PotInventoryModifier>> POT_INVENTORY =
            GLM.register("pot_inventory", PotInventoryModifier.CODEC);

    public static void register(IEventBus eventBus) {
        GLM.register(eventBus);
    }
}