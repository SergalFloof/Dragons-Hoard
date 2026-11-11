
package dragonshoard.forestry.core.multiblock;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.chunk.LevelChunk;

import dragonshoard.forestry.api.multiblock.IMultiblockComponent;
import dragonshoard.forestry.api.multiblock.IMultiblockController;
import dragonshoard.forestry.api.multiblock.IMultiblockLogic;
import dragonshoard.forestry.core.tiles.TileUtil;

public final class MultiblockUtil {

    private MultiblockUtil() {
    }

    /**
     * Returns references to neighboring multiblock components.
     *
     * On the server, neighboring positions in unloaded chunks are skipped
     * rather than causing those chunks to load.
     */
    public static List<IMultiblockComponent> getNeighboringParts(
            Level level, IMultiblockComponent part) {
        BlockPos partPos = part.getCoordinates();
        List<IMultiblockComponent> neighborParts = new ArrayList<>(Direction.values().length);

        for (Direction direction : Direction.values()) {
            BlockPos neighborPos = partPos.relative(direction);

            if (!level.hasChunkAt(neighborPos)) {
                continue;
            }

            TileUtil.actOnTile(
                    level, neighborPos, IMultiblockComponent.class, neighborParts::add);
        }

        return neighborParts;
    }

    @Nullable
    public static <C extends IMultiblockComponent> C getComponent(
            LevelAccessor level, BlockPos pos, Class<C> componentClass) {
        return TileUtil.getTile(level, pos, componentClass);
    }

    @Nullable
    public static <C extends IMultiblockComponent,
            L extends IMultiblockLogic> L getLogic(
            LevelAccessor level, BlockPos pos, Class<C> componentClass) {
        C component = getComponent(level, pos, componentClass);
        if (component == null) {
            return null;
        }

        return castLogic(component.getMultiblockLogic());
    }

    @Nullable
    public static <C extends IMultiblockComponent,
            L extends IMultiblockLogic,
            M extends IMultiblockController> M getController(
            LevelAccessor level, BlockPos pos, Class<C> componentClass) {
        L logic = getLogic(level, pos, componentClass);
        if (logic == null || !logic.isConnected()) {
            return null;
        }

        return castController(logic.getController());
    }

    @SuppressWarnings("unchecked")
    @Nullable
    private static <L extends IMultiblockLogic> L castLogic(
            IMultiblockLogic logic) {
        return (L) logic;
    }

    @SuppressWarnings("unchecked")
    @Nullable
    private static <M extends IMultiblockController> M castController(
            IMultiblockController controller) {
        return (M) controller;
    }
}
