
package dragonshoard.arboretum.core.genetics;

import com.mojang.authlib.GameProfile;

import dragonshoard.arboretum.api.core.EnumHumidity;
import dragonshoard.arboretum.api.core.EnumTemperature;
import dragonshoard.arboretum.api.genetics.IHousing;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;

class VirtualHousing implements IHousing {

    private final Player player;

    public VirtualHousing(final Player player) {
        this.player = player;
    }

    public int getXCoord() {
        return (int) player.getX();
    }

    public int getYCoord() {
        return (int) player.getY();
    }

    public int getZCoord() {
        return (int) player.getZ();
    }

    public EnumTemperature getTemperature() {
        return EnumTemperature.getFromValue(getBiome().getBaseTemperature());
    }

    public EnumHumidity getHumidity() {
        return EnumHumidity.getFromValue(getBiome().getModifiedClimateSettings().downfall());
    }

    public Level getWorld() {
        return player.level();
    }

    public GameProfile getOwnerName() {
        return player.getGameProfile();
    }

    public Biome getBiome() {
        return player.level().getBiome(getCoordinates()).value();
    }

    @Override
    public BlockPos getCoordinates() {
        return new BlockPos(getXCoord(), getYCoord(), getZCoord());
    }
}
