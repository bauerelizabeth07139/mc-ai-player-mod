package com.bauerelizabeth07139.mcaiplayer.building.templates;

import com.bauerelizabeth07139.mcaiplayer.building.BuildingTemplate;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;

public class FarmPlotTemplate extends BuildingTemplate {
    public FarmPlotTemplate() {
        super("Farm Plot", 9, 1, 9);
    }

    @Override
    protected void defineStructure() {
        BlockPos origin = getBuildOrigin();
        int x = origin.getX();
        int y = origin.getY();
        int z = origin.getZ();

        for (int cx = 0; cx < 9; cx++) {
            for (int cz = 0; cz < 9; cz++) {
                boolean isBorder = cx == 0 || cx == 8 || cz == 0 || cz == 8;
                if (isBorder) {
                    addBlock(cx + x, y, cz + z, Blocks.OAK_FENCE);
                } else {
                    addBlock(cx + x, y, cz + z, Blocks.FARMLAND);
                }
            }
        }

        for (int cx = 1; cx < 8; cx += 2) {
            for (int cz = 1; cz < 8; cz += 2) {
                addBlock(cx + x, y + 1, cz + z, Blocks.OAK_LOG);
                addBlock(cx + x, y + 2, cz + z, Blocks.TORCH);
            }
        }
    }
}
