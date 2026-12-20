package dragonshoard.arboretum.core.machines;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;

import dragonshoard.arboretum.core.machines.base.TileEntityMachineBase;
import dragonshoard.arboretum.core.machines.component.IInteraction;
import dragonshoard.arboretum.core.machines.inventory.ComponentInventorySlots;
import dragonshoard.arboretum.core.machines.inventory.IInventorySlots;
import dragonshoard.arboretum.core.machines.inventory.InventorySlot;
import dragonshoard.arboretum.core.modules.ForestryManagerBase;

public class TileEntityMachine extends TileEntityMachineBase
implements IInventorySlots {

    @Nullable
    private Machine machine;

    /**
     * Saved machine data is retained if the package is not available during
     * load(). The machine can then be created from its block state in onLoad().
     */
    @Nullable
    private CompoundTag pendingMachineData;

    public TileEntityMachine(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state
    ) {
        super(type, pos, state);
    }

    @Override
    public void onLoad() {
        super.onLoad();

        if (machine == null) {
            MachinePackage pack = getMachinePackageFromBlockState();

            if (pack != null) {
                setMachine(pack);
            }
        }

        // load() can run before the machine package manager is ready.
        // If that happened, restore the component data now that onLoad()
        // has created the machine from the block state.
        if (machine != null && pendingMachineData != null) {
            machine.readFromNBT(pendingMachineData);
            pendingMachineData = null;
        }
    }

    private void initializeMachineFromNBT(CompoundTag tag) {
        if (machine != null) {
            return;
        }

        String name = tag.getString("name");
        String group = tag.getString("group");

        MachinePackage pack =
                ForestryManagerBase.getManager(ManagerMachine.class)
                        .getPackage(group, name);

        if (pack != null) {
            setMachine(pack);
        }
    }

    /**
     * Called by the BlockEntityTicker supplied by BlockMachine.
     */
    public void tickMachine() {
        if (machine != null) {
            machine.onUpdate();
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);

        if (machine == null) {
            return;
        }

        String name = machine.getPackage().getUID();
        String group = machine.getPackage().getGroup().getUID();

        tag.putString("group", group);
        tag.putString("name", name);

        machine.writeToNBT(tag);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);

        initializeMachineFromNBT(tag);

        if (machine != null) {
            machine.readFromNBT(tag);
            pendingMachineData = null;
        } else {
            // Do not discard saved component data if package lookup is not
            // available yet. onLoad() will create the machine and restore it.
            pendingMachineData = tag.copy();
        }
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = super.getUpdateTag();

        if (machine != null) {
            CompoundTag syncTag = new CompoundTag();
            machine.syncToNBT(syncTag);
            tag.put("sync", syncTag);
        }

        return tag;
    }

    @Override
    public void handleUpdateTag(CompoundTag tag) {
        super.handleUpdateTag(tag);

        if (machine != null
                && tag.contains("sync", CompoundTag.TAG_COMPOUND)) {
            machine.syncFromNBT(tag.getCompound("sync"));
        }
    }

    @Nullable
    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(
            Connection connection,
            ClientboundBlockEntityDataPacket packet
    ) {
        super.onDataPacket(connection, packet);

        CompoundTag tag = packet.getTag();

        if (tag != null) {
            handleUpdateTag(tag);
        }
    }

    @Nullable
    public Machine getMachine() {
        return machine;
    }

    public void setMachine(@Nullable MachinePackage pack) {
        if (pack != null) {
            machine = new Machine(pack, this);
        }
    }

    @Nullable
    private MachinePackage getMachinePackageFromBlockState() {
        if (level == null) {
            return null;
        }

        BlockState state = getBlockState();

        if (state.getBlock() instanceof BlockMachine blockMachine) {
            int machineType = blockMachine.getMachineType(state);
            return blockMachine.getGroup().getPackage(machineType);
        }

        return null;
    }

    public void onBlockDestroy() {
        if (machine != null) {
            machine.onBlockDestroy();
        }
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();

        if (machine != null) {
            for (IInteraction.Invalidation component :
                    machine.getInterfaces(IInteraction.Invalidation.class)) {
                component.onInvalidation();
            }
        }
    }

    @Override
    public void onChunkUnloaded() {
        super.onChunkUnloaded();

        if (machine != null) {
            for (IInteraction.ChunkUnload component :
                    machine.getInterfaces(IInteraction.ChunkUnload.class)) {
                component.onChunkUnload();
            }
        }
    }

    @Nullable
    @Override
    public InventorySlot getSlot(int index) {
        if (machine == null
                || !machine.hasComponent(ComponentInventorySlots.class)) {
            return null;
        }

        ComponentInventorySlots inventorySlots =
                machine.getComponent(ComponentInventorySlots.class);

        return inventorySlots.getSlot(index);
    }
}