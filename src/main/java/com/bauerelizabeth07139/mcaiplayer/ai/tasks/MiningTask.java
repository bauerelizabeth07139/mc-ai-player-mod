package com.bauerelizabeth07139.mcaiplayer.ai.tasks;

import com.bauerelizabeth07139.mcaiplayer.config.ModConfig;
import com.bauerelizabeth07139.mcaiplayer.McAiPlayerMod;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Material;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.*;
import java.util.stream.Collectors;

public class MiningTask implements AITask {
    public enum Status { SEARCHING, MOVING, MINING, COLLECTING, COMPLETE, FAILED }

    private final ServerPlayer player;
    private final MovementTask movementTask;
    private final Level level;
    private final Random random;

    private Status status;
    private BlockPos targetBlock;
    private Block targetBlockType;
    private int miningTicks;
    private boolean complete;

    public MiningTask(ServerPlayer player, MovementTask movementTask) {
        this.player = player;
        this.movementTask = movementTask;
        this.level = player.level();
        this.random = new Random();
        this.status = Status.SEARCHING;
        this.complete = false;
    }

    public void setTargetOre(Block block) {
        this.targetBlockType = block;
        this.status = Status.SEARCHING;
        this.complete = false;
    }

    @Override
    public void tick() {
        if (complete) return;

        switch (status) {
            case SEARCHING -> searchForBlock();
            case MOVING -> handleMoving();
            case MINING -> handleMining();
            case COLLECTING -> collectDrops();
        }
    }

    private void searchForBlock() {
        if (targetBlockType == null) {
            List<Block> ores = getDefaultOres();
            targetBlockType = ores.get(random.nextInt(ores.size()));
        }

        targetBlock = findNearestBlock(targetBlockType, ModConfig.MINING_RANGE.get());
        if (targetBlock != null) {
            status = Status.MOVING;
            movementTask.setSpeed(1.2);
            movementTask.moveTo(targetBlock);
        } else {
            status = Status.FAILED;
            complete = true;
        }
    }

    private void handleMoving() {
        movementTask.tick();
        if (movementTask.isComplete()) {
            if (movementTask.getStatus() == MovementTask.Status.ARRIVED) {
                status = Status.MINING;
                miningTicks = 0;
            } else {
                status = Status.SEARCHING;
                movementTask.reset();
            }
        }
    }

    private void handleMining() {
        miningTicks++;
        BlockPos pos = targetBlock;
        BlockState state = level.getBlockState(pos);

        if (state.isAir() || !state.getMaterial().equals(Material.STONE)) {
            status = Status.COLLECTING;
            return;
        }

        float hardness = state.getDestroySpeed(level, pos);
        int breakTime = (int) (hardness * 20 / getMiningSpeed());
        int damageInterval = Math.max(1, breakTime / 5);

        if (miningTicks % damageInterval == 0) {
            level.destroyBlock(pos, true, player);
        }

        if (miningTicks >= breakTime + 5) {
            level.destroyBlock(pos, true, player);
            status = Status.COLLECTING;
        }
    }

    private void collectDrops() {
        List<ItemStack> drops = new ArrayList<>();
        for (ItemStack stack : player.getInventory().items) {
            if (isDesiredDrop(stack)) {
                drops.add(stack);
            }
        }

        if (!drops.isEmpty()) {
            for (ItemStack drop : drops) {
                if (!player.getInventory().add(drop)) {
                    drop.drop(level, player.getX(), player.getY(), player.getZ(), 0);
                }
            }
        }

        status = Status.SEARCHING;
        targetBlock = null;
        targetBlockType = null;
        movementTask.reset();
    }

    private BlockPos findNearestBlock(Block blockType, int range) {
        BlockPos playerPos = player.blockPosition();
        BlockPos nearest = null;
        double nearestDist = Double.MAX_VALUE;

        for (int x = -range; x <= range; x++) {
            for (int y = -range / 2; y <= range / 2; y++) {
                for (int z = -range; z <= range; z++) {
                    BlockPos pos = playerPos.offset(x, y, z);
                    BlockState state = level.getBlockState(pos);
                    if (state.getBlock() == blockType) {
                        double dist = player.distanceToSqr(pos.getX(), pos.getY(), pos.getZ());
                        if (dist < nearestDist) {
                            nearestDist = dist;
                            nearest = pos;
                        }
                    }
                }
            }
        }
        return nearest;
    }

    private float getMiningSpeed() {
        float speed = 1.0f;
        for (ItemStack stack : player.getInventory().items) {
            if (stack.getItem() == Items.NETHERITE_PICKAXE) speed += 8.0f;
            else if (stack.getItem() == Items.DIAMOND_PICKAXE) speed += 6.0f;
            else if (stack.getItem() == Items.IRON_PICKAXE) speed += 3.0f;
            else if (stack.getItem() == Items.STONE_PICKAXE) speed += 1.5f;
            else if (stack.getItem() == Items.WOODEN_PICKAXE) speed += 1.0f;
        }
        return speed;
    }

    private boolean isDesiredDrop(ItemStack stack) {
        if (targetBlockType == null) return true;
        return targetBlockType == net.minecraft.world.level.block.Blocks.IRON_ORE ||
               targetBlockType == net.minecraft.world.level.block.Blocks.DIAMOND_ORE ||
               targetBlockType == net.minecraft.world.level.block.Blocks.COAL_ORE ||
               targetBlockType == net.minecraft.world.level.block.Blocks.COPPER_ORE ||
               targetBlockType == net.minecraft.world.level.block.Blocks.GOLD_ORE ||
               targetBlockType == net.minecraft.world.level.block.Blocks.ANCIENT_DEBRIS;
    }

    private List<Block> getDefaultOres() {
        return List.of(
                net.minecraft.world.level.block.Blocks.COAL_ORE,
                net.minecraft.world.level.block.Blocks.IRON_ORE,
                net.minecraft.world.level.block.Blocks.COPPER_ORE,
                net.minecraft.world.level.block.Blocks.GOLD_ORE,
                net.minecraft.world.level.block.Blocks.DIAMOND_ORE,
                net.minecraft.world.level.block.Blocks.ANCIENT_DEBRIS
        );
    }

    @Override
    public boolean isComplete() { return complete || status == Status.COMPLETE || status == Status.FAILED; }
    @Override
    public void reset() { status = Status.SEARCHING; targetBlock = null; targetBlockType = null; complete = false; movementTask.reset(); }
    public Status getStatus() { return status; }
}
