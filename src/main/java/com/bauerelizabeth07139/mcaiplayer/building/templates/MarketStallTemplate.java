package com.bauerelizabeth07139.mcaiplayer.building.templates;

import com.bauerelizabeth07139.mcaiplayer.building.BuildingTemplate;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;

public class MarketStallTemplate extends BuildingTemplate {
    public MarketStallTemplate() {
        super("Market Stall", 7, 3, 5);
    }

    @Override
    protected void defineStructure() {
        BlockPos origin = getBuildOrigin();
        int x = origin.getX();
        int y = origin.getY();
        int z = origin.getZ();

        for (int cx = 0; cx < 7; cx++) {
            for (int cz = 0; cz < 5; cz++) {
                addBlock(cx + x, y, cz + z, Blocks.OAK_PLANKS);
            }
        }

        addBlock(x + 1, y + 1, z, Blocks.OAK_LOG);
        addBlock(x + 5, y + 1, z, Blocks.OAK_LOG);
        addBlock(x + 1, y + 2, z, Blocks.OAK_LOG);
        addBlock(x + 5, y + 2, z, Blocks.OAK_LOG);

        addBlock(x, y + 1, z, Blocks.OAK_FENCE);
        addBlock(x, y + 2, z, Blocks.OAK_FENCE);
        addBlock(x + 6, y + 1, z, Blocks.OAK_FENCE);
        addBlock(x + 6, y + 2, z, Blocks.OAK_FENCE);

        for (int cx = 2; cx < 5; cx++) {
            addBlock(cx + x, y + 3, z, Blocks.OAK_STAIRS);
            addBlock(cx + x, y + 2, z + 1, Blocks.OAK_PLANKS);
            addBlock(cx + x, y + 2, z + 2, Blocks.OAK_PLANKS);
            addBlock(cx + x, y + 2, z + 3, Blocks.OAK_PLANKS);
            addBlock(cx + x, y + 2, z + 4, Blocks.OAK_PLANKS);
        }

        addBlock(x + 3, y + 2, z + 1, Blocks.CHEST);
        addBlock(x + 3, y + 2, z + 3, Blocks.CHEST);
    }
}
