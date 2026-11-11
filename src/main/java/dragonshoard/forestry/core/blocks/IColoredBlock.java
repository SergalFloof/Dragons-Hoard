
package dragonshoard.forestry.core.blocks;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public interface IColoredBlock {

    @OnlyIn(Dist.CLIENT)
    int colorMultiplier(
            BlockState state,
            @Nullable BlockAndTintGetter world,
            @Nullable BlockPos pos,
            int tintIndex);
}
