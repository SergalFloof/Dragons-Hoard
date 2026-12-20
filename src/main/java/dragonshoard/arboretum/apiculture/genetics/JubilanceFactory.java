package dragonshoard.arboretum.apiculture.genetics;



import dragonshoard.arboretum.api.apiculture.IJubilanceFactory;
import dragonshoard.arboretum.api.apiculture.IJubilanceProvider;
import net.minecraft.world.level.block.state.BlockState;

public class JubilanceFactory implements IJubilanceFactory {
	@Override
	public IJubilanceProvider getDefault() {
		return JubilanceDefault.instance;
	}

	@Override
	public IJubilanceProvider getRequiresResource(BlockState... acceptedBlockStates) {
		return new JubilanceRequiresResource(acceptedBlockStates);
	}
}
