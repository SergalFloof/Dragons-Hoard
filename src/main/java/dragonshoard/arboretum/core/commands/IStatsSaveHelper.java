package dragonshoard.arboretum.core.commands;

import java.util.Collection;

import net.minecraft.world.level.Level;

import com.mojang.authlib.GameProfile;

import dragonshoard.arboretum.api.genetics.IAlleleSpecies;
import dragonshoard.arboretum.api.genetics.IBreedingTracker;

public interface IStatsSaveHelper {

    String getUnlocalizedSaveStatsString();

    void addExtraInfo(
            Collection<String> statistics,
            IBreedingTracker breedingTracker
    );

    Collection<IAlleleSpecies> getSpecies();

    String getFileSuffix();

    IBreedingTracker getBreedingTracker(
            Level level,
            GameProfile gameProfile
    );
}