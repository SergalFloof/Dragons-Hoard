package dragonshoard.arboretum.api.arboriculture;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public interface IToolGrafter {
	/**
	 * Called by leaves to determine the increase in sapling drop rate.
	 *
	 * @param stack  ItemStack containing the grafter.
	 * @param world  Minecraft level the player and target block inhabit.
	 * @param player Player using the grafter.
	 * @param pos    Coordinate of the broken leaf block.
	 * @return Factor by which the usual drop chance is multiplied.
	 */
	float getSaplingModifier(ItemStack stack, Level world, Player player, BlockPos pos);
}