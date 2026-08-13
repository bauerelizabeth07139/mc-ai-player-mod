package com.bauerelizabeth07139.mcaiplayer.building.templates;

import com.bauerelizabeth07139.mcaiplayer.building.BuildingTemplate;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;

public class StoneHouseTemplate extends BuildingTemplate {
    public StoneHouseTemplate() {
        super("Stone House", 7, 4, 7);
    }

    @Override
    protected void defineStructure() {
        BlockPos origin = getBuildOrigin();
        int x = origin.getX();
        int y = origin.getY();
        int z = origin.getZ();

        for (int cx = 0; cx < 7; cx++) {
            for (int cz = 0; cz < 7; cz++) {
                addBlock(cx + x, y, cz + z, Blocks.STONE_BRICKS);
            }
        }

        placeWalls(x, y + 1, z, 7, 3, 7, Blocks.STONE_BRICKS);

        for (int cx = 1; cx < 6; cx++) {
            addBlock(cx + x, y + 1, z + 3, Blocks.GLASS_PANE);
            addBlock(cx + x, y + 2, z + 3, Blocks.GLASS_PANE);
            addBlock(x + 3, y + 1, cz + z, Blocks.GLASS_PANE);
            addBlock(x + 3, y + 2, cz + z, Blocks.GLASS_PANE);
        }

        addBlock(x + 3, y + 3, z, Blocks.STONE_BRICK_STAIRS);
        addBlock(x + 3, y + 3, z + 1, Blocks.STONE_BRICK_STAIRS);
    }
}
