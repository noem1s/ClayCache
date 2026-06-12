// File: src/main/java/com/noem1s/claycache/datagen/ModGlobalLootModifierProvider.java
package com.noem1s.claycache.datagen;

import com.noem1s.claycache.ClayCache;
import com.noem1s.claycache.loot.PotInventoryModifier;
import net.minecraft.data.PackOutput;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.data.GlobalLootModifierProvider;

public class ModGlobalLootModifierProvider extends GlobalLootModifierProvider {
    public ModGlobalLootModifierProvider(PackOutput output) {
        // FIX: We call the super constructor with the Forge namespace, not our mod's.
        // This ensures the generated JSON is placed in `data/forge/loot_modifiers`.
        super(output, "forge");
    }

    @Override
    protected void start() {
        // This is the condition that checks if the block being broken is a Decorated Pot.
        // The name "pot_inventory" here matches the registration in ModGlobalLootModifiers.
        add("pot_inventory", new PotInventoryModifier(new LootItemCondition[]{
                LootItemBlockStatePropertyCondition.hasBlockStateProperties(Blocks.DECORATED_POT).build()
        }));
    }
}
