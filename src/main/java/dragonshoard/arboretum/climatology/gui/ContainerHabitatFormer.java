
package dragonshoard.arboretum.climatology.gui;

import java.util.List;

import dragonshoard.arboretum.api.climate.IClimateState;
import dragonshoard.arboretum.api.climate.IClimateTransformer;
import dragonshoard.arboretum.climatology.inventory.InventoryHabitatFormer;
import dragonshoard.arboretum.climatology.tiles.TileHabitatFormer;
import dragonshoard.arboretum.core.climate.ClimateStateHelper;
import dragonshoard.arboretum.core.gui.ContainerLiquidTanksHelper;
import dragonshoard.arboretum.core.gui.ContainerTile;
import dragonshoard.arboretum.core.gui.IContainerLiquidTanks;
import dragonshoard.arboretum.core.gui.IGuiSelectable;
import dragonshoard.arboretum.core.gui.slots.SlotLiquidIn;
import dragonshoard.arboretum.core.network.packets.PacketGuiUpdate;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fluids.IFluidTank;

public class ContainerHabitatFormer
        extends ContainerTile<TileHabitatFormer>
        implements IContainerLiquidTanks, IGuiSelectable {

    static final int REQUEST_ID_CIRCLE = 0;
    static final int REQUEST_ID_RANGE = 1;

    private IClimateState previousState =
            ClimateStateHelper.INSTANCE.absent();

    private IClimateState previousTarget =
            ClimateStateHelper.INSTANCE.absent();

    private IClimateState previousDefault =
            ClimateStateHelper.INSTANCE.absent();

    private int previousRange;
    private boolean previousCircular;

    private final ContainerLiquidTanksHelper<TileHabitatFormer> helper;

    public ContainerHabitatFormer(
            int containerId,
            Player player,
            TileHabitatFormer tile) {

        super(
                null,
                containerId,
                tile,
                player.getInventory(),
                8,
                151
        );

        this.helper = new ContainerLiquidTanksHelper<>(tile);

        addSlot(
                new SlotLiquidIn(
                        tile,
                        InventoryHabitatFormer.SLOT_INPUT,
                        129,
                        38
                )
        );
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();

        boolean guiNeedsUpdate = false;
        IClimateTransformer transformer = tile.getTransformer();

        IClimateState state = transformer.getCurrent();

        if (!previousState.equals(state)) {
            previousState = state;
            guiNeedsUpdate = true;
        }

        IClimateState target = transformer.getTarget();

        if (!previousTarget.equals(target)) {
            previousTarget = target;
            guiNeedsUpdate = true;
        }

        IClimateState defaultState = transformer.getDefault();

        if (!previousDefault.equals(defaultState)) {
            previousDefault = defaultState;
            guiNeedsUpdate = true;
        }

        int range = transformer.getRange();

        if (range != previousRange) {
            previousRange = range;
            guiNeedsUpdate = true;
        }

        boolean circular = transformer.isCircular();

        if (circular != previousCircular) {
            previousCircular = circular;
            guiNeedsUpdate = true;
        }

        if (guiNeedsUpdate) {
            sendPacketToListeners(new PacketGuiUpdate(tile));
        }

        tile.getTankManager().sendTankUpdate(this, List.of());
    }

    @Override
    public void handleSelectionRequest(
            ServerPlayer player,
            int primary,
            int secondary) {

        IClimateTransformer transformer = tile.getTransformer();

        switch (primary) {
            case REQUEST_ID_CIRCLE:
                transformer.setCircular(secondary == 1);
                break;

            case REQUEST_ID_RANGE:
                transformer.setRange(secondary);
                break;

            default:
                break;
        }
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void handlePipetteClickClient(int slot, Player player) {
        helper.handlePipetteClickClient(slot, player);
    }

    @Override
    public void handlePipetteClick(int slot, ServerPlayer player) {
        helper.handlePipetteClick(slot, player);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        tile.getTankManager().containerRemoved(this);
    }

    @Override
    public IFluidTank getTank(int slot) {
        return tile.getTankManager().getTank(slot);
    }
}
