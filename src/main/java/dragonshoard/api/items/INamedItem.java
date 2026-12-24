package dragonshoard.api.items;

import javax.annotation.Nonnull;

import net.minecraft.world.item.ItemStack;


public interface INamedItem {
  String getName(@Nonnull ItemStack paramItemStack);
  
  boolean setName(@Nonnull ItemStack paramItemStack, String paramString);
}
