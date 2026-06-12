package com.noem1s.claycache.recipe;

import com.noem1s.claycache.ClayCache;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModRecipes {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, ClayCache.MODID);

    public static final RegistryObject<RecipeSerializer<DecoratedPotSherdRecipe>> DECORATED_POT_SHERD_SERIALIZER =
            SERIALIZERS.register("decorated_pot_sherd_recipe", () -> new SimpleCraftingRecipeSerializer<>(DecoratedPotSherdRecipe::new));

    public static void register(IEventBus eventBus) {
        SERIALIZERS.register(eventBus);
    }
}
