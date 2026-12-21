package dragonshoard.ae2solar;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class AE2SolarBlockItem extends BlockItem {

    private final AE2SolarTier solarTier;

    public AE2SolarBlockItem(Block block, AE2SolarTier solarTier) {
        super(block, new Properties());
        this.solarTier = solarTier;
    }

    @Override
    public void appendHoverText(
            @NotNull ItemStack stack,
            @Nullable Level level,
            @NotNull List<Component> tooltip,
            @NotNull TooltipFlag flag) {

        tooltip.add(Component.translatable("dragons_hoard.tooltip.generation.day", solarTier.dayGeneration)
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("dragons_hoard.tooltip.generation.night", solarTier.nightGeneration)
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("dragons_hoard.tooltip.capacity", solarTier.bufferCapacity)
                .withStyle(ChatFormatting.GRAY));
    }
}
