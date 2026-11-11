package dragonshoard.forestry.book.data.content;

import javax.annotation.Nullable;

import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import dragonshoard.forestry.api.book.BookContent;
import dragonshoard.forestry.api.genetics.AlleleManager;
import dragonshoard.forestry.api.genetics.IAllele;
import dragonshoard.forestry.api.genetics.IAlleleSpecies;
import dragonshoard.forestry.api.genetics.IMutation;
import dragonshoard.forestry.api.genetics.ISpeciesRoot;
import dragonshoard.forestry.api.gui.IElementGroup;
import dragonshoard.forestry.api.gui.IGuiElement;
import dragonshoard.forestry.api.gui.IGuiElementFactory;
import dragonshoard.forestry.book.gui.elements.MutationElement;

/**
 * A book content that displays one or more mutations.
 */
@SideOnly(Side.CLIENT)
public class MutationContent extends BookContent {
	public String species = "";

	@Nullable
	@Override
	public Class getDataClass() {
		return null;
	}

	@Override
	public boolean addElements(IElementGroup page, IGuiElementFactory factory, @Nullable BookContent previous, @Nullable IGuiElement previousElement, int pageHeight) {
		IAllele allele = AlleleManager.alleleRegistry.getAllele(species);
		if (!(allele instanceof IAlleleSpecies)) {
			return false;
		}
		IAlleleSpecies s = (IAlleleSpecies) allele;
		ISpeciesRoot root = s.getRoot();
		page.add(new MutationElement(0, 0, root.getResultantMutations(s).toArray(new IMutation[0])));
		return true;
	}
}
