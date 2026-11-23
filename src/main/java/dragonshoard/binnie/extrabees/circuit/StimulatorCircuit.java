
package dragonshoard.binnie.extrabees.circuit;

import dragonshoard.forestry.api.apiculture.IBeeGenome;
import dragonshoard.forestry.api.apiculture.IBeeModifier;
import dragonshoard.forestry.api.circuits.ChipsetManager;
import dragonshoard.forestry.api.circuits.ICircuit;
import dragonshoard.forestry.api.circuits.ICircuitLayout;
import dragonshoard.forestry.core.items.EnumElectronTube;
import dragonshoard.forestry.core.items.ItemElectronTube;
import dragonshoard.forestry.core.utils.Log;
import dragonshoard.forestry.registration.ItemRegistration;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class StimulatorCircuit implements ICircuit, IBeeModifier {

    private final AlvearySimulatorCircuitType type;
    private final String uid;
    private final List<String> tooltip;

    public StimulatorCircuit(
            final AlvearySimulatorCircuitType type,
            final ICircuitLayout layout
    ) {
        this.uid = "dragonshoard.binnie.circuit.stimulator."
                + type.toString().toLowerCase();

        this.type = type;
        this.tooltip = new ArrayList<>();

        ItemElectronTube tubes =
                (ItemElectronTube) ItemRegistration.THERMIONIC_TUBES.get();

        EnumElectronTube tubeType =
                EnumElectronTube.VALUES[type.getRecipe()];

        var stack = tubes.get(tubeType, 1);

        ChipsetManager.circuitRegistry.registerCircuit(this);
        ChipsetManager.solderManager.addRecipe(layout, stack, this);
    }

    public int getPowerUsage() {
        return this.type.getPower();
    }

    public void addTooltip(final String tooltip) {
        this.tooltip.add(tooltip);
    }

    @Override
    public float getTerritoryModifier(
            @Nonnull final IBeeGenome genome,
            final float currentModifier
    ) {
        return this.type.getTerritoryModifier(genome, currentModifier);
    }

    @Override
    public float getMutationModifier(
            @Nonnull final IBeeGenome genome,
            @Nonnull final IBeeGenome mate,
            final float currentModifier
    ) {
        return this.type.getMutationModifier(genome, mate, currentModifier);
    }

    @Override
    public float getLifespanModifier(
            @Nonnull final IBeeGenome genome,
            @Nullable final IBeeGenome mate,
            final float currentModifier
    ) {
        return this.type.getLifespanModifier(genome, mate, currentModifier);
    }

    @Override
    public float getProductionModifier(
            @Nonnull final IBeeGenome genome,
            final float currentModifier
    ) {
        return this.type.getProductionModifier(genome, currentModifier);
    }

    @Override
    public float getFloweringModifier(
            @Nonnull final IBeeGenome genome,
            final float currentModifier
    ) {
        return this.type.getFloweringModifier(genome, currentModifier);
    }

    @Override
    public boolean isSealed() {
        return this.type.isSealed();
    }

    @Override
    public boolean isSelfLighted() {
        return this.type.isSelfLighted();
    }

    @Override
    public boolean isSunlightSimulated() {
        return this.type.isSunlightSimulated();
    }

    @Override
    public boolean isHellish() {
        return this.type.isHellish();
    }

    @Override
    public float getGeneticDecay(
            @Nonnull final IBeeGenome genome,
            final float currentModifier
    ) {
        return this.type.getGeneticDecay(genome, currentModifier);
    }

    @Override
    @Nonnull
    public String getUID() {
        return this.uid;
    }

    @Override
    @Nonnull
    public String getUnlocalizedName() {
        return this.uid;
    }

    @Override
    public boolean isCircuitable(@Nonnull final Object tile) {
        Log.info("isCircuitable: {}", tile);
        return false;
    }

    @Override
    public void onInsertion(
            final int slot,
            @Nonnull final Object tile
    ) {
    }

    @Override
    public void onLoad(
            final int slot,
            @Nonnull final Object tile
    ) {
    }

    @Override
    public void onRemoval(
            final int slot,
            @Nonnull final Object tile
    ) {
    }

    @Override
    public void onTick(
            final int slot,
            @Nonnull final Object tile
    ) {
    }

    @Override
    public void addTooltip(@Nonnull final List<String> list) {
        list.addAll(this.tooltip);
    }
}
