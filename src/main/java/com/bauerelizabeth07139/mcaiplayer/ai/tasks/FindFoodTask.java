package com.bauerelizabeth07139.mcaiplayer.ai.tasks;

import com.bauerelizabeth07139.mcaiplayer.ai.Blackboard;
import com.bauerelizabeth07139.mcaiplayer.config.ModConfig;
import com.bauerelizabeth07139.mcaiplayer.McAiPlayerMod;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;

public class FindFoodTask implements AITask {
    private final ServerPlayer player;
    private final MovementTask movementTask;
    private final Level level;
    private Status status;
    private boolean complete;
    private int harvestCooldown;

    public enum Status { SEARCHING_FOOD, HARVESTING, CONSUMING }

    public FindFoodTask(Player player, MovementTask movementTask) {
        this.player = (ServerPlayer) player;
        this.movementTask = movementTask;
        this.level = player.level();
        this.status = Status.SEARCHING_FOOD;
        this.complete = false;
    }

    @Override
    public void tick() {
        if (complete) return;
        if (harvestCooldown > 0) harvestCooldown--;

        switch (status) {
            case SEARCHING_FOOD -> searchForFood();
            case HARVESTING -> harvestFood();
            case CONSUMING -> consumeFood();
        }
    }

    private void searchForFood() {
        for (ItemStack stack : player.getInventory().items) {
            if (stack.isEdible() && stack.getCount() > 0) {
                status = Status.CONSUMING;
                return;
            }
        }

        List<BlockPos> nearbyFood = findNearbyFoodBlocks();
        if (!nearbyFood.isEmpty()) {
            BlockPos nearest = nearbyFood.get(0);
            movementTask.moveTo(nearest);
            status = Status.HARVESTING;
        } else {
            complete = true;
        }
    }

    private void harvestFood() {
        if (harvestCooldown > 0) return;

        BlockPos playerPos = player.blockPosition();
        for (BlockPos pos : BlockPos.withinManhattan(playerPos, 3, 2, 3)) {
            if (isFoodBlock(level.getBlockState(pos).getBlock())) {
                level.destroyBlock(pos, true, player);
                harvestCooldown = 5;
                break;
            }
        }
        status = Status.SEARCHING_FOOD;
    }

    private void consumeFood() {
        for (ItemStack stack : player.getInventory().items) {
            if (stack.isEdible() && stack.getCount() > 0) {
                player.getFoodData().eat(
                        stack.getItem().getFoodProperties().getNutrition(),
                        stack.getItem().getFoodProperties().getSaturationModifier()
                );
                stack.shrink(1);
                complete = true;
                return;
            }
        }
    }

    private List<BlockPos> findNearbyFoodBlocks() {
        List<BlockPos> result = new java.util.ArrayList<>();
        BlockPos playerPos = player.blockPosition();
        int range = 16;

        for (int x = -range; x <= range; x++) {
            for (int y = -4; y <= 4; y++) {
                for (int z = -range; z <= range; z++) {
                    BlockPos pos = playerPos.offset(x, y, z);
                    if (isFoodBlock(level.getBlockState(pos).getBlock())) {
                        result.add(pos);
                    }
                }
            }
        }
        result.sort((a, b) -> Double.compare(
                a.distSqr(playerPos), b.distSqr(playerPos)
        ));
        return result;
    }

    private boolean isFoodBlock(Block block) {
        return block == Blocks.WHEAT || block == Blocks.CARROTS || block == Blocks.POTATOES ||
               block == Blocks.BEETROOTS || block == Blocks.SWEET_BERRY_BUSH || block == Blocks.GRASS;
    }

    @Override
    public boolean isComplete() { return complete || status == Status.CONSUMING; }
    @Override
    public void reset() { status = Status.SEARCHING_FOOD; complete = false; }
}
