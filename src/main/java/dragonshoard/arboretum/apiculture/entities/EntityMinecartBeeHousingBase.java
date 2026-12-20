
package dragonshoard.arboretum.apiculture.entities;

import java.util.Optional;
import java.util.UUID;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.phys.Vec3;

import com.mojang.authlib.GameProfile;

import dragonshoard.arboretum.api.apiculture.BeeManager;
import dragonshoard.arboretum.api.apiculture.IBeeHousing;
import dragonshoard.arboretum.api.apiculture.IBeekeepingLogic;
import dragonshoard.arboretum.api.core.EnumHumidity;
import dragonshoard.arboretum.api.core.EnumTemperature;
import dragonshoard.arboretum.api.core.ForestryAPI;
import dragonshoard.arboretum.api.core.IErrorLogic;
import dragonshoard.arboretum.apiculture.gui.IGuiBeeHousingDelegate;
import dragonshoard.arboretum.apiculture.network.packets.PacketBeeLogicEntityRequest;
import dragonshoard.arboretum.apiculture.tiles.TileBeeHousingBase;
import dragonshoard.arboretum.core.entities.EntityMinecartContainerForestry;
import dragonshoard.arboretum.core.network.IForestryPacketServer;
import dragonshoard.arboretum.core.network.IStreamableGui;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import dragonshoard.arboretum.core.owner.IOwnedTile;
import dragonshoard.arboretum.core.owner.IOwnerHandler;
import dragonshoard.arboretum.core.owner.OwnerHandler;
import dragonshoard.arboretum.core.tiles.IClimatised;
import dragonshoard.arboretum.core.utils.NetworkUtil;
import dragonshoard.core.util.TickHelper;

public abstract class EntityMinecartBeeHousingBase
        extends EntityMinecartContainerForestry
        implements IBeeHousing, IOwnedTile, IGuiBeeHousingDelegate,
        IClimatised, IStreamableGui {

	private static final EntityDataAccessor<Optional<UUID>> OWNER =
	        SynchedEntityData.defineId(
	                EntityMinecartBeeHousingBase.class,
	                EntityDataSerializers.OPTIONAL_UUID
	        );

    private static final int BEE_FX_INTERVAL = 4;
    private static final int POLLEN_FX_INTERVAL = 50;

    private final TickHelper tickHelper = new TickHelper();
    private final IBeekeepingLogic beeLogic =
            BeeManager.beeRoot.createBeekeepingLogic(this);
    private final IErrorLogic errorLogic =
            ForestryAPI.errorStateRegistry.createErrorLogic();

    private final OwnerHandler ownerHandler = new OwnerHandler() {
        @Override
        public void setOwner(@Nullable GameProfile owner) {
            super.setOwner(owner);

            entityData.set(
                    OWNER,
                    owner == null ? Optional.empty() : Optional.of(owner.getId())
            );
        }

        @Override
        @Nullable
        public GameProfile getOwner() {
            return entityData.get(OWNER)
                    .map(uuid -> new GameProfile(uuid, null))
                    .orElse(null);
        }
    };

    private int breedingProgressPercent;
    private boolean needsActiveUpdate = true;

    protected EntityMinecartBeeHousingBase(
            EntityType<?> entityType,
            Level level
    ) {
        super(entityType, level);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(OWNER, Optional.empty());
    }

    @Override
    public IOwnerHandler getOwnerHandler() {
        return ownerHandler;
    }

    @Override
    public IBeekeepingLogic getBeekeepingLogic() {
        return beeLogic;
    }

    @Override
    public EnumTemperature getTemperature() {
        return EnumTemperature.getFromBiome(getBiome(), blockPosition());
    }

    @Override
    public EnumHumidity getHumidity() {
        return EnumHumidity.getFromValue(
                getBiome().getModifiedClimateSettings().downfall()
        );
    }

    @Override
    public float getExactTemperature() {
        return getBiome().getBaseTemperature();
    }

    @Override
    public float getExactHumidity() {
        return getBiome().getModifiedClimateSettings().downfall();
    }

    @Override
    public int getBlockLightValue() {
        return level().getBrightness(LightLayer.BLOCK, blockPosition().above());
    }

    @Override
    public boolean canBlockSeeTheSky() {
        return level().canSeeSky(blockPosition().above());
    }

    @Override
    public boolean isRaining() {
        return level().isRainingAt(blockPosition().above());
    }

    @Override
    public Biome getBiome() {
        return level().getBiome(blockPosition()).value();
    }

    @Override
    public GameProfile getOwner() {
        return ownerHandler.getOwner();
    }

    @Override
    public IErrorLogic getErrorLogic() {
        return errorLogic;
    }

    @Override
    public BlockPos getCoordinates() {
        return blockPosition();
    }

    @Override
    public Vec3 getBeeFXCoordinates() {
        return new Vec3(getX(), getY() + 0.25D, getZ());
    }

    @Override
    public void writeGuiData(PacketBufferForestry data) {
        data.writeVarInt(beeLogic.getBeeProgressPercent());
    }

    @Override
    public void readGuiData(PacketBufferForestry data) {
        breedingProgressPercent = data.readVarInt();
    }

    @Override
    public int getHealthScaled(int scale) {
        return breedingProgressPercent * scale / 100;
    }

    @Override
    public void tick() {
        super.tick();
        tickHelper.onTick();

        if (!level().isClientSide) {
            if (beeLogic.canWork()) {
                beeLogic.doWork();
            }
            return;
        }

        if (needsActiveUpdate) {
            IForestryPacketServer packet = new PacketBeeLogicEntityRequest(this);
            NetworkUtil.sendToServer(packet);
            needsActiveUpdate = false;
        }

        if (beeLogic.canDoBeeFX()) {
            if (tickHelper.updateOnInterval(BEE_FX_INTERVAL)) {
                beeLogic.doBeeFX();
            }

            if (tickHelper.updateOnInterval(POLLEN_FX_INTERVAL)) {
                TileBeeHousingBase.doPollenFX(
                        level(),
                        getX() - 0.5D,
                        getY() - 0.1D,
                        getZ() - 0.5D
                );
            }
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        beeLogic.writeToNBT(tag);
        ownerHandler.writeToNBT(tag);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        beeLogic.readFromNBT(tag);
        ownerHandler.readFromNBT(tag);

        GameProfile owner = ownerHandler.getOwner();

        entityData.set(
                OWNER,
                owner == null ? Optional.empty() : Optional.of(owner.getId())
        );
    }
}
