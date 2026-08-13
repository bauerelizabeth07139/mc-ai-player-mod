package com.bauerelizabeth07139.mcaiplayer.ai.goals;

import com.bauerelizabeth07139.mcaiplayer.ai.Blackboard;
import com.bauerelizabeth07139.mcaiplayer.ai.tasks.BuildingTask;
import com.bauerelizabeth07139.mcaiplayer.ai.tasks.MovementTask;
import com.bauerelizabeth07139.mcaiplayer.building.BuildingTemplate;
import com.bauerelizabeth07139.mcaiplayer.building.TemplateManager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;

public class BuildingGoal implements AIGoal {
    private enum State { SELECT_TEMPLATE, GATHER_MATERIALS, BUILD }

    private final Player player;
    private final Blackboard blackboard;
    private final ServerPlayer serverPlayer;
    private final BuildingTask buildingTask;
    private final MovementTask movementTask;
    private final TemplateManager templateManager;

    private State state = State.SELECT_TEMPLATE;
    private BuildingTemplate selectedTemplate;
    private boolean built;

    public BuildingGoal(Player player, Blackboard blackboard) {
        this.player = player;
        this.blackboard = blackboard;
        this.serverPlayer = (ServerPlayer) player;
        this.movementTask = new MovementTask(serverPlayer);
        this.buildingTask = new BuildingTask(serverPlayer, movementTask);
        this.templateManager = TemplateManager.getInstance();
    }

    @Override
    public boolean canRun() {
        return "BUILDING".equals(blackboard.getCurrentMode()) && !built;
    }

    @Override
    public void tick() {
        if (!canRun()) return;

        switch (state) {
            case SELECT_TEMPLATE -> selectTemplate();
            case GATHER_MATERIALS -> gatherMaterials();
            case BUILD -> executeBuild();
        }
    }

    private void selectTemplate() {
        selectedTemplate = templateManager.getRandomTemplate();
        blackboard.set("selected_template", selectedTemplate);
        blackboard.setBuildingPosition(selectedTemplate.getBuildOrigin());
        state = State.GATHER_MATERIALS;
        sendMessage("Selected template: " + selectedTemplate.getName());
    }

    private void gatherMaterials() {
        List<BuildingTemplate.Material> materials = selectedTemplate.getRequiredMaterials();
        boolean allGathered = true;

        for (BuildingTemplate.Material material : materials) {
            int count = countMaterial(material.block());
            if (count < material.count()) {
                allGathered = false;
                buildingTask.setMaterialToGather(material);
                buildingTask.tick();
                return;
            }
        }

        if (allGathered) {
            state = State.BUILD;
            sendMessage("All materials gathered, starting construction...");
        }
    }

    private void executeBuild() {
        buildingTask.setTemplate(selectedTemplate);
        buildingTask.tick();

        if (buildingTask.isComplete()) {
            built = true;
            state = State.SELECT_TEMPLATE;
            sendMessage("Construction complete: " + selectedTemplate.getName());
        }
    }

    private int countMaterial(net.minecraft.world.level.block.Block block) {
        int count = 0;
        for (ItemStack stack : player.getInventory().items) {
            if (stack.getItem() == block.asItem()) {
                count += stack.getCount();
            }
        }
        return count;
    }

    @Override
    public void reset() {
        state = State.SELECT_TEMPLATE;
        built = false;
        selectedTemplate = null;
    }

    public BuildingTemplate getSelectedTemplate() {
        return selectedTemplate;
    }

    private void sendMessage(String msg) {
        if (serverPlayer != null) {
            serverPlayer.sendSystemMessage(
                    net.minecraft.network.chat.Component.literal("[AI Build] " + msg), true);
        }
    }
}
