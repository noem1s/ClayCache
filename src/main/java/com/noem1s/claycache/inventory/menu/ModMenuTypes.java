package com.noem1s.claycache.inventory.menu;

import com.noem1s.claycache.ClayCache;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.network.IContainerFactory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModMenuTypes {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, ClayCache.MODID);

    // --- THIS IS THE FIX (Part 2) ---
    // The method reference is replaced with a lambda to explicitly call the correct constructor.
    public static final RegistryObject<MenuType<DecoratedPotMenu>> DECORATED_POT_MENU =
            registerMenuType("decorated_pot_menu", (id, inv, data) -> new DecoratedPotMenu(id, inv, data));


    private static <T extends AbstractContainerMenu> RegistryObject<MenuType<T>> registerMenuType(String name, IContainerFactory<T> factory) {
        return MENUS.register(name, () -> IForgeMenuType.create(factory));
    }

    public static void register(IEventBus eventBus) {
        MENUS.register(eventBus);
    }
}