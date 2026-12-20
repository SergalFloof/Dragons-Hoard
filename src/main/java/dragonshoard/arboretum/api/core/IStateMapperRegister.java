package dragonshoard.arboretum.api.core;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * @deprecated TODO Remove in 1.13: Not needed in the api
 */
@Deprecated
public interface IStateMapperRegister {

	@OnlyIn(Dist.CLIENT)
	void registerStateMapper();

}
