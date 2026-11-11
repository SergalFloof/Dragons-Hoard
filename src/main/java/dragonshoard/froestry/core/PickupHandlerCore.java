
package forestry.core;

import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import forestry.api.genetics.AlleleManager;
import forestry.api.genetics.IBreedingTracker;
import forestry.api.genetics.IIndividual;
import forestry.api.genetics.ISpeciesRoot;

public class PickupHandlerCore implements IPickupHandler {

    @Override
    public boolean onItemPickup(Player player, ItemEntity itemEntity) {
        ItemStack itemStack = itemEntity.getItem();

        if (itemStack.isEmpty()) {
            return false;
        }

        ISpeciesRoot root = AlleleManager.alleleRegistry.getSpeciesRoot(itemStack);
        if (root != null) {
            IIndividual individual = root.getMember(itemStack);

            if (individual != null) {
                IBreedingTracker tracker = root.getBreedingTracker(
                        itemEntity.level(),
                        player.getGameProfile()
                );

                tracker.registerPickup(individual);
            }
        }

        return false;
    }
}
