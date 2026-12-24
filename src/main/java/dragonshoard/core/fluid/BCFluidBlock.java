package dragonshoard.core.fluid;

import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.phys.Vec3;

public class BCFluidBlock extends LiquidBlock {

    private final BCFluid fluidType;
    private boolean sticky = false;

    public BCFluidBlock(
            Supplier<? extends FlowingFluid> fluid,
            BCFluid fluidType
    ) {
        super(
                fluid,
                Properties.of()
                        .mapColor(fluidType.getMapColour())
                        .replaceable()
                        .noCollission()
                        .strength(100.0F)
                        .noLootTable()
                        .lightLevel(state -> fluidType.getLightOpacity())
        );

        this.fluidType = fluidType;
    }

    @Override
    public int getFlammability(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            Direction direction
    ) {
        return fluidType.isFlammable() ? 200 : 0;
    }

    @Override
    public int getFireSpreadSpeed(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            Direction direction
    ) {
        return fluidType.isFlammable() ? 200 : 0;
    }

    @Override
    public void entityInside(
            BlockState state,
            Level level,
            BlockPos pos,
            Entity entity
    ) {
        super.entityInside(state, level, pos, entity);

        if (sticky) {
            entity.makeStuckInBlock(state, new Vec3(0.25D, 0.05D, 0.25D));
        }
    }

    public void setSticky(boolean sticky) {
        this.sticky = sticky;
    }

    public BCFluid getFluidType() {
        return fluidType;
    }
}