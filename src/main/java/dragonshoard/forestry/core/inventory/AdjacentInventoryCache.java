
package dragonshoard.forestry.core.inventory;

import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;

import net.minecraftforge.items.IItemHandler;
import dragonshoard.core.world.AdjacentBlockEntityCache;
import dragonshoard.core.world.CoreBlockEntityUtil;


public final class AdjacentInventoryCache implements AdjacentBlockEntityCache.ICacheListener {

    public interface ITileFilter {
        boolean matches(BlockEntity tile);
    }

    private final AdjacentBlockEntityCache cache;
    private boolean changed = true;
    private final List<IItemHandler> inventories = new LinkedList<>();
    private final IItemHandler[] sides = new IItemHandler[Direction.values().length];

    @Nullable
    private final Comparator<IItemHandler> sorter;

    @Nullable
    private final ITileFilter filter;

    public AdjacentInventoryCache(BlockEntity tile, AdjacentBlockEntityCache cache) {
        this(tile, cache, null, null);
    }

    public AdjacentInventoryCache(
            BlockEntity tile,
            AdjacentBlockEntityCache cache,
            @Nullable ITileFilter filter) {
        this(tile, cache, filter, null);
    }

    public AdjacentInventoryCache(
            BlockEntity tile,
            AdjacentBlockEntityCache cache,
            @Nullable ITileFilter filter,
            @Nullable Comparator<IItemHandler> sorter) {
        this.cache = cache;
        this.filter = filter;
        this.sorter = sorter;
        cache.addListener(this);
    }

    @Nullable
    public IItemHandler getAdjacentInventory(Direction side) {
        checkChanged();
        return sides[side.ordinal()];
    }

    public Collection<IItemHandler> getAdjacentInventories() {
        checkChanged();
        return inventories;
    }

    public Collection<IItemHandler> getAdjacentInventoriesOtherThan(Direction side) {
        checkChanged();

        Collection<IItemHandler> result = new LinkedList<>(inventories);
        IItemHandler excluded = getAdjacentInventory(side);
        if (excluded != null) {
            result.remove(excluded);
        }
        return result;
    }

    @Override
    public void changed() {
        changed = true;
    }

    @Override
    public void purge() {
        inventories.clear();
        Arrays.fill(sides, null);
    }

    private void checkChanged() {
        cache.refresh();

        if (!changed) {
            return;
        }

        changed = false;
        purge();

        for (Direction side : Direction.values()) {
            BlockEntity tile = cache.getTileOnSide(side);

            if (tile == null || (filter != null && !filter.matches(tile))) {
                continue;
            }

            IItemHandler inventory =
            		CoreBlockEntityUtil.getInventoryFromTile(tile, side.getOpposite());

            if (inventory != null) {
                sides[side.ordinal()] = inventory;
                inventories.add(inventory);
            }
        }

        if (sorter != null) {
            inventories.sort(sorter);
        }
    }
}
