package com.noem1s.claycache.event;

import com.noem1s.claycache.block.FallingDecoratedPotBlock;
import com.noem1s.claycache.config.ModCommonConfig;
import com.noem1s.claycache.util.PotShatterHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DecoratedPotBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = "claycache", bus = Mod.EventBusSubscriber.Bus.FORGE)
public class WorldInteractionEvents {

    private static boolean isPot(BlockState state) {
        Block block = state.getBlock();
        return block instanceof DecoratedPotBlock || block instanceof FallingDecoratedPotBlock;
    }

    private static boolean isFragile(Projectile projectile) {
        ResourceLocation typeId = ForgeRegistries.ENTITY_TYPES.getKey(projectile.getType());
        if (typeId != null) {
            return ModCommonConfig.FRAGILE_PROJECTILES.get().contains(typeId.toString());
        }
        return false;
    }

    /**
     * Handles projectiles hitting and piercing through rows of decorated pots.
     */
    @SubscribeEvent
    public static void onProjectileImpact(ProjectileImpactEvent event) {
        if (event.isCanceled()) return;

        Projectile projectile = event.getProjectile();

        if (isFragile(projectile)) {
            return;
        }

        if (event.getRayTraceResult() instanceof BlockHitResult blockHitResult) {
            Level level = projectile.level();
            BlockPos initialHitPos = blockHitResult.getBlockPos();
            BlockState initialHitState = level.getBlockState(initialHitPos);

            if (isPot(initialHitState)) {
                Vec3 motion = projectile.getDeltaMovement();

                // If it's an arrow moving too slowly, let vanilla handle it
                if (projectile instanceof AbstractArrow && motion.lengthSqr() < ModCommonConfig.ARROW_VELOCITY_THRESHOLD.get()) {
                    return;
                }

                // We are piercing! Cancel the event to prevent the projectile from stopping in the first pot.
                event.setCanceled(true);

                Vec3 currentPos = projectile.position();
                Vec3 endPos = currentPos.add(motion);

                ClipContext context = new ClipContext(currentPos, endPos, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, projectile);
                BlockHitResult hit = level.clip(context);

                while (hit.getType() == HitResult.Type.BLOCK) {
                    BlockPos pos = hit.getBlockPos();
                    BlockState state = level.getBlockState(pos);

                    if (isPot(state)) {
                        // Break the pot on the server (drops items, plays sounds, etc.)
                        PotShatterHelper.shatterPot(level, pos);

                        // --- THE FIX ---
                        // Predictively remove the pot on the client side.
                        // This prevents the arrow from hitting a "ghost" pot on the next tick
                        // before the server's block-break network packet arrives.
                        if (level.isClientSide) {
                            level.removeBlock(pos, false);
                        }

                        // Slow down the projectile slightly to simulate resistance
                        motion = motion.scale(ModCommonConfig.POT_PIERCING_VELOCITY_RETENTION.get());
                        projectile.setDeltaMovement(motion);

                        // --- THE FIX ---
                        // Force the server to immediately sync this new velocity to the client
                        projectile.hasImpulse = true;

                        // If the arrow lost too much speed punching through pots, stop piercing
                        if (motion.lengthSqr() < ModCommonConfig.ARROW_VELOCITY_THRESHOLD.get()) {
                            break;
                        }

                        // Update the end trajectory based on the new reduced speed
                        endPos = currentPos.add(motion);

                        // Nudge the start position slightly forward to avoid re-hitting the exact same block
                        Vec3 dir = motion.normalize();
                        currentPos = hit.getLocation().add(dir.scale(0.01));

                        // Re-evaluate the raytrace for the rest of the tick's movement
                        context = new ClipContext(currentPos, endPos, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, projectile);
                        hit = level.clip(context);

                    } else {
                        // We hit a solid, non-pot block behind the pots
                        break;
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void onExplosionDetonate(ExplosionEvent.Detonate event) {
        Level level = event.getLevel();
        List<BlockPos> affectedBlocks = event.getAffectedBlocks();
        List<BlockPos> potsToShatter = new ArrayList<>();

        for (BlockPos pos : affectedBlocks) {
            if (isPot(level.getBlockState(pos))) {
                potsToShatter.add(pos);
            }
        }

        if (!potsToShatter.isEmpty()) {
            for (BlockPos pos : potsToShatter) {
                PotShatterHelper.shatterPot(level, pos);
                affectedBlocks.remove(pos);
            }
        }
    }
}