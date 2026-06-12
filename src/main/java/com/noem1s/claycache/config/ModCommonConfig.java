package com.noem1s.claycache.config;

import net.minecraftforge.common.ForgeConfigSpec;
import java.util.List;

public class ModCommonConfig {
    public static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> FRAGILE_PROJECTILES;
    public static final ForgeConfigSpec.ConfigValue<Integer> SHATTER_FALL_DISTANCE;
    public static final ForgeConfigSpec.ConfigValue<Double> PLAYER_CRUSH_FALL_DISTANCE;
    public static final ForgeConfigSpec.ConfigValue<Double> ARROW_VELOCITY_THRESHOLD;
    public static final ForgeConfigSpec.ConfigValue<Double> POT_PIERCING_VELOCITY_RETENTION;

    static {
        BUILDER.push("Interactions");

        FRAGILE_PROJECTILES = BUILDER
                .comment("A list of projectile entity registry names that are too fragile to shatter decorated pots.",
                        "These projectiles will simply bounce off or break upon hitting the pot.",
                        "Example: \"minecraft:snowball\", \"farmersdelight:tomato\"")
                .defineListAllowEmpty(
                        "fragileProjectiles",
                        List.of(
                                "minecraft:snowball",
                                "minecraft:egg",
                                "minecraft:potion",
                                "minecraft:experience_bottle",
                                "minecraft:ender_pearl",
                                "minecraft:llama_spit",
                                "minecraft:fishing_bobber"
                        ),
                        obj -> obj instanceof String
                );

        SHATTER_FALL_DISTANCE = BUILDER
                .comment("The fall distance (in blocks) required for a falling decorated pot to shatter upon landing.")
                .defineInRange("shatterFallDistance", 3, 1, 256);

        PLAYER_CRUSH_FALL_DISTANCE = BUILDER
                .comment("The fall distance (in blocks) required for a player to crush a decorated pot by landing on it.")
                .defineInRange("playerCrushFallDistance", 4.0, 1.0, 256.0);

        ARROW_VELOCITY_THRESHOLD = BUILDER
                .comment("The minimum velocity squared required for a projectile to pierce and shatter a pot.")
                .defineInRange("arrowVelocityThreshold", 0.1, 0.0, 10.0);

        POT_PIERCING_VELOCITY_RETENTION = BUILDER
                .comment("The multiplier applied to a projectile's velocity after it pierces a pot (e.g., 0.80 = 80% speed retained).")
                .defineInRange("potPiercingVelocityRetention", 0.80, 0.0, 1.0);

        BUILDER.pop();
        SPEC = BUILDER.build();
    }
}