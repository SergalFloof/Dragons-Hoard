package dragonshoard.arboretum.api.food;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public interface IBeverageEffect {
	int getId();

	void doEffect(Level level, Player player);

	String getDescription();
}