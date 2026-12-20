
package dragonshoard.arboretum.core.render;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import dragonshoard.arboretum.api.apiculture.IBeeGenome;
import dragonshoard.arboretum.api.apiculture.IBeeHousing;
import dragonshoard.arboretum.api.apiculture.IHiveTile;
import dragonshoard.arboretum.api.core.EnumHumidity;
import dragonshoard.arboretum.api.core.EnumTemperature;
import dragonshoard.arboretum.apiculture.entities.ParticleBeeExplore;
import dragonshoard.arboretum.apiculture.entities.ParticleBeeRoundTrip;
import dragonshoard.arboretum.apiculture.entities.ParticleBeeTargetEntity;
import dragonshoard.arboretum.apiculture.genetics.alleles.AlleleEffect;
import dragonshoard.arboretum.core.config.Config;
import dragonshoard.arboretum.core.entities.ParticleClimate;
import dragonshoard.arboretum.core.entities.ParticleHoneydust;
import dragonshoard.arboretum.core.entities.ParticleIgnition;
import dragonshoard.arboretum.core.entities.ParticleSmoke;
import dragonshoard.arboretum.core.entities.ParticleSnow;
import dragonshoard.core.util.VectUtil;

@OnlyIn(Dist.CLIENT)
public class ParticleRender {

    private ParticleRender() {
    }

    private static ClientLevel getClientLevel(Level level) {
        return level instanceof ClientLevel clientLevel ? clientLevel : null;
    }

    public static boolean shouldSpawnParticle(Level level) {
        if (!Config.enableParticleFX || level == null) {
            return false;
        }

        Minecraft minecraft = Minecraft.getInstance();
        int particleSetting = minecraft.options.particles().get().ordinal();

        if (particleSetting == 2) {
            return level.random.nextInt(10) == 0;
        } else if (particleSetting == 1) {
            return level.random.nextInt(3) != 0;
        }

        return true;
    }

    public static void addBeeHiveFX(
            IBeeHousing housing,
            IBeeGenome genome,
            List<BlockPos> flowerPositions) {

        Level level = housing.getWorldObj();

        if (level == null || !shouldSpawnParticle(level)) {
            return;
        }

        ClientLevel clientLevel = getClientLevel(level);

        if (clientLevel == null) {
            return;
        }

        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.level != clientLevel || minecraft.player == null) {
            return;
        }

        Vec3 particleStart = housing.getBeeFXCoordinates();

        BlockPos playerPosition = minecraft.player.blockPosition();
        double playerDistanceSq = playerPosition.distToCenterSqr(
                particleStart.x,
                particleStart.y,
                particleStart.z
        );

        if (level.random.nextInt(1024) < playerDistanceSq) {
            return;
        }

        int color = genome.getPrimary().getSpriteColour(0);
        int randomInt = level.random.nextInt(100);

        if (housing instanceof IHiveTile hiveTile) {
            if (hiveTile.isAngry() || randomInt >= 85) {
                List<LivingEntity> entitiesInRange =
                        AlleleEffect.getEntitiesInRange(
                                genome,
                                housing,
                                LivingEntity.class
                        );

                if (!entitiesInRange.isEmpty()) {
                    LivingEntity entity = entitiesInRange.get(
                            level.random.nextInt(entitiesInRange.size())
                    );

                    minecraft.particleEngine.add(
                            new ParticleBeeTargetEntity(
                                    clientLevel,
                                    particleStart.x,
                                    particleStart.y,
                                    particleStart.z,
                                    entity,
                                    color,
                                    ForestryParticleSprites.bee()
                            )
                    );

                    return;
                }
            }
        }

        if (randomInt < 75 && !flowerPositions.isEmpty()) {
            BlockPos destination = flowerPositions.get(
                    level.random.nextInt(flowerPositions.size())
            );

            minecraft.particleEngine.add(
                    new ParticleBeeRoundTrip(
                            clientLevel,
                            particleStart.x,
                            particleStart.y,
                            particleStart.z,
                            destination,
                            color,
                            ForestryParticleSprites.bee()
                    )
            );

        } else {
            Vec3i area = AlleleEffect.getModifiedArea(genome, housing);

            BlockPos offset = housing.getCoordinates().offset(
                    -area.getX() / 2,
                    -area.getY() / 4,
                    -area.getZ() / 2
            );

            BlockPos destination =
                    VectUtil.getRandomPositionInArea(level.random, area)
                            .offset(offset);

            minecraft.particleEngine.add(
                    new ParticleBeeExplore(
                            clientLevel,
                            particleStart.x,
                            particleStart.y,
                            particleStart.z,
                            destination,
                            color,
                            ForestryParticleSprites.bee()
                    )
            );
        }
    }

    public static void addEntityHoneyDustFX(
            Level level,
            double x,
            double y,
            double z) {

        if (!shouldSpawnParticle(level)) {
            return;
        }

        ClientLevel clientLevel = getClientLevel(level);

        if (clientLevel == null) {
            return;
        }

        Minecraft.getInstance().particleEngine.add(
                new ParticleHoneydust(
                        clientLevel,
                        x,
                        y,
                        z,
                        0.0D,
                        0.0D,
                        0.0D,
                        ForestryParticleSprites.generic()
                )
        );
    }

    public static void addClimateParticles(
            Level level,
            BlockPos pos,
            RandomSource random,
            EnumTemperature temperature,
            EnumHumidity humidity) {

        if (!shouldSpawnParticle(level) || random.nextFloat() < 0.75F) {
            return;
        }

        for (int i = 0; i < 3; i++) {
            Direction direction =
                    Direction.Plane.HORIZONTAL.getRandomDirection(random);

            int xOffset = direction.getStepX();
            int zOffset = direction.getStepZ();

            double x = pos.getX() + 0.5
                    + (xOffset * 8
                    + ((1 - Mth.abs(xOffset))
                    * (0.5 - random.nextFloat()) * 8)) / 16.0;

            double y = pos.getY()
                    + (0.75 + random.nextFloat() * 14.5) / 16.0;

            double z = pos.getZ() + 0.5
                    + (zOffset * 8
                    + ((1 - Mth.abs(zOffset))
                    * (0.5 - random.nextFloat()) * 8)) / 16.0;

            int color = random.nextBoolean()
                    ? temperature.color
                    : humidity.color;

            addEntityClimateParticle(level, x, y, z, color);
        }
    }

    public static void addEntityClimateParticle(
            Level level,
            double x,
            double y,
            double z,
            int color) {

        if (!shouldSpawnParticle(level)) {
            return;
        }

        ClientLevel clientLevel = getClientLevel(level);

        if (clientLevel == null) {
            return;
        }

        Minecraft.getInstance().particleEngine.add(
                new ParticleClimate(
                        clientLevel,
                        x,
                        y,
                        z,
                        color,
                        ForestryParticleSprites.generic()
                )
        );
    }

    public static void addTransformParticles(
            Level level,
            BlockPos pos,
            RandomSource random) {

        if (!shouldSpawnParticle(level) || random.nextFloat() < 0.65F) {
            return;
        }

        for (int i = 0; i < 3; i++) {
            Direction direction =
                    Direction.Plane.HORIZONTAL.getRandomDirection(random);

            int xOffset = direction.getStepX();
            int zOffset = direction.getStepZ();

            double x = pos.getX() + 0.5
                    + (xOffset * 8
                    + ((1 - Mth.abs(xOffset))
                    * (0.5 - random.nextFloat()) * 8)) / 16.0;

            double y = pos.getY()
                    + (0.75 + random.nextFloat() * 14.5) / 16.0;

            double z = pos.getZ() + 0.5
                    + (zOffset * 8
                    + ((1 - Mth.abs(zOffset))
                    * (0.5 - random.nextFloat()) * 8)) / 16.0;

            addEntityTransformParticle(level, x, y, z);
        }
    }

    public static void addEntityTransformParticle(
            Level level,
            double x,
            double y,
            double z) {

        if (!shouldSpawnParticle(level)) {
            return;
        }

        ClientLevel clientLevel = getClientLevel(level);

        if (clientLevel == null) {
            return;
        }

        Minecraft.getInstance().particleEngine.add(
                new ParticleClimate(
                        clientLevel,
                        x,
                        y,
                        z,
                        ForestryParticleSprites.generic()
                )
        );
    }

    public static void addEntityExplodeFX(
            Level level,
            double x,
            double y,
            double z) {

        if (!shouldSpawnParticle(level)) {
            return;
        }

        Minecraft.getInstance().particleEngine.createParticle(
                ParticleTypes.EXPLOSION,
                x,
                y,
                z,
                0,
                0,
                0
        );
    }

    public static void addEntitySnowFX(
            Level level,
            double x,
            double y,
            double z) {

        if (!shouldSpawnParticle(level)) {
            return;
        }

        ClientLevel clientLevel = getClientLevel(level);

        if (clientLevel == null) {
            return;
        }

        Minecraft.getInstance().particleEngine.add(
                new ParticleSnow(
                        clientLevel,
                        x + clientLevel.random.nextGaussian(),
                        y,
                        z + clientLevel.random.nextGaussian(),
                        ForestryParticleSprites.snow()
                )
        );
    }

    public static void addEntityIgnitionFX(
            Level level,
            double x,
            double y,
            double z) {

        if (!shouldSpawnParticle(level)) {
            return;
        }

        ClientLevel clientLevel = getClientLevel(level);

        if (clientLevel == null) {
            return;
        }

        Minecraft.getInstance().particleEngine.add(
                new ParticleIgnition(
                        clientLevel,
                        x,
                        y,
                        z,
                        ForestryParticleSprites.flame()
                )
        );
    }

    public static void addEntitySmokeFX(
            Level level,
            double x,
            double y,
            double z) {

        if (!shouldSpawnParticle(level)) {
            return;
        }

        ClientLevel clientLevel = getClientLevel(level);

        if (clientLevel == null) {
            return;
        }

        Minecraft.getInstance().particleEngine.add(
                new ParticleSmoke(
                        clientLevel,
                        x,
                        y,
                        z,
                        ForestryParticleSprites.smoke()
                )
        );
    }

    public static void addEntityPotionFX(
            Level level,
            double x,
            double y,
            double z,
            int color) {

        if (!shouldSpawnParticle(level)) {
            return;
        }

        float red = ((color >> 16) & 255) / 255.0F;
        float green = ((color >> 8) & 255) / 255.0F;
        float blue = (color & 255) / 255.0F;

        Minecraft.getInstance().particleEngine.createParticle(
                ParticleTypes.ENTITY_EFFECT,
                x,
                y,
                z,
                red,
                green,
                blue
        );
    }

    public static void addPortalFx(
            Level level,
            BlockPos pos,
            RandomSource random) {

        if (!shouldSpawnParticle(level)) {
            return;
        }

        int j = random.nextInt(2) * 2 - 1;
        int k = random.nextInt(2) * 2 - 1;

        double x = pos.getX() + 0.5D + 0.25D * j;
        double y = pos.getY() + random.nextFloat();
        double z = pos.getZ() + 0.5D + 0.25D * k;

        double xSpeed = random.nextFloat() * j;
        double ySpeed = (random.nextDouble() - 0.5D) * 0.125D;
        double zSpeed = random.nextFloat() * k;

        Minecraft.getInstance().particleEngine.createParticle(
                ParticleTypes.PORTAL,
                x,
                y,
                z,
                xSpeed,
                ySpeed,
                zSpeed
        );
    }

    public static void addEntityBiodustFX(
            Level level,
            double x,
            double y,
            double z) {

        if (!shouldSpawnParticle(level)) {
            return;
        }

        Minecraft.getInstance().particleEngine.createParticle(
                ParticleTypes.HAPPY_VILLAGER,
                x,
                y,
                z,
                0,
                0,
                0
        );
    }
}
