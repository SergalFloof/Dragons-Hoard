
package dragonshoard.arboretum.apiculture.genetics.alleles;

import java.util.List;

import dragonshoard.arboretum.api.apiculture.BeeManager;
import dragonshoard.arboretum.api.apiculture.IBeeGenome;
import dragonshoard.arboretum.api.apiculture.IBeeHousing;
import dragonshoard.arboretum.api.genetics.IEffectData;
import dragonshoard.arboretum.core.genetics.EffectData;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class AlleleEffectCreeper extends AlleleEffectThrottled {

    private static final int EXPLOSION_CHANCE = 50;
    private static final byte DEFAULT_FORCE = 12;
    private static final byte INDEX_EXPLOSION_TIMER = 1;
    private static final byte INDEX_EXPLOSION_FORCE = 2;

    public AlleleEffectCreeper() {
        super("creeper", true, 20, false, true);
    }

    @Override
    public IEffectData validateStorage(IEffectData storedData) {
        if (!(storedData instanceof EffectData effectData)
                || effectData.getIntSize() < 3) {
            return new EffectData(3, 0);
        }

        return storedData;
    }

    @Override
    public IEffectData doEffectThrottled(
            IBeeGenome genome,
            IEffectData storedData,
            IBeeHousing housing
    ) {
        Level level = housing.getWorldObj();
        BlockPos housingPos = housing.getCoordinates();

        // Continue an explosion sequence that has already been triggered.
        if (storedData.getInteger(INDEX_EXPLOSION_TIMER) > 0) {
            progressExplosion(storedData, level, housingPos);
            return storedData;
        }

        List<Player> players = getEntitiesInRange(
                genome,
                housing,
                Player.class
        );

        for (Player player : players) {
            int chance = EXPLOSION_CHANCE;
            storedData.setInteger(INDEX_EXPLOSION_FORCE, DEFAULT_FORCE);

            // Apiarist armor reduces the chance and force of an explosion.
            int armorCount = BeeManager.armorApiaristHelper.wearsItems(
                    player,
                    getUID(),
                    true
            );

            if (armorCount > 3) {
                continue;
            } else if (armorCount > 2) {
                chance = 5;
                storedData.setInteger(INDEX_EXPLOSION_FORCE, 6);
            } else if (armorCount > 1) {
                chance = 20;
                storedData.setInteger(INDEX_EXPLOSION_FORCE, 8);
            } else if (armorCount > 0) {
                chance = 35;
                storedData.setInteger(INDEX_EXPLOSION_FORCE, 10);
            }

            if (level.getRandom().nextInt(1000) >= chance) {
                continue;
            }

            float pitch = (1.0F
                    + (level.getRandom().nextFloat()
                    - level.getRandom().nextFloat()) * 0.2F) * 0.7F;

            level.playSound(
                    null,
                    housingPos,
                    SoundEvents.GENERIC_EXPLODE,
                    SoundSource.BLOCKS,
                    4.0F,
                    pitch
            );

            storedData.setInteger(INDEX_EXPLOSION_TIMER, 2);
        }

        return storedData;
    }

    private static void progressExplosion(
            IEffectData storedData,
            Level level,
            BlockPos pos
    ) {
        int explosionTimer =
                storedData.getInteger(INDEX_EXPLOSION_TIMER) - 1;

        storedData.setInteger(INDEX_EXPLOSION_TIMER, explosionTimer);

        if (explosionTimer > 0) {
            return;
        }

        level.explode(
                null,
                pos.getX(),
                pos.getY(),
                pos.getZ(),
                storedData.getInteger(INDEX_EXPLOSION_FORCE),
                false,
                Level.ExplosionInteraction.NONE
        );
    }
}
