package dragonshoard.arboretum.core.circuits;

import java.util.Locale;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import dragonshoard.arboretum.api.apiculture.IBeeGenome;
import dragonshoard.arboretum.api.apiculture.IBeeModifier;
import dragonshoard.arboretum.api.circuits.ChipsetManager;
import dragonshoard.arboretum.api.circuits.ICircuitLayout;
import dragonshoard.arboretum.core.items.EnumElectronTube;
import dragonshoard.arboretum.core.items.ItemElectronTube;
import dragonshoard.arboretum.registration.ItemRegistration;

public class StimulatorCircuit extends Circuit implements IBeeModifier {

    private final AlvearySimulatorCircuitType type;

    public StimulatorCircuit(
            AlvearySimulatorCircuitType type,
            ICircuitLayout layout
    ) {
        super(
                "alveary_stimulator." + type.name().toLowerCase(Locale.ENGLISH),
                "dragonshoard.arboretum.alveary.stimulator."
                        + type.name().toLowerCase(Locale.ENGLISH),
                "for.circuit.alveary.stimulator."
                        + type.name().toLowerCase(Locale.ENGLISH)
        );

        this.type = type;

        ItemElectronTube tubes =
                (ItemElectronTube) ItemRegistration.THERMIONIC_TUBES.get();

        EnumElectronTube tubeType =
                EnumElectronTube.VALUES[type.getRecipe()];

        ChipsetManager.solderManager.addRecipe(
                layout,
                tubes.get(tubeType, 1),
                this
        );
    }

    public int getPowerUsage() {
        return type.getPower();
    }

    @Override
    public float getTerritoryModifier(
            @Nonnull IBeeGenome genome,
            float currentModifier
    ) {
        return type.getTerritoryModifier(genome, currentModifier);
    }

    @Override
    public float getMutationModifier(
            @Nonnull IBeeGenome genome,
            @Nonnull IBeeGenome mate,
            float currentModifier
    ) {
        return type.getMutationModifier(genome, mate, currentModifier);
    }

    @Override
    public float getLifespanModifier(
            @Nonnull IBeeGenome genome,
            @Nullable IBeeGenome mate,
            float currentModifier
    ) {
        return type.getLifespanModifier(genome, mate, currentModifier);
    }

    @Override
    public float getProductionModifier(
            @Nonnull IBeeGenome genome,
            float currentModifier
    ) {
        return type.getProductionModifier(genome, currentModifier);
    }

    @Override
    public float getFloweringModifier(
            @Nonnull IBeeGenome genome,
            float currentModifier
    ) {
        return type.getFloweringModifier(genome, currentModifier);
    }

    @Override
    public float getGeneticDecay(
            @Nonnull IBeeGenome genome,
            float currentModifier
    ) {
        return type.getGeneticDecay(genome, currentModifier);
    }

    @Override
    public boolean isSealed() {
        return type.isSealed();
    }

    @Override
    public boolean isSelfLighted() {
        return type.isSelfLighted();
    }

    @Override
    public boolean isSunlightSimulated() {
        return type.isSunlightSimulated();
    }

    @Override
    public boolean isHellish() {
        return type.isHellish();
    }
}