package com.bauerelizabeth07139.mcaiplayer;

import com.bauerelizabeth07139.mcaiplayer.commands.AiCommand;
import com.bauerelizabeth07139.mcaiplayer.events.ModEventHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

@Mod(McAiPlayerMod.MOD_ID)
public class McAiPlayerMod {
    public static final String MOD_ID = "mcaiplayer";
    private static final Set<net.minecraft.server.level.ServerPlayer> aiControlledPlayers =
            Collections.newSetFromMap(new java.util.WeakHashMap<>());

    public McAiPlayerMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        modEventBus.addListener(this::commonSetup);
        MinecraftForge.EVENT_BUS.register(new events.ModEventHandler());
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
    }

    public static boolean isAIControlled(net.minecraft.server.level.ServerPlayer player) {
        return aiControlledPlayers.contains(player);
    }

    public static void setAIControlled(net.minecraft.server.level.ServerPlayer player, boolean controlled) {
        if (controlled) {
            aiControlledPlayers.add(player);
        } else {
            aiControlledPlayers.remove(player);
        }
    }

    public static Set<net.minecraft.server.level.ServerPlayer> getAIControlledPlayers() {
        return Collections.unmodifiableSet(aiControlledPlayers);
    }
}
