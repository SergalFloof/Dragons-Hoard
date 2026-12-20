
package dragonshoard.arboretum.apiculture.tiles;

import java.io.IOException;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import com.mojang.authlib.GameProfile;

import dragonshoard.arboretum.api.apiculture.BeeManager;
import dragonshoard.arboretum.api.apiculture.IBeeHousing;
import dragonshoard.arboretum.api.apiculture.IBeekeepingLogic;
import dragonshoard.arboretum.api.climate.ClimateCapabilities;
import dragonshoard.arboretum.api.core.EnumHumidity;
import dragonshoard.arboretum.api.core.EnumTemperature;
import dragonshoard.arboretum.apiculture.gui.IGuiBeeHousingDelegate;
import dragonshoard.arboretum.core.climate.ClimateListener;
import dragonshoard.arboretum.core.network.IStreamableGui;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import dragonshoard.arboretum.core.owner.IOwnedTile;
import dragonshoard.arboretum.core.owner.IOwnerHandler;
import dragonshoard.arboretum.core.owner.OwnerHandler;
import dragonshoard.arboretum.core.render.ParticleRender;
import dragonshoard.arboretum.core.tiles.IClimatised;
import dragonshoard.arboretum.core.tiles.TileBase;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public abstract class TileBeeHousingBase extends TileBase
        implements IBeeHousing, IOwnedTile, IClimatised,
        IGuiBeeHousingDelegate, IStreamableGui {

    private final String hintKey;
    private final OwnerHandler ownerHandler = new OwnerHandler();
    private final IBeekeepingLogic beeLogic;
    protected final ClimateListener climateListener;

    private int breedingProgressPercent;

    protected TileBeeHousingBase(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state,
            String hintKey
    ) {
        super(type, pos, state);

        this.hintKey = hintKey;
        this.beeLogic = BeeManager.beeRoot.createBeekeepingLogic(this);
        this.climateListener = new ClimateListener(this);
    }

    @Override
    public String getHintKey() {
        return hintKey;
    }

    @Override
    public IBeekeepingLogic getBeekeepingLogic() {
        return beeLogic;
    }

    // Loading and saving

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        beeLogic.writeToNBT(tag);
        ownerHandler.writeToNBT(tag);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        beeLogic.readFromNBT(tag);
        ownerHandler.readFromNBT(tag);
    }

    @Override
    public CompoundTag getUpdateTag() {
        CompoundTag tag = super.getUpdateTag();
        beeLogic.writeToNBT(tag);
        ownerHandler.writeToNBT(tag);
        return tag;
    }

    @Override
    public void handleUpdateTag(CompoundTag tag) {
        super.handleUpdateTag(tag);
        beeLogic.readFromNBT(tag);
        ownerHandler.readFromNBT(tag);
    }

    @Override
    public IOwnerHandler getOwnerHandler() {
        return ownerHandler;
    }

    // Climatised

    @Override
    public EnumTemperature getTemperature() {
        return climateListener.getTemperature();
    }

    @Override
    public EnumHumidity getHumidity() {
        return climateListener.getHumidity();
    }

    @Override
    public float getExactTemperature() {
        return climateListener.getExactTemperature();
    }

    @Override
    public float getExactHumidity() {
        return climateListener.getExactHumidity();
    }

    // Climate listener capability

    @Override
    public <T> LazyOptional<T> getCapability(
            Capability<T> capability,
            @Nullable Direction side
    ) {
        if (capability == ClimateCapabilities.CLIMATE_LISTENER) {
            return LazyOptional.of(() -> climateListener).cast();
        }

        return super.getCapability(capability, side);
    }

    // Updating

    @Override
    @OnlyIn(Dist.CLIENT)
    protected void updateClientSide() {
        if (beeLogic.canDoBeeFX() && updateOnInterval(4)) {
            beeLogic.doBeeFX();

            if (updateOnInterval(50) && level != null) {
                doPollenFX(
                        level,
                        getBlockPos().getX(),
                        getBlockPos().getY(),
                        getBlockPos().getZ()
                );
            }
        }

        climateListener.updateClientSide(true);
    }

    @OnlyIn(Dist.CLIENT)
    public static void doPollenFX(
            Level level,
            double xCoord,
            double yCoord,
            double zCoord
    ) {
        double fxX = xCoord + 0.5D;
        double fxY = yCoord + 0.25D;
        double fxZ = zCoord + 0.5D;

        float distanceFromCenter = 0.6F;
        float leftRightSpreadFromCenter =
                distanceFromCenter * (level.random.nextFloat() - 0.5F);
        float upSpread = level.random.nextFloat() * 6.0F / 16.0F;

        fxY += upSpread;

        ParticleRender.addEntityHoneyDustFX(
                level, fxX - distanceFromCenter, fxY,
                fxZ + leftRightSpreadFromCenter
        );
        ParticleRender.addEntityHoneyDustFX(
                level, fxX + distanceFromCenter, fxY,
                fxZ + leftRightSpreadFromCenter
        );
        ParticleRender.addEntityHoneyDustFX(
                level, fxX + leftRightSpreadFromCenter, fxY,
                fxZ - distanceFromCenter
        );
        ParticleRender.addEntityHoneyDustFX(
                level, fxX + leftRightSpreadFromCenter, fxY,
                fxZ + distanceFromCenter
        );
    }

    @Override
    protected void updateServerSide() {
        if (beeLogic.canWork()) {
            beeLogic.doWork();
        }
    }

    @Override
    public int getHealthScaled(int scale) {
        return breedingProgressPercent * scale / 100;
    }

    @Override
    public void writeGuiData(PacketBufferForestry data) {
        data.writeVarInt(beeLogic.getBeeProgressPercent());
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void readGuiData(PacketBufferForestry data) throws IOException {
        breedingProgressPercent = data.readVarInt();
    }

    // Bee housing environment

    @Override
    public Biome getBiome() {
        if (level == null) {
            throw new IllegalStateException(
                    "Cannot query the biome before the bee housing is attached to a level"
            );
        }

        return level.getBiome(getBlockPos()).value();
    }

    @Override
    public int getBlockLightValue() {
        return level == null
                ? 0
                : level.getMaxLocalRawBrightness(getBlockPos().above());
    }

    @Override
    public boolean canBlockSeeTheSky() {
        return level != null && level.canSeeSky(getBlockPos().above());
    }

    @Override
    public boolean isRaining() {
        return level != null && level.isRainingAt(getBlockPos().above());
    }

    @Override
    @Nullable
    public GameProfile getOwner() {
        return ownerHandler.getOwner();
    }

    @Override
    public Vec3 getBeeFXCoordinates() {
        BlockPos pos = getBlockPos();

        return new Vec3(
                pos.getX() + 0.5D,
                pos.getY() + 0.5D,
                pos.getZ() + 0.5D
        );
    }
}
