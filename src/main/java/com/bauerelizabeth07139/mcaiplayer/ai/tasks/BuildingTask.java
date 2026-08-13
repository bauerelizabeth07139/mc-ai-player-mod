package com.bauerelizabeth07139.mcaiplayer.ai.tasks;

import com.bauerelizabeth07139.mcaiplayer.building.BuildingTemplate;
import com.bauerelizabeth07139.mcaiplayer.building.TemplateManager;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.Random;

public class BuildingTask implements AITask {
    public enum Status { MOVING_TO_SITE, PLACING_BLOCKS, NEED_MATERIALS, COMPLETE, FAILED }

    private final ServerPlayer player;
    private final MovementTask movementTask;
    private final Level level;
    private final Random random;

    private Status status;
    private BuildingTemplate template;
    private int currentBlockIndex;
    private BlockPos currentBuildPos;
    private BuildingTemplate.Material materialToGather;
    private boolean complete;
    private int placementCooldown;

    public BuildingTask(ServerPlayer player, MovementTask movementTask) {
        this.player = player;
        this.movementTask = movementTask;
        this.level = player.level();
        this.random = new Random();
        this.status = Status.MOVING_TO_SITE;
        this.complete = false;
        this.currentBlockIndex = 0;
        this.placementCooldown = 0;
    }

    public void setTemplate(BuildingTemplate template) {
        this.template = template;
        this.currentBlockIndex = 0;
        this.status = Status.MOVING_TO_SITE;
        this.complete = false;
    }

    public void setMaterialToGather(BuildingTemplate.Material material) {
        this.materialToGather = material;
        this.status = Status.NEED_MATERIALS;
    }

    @Override
    public void tick() {
        if (complete) return;
        if (placementCooldown > 0) placementCooldown--;

        switch (status) {
            case MOVING_TO_SITE -> moveToBuildSite();
            case NEED_MATERIALS -> gatherMissingMaterials();
            case PLACING_BLOCKS -> placeNextBlock();
        }
    }

    private void moveToBuildSite() {
        if (template == null) {
            status = Status.FAILED;
            complete = true;
            return;
        }

        BlockPos origin = template.getBuildOrigin();
        BlockPos currentTarget = movementTask.getTargetPos();
        if (currentTarget == null || !currentTarget.equals(origin)) {
            movementTask.moveTo(origin);
        }

        movementTask.tick();
        if (movementTask.isComplete() && movementTask.getStatus() == MovementTask.Status.ARRIVED) {
            status = Status.PLACING_BLOCKS;
            currentBlockIndex = 0;
        }
    }

    private void gatherMissingMaterials() {
        Block block = materialToGather.block();
        int needed = materialToGather.count();
        int have = countMaterial(block);

        if (have >= needed) {
            status = Status.PLACING_BLOCKS;
            materialToGather = null;
            return;
        }

        int toGather = needed - have;
        MiningTask miningTask = new MiningTask(player, movementTask);
        miningTask.setTargetOre(block);

        int gathered = 0;
        while (!miningTask.isComplete() && gathered < toGather) {
            miningTask.tick();
            gathered = countMaterial(block);
        }
    }

    private void placeNextBlock() {
        if (template == null) {
            complete = true;
            return;
        }

        List<BuildingTemplate.BlockEntry> blocks = template.getBlocks();
        if (currentBlockIndex >= blocks.size()) {
            status = Status.COMPLETE;
            complete = true;
            return;
        }

        if (placementCooldown > 0) return;

        BuildingTemplate.BlockEntry entry = blocks.get(currentBlockIndex);
        ItemStack blockStack = findBlockInInventory(entry.block());
        if (blockStack == null || blockStack.getCount() < 1) {
            Block block = entry.block();
            materialToGather = new BuildingTemplate.Material(block, 1);
            status = Status.NEED_MATERIALS;
            return;
        }

        BlockPos pos = entry.pos();
        if (!level.isEmptyBlock(pos) && !level.getBlockState(pos).canBeReplaced()) {
            currentBlockIndex++;
            return;
        }

        level.setBlockAndUpdate(pos, entry.blockState());
        blockStack.shrink(1);
        placementCooldown = 2;
        currentBlockIndex++;
    }

    private ItemStack findBlockInInventory(Block block) {
        for (ItemStack stack : player.getInventory().items) {
            if (stack.getItem() == block.asItem()) {
                return stack;
            }
        }
        return null;
    }

    private int countMaterial(Block block) {
        int count = 0;
        for (ItemStack stack : player.getInventory().items) {
            if (stack.getItem() == block.asItem()) {
                count += stack.getCount();
            }
        }
        return count;
    }

    @Override
    public boolean isComplete() { return complete || status == Status.COMPLETE || status == Status.FAILED; }
    @Override
    public void reset() {
        status = Status.MOVING_TO_SITE;
        complete = false;
        template = null;
        currentBlockIndex = 0;
        movementTask.reset();
    }
}
