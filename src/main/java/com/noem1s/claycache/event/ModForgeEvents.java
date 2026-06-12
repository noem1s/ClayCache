package com.noem1s.claycache.event;

import com.noem1s.claycache.ClayCache;
import com.noem1s.claycache.config.ModCommonConfig;
import com.noem1s.claycache.util.PotShatterHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = ClayCache.MODID)
public class ModForgeEvents {

    private static final Map<UUID, Integer> creativeFallStartPos = new HashMap<>();

    @SubscribeEvent
    public static void onLivingFall(LivingFallEvent event) {
        if (event.getEntity() instanceof Player player && !player.level().isClientSide && !player.isCreative()) {
            if (event.getDistance() >= ModCommonConfig.PLAYER_CRUSH_FALL_DISTANCE.get()) {
                BlockPos landingPos = player.blockPosition().below();
                PotShatterHelper.shatterPot(player.level(), landingPos);
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        Player player = event.player;
        if (event.phase != TickEvent.Phase.END || player.level().isClientSide) {
            return;
        }

        if (!player.isCreative()) {
            creativeFallStartPos.remove(player.getUUID());
            return;
        }

        UUID playerUUID = player.getUUID();

        // If the player is actively flying, clear their fall data and stop here.
        if (player.getAbilities().flying) {

            creativeFallStartPos.remove(playerUUID);
            return;
        }

        if (!player.onGround() && player.getDeltaMovement().y() < -0.3) {

            creativeFallStartPos.putIfAbsent(playerUUID, player.blockPosition().getY());
        } else if (player.onGround()) {

            if (creativeFallStartPos.containsKey(playerUUID)) {

                int startY = creativeFallStartPos.remove(playerUUID);
                int fallHeight = startY - player.blockPosition().getY();

                if (fallHeight >= ModCommonConfig.PLAYER_CRUSH_FALL_DISTANCE.get()) {
                    BlockPos landingPos = player.blockPosition().below();
                    PotShatterHelper.shatterPot(player.level(), landingPos);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerLogOut(PlayerEvent.PlayerLoggedOutEvent event) {
        // Prevent memory leak if a player disconnects while falling in creative mode
        creativeFallStartPos.remove(event.getEntity().getUUID());
    }
}