package com.bauerelizabeth07139.mcaiplayer.building;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public abstract class BuildingTemplate {
    private final String name;
    private final int width;
    private final int height;
    private final int depth;
    private final BlockPos buildOrigin;

    private final List<BlockEntry> blocks = new ArrayList<>();
    private final Map<Block, Integer> materialCount = new HashMap<>();

    public record Material(Block block, int count) {}
    public record BlockEntry(Block block, BlockState state, BlockPos pos) {}

    public BuildingTemplate(String name, int width, int height, int depth) {
        this(name, width, height, depth, BlockPos.ZERO);
    }

    public BuildingTemplate(String name, int width, int height, int depth, BlockPos origin) {
        this.name = name;
        this.width = width;
        this.height = height;
        this.depth = depth;
        this.buildOrigin = origin;
    }

    protected void addBlock(int x, int y, int z, Block block) {
        addBlock(x, y, z, block, block.defaultBlockState());
    }

    protected void addBlock(int x, int y, int z, Block block, BlockState state) {
        BlockPos pos = buildOrigin.offset(x, y, z);
        blocks.add(new BlockEntry(block, state, pos));
        materialCount.merge(block, 1, Integer::sum);
    }

    protected void fillArea(int x1, int y1, int z1, int x2, int y2, int z2, Block block) {
        for (int x = Math.min(x1, x2); x <= Math.max(x1, x2); x++) {
            for (int y = Math.min(y1, y2); y <= Math.max(y1, y2); y++) {
                for (int z = Math.min(z1, z2); z <= Math.max(z1, z2); z++) {
                    addBlock(x, y, z, block);
                }
            }
        }
    }

    protected void placeWalls(int baseX, int baseY, int baseZ, int w, int h, int d, Block block) {
        for (int x = baseX; x < baseX + w; x++) {
            for (int y = baseY; y < baseY + h; y++) {
                addBlock(x, y, baseZ, block);
                addBlock(x, y, baseZ + d - 1, block);
            }
        }
        for (int z = baseZ; z < baseZ + d; z++) {
            for (int y = baseY; y < baseY + h; y++) {
                addBlock(baseX, y, z, block);
                addBlock(baseX + w - 1, y, z, block);
            }
        }
    }

    public String getName() { return name; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public int getDepth() { return depth; }
    public BlockPos getBuildOrigin() { return buildOrigin; }

    public List<BlockEntry> getBlocks() {
        return new ArrayList<>(blocks);
    }

    public List<Material> getRequiredMaterials() {
        List<Material> materials = new ArrayList<>();
        for (Map.Entry<Block, Integer> entry : materialCount.entrySet()) {
            materials.add(new Material(entry.getKey(), entry.getValue()));
        }
        return materials;
    }

    public void generate() {
        blocks.clear();
        materialCount.clear();
        defineStructure();
    }

    protected abstract void defineStructure();
}
