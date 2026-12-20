package dragonshoard.arboretum.api.core;

import net.minecraft.world.item.Item;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public interface IItemModelRegister {

	@OnlyIn(Dist.CLIENT)
	void registerModel(Item item, IModelManager manager);

}
