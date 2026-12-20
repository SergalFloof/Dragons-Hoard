
package dragonshoard.arboretum.farming.logic.farmables;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

public class FarmableVanillaSapling extends FarmableSapling {

    public FarmableVanillaSapling() {
        super(
                new ItemStack(Blocks.OAK_SAPLING),
                new ItemStack[] {
                        new ItemStack(Items.APPLE),
                        new ItemStack(Items.COCOA_BEANS)
                }
        );
    }
}
