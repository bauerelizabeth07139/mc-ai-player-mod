package com.bauerelizabeth07139.mcaiplayer.building.templates;

import com.bauerelizabeth07139.mcaiplayer.building.BuildingTemplate;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;

public class SkyPlatformTemplate extends BuildingTemplate {
    public SkyPlatformTemplate() {
        super("Sky Platform", 11, 2, 11);
    }

    @Override
    protected void defineStructure() {
        BlockPos origin = getBuildOrigin();
        int x = origin.getX();
        int y = origin.getY();
        int z = origin.getZ();

        for (int cx = 0; cx < 11; cx++) {
            for (int cz = 0; cz < 11; cz++) {
                addBlock(cx + x, y, cz + z, Blocks.OAK_PLANKS);
                addBlock(cx + x, y + 1, cz + z, Blocks.OAK_PLANKS);
            }
        }

        for (int cx = 0; cx < 11; cx++) {
            addBlock(cx + x, y + 2, z, Blocks.OAK_FENCE);
            addBlock(cx + x, y + 2, z + 10, Blocks.OAK_FENCE);
            addBlock(x, y + 2, cz + z, Blocks.OAK_FENCE);
            addBlock(x + 10, y + 2, cz + z, Blocks.OAK_FENCE);
        }

        for (int cx = 2; cx < 9; cx += 2) {
            for (int cz = 2; cz < 9; cz += 2) {
                addBlock(cx + x, y + 2, cz + z, Blocks.GLOWSTONE);
            }
        }

        for (int cx = 0; cx < 11; cx++) {
            for (int cz = 0; cz < 11; cz++) {
                if (cx == 5 && cz == 5) {
                    addBlock(cx + x, y + 2, cz + z, Blocks.LADDER);
                    addBlock(cx + x, y + 3, cz + z, Blocks.LADDER);
                    addBlock(cx + x, y + 4, cz + z, Blocks.LADDER);
                }
            }
        }
    }
}
