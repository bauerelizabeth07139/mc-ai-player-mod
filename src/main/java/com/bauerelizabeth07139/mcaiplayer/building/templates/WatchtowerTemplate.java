package com.bauerelizabeth07139.mcaiplayer.building.templates;

import com.bauerelizabeth07139.mcaiplayer.building.BuildingTemplate;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;

public class WatchtowerTemplate extends BuildingTemplate {
    public WatchtowerTemplate() {
        super("Watchtower", 5, 10, 5);
    }

    @Override
    protected void defineStructure() {
        BlockPos origin = getBuildOrigin();
        int x = origin.getX();
        int y = origin.getY();
        int z = origin.getZ();

        for (int cx = 0; cx < 5; cx++) {
            for (int cz = 0; cz < 5; cz++) {
                addBlock(cx + x, y, cz + z, Blocks.COBBLESTONE);
            }
        }

        for (int level = 1; level < 10; level++) {
            for (int cx = 0; cx < 5; cx++) {
                for (int cz = 0; cz < 5; cz++) {
                    boolean isEdge = cx == 0 || cx == 4 || cz == 0 || cz == 4;
                    if (isEdge) {
                        addBlock(cx + x, y + level, cz + z, Blocks.COBBLESTONE);
                    }
                }
            }
        }

        for (int cx = 1; cx < 4; cx++) {
            for (int cz = 1; cz < 4; cz++) {
                addBlock(cx + x, y + 9, cz + z, Blocks.OAK_PLANKS);
            }
        }

        for (int cx = 0; cx < 5; cx++) {
            for (int cz = 0; cz < 5; cz++) {
                addBlock(cx + x, y + 10, cz + z, Blocks.OAK_FENCE);
            }
        }

        addBlock(x + 2, y + 10, z + 2, Blocks.TORCH);
    }
}
