package dragonshoard.arboretum.apiculture.multiblock;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

import com.mojang.authlib.GameProfile;
import com.mojang.logging.LogUtils;

import org.slf4j.Logger;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.Vec3;

import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import dragonshoard.arboretum.api.apiculture.BeeManager;
import dragonshoard.arboretum.api.apiculture.IBeeHousingInventory;
import dragonshoard.arboretum.api.apiculture.IBeeListener;
import dragonshoard.arboretum.api.apiculture.IBeeModifier;
import dragonshoard.arboretum.api.apiculture.IBeekeepingLogic;
import dragonshoard.arboretum.api.climate.ClimateManager;
import dragonshoard.arboretum.api.climate.IClimateControlled;
import dragonshoard.arboretum.api.climate.IClimateListener;
import dragonshoard.arboretum.api.core.BiomeHelper;
import dragonshoard.arboretum.api.core.EnumHumidity;
import dragonshoard.arboretum.api.core.EnumTemperature;
import dragonshoard.arboretum.api.multiblock.IAlvearyComponent;
import dragonshoard.arboretum.api.multiblock.IMultiblockComponent;
import dragonshoard.arboretum.apiculture.AlvearyBeeModifier;
import dragonshoard.arboretum.apiculture.InventoryBeeHousing;
import dragonshoard.arboretum.core.inventory.FakeInventoryAdapter;
import dragonshoard.arboretum.core.inventory.IInventoryAdapter;
import dragonshoard.arboretum.core.multiblock.IMultiblockControllerInternal;
import dragonshoard.arboretum.core.multiblock.MultiblockValidationException;
import dragonshoard.arboretum.core.multiblock.RectangularMultiblockControllerBase;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import dragonshoard.arboretum.core.render.ParticleRender;
import dragonshoard.arboretum.core.utils.BlockUtil;
import dragonshoard.core.util.Translator;

public class AlvearyController extends RectangularMultiblockControllerBase
        implements IAlvearyControllerInternal, IClimateControlled {

    private static final Logger LOGGER = LogUtils.getLogger();

    private final InventoryBeeHousing inventory;
    private final IBeekeepingLogic beekeepingLogic;
    private final IClimateListener listener;

    private float tempChange = 0.0F;
    private float humidChange = 0.0F;

    // Multiblock components
    private final Set<IBeeModifier> beeModifiers = new HashSet<>();
    private final Set<IBeeListener> beeListeners = new HashSet<>();
    private final Set<IAlvearyComponent.Climatiser> climatisers = new HashSet<>();
    private final Set<IAlvearyComponent.Active> activeComponents = new HashSet<>();

    // Client-side GUI state
    private int breedingProgressPercent = 0;

    public AlvearyController(Level level) {
        super(level, AlvearyMultiblockSizeLimits.instance);

        this.inventory = new InventoryBeeHousing(9);
        this.beekeepingLogic = BeeManager.beeRoot.createBeekeepingLogic(this);
        this.listener = ClimateManager.climateFactory.createListener(this);

        this.beeModifiers.add(new AlvearyBeeModifier());
    }

    @Override
    public IBeeHousingInventory getBeeInventory() {
        return inventory;
    }

    @Override
    public IBeekeepingLogic getBeekeepingLogic() {
        return beekeepingLogic;
    }

    @Override
    public IInventoryAdapter getInternalInventory() {
        if (isAssembled()) {
            return inventory;
        }

        return FakeInventoryAdapter.instance();
    }

    @Override
    public IClimateListener getClimateListener() {
        return listener;
    }

    @Override
    public Iterable<IBeeListener> getBeeListeners() {
        return beeListeners;
    }

    @Override
    public Iterable<IBeeModifier> getBeeModifiers() {
        return beeModifiers;
    }

    @Override
    public void onAttachedPartWithMultiblockData(
            IMultiblockComponent part, CompoundTag data) {
        readFromNBT(data);
    }

    @Override
    protected void onBlockAdded(IMultiblockComponent newPart) {
        if (!(newPart instanceof IAlvearyComponent)) {
            return;
        }

        if (newPart instanceof IAlvearyComponent.BeeModifier beeModifierPart) {
            beeModifiers.add(beeModifierPart.getBeeModifier());
        }

        if (newPart instanceof IAlvearyComponent.BeeListener beeListenerPart) {
            beeListeners.add(beeListenerPart.getBeeListener());
        }

        if (newPart instanceof IAlvearyComponent.Climatiser climatiser) {
            climatisers.add(climatiser);
        }

        if (newPart instanceof IAlvearyComponent.Active activeComponent) {
            activeComponents.add(activeComponent);
        }
    }

    @Override
    protected void onBlockRemoved(IMultiblockComponent oldPart) {
        if (!(oldPart instanceof IAlvearyComponent)) {
            return;
        }

        if (oldPart instanceof IAlvearyComponent.BeeModifier beeModifierPart) {
            beeModifiers.remove(beeModifierPart.getBeeModifier());
        }

        if (oldPart instanceof IAlvearyComponent.BeeListener beeListenerPart) {
            beeListeners.remove(beeListenerPart.getBeeListener());
        }

        if (oldPart instanceof IAlvearyComponent.Climatiser climatiser) {
            climatisers.remove(climatiser);
        }

        if (oldPart instanceof IAlvearyComponent.Active activeComponent) {
            activeComponents.remove(activeComponent);
        }
    }

    private static void logRoofValidationFailure(
            Level level,
            BlockPos minimumCoord,
            BlockPos maximumCoord,
            BlockPos pos,
            BlockState state,
            boolean isTopSlab) {

        String message = String.format(
                "%s | thread=%s | dimension=%s | client_side=%s | chunk_loaded=%s | bounds=(%s, %s) | position=%s | block=%s | state=%s | wooden_slab_tag=%s | rejected_top_slab=%s%n",
                Instant.now(),
                Thread.currentThread().getName(),
                level.dimension().location(),
                level.isClientSide,
                level.hasChunkAt(pos),
                minimumCoord,
                maximumCoord,
                pos,
                BuiltInRegistries.BLOCK.getKey(state.getBlock()),
                state,
                state.is(BlockTags.WOODEN_SLABS),
                isTopSlab
        );

        Path logFile = FMLPaths.GAMEDIR.get()
                .resolve("logs")
                .resolve("forestry-alveary-debug.log");

        try {
            Files.createDirectories(logFile.getParent());
            Files.writeString(
                    logFile,
                    message,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );
        } catch (IOException exception) {
            LOGGER.error("Could not write Alveary diagnostics to {}", logFile, exception);
        }
    }

    @Override
    protected void isMachineWhole() throws MultiblockValidationException {
        super.isMachineWhole();

        Level level = getWorldObj();
        if (level == null) {
            throw new MultiblockValidationException(
                    Translator.translateToLocal("for.multiblock.alveary.error.needSlabs"));
        }

        BlockPos maximumCoord = getMaximumCoord();
        BlockPos minimumCoord = getMinimumCoord();

        // The roof must be covered with wooden slabs.
        int slabY = maximumCoord.getY() + 1;

        for (int slabX = minimumCoord.getX(); slabX <= maximumCoord.getX(); slabX++) {
            for (int slabZ = minimumCoord.getZ(); slabZ <= maximumCoord.getZ(); slabZ++) {
                BlockPos pos = new BlockPos(slabX, slabY, slabZ);
                BlockState state = level.getBlockState(pos);
                Block block = state.getBlock();

                boolean isWoodSlab = BlockUtil.isWoodSlabBlock(state, block, level, pos);
                boolean isTopSlab = state.hasProperty(SlabBlock.TYPE)
                        && state.getValue(SlabBlock.TYPE) == SlabType.TOP;

                if (!isWoodSlab || isTopSlab) {
                    logRoofValidationFailure(
                            level, minimumCoord, maximumCoord, pos, state, isTopSlab);

                    throw new MultiblockValidationException(
                            Translator.translateToLocal("for.multiblock.alveary.error.needSlabs"));
                }
            }
        }

        // There must be open space around the alveary entrances.
        int airY = maximumCoord.getY();

        for (int airX = minimumCoord.getX() - 1;
             airX <= maximumCoord.getX() + 1; airX++) {
            for (int airZ = minimumCoord.getZ() - 1;
                 airZ <= maximumCoord.getZ() + 1; airZ++) {

                if (isCoordInMultiblock(airX, airY, airZ)) {
                    continue;
                }

                BlockPos pos = new BlockPos(airX, airY, airZ);
                BlockState state = level.getBlockState(pos);

                if (state.isCollisionShapeFullBlock(level, pos)) {
                    throw new MultiblockValidationException(
                            Translator.translateToLocal("for.multiblock.alveary.error.needSpace"));
                }
            }
        }
    }

    @Override
    protected void isGoodForExteriorLevel(
            IMultiblockComponent part, int level) throws MultiblockValidationException {
        if (level == 2 && !(part instanceof TileAlvearyPlain)) {
            throw new MultiblockValidationException(
                    Translator.translateToLocal("for.multiblock.alveary.error.needPlainOnTop"));
        }
    }

    @Override
    protected void isGoodForInterior(IMultiblockComponent part)
            throws MultiblockValidationException {
        if (!(part instanceof TileAlvearyPlain)) {
            throw new MultiblockValidationException(
                    Translator.translateToLocal("for.multiblock.alveary.error.needPlainInterior"));
        }
    }

    @Override
    protected void onAssimilate(IMultiblockControllerInternal assimilated) {
        // No additional state needs to be transferred here.
    }

    @Override
    public void onAssimilated(IMultiblockControllerInternal assimilator) {
        // No additional cleanup is required here.
    }

    @Override
    protected boolean updateServer(int tickCount) {
        for (IAlvearyComponent.Active activeComponent : activeComponents) {
            activeComponent.updateServer(tickCount);
        }

        boolean canWork = beekeepingLogic.canWork();
        if (canWork) {
            beekeepingLogic.doWork();
        }

        for (IAlvearyComponent.Climatiser climatiser : climatisers) {
            climatiser.changeClimate(tickCount, this);
        }

        tempChange = equalizeChange(tempChange);
        humidChange = equalizeChange(humidChange);

        return canWork;
    }

    private static float equalizeChange(float change) {
        if (change == 0.0F) {
            return 0.0F;
        }

        change *= 0.95F;

        if (change <= 0.001F && change >= -0.001F) {
            change = 0.0F;
        }

        return change;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    protected void updateClient(int tickCount) {
        Level level = getWorldObj();
        if (level == null) {
            return;
        }

        for (IAlvearyComponent.Active activeComponent : activeComponents) {
            activeComponent.updateClient(tickCount);
        }

        if (beekeepingLogic.canDoBeeFX() && updateOnInterval(2)) {
            beekeepingLogic.doBeeFX();

            if (updateOnInterval(50)) {
                BlockPos center = getCenterCoord();

                float fxX = center.getX() + 0.5F;
                float fxY = center.getY() + 1.0F;
                float fxZ = center.getZ() + 0.5F;
                float distanceFromCenter = 1.6F;

                float spread = distanceFromCenter * (level.random.nextFloat() - 0.5F);
                float upSpread = level.random.nextFloat() * 0.8F;
                fxY += upSpread;

                // Display particles on all four sides.
                ParticleRender.addEntityHoneyDustFX(
                        level, fxX - distanceFromCenter, fxY, fxZ + spread);
                ParticleRender.addEntityHoneyDustFX(
                        level, fxX + distanceFromCenter, fxY, fxZ + spread);
                ParticleRender.addEntityHoneyDustFX(
                        level, fxX + spread, fxY, fxZ - distanceFromCenter);
                ParticleRender.addEntityHoneyDustFX(
                        level, fxX + spread, fxY, fxZ + distanceFromCenter);
            }
        }

        listener.updateClientSide(false);
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag data) {
        data = super.writeToNBT(data);

        data.putFloat("TempChange", tempChange);
        data.putFloat("HumidChange", humidChange);

        beekeepingLogic.writeToNBT(data);
        inventory.writeToNBT(data);

        return data;
    }

    @Override
    public void readFromNBT(CompoundTag data) {
        super.readFromNBT(data);

        tempChange = data.getFloat("TempChange");
        humidChange = data.getFloat("HumidChange");

        beekeepingLogic.readFromNBT(data);
        inventory.readFromNBT(data);
    }

    @Override
    public void formatDescriptionPacket(CompoundTag data) {
        writeToNBT(data);
        beekeepingLogic.writeToNBT(data);
    }

    @Override
    public void decodeDescriptionPacket(CompoundTag data) {
        readFromNBT(data);
        beekeepingLogic.readFromNBT(data);
    }

    /* Climate and activation */

    @Override
    public BlockPos getCoordinates() {
        return getCenterCoord().above();
    }

    @Override
    public Vec3 getBeeFXCoordinates() {
        BlockPos coord = getCenterCoord();

        return new Vec3(
                coord.getX() + 0.5,
                coord.getY() + 1.5,
                coord.getZ() + 0.5);
    }

    @Override
    public float getExactTemperature() {
        return listener.getExactTemperature() + tempChange;
    }

    @Override
    public float getExactHumidity() {
        return listener.getExactHumidity() + humidChange;
    }

    @Override
    public EnumTemperature getTemperature() {
        IBeeModifier beeModifier = BeeManager.beeRoot.createBeeHousingModifier(this);

        Level level = getWorldObj();
        BlockPos coords = getReferenceCoord();

        boolean isHellishBiome = level != null && coords != null
                && level.getBiome(coords).unwrapKey()
                        .map(BiomeHelper::isBiomeHellish)
                        .orElse(false);

        if (beeModifier.isHellish() || isHellishBiome) {
            if (tempChange >= 0.0F) {
                return EnumTemperature.HELLISH;
            }
        }

        return EnumTemperature.getFromValue(getExactTemperature());
    }

    @Override
    public EnumHumidity getHumidity() {
        return EnumHumidity.getFromValue(getExactHumidity());
    }

    @Override
    public GameProfile getOwner() {
        return getOwnerHandler().getOwner();
    }

    @Override
    public String getUnlocalizedType() {
        return "for.multiblock.alveary.type";
    }

    @Override
    public Biome getBiome() {
        Level level = getWorldObj();
        BlockPos coords = getReferenceCoord();

        if (level == null || coords == null) {
            throw new IllegalStateException("Cannot determine alveary biome without a level and reference position");
        }

        return level.getBiome(coords).value();
    }

    @Override
    public int getBlockLightValue() {
        Level level = getWorldObj();
        if (level == null) {
            return 0;
        }

        BlockPos topCenter = getTopCenterCoord();
        return level.getMaxLocalRawBrightness(topCenter.above());
    }

    @Override
    public boolean canBlockSeeTheSky() {
        Level level = getWorldObj();
        if (level == null) {
            return false;
        }

        BlockPos topCenter = getTopCenterCoord();
        return level.canSeeSky(topCenter.above(2));
    }

    @Override
    public boolean isRaining() {
        Level level = getWorldObj();
        if (level == null) {
            return false;
        }

        BlockPos topCenter = getTopCenterCoord();
        return level.isRainingAt(topCenter.above(2));
    }

    @Override
    public void addTemperatureChange(
            float change, float boundaryDown, float boundaryUp) {
        float temperature = listener.getExactTemperature();

        tempChange += change;
        tempChange = Math.max(boundaryDown - temperature, tempChange);
        tempChange = Math.min(boundaryUp - temperature, tempChange);
    }

    @Override
    public void addHumidityChange(
            float change, float boundaryDown, float boundaryUp) {
        float humidity = listener.getExactHumidity();

        humidChange += change;
        humidChange = Math.max(boundaryDown - humidity, humidChange);
        humidChange = Math.min(boundaryUp - humidity, humidChange);
    }

    /* GUI */

    @Override
    public int getHealthScaled(int scale) {
        return breedingProgressPercent * scale / 100;
    }

    @Override
    public void writeGuiData(PacketBufferForestry data) {
        data.writeVarInt(beekeepingLogic.getBeeProgressPercent());
        data.writeVarInt(Math.round(tempChange * 100));
        data.writeVarInt(Math.round(humidChange * 100));
    }

    @Override
    public void readGuiData(PacketBufferForestry data) {
        breedingProgressPercent = data.readVarInt();
        tempChange = data.readVarInt() / 100.0F;
        humidChange = data.readVarInt() / 100.0F;
    }
}
