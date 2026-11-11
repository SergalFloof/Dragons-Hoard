package dragonshoard.forestry.core.utils;

import javax.annotation.Nullable;

import dragonshoard.forestry.api.core.ForestryAPI;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;

public abstract class EntityUtil {

    @Nullable
    public static <E extends Mob> E spawnEntity(
            Level world,
            EntityType<E> entityType,
            double x,
            double y,
            double z) {

        E entity = entityType.create(world);

        if (entity == null) {
            return null;
        }

        return spawnEntity(world, entity, x, y, z);
    }

    public static <E extends Mob> E spawnEntity(
            Level world,
            E living,
            double x,
            double y,
            double z) {

        float yaw = Mth.wrapDegrees(world.random.nextFloat() * 360.0F);

        living.moveTo(x, y, z, yaw, 0.0F);
        living.setYHeadRot(yaw);
        living.setYBodyRot(yaw);

        if (world instanceof ServerLevel serverLevel) {
            BlockPos pos = BlockPos.containing(x, y, z);

            living.finalizeSpawn(
                    serverLevel,
                    world.getCurrentDifficultyAt(pos),
                    MobSpawnType.EVENT,
                    null,
                    null
            );
        }

        world.addFreshEntity(living);

        return living;
    }
}
