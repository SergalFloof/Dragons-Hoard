package dragonshoard.arboretum.api.genetics;

import net.minecraftforge.eventbus.api.Event;

/**
 * Called after Forestry has registered all its alleles of a specific type,
 * such as {@link IAlleleFruit} or {@link IAlleleSpecies}.
 *
 * @since 5.3.3
 */
public class AlleleRegisterEvent<A extends IAllele> extends Event {

	private final Class<? extends A> alleleClass;

	public AlleleRegisterEvent(Class<? extends A> alleleClass) {
		this.alleleClass = alleleClass;
	}

	public Class<? extends A> getAlleleClass() {
		return alleleClass;
	}
}