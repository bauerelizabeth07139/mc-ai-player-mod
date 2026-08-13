package com.bauerelizabeth07139.mcaiplayer.ai.tasks;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.PathfinderMob;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.server.level.ServerPlayer;

public class MovementTask implements AITask {
    public enum Status { MOVING, ARRIVED, STUCK, FAILED }

    private final ServerPlayer player;
    private final PathfinderMob mob;
    private BlockPos targetPos;
    private Status status;
    private int stuckTicks;
    private BlockPos lastPos;
    private double speed;

    public MovementTask(ServerPlayer player) {
        this.player = player;
        this.mob = player instanceof PathfinderMob pm ? pm : null;
        this.status = Status.FAILED;
        this.stuckTicks = 0;
        this.speed = 1.0;
    }

    @Override
    public void tick() {
        if (!isComplete() && targetPos != null) {
            if (mob != null && mob.getNavigation().isInProgress()) {
                BlockPos currentPos = player.blockPosition();
                if (currentPos.equals(lastPos)) {
                    stuckTicks++;
                    if (stuckTicks > 40) {
                        status = Status.STUCK;
                        mob.getNavigation().stop();
                    }
                } else {
                    stuckTicks = 0;
                }
                lastPos = currentPos;

                if (mob.getNavigation().getTargetPos().equals(targetPos) &&
                    player.distanceToSqr(targetPos.getX(), targetPos.getY(), targetPos.getZ()) < 4.0) {
                    status = Status.ARRIVED;
                }
            } else if (status != Status.ARRIVED && status != Status.STUCK) {
                moveTo(targetPos);
            }
        }
    }

    public boolean moveTo(BlockPos pos) {
        if (pos == null) return false;
        this.targetPos = pos;
        this.status = Status.MOVING;
        this.lastPos = player.blockPosition();
        this.stuckTicks = 0;
        if (mob != null) {
            return mob.getNavigation().moveTo(pos.getX(), pos.getY(), pos.getZ(), speed);
        }
        return false;
    }

    @Override
    public boolean isComplete() {
        return status == Status.ARRIVED || status == Status.FAILED || status == Status.STUCK;
    }

    @Override
    public void reset() {
        targetPos = null;
        status = Status.FAILED;
        stuckTicks = 0;
        if (mob != null && mob.getNavigation().isInProgress()) {
            mob.getNavigation().stop();
        }
    }

    public Status getStatus() { return status; }
    public BlockPos getTargetPos() { return targetPos; }
    public void setSpeed(double speed) { this.speed = speed; }
}
