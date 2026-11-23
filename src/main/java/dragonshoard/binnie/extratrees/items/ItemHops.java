
package dragonshoard.binnie.extratrees.items;

import dragonshoard.binnie.extratrees.blocks.BlockHops;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraftforge.common.IPlantable;
import net.minecraftforge.common.PlantType;

public class ItemHops extends Item implements IPlantable {

    private final BlockHops crops;

    public ItemHops(BlockHops crops) {
        super(new Item.Properties());
        this.crops = crops;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos soilPos = context.getClickedPos();
        Direction direction = context.getClickedFace();

        if (direction != Direction.UP) {
            return InteractionResult.FAIL;
        }

        BlockState soilState = level.getBlockState(soilPos);
        BlockPos lowerPos = soilPos.above();
        BlockPos upperPos = lowerPos.above();

        if (!context.getPlayer().mayUseItemAt(lowerPos, direction,
                context.getItemInHand())) {
            return InteractionResult.FAIL;
        }

        if (!soilState.canSustainPlant(
                level,
                soilPos,
                Direction.UP,
                this
        )) {
            return InteractionResult.FAIL;
        }

        if (!level.isEmptyBlock(lowerPos)
                || !level.isEmptyBlock(upperPos)) {
            return InteractionResult.FAIL;
        }

        if (!level.isClientSide) {
            BlockState lowerState = crops.defaultBlockState()
                    .setValue(BlockHops.HALF, BlockHops.HopsHalf.DOWN);

            BlockState upperState = crops.defaultBlockState()
                    .setValue(BlockHops.HALF, BlockHops.HopsHalf.UP);

            if (!level.setBlock(lowerPos, lowerState, 11)) {
                return InteractionResult.FAIL;
            }

            if (!level.setBlock(upperPos, upperState, 11)) {
                level.removeBlock(lowerPos, false);
                return InteractionResult.FAIL;
            }

            SoundType sound = lowerState.getSoundType(
                    level,
                    lowerPos,
                    context.getPlayer()
            );

            level.playSound(
                    null,
                    lowerPos,
                    sound.getPlaceSound(),
                    SoundSource.BLOCKS,
                    (sound.getVolume() + 1.0F) / 2.0F,
                    sound.getPitch() * 0.8F
            );

            context.getItemInHand().shrink(1);
        }

        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public PlantType getPlantType(BlockGetter world, BlockPos pos) {
        return PlantType.CROP;
    }

    @Override
    public BlockState getPlant(BlockGetter world, BlockPos pos) {
        return crops.defaultBlockState();
    }

    @Override
    public Component getName(
            net.minecraft.world.item.ItemStack stack
    ) {
        return Component.translatable("extratrees.item.hops.name");
    }
}
