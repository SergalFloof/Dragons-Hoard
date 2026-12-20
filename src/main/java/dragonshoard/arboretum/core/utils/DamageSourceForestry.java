package dragonshoard.arboretum.core.utils;

import dragonshoard.arboretum.apiculture.ModuleApiculture;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;

public class DamageSourceForestry extends DamageSource {

    private final String damageType;

    public DamageSourceForestry(Holder<DamageType> damageType) {
        super(damageType);
        this.damageType = getMsgId();

        if (ModuleApiculture.hiveDamagePierceArmor) {
            // Armor bypass is determined by the DamageType tags in 1.20.1.
            // Configure this damage type with the bypasses_armor tag.
        }
    }

    @Override
    public Component getLocalizedDeathMessage(LivingEntity living) {
        LivingEntity other = living.getKillCredit();

        String baseKey = "death." + this.damageType;

        if (other != null) {
            return Component.translatable(
                    baseKey + ".player",
                    living.getDisplayName(),
                    other.getDisplayName()
            );
        }

        return Component.translatable(
                baseKey,
                living.getDisplayName()
        );
    }
}
