
package dragonshoard.arboretum.core.worldgen;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;

public abstract class WorldGenBase {

    public final boolean generate(
            WorldGenLevel world,
            RandomSource random,
            BlockPos pos) {

        return generate(world, random, pos, false);
    }

    /**
     * Level-based generation hook used by Forestry's tree generators.
     * Keep this separate from the WorldGenLevel entry point because the
     * arboriculture generators need full Level access.
     */
    public boolean generate(
            Level world,
            RandomSource random,
            BlockPos pos,
            boolean forced) {

        return false;
    }

    public boolean generate(
            WorldGenLevel world,
            RandomSource random,
            BlockPos pos,
            boolean forced) {

        return false;
    }
}
