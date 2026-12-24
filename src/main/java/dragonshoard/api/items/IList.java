package dragonshoard.api.items;

import javax.annotation.Nonnull;

import net.minecraft.world.item.ItemStack;


public interface IList extends INamedItem {
  boolean matches(@Nonnull ItemStack paramItemStack1, @Nonnull ItemStack paramItemStack2);
}
