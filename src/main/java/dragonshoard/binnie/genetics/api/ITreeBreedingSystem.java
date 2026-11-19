package dragonshoard.binnie.genetics.api;

import dragonshoard.binnie.core.api.genetics.IBreedingSystem;
import com.mojang.authlib.GameProfile;
import dragonshoard.forestry.api.genetics.IAlleleSpecies;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.Collection;
import java.util.Set;

public interface ITreeBreedingSystem extends IBreedingSystem {
	Collection<IAlleleSpecies> getTreesThatBearFruit(ItemStack fruit, boolean master, Level level, GameProfile player);

	Collection<IAlleleSpecies> getTreesThatCanBearFruit(ItemStack fruit, boolean master, Level level, GameProfile player);

	Collection<IAlleleSpecies> getTreesThatHaveWood(ItemStack wood, boolean master, Level level, GameProfile player);

	Set<ItemStack> getAllFruits();

	Set<ItemStack> getAllWoods();
}
