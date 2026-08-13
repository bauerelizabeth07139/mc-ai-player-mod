package com.bauerelizabeth07139.mcaiplayer.building.templates;

import com.bauerelizabeth07139.mcaiplayer.building.BuildingTemplate;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;

public class BridgeTemplate extends BuildingTemplate {
    public BridgeTemplate() {
        super("Bridge", 11, 1, 3);
    }

    @Override
    protected void defineStructure() {
        BlockPos origin = getBuildOrigin();
        int x = origin.getX();
        int y = origin.getY();
        int z = origin.getZ();

        for (int cx = 0; cx < 11; cx++) {
            for (int cz = 0; cz < 3; cz++) {
                addBlock(cx + x, y, cz + z, Blocks.OAK_PLANKS);
            }
        }

        for (int cx = 0; cx < 11; cx += 2) {
            addBlock(cx + x, y - 1, z + 1, Blocks.OAK_FENCE);
        }

        addBlock(x, y, z + 1, Blocks.OAK_FENCE);
        addBlock(x + 10, y, z + 1, Blocks.OAK_FENCE);
    }
}
