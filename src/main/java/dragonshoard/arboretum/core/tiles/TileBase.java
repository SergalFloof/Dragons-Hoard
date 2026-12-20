
package dragonshoard.arboretum.core.tiles;

import javax.annotation.Nonnull;

import dragonshoard.arboretum.core.blocks.BlockBase;
import dragonshoard.arboretum.core.gui.GuiHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public abstract class TileBase extends TileForestry {

	public void openGui(Player player, ItemStack heldItem) {
	    if (player.level().isClientSide) {
	        return;
	    }

	    if (!(player instanceof net.minecraft.server.level.ServerPlayer serverPlayer)) {
	        return;
	    }

	    net.minecraftforge.network.NetworkHooks.openScreen(
	            serverPlayer,
	            new net.minecraft.world.MenuProvider() {
	                @Override
	                public net.minecraft.network.chat.Component getDisplayName() {
	                    return TileBase.this.getBlockState().getBlock().getName();
	                }

	                @Override
	                public net.minecraft.world.inventory.AbstractContainerMenu createMenu(
	                        int containerId,
	                        net.minecraft.world.entity.player.Inventory inventory,
	                        Player menuPlayer
	                ) {
	                    return getContainer(menuPlayer, containerId, 0);
	                }
	            },
	            buffer -> {
	                buffer.writeBlockPos(getBlockPos());
	                buffer.writeVarInt(0);
	            }
	    );
	}

    @Override
    public String getUnlocalizedTitle() {
        Block block = getBlockState().getBlock();

        if (block instanceof BlockBase<?>) {
            return block.getDescriptionId() + ".name";
        }

        return super.getUnlocalizedTitle();
    }

    @Override
    public boolean triggerEvent(int id, int type) {
        return super.triggerEvent(id, type);
    }

    @Nonnull
    public Direction getFacing() {
        Level level = getLevel();

        if (level == null) {
            return Direction.DOWN;
        }

        BlockPos pos = getBlockPos();
        BlockState state = level.getBlockState(pos);

        // Handle corrupted saves or a block entity left behind by another block.
        if (!(state.getBlock() instanceof BlockBase<?>)) {
            return Direction.DOWN;
        }

        return state.getValue(BlockBase.FACING);
    }
    protected TileBase(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }
}