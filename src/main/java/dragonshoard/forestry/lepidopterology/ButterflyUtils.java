
package dragonshoard.forestry.lepidopterology;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

import dragonshoard.forestry.api.lepidopterology.ButterflyManager;
import dragonshoard.forestry.api.lepidopterology.IButterfly;
import dragonshoard.forestry.core.utils.Log;
import dragonshoard.forestry.lepidopterology.entities.EntityButterfly;

public class ButterflyUtils {

    static boolean attemptButterflySpawn(
            Level level,
            IButterfly butterfly,
            BlockPos pos
    ) {
        LivingEntity entity = (LivingEntity)
                ButterflyManager.butterflyRoot.spawnButterflyInWorld(
                        level,
                        butterfly.copy(),
                        pos.getX(),
                        pos.getY() + 0.1D,
                        pos.getZ()
                );

        Log.trace(
                "Spawned a butterfly '{}' at {}/{}/{}.",
                butterfly.getDisplayName(),
                pos.getX(),
                pos.getY(),
                pos.getZ()
        );

        return entity != null;
    }

    public static boolean spawnButterfly(
            IButterfly butterfly,
            Level level,
            BlockPos pos
    ) {
        if (level.getEntitiesOfClass(
                EntityButterfly.class,
                level.getWorldBorder().getCollisionShape().bounds()
        ).size() > ModuleLepidopterology.spawnConstraint) {
            return false;
        }

        if (!butterfly.canSpawn(
                level,
                pos.getX(),
                pos.getY(),
                pos.getZ()
        )) {
            return false;
        }

        if (level.isEmptyBlock(pos)) {
            return attemptButterflySpawn(level, butterfly, pos);
        }

        return false;
    }

    public static boolean spawnButterflyWithoutCheck(
            IButterfly butterfly,
            Level level,
            BlockPos pos
    ) {
        if (level.getEntitiesOfClass(
                EntityButterfly.class,
                level.getWorldBorder().getCollisionShape().bounds()
        ).size() > ModuleLepidopterology.spawnConstraint) {
            return false;
        }

        if (level.isEmptyBlock(pos)) {
            return attemptButterflySpawn(level, butterfly, pos);
        }

        return false;
    }
}
