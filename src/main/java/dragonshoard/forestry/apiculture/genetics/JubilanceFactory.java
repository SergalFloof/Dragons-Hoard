package dragonshoard.forestry.apiculture.genetics;



import dragonshoard.forestry.api.apiculture.IJubilanceFactory;
import dragonshoard.forestry.api.apiculture.IJubilanceProvider;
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
