package com.bauerelizabeth07139.mcaiplayer.building.templates;

import com.bauerelizabeth07139.mcaiplayer.building.BuildingTemplate;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;

public class FortificationTemplate extends BuildingTemplate {
    public FortificationTemplate() {
        super("Fortification", 15, 1, 5);
    }

    @Override
    protected void defineStructure() {
        BlockPos origin = getBuildOrigin();
        int x = origin.getX();
        int y = origin.getY();
        int z = origin.getZ();

        for (int cx = 0; cx < 15; cx++) {
            addBlock(cx + x, y, z, Blocks.COBBLESTONE_WALL);
            addBlock(cx + x, y, z + 4, Blocks.COBBLESTONE_WALL);
        }
        for (int cz = 0; cz < 5; cz++) {
            addBlock(x, y, cz + z, Blocks.COBBLESTONE_WALL);
            addBlock(x + 14, y, cz + z, Blocks.COBBLESTONE_WALL);
        }

        for (int cx = 3; cx < 12; cx += 3) {
            addBlock(cx + x, y, z + 2, Blocks.TORCH);
        }
    }
}
