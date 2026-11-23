
package dragonshoard.binnie.extrabees.items;

import java.util.List;

import javax.annotation.Nullable;

import dragonshoard.binnie.extrabees.items.types.EnumHiveFrame;
import dragonshoard.forestry.api.apiculture.IBee;
import dragonshoard.forestry.api.apiculture.IBeeGenome;
import dragonshoard.forestry.api.apiculture.IBeeHousing;
import dragonshoard.forestry.api.apiculture.IBeeModifier;
import dragonshoard.forestry.api.apiculture.IHiveFrame;
import dragonshoard.forestry.api.core.IItemModelRegister;
import dragonshoard.forestry.api.core.IModelManager;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.utils.Translator;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ItemHiveFrame extends Item
        implements IHiveFrame, IBeeModifier, IItemModelRegister {

    private final EnumHiveFrame frame;

    public ItemHiveFrame(final EnumHiveFrame frame) {
        super(new Item.Properties()
                .durability(frame.getMaxDamage())
                .stacksTo(1));

        this.frame = frame;
    }

    @Override
    public Component getName(final ItemStack itemStack) {
        return Component.literal(this.frame.getName());
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void registerModel(final Item item, final IModelManager manager) {
        ResourceLocation registryName = BuiltInRegistries.ITEM.getKey(item);

        manager.registerItemModel(
                item,
                0,
                Constants.EXTRA_BEES_MOD_ID,
                "frames/" + registryName.getPath()
        );
    }

    @Override
    public float getTerritoryModifier(
            final IBeeGenome genome,
            final float currentModifier) {
        return this.frame.getTerritoryModifier(genome, currentModifier);
    }

    @Override
    public float getMutationModifier(
            final IBeeGenome genome,
            final IBeeGenome mate,
            final float currentModifier) {
        return this.frame.getMutationModifier(genome, mate, currentModifier);
    }

    @Override
    public float getLifespanModifier(
            final IBeeGenome genome,
            @Nullable final IBeeGenome mate,
            final float currentModifier) {
        return this.frame.getLifespanModifier(genome, mate, currentModifier);
    }

    @Override
    public float getProductionModifier(
            final IBeeGenome genome,
            final float currentModifier) {
        return this.frame.getProductionModifier(genome, currentModifier);
    }

    @Override
    public ItemStack frameUsed(
            final IBeeHousing housing,
            final ItemStack frame,
            final IBee queen,
            final int wear) {

        frame.setDamageValue(frame.getDamageValue() + wear);

        if (frame.getDamageValue() >= frame.getMaxDamage()) {
            return ItemStack.EMPTY;
        }

        return frame;
    }

    @Override
    public float getFloweringModifier(
            final IBeeGenome genome,
            final float currentModifier) {
        return 1.0f;
    }

    @Override
    public boolean isSealed() {
        return false;
    }

    @Override
    public boolean isSelfLighted() {
        return false;
    }

    @Override
    public boolean isSunlightSimulated() {
        return false;
    }

    @Override
    public boolean isHellish() {
        return false;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void appendHoverText(
            final ItemStack stack,
            @Nullable final Level level,
            final List<Component> tooltip,
            final TooltipFlag flag) {

        super.appendHoverText(stack, level, tooltip, flag);

        this.frame.addInformation(stack, tooltip);

        if (!stack.isDamaged()) {
            tooltip.add(Component.literal(
                    Translator.translateToLocalFormatted(
                            "item.for.durability",
                            stack.getMaxDamage()
                    )
            ));
        }
    }

    @Override
    public float getGeneticDecay(
            final IBeeGenome genome,
            final float currentModifier) {
        return 1.0f;
    }

    @Override
    public IBeeModifier getBeeModifier() {
        return this;
    }
}
