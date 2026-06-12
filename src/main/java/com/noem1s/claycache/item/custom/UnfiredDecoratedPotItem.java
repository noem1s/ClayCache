package com.noem1s.claycache.item.custom;

import net.minecraft.world.item.Item;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import java.util.function.Consumer;

public class UnfiredDecoratedPotItem extends Item {
    public UnfiredDecoratedPotItem(Properties pProperties) {
        super(pProperties);
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        // By explicitly providing the default extensions, we are telling Forge
        // to use the standard JSON model rendering pipeline and to NOT look for a
        // BlockEntityWithoutLevelRenderer (BEWLR). This should prevent the game
        // from trying to apply the vanilla decorated pot's special rendering logic.
        consumer.accept(IClientItemExtensions.DEFAULT);
    }
}
