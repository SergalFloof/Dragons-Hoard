package dragonshoard.advancesolar.item;

import java.util.List;



import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import dragonshoard.advancesolar.util.SolarPanelType;

public class ItemSolarPanel extends BlockItem {

	private final SolarPanelType type;

	public ItemSolarPanel(Block block, SolarPanelType type) {
		super(block, new Properties());
		this.type = type;
	}

	@Override
	public void appendHoverText(
			@NotNull ItemStack stack,
			@Nullable Level level,
			@NotNull List<Component> tooltip,
			@NotNull TooltipFlag flag) {

		tooltip.add(Component.translatable(
				"dragons_hoard.tooltip.generation.day",
				this.type.dayPower)
				.withStyle(ChatFormatting.GRAY));

		tooltip.add(Component.translatable(
				"dragons_hoard.tooltip.generation.night",
				this.type.nightPower)
				.withStyle(ChatFormatting.GRAY));

		tooltip.add(Component.translatable(
				"dragons_hoard.tooltip.output",
				this.type.getMaxOutput())
				.withStyle(ChatFormatting.GRAY));

		tooltip.add(Component.translatable(
				"dragons_hoard.tooltip.capacity",
				this.type.maxStorage)
				.withStyle(ChatFormatting.GRAY));

		tooltip.add(Component.translatable(
				"dragons_hoard.tooltip.power_tier",
				this.type.tier)
				.withStyle(ChatFormatting.GRAY));
	}
}

