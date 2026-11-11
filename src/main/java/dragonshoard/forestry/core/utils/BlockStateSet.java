
package dragonshoard.forestry.core.utils;

import java.util.AbstractSet;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A set with fast {@link #contains(Object)} for BlockState.
 */
public class BlockStateSet extends AbstractSet<BlockState> {

    private final Set<BlockState> blockStates = new HashSet<>();
    private final Map<Block, Integer> blocks = new IdentityHashMap<>();

    @Override
    public boolean add(BlockState blockState) {
        if (!blockStates.add(blockState)) {
            return false;
        }

        Block block = blockState.getBlock();
        blocks.merge(block, 1, Integer::sum);

        return true;
    }

    @Override
    public boolean remove(Object object) {
        if (!(object instanceof BlockState)) {
            return false;
        }

        BlockState blockState = (BlockState) object;

        if (!blockStates.remove(blockState)) {
            return false;
        }

        Block block = blockState.getBlock();
        Integer count = blocks.get(block);

        if (count != null) {
            if (count <= 1) {
                blocks.remove(block);
            } else {
                blocks.put(block, count - 1);
            }
        }

        return true;
    }

    @Override
    public boolean contains(Object object) {
        if (!(object instanceof BlockState)) {
            return false;
        }

        BlockState blockState = (BlockState) object;
        Block block = blockState.getBlock();

        return blocks.containsKey(block) && blockStates.contains(blockState);
    }

    @Override
    public void clear() {
        blockStates.clear();
        blocks.clear();
    }

    @Override
    public Iterator<BlockState> iterator() {
        return blockStates.iterator();
    }

    @Override
    public int size() {
        return blockStates.size();
    }
}
