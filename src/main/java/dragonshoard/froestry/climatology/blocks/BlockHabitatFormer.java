
package forestry.climatology.blocks;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import forestry.api.core.EnumTemperature;
import forestry.climatology.tiles.TileHabitatFormer;
import forestry.core.blocks.BlockBase;
import forestry.core.blocks.IColoredBlock;
import forestry.core.render.ParticleRender;
import forestry.core.tiles.TileUtil;

public class BlockHabitatFormer extends BlockBase<BlockTypeClimatology>
        implements IColoredBlock {

    public BlockHabitatFormer() {
        super(
                BlockTypeClimatology.HABITAT_FORMER,
                BlockBehaviour.Properties.of()
                        .strength(1.0F)
                        .requiresCorrectToolForDrops()
                        .noOcclusion()
        );
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void animateTick(
            BlockState state,
            Level level,
            BlockPos pos,
            RandomSource random) {

        TileHabitatFormer former =
                TileUtil.getTile(level, pos, TileHabitatFormer.class);

        if (former != null) {
            ParticleRender.addClimateParticles(
                    level,
                    pos,
                    random,
                    former.getTemperature(),
                    former.getHumidity()
            );
        }
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public int colorMultiplier(
            BlockState state,
            @Nullable BlockAndTintGetter world,
            @Nullable BlockPos pos,
            int tintIndex) {

        if (world == null || pos == null) {
            return 0x912237;
        }

        TileHabitatFormer former =
                TileUtil.getTile(world, pos, TileHabitatFormer.class);

        if (former != null) {
            return former.getTemperature().color;
        }

        return 0x912237;
    }
}
