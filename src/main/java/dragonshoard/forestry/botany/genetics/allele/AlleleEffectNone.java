package dragonshoard.forestry.botany.genetics.allele;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.api.botany.genetics.IAlleleFlowerEffect;
import dragonshoard.forestry.api.botany.genetics.IFlowerGenome;
import dragonshoard.forestry.api.genetics.IEffectData;

import net.minecraft.world.level.Level;

import java.util.Locale;

public class AlleleEffectNone implements IAlleleFlowerEffect {

    @Override
    public boolean isCombinable() {
        return true;
    }

    @Override
    public IEffectData validateStorage(IEffectData storedData) {
        return storedData;
    }

    @Override
    public String getUID() {
        return String.format(
            "%s.flowers.effect.%s.name",
            Constants.BOTANY_MOD_ID,
            getName().toLowerCase(Locale.ROOT)
        );
    }

    @Override
    public boolean isDominant() {
        return false;
    }

    @Override
    @SuppressWarnings("deprecation")
    public String getName() {
        return "None";
    }

    @Override
    public IEffectData doEffect(
        IFlowerGenome genome,
        IEffectData effect,
        Level level,
        int x,
        int y,
        int z
    ) {
        return effect;
    }

    @Override
    public String getUnlocalizedName() {
        return getUID();
    }
}