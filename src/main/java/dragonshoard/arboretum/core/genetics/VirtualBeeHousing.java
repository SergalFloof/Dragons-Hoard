
package dragonshoard.arboretum.core.genetics;

import com.mojang.authlib.GameProfile;

import dragonshoard.arboretum.api.apiculture.IBeeGenome;
import dragonshoard.arboretum.api.apiculture.IBeeHousing;
import dragonshoard.arboretum.api.apiculture.IBeeHousingInventory;
import dragonshoard.arboretum.api.apiculture.IBeeListener;
import dragonshoard.arboretum.api.apiculture.IBeeModifier;
import dragonshoard.arboretum.api.apiculture.IBeekeepingLogic;
import dragonshoard.arboretum.api.core.IErrorLogic;
import dragonshoard.arboretum.apiculture.FakeBeekeepingLogic;
import dragonshoard.arboretum.apiculture.InventoryBeeHousing;
import dragonshoard.arboretum.core.errors.FakeErrorLogic;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class VirtualBeeHousing extends VirtualHousing implements IBeeHousing, IBeeModifier {

    private final List<IBeeModifier> beeModifiers = new ArrayList<>();
    private final InventoryBeeHousing beeInventory;

    public VirtualBeeHousing(final Player player) {
        super(player);
        beeModifiers.add(this);
        beeInventory = new InventoryBeeHousing(12);
    }

    @Override
    public float getTerritoryModifier(final IBeeGenome genome, final float currentModifier) {
        return 1.0f;
    }

    @Override
    public float getMutationModifier(
            final IBeeGenome genome,
            final IBeeGenome mate,
            final float currentModifier
    ) {
        return 1.0f;
    }

    @Override
    public float getLifespanModifier(
            final IBeeGenome genome,
            @Nullable final IBeeGenome mate,
            final float currentModifier
    ) {
        return 1.0f;
    }

    @Override
    public float getProductionModifier(final IBeeGenome genome, final float currentModifier) {
        return 1.0f;
    }

    @Override
    public boolean isSealed() {
        return false;
    }

    @Override
    public boolean isSelfLighted() {
        return false;
    }

    @Override
    public boolean isSunlightSimulated() {
        return false;
    }

    @Override
    public boolean isHellish() {
    	return getWorld().getBiome(getCoordinates()).is(Biomes.NETHER_WASTES);
    }

    @Override
    public float getFloweringModifier(final IBeeGenome genome, final float currentModifier) {
        return 1.0f;
    }

    @Override
    public float getGeneticDecay(final IBeeGenome genome, final float currentModifier) {
        return 1.0f;
    }

    @Override
    public IErrorLogic getErrorLogic() {
        return FakeErrorLogic.instance;
    }

    @Override
    public boolean canBlockSeeTheSky() {
        return true;
    }

    @Override
    public boolean isRaining() {
        return false;
    }

    @Override
    public Level getWorldObj() {
        return getWorld();
    }

    @Override
    public Vec3 getBeeFXCoordinates() {
        return new Vec3(0.0D, -100000.0D, 0.0D);
    }

    @Override
    public IBeeHousingInventory getBeeInventory() {
        return beeInventory;
    }

    @Override
    public Iterable<IBeeListener> getBeeListeners() {
        return Collections.emptyList();
    }

    @Override
    public Iterable<IBeeModifier> getBeeModifiers() {
        return beeModifiers;
    }

    @Override
    public IBeekeepingLogic getBeekeepingLogic() {
        return FakeBeekeepingLogic.instance;
    }

    @Override
    public int getBlockLightValue() {
        return 0;
    }

    @Override
    public GameProfile getOwner() {
        return getOwnerName();
    }
}
