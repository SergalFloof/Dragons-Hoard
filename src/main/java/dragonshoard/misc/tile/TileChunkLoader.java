package dragonshoard.misc.tile;

import dragonshoard.misc.chunkloader.Owner;
import dragonshoard.misc.chunkloader.Shape;
import dragonshoard.misc.chunkloader.data.Loader;
import dragonshoard.misc.chunkloader.data.WorldLoaderList;
import dragonshoard.registry.BlockEntitieReg;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class TileChunkLoader extends BlockEntity {

    private Loader loader;
    
    private int radius = 0;
    private Shape shape = Shape.SQUARE;

    public TileChunkLoader(BlockPos pos, BlockState state) {
        super(BlockEntitieReg.CHUNK_LOADER.get(), pos, state);
    }

    @Override
    public void onLoad() {
        super.onLoad();

        if (level instanceof ServerLevel serverLevel) {
            getOrCreateLoader(serverLevel);
        }
    }

    private Loader getOrCreateLoader(ServerLevel level) {
        if (loader == null) {
            loader = WorldLoaderList.get(level)
                    .getOrCreateLoaderAt(worldPosition);
        }

        return loader;
    }

    public void onPlaced(String owner) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        Loader loader = getOrCreateLoader(serverLevel);
        loader.setOwner(owner);

        WorldLoaderList.get(serverLevel).setDirty();
        setChanged();
    }

    public Loader getLoader() {
        return loader;
    }
    
    public int getRadius() {
        return radius;
    }

    public void setRadius(int radius) {
        this.radius = Math.max(0, radius);
        updateShape();
    }

    public Shape getShape() {
        return shape;
    }

    public void setShape(Shape shape) {
        this.shape = shape == null ? Shape.SQUARE : shape;
        updateShape();
    }

    public int getNumChunks() {
        return shape.getNumChunks(radius);
    }

    private void updateShape() {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        Loader loader = getOrCreateLoader(serverLevel);

        loader.setCoveredChunks(
                shape.getLoadedChunks(
                        worldPosition.getX() >> 4,
                        worldPosition.getZ() >> 4,
                        radius
                )
        );

        WorldLoaderList.get(serverLevel).setDirty();
        setChanged();
    }
}