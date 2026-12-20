

package dragonshoard.arboretum.farming.tiles;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import dragonshoard.arboretum.api.circuits.ICircuitSocketType;
import dragonshoard.arboretum.api.core.IErrorLogic;
import dragonshoard.arboretum.api.core.IErrorLogicSource;
import dragonshoard.arboretum.api.multiblock.IFarmComponent;
import dragonshoard.arboretum.api.multiblock.IMultiblockController;
import dragonshoard.arboretum.core.circuits.ISocketable;
import dragonshoard.arboretum.core.fluids.ITankManager;
import dragonshoard.arboretum.core.inventory.IInventoryAdapter;
import dragonshoard.arboretum.core.multiblock.MultiblockTileEntityForestry;
import dragonshoard.arboretum.core.network.IStreamableGui;
import dragonshoard.arboretum.core.owner.IOwnedTile;
import dragonshoard.arboretum.core.owner.IOwnerHandler;
import dragonshoard.arboretum.core.tiles.ILiquidTankTile;
import dragonshoard.arboretum.core.tiles.ITitled;
import dragonshoard.arboretum.farming.blocks.BlockFarm;
import dragonshoard.arboretum.farming.blocks.EnumFarmBlockType;
import dragonshoard.arboretum.farming.gui.ContainerFarm;
import dragonshoard.arboretum.farming.gui.GuiFarm;
import dragonshoard.arboretum.farming.models.EnumFarmBlockTexture;
import dragonshoard.arboretum.farming.multiblock.MultiblockLogicFarm;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public abstract class TileFarm
        extends MultiblockTileEntityForestry<MultiblockLogicFarm>
        implements IFarmComponent, ISocketable, IStreamableGui,
        IErrorLogicSource, IOwnedTile, ITitled, ILiquidTankTile {

    private static final String FARM_BLOCK_TEXTURE_TAG = "FarmBlock";

    private EnumFarmBlockTexture farmBlockTexture = EnumFarmBlockTexture.BRICK_STONE;

    protected TileFarm(
            net.minecraft.world.level.block.entity.BlockEntityType<?> type,
            BlockPos pos,
            BlockState state) {
        super(type, pos, state, new MultiblockLogicFarm());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        farmBlockTexture = EnumFarmBlockTexture.getFromCompound(tag);
    }

    @Override
    public void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        farmBlockTexture.saveToCompound(tag);
    }

    public void setFarmBlockTexture(EnumFarmBlockTexture texture) {
        if (this.farmBlockTexture == texture) {
            return;
        }

        this.farmBlockTexture = texture;
        setChanged();

        if (level != null && !level.isClientSide) {
            // Refresh Forge model data so the custom farm model sees the
            // newly selected material instead of retaining its fallback.
            requestModelDataUpdate();

            level.sendBlockUpdated(
                    getBlockPos(),
                    getBlockState(),
                    getBlockState(),
                    net.minecraft.world.level.block.Block.UPDATE_CLIENTS);
        }
    }

    public EnumFarmBlockTexture getFarmBlockTexture() {
        return farmBlockTexture;
    }

    public EnumFarmBlockType getFarmBlockType() {
        return getBlockState().getValue(BlockFarm.META);
    }

    @Override
    protected void encodeDescriptionPacket(CompoundTag packetData) {
        super.encodeDescriptionPacket(packetData);
        farmBlockTexture.saveToCompound(packetData);
    }

    @Override
    protected void decodeDescriptionPacket(CompoundTag packetData) {
        super.decodeDescriptionPacket(packetData);
        farmBlockTexture = EnumFarmBlockTexture.getFromCompound(packetData);

        // The server sends the selected material in the block-entity update
        // packet. Refresh client model data after receiving that material.
        requestModelDataUpdate();
    }

    @Override
    public IInventoryAdapter getInternalInventory() {
        return getMultiblockLogic().getController().getInternalInventory();
    }

    @Override
    public ITankManager getTankManager() {
        return getMultiblockLogic().getController().getTankManager();
    }

    @Override
    public void onMachineAssembled(
            IMultiblockController controller,
            BlockPos minCoord,
            BlockPos maxCoord) {
        notifyNeighbors();
        setChanged();
    }

    @Override
    public void onMachineBroken() {
        notifyNeighbors();
        setChanged();
    }

    private void notifyNeighbors() {
        if (level != null) {
            level.updateNeighborsAt(getBlockPos(), getBlockState().getBlock());
        }
    }

    @Override
    public int getSocketCount() {
        return getMultiblockLogic().getController().getSocketCount();
    }

    @Override
    public ItemStack getSocket(int slot) {
        return getMultiblockLogic().getController().getSocket(slot);
    }

    @Override
    public void setSocket(int slot, ItemStack stack) {
        getMultiblockLogic().getController().setSocket(slot, stack);
        setChanged();
    }

    @Override
    public ICircuitSocketType getSocketType() {
        return getMultiblockLogic().getController().getSocketType();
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
    @OnlyIn(Dist.CLIENT)
    public AbstractContainerScreen<?> getGui(Player player, int data) {
        Inventory playerInventory = player.getInventory();
        return new GuiFarm(
                new ContainerFarm(player.containerMenu.containerId, playerInventory, this),
                playerInventory,
                getDisplayName()
        );
    }

    @Override
    public AbstractContainerMenu getContainer(Player player, int data) {
        return new ContainerFarm(player.containerMenu.containerId, player.getInventory(), this);
    }

    @Override
    public AbstractContainerMenu getContainer(
            Player player,
            int containerId,
            int data
    ) {
        return new ContainerFarm(containerId, player.getInventory(), this);
    }

    @Override
    public String getUnlocalizedTitle() {
        return "for.gui.farm.title";
    }

    public Component getDisplayName() {
        return Component.translatable(getUnlocalizedTitle());
    }
}
