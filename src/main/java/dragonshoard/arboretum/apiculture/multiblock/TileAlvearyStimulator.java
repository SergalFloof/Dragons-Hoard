package dragonshoard.arboretum.apiculture.multiblock;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;
import dragonshoard.arboretum.api.apiculture.DefaultBeeListener;
import dragonshoard.arboretum.api.apiculture.DefaultBeeModifier;
import dragonshoard.arboretum.api.apiculture.IBeeGenome;
import dragonshoard.arboretum.api.apiculture.IBeeListener;
import dragonshoard.arboretum.api.apiculture.IBeeModifier;
import dragonshoard.arboretum.api.circuits.ChipsetManager;
import dragonshoard.arboretum.api.circuits.ICircuit;
import dragonshoard.arboretum.api.circuits.ICircuitBoard;
import dragonshoard.arboretum.api.multiblock.IAlvearyComponent;
import dragonshoard.arboretum.api.multiblock.IMultiblockComponent;
import dragonshoard.arboretum.apiculture.blocks.BlockAlvearyType;
import dragonshoard.arboretum.apiculture.gui.ContainerAlvearyStimulator;
import dragonshoard.arboretum.apiculture.gui.GuiAlvearyStimulator;
import dragonshoard.arboretum.apiculture.inventory.InventoryAlvearyStimulator;
import dragonshoard.arboretum.core.circuits.StimulatorCircuit;
import dragonshoard.arboretum.core.inventory.IInventoryAdapter;
import dragonshoard.arboretum.energy.EnergyManager;
import dragonshoard.arboretum.registration.MenuRegistry;
import dragonshoard.core.energy.EnergyTransferMode;

public class TileAlvearyStimulator extends TileAlveary
implements IAlvearyComponent.Active,
IAlvearyComponent.BeeModifier,
IAlvearyComponent.BeeListener,
IMultiblockComponent.HasInventory {

    private static final String TAG_POWERED = "StimulatorPowered";
    private static final String TAG_CIRCUITS = "StimulatorCircuits";

    private final IBeeListener beeListener =
            new StimulatorBeeListener();

    private final InventoryAlvearyStimulator inventory;
    private final EnergyManager energyManager;
    private LazyOptional<IEnergyStorage> energyCapability;

    private StimulatorCircuit[] circuits = new StimulatorCircuit[0];
    private float powerUsage;
    private boolean powered;

    private final IBeeModifier beeModifier = new StimulatorBeeModifier();

    public TileAlvearyStimulator(
            BlockEntityType<?> tileEntityType,
            BlockPos pos,
            BlockState state) {

        super(tileEntityType, pos, state, BlockAlvearyType.STIMULATOR);

        inventory = new InventoryAlvearyStimulator(this);

        energyManager = new EnergyManager(1000, 2000);
        energyManager.setExternalMode(EnergyTransferMode.RECEIVE);
        energyManager.setChangeHandler(energy -> setChanged());

        energyCapability = LazyOptional.of(
                () -> energyManager.getCapability(ForgeCapabilities.ENERGY)
        );
    }

    /* Inventory */

    @Override
    public IInventoryAdapter getInternalInventory() {
        return inventory;
    }

    /* Alveary components */

    @Override
    public IBeeModifier getBeeModifier() {
        return beeModifier;
    }

    @Override
    public IBeeListener getBeeListener() {
        return beeListener;
    }

    /* Updating */

    @Override
    public void updateServer(int tickCount) {
        if (tickCount % 20 != 0) {
            return;
        }

        StimulatorCircuit[] oldCircuits = circuits;
        boolean oldPowered = powered;

        circuits = getCircuits();

        powerUsage = 0.0F;

        for (StimulatorCircuit circuit : circuits) {
            powerUsage += circuit.getPowerUsage();
        }

        powered = powerUsage <= 0.0F
                || energyManager.getEnergyStored() >= Math.ceil(powerUsage);

        if (oldPowered != powered
                || !Arrays.equals(oldCircuits, circuits)) {
            setChanged();
        }
    }

    @Override
    public void updateClient(int tickCount) {
        // No client-side ticking required.
    }

    @Nullable
    private ICircuitBoard getCircuitBoard() {
        if (inventory.getStackInSlot(
                InventoryAlvearyStimulator.SLOT_CIRCUIT).isEmpty()) {
            return null;
        }

        return ChipsetManager.circuitRegistry.getCircuitBoard(
                inventory.getStackInSlot(
                        InventoryAlvearyStimulator.SLOT_CIRCUIT)
        );
    }

    private StimulatorCircuit[] getCircuits() {
        ICircuitBoard board = getCircuitBoard();

        if (board == null) {
            return new StimulatorCircuit[0];
        }

        ICircuit[] boardCircuits = board.getCircuits();
        List<StimulatorCircuit> result = new ArrayList<>();

        for (ICircuit circuit : boardCircuits) {
            if (circuit instanceof StimulatorCircuit stimulatorCircuit) {
                result.add(stimulatorCircuit);
            }
        }

        return result.toArray(new StimulatorCircuit[0]);
    }

    /* Saving and loading */

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);

        energyManager.readFromNBT(tag);
        powered = tag.getBoolean(TAG_POWERED);

        ListTag circuitTags = tag.getList(TAG_CIRCUITS, 8);
        List<StimulatorCircuit> loadedCircuits = new ArrayList<>();

        for (int i = 0; i < circuitTags.size(); i++) {
            ICircuit circuit = ChipsetManager.circuitRegistry.getCircuit(
                    circuitTags.getString(i)
            );

            if (circuit instanceof StimulatorCircuit stimulatorCircuit) {
                loadedCircuits.add(stimulatorCircuit);
            }
        }

        circuits = loadedCircuits.toArray(new StimulatorCircuit[0]);
    }

    @Override
    public void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);

        energyManager.writeToNBT(tag);
        tag.putBoolean(TAG_POWERED, powered);

        ListTag circuitTags = new ListTag();

        for (StimulatorCircuit circuit : circuits) {
            circuitTags.add(StringTag.valueOf(circuit.getUID()));
        }

        tag.put(TAG_CIRCUITS, circuitTags);
    }

    /* Energy capability */

    @Nullable
    @Override
    public <T> LazyOptional<T> getCapability(
            Capability<T> capability,
            @Nullable Direction facing) {

        if (capability == ForgeCapabilities.ENERGY) {
            return energyCapability.cast();
        }

        return super.getCapability(capability, facing);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        energyCapability.invalidate();
    }

    @Override
    public void reviveCaps() {
        super.reviveCaps();

        energyCapability = LazyOptional.of(
                () -> energyManager.getCapability(ForgeCapabilities.ENERGY)
        );
    }

    public EnergyManager getEnergyManager() {
        return energyManager;
    }

    /* Bee modifier */

    private class StimulatorBeeModifier extends DefaultBeeModifier {

        private float applyModifier(
                ModifierFunction modifier,
                float currentModifier) {

            if (!powered) {
                return 1.0F;
            }

            float result = 1.0F;

            for (StimulatorCircuit circuit : circuits) {
                result *= modifier.apply(circuit, result);
            }

            return result;
        }

        @Override
        public float getTerritoryModifier(
                IBeeGenome genome, float currentModifier) {
            return applyModifier(
                    (circuit, current) ->
                            circuit.getTerritoryModifier(genome, current),
                    currentModifier);
        }

        @Override
        public float getMutationModifier(
                IBeeGenome genome, IBeeGenome mate, float currentModifier) {
            return applyModifier(
                    (circuit, current) ->
                            circuit.getMutationModifier(genome, mate, current),
                    currentModifier);
        }

        @Override
        public float getLifespanModifier(
                IBeeGenome genome,
                @Nullable IBeeGenome mate,
                float currentModifier) {
            return applyModifier(
                    (circuit, current) ->
                            circuit.getLifespanModifier(genome, mate, current),
                    currentModifier);
        }

        @Override
        public float getProductionModifier(
                IBeeGenome genome, float currentModifier) {
            return applyModifier(
                    (circuit, current) ->
                            circuit.getProductionModifier(genome, current),
                    currentModifier);
        }

        @Override
        public float getFloweringModifier(
                IBeeGenome genome, float currentModifier) {
            return applyModifier(
                    (circuit, current) ->
                            circuit.getFloweringModifier(genome, current),
                    currentModifier);
        }

        @Override
        public float getGeneticDecay(
                IBeeGenome genome, float currentModifier) {
            return applyModifier(
                    (circuit, current) ->
                            circuit.getGeneticDecay(genome, current),
                    currentModifier);
        }

        @Override
        public boolean isSealed() {
            return powered && circuitsHaveModifier(
                    StimulatorCircuit::isSealed);
        }

        @Override
        public boolean isSelfLighted() {
            return powered && circuitsHaveModifier(
                    StimulatorCircuit::isSelfLighted);
        }

        @Override
        public boolean isSunlightSimulated() {
            return powered && circuitsHaveModifier(
                    StimulatorCircuit::isSunlightSimulated);
        }

        @Override
        public boolean isHellish() {
            return powered && circuitsHaveModifier(
                    StimulatorCircuit::isHellish);
        }

        private boolean circuitsHaveModifier(
                Predicate<StimulatorCircuit> predicate) {
            for (StimulatorCircuit circuit : circuits) {
                if (predicate.test(circuit)) {
                    return true;
                }
            }

            return false;
        }
    }
    
    private class StimulatorBeeListener extends DefaultBeeListener {

        @Override
        public void wearOutEquipment(int amount) {
            if (!powered || powerUsage <= 0.0F) {
                return;
            }

            energyManager.drainEnergy((int) Math.ceil(powerUsage));
            setChanged();
        }
    }

    @FunctionalInterface
    private interface ModifierFunction {
        float apply(StimulatorCircuit circuit, float currentModifier);
    }
    
    @Override
    @OnlyIn(Dist.CLIENT)
    public AbstractContainerScreen<?> getGui(Player player, int data) {
        ContainerAlvearyStimulator container =
                new ContainerAlvearyStimulator(
                        MenuRegistry.ALVEARY_STIMULATOR.get(),
                        player.containerMenu.containerId,
                        player.getInventory(),
                        this
                );

        return new GuiAlvearyStimulator(
                player.getInventory(),
                this,
                container
        );
    }

    @Override
    public AbstractContainerMenu getContainer(Player player,int data) {
        return getContainer(
                player,
                player.containerMenu.containerId,
                data
        );
    }

    @Override
    public AbstractContainerMenu getContainer(Player player, int containerId, int data) {
        return new ContainerAlvearyStimulator(
                MenuRegistry.ALVEARY_STIMULATOR.get(),
                containerId,
                player.getInventory(),
                this
        );
    }
}