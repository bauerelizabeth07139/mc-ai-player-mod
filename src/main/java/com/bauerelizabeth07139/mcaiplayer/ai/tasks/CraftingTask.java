package com.bauerelizabeth07139.mcaiplayer.ai.tasks;

import com.bauerelizabeth07139.mcaiplayer.config.ModConfig;
import com.bauerelizabeth07139.mcaiplayer.McAiPlayerMod;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.server.level.ServerPlayer;

import java.util.*;

public class CraftingTask implements AITask {
    public enum Status { FIND_WORKSPACE, OPEN_INVENTORY, CRAFT, COMPLETE, FAILED }

    private final ServerPlayer player;
    private final Player entityPlayer;

    private Status status;
    private Item targetItem;
    private int craftCount;
    private boolean complete;
    private int craftTick;

    public CraftingTask(ServerPlayer player) {
        this.player = player;
        this.entityPlayer = player;
        this.status = Status.FIND_WORKSPACE;
        this.complete = false;
        this.craftCount = 1;
    }

    public void setRecipeToCraft(Item item) {
        this.targetItem = item;
        this.status = Status.FIND_WORKSPACE;
        this.complete = false;
    }

    @Override
    public void tick() {
        if (complete) return;

        switch (status) {
            case FIND_WORKSPACE -> findWorkspace();
            case OPEN_INVENTORY -> openInventory();
            case CRAFT -> executeCraft();
        }
    }

    private void findWorkspace() {
        if (hasCraftingTableNearby()) {
            status = Status.OPEN_INVENTORY;
        } else if (!hasCraftingTableInInventory()) {
            craftCraftingTable();
            status = Status.OPEN_INVENTORY;
        } else {
            placeCraftingTable();
            status = Status.OPEN_INVENTORY;
        }
    }

    private boolean hasCraftingTableNearby() {
        BlockPos playerPos = player.blockPosition();
        for (int x = -3; x <= 3; x++) {
            for (int y = -1; y <= 2; y++) {
                for (int z = -3; z <= 3; z++) {
                    BlockPos pos = playerPos.offset(x, y, z);
                    if (player.level().getBlockState(pos).getBlock() == Blocks.CRAFTING_TABLE) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private boolean hasCraftingTableInInventory() {
        for (ItemStack stack : player.getInventory().items) {
            if (stack.getItem() == Items.CRAFTING_TABLE) {
                return true;
            }
        }
        return false;
    }

    private void craftCraftingTable() {
        if (!hasMaterial(Items.OAK_PLANKS, 4)) {
            craftOakPlanks();
        }
    }

    private void craftOakPlanks() {
        if (!hasMaterial(Items.OAK_LOG, 1)) {
            mineBlock(Blocks.OAK_LOG);
        }
    }

    private void placeCraftingTable() {
        BlockPos playerPos = player.blockPosition();
        BlockPos placePos = playerPos.offset(1, 0, 0);
        if (player.level().isEmptyBlock(placePos)) {
            ItemStack tableStack = findItemInInventory(Items.CRAFTING_TABLE);
            if (tableStack != null) {
                player.level().setBlockAndUpdate(placePos, Blocks.CRAFTING_TABLE.defaultBlockState());
                tableStack.shrink(1);
            }
        }
    }

    private void openInventory() {
        status = Status.CRAFT;
        craftTick = 0;
    }

    private void executeCraft() {
        craftTick++;
        if (craftTick < 20) return;

        craftTick = 0;

        if (targetItem == Items.WOODEN_PICKAXE) {
            craftWoodenTools();
        } else if (targetItem == Items.STONE_PICKAXE) {
            craftStoneTools();
        } else if (targetItem == Items.IRON_PICKAXE) {
            craftIronTools();
        } else if (targetItem == Items.DIAMOND_PICKAXE) {
            craftDiamondTools();
        } else if (targetItem == Items.IRON_SWORD) {
            craftIronSword();
        } else if (targetItem == Items.DIAMOND_SWORD) {
            craftDiamondSword();
        } else {
            complete = true;
        }
    }

    private void craftWoodenTools() {
        if (hasMaterial(Items.OAK_PLANKS, 3) && hasMaterial(Items.STICK, 2)) {
            consumeMaterial(Items.OAK_PLANKS, 3);
            consumeMaterial(Items.STICK, 2);
            giveItem(Items.WOODEN_PICKAXE);
            complete = true;
        } else {
            craftSticks();
            complete = false;
        }
    }

    private void craftStoneTools() {
        if (hasMaterial(Items.COBBLESTONE, 3) && hasMaterial(Items.STICK, 2)) {
            consumeMaterial(Items.COBBLESTONE, 3);
            consumeMaterial(Items.STICK, 2);
            giveItem(Items.STONE_PICKAXE);
            complete = true;
        } else if (!hasMaterial(Items.COBBLESTONE, 3)) {
            mineBlock(Blocks.STONE);
        }
    }

    private void craftIronTools() {
        if (hasMaterial(Items.IRON_INGOT, 3) && hasMaterial(Items.STICK, 2)) {
            consumeMaterial(Items.IRON_INGOT, 3);
            consumeMaterial(Items.STICK, 2);
            giveItem(Items.IRON_PICKAXE);
            giveItem(Items.IRON_SWORD);
            complete = true;
        } else if (!hasMaterial(Items.IRON_INGOT, 3)) {
            mineBlock(Blocks.IRON_ORE);
        }
    }

    private void craftDiamondTools() {
        if (hasMaterial(Items.DIAMOND, 3) && hasMaterial(Items.STICK, 2)) {
            consumeMaterial(Items.DIAMOND, 3);
            consumeMaterial(Items.STICK, 2);
            giveItem(Items.DIAMOND_PICKAXE);
            giveItem(Items.DIAMOND_SWORD);
            complete = true;
        } else if (!hasMaterial(Items.DIAMOND, 3)) {
            mineBlock(Blocks.DIAMOND_ORE);
        }
    }

    private void craftIronSword() {
        if (hasMaterial(Items.IRON_INGOT, 2) && hasMaterial(Items.STICK, 1)) {
            consumeMaterial(Items.IRON_INGOT, 2);
            consumeMaterial(Items.STICK, 1);
            giveItem(Items.IRON_SWORD);
            complete = true;
        }
    }

    private void craftDiamondSword() {
        if (hasMaterial(Items.DIAMOND, 2) && hasMaterial(Items.STICK, 1)) {
            consumeMaterial(Items.DIAMOND, 2);
            consumeMaterial(Items.STICK, 1);
            giveItem(Items.DIAMOND_SWORD);
            complete = true;
        }
    }

    private void craftSticks() {
        if (!hasMaterial(Items.OAK_PLANKS, 2)) {
            craftOakPlanks();
        }
        if (hasMaterial(Items.OAK_PLANKS, 2)) {
            consumeMaterial(Items.OAK_PLANKS, 2);
            giveItem(Items.STICK, 4);
        }
    }

    private void craftOakPlanks() {
        if (!hasMaterial(Items.OAK_LOG, 1)) {
            mineBlock(Blocks.OAK_LOG);
        }
        if (hasMaterial(Items.OAK_LOG, 1)) {
            consumeMaterial(Items.OAK_LOG, 1);
            giveItem(Items.OAK_PLANKS, 4);
        }
    }

    private boolean hasMaterial(Item item, int count) {
        int total = 0;
        for (ItemStack stack : player.getInventory().items) {
            if (stack.getItem() == item) {
                total += stack.getCount();
            }
        }
        return total >= count;
    }

    private void consumeMaterial(Item item, int count) {
        int remaining = count;
        for (ItemStack stack : player.getInventory().items) {
            if (stack.getItem() == item && remaining > 0) {
                int toRemove = Math.min(remaining, stack.getCount());
                stack.shrink(toRemove);
                remaining -= toRemove;
            }
        }
    }

    private void giveItem(Item item) {
        giveItem(item, 1);
    }

    private void giveItem(Item item, int count) {
        ItemStack stack = new ItemStack(item, count);
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
    }

    private ItemStack findItemInInventory(Item item) {
        for (ItemStack stack : player.getInventory().items) {
            if (stack.getItem() == item) {
                return stack;
            }
        }
        return null;
    }

    private void mineBlock(Block block) {
        MiningTask miningTask = new MiningTask(player, new MovementTask(player));
        miningTask.setTargetOre(block);
        while (!miningTask.isComplete()) {
            miningTask.tick();
        }
    }

    @Override
    public boolean isComplete() { return complete || status == Status.COMPLETE || status == Status.FAILED; }
    @Override
    public void reset() { status = Status.FIND_WORKSPACE; complete = false; targetItem = null; }
    public Status getStatus() { return status; }
}
