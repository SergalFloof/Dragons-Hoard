package dragonshoard.forestry.botany.items;

import dragonshoard.forestry.api.core.IItemModelRegister;
import dragonshoard.forestry.api.core.IModelManager;
import dragonshoard.forestry.core.config.Constants;
import net.minecraft.world.item.Item;

public class ItemBotany extends Item implements IItemModelRegister {

    protected final String registryName;

    public ItemBotany(String registryName) {
        super(new Item.Properties());
        this.registryName = registryName;
    }

    @Override
    public void registerModel(Item item, IModelManager manager) {
    	manager.registerItemModel(
    	        item,
    	        0,
    	        Constants.BOTANY_MOD_ID,
    	        registryName
    	);
    }
}