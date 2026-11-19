
package dragonshoard.forestry.farming.items;

import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

import dragonshoard.forestry.core.utils.ItemTooltipUtil;
import dragonshoard.forestry.core.utils.Translator;
import dragonshoard.forestry.farming.blocks.BlockFarm;
import dragonshoard.forestry.farming.models.EnumFarmBlockTexture;

public class ItemBlockFarm extends BlockItem {

    public ItemBlockFarm(Block block) {
        super(block, new Item.Properties().stacksTo(64));
    }

    @Override
    @Nullable
    protected BlockState getPlacementState(BlockPlaceContext context) {
        BlockState state = super.getPlacementState(context);
        if (state == null) {
            return null;
        }

        // The old metadata-based block item selected its block variant from
        // the item damage value. In 1.20.1, BlockItem does not do that for us.
        return state.setValue(
                BlockFarm.META,
                BlockFarm.getTypeFromIndex(
                        getLegacyBlockType(context.getItemInHand())
                )
        );
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            @Nullable Level level,
            List<Component> tooltip,
            TooltipFlag flag) {

        if (Screen.hasShiftDown()) {
            tooltip.add(Component.translatable("block.dragonshoard.forestry.ffarm.tooltip"));

            if (!stack.hasTag()) {
                return;
            }

            EnumFarmBlockTexture texture =
                    EnumFarmBlockTexture.getFromCompound(stack.getTag());

            tooltip.add(
                    Component.translatable("block.dragonshoard.forestry.ffarm.material.tooltip")
                            .append(Component.literal(texture.getName())
                                    .withStyle(
                                            texture.getFormatting(),
                                            ChatFormatting.ITALIC
                                    ))
            );
        } else {
            ItemTooltipUtil.addShiftInformation(
                    stack,
                    level,
                    tooltip,
                    flag
            );
        }
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable(
                getBlock().getDescriptionId()
                        + "."
                        + getLegacyBlockType(stack)
        );
    }

    /**
     * Farm block variants use the legacy Damage tag on a non-damageable
     * BlockItem. ItemStack#getDamageValue() therefore returns zero.
     */
    private static int getLegacyBlockType(ItemStack stack) {
        return stack.hasTag()
                ? stack.getTag().getInt("Damage")
                : 0;
    }
}
