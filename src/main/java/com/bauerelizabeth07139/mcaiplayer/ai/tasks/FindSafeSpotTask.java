package com.bauerelizabeth07139.mcaiplayer.ai.tasks;

import com.bauerelizabeth07139.mcaiplayer.ai.Blackboard;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerPlayer;

public class FindSafeSpotTask implements AITask {
    private final ServerPlayer player;
    private final MovementTask movementTask;
    private final Level level;
    private Status status;
    private boolean complete;
    private BlockPos safeSpot;

    public enum Status { FINDING_SAFE_SPOT, MOVING }

    public FindSafeSpotTask(Player player, MovementTask movementTask) {
        this.player = (ServerPlayer) player;
        this.movementTask = movementTask;
        this.level = player.level();
        this.status = Status.FINDING_SAFE_SPOT;
        this.complete = false;
    }

    @Override
    public void tick() {
        if (complete) return;

        switch (status) {
            case FINDING_SAFE_SPOT -> findSafeSpot();
            case MOVING -> {
                movementTask.tick();
                if (movementTask.isComplete()) {
                    complete = true;
                }
            }
        }
    }

    private void findSafeSpot() {
        BlockPos playerPos = player.blockPosition();
        int range = 20;

        for (int r = 1; r <= range; r++) {
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.abs(dx) != r && Math.abs(dz) != r) continue;
                    BlockPos candidate = playerPos.offset(dx, 2, dz);
                    int groundY = findGroundY(candidate.getX(), candidate.getZ());
                    candidate = new BlockPos(candidate.getX(), groundY + 1, candidate.getZ());

                    if (isSafeLocation(candidate)) {
                        this.safeSpot = candidate;
                        status = Status.MOVING;
                        movementTask.moveTo(safeSpot);
                        return;
                    }
                }
            }
        }
        complete = true;
    }

    private int findGroundY(int x, int z) {
        for (int y = 64; y >= -64; y--) {
            if (!level.isEmptyBlock(new BlockPos(x, y, z))) {
                return y;
            }
        }
        return 64;
    }

    private boolean isSafeLocation(BlockPos pos) {
        if (level.getBlockState(pos.below()).isAir()) return false;
        if (!level.getBlockState(pos).isAir()) return false;
        if (!level.getBlockState(pos.above()).isAir()) return false;

        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                BlockPos check = pos.offset(dx, 0, dz);
                LivingEntity entity = getLivingEntityAt(check);
                if (entity != null && entity.isAlive() && entity != player) {
                    return false;
                }
            }
        }
        return true;
    }

    private LivingEntity getLivingEntityAt(BlockPos pos) {
        return level.getEntitiesOfClass(
                LivingEntity.class,
                new net.minecraft.world.phys.AABB(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1),
                entity -> true
        ).stream().findFirst().orElse(null);
    }

    @Override
    public boolean isComplete() { return complete || status == Status.MOVING && movementTask.isComplete(); }
    @Override
    public void reset() { status = Status.FINDING_SAFE_SPOT; complete = false; movementTask.reset(); }
}
