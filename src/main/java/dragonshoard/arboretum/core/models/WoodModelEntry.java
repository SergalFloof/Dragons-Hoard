package dragonshoard.arboretum.core.models;



import dragonshoard.arboretum.arboriculture.IWoodTyped;
import net.minecraft.world.level.block.Block;

/**
 * Only to storage data's to register a model later.
 */
public class WoodModelEntry<T extends Block & IWoodTyped> {

	public final T woodTyped;
	public final boolean withVariants;

	public WoodModelEntry(T woodTyped, boolean withVariants) {
		this.woodTyped = woodTyped;
		this.withVariants = withVariants;
	}

}
