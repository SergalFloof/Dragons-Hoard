
package dragonshoard.forestry.arboriculture.blocks;

import java.util.Collection;
import java.util.Collections;

import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;

import dragonshoard.forestry.api.arboriculture.IWoodType;
import dragonshoard.forestry.api.arboriculture.WoodBlockKind;
import dragonshoard.forestry.arboriculture.IWoodTyped;

public class BlockForestryStairs<T extends Enum<T> & IWoodType>
        extends StairBlock implements IWoodTyped {

    private final boolean fireproof;
    private final T woodType;

    public BlockForestryStairs(boolean fireproof, BlockState modelState, T woodType) {
        super(
            modelState,
            BlockBehaviour.Properties.of()
                .mapColor(MapColor.WOOD)
                .strength(woodType.getHardness(), 5.0F)
                .sound(SoundType.WOOD)
        );

        this.fireproof = fireproof;
        this.woodType = woodType;
    }

    @Override
    public boolean isFireproof() {
        return fireproof;
    }

    @Override
    public WoodBlockKind getBlockKind() {
        return WoodBlockKind.STAIRS;
    }

    @Override
    public T getWoodType(int meta) {
        return woodType;
    }

    @Override
    public Collection<T> getWoodTypes() {
        return Collections.singleton(woodType);
    }

    @Override
    public int getFlammability(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            Direction direction) {
        return fireproof ? 0 : 20;
    }

    @Override
    public int getFireSpreadSpeed(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            Direction direction) {
        return fireproof ? 0 : 5;
    }
}
