package dragonshoard.core.marker;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import javax.annotation.Nullable;

import dragonshoard.core.tile.TileMarker;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;

public abstract class MarkerConnection<C extends MarkerConnection<C>> {

    public final MarkerSubCache<C> subCache;

    public MarkerConnection(MarkerSubCache<C> subCache) {
        this.subCache = subCache;
    }

    public abstract void removeMarker(BlockPos pos);

    public abstract Collection<BlockPos> getMarkerPositions();

    public abstract void renderInWorld();

    public void getDebugInfo(BlockPos caller, List<String> left) {
        Collection<BlockPos> positions = getMarkerPositions();
        List<BlockPos> list = new ArrayList<>(positions);

        if (positions instanceof Set<?>) {
            Collections.sort(list);
        }

        for (BlockPos pos : list) {
            TileMarker<C> marker = subCache.getMarker(pos);

            String info = "  " + pos + " [";

            if (marker == null) {
                info += ChatFormatting.RED + "U";
            } else {
                info += ChatFormatting.GREEN + "L";
            }

            if (pos.equals(caller)) {
                info += ChatFormatting.BLACK + "S";
            } else {
                info += ChatFormatting.AQUA + "C";
            }

            info += getTypeInfo(pos, marker);
            info += ChatFormatting.RESET + "]";

            left.add(info);
        }
    }

    protected String getTypeInfo(
            BlockPos pos,
            @Nullable TileMarker<C> value
    ) {
        return "";
    }
}