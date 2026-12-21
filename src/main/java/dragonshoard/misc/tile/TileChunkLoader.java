package dragonshoard.misc.tile;

import dragonshoard.misc.chunkloader.Owner;
import dragonshoard.misc.chunkloader.Shape;
import dragonshoard.misc.chunkloader.data.Loader;
import dragonshoard.misc.chunkloader.data.WorldLoaderList;
import dragonshoard.registry.BlockEntitieReg;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.ItemStackHandler;

public class TileChunkLoader extends BlockEntity {

    private Loader loader;
    
    private int radius = 0;
    private Shape shape = Shape.SQUARE;
    
    private final ItemStackHandler fuelInventory = new ItemStackHandler(1) {
        @Override
        protected void onContentsChanged(int slot) {
            TileChunkLoader.this.setChanged();
        }
    };

    private int currentFuelTicks = 1;
    private int remainingFuelTicks = 0;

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
    
    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);

        tag.putInt("radius", radius);
        tag.putInt("shape", shape.ordinal());
        tag.put("fuelInventory", fuelInventory.serializeNBT());
        tag.putInt("currentFuelTicks", currentFuelTicks);
        tag.putInt("remainingFuelTicks", remainingFuelTicks);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);

        radius = Math.max(0, tag.getInt("radius"));

        int shapeIndex = tag.getInt("shape");
        Shape[] shapes = Shape.values();

        if (shapeIndex >= 0 && shapeIndex < shapes.length) {
            shape = shapes[shapeIndex];
        } else {
            shape = Shape.SQUARE;
        }
        if (tag.contains("fuelInventory")) {
            fuelInventory.deserializeNBT(tag.getCompound("fuelInventory"));
        }

        currentFuelTicks = Math.max(1, tag.getInt("currentFuelTicks"));
        remainingFuelTicks = Math.max(0, tag.getInt("remainingFuelTicks"));
    }

    private void updateShape() {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        Loader loader = getOrCreateLoader(serverLevel);

        WorldLoaderList.get(serverLevel).updateLoaderChunks(
                serverLevel,
                loader,
                shape.getLoadedChunks(
                        worldPosition.getX() >> 4,
                        worldPosition.getZ() >> 4,
                        radius
                )
        );

        setChanged();
    }
}