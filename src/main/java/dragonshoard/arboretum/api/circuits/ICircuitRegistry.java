package dragonshoard.arboretum.api.circuits;

import javax.annotation.Nullable;
import java.util.Map;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public interface ICircuitRegistry {

	/* CIRCUITS */

	Map<String, ICircuit> getRegisteredCircuits();

	void registerCircuit(ICircuit circuit);

	void registerDeprecatedCircuitReplacement(String deprecatedCircuit, ICircuit replacement);

	@Nullable
	ICircuit getCircuit(String uid);

	ICircuitLibrary getCircuitLibrary(Level level, String playerName);

	/* LAYOUTS */

	Map<String, ICircuitLayout> getRegisteredLayouts();

	void registerLayout(ICircuitLayout layout);

	@Nullable
	ICircuitLayout getLayout(String uid);

	ICircuitLayout getDefaultLayout();

	@Nullable
	ICircuitBoard getCircuitBoard(ItemStack itemstack);

	boolean isChipset(ItemStack itemstack);
}