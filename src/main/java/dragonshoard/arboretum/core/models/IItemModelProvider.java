
package dragonshoard.arboretum.core.models;

import net.minecraft.world.item.Item;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Internal client-side hook for items and blocks that require
 * special inventory model registration.
 */
@OnlyIn(Dist.CLIENT)
public interface IItemModelProvider {

    void registerModel(Item item, ModelManager manager);
}
