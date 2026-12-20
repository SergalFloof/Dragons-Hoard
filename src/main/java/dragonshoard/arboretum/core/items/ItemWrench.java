
package dragonshoard.arboretum.core.items;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;

public class ItemWrench extends ItemForestry {

	public ItemWrench() {
		super(new Item.Properties());
	}



	@Override
	public InteractionResult useOn(UseOnContext context) {
		BlockPos pos = context.getClickedPos();
		Level level = context.getLevel();
		BlockState state = level.getBlockState(pos);

		BlockState rotatedState = state.getBlock().rotate(
				state,
				level,
				pos,
				Rotation.CLOCKWISE_90
				);

		if (rotatedState != state) {
			if (!level.isClientSide) {
				level.setBlock(pos, rotatedState, 3);

				if (context.getPlayer() != null) {
					context.getPlayer().swing(context.getHand());
				}
			}

			return InteractionResult.SUCCESS;
		}

		return InteractionResult.FAIL;
	}


}

