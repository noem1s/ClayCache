package com.noem1s.claycache.event;

import com.mojang.logging.LogUtils;
import com.noem1s.claycache.ClayCache;
import com.noem1s.claycache.block.FallingDecoratedPotBlock;
import com.noem1s.claycache.block.FallingDecoratedPotBlockEntity;
import com.noem1s.claycache.block.ModBlocks;
import com.noem1s.claycache.capability.DecoratedPotInventoryProvider;
import com.noem1s.claycache.capability.DecoratedPotMenuProvider;
import com.noem1s.claycache.capability.ModCapabilities;
import com.noem1s.claycache.util.SoundRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.network.NetworkHooks;

@Mod.EventBusSubscriber(modid = ClayCache.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ModEvents {

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();
        if (player.isShiftKeyDown()) { // Check if player is sneaking
            return; // Allow default behavior (e.g., block placement)
        }

        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);

        if (state.is(Blocks.DECORATED_POT)) {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof DecoratedPotBlockEntity pot) {
                pot.getCapability(ModCapabilities.INVENTORY).ifPresent(inventory -> {
                    if (!level.isClientSide()) {
                        RandomSource random = level.getRandom();
                        float pitch = 0.8F + random.nextFloat() * 0.4F; // Pitch between 0.8 and 1.2
                        level.playSound(null, pos, SoundRegistry.DECORATED_POT_OPEN.get(), SoundSource.BLOCKS, 0.4F, pitch);
                        NetworkHooks.openScreen(
                                (ServerPlayer) player,
                                new DecoratedPotMenuProvider(pot),
                                pos
                        );
                    }
                    event.setCanceled(true);
                    event.setCancellationResult(InteractionResult.SUCCESS);
                });
            }
        }
    }

    @SubscribeEvent
    public static void onAttachCapabilities(AttachCapabilitiesEvent<BlockEntity> event) {
        if (event.getObject() instanceof DecoratedPotBlockEntity) {
            DecoratedPotInventoryProvider provider = new DecoratedPotInventoryProvider(event.getObject());
            event.addCapability(
                    ResourceLocation.fromNamespaceAndPath(ClayCache.MODID, "inventory"),
                    provider
            );
            event.addListener(provider::invalidate);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (!event.getState().is(Blocks.DECORATED_POT) || event.getPlayer() == null || event.getPlayer() instanceof FakePlayer) {
            return;
        }

        Level level = (Level) event.getLevel();
        BlockPos pos = event.getPos();
        Player player = event.getPlayer();
        BlockEntity blockEntity = level.getBlockEntity(pos);

        if (blockEntity instanceof DecoratedPotBlockEntity pot) {
            pot.getCapability(ModCapabilities.INVENTORY).ifPresent(handler -> {
                CompoundTag inventoryNbt = ((ItemStackHandler) handler).serializeNBT();
                boolean hasItems = !inventoryNbt.isEmpty() && !inventoryNbt.getList("Items", Tag.TAG_COMPOUND).isEmpty();

                if (!hasItems) {
                    // Pot is empty, let vanilla handle it.
                    // Creative: breaks and drops nothing.
                    // Survival: shatters and drops sherds.
                    return;
                }

                // Pot has items.
                ItemStack heldItem = player.getMainHandItem();
                boolean isSilkTouch = heldItem.getEnchantmentLevel(net.minecraft.world.item.enchantment.Enchantments.SILK_TOUCH) > 0;
                boolean isCreative = player.isCreative();
                boolean isBrokenByHand = heldItem.isEmpty();

                boolean shouldPreservePot = isCreative || isSilkTouch || isBrokenByHand;

                if (shouldPreservePot) {
                    event.setCanceled(true);
                    level.setBlock(pos, Blocks.AIR.defaultBlockState(), level.isClientSide ? 11 : 3);

                    ItemStack potStack = new ItemStack(Blocks.DECORATED_POT);
                    pot.saveToItem(potStack);

                    CompoundTag blockEntityTag = potStack.getOrCreateTagElement("BlockEntityTag");
                    CompoundTag capabilitiesTag = blockEntityTag.contains("forge:capabilities", Tag.TAG_COMPOUND)
                            ? blockEntityTag.getCompound("forge:capabilities")
                            : new CompoundTag();
                    capabilitiesTag.put("claycache:inventory", inventoryNbt);
                    blockEntityTag.put("forge:capabilities", capabilitiesTag);

                    if (!level.isClientSide) {
                        Block.popResource(level, pos, potStack);
                    }

                } else {
                    // This is the "shatter" case for survival mode when using a non-silk-touch tool.
                    ItemStackHandler tempHandler = new ItemStackHandler();
                    tempHandler.deserializeNBT(inventoryNbt);

                    for (int i = 0; i < tempHandler.getSlots(); i++) {
                        ItemStack stack = tempHandler.getStackInSlot(i);
                        if (!stack.isEmpty()) {
                            if (!level.isClientSide) {
                                Block.popResource(level, pos, stack);
                            }
                        }
                    }
                }
            });
        }
    }


    @SubscribeEvent
    public static void onNeighborNotify(BlockEvent.NeighborNotifyEvent event) {
        Level level = (Level) event.getLevel();
        BlockPos notifiedPos = event.getPos();
        BlockPos potPos = notifiedPos.above();
        BlockState potState = level.getBlockState(potPos);

        if (potState.is(Blocks.DECORATED_POT)) {
            if (FallingDecoratedPotBlock.isFree(level.getBlockState(potPos.below()))) {
                swapToFallingBlock(level, potPos, potState);
            }
        }
    }

    @SubscribeEvent
    public static void onEntityPlace(BlockEvent.EntityPlaceEvent event) {
        if (!event.getPlacedBlock().is(Blocks.DECORATED_POT)) {
            return;
        }

        Level level = (Level) event.getLevel();
        BlockPos pos = event.getPos();

        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof DecoratedPotBlockEntity pot) {
            ItemStack placedStack = ItemStack.EMPTY;
            if (event.getEntity() instanceof Player player) {
                ItemStack mainHand = player.getMainHandItem();
                ItemStack offHand = player.getOffhandItem();
                if (mainHand.is(Blocks.DECORATED_POT.asItem())) placedStack = mainHand;
                else if (offHand.is(Blocks.DECORATED_POT.asItem())) placedStack = offHand;
            } else if (event.getEntity() instanceof LivingEntity livingEntity) {
                placedStack = livingEntity.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND);
                if (!placedStack.is(Blocks.DECORATED_POT.asItem()))
                    placedStack = livingEntity.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND);
            }

            if (!placedStack.isEmpty() && placedStack.hasTag()) {
                CompoundTag blockEntityTag = placedStack.getTagElement("BlockEntityTag");
                if (blockEntityTag != null && blockEntityTag.contains("forge:capabilities", Tag.TAG_COMPOUND)) {
                    CompoundTag capabilitiesTag = blockEntityTag.getCompound("forge:capabilities");
                    if (capabilitiesTag.contains("claycache:inventory", Tag.TAG_COMPOUND)) {
                        CompoundTag inventoryNbt = capabilitiesTag.getCompound("claycache:inventory");
                        if (!inventoryNbt.isEmpty()) {
                            pot.getCapability(ModCapabilities.INVENTORY).ifPresent(handler -> {
                                if (handler instanceof ItemStackHandler itemStackHandler) {
                                    itemStackHandler.deserializeNBT(inventoryNbt);
                                }
                            });
                        }
                    }
                }
            }
        }

        if (FallingDecoratedPotBlock.isFree(level.getBlockState(pos.below()))) {
            swapToFallingBlock(level, pos, level.getBlockState(pos));
        }
    }

    private static void swapToFallingBlock(Level level, BlockPos pos, BlockState potState) {
        if (level.isClientSide) return;

        BlockEntity originalBE = level.getBlockEntity(pos);
        if (!(originalBE instanceof DecoratedPotBlockEntity pot)) {
            return;
        }

        CompoundTag potData = pot.saveWithFullMetadata();

        pot.getCapability(ModCapabilities.INVENTORY).ifPresent(handler -> {
            CompoundTag inventoryNbt = ((ItemStackHandler) handler).serializeNBT();
            if (!inventoryNbt.isEmpty()) {
                CompoundTag capabilitiesTag = potData.contains("forge:capabilities", Tag.TAG_COMPOUND)
                        ? potData.getCompound("forge:capabilities")
                        : new CompoundTag();
                capabilitiesTag.put("claycache:inventory", inventoryNbt);
                potData.put("forge:capabilities", capabilitiesTag);
            }
        });

        Direction facing = potState.hasProperty(BlockStateProperties.HORIZONTAL_FACING) ? potState.getValue(BlockStateProperties.HORIZONTAL_FACING) : Direction.NORTH;
        level.setBlock(pos, ModBlocks.FALLING_DECORATED_POT.get().defaultBlockState().setValue(FallingDecoratedPotBlock.HORIZONTAL_FACING, facing), 3);

        BlockEntity newBE = level.getBlockEntity(pos);
        if (newBE instanceof FallingDecoratedPotBlockEntity fallingBE) {
            fallingBE.potData = potData;
            fallingBE.setChanged();
        }
    }
}
