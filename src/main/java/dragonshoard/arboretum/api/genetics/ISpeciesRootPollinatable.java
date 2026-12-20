package dragonshoard.arboretum.api.genetics;

import javax.annotation.Nullable;



import com.mojang.authlib.GameProfile;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/**
 * @since 5.12.16
 */
public interface ISpeciesRootPollinatable extends ISpeciesRoot {

	ICheckPollinatable createPollinatable(IIndividual individual);

	@Nullable
	IPollinatable tryConvertToPollinatable(@Nullable GameProfile owner, Level world, final BlockPos pos, final IIndividual pollen);

}
