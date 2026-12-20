package dragonshoard.arboretum.apiculture.multiblock;

import java.util.Collections;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.phys.Vec3;

import com.mojang.authlib.GameProfile;

import dragonshoard.arboretum.api.apiculture.IBeeHousingInventory;
import dragonshoard.arboretum.api.apiculture.IBeeListener;
import dragonshoard.arboretum.api.apiculture.IBeeModifier;
import dragonshoard.arboretum.api.apiculture.IBeekeepingLogic;
import dragonshoard.arboretum.api.climate.IClimateListener;
import dragonshoard.arboretum.apiculture.FakeBeekeepingLogic;
import dragonshoard.arboretum.apiculture.tiles.FakeBeeHousingInventory;
import dragonshoard.arboretum.core.climate.FakeClimateListener;
import dragonshoard.arboretum.core.inventory.FakeInventoryAdapter;
import dragonshoard.arboretum.core.inventory.IInventoryAdapter;
import dragonshoard.arboretum.core.multiblock.FakeMultiblockController;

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