
package dragonshoard.forestry.core.items;

import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import dragonshoard.forestry.api.core.IItemModelRegister;
import dragonshoard.forestry.api.core.IModelManager;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.utils.ItemTooltipUtil;

public class ItemArmorNaturalist extends ArmorItem implements IItemModelRegister {

	public ItemArmorNaturalist() {
	    super(ArmorMaterials.LEATHER, ArmorItem.Type.HELMET,
	            new Item.Properties().durability(100));
    }

    @Override
    public String getArmorTexture(
            ItemStack stack,
            Entity entity,
            EquipmentSlot slot,
            String type
    ) {
        return Constants.MOD_ID + ":" + Constants.TEXTURE_NATURALIST_ARMOR_PRIMARY;
    }

    @Override
    public void registerModel(Item item, IModelManager manager) {
        manager.registerItemModel(item, 0);
    }

    public boolean hasColor(ItemStack stack) {
        return false;
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            @Nullable Level level,
            List<Component> tooltip,
            TooltipFlag flag
    ) {
        ItemTooltipUtil.addInformation(stack, level, tooltip, flag);
    }
}
