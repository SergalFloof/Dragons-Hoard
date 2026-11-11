package dragonshoard.forestry.lepidopterology.genetics;

import java.util.Collection;

import net.minecraft.world.item.ItemStack;

import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import dragonshoard.forestry.api.genetics.IDatabaseTab;
import dragonshoard.forestry.api.gui.GuiElementAlignment;
import dragonshoard.forestry.api.gui.IDatabaseElement;
import dragonshoard.forestry.api.gui.IElementLayoutHelper;
import dragonshoard.forestry.api.lepidopterology.EnumFlutterType;
import dragonshoard.forestry.api.lepidopterology.IButterfly;
import dragonshoard.forestry.core.gui.elements.GuiElementFactory;
import dragonshoard.forestry.core.gui.elements.ItemElement;
import dragonshoard.forestry.core.utils.Translator;

@SideOnly(Side.CLIENT)
public class ButterflyProductsTab implements IDatabaseTab<IButterfly> {
	ButterflyProductsTab() {
	}

	@Override
	public void createElements(IDatabaseElement container, IButterfly individual, ItemStack itemStack) {
		IElementLayoutHelper groupHelper = container.layoutHelper((x, y) -> GuiElementFactory.INSTANCE.createHorizontal(x + 4, y, 18).setDistance(2), 90, 0);
		Collection<ItemStack> butterflyLoot = individual.getGenome().getPrimary().getButterflyLoot().keySet();
		if (!butterflyLoot.isEmpty()) {
			container.label(Translator.translateToLocal("for.gui.loot.butterfly"), GuiElementAlignment.TOP_CENTER);
			butterflyLoot.forEach(stack -> groupHelper.add(new ItemElement(0, 0, stack)));
			groupHelper.finish();
		}

		Collection<ItemStack> caterpillarLoot = individual.getGenome().getPrimary().getCaterpillarLoot().keySet();
		if (!caterpillarLoot.isEmpty()) {
			container.label(Translator.translateToLocal("for.gui.loot.caterpillar"), GuiElementAlignment.TOP_CENTER);
			caterpillarLoot.forEach(stack -> groupHelper.add(new ItemElement(0, 0, stack)));
			groupHelper.finish();
		}

		Collection<ItemStack> cocoonLoot = individual.getGenome().getCocoon().getCocoonLoot().keySet();
		if (!cocoonLoot.isEmpty()) {
			container.label(Translator.translateToLocal("for.gui.loot.cocoon"), GuiElementAlignment.TOP_CENTER);
			cocoonLoot.forEach(stack -> groupHelper.add(new ItemElement(0, 0, stack)));
			groupHelper.finish();
		}
	}

	@Override
	public ItemStack getIconStack() {
		return ButterflyDefinition.Aurora.getMemberStack(EnumFlutterType.SERUM);
	}
}
