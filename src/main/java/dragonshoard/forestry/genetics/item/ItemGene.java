
package dragonshoard.forestry.genetics.item;

import dragonshoard.forestry.api.core.IItemModelRegister;
import dragonshoard.forestry.api.core.IModelManager;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.items.IColoredItem;
import dragonshoard.forestry.core.utils.Translator;
import dragonshoard.forestry.genetics.genetics.IGeneItem;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public abstract class ItemGene extends Item implements IColoredItem, IItemModelRegister {

    public ItemGene(String unlocName) {
        super(new Item.Properties().durability(16));
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void registerModel(Item item, IModelManager manager) {
    	manager.registerItemModel(
    	        item,
    	        0,
    	        Constants.GENETICS_MOD_ID,
    	        BuiltInRegistries.ITEM.getKey(item).getPath()
    	);
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void appendHoverText(
            ItemStack itemStack,
            @Nullable Level level,
            List<Component> tooltip,
            TooltipFlag flag
    ) {
        int charges = getCharges(itemStack);

        if (charges == 0) {
            tooltip.add(Component.literal(
                    Translator.translateToLocal("genetics.item.gene.empty")
            ));
        } else if (charges == 1) {
            tooltip.add(Component.literal(
                    "1 " + Translator.translateToLocal("genetics.item.gene.charge")
            ));
        } else {
            tooltip.add(Component.literal(
                    charges + " " + Translator.translateToLocal("genetics.item.gene.charges")
            ));
        }

        IGeneItem gene = getGeneItem(itemStack);
        if (gene != null) {
            List<String> geneInfo = new ArrayList<>();
            gene.getInfo(geneInfo);

            for (String line : geneInfo) {
                tooltip.add(Component.literal(line));
            }
        }
    }

    public int getCharges(ItemStack stack) {
        return stack.getMaxDamage() - stack.getDamageValue();
    }

    @Override
    public abstract Component getName(ItemStack itemStack);

    @Nullable
    public abstract IGeneItem getGeneItem(ItemStack itemStack);

    @OnlyIn(Dist.CLIENT)
    @Override
    public int getColorFromItemstack(ItemStack stack, int tintIndex) {
        IGeneItem gene = getGeneItem(stack);

        if (gene != null) {
            return gene.getColor(tintIndex);
        }

        return 0xFFFFFF;
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack repairCandidate) {
        return false;
    }
}
