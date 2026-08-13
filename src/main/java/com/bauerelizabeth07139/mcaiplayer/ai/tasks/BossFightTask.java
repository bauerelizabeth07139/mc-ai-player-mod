package com.bauerelizabeth07139.mcaiplayer.ai.tasks;

import com.bauerelizabeth07139.mcaiplayer.ai.Blackboard;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

public class BossFightTask implements AITask {
    public enum Status { SEARCHING_PORTAL, ENTERING_PORTAL, FIGHTING_DRAGON, COMPLETE, FAILED }

    private final ServerPlayer player;
    private final MovementTask movementTask;
    private final CombatTask combatTask;
    private final Level level;
    private final Blackboard blackboard;

    private Status status;
    private boolean complete;
    private BlockPos portalPos;

    public BossFightTask(Player player, MovementTask movementTask, CombatTask combatTask) {
        this.player = (ServerPlayer) player;
        this.movementTask = movementTask;
        this.combatTask = combatTask;
        this.level = player.level();
        this.blackboard = null;
        this.status = Status.SEARCHING_PORTAL;
        this.complete = false;
    }

    public BossFightTask(Player player, MovementTask movementTask, CombatTask combatTask, Blackboard blackboard) {
        this.player = (ServerPlayer) player;
        this.movementTask = movementTask;
        this.combatTask = combatTask;
        this.level = player.level();
        this.blackboard = blackboard;
        this.status = Status.SEARCHING_PORTAL;
        this.complete = false;
    }

    @Override
    public void tick() {
        if (complete) return;

        switch (status) {
            case SEARCHING_PORTAL -> searchPortal();
            case ENTERING_PORTAL -> enterPortal();
            case FIGHTING_DRAGON -> fightDragon();
        }
    }

    private void searchPortal() {
        BlockPos playerPos = player.blockPosition();
        BlockPos nearestPortal = findNearestEndPortal(playerPos, 512);
        if (nearestPortal != null) {
            this.portalPos = nearestPortal;
            status = Status.ENTERING_PORTAL;
            movementTask.moveTo(nearestPortal);
        } else {
            searchStronghold();
        }
    }

    private void enterPortal() {
        movementTask.tick();
        if (movementTask.isComplete() || player.distanceToSqr(portalPos.getX(), portalPos.getY(), portalPos.getZ()) < 4) {
            status = Status.FIGHTING_DRAGON;
        }
    }

    private void fightDragon() {
        LivingEntity dragon = findEnderDragon();
        if (dragon != null && dragon.isAlive()) {
            combatTask.setTarget(dragon);
            combatTask.tick();
        } else {
            status = Status.COMPLETE;
            complete = true;
            if (blackboard != null) {
                blackboard.set("dragon_killed", true);
            }
        }
    }

    private void searchStronghold() {
        BlockPos playerPos = player.blockPosition();
        int range = 500;
        BlockPos stronghold = findStronghold(playerPos, range);
        if (stronghold != null) {
            movementTask.setSpeed(1.2);
            movementTask.moveTo(stronghold);
        }
    }

    private BlockPos findNearestEndPortal(BlockPos center, int range) {
        for (int x = -range; x <= range; x += 16) {
            for (int y = -64; y <= 64; y += 16) {
                for (int z = -range; z <= range; z += 16) {
                    BlockPos pos = center.offset(x, y, z);
                    if (level.getBlockState(pos).getBlock() == Blocks.END_PORTAL) {
                        return pos;
                    }
                }
            }
        }
        return null;
    }

    private BlockPos findStronghold(BlockPos center, int range) {
        for (int x = -range; x <= range; x += 32) {
            for (int z = -range; z <= range; z += 32) {
                BlockPos pos = center.offset(x, 64, z);
                if (level.getBlockState(pos).getBlock() == Blocks.STONE_BRICKS ||
                    level.getBlockState(pos).getBlock() == Blocks.STONE_BRICK_STAIRS) {
                    return pos;
                }
            }
        }
        return null;
    }

    private LivingEntity findEnderDragon() {
        return level.getEntitiesOfClass(
                LivingEntity.class,
                player.getBoundingBox().inflate(200),
                entity -> entity.getType() == net.minecraft.world.entity.EntityType.ENDER_DRAGON
        ).stream().findFirst().orElse(null);
    }

    @Override
    public boolean isComplete() { return complete || status == Status.COMPLETE || status == Status.FAILED; }
    @Override
    public void reset() { status = Status.SEARCHING_PORTAL; complete = false; movementTask.reset(); }
}
