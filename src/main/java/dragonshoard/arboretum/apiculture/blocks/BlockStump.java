
package dragonshoard.arboretum.apiculture.blocks;

import dragonshoard.arboretum.apiculture.ModuleApiculture;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.registration.BlockRegistration;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.TorchBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class BlockStump extends TorchBlock {

    public BlockStump() {
        super(
                BlockBehaviour.Properties.of()
                        .strength(0.0F)
                        .noCollission()
                        .instabreak()
                        .sound(net.minecraft.world.level.block.SoundType.WOOD),
                ParticleTypes.FLAME
        );
    }

    @Override
    public InteractionResult use(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hit
    ) {
        ItemStack heldItem = player.getItemInHand(hand);

        if (!BlockCandle.lightingItems.contains(heldItem.getItem())) {
            return InteractionResult.PASS;
        }

        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }

        BlockState candleState = BlockRegistration.CANDLE.get()
                .defaultBlockState()
                .setValue(BlockCandle.STATE, BlockCandle.State.ON);
        boolean changed = level.setBlock(
                pos,
                candleState,
                Constants.FLAG_BLOCK_SYNC
        );

        return changed ? InteractionResult.CONSUME : InteractionResult.PASS;
    }
}
