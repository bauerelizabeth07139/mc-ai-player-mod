package com.bauerelizabeth07139.mcaiplayer.events;

import com.bauerelizabeth07139.mcaiplayer.McAiPlayerMod;
import com.bauerelizabeth07139.mcaiplayer.ai.PlayerAIController;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraft.server.level.ServerPlayer;

import java.util.Map;
import java.util.WeakHashMap;

@Mod.EventBusSubscriber(modid = McAiPlayerMod.MOD_ID)
public class ModEventHandler {
    private static final Map<ServerPlayer, PlayerAIController> controllers = new WeakHashMap<>();

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            controllers.computeIfAbsent(player, PlayerAIController::new);
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            PlayerAIController controller = controllers.get(player);
            if (controller != null && controller.isActive()) {
                controller.stop();
            }
            controllers.remove(player);
        }
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            for (ServerPlayer player : McAiPlayerMod.getAIControlledPlayers()) {
                PlayerAIController controller = controllers.get(player);
                if (controller != null && controller.isActive()) {
                    controller.tick();
                }
            }
        }
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        AiCommand.register(event.getDispatcher());
    }
}
