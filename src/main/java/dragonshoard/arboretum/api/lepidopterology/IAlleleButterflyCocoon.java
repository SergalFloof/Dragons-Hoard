package dragonshoard.arboretum.api.lepidopterology;

import java.util.Map;

import dragonshoard.arboretum.api.genetics.IAlleleProperty;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.item.ItemStack;

public interface IAlleleButterflyCocoon extends IAlleleProperty<IAlleleButterflyCocoon> {

	ModelResourceLocation getCocoonItemModel(int age);

	String getCocoonName();

	Map<ItemStack, Float> getCocoonLoot();

	void clearLoot();

	void addLoot(ItemStack loot, float chance);
}