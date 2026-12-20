package dragonshoard.arboretum.book.data.content;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.book.BookContent;
import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.api.genetics.IAlleleSpecies;
import dragonshoard.arboretum.api.genetics.IMutation;
import dragonshoard.arboretum.api.genetics.ISpeciesRoot;
import dragonshoard.arboretum.api.gui.IElementGroup;
import dragonshoard.arboretum.api.gui.IGuiElement;
import dragonshoard.arboretum.api.gui.IGuiElementFactory;
import dragonshoard.arboretum.book.gui.elements.MutationElement;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * A book content that displays one or more mutations.
 */
@OnlyIn(Dist.CLIENT)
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
