package com.bauerelizabeth07139.mcaiplayer.ai;

import com.bauerelizabeth07139.mcaiplayer.ai.goals.BuildingGoal;
import com.bauerelizabeth07139.mcaiplayer.ai.goals.SurvivalGoal;
import com.bauerelizabeth07139.mcaiplayer.config.ModConfig;
import com.bauerelizabeth07139.mcaiplayer.McAiPlayerMod;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class PlayerAIController {
    private final ServerPlayer player;
    private final Blackboard blackboard;
    private final Level level;
    private SurvivalGoal survivalGoal;
    private BuildingGoal buildingGoal;
    private Goal currentGoal;
    private int tickCounter;
    private boolean active;

    public PlayerAIController(ServerPlayer player) {
        this.player = player;
        this.level = player.level();
        this.blackboard = new Blackboard(player);
        this.active = false;
        this.tickCounter = 0;
        init();
    }

    private void init() {
        this.survivalGoal = new SurvivalGoal(player, blackboard);
        this.buildingGoal = new BuildingGoal(player, blackboard);
        this.currentGoal = null;
    }

    public void start(String mode) {
        McAiPlayerMod.setAIControlled(player, true);
        this.active = true;
        blackboard.setCurrentMode(mode);
        updateGoal();
        sendMessage("AI Controller started in mode: " + mode);
    }

    public void stop() {
        this.active = false;
        this.currentGoal = null;
        blackboard.clear();
        McAiPlayerMod.setAIControlled(player, false);
        sendMessage("AI Controller stopped");
    }

    public void tick() {
        if (!active || !player.isAlive()) {
            return;
        }

        tickCounter++;

        if (tickCounter < ModConfig.TICK_INTERVAL.get()) {
            return;
        }
        tickCounter = 0;

        updateBlackboard();
        updateGoal();
        executeCurrentGoal();
    }

    private void updateBlackboard() {
        blackboard.setHealthLevel(player.getHealth());
        blackboard.setFoodLevel(player.getFoodData().getFoodLevel());

        if (player.getLastAttacker() != null && player.getLastAttacker().isAlive()) {
            blackboard.setCurrentTarget(player.getLastAttacker());
        }
    }

    private void updateGoal() {
        String mode = blackboard.getCurrentMode();
        if ("SURVIVAL".equals(mode)) {
            if (currentGoal != survivalGoal) {
                currentGoal = survivalGoal;
            }
        } else if ("BUILDING".equals(mode)) {
            if (currentGoal != buildingGoal) {
                buildingGoal.reset();
                currentGoal = buildingGoal;
            }
        }
    }

    private void executeCurrentGoal() {
        if (currentGoal == null) {
            return;
        }

        if (currentGoal instanceof SurvivalGoal) {
            survivalGoal.tick();
        } else if (currentGoal instanceof BuildingGoal) {
            buildingGoal.tick();
        }
    }

    public boolean isActive() { return active; }
    public String getCurrentMode() { return blackboard.getCurrentMode(); }
    public Blackboard getBlackboard() { return blackboard; }

    private void sendMessage(String msg) {
        if (player instanceof ServerPlayer sp) {
            sp.sendSystemMessage(net.minecraft.network.chat.Component.literal("[AI] " + msg), true);
        }
    }
}
