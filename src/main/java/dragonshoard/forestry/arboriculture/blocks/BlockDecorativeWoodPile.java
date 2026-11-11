package dragonshoard.forestry.arboriculture.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import dragonshoard.forestry.api.core.IItemModelRegister;
import dragonshoard.forestry.api.core.IModelManager;

public class BlockDecorativeWoodPile extends RotatedPillarBlock
        implements IItemModelRegister {

    public static final net.minecraft.world.level.block.state.properties.EnumProperty<Direction.Axis> AXIS =
            RotatedPillarBlock.AXIS;

    public BlockDecorativeWoodPile() {
        super(BlockBehaviour.Properties.of()
                .mapColor(net.minecraft.world.level.material.MapColor.WOOD)
                .strength(1.5F)
                .sound(SoundType.WOOD)
                .noOcclusion());
    }

    @Override
    public int getFireSpreadSpeed(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            Direction direction) {
        return 12;
    }

    @Override
    public int getFlammability(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            Direction direction) {
        return 25;
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void registerModel(Item item, IModelManager manager) {
        manager.registerItemModel(item, 0);
    }
}
