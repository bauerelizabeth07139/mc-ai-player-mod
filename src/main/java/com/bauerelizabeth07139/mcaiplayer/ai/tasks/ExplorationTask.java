package com.bauerelizabeth07139.mcaiplayer.ai.tasks;

import com.bauerelizabeth07139.mcaiplayer.ai.Blackboard;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.server.level.ServerPlayer;

import java.util.Random;

public class ExplorationTask implements AITask {
    private final ServerPlayer player;
    private final MovementTask movementTask;
    private final Blackboard blackboard;
    private final Level level;
    private final Random random;
    private Status status;
    private boolean complete;
    private BlockPos targetPos;
    private int waitTicks;

    public enum Status { FINDING_TARGET, MOVING, ARRIVED }

    public ExplorationTask(Player player, MovementTask movementTask, Blackboard blackboard) {
        this.player = (ServerPlayer) player;
        this.movementTask = movementTask;
        this.blackboard = blackboard;
        this.level = player.level();
        this.random = new Random();
        this.status = Status.FINDING_TARGET;
        this.complete = false;
    }

    @Override
    public void tick() {
        if (complete) return;

        switch (status) {
            case FINDING_TARGET -> findExplorationTarget();
            case MOVING -> moveToTarget();
            case ARRIVED -> handleArrival();
        }
    }

    private void findExplorationTarget() {
        BlockPos playerPos = player.blockPosition();
        int range = 200 + random.nextInt(300);

        double angle = random.nextDouble() * Math.PI * 2;
        int x = playerPos.getX() + (int) (Math.cos(angle) * range);
        int z = playerPos.getZ() + (int) (Math.sin(angle) * range);
        int y = findSurfaceY(x, z);

        this.targetPos = new BlockPos(x, y, z);
        status = Status.MOVING;
        movementTask.setSpeed(1.0);
        movementTask.moveTo(targetPos);
    }

    private void moveToTarget() {
        movementTask.tick();
        if (movementTask.isComplete()) {
            status = Status.ARRIVED;
            waitTicks = 100;
            blackboard.getVisitedPositions().add(player.blockPosition());
        }
    }

    private void handleArrival() {
        waitTicks--;
        if (waitTicks <= 0) {
            complete = true;
        }
    }

    private int findSurfaceY(int x, int z) {
        for (int y = 320; y >= -64; y--) {
            if (!level.isEmptyBlock(new BlockPos(x, y, z))) {
                return y + 1;
            }
        }
        return 64;
    }

    @Override
    public boolean isComplete() { return complete || status == Status.ARRIVED && waitTicks <= 0; }
    @Override
    public void reset() { status = Status.FINDING_TARGET; complete = false; targetPos = null; movementTask.reset(); }
}
