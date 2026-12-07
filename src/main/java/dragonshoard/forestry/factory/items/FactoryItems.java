
package dragonshoard.forestry.factory.items;

import java.util.List;

import dragonshoard.forestry.core.items.IItemMiscProvider;
import dragonshoard.forestry.core.utils.Translator;
import dragonshoard.forestry.registration.ItemRegistration;

import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public enum FactoryItems implements IItemMiscProvider {
    SAWDUST("sawdust"),
    BARK("bark"),
    PROVEN_GEAR("proven_gear"),
    YEAST("yeast"),
    WOOD_WAX("wood_wax"),
    LAGER_YEAST("yeast_lager"),
    GRAIN_WHEAT("grain_wheat"),
    GRAIN_BARLEY("grain_barley"),
    GRAIN_RYE("grain_rye"),
    GRAIN_CORN("grain_corn"),
    GRAIN_ROASTED("grain_roasted"),
    GLASS_FITTING("glass_fitting");

    private final String name;

    FactoryItems(String name) {
        this.name = name;
    }

    @Override
    public String getModelPath() {
        return name;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void addInformation(List<String> tooltip) {
    }

    @Override
    public String getDisplayName(ItemStack stack) {
        return Translator.translateToLocal(
                "item.forestry.factory_misc." + name
        );
    }

    @Override
    public boolean isActive() {
        return true;
    }

    @Override
    public ItemStack get(int amount) {
        return ItemRegistration.FACTORY_MISC.get()
                .getStack(this, amount);
    }
}
