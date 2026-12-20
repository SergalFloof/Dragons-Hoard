package dragonshoard.arboretum.botany.genetics.allele;

import net.minecraft.world.level.Level;

import java.util.Locale;

import dragonshoard.arboretum.api.botany.genetics.IAlleleFlowerEffect;
import dragonshoard.arboretum.api.botany.genetics.IFlowerGenome;
import dragonshoard.arboretum.api.genetics.IEffectData;
import dragonshoard.arboretum.core.config.Constants;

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