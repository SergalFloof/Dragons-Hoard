package dragonshoard.arboretum.botany.items;

import dragonshoard.arboretum.api.core.IItemModelRegister;
import dragonshoard.arboretum.api.core.IModelManager;
import dragonshoard.arboretum.core.config.Constants;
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
    	        Constants.ASSETS,
    	        registryName
    	);
    }
}