package dragonshoard.ae2solar;

import appeng.api.config.Actionable;
import appeng.api.inventories.InternalInventory;
import appeng.api.networking.IGridNode;
import appeng.api.networking.IGridNodeListener;
import appeng.api.networking.events.GridPowerStorageStateChanged;
import appeng.api.networking.ticking.IGridTickable;
import appeng.api.networking.ticking.TickRateModulation;
import appeng.api.networking.ticking.TickingRequest;
import appeng.api.orientation.BlockOrientation;
import appeng.api.util.AECableType;
import appeng.blockentity.grid.AENetworkPowerBlockEntity;
import appeng.util.inv.AppEngInternalInventory;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.EnumSet;
import java.util.Set;

public class AE2SolarBlockEntity extends AENetworkPowerBlockEntity implements IGridTickable {

    public static final int STATE_BLOCKED = 0;
    public static final int STATE_LOW_LIGHT = 1;
    public static final int STATE_FULL_SUN = 2;

    private final AE2SolarTier solarTier;
    private final InternalInventory emptyInventory = new AppEngInternalInventory(this, 0);

    private int generationState = STATE_BLOCKED;
    private int scanTicker = 0;

    public AE2SolarBlockEntity(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state,
            AE2SolarTier solarTier) {

        super(type, pos, state);
        this.solarTier = solarTier;

        this.getMainNode()
                .setInWorldNode(true)
                .setIdlePowerUsage(0)
                .addService(IGridTickable.class, this);

        this.setInternalMaxPower(solarTier.bufferCapacity);
        this.setInternalPublicPowerStorage(true);
    }

    @Override
    public InternalInventory getInternalInventory() {
        return this.emptyInventory;
    }

    @Override
    public void onChangeInventory(InternalInventory inventory, int slot) {
        // No inventory slots
    }

    @Override
    public TickingRequest getTickingRequest(IGridNode node) {
        return new TickingRequest(1, 1, false, true);
    }

    @Override
    public TickRateModulation tickingRequest(IGridNode node, int ticksSinceLastCall) {
        if (this.level == null || this.level.isClientSide()) {
            return TickRateModulation.SLEEP;
        }

        if (this.scanTicker++ % 40 == 0) {
            updateSkyState();
        }

        int rate = getCurrentGenerationRate();
        if (rate <= 0 || this.getInternalCurrentPower() >= this.getInternalMaxPower()) {
            return TickRateModulation.SLEEP;
        }

        double before = this.getInternalCurrentPower();
        this.injectAEPower(rate, Actionable.MODULATE);
        double after = this.getInternalCurrentPower();

        return after > before ? TickRateModulation.URGENT : TickRateModulation.SLEEP;
    }

    private void updateSkyState() {
        Level world = this.level;
        if (world == null || !world.canSeeSky(this.worldPosition.above())) {
            this.generationState = STATE_BLOCKED;
            return;
        }

        boolean overcast = (world.isRaining() || world.isThundering())
                && world.getBiome(this.worldPosition).value().hasPrecipitation();

        if (!world.isDay() || overcast) {
            this.generationState = STATE_LOW_LIGHT;
        } else {
            this.generationState = STATE_FULL_SUN;
        }
    }

    public int getCurrentGenerationRate() {
        return switch (this.generationState) {
            case STATE_FULL_SUN -> this.solarTier.dayGeneration;
            case STATE_LOW_LIGHT -> this.solarTier.nightGeneration;
            default -> 0;
        };
    }

    public int getStoredEnergy() {
        return (int) this.getInternalCurrentPower();
    }

    public int getBufferCapacity() {
        return this.solarTier.bufferCapacity;
    }

    public int getDayGeneration() {
        return this.solarTier.dayGeneration;
    }

    public int getNightGeneration() {
        return this.solarTier.nightGeneration;
    }

    public int getGenerationState() {
        return this.generationState;
    }

    @Override
    public void onReady() {
        super.onReady();
        if (this.level != null && !this.level.isClientSide()) {
            updateSkyState();
        }
        this.onGridConnectableSidesChanged();
    }

    @Override
    public void onMainNodeStateChanged(IGridNodeListener.State reason) {
        super.onMainNodeStateChanged(reason);
        if (this.level != null && !this.level.isClientSide()) {
            this.onGridConnectableSidesChanged();
        }
    }

    @Override
    public Set<Direction> getGridConnectableSides(BlockOrientation orientation) {
        Set<Direction> sides = EnumSet.allOf(Direction.class);
        sides.remove(Direction.UP);
        return sides;
    }

    @Override
    public AECableType getCableConnectionType(Direction dir) {
        return AECableType.COVERED;
    }

    @Override
    protected void emitPowerStateEvent(GridPowerStorageStateChanged.PowerEventType type) {
        var grid = this.getMainNode().getGrid();
        if (grid != null) {
            grid.postEvent(new GridPowerStorageStateChanged(this, type));
        }
    }
}
