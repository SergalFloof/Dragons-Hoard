package dragonshoard.arboretum.lepidopterology.genetics.alleles;

import java.util.Arrays;
import java.util.List;

import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.lepidopterology.EnumButterflyChromosome;
import dragonshoard.arboretum.api.lepidopterology.IAlleleButterflyCocoon;
import dragonshoard.arboretum.api.lepidopterology.IAlleleButterflyEffect;
import dragonshoard.arboretum.core.ModuleCore;
import dragonshoard.arboretum.core.items.ItemCraftingMaterial;
import dragonshoard.arboretum.core.items.ItemRegistryCore;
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
