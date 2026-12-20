package dragonshoard.arboretum.api.genetics;

import java.util.List;
import java.util.Map;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.item.ItemStack;

public interface IAlyzerPlugin {

	void drawAnalyticsPage1(Screen gui, ItemStack itemStack);

	void drawAnalyticsPage2(Screen gui, ItemStack itemStack);

	void drawAnalyticsPage3(Screen gui, ItemStack itemStack);

	/**
	 * The hints that will be shown in the analyzer GUI.
	 */
	List<String> getHints();

	Map<String, ItemStack> getIconStacks();
}