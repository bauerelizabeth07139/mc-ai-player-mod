package com.bauerelizabeth07139.mcaiplayer.building.templates;

import com.bauerelizabeth07139.mcaiplayer.building.BuildingTemplate;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.core.Direction;

public class WoodenCabinTemplate extends BuildingTemplate {
    public WoodenCabinTemplate() {
        super("Wooden Cabin", 5, 3, 5);
    }

    @Override
    protected void defineStructure() {
        BlockPos origin = getBuildOrigin();
        int x = origin.getX();
        int y = origin.getY();
        int z = origin.getZ();

        for (int cx = 0; cx < 5; cx++) {
            for (int cz = 0; cz < 5; cz++) {
                addBlock(cx + x, y, cz + z, Blocks.OAK_PLANKS);
            }
        }

        placeWalls(x, y + 1, z, 5, 2, 5, Blocks.OAK_LOG);

        for (int cx = 0; cx < 5; cx++) {
            for (int cz = 0; cz < 5; cz++) {
                if (cx == 2 && cz == 0) {
                    addBlock(cx + x, y + 1, cz + z, Blocks.OAK_DOOR, Blocks.OAK_DOOR.defaultBlockState()
                            .setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH));
                } else {
                    addBlock(cx + x, y + 1, cz + z, Blocks.GLASS_PANE);
                }
            }
        }

        addBlock(x + 2, y + 3, z + 2, Blocks.OAK_STAIRS);
    }
}
