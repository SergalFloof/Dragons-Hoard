package dragonshoard.advancesolar.entity;

import java.util.EnumSet;
import java.util.Set;

import appeng.blockentity.grid.AENetworkPowerBlockEntity;
import appeng.api.networking.IGridNode;
import appeng.api.networking.IGridNodeListener;
import appeng.api.networking.ticking.IGridTickable;
import appeng.api.networking.ticking.TickRateModulation;
import appeng.api.networking.ticking.TickingRequest;
import appeng.api.config.Actionable;
import appeng.api.inventories.InternalInventory;
import appeng.util.inv.AppEngInternalInventory;
import dragonshoard.advancesolar.util.SolarPanelType;
import appeng.api.orientation.BlockOrientation;
import appeng.api.util.AECableType;
import appeng.api.networking.events.GridPowerStorageStateChanged;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Direction;

public abstract class TileEntitySolarPanel
        extends AENetworkPowerBlockEntity
        implements IGridTickable {

    public static final int STATE_NONE = 0;
    public static final int STATE_NIGHT = 1;
    public static final int STATE_DAY = 2;

    protected final int dayPower;
    protected final int nightPower;
    protected final int tier;
    protected final int maxStorage;

    public int generationState = STATE_NONE;

    private int ticker;
    private boolean hasSky;
    private boolean canRain;

    protected TileEntitySolarPanel(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state,
            SolarPanelType panelType) {

        this(
                type,
                pos,
                state,
                panelType.dayPower,
                panelType.nightPower,
                panelType.maxStorage,
                panelType.tier
        );
    }

    protected TileEntitySolarPanel(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state,
            int dayPower,
            int nightPower,
            int maxStorage,
            int tier) {

        super(type, pos, state);

        this.dayPower = dayPower;
        this.nightPower = nightPower;
        this.maxStorage = maxStorage;
        this.tier = tier;

        this.getMainNode()
                .setInWorldNode(true)
                .setIdlePowerUsage(0)
                .addService(IGridTickable.class, this);

        this.setInternalMaxPower(maxStorage);
        this.setInternalPublicPowerStorage(true);
        this.generationState = STATE_NONE;
    }
    
    private final InternalInventory solarInventory =
            new AppEngInternalInventory(this, 0);
    
    @Override
    public InternalInventory getInternalInventory() {
        return this.solarInventory;
    }

    @Override
    public void onChangeInventory(InternalInventory inventory, int slot) {
        // Solar panels have no inventory.
    }

    @Override
    public TickingRequest getTickingRequest(IGridNode node) {
        return new TickingRequest(
                1,
                1,
                false,
                true
        );
    }

    @Override
    public TickRateModulation tickingRequest(
            IGridNode node,
            int ticksSinceLastCall) {
    	/*
    	System.out.println(
    		    "[AdvancedSolarPanels] ticking at " + this.worldPosition
    		    + " | generationState=" + this.generationState
    		    + " | stored=" + this.getInternalCurrentPower()
    		    + "/" + this.getInternalMaxPower()
    		);*/

        if (this.level == null || this.level.isClientSide()) {
            return TickRateModulation.SLEEP;
        }

        if (this.ticker++ % 128 == 0) {
            this.checkTheSky();
        }

        int power = switch (this.generationState) {
            case STATE_DAY -> this.dayPower;
            case STATE_NIGHT -> this.nightPower;
            default -> 0;
        };

        if (power <= 0) {
            return TickRateModulation.SLEEP;
        }

        if (this.getInternalCurrentPower() >= this.getInternalMaxPower()) {
            return TickRateModulation.SLEEP;
        }



        double before = this.getInternalCurrentPower();

        this.injectAEPower(
        		power,
        		Actionable.MODULATE
        		);
        /*
        System.out.println(
        		"[AdvancedSolarPanels] injection at " + this.worldPosition
        		+ " | requested=" + power
        		//+ " | accepted=" + accepted
        		+ " | storedAfter=" + this.getInternalCurrentPower()
        		);
		*/
        double after = this.getInternalCurrentPower();

        return after > before
                ? TickRateModulation.URGENT
                : TickRateModulation.SLEEP;
    }

    private void checkTheSky() {
        Level world = this.getLevel();

        if (world == null) {
            this.generationState = STATE_NONE;
            return;
        }

        if (!world.canSeeSky(this.worldPosition.above())) {
            this.generationState = STATE_NONE;
            return;
        }

        if (!world.isDay()) {
            this.generationState = STATE_NIGHT;
            return;
        }

        if (this.canRain && (world.isRaining() || world.isThundering())) {
            this.generationState = STATE_NIGHT;
            return;
        }

        this.generationState = STATE_DAY;
    }

    public int getStorage() {
        return (int) this.getInternalCurrentPower();
    }

    public int getMaxStorage() {
        return this.maxStorage;
    }

    public int getDayPower() {
        return this.dayPower;
    }

    public int getNightPower() {
        return this.nightPower;
    }

    public int getTier() {
        return this.tier;
    }

    public int getGenerationState() {
        return this.generationState;
    }
    

@Override
public void onReady() {
    super.onReady();

    if (this.level != null && !this.level.isClientSide()) {
        this.checkTheSky();
        /*
        System.out.println(
            "[AdvancedSolarPanels] onReady at " + this.worldPosition
            + " | generationState=" + this.generationState
            + " | stored=" + this.getInternalCurrentPower()
            + "/" + this.getInternalMaxPower()
        ); */
    }

    this.onGridConnectableSidesChanged();
}
    
    @Override
    public void onMainNodeStateChanged(IGridNodeListener.State reason) {
        super.onMainNodeStateChanged(reason);

        if (this.level != null && !this.level.isClientSide()) {
            onGridConnectableSidesChanged();
        }
    }

    @Override
    public Set<Direction> getGridConnectableSides(
            BlockOrientation orientation) {

        Set<Direction> sides = EnumSet.allOf(Direction.class);
        sides.remove(Direction.UP);
        return sides;
    }
    
    @Override
    public AECableType getCableConnectionType(Direction dir) {
        return AECableType.COVERED;
    }
    

    @Override
    protected void emitPowerStateEvent(
        GridPowerStorageStateChanged.PowerEventType type) {

    	var grid = this.getMainNode().getGrid();

    	if (grid != null) {
    		grid.postEvent(new GridPowerStorageStateChanged(this, type));
    }
}
}