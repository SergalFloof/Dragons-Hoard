
package dragonshoard.arboretum.core.gui;

import com.google.common.collect.ImmutableSet;

import javax.annotation.Nullable;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntity;
import dragonshoard.arboretum.api.core.IErrorLogicSource;
import dragonshoard.arboretum.api.core.IErrorState;
import dragonshoard.arboretum.api.core.ILocatable;
import dragonshoard.arboretum.core.network.IStreamableGui;
import dragonshoard.arboretum.core.network.packets.PacketErrorUpdate;
import dragonshoard.arboretum.core.network.packets.PacketGuiEnergy;
import dragonshoard.arboretum.core.network.packets.PacketGuiUpdate;
import dragonshoard.arboretum.core.tiles.IPowerHandler;
import dragonshoard.arboretum.core.tiles.TilePowered;
import dragonshoard.arboretum.energy.EnergyManager;
import dragonshoard.arboretum.registration.MenuRegistry;
import dragonshoard.core.world.CoreBlockEntityUtil;

// TODO: Add needsGuiUpdate() so only one GUI update packet is sent.
public abstract class ContainerTile<T extends BlockEntity> extends ContainerForestry {

    protected final T tile;

    public T getTile() {
        return tile;
    }

    @Nullable
    private ImmutableSet<IErrorState> previousErrorStates;

    private int previousEnergyManagerData;
    private int previousWorkCounter;
    private int previousTicksPerWorkCycle;


    protected ContainerTile(@Nullable MenuType<?> menuType, int containerId, T tile) {
        super(menuType != null ? menuType : MenuRegistry.getFactoryMenuType(tile), containerId);
        this.tile = tile;
    }

    protected ContainerTile(
            @Nullable MenuType<?> menuType,
            int containerId,
            T tile,
            Inventory playerInventory,
            int xInv,
            int yInv) {
        this(menuType, containerId, tile);
        addPlayerInventory(playerInventory, xInv, yInv);
    }
    @Override
    protected final boolean canAccess(Player player) {
        return true;
    }

    @Override
    public final boolean stillValid(Player player) {
        return CoreBlockEntityUtil.isUsableByPlayer(player, tile);
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();

        if (tile instanceof IErrorLogicSource errorLogicSource) {
            ImmutableSet<IErrorState> errorStates =
                    errorLogicSource.getErrorLogic().getErrorStates();

            if (previousErrorStates == null
                    || !errorStates.equals(previousErrorStates)) {
                sendPacketToListeners(new PacketErrorUpdate(tile, errorLogicSource));
            }

            previousErrorStates = errorStates;
        }

        if (tile instanceof IPowerHandler powerHandler) {
            EnergyManager energyManager = powerHandler.getEnergyManager();
            int energyStored = energyManager.getEnergyStored();

            if (energyStored != previousEnergyManagerData) {
                sendPacketToListeners(
                        new PacketGuiEnergy(containerId, energyStored)
                );
                previousEnergyManagerData = energyStored;
            }
        }

        if (tile instanceof TilePowered tilePowered) {
            boolean guiNeedsUpdate = false;

            int workCounter = tilePowered.getWorkCounter();
            if (workCounter != previousWorkCounter) {
                guiNeedsUpdate = true;
                previousWorkCounter = workCounter;
            }

            int ticksPerWorkCycle = tilePowered.getTicksPerWorkCycle();
            if (ticksPerWorkCycle != previousTicksPerWorkCycle) {
                guiNeedsUpdate = true;
                previousTicksPerWorkCycle = ticksPerWorkCycle;
            }

            if (guiNeedsUpdate) {
                sendPacketToListeners(new PacketGuiUpdate(tilePowered));
            }
        }
    }
    
    protected final <G extends IStreamableGui & ILocatable> int updateGuiIfChanged(
            G guiData,
            int currentValue,
            int previousValue
    ) {
        if (currentValue != previousValue) {
            sendPacketToListeners(new PacketGuiUpdate(guiData));
            return currentValue;
        }

        return previousValue;
    }

    public void onGuiEnergy(int energyStored) {
        if (tile instanceof IPowerHandler powerHandler) {
            powerHandler.getEnergyManager().setEnergyStored(energyStored);
        }
    }
}
