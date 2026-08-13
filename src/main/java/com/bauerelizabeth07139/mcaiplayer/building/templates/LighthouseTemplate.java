package com.bauerelizabeth07139.mcaiplayer.building.templates;

import com.bauerelizabeth07139.mcaiplayer.building.BuildingTemplate;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;

public class LighthouseTemplate extends BuildingTemplate {
    public LighthouseTemplate() {
        super("Lighthouse", 5, 15, 5);
    }

    @Override
    protected void defineStructure() {
        BlockPos origin = getBuildOrigin();
        int x = origin.getX();
        int y = origin.getY();
        int z = origin.getZ();

        for (int level = 0; level < 15; level++) {
            for (int cx = 0; cx < 5; cx++) {
                for (int cz = 0; cz < 5; cz++) {
                    boolean isOuter = cx == 0 || cx == 4 || cz == 0 || cz == 4;
                    boolean isSolid = isOuter || (level < 4 && cx >= 1 && cx <= 3 && cz >= 1 && cz <= 3);
                    boolean hasWindow = isOuter && level % 3 == 0 && level > 2;

                    if (isSolid && !hasWindow) {
                        addBlock(cx + x, y + level, cz + z, Blocks.PRISMARINE_BRICKS);
                    } else if (hasWindow) {
                        addBlock(cx + x, y + level, cz + z, Blocks.GLASS_PANE);
                    }
                }
            }
        }

        for (int cx = 0; cx < 5; cx++) {
            for (int cz = 0; cz < 5; cz++) {
                addBlock(cx + x, y + 15, cz + z, Blocks.PRISMARINE_SLAB);
            }
        }

        addBlock(x + 2, y + 15, z + 2, Blocks.SEA_LANTERN);

        for (int cx = 1; cx < 4; cx++) {
            for (int cz = 1; cz < 4; cz++) {
                addBlock(cx + x, y + 14, cz + z, Blocks.PRISMARINE_BRICKS);
            }
        }
    }
}
