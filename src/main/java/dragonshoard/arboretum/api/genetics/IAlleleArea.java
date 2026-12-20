package dragonshoard.arboretum.api.genetics;

import net.minecraft.core.Vec3i;

/**
 * Simple interface to allow adding additional alleles containing float values.
 */
public interface IAlleleArea extends IAllele {

	Vec3i getValue();

}