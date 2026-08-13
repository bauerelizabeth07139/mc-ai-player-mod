package com.bauerelizabeth07139.mcaiplayer.ai.tasks;

import com.bauerelizabeth07139.mcaiplayer.config.ModConfig;
import com.bauerelizabeth07139.mcaiplayer.McAiPlayerMod;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;

import java.util.Comparator;
import java.util.List;
import java.util.Random;

public class CombatTask implements AITask {
    public enum Status { SEARCHING, APPROACHING, ATTACKING, DRINKING_POTION, COMPLETE, FAILED }

    private final ServerPlayer player;
    private final MovementTask movementTask;
    private final Level level;
    private final Random random;

    private Status status;
    private LivingEntity target;
    private boolean complete;
    private int attackCooldown;
    private int potionCooldown;

    public CombatTask(ServerPlayer player, MovementTask movementTask) {
        this.player = player;
        this.movementTask = movementTask;
        this.level = player.level();
        this.random = new Random();
        this.status = Status.SEARCHING;
        this.complete = false;
        this.attackCooldown = 0;
        this.potionCooldown = 0;
    }

    public void setTarget(LivingEntity entity) {
        this.target = entity;
        this.status = Status.APPROACHING;
        this.complete = false;
    }

    @Override
    public void tick() {
        if (complete) return;
        if (attackCooldown > 0) attackCooldown--;
        if (potionCooldown > 0) potionCooldown--;

        if (!player.isAlive()) {
            status = Status.FAILED;
            complete = true;
            return;
        }

        switch (status) {
            case SEARCHING -> searchTarget();
            case APPROACHING -> approachTarget();
            case ATTACKING -> attackTarget();
            case DRINKING_POTION -> drinkPotion();
        }
    }

    private void searchTarget() {
        List<LivingEntity> nearby = level.getEntitiesOfClass(
                LivingEntity.class,
                player.getBoundingBox().inflate(16),
                entity -> entity instanceof Monster && entity.isAlive() && entity != player
        );

        if (!nearby.isEmpty()) {
            nearby.sort(Comparator.comparingDouble(e -> e.distanceToSqr(player)));
            this.target = nearby.get(0);
            this.status = Status.APPROACHING;
            movementTask.setSpeed(1.3);
        } else {
            status = Status.COMPLETE;
            complete = true;
        }
    }

    private void approachTarget() {
        if (target == null || !target.isAlive()) {
            status = Status.SEARCHING;
            target = null;
            return;
        }

        double distance = player.distanceToSqr(target);
        if (distance < 16) {
            status = Status.ATTACKING;
        } else {
            BlockPos targetPos = target.blockPosition();
            movementTask.moveTo(targetPos);
        }

        if (player.getHealth() < player.getMaxHealth() * 0.3f && hasHealingPotion() && potionCooldown <= 0) {
            status = Status.DRINKING_POTION;
        }
    }

    private void attackTarget() {
        if (target == null || !target.isAlive()) {
            status = Status.SEARCHING;
            target = null;
            return;
        }

        if (attackCooldown <= 0) {
            performAttack();
            attackCooldown = getAttackCooldown();
        }

        double distance = player.distanceToSqr(target);
        if (distance > 20) {
            status = Status.APPROACHING;
            movementTask.setSpeed(1.5);
        }

        if (player.getHealth() < player.getMaxHealth() * 0.3f && hasHealingPotion() && potionCooldown <= 0) {
            status = Status.DRINKING_POTION;
        }
    }

    private void performAttack() {
        double distance = player.distanceToSqr(target);

        if (distance < 4) {
            ItemStack bestWeapon = getBestWeapon();
            if (bestWeapon != null) {
                player.swing(player.getUsedItemHand());
                target.hurt(level.damageSources().playerAttack(player), getWeaponDamage(bestWeapon.getItem()));
            }
        }

        if (hasShieldEquipped() && target instanceof Monster) {
            shieldBlock();
        }
    }

    private void drinkPotion() {
        ItemStack potion = findHealingPotion();
        if (potion != null) {
            player.getFoodData().eat(4, 2.0f);
            player.heal(6.0f);
            potion.shrink(1);
            potionCooldown = 200;
            status = Status.ATTACKING;
        }
    }

    private ItemStack getBestWeapon() {
        List<ItemStack> weapons = new ArrayList<>();
        for (ItemStack stack : player.getInventory().items) {
            if (stack.getItem() == Items.NETHERITE_SWORD || stack.getItem() == Items.DIAMOND_SWORD ||
                stack.getItem() == Items.IRON_SWORD || stack.getItem() == Items.STONE_SWORD ||
                stack.getItem() == Items.WOODEN_SWORD) {
                weapons.add(stack);
            }
        }

        if (weapons.isEmpty()) return null;
        weapons.sort((a, b) -> Integer.compare(getWeaponDamage(b.getItem()), getWeaponDamage(a.getItem())));
        return weapons.get(0);
    }

    private int getWeaponDamage(Item item) {
        if (item == Items.NETHERITE_SWORD) return 9;
        if (item == Items.DIAMOND_SWORD) return 7;
        if (item == Items.IRON_SWORD) return 6;
        if (item == Items.STONE_SWORD) return 5;
        if (item == Items.WOODEN_SWORD) return 4;
        return 1;
    }

    private boolean hasShieldEquipped() {
        return player.getInventory().getArmor(0).getItem() == Items.SHIELD ||
               player.getInventory().getArmor(1).getItem() == Items.SHIELD;
    }

    private void shieldBlock() {
        player.startUsingItem(player.getUsedItemHand());
    }

    private boolean hasHealingPotion() {
        for (ItemStack stack : player.getInventory().items) {
            if (stack.getItem() == Items.POTION || stack.getItem() == Items.SPLASH_POTION) {
                return true;
            }
        }
        return false;
    }

    private ItemStack findHealingPotion() {
        for (ItemStack stack : player.getInventory().items) {
            if (stack.getItem() == Items.POTION || stack.getItem() == Items.SPLASH_POTION) {
                return stack;
            }
        }
        return null;
    }

    private int getAttackCooldown() {
        ItemStack weapon = getBestWeapon();
        if (weapon == null) return 20;
        return switch (weapon.getItem()) {
            case Items.NETHERITE_SWORD -> 12;
            case Items.DIAMOND_SWORD -> 14;
            case Items.IRON_SWORD -> 16;
            case Items.STONE_SWORD -> 18;
            case Items.WOODEN_SWORD -> 22;
            default -> 20;
        };
    }

    @Override
    public boolean isComplete() { return complete || status == Status.COMPLETE || status == Status.FAILED; }
    @Override
    public void reset() { status = Status.SEARCHING; complete = false; target = null; movementTask.reset(); }
    public LivingEntity getTarget() { return target; }
}
