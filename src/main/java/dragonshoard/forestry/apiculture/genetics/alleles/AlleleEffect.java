package dragonshoard.forestry.apiculture.genetics.alleles;

import java.util.List;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import dragonshoard.forestry.api.apiculture.BeeManager;
import dragonshoard.forestry.api.apiculture.IAlleleBeeEffect;
import dragonshoard.forestry.api.apiculture.IBeeGenome;
import dragonshoard.forestry.api.apiculture.IBeeHousing;
import dragonshoard.forestry.api.apiculture.IBeeModifier;
import dragonshoard.forestry.api.apiculture.IBeekeepingLogic;
import dragonshoard.forestry.api.genetics.IEffectData;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.genetics.alleles.AlleleCategorized;
import dragonshoard.forestry.core.render.ParticleRender;
import dragonshoard.forestry.core.utils.VectUtil;

public abstract class AlleleEffect extends AlleleCategorized implements IAlleleBeeEffect {

    protected AlleleEffect(String valueName, boolean isDominant) {
        super(Constants.MOD_ID, "effect", valueName, isDominant);
    }

    @Override
    public IEffectData validateStorage(IEffectData storedData) {
        return storedData;
    }

    @Override
    public boolean isCombinable() {
        return false;
    }

    @Override
    public IEffectData doEffect(
            IBeeGenome genome,
            IEffectData storedData,
            IBeeHousing housing) {
        return storedData;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public IEffectData doFX(
            IBeeGenome genome,
            IEffectData storedData,
            IBeeHousing housing) {

        IBeekeepingLogic beekeepingLogic = housing.getBeekeepingLogic();
        List<BlockPos> flowerPositions = beekeepingLogic.getFlowerPositions();

        ParticleRender.addBeeHiveFX(housing, genome, flowerPositions);
        return storedData;
    }

    public static Vec3i getModifiedArea(
            IBeeGenome genome,
            IBeeHousing housing) {

        IBeeModifier beeModifier =
                BeeManager.beeRoot.createBeeHousingModifier(housing);

        float territoryModifier =
                beeModifier.getTerritoryModifier(genome, 1.0F);

        Vec3i area = VectUtil.scale(
                genome.getTerritory(), territoryModifier);

        int x = Math.max(1, area.getX());
        int y = Math.max(1, area.getY());
        int z = Math.max(1, area.getZ());

        return new Vec3i(x, y, z);
    }

    public static AABB getBounding(
            IBeeGenome genome,
            IBeeHousing housing) {

        IBeeModifier beeModifier =
                BeeManager.beeRoot.createBeeHousingModifier(housing);

        float territoryModifier =
                beeModifier.getTerritoryModifier(genome, 1.0F);

        Vec3i area = VectUtil.scale(
                genome.getTerritory(), territoryModifier);

        Vec3i offset = VectUtil.scale(area, -0.5F);

        BlockPos min = housing.getCoordinates().offset(offset);
        BlockPos max = min.offset(area);

        return new AABB(
                min.getX(), min.getY(), min.getZ(),
                max.getX(), max.getY(), max.getZ());
    }

    public static <T extends Entity> List<T> getEntitiesInRange(
            IBeeGenome genome,
            IBeeHousing housing,
            Class<T> entityClass) {

        AABB boundingBox = getBounding(genome, housing);

        return housing.getWorldObj().getEntitiesOfClass(
                entityClass, boundingBox);
    }
}
