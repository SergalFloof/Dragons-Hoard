
package dragonshoard.forestry.apiculture.items;

import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import dragonshoard.binnie.extrabees.utils.BeeModifierLogic;
import dragonshoard.binnie.extrabees.utils.EnumBeeModifier;
import dragonshoard.forestry.api.apiculture.IBeeGenome;
import dragonshoard.forestry.api.apiculture.IBeeModifier;

public enum BeeFrameType implements IBeeModifier {

    COCOA(240) {
        @Override
        protected void configure() {
            logic.setModifier(EnumBeeModifier.LIFESPAN, 0.75F, 0.25F);
            logic.setModifier(EnumBeeModifier.PRODUCTION, 1.5F, 5.0F);
        }
    },

    CAGE(240) {
        @Override
        protected void configure() {
            logic.setModifier(EnumBeeModifier.TERRITORY, 0.5F, 0.1F);
            logic.setModifier(EnumBeeModifier.LIFESPAN, 0.75F, 0.5F);
            logic.setModifier(EnumBeeModifier.PRODUCTION, 0.75F, 0.5F);
        }
    },

    SOUL(80) {
        @Override
        protected void configure() {
            logic.setModifier(EnumBeeModifier.MUTATION, 1.5F, 5.0F);
            logic.setModifier(EnumBeeModifier.LIFESPAN, 0.75F, 0.5F);
            logic.setModifier(EnumBeeModifier.PRODUCTION, 0.25F, 0.1F);
        }
    },

    CLAY(240) {
        @Override
        protected void configure() {
            logic.setModifier(EnumBeeModifier.LIFESPAN, 1.5F, 5.0F);
            logic.setModifier(EnumBeeModifier.MUTATION, 0.5F, 0.2F);
            logic.setModifier(EnumBeeModifier.PRODUCTION, 0.75F, 0.2F);
        }
    };

    private final int maxDamage;
    protected final BeeModifierLogic logic;

    BeeFrameType(int maxDamage) {
        this.maxDamage = maxDamage;
        this.logic = new BeeModifierLogic();
        configure();
    }

    protected abstract void configure();

    public int getMaxDamage() {
        return maxDamage;
    }

    public void addInformation(
            ItemStack stack,
            List<Component> tooltip
    ) {
        logic.addInformation(stack, tooltip);
    }

    @Override
    public float getTerritoryModifier(
            IBeeGenome genome,
            float currentModifier
    ) {
        return logic.getModifier(
                EnumBeeModifier.TERRITORY,
                currentModifier
        );
    }

    @Override
    public float getMutationModifier(
            IBeeGenome genome,
            IBeeGenome mate,
            float currentModifier
    ) {
        return logic.getModifier(
                EnumBeeModifier.MUTATION,
                currentModifier
        );
    }

    @Override
    public float getLifespanModifier(
            IBeeGenome genome,
            @Nullable IBeeGenome mate,
            float currentModifier
    ) {
        return logic.getModifier(
                EnumBeeModifier.LIFESPAN,
                currentModifier
        );
    }

    @Override
    public float getProductionModifier(
            IBeeGenome genome,
            float currentModifier
    ) {
        return logic.getModifier(
                EnumBeeModifier.PRODUCTION,
                currentModifier
        );
    }

    @Override
    public float getFloweringModifier(
            IBeeGenome genome,
            float currentModifier
    ) {
        return logic.getModifier(
                EnumBeeModifier.FLOWERING,
                currentModifier
        );
    }

    @Override
    public float getGeneticDecay(
            IBeeGenome genome,
            float currentModifier
    ) {
        return logic.getModifier(
                EnumBeeModifier.GENETIC_DECAY,
                currentModifier
        );
    }

    @Override
    public boolean isSealed() {
        return logic.getModifier(
                dragonshoard.binnie.extrabees.utils.EnumBeeBooleanModifier.SEALED
        );
    }

    @Override
    public boolean isSelfLighted() {
        return logic.getModifier(
                dragonshoard.binnie.extrabees.utils.EnumBeeBooleanModifier.SELF_LIGHTED
        );
    }

    @Override
    public boolean isSunlightSimulated() {
        return logic.getModifier(
                dragonshoard.binnie.extrabees.utils.EnumBeeBooleanModifier.SUNLIGHT_STIMULATED
        );
    }

    @Override
    public boolean isHellish() {
        return logic.getModifier(
                dragonshoard.binnie.extrabees.utils.EnumBeeBooleanModifier.HELLISH
        );
    }
}
