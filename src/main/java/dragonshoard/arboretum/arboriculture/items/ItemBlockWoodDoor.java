
package dragonshoard.arboretum.arboriculture.items;

import dragonshoard.arboretum.arboriculture.blocks.BlockArbDoor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.sounds.SoundSource;

public class ItemBlockWoodDoor extends ItemBlockWood<BlockArbDoor> {

    public ItemBlockWoodDoor(BlockArbDoor block) {
        super(block);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Direction clickedFace = context.getClickedFace();

        if (clickedFace != Direction.UP) {
            return InteractionResult.FAIL;
        }

        Level level = context.getLevel();
        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();
        BlockPos pos = context.getClickedPos();

        BlockState clickedState = level.getBlockState(pos);

        if (!clickedState.canBeReplaced()) {
            pos = pos.relative(clickedFace);
        }

        if (player == null
                || !player.mayUseItemAt(pos, clickedFace, stack)) {
            return InteractionResult.FAIL;
        }

        BlockState lowerState = getBlock().defaultBlockState();

        if (!lowerState.canSurvive(level, pos)
                || !level.isEmptyBlock(pos.above())) {
            return InteractionResult.FAIL;
        }

        Direction facing = Direction.fromYRot(player.getYRot());

        double hitX = context.getClickLocation().x - pos.getX();
        double hitZ = context.getClickLocation().z - pos.getZ();

        int xOffset = facing.getStepX();
        int zOffset = facing.getStepZ();

        boolean rightHinge =
                xOffset < 0 && hitZ < 0.5D
                || xOffset > 0 && hitZ > 0.5D
                || zOffset < 0 && hitX > 0.5D
                || zOffset > 0 && hitX < 0.5D;

        lowerState = lowerState
                .setValue(DoorBlock.FACING, facing)
                .setValue(
                        DoorBlock.HINGE,
                        rightHinge
                                ? DoorHingeSide.RIGHT
                                : DoorHingeSide.LEFT
                )
                .setValue(DoorBlock.HALF, DoubleBlockHalf.LOWER);

        BlockState upperState = lowerState.setValue(
                DoorBlock.HALF,
                DoubleBlockHalf.UPPER
        );

        level.setBlock(pos, lowerState, 11);
        level.setBlock(pos.above(), upperState, 11);
        level.gameEvent(player, GameEvent.BLOCK_PLACE, pos);

        SoundType sound = lowerState.getSoundType(level, pos, player);

        level.playSound(
                player,
                pos,
                sound.getPlaceSound(),
                SoundSource.BLOCKS,
                (sound.getVolume() + 1.0F) / 2.0F,
                sound.getPitch() * 0.8F
        );

        stack.shrink(1);

        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public int getBurnTime(ItemStack stack) {
        return getBlock().isFireproof() ? 0 : 200;
    }
}
