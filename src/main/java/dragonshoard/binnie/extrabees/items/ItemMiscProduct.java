
package dragonshoard.binnie.extrabees.items;

import java.util.ArrayList;
import java.util.List;

import dragonshoard.binnie.extrabees.ExtraBees;
import dragonshoard.binnie.extrabees.items.types.IEBItemMiscProvider;
import dragonshoard.forestry.api.core.IModelManager;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;

public class ItemMiscProduct extends ItemProduct<IEBItemMiscProvider> {

    public ItemMiscProduct(
            CreativeModeTab tab,
            IEBItemMiscProvider[] types
    ) {
        super(types);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void appendHoverText(
            ItemStack stack,
            @Nullable Level level,
            List<Component> tooltip,
            TooltipFlag flag
    ) {
        super.appendHoverText(stack, level, tooltip, flag);

        IEBItemMiscProvider provider = get(stack);

        List<String> providerTooltip = new ArrayList<>();
        provider.addInformation(providerTooltip);

        for (String line : providerTooltip) {
            tooltip.add(Component.literal(line));
        }
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void registerModel(Item item, IModelManager manager) {
        for (IEBItemMiscProvider type : types) {
            manager.registerItemModel(
                    item,
                    type.ordinal(),
                    ExtraBees.MODID,
                    "misc/" + type.getModelPath()
            );
        }
    }
}
