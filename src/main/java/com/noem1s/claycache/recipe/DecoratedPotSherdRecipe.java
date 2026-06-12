package com.noem1s.claycache.recipe;

import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import net.minecraftforge.registries.ForgeRegistries;

public class DecoratedPotSherdRecipe extends CustomRecipe {

    public DecoratedPotSherdRecipe(ResourceLocation pId, CraftingBookCategory pCategory) {
        super(pId, pCategory);
    }

    @Override
    public boolean matches(CraftingContainer pContainer, Level pLevel) {
        if (pContainer.getWidth() != 3 || pContainer.getHeight() != 3) {
            return false;
        }

        ItemStack potStack = pContainer.getItem(4);
        if (!potStack.is(Items.DECORATED_POT)) {
            return false;
        }

        // Check corner slots are empty
        if (!pContainer.getItem(0).isEmpty() || !pContainer.getItem(2).isEmpty() || !pContainer.getItem(6).isEmpty() || !pContainer.getItem(8).isEmpty()) {
            return false;
        }

        ItemStack top = pContainer.getItem(1);
        ItemStack left = pContainer.getItem(3);
        ItemStack right = pContainer.getItem(5);
        ItemStack bottom = pContainer.getItem(7);

        // Check cardinal slots are either empty or a sherd
        if ((!top.isEmpty() && !isSherd(top)) ||
                (!left.isEmpty() && !isSherd(left)) ||
                (!right.isEmpty() && !isSherd(right)) ||
                (!bottom.isEmpty() && !isSherd(bottom))) {
            return false;
        }

        // At least one sherd must be present
        if (top.isEmpty() && left.isEmpty() && right.isEmpty() && bottom.isEmpty()) {
            return false;
        }

        // Check if at least one sherd can be applied
        CompoundTag blockEntityTag = potStack.getTagElement("BlockEntityTag");
        DecoratedPotBlockEntity.Decorations decorations = DecoratedPotBlockEntity.Decorations.load(blockEntityTag);

        if (decorations.front() == Items.BRICK && !top.isEmpty()) return true;
        if (decorations.back() == Items.BRICK && !bottom.isEmpty()) return true;
        if (decorations.left() == Items.BRICK && !left.isEmpty()) return true;
        if (decorations.right() == Items.BRICK && !right.isEmpty()) return true;

        return false; // No sherds can be applied
    }

    @Override
    public ItemStack assemble(CraftingContainer pContainer, RegistryAccess pRegistryAccess) {
        ItemStack potStack = pContainer.getItem(4);
        ItemStack resultPot = potStack.copy();
        CompoundTag blockEntityTag = resultPot.getOrCreateTagElement("BlockEntityTag");
        DecoratedPotBlockEntity.Decorations decorations = DecoratedPotBlockEntity.Decorations.load(blockEntityTag);

        Item back = decorations.back();
        Item left = decorations.left();
        Item right = decorations.right();
        Item front = decorations.front();

        // Slot 1: Top-middle (front)
        ItemStack frontSherdStack = pContainer.getItem(1);
        if (front == Items.BRICK && !frontSherdStack.isEmpty() && isSherd(frontSherdStack)) {
            front = frontSherdStack.getItem();
        }

        // Slot 3: Middle-left (left)
        ItemStack leftSherdStack = pContainer.getItem(3);
        if (left == Items.BRICK && !leftSherdStack.isEmpty() && isSherd(leftSherdStack)) {
            left = leftSherdStack.getItem();
        }

        // Slot 5: Middle-right (right)
        ItemStack rightSherdStack = pContainer.getItem(5);
        if (right == Items.BRICK && !rightSherdStack.isEmpty() && isSherd(rightSherdStack)) {
            right = rightSherdStack.getItem();
        }

        // Slot 7: Bottom-middle (back)
        ItemStack backSherdStack = pContainer.getItem(7);
        if (back == Items.BRICK && !backSherdStack.isEmpty() && isSherd(backSherdStack)) {
            back = backSherdStack.getItem();
        }

        DecoratedPotBlockEntity.Decorations newDecorations = new DecoratedPotBlockEntity.Decorations(back, left, right, front);
        newDecorations.save(blockEntityTag);
        resultPot.addTagElement("BlockEntityTag", blockEntityTag);

        return resultPot;
    }

    private boolean isSherd(ItemStack stack) {
        ResourceLocation itemId = ForgeRegistries.ITEMS.getKey(stack.getItem());
        return itemId != null && itemId.getPath().endsWith("_pottery_sherd");
    }

    @Override
    public boolean canCraftInDimensions(int pWidth, int pHeight) {
        return pWidth == 3 && pHeight == 3;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.DECORATED_POT_SHERD_SERIALIZER.get();
    }
}
