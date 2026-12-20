
package dragonshoard.arboretum.core.items;

import java.util.List;

import javax.annotation.Nullable;

import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.utils.ItemTooltipUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class ItemArmorNaturalist extends ArmorItem {

    public ItemArmorNaturalist() {
        super(
                ArmorMaterials.LEATHER,
                ArmorItem.Type.HELMET,
                new Item.Properties().durability(100)
        );
    }

    @Override
    public String getArmorTexture(
            ItemStack stack,
            Entity entity,
            EquipmentSlot slot,
            String type
    ) {
        return Constants.MOD_ID + ":"
                + Constants.TEXTURE_NATURALIST_ARMOR_PRIMARY;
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
