
package dragonshoard.binnie.extrabees.machines.stimulator;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import javax.annotation.Nullable;

import dragonshoard.binnie.extrabees.circuit.StimulatorCircuit;
import dragonshoard.binnie.extrabees.utils.ComponentBeeModifier;

import dragonshoard.forestry.api.apiculture.IBeeGenome;
import dragonshoard.forestry.api.apiculture.IBeeListener;
import dragonshoard.forestry.api.apiculture.IBeeModifier;
import dragonshoard.forestry.api.circuits.ChipsetManager;
import dragonshoard.forestry.api.circuits.ICircuit;
import dragonshoard.forestry.api.circuits.ICircuitBoard;
import dragonshoard.forestry.core.machines.Machine;
import dragonshoard.forestry.core.machines.network.INetwork;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;

public class ComponentStimulatorModifier extends ComponentBeeModifier
        implements INetwork.TilePacketSync, IBeeModifier, IBeeListener {

    private float powerUsage;
    private boolean powered;
    private StimulatorCircuit[] modifiers;

    public ComponentStimulatorModifier(final Machine machine) {
        super(machine);

        this.powerUsage = 0.0F;
        this.powered = false;
        this.modifiers = new StimulatorCircuit[0];
    }

    @Override
    public void onUpdate() {
        super.onUpdate();

        StimulatorCircuit[] oldModifiers = this.modifiers;
        this.modifiers = this.getCircuits();

        this.powerUsage = 0.0F;

        for (final StimulatorCircuit beeMod : this.modifiers) {
            this.powerUsage += beeMod.getPowerUsage();
        }

        boolean oldPowered = this.powered;
        this.powered = this.getUtil().hasEnergyMJ(this.powerUsage);

        if (this.powered != oldPowered
                || oldModifiers.length != this.modifiers.length
                || !Arrays.equals(oldModifiers, this.modifiers)) {
            this.getUtil().refreshBlock();
        }
    }

    @Nullable
    private ICircuitBoard getCircuit() {
        if (!this.getUtil().isSlotEmpty(AlvearyStimulator.SLOT_CIRCUIT)) {
            return ChipsetManager.circuitRegistry.getCircuitBoard(
                    this.getUtil().getStack(AlvearyStimulator.SLOT_CIRCUIT)
            );
        }

        return null;
    }

    private StimulatorCircuit[] getCircuits() {
        final ICircuitBoard board = this.getCircuit();

        if (board == null) {
            return new StimulatorCircuit[0];
        }

        final ICircuit[] circuits = board.getCircuits();
        final List<StimulatorCircuit> circuitModifiers = new ArrayList<>();

        for (final ICircuit circuit : circuits) {
            if (circuit instanceof StimulatorCircuit stimulatorCircuit) {
                circuitModifiers.add(stimulatorCircuit);
            }
        }

        return circuitModifiers.toArray(new StimulatorCircuit[0]);
    }

    @Override
    public float getTerritoryModifier(
            final IBeeGenome genome,
            final float currentModifier
    ) {
        float mod = 1.0F;

        if (!this.powered) {
            return mod;
        }

        for (final IBeeModifier beeMod : this.modifiers) {
            mod *= beeMod.getTerritoryModifier(genome, mod);
        }

        return mod;
    }

    @Override
    public float getMutationModifier(
            final IBeeGenome genome,
            final IBeeGenome mate,
            final float currentModifier
    ) {
        float mod = 1.0F;

        if (!this.powered) {
            return mod;
        }

        for (final IBeeModifier beeMod : this.modifiers) {
            mod *= beeMod.getMutationModifier(genome, mate, mod);
        }

        return mod;
    }

    @Override
    public float getLifespanModifier(
            final IBeeGenome genome,
            @Nullable final IBeeGenome mate,
            final float currentModifier
    ) {
        float mod = 1.0F;

        if (!this.powered) {
            return mod;
        }

        for (final IBeeModifier beeMod : this.modifiers) {
            mod *= beeMod.getLifespanModifier(genome, mate, mod);
        }

        return mod;
    }

    @Override
    public float getProductionModifier(
            final IBeeGenome genome,
            final float currentModifier
    ) {
        float mod = 1.0F;

        if (!this.powered) {
            return mod;
        }

        for (final IBeeModifier beeMod : this.modifiers) {
            mod *= beeMod.getProductionModifier(genome, mod);
        }

        return mod;
    }

    @Override
    public float getFloweringModifier(
            final IBeeGenome genome,
            final float currentModifier
    ) {
        float mod = 1.0F;

        if (!this.powered) {
            return mod;
        }

        for (final IBeeModifier beeMod : this.modifiers) {
            mod *= beeMod.getFloweringModifier(genome, mod);
        }

        return mod;
    }

    @Override
    public float getGeneticDecay(
            final IBeeGenome genome,
            final float currentModifier
    ) {
        float mod = 1.0F;

        if (!this.powered) {
            return mod;
        }

        for (final IBeeModifier beeMod : this.modifiers) {
            mod *= beeMod.getGeneticDecay(genome, mod);
        }

        return mod;
    }

    @Override
    public boolean isSealed() {
        if (!this.powered) {
            return false;
        }

        for (final IBeeModifier beeMod : this.modifiers) {
            if (beeMod.isSealed()) {
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean isSelfLighted() {
        if (!this.powered) {
            return false;
        }

        for (final IBeeModifier beeMod : this.modifiers) {
            if (beeMod.isSelfLighted()) {
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean isSunlightSimulated() {
        if (!this.powered) {
            return false;
        }

        for (final IBeeModifier beeMod : this.modifiers) {
            if (beeMod.isSunlightSimulated()) {
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean isHellish() {
        if (!this.powered) {
            return false;
        }

        for (final IBeeModifier beeMod : this.modifiers) {
            if (beeMod.isHellish()) {
                return true;
            }
        }

        return false;
    }

    @Override
    public void wearOutEquipment(final int amount) {
        this.getUtil().useEnergyMJ(this.powerUsage);
    }

    @Override
    public void syncToNBT(final CompoundTag nbt) {
        ListTag circuitsTag = new ListTag();

        for (StimulatorCircuit modifier : this.modifiers) {
            circuitsTag.add(StringTag.valueOf(modifier.getUID()));
        }

        nbt.put("modifiers", circuitsTag);
        nbt.putBoolean("powered", this.powered);
    }

    @Override
    public void syncFromNBT(final CompoundTag nbt) {
        ListTag circuitsTag = nbt.getList("modifiers", 8);
        List<StimulatorCircuit> circuits = new ArrayList<>();

        for (int i = 0; i < circuitsTag.size(); i++) {
            ICircuit circuit = ChipsetManager.circuitRegistry.getCircuit(
                    circuitsTag.getString(i)
            );

            if (circuit instanceof StimulatorCircuit stimulatorCircuit) {
                circuits.add(stimulatorCircuit);
            }
        }

        this.modifiers = circuits.toArray(new StimulatorCircuit[0]);
        this.powered = nbt.getBoolean("powered");
    }
}
