package dragonshoard.misc.chunkloader.tile;

import dragonshoard.config.Configurations;
import dragonshoard.misc.chunkloader.Owner;
import dragonshoard.misc.chunkloader.Shape;
import dragonshoard.misc.chunkloader.data.Loader;
import dragonshoard.misc.chunkloader.data.WorldLoaderList;
import dragonshoard.misc.chunkloader.fuel.ChunkLoaderFuels;
import dragonshoard.registry.BlockEntitieReg;
import dragonshoard.registry.BlockReg;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;

public class TileChunkLoader extends BlockEntity {

    private Loader loader;
    private BlockPos previousPosition;
    
    private int radius = 0;
    private Shape shape = Shape.SQUARE;
    public static final int MAX_RADIUS = 4;
    
    private final ItemStackHandler fuelInventory = new ItemStackHandler(1) {
        @Override
        protected void onContentsChanged(int slot) {
            TileChunkLoader.this.setChanged();
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == 0 && ChunkLoaderFuels.get(stack) > 0;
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

        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        WorldLoaderList worldLoaders = WorldLoaderList.get(serverLevel);

        if (previousPosition != null
                && !previousPosition.equals(worldPosition)
                && serverLevel.hasChunkAt(previousPosition)
                && !serverLevel.getBlockState(previousPosition)
                        .is(BlockReg.CHUNK_LOADER.get())) {

            Loader movedLoader =
                    worldLoaders.getRecentlyRemovedLoader(previousPosition);

            if (movedLoader != null) {
                movedLoader.setPosition(worldPosition);

                // The old record has already released its quota accounting.
                movedLoader.setActive(false);

                movedLoader.setCoveredChunks(
                        shape.getLoadedChunks(
                                worldPosition.getX() >> 4,
                                worldPosition.getZ() >> 4,
                                radius
                        )
                );

                loader = movedLoader;

                worldLoaders.addLoader(serverLevel, movedLoader);
                worldLoaders.updateLoaderActiveState(serverLevel, movedLoader);

                setChanged();
                return;
            }
        }

        getOrCreateLoader(serverLevel);
        updateShape();
    }

    private Loader getOrCreateLoader(ServerLevel level) {
        if (loader == null) {
        	loader = WorldLoaderList.get(level)
        	        .getOrCreateLoaderAt(level, worldPosition);
        }

        return loader;
    }

    public void onPlaced(String owner) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        Loader loader = getOrCreateLoader(serverLevel);
        loader.setOwner(owner);

        java.util.UUID ownerId = Owner.getGameProfileID(owner);

        boolean online = ownerId != null
                && serverLevel.getServer()
                        .getPlayerList()
                        .getPlayer(ownerId) != null;

        loader.setOnlineOK(online);

        WorldLoaderList loaderList = WorldLoaderList.get(serverLevel);
        loaderList.updateLoaderActiveState(serverLevel, loader);
        loaderList.setDirty();

        setChanged();
    }

    public Loader getLoader() {
        return loader;
    }
    
    public int getRadius() {
        return radius;
    }

    public void setRadius(int radius) {
        this.radius = Math.max(0, Math.min(MAX_RADIUS, radius));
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
        tag.putLong("previousPosition", worldPosition.asLong());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        
        previousPosition = tag.contains("previousPosition")
                ? BlockPos.of(tag.getLong("previousPosition"))
                : worldPosition;

        radius = Math.max(
                0,
                Math.min(MAX_RADIUS, tag.getInt("radius"))
        );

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
    
    public static void serverTick(
            Level level,
            BlockPos pos,
            BlockState state,
            TileChunkLoader tile
    ) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        Loader loader = tile.getOrCreateLoader(serverLevel);

        boolean requireFuel = Configurations.CHUNKLOADER_REQUIRE_FUEL.get();
        boolean previousFuelState = loader.hasFuel();

        if (!requireFuel) {
            loader.setFuelOK(true);
        } else {
            int usedFuel = tile.getNumChunks();

            while (tile.remainingFuelTicks < usedFuel
                    && tile.consumeFuelItem()) {
                // Keep adding fuel until there is enough for one tick.
            }

            if (tile.remainingFuelTicks < usedFuel) {
                tile.remainingFuelTicks = 0;
                loader.setFuelOK(false);
            } else {
                loader.setFuelOK(true);
            }
        }

        if (previousFuelState != loader.hasFuel()) {
            WorldLoaderList.get(serverLevel)
                    .updateLoaderActiveState(serverLevel, loader);
        }

        if (requireFuel && loader.isActive()) {
            tile.remainingFuelTicks -= tile.getNumChunks();
            tile.setChanged();
        }
    }

    private boolean consumeFuelItem() {
        ItemStack stack = fuelInventory.getStackInSlot(0);

        int fuelTicks = ChunkLoaderFuels.get(stack);

        if (fuelTicks <= 0) {
            return false;
        }

        fuelInventory.extractItem(0, 1, false);

        remainingFuelTicks += fuelTicks;
        currentFuelTicks = fuelTicks;

        setChanged();

        return true;
    }
    
    private LazyOptional<IItemHandler> externalFuelHandler =
            LazyOptional.of(this::createExternalFuelHandler);

    private IItemHandler createExternalFuelHandler() {
        return new IItemHandler() {

            @Override
            public int getSlots() {
                return fuelInventory.getSlots();
            }

            @Override
            public ItemStack getStackInSlot(int slot) {
                return fuelInventory.getStackInSlot(slot);
            }

            @Override
            public ItemStack insertItem(
                    int slot,
                    ItemStack stack,
                    boolean simulate
            ) {
                if (!Configurations.CHUNKLOADER_ALLOW_FUEL_PIPING.get()
                        || slot != 0
                        || ChunkLoaderFuels.get(stack) <= 0) {
                    return stack;
                }

                return fuelInventory.insertItem(slot, stack, simulate);
            }

            @Override
            public ItemStack extractItem(
                    int slot,
                    int amount,
                    boolean simulate
            ) {
                return ItemStack.EMPTY;
            }

            @Override
            public int getSlotLimit(int slot) {
                return fuelInventory.getSlotLimit(slot);
            }

            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return Configurations.CHUNKLOADER_ALLOW_FUEL_PIPING.get()
                        && fuelInventory.isItemValid(slot, stack);
            }
        };
    }
    
    @Override
    public <T> LazyOptional<T> getCapability(
            Capability<T> capability,
            Direction side
    ) {
        if (capability == ForgeCapabilities.ITEM_HANDLER) {
            return externalFuelHandler.cast();
        }

        return super.getCapability(capability, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        externalFuelHandler.invalidate();
    }

    @Override
    public void reviveCaps() {
        super.reviveCaps();
        externalFuelHandler = LazyOptional.of(this::createExternalFuelHandler);
    }
    
    public ItemStackHandler getFuelInventory() {
        return fuelInventory;
    }
    
    public int getCurrentFuelTicks() {
        return currentFuelTicks;
    }

    public int getRemainingFuelTicks() {
        return remainingFuelTicks;
    }
}