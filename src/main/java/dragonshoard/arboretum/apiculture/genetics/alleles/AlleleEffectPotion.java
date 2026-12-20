
package dragonshoard.arboretum.apiculture.genetics.alleles;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

import dragonshoard.arboretum.api.apiculture.BeeManager;
import dragonshoard.arboretum.api.apiculture.IBeeGenome;
import dragonshoard.arboretum.api.apiculture.IBeeHousing;
import dragonshoard.arboretum.api.genetics.IEffectData;
import dragonshoard.arboretum.core.render.ParticleRender;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class AlleleEffectPotion extends AlleleEffectThrottled {

    private final MobEffect potion;
    private final int potionFXColor;
    private final int duration;
    private final float chance;

    public AlleleEffectPotion(
            String name,
            boolean isDominant,
            MobEffect potion,
            int duration,
            int throttle,
            float chance
    ) {
        super(name, isDominant, throttle, true, false);

        this.potion = potion;
        this.duration = duration;
        this.chance = chance;

        Collection<MobEffectInstance> potionEffects =
                Collections.singleton(
                        new MobEffectInstance(potion, 1, 0)
                );

        this.potionFXColor = PotionUtils.getColor(potionEffects);
    }

    public AlleleEffectPotion(
            String name,
            boolean isDominant,
            MobEffect potion,
            int duration
    ) {
        this(name, isDominant, potion, duration, 200, 1.0F);
    }

    @Override
    public IEffectData doEffectThrottled(
            IBeeGenome genome,
            IEffectData storedData,
            IBeeHousing housing
    ) {
        Level level = housing.getWorldObj();

        List<LivingEntity> entities = getEntitiesInRange(
                genome,
                housing,
                LivingEntity.class
        );

        for (LivingEntity entity : entities) {
            if (level.getRandom().nextFloat() >= chance) {
                continue;
            }

            int effectDuration = duration;

            if (!potion.isBeneficial()) {
                // Apiarist armor reduces harmful potion effects.
                int armorCount = BeeManager.armorApiaristHelper.wearsItems(
                        entity,
                        getUID(),
                        true
                );

                if (armorCount >= 4) {
                    continue;
                } else if (armorCount == 3) {
                    effectDuration = duration / 4;
                } else if (armorCount == 2) {
                    effectDuration = duration / 2;
                } else if (armorCount == 1) {
                    effectDuration = duration * 3 / 4;
                }
            } else {
                // Positive effects are not applied to hostile mobs.
                if (entity instanceof Enemy) {
                    continue;
                }
            }

            entity.addEffect(
                    new MobEffectInstance(potion, effectDuration, 0)
            );
        }

        return storedData;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public IEffectData doFX(
            IBeeGenome genome,
            IEffectData storedData,
            IBeeHousing housing
    ) {
        Level level = housing.getWorldObj();

        if (level.getRandom().nextBoolean()) {
            super.doFX(genome, storedData, housing);
        } else {
            Vec3 beeFXCoordinates = housing.getBeeFXCoordinates();

            ParticleRender.addEntityPotionFX(
                    level,
                    beeFXCoordinates.x,
                    beeFXCoordinates.y + 0.5D,
                    beeFXCoordinates.z,
                    potionFXColor
            );
        }

        return storedData;
    }
}
