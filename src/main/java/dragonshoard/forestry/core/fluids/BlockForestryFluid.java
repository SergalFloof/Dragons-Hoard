package dragonshoard.forestry.core.fluids;

import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.FlowingFluid;

public class BlockForestryFluid extends LiquidBlock {
    private final boolean flammable;
    private final int flammability;

    public BlockForestryFluid(
        Supplier<? extends FlowingFluid> fluid,
        BlockBehaviour.Properties properties,
        boolean flammable,
        int flammability
    ) {
        super(fluid, properties);
        this.flammable = flammable;
        this.flammability = flammability;
    }

    public boolean isForestryFlammable() {
        return flammable;
    }

    public int getForestryFlammability() {
        return flammability;
    }

    @Override
    public void neighborChanged(
        net.minecraft.world.level.block.state.BlockState state,
        Level level,
        BlockPos pos,
        net.minecraft.world.level.block.Block neighborBlock,
        BlockPos neighborPos,
        boolean movedByPiston
    ) {
        super.neighborChanged(
            state, level, pos, neighborBlock, neighborPos, movedByPiston
        );

        // Legacy fire-spread and explosion behavior will be migrated here
        // after the target branch's fire and tick handling is wired up.
    }
}
