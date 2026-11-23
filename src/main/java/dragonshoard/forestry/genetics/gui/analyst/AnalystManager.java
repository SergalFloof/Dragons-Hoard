package dragonshoard.forestry.genetics.gui.analyst;


import dragonshoard.forestry.api.core.gui.IArea;
import dragonshoard.forestry.api.core.gui.ITitledWidget;
import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.api.genetics.IIndividual;
import dragonshoard.forestry.api.genetics.analyst.IAnalystIcons;
import dragonshoard.forestry.api.genetics.analyst.IAnalystManager;
import dragonshoard.forestry.api.genetics.analyst.IAnalystPagePlugin;
import dragonshoard.forestry.api.genetics.analyst.IBehaviourPlugin;
import dragonshoard.forestry.api.genetics.analyst.IBiologyPlugin;
import dragonshoard.forestry.api.genetics.analyst.IClimatePlugin;
import dragonshoard.forestry.api.genetics.analyst.IProducePlugin;
import dragonshoard.forestry.core.gui.controls.ControlTextCentered;
import dragonshoard.forestry.core.gui.minecraft.control.ControlItemDisplay;
import dragonshoard.forestry.core.utils.FluidStackUtil;
import dragonshoard.forestry.core.utils.datastructures.UniqueFluidStackSet;
import dragonshoard.forestry.core.utils.datastructures.UniqueItemStackSet;
import dragonshoard.forestry.genetics.Genetics;

import dragonshoard.forestry.genetics.gui.analyst.tree.AnalystPageClimate;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Optional;

public class AnalystManager implements IAnalystManager {
	private final Collection<IAnalystPagePlugin> analystPagePlugins = new ArrayList<>();
	private final Collection<IProducePlugin> producePlugins = new ArrayList<>();

	@Override
	public void registerAnalystPagePlugin(IAnalystPagePlugin<?> analystPageFactory) {
		analystPagePlugins.add(analystPageFactory);
	}

	@Override
	@Nullable
	public <T extends IIndividual> IAnalystPagePlugin<T> getAnalystPagePlugin(T individual) {
		for (IAnalystPagePlugin plugin : analystPagePlugins) {
			if (plugin.handles(individual)) {
				//noinspection unchecked
				return plugin;
			}
		}
		return null;
	}

	@Override
	public void registerProducePlugin(IProducePlugin producePlugin) {
		producePlugins.add(producePlugin);
	}

	@Override
	public Collection<IProducePlugin> getProducePlugins() {
		return Collections.unmodifiableCollection(producePlugins);
	}

	@Override
	public NonNullList<ItemStack> getAllProducts(ItemStack key) {
		NonNullList<ItemStack> products = NonNullList.create();
		for (IProducePlugin plugin : getProducePlugins()) {
			plugin.getItems(key, products);
		}
		return products;
	}

	@Override
	public NonNullList<FluidStack> getAllFluidsFromItems(Collection<ItemStack> itemStacks) {
		NonNullList<FluidStack> allFluids = NonNullList.create();
		for (ItemStack itemStack : itemStacks) {
			for (IProducePlugin producePlugin : getProducePlugins()) {
				producePlugin.getFluids(itemStack, allFluids);
			}
		}
		return FluidStackUtil.removeEqualFluids(allFluids);
	}

	@Override
	public NonNullList<FluidStack> getAllFluidsFromFluids(Collection<FluidStack> fluidStacks) {
		NonNullList<FluidStack> allFluids = NonNullList.create();
		for (FluidStack itemStack : fluidStacks) {
			for (IProducePlugin producePlugin : Genetics.getAnalystManager().getProducePlugins()) {
				producePlugin.getFluids(itemStack, allFluids);
			}
		}
		return FluidStackUtil.removeEqualFluids(allFluids);
	}

	@Override
	public Collection<ItemStack> getAllProductsAndFluids(Collection<ItemStack> collection) {
		Collection<ItemStack> products = new UniqueItemStackSet();
		for (ItemStack stack : collection) {
			products.addAll(getAllProducts(stack));
		}
		Collection<ItemStack> products2 = new UniqueItemStackSet();
		for (ItemStack stack2 : products) {
			products2.addAll(getAllProducts(stack2));
		}
		Collection<ItemStack> products3 = new UniqueItemStackSet();
		for (ItemStack stack3 : products2) {
			products3.addAll(getAllProducts(stack3));
		}
		products.addAll(products2);
		products.addAll(products3);
		Collection<FluidStack> allFluids = new UniqueFluidStackSet();
		allFluids.addAll(getAllFluidsFromItems(collection));

		Collection<FluidStack> fluids2 = new UniqueFluidStackSet();
		fluids2.addAll(getAllFluidsFromFluids(allFluids));

		Collection<FluidStack> fluids3 = new UniqueFluidStackSet();
		fluids3.addAll(getAllFluidsFromFluids(fluids2));

		allFluids.addAll(fluids2);
		allFluids.addAll(fluids3);
		for (FluidStack fluid : allFluids) {
			ItemStack container = FluidStackUtil.getContainer(fluid);
			if (container != null) {
				products.add(container);
			}
		}
		return products;
	}

	@Override
	public IAnalystIcons getIcons() {
		return Genetics.getIcons();
	}

	@Override
	@SideOnly(Side.CLIENT)
	public <T extends IIndividual> ITitledWidget createClimatePage(IWidget parent, IArea area, T ind, IClimatePlugin<T> plugin) {
		return new AnalystPageClimate<>(parent, area, ind, plugin);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public <T extends IIndividual> ITitledWidget createBiologyPage(IWidget parent, IArea area, T ind, IBiologyPlugin<T> plugin) {
		return new AnalystPageBiology<>(parent, area, ind, plugin, this);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public <T extends IIndividual> ITitledWidget createBehaviorPage(IWidget parent, IArea area, T ind, IBehaviourPlugin<T> behaviourPlugin) {
		return new AnalystPageBehaviour<>(parent, area, ind, behaviourPlugin);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public int drawRefined(IWidget parent, String string, int y, Collection<ItemStack> products) {
		new ControlTextCentered(parent, y, string).setColor(parent.getColor());
		y += 10;
		int maxBiomePerLine = (parent.getWidth() + 2 - 16) / 18;
		int biomeListX = (parent.getWidth() - (Math.min(maxBiomePerLine, products.size()) * 18 - 2)) / 2;
		int dx = 0;
		int dy = 0;
		for (ItemStack soilStack : products) {
			if (dx >= 18 * maxBiomePerLine) {
				dx = 0;
				dy += 18;
			}
			Optional<FluidStack> fluidOptional =
			        FluidUtil.getFluidContained(soilStack);

			FluidStack fluid = fluidOptional.orElse(null);
			soilStack.setCount(1);

			ControlItemDisplay display = new ControlItemDisplay(
			        parent,
			        biomeListX + dx,
			        y + dy,
			        soilStack,
			        fluid == null
			);

			if (fluid != null) {
				display.addTooltip(
				        Component.translatable(
				                fluid.getFluid().getFluidType().getDescriptionId()
				        ).getString()
				);
			
			}
			dx += 18;
		}
		if (dx != 0) {
			dy += 18;
		}
		y += dy;
		return y;
	}
}
