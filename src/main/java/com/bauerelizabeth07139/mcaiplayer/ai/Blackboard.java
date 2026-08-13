package com.bauerelizabeth07139.mcaiplayer.ai;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

public class Blackboard {
    private final Player player;
    private final Map<String, Object> data = new ConcurrentHashMap<>();

    private LivingEntity currentTarget;
    private BlockPos targetPosition;
    private BlockPos miningTarget;
    private BlockPos buildingPosition;
    private String currentMode = "IDLE";
    private int foodLevel = 20;
    private float healthLevel = 20.0f;
    private final Queue<String> taskQueue = new ConcurrentLinkedQueue<>();
    private final Map<Item, Integer> requiredItems = new ConcurrentHashMap<>();
    private final Set<BlockPos> knownStructures = ConcurrentHashMap.newKeySet();
    private final Set<BlockPos> visitedPositions = ConcurrentHashMap.newKeySet();
    private float lastActionTime;

    public Blackboard(Player player) {
        this.player = player;
    }

    public LivingEntity getCurrentTarget() { return currentTarget; }
    public void setCurrentTarget(LivingEntity target) { this.currentTarget = target; }
    public BlockPos getTargetPosition() { return targetPosition; }
    public void setTargetPosition(BlockPos pos) { this.targetPosition = pos; }
    public BlockPos getMiningTarget() { return miningTarget; }
    public void setMiningTarget(BlockPos pos) { this.miningTarget = pos; }
    public BlockPos getBuildingPosition() { return buildingPosition; }
    public void setBuildingPosition(BlockPos pos) { this.buildingPosition = pos; }
    public String getCurrentMode() { return currentMode; }
    public void setCurrentMode(String mode) { this.currentMode = mode; }
    public int getFoodLevel() { return foodLevel; }
    public void setFoodLevel(int level) { this.foodLevel = level; }
    public float getHealthLevel() { return healthLevel; }
    public void setHealthLevel(float health) { this.healthLevel = health; }
    public Queue<String> getTaskQueue() { return taskQueue; }
    public Map<Item, Integer> getRequiredItems() { return requiredItems; }
    public Set<BlockPos> getKnownStructures() { return knownStructures; }
    public Set<BlockPos> getVisitedPositions() { return visitedPositions; }
    public float getLastActionTime() { return lastActionTime; }
    public void setLastActionTime(float time) { this.lastActionTime = time; }

    @SuppressWarnings("unchecked")
    public <T> T get(String key, T defaultValue) {
        Object value = data.get(key);
        if (value != null && defaultValue != null && defaultValue.getClass().isAssignableFrom(value.getClass())) {
            return (T) value;
        }
        return defaultValue;
    }

    public void set(String key, Object value) {
        data.put(key, value);
    }

    public void clear() {
        data.clear();
        currentTarget = null;
        targetPosition = null;
        miningTarget = null;
        buildingPosition = null;
        currentMode = "IDLE";
        taskQueue.clear();
        requiredItems.clear();
    }
}
