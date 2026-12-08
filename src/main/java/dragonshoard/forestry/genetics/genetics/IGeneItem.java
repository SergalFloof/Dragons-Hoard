package dragonshoard.forestry.genetics.genetics;


import dragonshoard.forestry.api.core.genetics.IGene;
import dragonshoard.forestry.api.genetics.ISpeciesRoot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;
import java.util.List;

public interface IGeneItem {
	@Nullable
	ISpeciesRoot getSpeciesRoot();

	@OnlyIn(Dist.CLIENT)
	void getInfo(List<String> info);

	int getColor(int renderPass);

	void writeToItem(ItemStack stack);

	void addGene(IGene gene);
}
