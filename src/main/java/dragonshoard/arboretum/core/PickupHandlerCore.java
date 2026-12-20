
package dragonshoard.arboretum.core;

import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.IBreedingTracker;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.arboretum.api.genetics.ISpeciesRoot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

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
