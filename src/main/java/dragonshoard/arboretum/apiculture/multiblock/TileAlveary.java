
package dragonshoard.arboretum.apiculture.multiblock;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.apiculture.IBeeHousing;
import dragonshoard.arboretum.api.apiculture.IBeeHousingInventory;
import dragonshoard.arboretum.api.apiculture.IBeeListener;
import dragonshoard.arboretum.api.apiculture.IBeeModifier;
import dragonshoard.arboretum.api.apiculture.IBeekeepingLogic;
import dragonshoard.arboretum.api.climate.ClimateCapabilities;
import dragonshoard.arboretum.api.climate.IClimateListener;
import dragonshoard.arboretum.api.core.EnumHumidity;
import dragonshoard.arboretum.api.core.EnumTemperature;
import dragonshoard.arboretum.api.core.IErrorLogic;
import dragonshoard.arboretum.api.multiblock.IAlvearyComponent;
import dragonshoard.arboretum.api.multiblock.IMultiblockController;
import dragonshoard.arboretum.apiculture.blocks.BlockAlveary;
import dragonshoard.arboretum.apiculture.blocks.BlockAlvearyType;
import dragonshoard.arboretum.core.inventory.IInventoryAdapter;
import dragonshoard.arboretum.core.multiblock.MultiblockTileEntityForestry;
import dragonshoard.arboretum.core.network.IStreamableGui;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import dragonshoard.arboretum.core.owner.IOwnedTile;
import dragonshoard.arboretum.core.owner.IOwnerHandler;
import dragonshoard.arboretum.core.tiles.IClimatised;
import dragonshoard.arboretum.core.tiles.ITitled;

import java.io.IOException;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.wrapper.InvWrapper;
import net.minecraftforge.items.wrapper.SidedInvWrapper;

public abstract class TileAlveary
        extends MultiblockTileEntityForestry<MultiblockLogicAlveary>
        implements IBeeHousing, IAlvearyComponent, IOwnedTile,
        IStreamableGui, ITitled, IClimatised {

    private final String unlocalizedTitle;

    protected TileAlveary(
            BlockEntityType<?> tileEntityType,
            BlockPos pos,
            BlockState state) {

        this(tileEntityType, pos, state, BlockAlvearyType.PLAIN);
    }

    protected TileAlveary(
            BlockEntityType<?> tileEntityType,
            BlockPos pos,
            BlockState state,
            BlockAlvearyType type) {

        super(tileEntityType, pos, state, new MultiblockLogicAlveary());

        this.unlocalizedTitle = "tile.for.alveary." + type + ".name";
    }

    @Override
    public void onMachineAssembled(
            IMultiblockController multiblockController,
            BlockPos minCoord,
            BlockPos maxCoord) {

        Level level = getLevel();
        if (level == null) {
            return;
        }

        if (level.isClientSide) {
            level.sendBlockUpdated(
                    getBlockPos(),
                    getBlockState(),
                    getBlockState(),
                    3);
        } else {
            BlockAlveary.updateVisualState(level, getBlockPos(), true, maxCoord.getY());
        }

        level.updateNeighbourForOutputSignal(getBlockPos(), getBlockState().getBlock());
    }

    @Override
    public void onMachineBroken() {
        Level level = getLevel();
        if (level == null) {
            return;
        }

        if (level.isClientSide) {
            level.sendBlockUpdated(
                    getBlockPos(),
                    getBlockState(),
                    getBlockState(),
                    3);
        } else {
            BlockAlveary.updateVisualState(level, getBlockPos(), false, getBlockPos().getY());
        }

        level.updateNeighbourForOutputSignal(getBlockPos(), getBlockState().getBlock());
        setChanged();
    }


    @Override
    @Nullable
    public <T> LazyOptional<T> getCapability(
            Capability<T> capability,
            @Nullable Direction facing) {

        LazyOptional<T> inherited = super.getCapability(capability, facing);
        if (inherited.isPresent()) {
            return inherited;
        }

        if (capability == ForgeCapabilities.ITEM_HANDLER) {
            IInventoryAdapter inventory = getInternalInventory();

            IItemHandler handler = facing == null
                    ? new InvWrapper(inventory)
                    : new SidedInvWrapper(inventory, facing);

            return LazyOptional.of(() -> handler).cast();
        }

        if (capability == ClimateCapabilities.CLIMATE_LISTENER) {
            if (getMultiblockLogic().getController() == null) {
                return LazyOptional.empty();
            }

            IClimateListener listener =
                    getMultiblockLogic().getController().getClimateListener();

            return LazyOptional.of(() -> listener).cast();
        }

        return LazyOptional.empty();
    }

    /* IBeeHousing */

    @Override
    public Biome getBiome() {
        return getMultiblockLogic().getController().getBiome();
    }

    @Override
    public Iterable<IBeeModifier> getBeeModifiers() {
        return getMultiblockLogic().getController().getBeeModifiers();
    }

    @Override
    public Iterable<IBeeListener> getBeeListeners() {
        return getMultiblockLogic().getController().getBeeListeners();
    }

    @Override
    public IBeeHousingInventory getBeeInventory() {
        return getMultiblockLogic().getController().getBeeInventory();
    }

    @Override
    public IBeekeepingLogic getBeekeepingLogic() {
        return getMultiblockLogic().getController().getBeekeepingLogic();
    }

    @Override
    public Vec3 getBeeFXCoordinates() {
        return getMultiblockLogic().getController().getBeeFXCoordinates();
    }

    /* IClimatised */

    @Override
    public EnumTemperature getTemperature() {
        return getMultiblockLogic().getController().getTemperature();
    }

    @Override
    public EnumHumidity getHumidity() {
        return getMultiblockLogic().getController().getHumidity();
    }

    @Override
    public int getBlockLightValue() {
        return getMultiblockLogic().getController().getBlockLightValue();
    }

    @Override
    public boolean canBlockSeeTheSky() {
        return getMultiblockLogic().getController().canBlockSeeTheSky();
    }

    @Override
    public boolean isRaining() {
        return getMultiblockLogic().getController().isRaining();
    }

    @Override
    public IErrorLogic getErrorLogic() {
        return getMultiblockLogic().getController().getErrorLogic();
    }

    @Override
    public IOwnerHandler getOwnerHandler() {
        return getMultiblockLogic().getController().getOwnerHandler();
    }

    @Override
    public IInventoryAdapter getInternalInventory() {
        return getMultiblockLogic().getController().getInternalInventory();
    }

    @Override
    public String getUnlocalizedTitle() {
        return unlocalizedTitle;
    }

    @Override
    public float getExactTemperature() {
        return getMultiblockLogic().getController().getExactTemperature();
    }

    @Override
    public float getExactHumidity() {
        return getMultiblockLogic().getController().getExactHumidity();
    }

    /* IStreamableGui */

    @Override
    public void writeGuiData(PacketBufferForestry data) {
        getMultiblockLogic().getController().writeGuiData(data);
    }

    @Override
    public void readGuiData(PacketBufferForestry data) throws IOException {
        getMultiblockLogic().getController().readGuiData(data);
    }

    /*
     * The legacy getGui(EntityPlayer, int) and getContainer(EntityPlayer, int)
     * methods must be replaced by the menu/screen registration pattern used
     * by the migrated Forestry GUI classes.
     */
}
