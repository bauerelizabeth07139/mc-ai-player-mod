package com.bauerelizabeth07139.mcaiplayer.commands;

import com.bauerelizabeth07139.mcaiplayer.McAiPlayerMod;
import com.bauerelizabeth07139.mcaiplayer.ai.PlayerAIController;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.Map;
import java.util.WeakHashMap;

public class AiCommand {
    private static final Map<ServerPlayer, PlayerAIController> controllers = new WeakHashMap<>();

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("ai")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("start")
                        .then(Commands.argument("mode", StringArgumentType.string())
                                .executes(context -> {
                                    String mode = StringArgumentType.getString(context, "mode").toUpperCase();
                                    return startAI(context.getSource(), mode);
                                })))
                .then(Commands.literal("mode")
                        .then(Commands.argument("mode", StringArgumentType.string())
                                .executes(context -> {
                                    String mode = StringArgumentType.getString(context, "mode").toUpperCase();
                                    return setMode(context.getSource(), mode);
                                })))
                .then(Commands.literal("stop")
                        .executes(context -> stopAI(context.getSource())))
                .then(Commands.literal("status")
                        .executes(context -> showStatus(context.getSource())))
                .then(Commands.literal("list")
                        .executes(context -> listAI(context.getSource())))
        );
    }

    private static int startAI(CommandSourceStack source, String mode) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();

        if (!mode.equals("SURVIVAL") && !mode.equals("BUILDING")) {
            source.sendFailure(Component.literal("Invalid mode. Use: survival or building"));
            return 0;
        }

        PlayerAIController controller = controllers.computeIfAbsent(player, PlayerAIController::new);
        if (controller.isActive()) {
            controller.stop();
        }
        controller.start(mode);
        source.sendSuccess(() -> Component.literal("AI started in " + mode + " mode for " + player.getName().getString()), true);
        return 1;
    }

    private static int setMode(CommandSourceStack source, String mode) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        PlayerAIController controller = controllers.get(player);

        if (controller == null || !controller.isActive()) {
            source.sendFailure(Component.literal("AI is not running for this player. Use /ai start <mode> first."));
            return 0;
        }

        if (!mode.equals("SURVIVAL") && !mode.equals("BUILDING")) {
            source.sendFailure(Component.literal("Invalid mode. Use: survival or building"));
            return 0;
        }

        controller.stop();
        controller.start(mode);
        source.sendSuccess(() -> Component.literal("AI mode changed to " + mode), true);
        return 1;
    }

    private static int stopAI(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        PlayerAIController controller = controllers.get(player);

        if (controller == null || !controller.isActive()) {
            source.sendFailure(Component.literal("AI is not running for this player."));
            return 0;
        }

        controller.stop();
        source.sendSuccess(() -> Component.literal("AI stopped for " + player.getName().getString()), true);
        return 1;
    }

    private static int showStatus(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        PlayerAIController controller = controllers.get(player);

        if (controller == null || !controller.isActive()) {
            source.sendFailure(Component.literal("AI is not running for this player."));
            return 0;
        }

        String status = String.format("Mode: %s | Health: %.1f | Food: %d",
                controller.getCurrentMode(),
                player.getHealth(),
                player.getFoodData().getFoodLevel()
        );
        source.sendSuccess(() -> Component.literal(status), false);
        return 1;
    }

    private static int listAI(CommandSourceStack source) {
        int count = McAiPlayerMod.getAIControlledPlayers().size();
        source.sendSuccess(() -> Component.literal("AI controlled players: " + count), false);
        return 1;
    }
}
