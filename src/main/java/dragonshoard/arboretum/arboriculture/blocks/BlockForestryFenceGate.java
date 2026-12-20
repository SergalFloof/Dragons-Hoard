
package dragonshoard.arboretum.arboriculture.blocks;

import java.util.Collection;
import java.util.Collections;

import dragonshoard.arboretum.api.arboriculture.IWoodType;
import dragonshoard.arboretum.api.arboriculture.WoodBlockKind;
import dragonshoard.arboretum.arboriculture.IWoodTyped;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.block.state.properties.WoodType;

public class BlockForestryFenceGate<T extends Enum<T> & IWoodType>
        extends FenceGateBlock implements IWoodTyped {

    private final boolean fireproof;
    private final T woodType;

    public BlockForestryFenceGate(boolean fireproof, T woodType) {
    	super(
    		    BlockBehaviour.Properties.of()
    		        .mapColor(MapColor.WOOD)
    		        .strength(woodType.getHardness(), 5.0F)
    		        .sound(SoundType.WOOD),
    		    WoodType.OAK
    		);

        this.fireproof = fireproof;
        this.woodType = woodType;
    }

    @Override
    public boolean isFireproof() {
        return fireproof;
    }

    @Override
    public int getFlammability(
            net.minecraft.world.level.block.state.BlockState state,
            BlockGetter level,
            BlockPos pos,
            Direction direction) {
        return fireproof ? 0 : 20;
    }

    @Override
    public int getFireSpreadSpeed(
            net.minecraft.world.level.block.state.BlockState state,
            BlockGetter level,
            BlockPos pos,
            Direction direction) {
        return fireproof ? 0 : 5;
    }

    @Override
    public WoodBlockKind getBlockKind() {
        return WoodBlockKind.FENCE_GATE;
    }

    @Override
    public T getWoodType(int meta) {
        return woodType;
    }

    @Override
    public Collection<T> getWoodTypes() {
        return Collections.singleton(woodType);
    }
}
