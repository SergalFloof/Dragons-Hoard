package dragonshoard.arboretum.genetics.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.List;

import dragonshoard.arboretum.core.items.IItemMiscProvider;
import dragonshoard.arboretum.genetics.modules.ModuleCore;

public enum GeneticsItems implements IItemMiscProvider {
	LaboratoryCasing("Reinforced Casing", "casing_iron"),
	DNADye("DNA Dye", "dna_dye"),
	FluorescentDye("Fluorescent Dye", "dye_fluor"),
	Enzyme("Enzyme", "enzyme"),
	GrowthMedium("Growth Medium", "growth_medium"),
	EmptySequencer("Blank Sequence", "sequencer_empty"),
	EMPTY_SERUM("Empty Serum Vial", "serum_empty"),
	EMPTY_GENOME("Empty Serum Array", "genome_empty"),
	IntegratedCircuit("Integrated Circuit Board", "integrated_circuit"),
	IntegratedCPU("Integrated CPU", "integrated_cpu"),
	IntegratedCasing("Integrated Casing", "casing_circuit"),
	DNA("DNA", "dna");

	private final String name;
	private final String modelPath;

	GeneticsItems(final String name, final String modelPath) {
		this.name = name;
		this.modelPath = modelPath;
	}

	@Override
	public String getModelPath() {
		return modelPath;
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public void addInformation(final List<String> tooltip) {
	}

	@Override
	public String getDisplayName(final ItemStack stack) {
		return this.name;
	}

	@Override
	public ItemStack get(final int size) {
	    return get(ModuleCore.itemGenetics, size);
	}

	public ItemStack get(Item itemGenetics, final int size) {
	    ItemStack stack = new ItemStack(itemGenetics, size);
	    stack.setDamageValue(this.ordinal());
	    return stack;
	}

	@Override
	public boolean isActive() {
		return true;
	}
}
