package dragonshoard.arboretum.core.circuits;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import dragonshoard.arboretum.api.apiculture.IBeeGenome;
import dragonshoard.arboretum.api.apiculture.IBeeModifier;

public enum AlvearySimulatorCircuitType implements IBeeModifier {

    LOW_VOLTAGE(3, 10),
    HIGH_VOLTAGE(5, 20),
    PLANT(10, 10),
    DEATH(6, 10),
    LIFE(11, 10),
    NETHER(7, 15),
    MUTATION(4, 15),
    INHIBITOR(1, 10),
    TERRITORY(2, 10);

    private final int recipe;
    private final int power;
    private final BeeModifierLogic logic;

    static {
        LOW_VOLTAGE.logic.setModifier(EnumBeeModifier.PRODUCTION, 1.5f, 5.0f);
        HIGH_VOLTAGE.logic.setModifier(EnumBeeModifier.PRODUCTION, 2.5f, 10.0f);
        PLANT.logic.setModifier(EnumBeeModifier.FLOWERING, 1.5f, 5.0f);
        DEATH.logic.setModifier(EnumBeeModifier.LIFESPAN, 0.8f, 0.2f);
        LIFE.logic.setModifier(EnumBeeModifier.LIFESPAN, 1.5f, 5.0f);
        NETHER.logic.setModifier(EnumBeeBooleanModifier.HELLISH);
        MUTATION.logic.setModifier(EnumBeeModifier.MUTATION, 1.5f, 5.0f);
        INHIBITOR.logic.setModifier(EnumBeeModifier.TERRITORY, 0.4f, 0.1f);
        INHIBITOR.logic.setModifier(EnumBeeModifier.PRODUCTION, 0.9f, 0.5f);
        TERRITORY.logic.setModifier(EnumBeeModifier.TERRITORY, 1.5f, 5.0f);

        for (AlvearySimulatorCircuitType type : values()) {
            type.logic.setModifier(EnumBeeModifier.GENETIC_DECAY, 1.5f, 10.0f);
        }
    }

    AlvearySimulatorCircuitType(int recipe, int power) {
        this.logic = new BeeModifierLogic();
        this.recipe = recipe;
        this.power = power;
    }

    public int getRecipe() {
        return recipe;
    }

    public int getPower() {
        return power;
    }

    @Override
    public float getTerritoryModifier(@Nonnull IBeeGenome genome, float currentModifier) {
        return logic.getModifier(EnumBeeModifier.TERRITORY, currentModifier);
    }

    @Override
    public float getMutationModifier(
            @Nonnull IBeeGenome genome,
            @Nonnull IBeeGenome mate,
            float currentModifier
    ) {
        return logic.getModifier(EnumBeeModifier.MUTATION, currentModifier);
    }

    @Override
    public float getLifespanModifier(
            @Nonnull IBeeGenome genome,
            @Nullable IBeeGenome mate,
            float currentModifier
    ) {
        return logic.getModifier(EnumBeeModifier.LIFESPAN, currentModifier);
    }

    @Override
    public float getProductionModifier(@Nonnull IBeeGenome genome, float currentModifier) {
        return logic.getModifier(EnumBeeModifier.PRODUCTION, currentModifier);
    }

    @Override
    public float getFloweringModifier(@Nonnull IBeeGenome genome, float currentModifier) {
        return logic.getModifier(EnumBeeModifier.FLOWERING, currentModifier);
    }

    @Override
    public float getGeneticDecay(@Nonnull IBeeGenome genome, float currentModifier) {
        return logic.getModifier(EnumBeeModifier.GENETIC_DECAY, currentModifier);
    }

    @Override
    public boolean isSealed() {
        return logic.getModifier(EnumBeeBooleanModifier.SEALED);
    }

    @Override
    public boolean isSelfLighted() {
        return logic.getModifier(EnumBeeBooleanModifier.SELF_LIGHTED);
    }

    @Override
    public boolean isSunlightSimulated() {
        return logic.getModifier(EnumBeeBooleanModifier.SUNLIGHT_STIMULATED);
    }

    @Override
    public boolean isHellish() {
        return logic.getModifier(EnumBeeBooleanModifier.HELLISH);
    }
}