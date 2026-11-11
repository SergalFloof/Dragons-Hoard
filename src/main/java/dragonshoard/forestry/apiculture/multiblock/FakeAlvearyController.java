package dragonshoard.forestry.apiculture.multiblock;

import java.util.Collections;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.phys.Vec3;

import com.mojang.authlib.GameProfile;

import dragonshoard.forestry.api.apiculture.IBeeHousingInventory;
import dragonshoard.forestry.api.apiculture.IBeeListener;
import dragonshoard.forestry.api.apiculture.IBeeModifier;
import dragonshoard.forestry.api.apiculture.IBeekeepingLogic;
import dragonshoard.forestry.api.climate.IClimateListener;
import dragonshoard.forestry.apiculture.FakeBeekeepingLogic;
import dragonshoard.forestry.apiculture.tiles.FakeBeeHousingInventory;
import dragonshoard.forestry.core.climate.FakeClimateListener;
import dragonshoard.forestry.core.inventory.FakeInventoryAdapter;
import dragonshoard.forestry.core.inventory.IInventoryAdapter;
import dragonshoard.forestry.core.multiblock.FakeMultiblockController;

public class FakeAlvearyController extends FakeMultiblockController
        implements IAlvearyControllerInternal {

    public static final FakeAlvearyController INSTANCE = new FakeAlvearyController();

    private FakeAlvearyController() {
    }

    @Override
    public Iterable<IBeeModifier> getBeeModifiers() {
        return Collections.emptyList();
    }

    @Override
    public Iterable<IBeeListener> getBeeListeners() {
        return Collections.emptyList();
    }

    @Override
    public IBeeHousingInventory getBeeInventory() {
        return FakeBeeHousingInventory.instance;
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
    public boolean canBlockSeeTheSky() {
        return false;
    }

    @Override
    public boolean isRaining() {
        return false;
    }

    @Override
    @Nullable
    public GameProfile getOwner() {
        return null;
    }

    @Override
    public BlockPos getCoordinates() {
        return BlockPos.ZERO;
    }

    @Override
    public Vec3 getBeeFXCoordinates() {
        return Vec3.ZERO;
    }

    @Override
    public net.minecraft.world.level.biome.Biome getBiome() {
        return null;
    }

    @Override
    public IInventoryAdapter getInternalInventory() {
        return FakeInventoryAdapter.instance();
    }

    @Override
    public IClimateListener getClimateListener() {
        return FakeClimateListener.INSTANCE;
    }

    @Override
    public int getHealthScaled(int scale) {
        return 0;
    }

    @Override
    public String getUnlocalizedType() {
        return "for.multiblock.alveary.type";
    }
}