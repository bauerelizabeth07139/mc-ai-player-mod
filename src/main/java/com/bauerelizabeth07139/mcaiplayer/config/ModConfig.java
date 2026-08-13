package com.bauerelizabeth07139.mcaiplayer.config;

import com.bauerelizabeth07139.mcaiplayer.McAiPlayerMod;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;

@Mod.EventBusSubscriber(modid = McAiPlayerMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ModConfig {
    public static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.DoubleValue AI_SPEED_MULTIPLIER;
    public static final ForgeConfigSpec.DoubleValue BUILDING_RANGE;
    public static final ForgeConfigSpec.IntValue MINING_RANGE;
    public static final ForgeConfigSpec.IntValue TICK_INTERVAL;
    public static final ForgeConfigSpec.BooleanValue ENABLE_COMBAT;
    public static final ForgeConfigSpec.BooleanValue ENABLE_BUILDING;
    public static final ForgeConfigSpec.BooleanValue ENABLE_EXPLORATION;

    static {
        BUILDER.push("AI Player Configuration");

        AI_SPEED_MULTIPLIER = BUILDER
                .comment("Speed multiplier for AI actions (1.0 = normal)")
                .defineInRange("aiSpeedMultiplier", 1.0, 0.1, 5.0);

        BUILDING_RANGE = BUILDER
                .comment("Maximum range for building operations in blocks")
                .defineInRange("buildingRange", 64.0, 16.0, 256.0);

        MINING_RANGE = BUILDER
                .comment("Maximum range for mining operations in blocks")
                .defineInRange("miningRange", 32, 8, 128);

        TICK_INTERVAL = BUILDER
                .comment("Ticks between AI decision making (20 = 1 second)")
                .defineInRange("tickInterval", 5, 1, 100);

        ENABLE_COMBAT = BUILDER
                .comment("Enable combat behaviors")
                .define("enableCombat", true);

        ENABLE_BUILDING = BUILDER
                .comment("Enable building behaviors")
                .define("enableBuilding", true);

        ENABLE_EXPLORATION = BUILDER
                .comment("Enable exploration behaviors")
                .define("enableExploration", true);

        BUILDER.pop();
        SPEC = BUILDER.build();
    }

    @SubscribeEvent
    public static void onConfigLoad(ModConfigEvent event) {
    }
}
