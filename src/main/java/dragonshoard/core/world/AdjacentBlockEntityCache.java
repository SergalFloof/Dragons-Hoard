package dragonshoard.core.world;

import javax.annotation.Nullable;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;


public final class AdjacentBlockEntityCache {

    private static final int DELAY_MIN = 20;
    private static final int DELAY_MAX = 2400;
    private static final int DELAY_STEP = 2;

    private final Timer[] timer = new Timer[6];
    private final BlockEntity[] cache = new BlockEntity[6];
    private final int[] delay = new int[6];
    private final BlockEntity source;
    private final Set<ICacheListener> listeners = new LinkedHashSet<>();

    public interface ICacheListener {
        void changed();
        void purge();
    }

    public AdjacentBlockEntityCache(BlockEntity tile) {
        this.source = tile;
        Arrays.fill(delay, DELAY_MIN);

        for (int i = 0; i < timer.length; i++) {
            timer[i] = new Timer();
        }
    }

    public void addListener(ICacheListener listener) {
        listeners.add(listener);
    }

    @Nullable
    private BlockEntity searchSide(Direction side) {
        Level level = source.getLevel();
        if (level == null) {
            return null;
        }

        BlockPos pos = source.getBlockPos().relative(side);

        if (level.hasChunkAt(pos) && !level.isEmptyBlock(pos)) {
        	return level.getBlockEntity(pos);
        }

        return null;
    }

    public void refresh() {
        for (Direction side : Direction.values()) {
            getTileOnSide(side);
        }
    }

    public void purge() {
        Arrays.fill(cache, null);
        Arrays.fill(delay, DELAY_MIN);

        for (Timer t : timer) {
            t.reset();
        }

        changed();

        for (ICacheListener listener : listeners) {
            listener.purge();
        }
    }

    public void onNeighborChange() {
        Arrays.fill(delay, DELAY_MIN);
    }

    protected void setTile(int side, @Nullable BlockEntity tile) {
        if (cache[side] != tile) {
            cache[side] = tile;
            changed();
        }
    }

    private void changed() {
        for (ICacheListener listener : listeners) {
            listener.changed();
        }
    }

    private boolean areCoordinatesOnSide(Direction side, BlockEntity target) {
        BlockPos expected = source.getBlockPos().relative(side);
        return expected.equals(target.getBlockPos());
    }

    @Nullable
    public BlockEntity getTileOnSide(Direction side) {
        int s = side.ordinal();

        if (cache[s] != null) {
            if (cache[s].isRemoved() || !areCoordinatesOnSide(side, cache[s])) {
                setTile(s, null);
            } else {
                return cache[s];
            }
        }

        Level level = source.getLevel();
        if (level == null) {
            return null;
        }

        if (timer[s].hasTriggered(level, delay[s])) {
            setTile(s, searchSide(side));

            if (cache[s] == null) {
                incrementDelay(s);
            } else {
                delay[s] = DELAY_MIN;
            }
        }

        return cache[s];
    }

    private void incrementDelay(int side) {
        delay[side] += DELAY_STEP;

        if (delay[side] > DELAY_MAX) {
            delay[side] = DELAY_MAX;
        }
    }

    public BlockEntity getSource() {
        return source;
    }

    private static class Timer {

        private long startTime = Long.MIN_VALUE;

        public boolean hasTriggered(Level level, int ticks) {
            long currentTime = level.getGameTime();

            if (currentTime >= ticks + startTime || startTime > currentTime) {
                startTime = currentTime;
                return true;
            }

            return false;
        }

        public void reset() {
            startTime = Long.MIN_VALUE;
        }
    }
}