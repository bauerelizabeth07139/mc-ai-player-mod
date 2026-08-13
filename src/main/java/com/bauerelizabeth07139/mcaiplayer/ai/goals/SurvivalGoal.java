package com.bauerelizabeth07139.mcaiplayer.ai.goals;

import com.bauerelizabeth07139.mcaiplayer.ai.Blackboard;
import com.bauerelizabeth07139.mcaiplayer.ai.PlayerAIController;
import com.bauerelizabeth07139.mcaiplayer.ai.tasks.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerPlayer;

public class SurvivalGoal implements AIGoal {
    public enum Priority { FOOD, SAFETY, MINING, CRAFTING, CONSUMABLES, EXPLORATION, BOSS }

    private final Player player;
    private final Blackboard blackboard;
    private final Level level;
    private MovementTask movementTask;
    private MiningTask miningTask;
    private CraftingTask craftingTask;
    private CombatTask combatTask;
    private AITask currentTask;

    public SurvivalGoal(Player player, Blackboard blackboard) {
        this.player = player;
        this.blackboard = blackboard;
        this.level = player.level();
        this.movementTask = new MovementTask((ServerPlayer) player);
        this.miningTask = new MiningTask((ServerPlayer) player, movementTask);
        this.craftingTask = new CraftingTask((ServerPlayer) player);
        this.combatTask = new CombatTask((ServerPlayer) player, movementTask);
    }

    @Override
    public boolean canRun() {
        if (!player.isAlive()) return false;
        return "SURVIVAL".equals(blackboard.getCurrentMode());
    }

    @Override
    public void tick() {
        if (!canRun()) return;

        Priority priority = getHighestPriority();
        if (currentTask != null && !currentTask.isComplete()) {
            currentTask.tick();
            if (currentTask.isComplete()) {
                currentTask = null;
            }
            return;
        }

        switch (priority) {
            case FOOD -> handleFood();
            case SAFETY -> handleSafety();
            case MINING -> handleMining();
            case CRAFTING -> handleCrafting();
            case CONSUMABLES -> handleConsumables();
            case EXPLORATION -> handleExploration();
            case BOSS -> handleBoss();
        }
    }

    private Priority getHighestPriority() {
        int food = player.getFoodData().getFoodLevel();
        float health = player.getHealth();
        float maxHealth = player.getMaxHealth();

        if (food <= 6) return Priority.FOOD;
        if (health < maxHealth * 0.5f) return Priority.SAFETY;
        if (!hasBasicTools()) return Priority.CRAFTING;
        if (needsIron()) return Priority.MINING;
        if (needsDiamond()) return Priority.MINING;
        if (needsNetherite()) return Priority.MINING;
        if (needsFood()) return Priority.MINING;
        if (needsConsumables()) return Priority.CONSUMABLES;
        if (!hasExploredNether()) return Priority.EXPLORATION;
        if (!hasKilledDragon()) return Priority.BOSS;
        return Priority.EXPLORATION;
    }

    private boolean hasBasicTools() {
        return hasItem(Items.WOODEN_PICKAXE) || hasItem(Items.STONE_PICKAXE) ||
               hasItem(Items.IRON_PICKAXE) || hasItem(Items.DIAMOND_PICKAXE);
    }

    private boolean hasItem(Items item) {
        for (ItemStack stack : player.getInventory().items) {
            if (stack.getItem() == item) return true;
        }
        return false;
    }

    private boolean needsIron() {
        return !hasItem(Items.IRON_PICKAXE) && !hasItem(Items.IRON_SWORD);
    }

    private boolean needsDiamond() {
        return !hasItem(Items.DIAMOND_PICKAXE) && !hasItem(Items.DIAMOND_SWORD);
    }

    private boolean needsNetherite() {
        return hasItem(Items.DIAMOND_PICKAXE) || hasItem(Items.DIAMOND_SWORD);
    }

    private boolean needsFood() {
        return player.getFoodData().getFoodLevel() < 14;
    }

    private boolean needsConsumables() {
        return !hasItem(Items.ENCHANTED_GOLDEN_APPLE);
    }

    private boolean hasExploredNether() {
        return blackboard.getVisitedPositions().stream()
                .anyMatch(pos -> pos.getY() < 0);
    }

    private boolean hasKilledDragon() {
        return blackboard.get("dragon_killed", false);
    }

    private void handleFood() {
        if (findAndConsumeFood()) {
            return;
        }
        currentTask = new FindFoodTask(player, movementTask);
    }

    private void handleSafety() {
        LivingEntity attacker = blackboard.getCurrentTarget();
        if (attacker != null && attacker.isAlive()) {
            currentTask = combatTask;
            combatTask.setTarget(attacker);
        } else {
            currentTask = new FindSafeSpotTask(player, movementTask);
        }
    }

    private void handleMining() {
        if (needsIron()) {
            currentTask = miningTask;
            miningTask.setTargetOre(net.minecraft.world.level.block.Blocks.IRON_ORE);
        } else if (needsDiamond()) {
            currentTask = miningTask;
            miningTask.setTargetOre(net.minecraft.world.level.block.Blocks.DIAMOND_ORE);
        } else if (needsNetherite()) {
            currentTask = miningTask;
            miningTask.setTargetOre(net.minecraft.world.level.block.Blocks.ANCIENT_DEBRIS);
        } else if (needsFood()) {
            currentTask = new FindFoodTask(player, movementTask);
        }
    }

    private void handleCrafting() {
        currentTask = craftingTask;
        if (!hasItem(Items.WOODEN_PICKAXE)) {
            craftingTask.setRecipeToCraft(Items.WOODEN_PICKAXE);
        } else if (!hasItem(Items.STONE_PICKAXE)) {
            craftingTask.setRecipeToCraft(Items.STONE_PICKAXE);
        } else if (!hasItem(Items.IRON_PICKAXE)) {
            craftingTask.setRecipeToCraft(Items.IRON_PICKAXE);
        } else if (!hasItem(Items.DIAMOND_PICKAXE)) {
            craftingTask.setRecipeToCraft(Items.DIAMOND_PICKAXE);
        }
    }

    private void handleConsumables() {
        currentTask = new ExplorationTask(player, movementTask, blackboard);
    }

    private void handleExploration() {
        currentTask = new ExplorationTask(player, movementTask, blackboard);
    }

    private void handleBoss() {
        currentTask = new BossFightTask(player, movementTask, combatTask);
    }

    private boolean findAndConsumeFood() {
        for (ItemStack stack : player.getInventory().items) {
            if (stack.isEdible()) {
                player.getFoodData().eat(stack.getItem().getFoodProperties().getNutrition(),
                        stack.getItem().getFoodProperties().getSaturationModifier());
                stack.shrink(1);
                return true;
            }
        }
        return false;
    }

    @Override
    public void reset() {
        currentTask = null;
    }
}
