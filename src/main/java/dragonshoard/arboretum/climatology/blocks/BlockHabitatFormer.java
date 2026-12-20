
package dragonshoard.arboretum.climatology.blocks;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import dragonshoard.arboretum.climatology.tiles.TileHabitatFormer;
import dragonshoard.arboretum.core.blocks.BlockBase;
import dragonshoard.arboretum.core.render.ParticleRender;
import dragonshoard.core.client.render.IColoredBlock;
import dragonshoard.core.world.CoreBlockEntityUtil;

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
        		CoreBlockEntityUtil.getTile(level, pos, TileHabitatFormer.class);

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
        		CoreBlockEntityUtil.getTile(world, pos, TileHabitatFormer.class);

        if (former != null) {
            return former.getTemperature().color;
        }

        return 0x912237;
    }
}
