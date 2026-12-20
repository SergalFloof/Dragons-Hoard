package dragonshoard.arboretum.core.fluids;

import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;

public class AlcoholEffect {

    public static void makeDrunk(final Player player, final float strength) {
        MobEffectInstance potionEffect = player.getEffect(MobEffects.CONFUSION);

        final int existingStrength = potionEffect != null ? potionEffect.getAmplifier() : 0;
        final int existingTime = potionEffect != null ? potionEffect.getDuration() : 0;

        int time = (int) (100.0 * Math.sqrt(strength)) + existingTime;
        final float intensity = 0.1f * strength + existingStrength + existingTime / 500;

        if (time < 5) {
            time = 5;
        }

        float slowIntense = (intensity - 10.0f) / 4.0f;
        if (slowIntense < 0.0f) {
            slowIntense = 0.0f;
        }

        float blindIntense = (intensity - 25.0f) / 2.0f;
        if (blindIntense < 0.0f) {
            blindIntense = 0.0f;
        }

        player.addEffect(new MobEffectInstance(
                MobEffects.CONFUSION, time, (int) intensity, false, true
        ));

        if (slowIntense > 0.0f) {
            player.addEffect(new MobEffectInstance(
                    MobEffects.MOVEMENT_SLOWDOWN, time, (int) slowIntense, false, true
            ));
        }

        if (blindIntense > 0.0f) {
            player.addEffect(new MobEffectInstance(
                    MobEffects.BLINDNESS, time, (int) blindIntense, false, true
            ));
        }
    }
}