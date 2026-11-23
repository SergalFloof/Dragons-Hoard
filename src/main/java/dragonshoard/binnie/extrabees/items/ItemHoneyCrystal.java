
package dragonshoard.binnie.extrabees.items;

import dragonshoard.forestry.api.core.IItemModelRegister;
import dragonshoard.forestry.api.core.IModelManager;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ItemHoneyCrystal extends Item implements IItemModelRegister {

    public ItemHoneyCrystal() {
        super(new Item.Properties().stacksTo(16));
    }

    @Override
    public Component getName(net.minecraft.world.item.ItemStack stack) {
        return Component.translatable(
                "extrabees.item.honeycrystal"
        );
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void registerModel(Item item, IModelManager manager) {
        manager.registerItemModel(item, 0);
    }
}
