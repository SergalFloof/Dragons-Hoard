
package dragonshoard.arboretum.core.climate;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.entity.BlockEntity;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.fml.loading.FMLEnvironment;
import dragonshoard.arboretum.api.climate.ClimateManager;
import dragonshoard.arboretum.api.climate.IClimateListener;
import dragonshoard.arboretum.api.climate.IClimateProvider;
import dragonshoard.arboretum.api.climate.IClimateState;
import dragonshoard.arboretum.api.climate.IWorldClimateHolder;
import dragonshoard.arboretum.api.core.BiomeHelper;
import dragonshoard.arboretum.api.core.EnumHumidity;
import dragonshoard.arboretum.api.core.EnumTemperature;
import dragonshoard.arboretum.api.core.ILocatable;
import dragonshoard.arboretum.core.network.packets.PacketClimateListenerUpdate;
import dragonshoard.arboretum.core.network.packets.PacketClimateListenerUpdateEntity;
import dragonshoard.arboretum.core.network.packets.PacketClimateListenerUpdateEntityRequest;
import dragonshoard.arboretum.core.network.packets.PacketClimateListenerUpdateRequest;
import dragonshoard.arboretum.core.render.ParticleRender;
import dragonshoard.arboretum.core.utils.NetworkUtil;
import dragonshoard.core.util.TickHelper;

public class ClimateListener implements IClimateListener {

    public static final int SERVER_UPDATE = 250;

    private final Object locationProvider;

    @Nullable
    protected Level world;

    @Nullable
    protected BlockPos pos;

    private IClimateState cachedState = AbsentClimateState.INSTANCE;
    private IClimateState cachedClientState = AbsentClimateState.INSTANCE;

    @OnlyIn(Dist.CLIENT)
    private TickHelper tickHelper;

    @OnlyIn(Dist.CLIENT)
    protected boolean needsClimateUpdate;

    // The total world time when the cached state was last updated.
    private long cacheTime = 0;
    private long lastUpdate = 0;

    public ClimateListener(Object locationProvider) {
        this.locationProvider = locationProvider;

        if (FMLEnvironment.dist == Dist.CLIENT) {
            tickHelper = new TickHelper();
            needsClimateUpdate = true;
        }
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void updateClientSide(boolean spawnParticles) {
        if (spawnParticles) {
            tickHelper.onTick();

            if (cachedState.isPresent() && tickHelper.updateOnInterval(20)) {
                Level level = getWorldObj();
                BlockPos coordinates = getCoordinates();

                ParticleRender.addTransformParticles(
                        level,
                        coordinates,
                        level.random
                );
            }
        }

        if (needsClimateUpdate) {
            if (locationProvider instanceof Entity entity) {
                NetworkUtil.sendToServer(
                        new PacketClimateListenerUpdateEntityRequest(entity)
                );
            } else {
                NetworkUtil.sendToServer(
                        new PacketClimateListenerUpdateRequest(getCoordinates())
                );
            }

            needsClimateUpdate = false;
        }
    }

    private void updateState(boolean syncToClient) {
        Level level = getWorldObj();

        IWorldClimateHolder climateHolder =
                ClimateManager.climateRoot.getWorldClimate(level);

        long totalTime = level.getGameTime();

        if (cacheTime + SERVER_UPDATE > totalTime
                && climateHolder.getLastUpdate(getCoordinates()) == lastUpdate) {
            return;
        }

        lastUpdate = climateHolder.getLastUpdate(getCoordinates());
        cachedState = climateHolder.getState(getCoordinates());
        cacheTime = totalTime;

        if (syncToClient) {
            syncToClient();
        }
    }

    private IClimateState getState() {
        return getState(true);
    }

    private IClimateState getState(boolean update) {
        return getState(update, true);
    }

    private IClimateState getState(boolean update, boolean syncToClient) {
        Level level = getWorldObj();

        if (!level.isClientSide && update) {
            updateState(syncToClient);
        }

        return cachedState;
    }

    private IClimateProvider getDefaultProvider() {
        if (locationProvider instanceof IClimateProvider provider) {
            return provider;
        }

        return ClimateRoot.getInstance().getDefaultClimate(
                getWorldObj(),
                getCoordinates()
        );
    }

    @Override
    public Biome getBiome() {
        return getDefaultProvider().getBiome();
    }

    @Override
    public EnumTemperature getTemperature() {
        BlockPos coordinates = getCoordinates();

        if (BiomeHelper.isBiomeHellish(
                getWorldObj().getBiome(coordinates).unwrapKey().orElse(null))) {
            return EnumTemperature.HELLISH;
        }

        return EnumTemperature.getFromValue(getExactTemperature());
    }

    @Override
    public EnumHumidity getHumidity() {
        return EnumHumidity.getFromValue(getExactHumidity());
    }

    @Override
    public float getExactTemperature() {
        IClimateState climateState = getState();

        if (climateState.isPresent()) {
            return climateState.getTemperature();
        }

        return getBiome().getBaseTemperature();
    }

    @Override
    public float getExactHumidity() {
        IClimateState climateState = getState();

        if (climateState.isPresent()) {
            return climateState.getHumidity();
        }

        return getBiome().getModifiedClimateSettings().downfall();
    }

    @Override
    public IClimateState getClimateState() {
        return ClimateStateHelper.of(
                getExactTemperature(),
                getExactHumidity()
        );
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void setClimateState(IClimateState climateState) {
        cachedState = climateState;
    }

    @Override
    public void syncToClient() {
        if (!cachedState.equals(cachedClientState)) {
            Level level = getWorldObj();

            if (!level.isClientSide) {
                BlockPos coordinates = getCoordinates();

                if (locationProvider instanceof Entity entity) {
                    NetworkUtil.sendNetworkPacket(
                            new PacketClimateListenerUpdateEntity(
                                    entity,
                                    cachedState
                            ),
                            coordinates,
                            level
                    );
                } else {
                    NetworkUtil.sendNetworkPacket(
                            new PacketClimateListenerUpdate(
                                    coordinates,
                                    cachedState
                            ),
                            coordinates,
                            level
                    );
                }
            }

            cachedClientState = cachedState;
        }
    }

    @Override
    public void syncToClient(ServerPlayer player) {
        Level level = getWorldObj();

        if (!level.isClientSide) {
            IClimateState climateState = getState(true, false);

            if (locationProvider instanceof Entity entity) {
                NetworkUtil.sendToPlayer(
                        new PacketClimateListenerUpdateEntity(
                                entity,
                                climateState
                        ),
                        player
                );
            } else {
                NetworkUtil.sendToPlayer(
                        new PacketClimateListenerUpdate(
                                getCoordinates(),
                                climateState
                        ),
                        player
                );
            }
        }
    }

    @Override
    public BlockPos getCoordinates() {
        if (pos == null) {
            initLocation();
        }

        return pos;
    }

    @Override
    public Level getWorldObj() {
        if (world == null) {
            initLocation();
        }

        return world;
    }

    @Override
    public void markLocatableDirty() {
        world = null;
        pos = null;

        Level level = getWorldObj();

        if (!level.isClientSide) {
            updateState(true);
        }
    }

    private void initLocation() {
        if (locationProvider instanceof ILocatable provider) {
            world = provider.getWorldObj();
            pos = provider.getCoordinates();
        } else if (locationProvider instanceof BlockEntity provider) {
            world = provider.getLevel();
            pos = provider.getBlockPos();
        } else if (locationProvider instanceof Entity provider) {
            world = provider.level();
            pos = provider.blockPosition();
        } else {
            throw new IllegalStateException(
                    "No compatible location provider: "
                            + locationProvider.getClass().getName()
            );
        }

        if (world == null || pos == null) {
            throw new IllegalStateException(
                    "Location provider has no valid world or position: "
                            + locationProvider.getClass().getName()
            );
        }
    }
}
