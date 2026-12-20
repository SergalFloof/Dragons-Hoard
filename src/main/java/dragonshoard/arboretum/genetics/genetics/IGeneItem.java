package dragonshoard.arboretum.genetics.genetics;


import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.core.genetics.IGene;
import dragonshoard.arboretum.api.genetics.ISpeciesRoot;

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
