package com.noem1s.claycache.datagen;

import com.noem1s.claycache.ClayCache;
import com.noem1s.claycache.item.ModItems;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraftforge.client.model.generators.ItemModelProvider;
import net.minecraftforge.client.model.generators.ModelFile;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.registries.RegistryObject;

public class ModItemModelProvider extends ItemModelProvider {
    public ModItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, ClayCache.MODID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        // The runData environment can't find 'minecraft:block/decorated_pot_base', so we build the model ourselves.
        // This helper method replicates the geometry of the vanilla pot.
//        unfiredDecoratedPot(ModItems.UNFIRED_DECORATED_POT);
    }

    private void unfiredDecoratedPot(RegistryObject<Item> item) {
        // We define a model from scratch, giving it the geometry of a pot.
        // The textures are all defined as "all", which we will then map to the clay texture.
        getBuilder(item.getId().getPath())
                .parent(new ModelFile.UncheckedModelFile("block/block")) // Use 'block/block' for correct 3D item display transformations.
                .texture("all", "minecraft:block/clay") // Define our texture
                .element() // Pot Body
                    .from(1, 0, 1)
                    .to(15, 16, 15)
                    .allFaces((direction, faceBuilder) -> faceBuilder.texture("#all"))
                .end()
                .element() // Pot Neck - Top
                    .from(5, 16, 5)
                    .to(11, 17, 11)
                    .allFaces((direction, faceBuilder) -> faceBuilder.texture("#all"))
                .end()
                .element()
                    .from(4, 17, 4)
                    .to(6, 20, 12)
                    .allFaces((direction, faceBuilder) -> faceBuilder.texture("#all"))
                .end()
                .element()
                    .from(10, 17, 4)
                    .to(12, 20, 12)
                    .allFaces((direction, faceBuilder) -> faceBuilder.texture("#all"))
                .end()
                .element()
                    .from(6, 17, 4)
                    .to(10, 20, 6)
                    .allFaces((direction, faceBuilder) -> faceBuilder.texture("#all"))
                .end()
                .element()
                    .from(6, 17, 10)
                    .to(10, 20, 12)
                    .allFaces((direction, faceBuilder) -> faceBuilder.texture("#all"))
                .end()
                // Add display transformations to override the 'block/block' parent.
                // We must redefine all transforms because the 'display' tag doesn't merge.
                .transforms()
                    // Third Person (in hand)
                    .transform(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND)
                        .rotation(14, 90, 0)
                        .translation(0, 2, 1)
                        .scale(0.375f)
                    .end()
                    .transform(ItemDisplayContext.THIRD_PERSON_LEFT_HAND)
                        .rotation(14, 90, 0)
                        .translation(0, 2, 1)
                        .scale(0.375f)
                    .end()
                    // First Person (in hand)
                    .transform(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND)
                        .rotation(0, 85, 0)
                        .scale(0.4f)
                    .end()
                    .transform(ItemDisplayContext.FIRST_PERSON_LEFT_HAND)
                        .rotation(0, -95, 0)
                        .scale(0.4f)
                    .end()
                    // Ground (dropped item)
                    .transform(ItemDisplayContext.GROUND)
                        .translation(0, 3, 0)
                        .scale(0.25f)
                    .end()
                    // GUI (hotbar, inventory)
                    .transform(ItemDisplayContext.GUI)
                        .rotation(30, -135, 0)
                        .scale(0.625f)
                    .end()
                    // Fixed (item frame)
                    .transform(ItemDisplayContext.FIXED)
                        .scale(0.5f)
                    .end()
                .end();
    }
}
