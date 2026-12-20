package dragonshoard.arboretum.api.design;


import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;

public interface IToolHammer {
	boolean isActive(final ItemStack p0);

	void onHammerUsed(final ItemStack p0, final Player p1);
}
