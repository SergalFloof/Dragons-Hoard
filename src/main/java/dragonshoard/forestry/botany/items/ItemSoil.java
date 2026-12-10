package dragonshoard.forestry.botany.items;


import dragonshoard.forestry.api.botany.gardening.EnumSoilType;
import dragonshoard.forestry.botany.blocks.BlockSoil;
import dragonshoard.forestry.core.utils.Translator;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

public class ItemSoil extends BlockItem {

    private final EnumSoilType type;
    private final boolean noWeed;

    public ItemSoil(BlockSoil block) {
        super(block, new Item.Properties());

        this.type = block.getSoilType();
        this.noWeed = block.isWeedKilled();
    }

    @Override
    public void appendHoverText(
        ItemStack stack,
        @Nullable Level level,
        List<Component> tooltip,
        TooltipFlag flag
    ) {
        super.appendHoverText(stack, level, tooltip, flag);

        StringBuilder builder = new StringBuilder();
        builder.append(BlockSoil.getMoisture(stack, true, true));

        String phInfo = BlockSoil.getPH(stack, true, true);

        if (!phInfo.isEmpty()) {
            if (builder.length() > 0) {
                builder.append(", ");
            }

            builder.append(phInfo);
        }

        if (builder.length() > 0) {
            tooltip.add(Component.literal(builder.toString()));
        }

        if (noWeed) {
            tooltip.add(
                Component.literal(Translator.translateToLocal("botany.soil.weedkiller"))
                    .withStyle(ChatFormatting.GREEN)
            );
        }
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.literal(getDescriptionId(stack).trim());
    }
}