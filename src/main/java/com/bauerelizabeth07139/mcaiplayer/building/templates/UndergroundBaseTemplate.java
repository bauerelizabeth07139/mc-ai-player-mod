package com.bauerelizabeth07139.mcaiplayer.building.templates;

import com.bauerelizabeth07139.mcaiplayer.building.BuildingTemplate;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;

public class UndergroundBaseTemplate extends BuildingTemplate {
    public UndergroundBaseTemplate() {
        super("Underground Base", 11, 3, 11);
    }

    @Override
    protected void defineStructure() {
        BlockPos origin = getBuildOrigin();
        int x = origin.getX();
        int y = origin.getY();
        int z = origin.getZ();

        for (int cx = 0; cx < 11; cx++) {
            for (int cz = 0; cz < 11; cz++) {
                addBlock(cx + x, y, cz + z, Blocks.DEEPSLATE_BRICKS);
            }
        }

        for (int cx = 0; cx < 11; cx++) {
            for (int cz = 0; cz < 11; cz++) {
                boolean isEdge = cx == 0 || cx == 10 || cz == 0 || cz == 10;
                if (isEdge) {
                    addBlock(cx + x, y + 1, cz + z, Blocks.DEEPSLATE_BRICKS);
                    addBlock(cx + x, y + 2, cz + z, Blocks.DEEPSLATE_BRICKS);
                }
            }
        }

        addBlock(x + 5, y + 1, z, Blocks.OAK_DOOR);
        addBlock(x + 5, y + 2, z, Blocks.OAK_DOOR);

        for (int cx = 1; cx < 10; cx++) {
            for (int cz = 1; cz < 10; cz++) {
                if (!(cx == 5 && cz == 1)) {
                    addBlock(cx + x, y - 1, cz + z, Blocks.DEEPSLATE_BRICKS);
                }
            }
        }

        addBlock(x + 5, y + 1, z + 5, Blocks.CHEST);
        addBlock(x + 3, y + 1, z + 5, Blocks.FURNACE);
        addBlock(x + 7, y + 1, z + 5, Blocks.CRAFTING_TABLE);
    }
}
