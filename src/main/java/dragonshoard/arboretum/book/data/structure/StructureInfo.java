package dragonshoard.arboretum.book.data.structure;

import java.util.Map;
import java.util.Optional;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class StructureInfo {
    public BlockState[][][] data;

    public int blockCount = 0;
    public int[] countPerLevel;

    public int structureHeight = 0;
    public int structureLength = 0;
    public int structureWidth = 0;
    public int showLayer = -1;

    private int blockIndex = 0;
    private int maxBlockIndex;

    public StructureInfo(int length, int height, int width, BlockData[] blockData) {
        this.structureWidth = width;
        this.structureHeight = height;
        this.structureLength = length;

        BlockState[][][] states = new BlockState[height][length][width];

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < length; x++) {
                for (int z = 0; z < width; z++) {
                    for (BlockData block : blockData) {
                        if (inside(x, y, z, block.pos, block.endPos)) {
                            states[y][x][z] = convert(block);
                            break;
                        }
                    }
                }
            }
        }

        data = states;
        maxBlockIndex = blockIndex =
                structureHeight * structureLength * structureWidth;
    }

    private BlockState convert(BlockData blockData) {
        ResourceLocation blockId = ResourceLocation.tryParse(blockData.block);

        if (blockId == null) {
            return Blocks.AIR.defaultBlockState();
        }

        Optional<Block> blockOptional = BuiltInRegistries.BLOCK.getOptional(blockId);

        if (blockOptional.isEmpty()) {
            return Blocks.AIR.defaultBlockState();
        }

        Block block = blockOptional.get();

        if (blockData.state == null || blockData.state.isEmpty()) {
            // Legacy metadata has no direct equivalent in modern Minecraft.
            // Use the default state when no named properties are available.
            return block.defaultBlockState();
        }

        BlockState state = block.defaultBlockState();

        for (Map.Entry<String, String> entry : blockData.state.entrySet()) {
            Optional<Property<?>> property =
                    state.getProperties().stream()
                            .filter(candidate -> candidate.getName().equals(entry.getKey()))
                            .findFirst();

            if (property.isPresent()) {
                state = setProperty(state, property.get(), entry.getValue());
            }
        }

        return state;
    }

    private <T extends Comparable<T>> BlockState setProperty(
            BlockState state,
            Property<T> property,
            String valueString) {

        Optional<T> value = property.getValue(valueString);

        if (value.isPresent()) {
            state = state.setValue(property, value.get());
        }

        return state;
    }

    private boolean inside(
            int x,
            int y,
            int z,
            int[] rangeStart,
            int[] rangeEnd) {

        if (x >= rangeStart[0] && x <= rangeEnd[0]) {
            if (y >= rangeStart[1] && y <= rangeEnd[1]) {
                return z >= rangeStart[2] && z <= rangeEnd[2];
            }
        }

        return false;
    }

    public void setShowLayer(int layer) {
        showLayer = layer;
        blockIndex = (layer + 1) * (structureLength * structureWidth) - 1;
    }

    public void reset() {
        blockIndex = maxBlockIndex;
    }

    public boolean canStep() {
        int index = blockIndex;

        do {
            if (++index >= maxBlockIndex) {
                return false;
            }
        } while (isEmpty(index));

        return true;
    }

    public void step() {
        int start = blockIndex;

        do {
            if (++blockIndex >= maxBlockIndex) {
                blockIndex = 0;
            }
        } while (isEmpty(blockIndex) && blockIndex != start);
    }

    private boolean isEmpty(int index) {
        int y = index / (structureLength * structureWidth);
        int r = index % (structureLength * structureWidth);
        int x = r / structureWidth;
        int z = r % structureWidth;

        BlockState state = data[y][x][z];

        return state == null || state.isAir();
    }

    public int getLimiter() {
        return blockIndex;
    }
}