package dragonshoard.forestry.botany.items;


import dragonshoard.forestry.botany.modules.ModuleGardening;
import dragonshoard.forestry.core.items.IItemMiscProvider;
import dragonshoard.forestry.core.utils.Translator;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.List;
import java.util.Locale;

public enum BotanyItems implements IItemMiscProvider {
    POWDER_ASH,
    POWDER_PULP,
    POWDER_MULCH,
    POWDER_SULPHUR,
    POWDER_FERTILISER,
    POWDER_COMPOST,
    MORTAR,
    WEEDKILLER;

    private final String name;

    BotanyItems() {
        name = name().toLowerCase(Locale.ROOT);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void addInformation(List<String> tooltip) {
        if (this == MORTAR) {
            tooltip.add(Translator.translateToLocal("item.botany.mortar.tooltip"));
        }
    }

    @Override
    public String getDisplayName(ItemStack stack) {
        return Translator.translateToLocal("item.botany." + name + ".name");
    }

    @Override
    public String getModelPath() {
        return name;
    }

    @Override
    public ItemStack get(int size) {
        return ModuleGardening.misc.getStack(this, size);
    }

    @Override
    public boolean isActive() {
        return true;
    }
}