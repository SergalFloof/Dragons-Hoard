package dragonshoard.arboretum.api.genetics.analyst;


import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.Collection;

import dragonshoard.arboretum.api.core.gui.IArea;
import dragonshoard.arboretum.api.core.gui.ITitledWidget;
import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.api.genetics.IIndividual;

public interface IAnalystManager {
	void registerAnalystPagePlugin(IAnalystPagePlugin<?> analystPageFactory);

	<T extends IIndividual> IAnalystPagePlugin<T> getAnalystPagePlugin(T individual);

	void registerProducePlugin(IProducePlugin producePlugin);

	Collection<IProducePlugin> getProducePlugins();

	NonNullList<ItemStack> getAllProducts(ItemStack key);

	NonNullList<FluidStack> getAllFluidsFromItems(Collection<ItemStack> itemStacks);

	NonNullList<FluidStack> getAllFluidsFromFluids(Collection<FluidStack> fluidStacks);

	Collection<ItemStack> getAllProductsAndFluids(Collection<ItemStack> collection);

	@OnlyIn(Dist.CLIENT)
	IAnalystIcons getIcons();

	@OnlyIn(Dist.CLIENT)
	<T extends IIndividual> ITitledWidget createClimatePage(IWidget parent, IArea area, T ind, IClimatePlugin<T> plugin);

	@OnlyIn(Dist.CLIENT)
	<T extends IIndividual> ITitledWidget createBiologyPage(IWidget parent, IArea area, T ind, IBiologyPlugin<T> plugin);

	@OnlyIn(Dist.CLIENT)
	<T extends IIndividual> ITitledWidget createBehaviorPage(IWidget parent, IArea area, T ind, IBehaviourPlugin<T> behaviourPlugin);

	@OnlyIn(Dist.CLIENT)
	int drawRefined(IWidget parent, String string, int y, Collection<ItemStack> products);
}
