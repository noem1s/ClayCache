package com.noem1s.claycache.item;

import com.noem1s.claycache.ClayCache;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, ClayCache.MODID);

    public static final RegistryObject<Item> UNFIRED_DECORATED_POT = ITEMS.register("unfired_decorated_pot",
            () -> new Item(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> UNFIRED_FLOWER_POT = ITEMS.register("unfired_flower_pot",
            () -> new Item(new Item.Properties()));

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
