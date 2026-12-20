package dragonshoard.arboretum.core.circuits;

import dragonshoard.arboretum.api.circuits.ICircuit;
import dragonshoard.arboretum.api.circuits.ICircuitLayout;
import net.minecraft.world.item.ItemStack;

public class CircuitRecipe {

    private final ICircuitLayout layout;
    private final ItemStack resource;
    private final ICircuit circuit;

    public CircuitRecipe(
            ICircuitLayout layout,
            ItemStack resource,
            ICircuit circuit
    ) {
        this.layout = layout;
        this.resource = resource;
        this.circuit = circuit;
    }

    public boolean matches(ICircuitLayout layout, ItemStack itemStack) {
        if (!this.layout.getUID().equals(layout.getUID())) {
            return false;
        }

        return ItemStack.isSameItemSameTags(itemStack, resource);
    }

    public ICircuit getCircuit() {
        return circuit;
    }

    public ItemStack getResource() {
        return resource;
    }
}