
package dragonshoard.forestry.genetics.integration.jei.database;

import dragonshoard.forestry.genetics.modules.ModuleCore;

import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class DatabaseRecipeWrapper {

    private final ItemStack input;
    private final ItemStack database;
    private final List<ItemStack> outputs;

    public DatabaseRecipeWrapper(ItemStack input, List<ItemStack> outputs) {
        this.input = input.copy();
        this.database = new ItemStack(ModuleCore.database);
        this.outputs = new ArrayList<>();

        for (ItemStack output : outputs) {
            this.outputs.add(output.copy());
        }
    }

    public ItemStack getInput() {
        return input;
    }

    public ItemStack getDatabase() {
        return database;
    }

    public List<ItemStack> getOutputs() {
        return outputs;
    }
}
