package com.noem1s.claycache.compat;

import com.noem1s.claycache.ClayCache;
import com.noem1s.claycache.recipe.DecoratedPotSherdRecipe;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.ICraftingGridHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.extensions.vanilla.crafting.ICraftingCategoryExtension;
import mezz.jei.api.registration.IVanillaCategoryExtensionRegistration;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@JeiPlugin
public class ClayCacheJeiPlugin implements IModPlugin {

    @Override
    public ResourceLocation getPluginUid() {
        return new ResourceLocation(ClayCache.MODID, "jei_plugin");
    }

    // Tell JEI: "When you see the real DecoratedPotSherdRecipe from the JSON, use our custom drawer"
    @Override
    public void registerVanillaCategoryExtensions(IVanillaCategoryExtensionRegistration registration) {
        registration.getCraftingCategory().addCategoryExtension(DecoratedPotSherdRecipe.class, recipe -> new SherdRecipeExtension());
    }

    // Our custom drawer that handles the cycling logic!
    private static class SherdRecipeExtension implements ICraftingCategoryExtension {
        @Override
        public void setRecipe(IRecipeLayoutBuilder builder, ICraftingGridHelper craftingGridHelper, IFocusGroup focuses) {

            // Gather all sherds in the game
            List<ItemStack> allSherds = ForgeRegistries.ITEMS.getValues().stream()
                    .filter(item -> {
                        ResourceLocation id = ForgeRegistries.ITEMS.getKey(item);
                        return id != null && id.getPath().endsWith("_pottery_sherd");
                    })
                    .map(ItemStack::new)
                    .toList();

            if (allSherds.isEmpty()) return;

            // Create offset lists
            List<ItemStack> topSherds = new ArrayList<>(allSherds);
            List<ItemStack> leftSherds = new ArrayList<>(allSherds);
            List<ItemStack> rightSherds = new ArrayList<>(allSherds);
            List<ItemStack> bottomSherds = new ArrayList<>(allSherds);

            Collections.rotate(leftSherds, 5);
            Collections.rotate(rightSherds, 2);
            Collections.rotate(bottomSherds, 7);

            // Generate output pots that EXACTLY match the current sherd cycle
            List<ItemStack> outputPots = new ArrayList<>();
            for (int i = 0; i < allSherds.size(); i++) {
                ItemStack pot = new ItemStack(Items.DECORATED_POT);
                DecoratedPotBlockEntity.Decorations decorations = new DecoratedPotBlockEntity.Decorations(
                        bottomSherds.get(i).getItem(), // Back (Bottom slot)
                        leftSherds.get(i).getItem(),   // Left (Left slot)
                        rightSherds.get(i).getItem(),  // Right (Right slot)
                        topSherds.get(i).getItem()     // Front (Top slot)
                );
                decorations.save(pot.getOrCreateTagElement("BlockEntityTag"));
                outputPots.add(pot);
            }

            // Build the 3x3 input grid (A list of 9 lists)
            List<List<ItemStack>> inputs = new ArrayList<>();
            for (int i = 0; i < 9; i++) {
                inputs.add(List.of(ItemStack.EMPTY)); // Fill with empty by default
            }
            inputs.set(1, topSherds);
            inputs.set(3, leftSherds);
            inputs.set(4, List.of(new ItemStack(Items.DECORATED_POT))); // Center pot
            inputs.set(5, rightSherds);
            inputs.set(7, bottomSherds);

            // Apply the inputs and cycling outputs to the JEI Grid
            craftingGridHelper.createAndSetInputs(builder, inputs, 3, 3);
            craftingGridHelper.createAndSetOutputs(builder, outputPots);
        }
    }
}