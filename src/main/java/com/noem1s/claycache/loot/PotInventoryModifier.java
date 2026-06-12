// File: src/main/java/com/noem1s/claycache/loot/PotInventoryModifier.java
package com.noem1s.claycache.loot;

import com.google.common.base.Suppliers;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

public class PotInventoryModifier extends LootModifier {

    public static final Supplier<Codec<PotInventoryModifier>> CODEC = Suppliers.memoize(() ->
            RecordCodecBuilder.create(inst -> codecStart(inst).apply(inst, PotInventoryModifier::new)));

    public PotInventoryModifier(LootItemCondition[] conditionsIn) {
        super(conditionsIn);
    }

    @Override
    protected @NotNull ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedDrops, LootContext context) {
        long posKey = context.getParam(LootContextParams.BLOCK_ENTITY).getBlockPos().asLong();
        CompoundTag inventoryNbt = ShatterCache.CACHE.remove(posKey);

        if (inventoryNbt == null || inventoryNbt.isEmpty()) {
            return generatedDrops;
        }

        boolean isSilkTouch = generatedDrops.stream().anyMatch(stack -> stack.is(Blocks.DECORATED_POT.asItem()));

        if (isSilkTouch) {
            for (ItemStack stack : generatedDrops) {
                if (stack.is(Blocks.DECORATED_POT.asItem())) {
                    CompoundTag blockEntityTag = stack.getOrCreateTagElement("BlockEntityTag");
                    CompoundTag capabilitiesTag = blockEntityTag.contains("forge:capabilities", CompoundTag.TAG_COMPOUND)
                            ? blockEntityTag.getCompound("forge:capabilities")
                            : new CompoundTag();

                    capabilitiesTag.put("claycache:inventory", inventoryNbt);
                    blockEntityTag.put("forge:capabilities", capabilitiesTag);

                    break;
                }
            }
        } else {
            // Recreate the handler from NBT to safely extract items.
            ItemStackHandler handler = new ItemStackHandler();
            handler.deserializeNBT(inventoryNbt);

            for (int i = 0; i < handler.getSlots(); i++) {
                ItemStack stack = handler.getStackInSlot(i);
                if (!stack.isEmpty()) {
                    generatedDrops.add(stack);
                }
            }
        }

        return generatedDrops;
    }

    @Override
    public Codec<? extends IGlobalLootModifier> codec() {
        return CODEC.get();
    }
}
