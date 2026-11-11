package dragonshoard.forestry.lepidopterology.genetics.alleles;

import java.util.Arrays;
import java.util.List;

import dragonshoard.forestry.api.genetics.AlleleManager;
import dragonshoard.forestry.api.lepidopterology.EnumButterflyChromosome;
import dragonshoard.forestry.api.lepidopterology.IAlleleButterflyCocoon;
import dragonshoard.forestry.api.lepidopterology.IAlleleButterflyEffect;
import dragonshoard.forestry.core.ModuleCore;
import dragonshoard.forestry.core.items.ItemCraftingMaterial;
import dragonshoard.forestry.core.items.ItemRegistryCore;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class ButterflyAlleles {
	public static final IAlleleButterflyCocoon cocoonDefault;
	public static final IAlleleButterflyCocoon cocoonSilk;
	public static final List<IAlleleButterflyCocoon> cocoonAlleles;

	public static final IAlleleButterflyEffect butterflyNone = new AlleleButterflyEffectNone();

	static {
		cocoonAlleles = Arrays.asList(cocoonDefault = new AlleleButterflyCocoon("default", false),
			cocoonSilk = new AlleleButterflyCocoon("silk", false));
	}

	public static void registerCocoonAlleles() {
		for (IAlleleButterflyCocoon cocoonAllele : cocoonAlleles) {
			AlleleManager.alleleRegistry.registerAllele(cocoonAllele, EnumButterflyChromosome.COCOON);
		}
	}

	public static void registerEffectAlleles() {
		AlleleManager.alleleRegistry.registerAllele(butterflyNone, EnumButterflyChromosome.EFFECT);
	}

	public static void createLoot() {
		cocoonDefault.addLoot(new ItemStack(Items.STRING, 2), 1F);
		cocoonDefault.addLoot(new ItemStack(Items.STRING), 0.75F);
		cocoonDefault.addLoot(new ItemStack(Items.STRING, 3), 0.25F);

		ItemRegistryCore itemRegistry = ModuleCore.getItems();
		cocoonSilk.addLoot(ItemCraftingMaterial.createStack("silk_wisp", 3), 0.75F);
		cocoonSilk.addLoot(ItemCraftingMaterial.createStack("silk_wisp", 2), 0.25F);
	}

}
