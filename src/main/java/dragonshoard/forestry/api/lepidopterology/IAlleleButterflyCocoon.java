package dragonshoard.forestry.api.lepidopterology;

import java.util.Map;

import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.item.ItemStack;

import dragonshoard.forestry.api.genetics.IAlleleProperty;

public interface IAlleleButterflyCocoon extends IAlleleProperty<IAlleleButterflyCocoon> {

	ModelResourceLocation getCocoonItemModel(int age);

	String getCocoonName();

	Map<ItemStack, Float> getCocoonLoot();

	void clearLoot();

	void addLoot(ItemStack loot, float chance);
}