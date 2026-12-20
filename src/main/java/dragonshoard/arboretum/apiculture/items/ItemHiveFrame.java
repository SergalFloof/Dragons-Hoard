
package dragonshoard.arboretum.apiculture.items;

import java.util.List;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.apiculture.DefaultBeeModifier;
import dragonshoard.arboretum.api.apiculture.IBee;
import dragonshoard.arboretum.api.apiculture.IBeeGenome;
import dragonshoard.arboretum.api.apiculture.IBeeHousing;
import dragonshoard.arboretum.api.apiculture.IBeeModifier;
import dragonshoard.arboretum.api.apiculture.IHiveFrame;
import dragonshoard.arboretum.core.items.ItemForestry;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class ItemHiveFrame extends ItemForestry implements IHiveFrame {

    private final IBeeModifier beeModifier;
    private final BeeFrameType beeFrameType;

    /**
     * Constructor for Forestry's standard frames.
     */
    public ItemHiveFrame(int maxDamage, float geneticDecay) {
        super(new Properties()
                .stacksTo(1)
                .durability(maxDamage));

        this.beeModifier = new HiveFrameBeeModifier(geneticDecay);
        this.beeFrameType = null;
    }

    /**
     * Constructor for ExtraBees frame types.
     */
    public ItemHiveFrame(BeeFrameType frameType) {
        super(new Properties()
                .stacksTo(1)
                .durability(frameType.getMaxDamage()));

        this.beeModifier = frameType;
        this.beeFrameType = frameType;
    }

    @Override
    public ItemStack frameUsed(
            IBeeHousing housing,
            ItemStack frame,
            IBee queen,
            int wear
    ) {
        int damage = frame.getDamageValue() + wear;

        if (damage >= frame.getMaxDamage()) {
            return ItemStack.EMPTY;
        }

        frame.setDamageValue(damage);
        return frame;
    }

    @Override
    public IBeeModifier getBeeModifier(ItemStack frame) {
        return beeModifier;
    }

    @Override
    public IBeeModifier getBeeModifier() {
        return beeModifier;
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            @Nullable Level level,
            List<Component> tooltip,
            TooltipFlag flag
    ) {
        super.appendHoverText(stack, level, tooltip, flag);

        if (beeFrameType != null) {
            beeFrameType.addInformation(stack, tooltip);
        } else if (beeModifier instanceof HiveFrameBeeModifier standardModifier) {
            standardModifier.addInformation(tooltip);
        }

        if (!stack.isDamaged()) {
            tooltip.add(Component.translatable(
                    "item.dragonshoard.arboretum.durability",
                    stack.getMaxDamage()
            ));
        }
    }

    private static class HiveFrameBeeModifier extends DefaultBeeModifier {

        private static final float PRODUCTION = 2.0F;

        private final float geneticDecay;

        public HiveFrameBeeModifier(float geneticDecay) {
            this.geneticDecay = geneticDecay;
        }

        @Override
        public float getProductionModifier(
                IBeeGenome genome,
                float currentModifier
        ) {
            return currentModifier < 10.0F ? PRODUCTION : 1.0F;
        }

        @Override
        public float getGeneticDecay(
                IBeeGenome genome,
                float currentModifier
        ) {
            return geneticDecay;
        }

        public void addInformation(List<Component> tooltip) {
            tooltip.add(Component.translatable(
                    "item.dragonshoard.arboretum.bee.modifier.production",
                    PRODUCTION
            ));

            tooltip.add(Component.translatable(
                    "item.dragonshoard.arboretum.bee.modifier.genetic.decay",
                    geneticDecay
            ));
        }
    }
}
