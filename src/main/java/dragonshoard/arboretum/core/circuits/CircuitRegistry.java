
package dragonshoard.arboretum.core.circuits;

import java.util.LinkedHashMap;
import java.util.Map;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.circuits.CircuitSocketType;
import dragonshoard.arboretum.api.circuits.ICircuit;
import dragonshoard.arboretum.api.circuits.ICircuitBoard;
import dragonshoard.arboretum.api.circuits.ICircuitLayout;
import dragonshoard.arboretum.api.circuits.ICircuitLibrary;
import dragonshoard.arboretum.api.circuits.ICircuitRegistry;
import dragonshoard.arboretum.core.ModuleCore;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class CircuitRegistry implements ICircuitRegistry {

    public static final ICircuitLayout DUMMY_LAYOUT =
            new CircuitLayout("dummy", CircuitSocketType.NONE);

    private static final Map<String, ICircuitLayout> DUMMY_MAP =
            new LinkedHashMap<>();

    private final Map<String, ICircuit> deprecatedCircuits =
            new LinkedHashMap<>();

    private final Map<String, ICircuitLayout> layoutMap =
            new LinkedHashMap<>();

    private final Map<String, ICircuit> circuitMap =
            new LinkedHashMap<>();

    static {
        DUMMY_MAP.put("dummy", DUMMY_LAYOUT);
    }

    @Override
    public Map<String, ICircuit> getRegisteredCircuits() {
        return circuitMap;
    }

    @Override
    public void registerCircuit(ICircuit circuit) {
        circuitMap.put(circuit.getUID(), circuit);
    }

    @Override
    public void registerDeprecatedCircuitReplacement(
            String deprecatedCircuit,
            ICircuit replacement
    ) {
        deprecatedCircuits.put(deprecatedCircuit, replacement);
    }

    @Override
    @Nullable
    public ICircuit getCircuit(String uid) {
        ICircuit circuit = circuitMap.get(uid);

        if (circuit == null) {
            circuit = deprecatedCircuits.get(uid);
        }

        return circuit;
    }

    @Override
    public ICircuitLibrary getCircuitLibrary(Level level, String playerName) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return new CircuitLibrary();
        }

        String dataName = "CircuitLibrary_" + playerName;

        return serverLevel.getDataStorage().computeIfAbsent(
                CircuitLibrary::load,
                CircuitLibrary::new,
                dataName
        );
    }

    @Override
    public Map<String, ICircuitLayout> getRegisteredLayouts() {
        return layoutMap;
    }

    @Override
    public void registerLayout(ICircuitLayout layout) {
        layoutMap.put(layout.getUID(), layout);
    }

    @Override
    @Nullable
    public ICircuitLayout getLayout(String uid) {
        ICircuitLayout layout = layoutMap.get(uid);

        if (layout == null) {
            layout = DUMMY_MAP.get(uid);
        }

        return layout;
    }

    @Override
    public ICircuitLayout getDefaultLayout() {
        return DUMMY_LAYOUT;
    }

    @Override
    @Nullable
    public ICircuitBoard getCircuitBoard(ItemStack itemStack) {
        CompoundTag tag = itemStack.getTag();

        if (tag == null) {
            return null;
        }

        return new CircuitBoard(tag);
    }

    @Override
    public boolean isChipset(ItemStack itemStack) {
        return itemStack.is(ModuleCore.getItems().circuitboards);
    }
}
