package dragonshoard.forestry.core.items;

import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import dragonshoard.core.world.CoreBlockEntityUtil;
import dragonshoard.forestry.core.blocks.IBlockRotatable;
import dragonshoard.forestry.core.blocks.IBlockWithMeta;
import dragonshoard.forestry.core.tiles.TileForestry;
import dragonshoard.forestry.core.utils.ItemTooltipUtil;

public class ItemBlockForestry<B extends Block> extends BlockItem {

    public ItemBlockForestry(B block) {
        super(block, new Item.Properties().stacksTo(64));
    }

    @SuppressWarnings("unchecked")
    @Override
    public B getBlock() {
        return (B) super.getBlock();
    }

    @Override
    public Component getName(ItemStack stack) {
        Block block = getBlock();

        if (block instanceof IBlockWithMeta blockMeta) {
            int meta = stack.getDamageValue();
            String name = blockMeta.getNameFromMeta(meta);

            return Component.translatable(
                    block.getDescriptionId() + "." + name
            );
        }

        return super.getName(stack);
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            @Nullable Level level,
            List<Component> tooltip,
            TooltipFlag flag
    ) {
        super.appendHoverText(stack, level, tooltip, flag);
        ItemTooltipUtil.addInformation(stack, level, tooltip, flag);
    }

    @Override
    public boolean placeBlock(BlockPlaceContext context, BlockState state) {
        boolean placed = super.placeBlock(context, state);

        if (!placed) {
            return false;
        }

        Level level = context.getLevel();

        if (!level.isClientSide) {
            if (getBlock() instanceof IBlockRotatable rotatable) {
                Player player = context.getPlayer();

                if (player != null) {
                    rotatable.rotateAfterPlacement(
                            player,
                            level,
                            context.getClickedPos(),
                            context.getClickedFace()
                    );
                }
            }
        }

        return true;
    }

    @Override
    protected boolean updateCustomBlockEntityTag(
            BlockPos pos,
            Level level,
            Player player,
            ItemStack stack,
            BlockState state
    ) {
        boolean updated = super.updateCustomBlockEntityTag(
                pos,
                level,
                player,
                stack,
                state
        );

        if (stack.getItem() instanceof ItemBlockNBT && stack.hasTag()) {
            TileForestry tile = CoreBlockEntityUtil.getTile(
                    level,
                    pos,
                    TileForestry.class
            );

            if (tile != null) {
                tile.load(stack.getTag());
                tile.setChanged();
                updated = true;
            }
        }

        return updated;
    }
}