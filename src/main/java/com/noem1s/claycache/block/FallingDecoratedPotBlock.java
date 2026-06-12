package com.noem1s.claycache.block;

import com.noem1s.claycache.capability.ModCapabilities;
import com.noem1s.claycache.config.ModCommonConfig;
import com.noem1s.claycache.entity.CustomFallingBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity; // Import LivingEntity
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.DecoratedPotBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class FallingDecoratedPotBlock extends BaseEntityBlock implements Fallable {

    public static final DirectionProperty HORIZONTAL_FACING = BlockStateProperties.HORIZONTAL_FACING;
    private static final VoxelShape VANILLA_POT_SHAPE = Blocks.DECORATED_POT.getShape(Blocks.DECORATED_POT.defaultBlockState(), null, null, null);
    private static final int FALL_DELAY = 2;


    public FallingDecoratedPotBlock(Properties pProperties) {
        super(pProperties);
        this.registerDefaultState(this.stateDefinition.any().setValue(HORIZONTAL_FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> pBuilder) {
        pBuilder.add(HORIZONTAL_FACING);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(@NotNull BlockPos pPos, @NotNull BlockState pState) {
        return new FallingDecoratedPotBlockEntity(pPos, pState);
    }

    @Override
    public @NotNull VoxelShape getShape(@NotNull BlockState pState, @NotNull BlockGetter pLevel, @NotNull BlockPos pPos, @NotNull CollisionContext pContext) {
        return Shapes.empty();
    }

    @Override
    public @NotNull VoxelShape getCollisionShape(@NotNull BlockState pState, @NotNull BlockGetter pLevel, @NotNull BlockPos pPos, @NotNull CollisionContext pContext) {
        return VANILLA_POT_SHAPE;
    }

    @Override
    public @NotNull RenderShape getRenderShape(BlockState pState) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public void onPlace(BlockState pState, @NotNull Level pLevel, @NotNull BlockPos pPos, @NotNull BlockState pOldState, boolean pIsMoving) {
        pLevel.scheduleTick(pPos, this, FALL_DELAY);
    }

    @Override
    public @NotNull BlockState updateShape(BlockState pState, @NotNull Direction pFacing, @NotNull BlockState pFacingState, @NotNull LevelAccessor pLevel, @NotNull BlockPos pCurrentPos, @NotNull BlockPos pFacingPos) {
        pLevel.scheduleTick(pCurrentPos, this, FALL_DELAY);
        return super.updateShape(pState, pFacing, pFacingState, pLevel, pCurrentPos, pFacingPos);
    }

    @Override
    public void tick(BlockState pState, @NotNull ServerLevel pLevel, @NotNull BlockPos pPos, @NotNull RandomSource pRandom) {
        if (isFree(pLevel.getBlockState(pPos.below())) && pPos.getY() >= pLevel.getMinBuildHeight()) {
            BlockEntity be = pLevel.getBlockEntity(pPos);
            if (be instanceof FallingDecoratedPotBlockEntity fallingBE && fallingBE.potData != null) {
                CompoundTag potData = fallingBE.potData;

                CustomFallingBlockEntity entity = new CustomFallingBlockEntity(
                        pLevel,
                        (double)pPos.getX() + 0.5,
                        (double)pPos.getY(),
                        (double)pPos.getZ() + 0.5,
                        pState,
                        potData
                );

                pLevel.setBlock(pPos, pState.getFluidState().createLegacyBlock(), 3);
                pLevel.addFreshEntity(entity);
            }
        }
    }


    @Override
    public void onLand(@NotNull Level pLevel, @NotNull BlockPos pPos, @NotNull BlockState pState, @NotNull BlockState pHitState, @NotNull FallingBlockEntity pFallingBlock) {
        float fallDistance = pFallingBlock.fallDistance;
        if (pFallingBlock instanceof CustomFallingBlockEntity customEntity) {
            fallDistance = customEntity.getRealFallDistance();
        }

        // Apply 1 heart (2.0 health points) of damage to any LivingEntity in the landing area
        pLevel.getEntitiesOfClass(LivingEntity.class, pFallingBlock.getBoundingBox()).forEach(entity -> {
            if (entity.getId() != pFallingBlock.getId()) { // Compare entity IDs
                entity.hurt(pLevel.damageSources().fallingBlock(pFallingBlock), 2.0F); // Pass the FallingBlockEntity itself
            }
        });

        if (pFallingBlock.blockData == null) {
            pFallingBlock.discard();
            return;
        }

        if (fallDistance > ModCommonConfig.SHATTER_FALL_DISTANCE.get()) {
            this.shatterPot(pLevel, pPos, pFallingBlock);

            BlockPos posBelow = pPos.below();
            BlockState stateBelow = pLevel.getBlockState(posBelow);
            if (stateBelow.is(Blocks.DECORATED_POT)) {
                this.shatterPotAt(pLevel, posBelow);
            }
        } else {
            CompoundTag blockData = pFallingBlock.blockData;
            pFallingBlock.discard();

            BlockState fallingState = pFallingBlock.getBlockState();
            Direction facing = fallingState.hasProperty(HORIZONTAL_FACING) ? fallingState.getValue(HORIZONTAL_FACING) : Direction.NORTH;

            pLevel.setBlock(pPos, Blocks.DECORATED_POT.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, facing), 3);

            BlockEntity newBe = pLevel.getBlockEntity(pPos);
            if (newBe != null) {
                newBe.load(blockData);
                newBe.setChanged();
            }
        }
    }

    private void shatterPot(@NotNull Level level, @NotNull BlockPos pos, @NotNull FallingBlockEntity fallingBlock) {
        if (!(level instanceof ServerLevel serverLevel) || fallingBlock.blockData == null) {
            fallingBlock.discard();
            if (level instanceof ServerLevel) level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
            return;
        }

        this.dropPotContents(serverLevel, pos, fallingBlock.blockData);

        fallingBlock.discard();
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
    }

    private void shatterPotAt(@NotNull Level level, @NotNull BlockPos pos) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof DecoratedPotBlockEntity potBE)) {
            return;
        }

        // --- THIS IS THE FIX ---
        // We must explicitly serialize the inventory capability, as saveWithFullMetadata does not.
        CompoundTag potData = potBE.saveWithFullMetadata();
        potBE.getCapability(ModCapabilities.INVENTORY).ifPresent(handler -> {
            CompoundTag inventoryNbt = ((ItemStackHandler) handler).serializeNBT();
            if (!inventoryNbt.isEmpty()) {
                CompoundTag capabilitiesTag = potData.contains("forge:capabilities", Tag.TAG_COMPOUND)
                        ? potData.getCompound("forge:capabilities")
                        : new CompoundTag();
                capabilitiesTag.put("claycache:inventory", inventoryNbt);
                potData.put("forge:capabilities", capabilitiesTag);
            }
        });
        // --- END OF FIX ---

        this.dropPotContents(serverLevel, pos, potData);

        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
    }

    private void dropPotContents(ServerLevel serverLevel, BlockPos pos, CompoundTag potData) {
        serverLevel.playSound(null, pos, SoundEvents.DECORATED_POT_SHATTER, SoundSource.BLOCKS, 1.0F, 1.0F);
        serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.DECORATED_POT.defaultBlockState()), pos.getX() + 0.5D, pos.getY() + 0.2D, pos.getZ() + 0.5D, 30, 0.3D, 0.0D, 0.3D, 0.0D);


        DecoratedPotBlockEntity.Decorations decorations = DecoratedPotBlockEntity.Decorations.load(potData);
        Block.popResource(serverLevel, pos, decorations.back().getDefaultInstance());
        Block.popResource(serverLevel, pos, decorations.left().getDefaultInstance());
        Block.popResource(serverLevel, pos, decorations.right().getDefaultInstance());
        Block.popResource(serverLevel, pos, decorations.front().getDefaultInstance());

        if (potData.contains("forge:capabilities", CompoundTag.TAG_COMPOUND)) {
            CompoundTag capabilitiesTag = potData.getCompound("forge:capabilities");
            if (capabilitiesTag.contains("claycache:inventory", CompoundTag.TAG_COMPOUND)) {
                CompoundTag inventoryTag = capabilitiesTag.getCompound("claycache:inventory");
                ItemStackHandler handler = new ItemStackHandler();
                handler.deserializeNBT(inventoryTag);
                for (int i = 0; i < handler.getSlots(); i++) {
                    ItemStack stack = handler.getStackInSlot(i);
                    if (!stack.isEmpty()) {
                        Block.popResource(serverLevel, pos, stack);
                    }
                }
            }
        }
    }

    public static boolean isFree(BlockState pState) {
        return pState.isAir()
                || pState.is(Blocks.FIRE)
                || pState.getFluidState().is(Fluids.WATER)
                || pState.canBeReplaced();
    }
}