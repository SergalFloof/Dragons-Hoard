package dragonshoard.ae2.entity;

import appeng.api.implementations.parts.ICablePart;
import appeng.api.parts.IPart;
import appeng.api.parts.PartHelper;
import appeng.api.config.Actionable;
import appeng.api.config.PowerMultiplier;
import appeng.api.inventories.ISegmentedInventory;
import appeng.api.inventories.InternalInventory;
import appeng.api.networking.IGridNode;
import appeng.api.networking.IGridNodeListener;
import appeng.api.networking.energy.IEnergyService;
import appeng.api.networking.energy.IEnergySource;
import appeng.api.networking.ticking.IGridTickable;
import appeng.api.networking.ticking.TickRateModulation;
import appeng.api.networking.ticking.TickingRequest;
import appeng.api.orientation.BlockOrientation;
import appeng.api.upgrades.IUpgradeInventory;
import appeng.api.upgrades.IUpgradeableObject;
import appeng.api.upgrades.UpgradeInventories;
import appeng.blockentity.grid.AENetworkPowerBlockEntity;
import appeng.core.definitions.AEItems;
import appeng.util.inv.AppEngInternalInventory;
import appeng.util.inv.CombinedInternalInventory;
import appeng.util.inv.FilteredInternalInventory;
import appeng.util.inv.filter.IAEItemFilter;
import dragonshoard.ae2.recipe.CrystalGrowthRecipe;
import dragonshoard.registry.AE2;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;


import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Random;
import java.util.Set;



public class BECrystalGrowth extends AENetworkPowerBlockEntity
        implements IGridTickable, IUpgradeableObject {
	

    private final InternalInventory extInventory;

    private final AppEngInternalInventory topRow =
            new AppEngInternalInventory(this, 5, 64);

    private final AppEngInternalInventory midRow =
            new AppEngInternalInventory(this, 5, 64);

    private final AppEngInternalInventory botRow =
            new AppEngInternalInventory(this, 5, 64);

    private final Random r = new Random();

    private final CombinedInternalInventory combInv =
            new CombinedInternalInventory(topRow, midRow, botRow);

    private final Map<InternalInventory, Integer> progress =
            new IdentityHashMap<>(
                    Map.of(
                            topRow, 0,
                            midRow, 0,
                            botRow, 0
                    )
            );

    private final Map<InternalInventory, CrystalGrowthRecipe> cachedRecipes =
            new IdentityHashMap<>();

    private final Set<InternalInventory> toRemove =
            new HashSet<>();

    private boolean hasInitialised = false;

    private IUpgradeInventory upgrades;

    private boolean isWorking;

    /*
     * Sides on which the Crystal Growth Chamber currently
     * has an actual AE2 grid connection.
     */
    private EnumSet<Direction> connectedSides =
            EnumSet.noneOf(Direction.class);

    public BECrystalGrowth(BlockPos pos, BlockState state) {
        super(AE2.CRYSTAL_GROWTH_BE.get(), pos, state);

        this.upgrades = UpgradeInventories.forMachine(
                AE2.CRYSTAL_GROWTH.get(),
                5,
                this::saveChanges
        );

        var filter = new FilteredInventory();

        this.extInventory =
                new FilteredInternalInventory(combInv, filter);

        this.getMainNode()
        		.setInWorldNode(true)
                .setIdlePowerUsage(0)
                .addService(IGridTickable.class, this);

        this.setInternalMaxPower(1600);
        
    }

    @Override
    public TickingRequest getTickingRequest(IGridNode node) {
        return new TickingRequest(
                1,
                20,
                false,
                true
        );
    }

    public int getTopProg() {
        return progress.get(topRow);
    }

    public int getMidProg() {
        return progress.get(midRow);
    }

    public int getBotProg() {
        return progress.get(botRow);
    }

    public boolean isWorking() {
        return isWorking;
    }

    /**
     * Returns true if the AE2 grid is connected through this side.
     */
    public boolean isConnected(Direction direction) {
        return connectedSides.contains(direction);
    }

    /**
     * Updates the list of sides through which this block entity
     * currently has an actual AE2 grid connection.
     */
    public void updateConnectedSides() {
        if (level == null || level.isClientSide()) {
            return;
        }

        IGridNode gridNode = getMainNode().getNode();
        
        

        if (gridNode == null) {
            return;
        }
        

        EnumSet<Direction> newSides =
                EnumSet.copyOf(
                        gridNode.getConnectedSides()
                );


        if (!connectedSides.equals(newSides)) {
            connectedSides = newSides;
            markForUpdate();
        }
    }

    public boolean hasWork() {
        if (!hasInitialised) {
            initCache();
            hasInitialised = true;
        }

        return !cachedRecipes.isEmpty();
    }

    private int howManyFull() {
        int full = 0;

        for (InternalInventory inv : progress.keySet()) {
            if (inv.getStackInSlot(4).getCount() == 64) {
                full++;
            }
        }

        return full;
    }

    @Override
    public TickRateModulation tickingRequest(
            IGridNode node,
            int ticksSinceLastCall
    ) {

        /*
         * Update the AE2 cable connection state before doing
         * the normal crystal-growth processing.
         */
        updateConnectedSides();

        if (isWorking()) {
            getMainNode().ifPresent(iGrid -> {
                int speedFactor =
                        1 + this.upgrades.getInstalledUpgrades(
                                AEItems.SPEED_CARD
                        );

                IEnergyService eg = iGrid.getEnergyService();
                IEnergySource src = this;

                final int powerConsumption =
                        10 * speedFactor
                                * (cachedRecipes.size() - howManyFull());

                final double powerThreshold =
                        powerConsumption - 0.01;

                double powerReq =
                        this.extractAEPower(
                                powerConsumption,
                                Actionable.SIMULATE,
                                PowerMultiplier.CONFIG
                        );

                if (powerReq <= powerThreshold) {
                    src = eg;

                    powerReq =
                            eg.extractAEPower(
                                    powerConsumption,
                                    Actionable.SIMULATE,
                                    PowerMultiplier.CONFIG
                            );
                }

                if (powerReq > powerThreshold) {
                    if (!isWorking()) {
                        isWorking = true;
                        markForUpdate();
                    }

                    src.extractAEPower(
                            powerConsumption,
                            Actionable.MODULATE,
                            PowerMultiplier.CONFIG
                    );

                    cachedRecipes.forEach((inventory, recipe) -> {
                        if (recipe == null) {
                            return;
                        }

                        int d = progress.get(inventory);

                        if (d >= 100) {
                            final int crystalOutputSlot = 4;

                            ItemStack resultItem =
                                    recipe.getResultItem(
                                            RegistryAccess.EMPTY
                                    );

                            if (inventory.insertItem(
                                    crystalOutputSlot,
                                    resultItem,
                                    true
                            ).getCount() != 0) {
                                return;
                            }

                            int inputSlot = 2;

                            while (
                                    inputSlot >= 1
                                            && inventory
                                                    .getStackInSlot(inputSlot)
                                                    .isEmpty()
                            ) {
                                inputSlot--;
                            }

                            ItemStack stack =
                                    inventory.getStackInSlot(inputSlot);

                            if (stack.isEmpty()) {
                                progress.put(inventory, 0);
                                return;
                            }

                            boolean shouldDegrade =
                                    r.nextInt(12) == 0
                                            && !recipe.isFlawless(stack);

                            int degradationSlot =
                                    inputSlot + 1;

                            Item degradationItem =
                                    recipe.nextStage(stack);

                            boolean canDegrade = false;

                            if (
                                    shouldDegrade
                                            && degradationItem != Items.AIR
                            ) {
                                ItemStack degradationStack =
                                        new ItemStack(degradationItem);

                                if (inputSlot == 2) {
                                    degradationSlot = 3;
                                }

                                canDegrade =
                                        inventory.insertItem(
                                                degradationSlot,
                                                degradationStack,
                                                true
                                        ).getCount() == 0;
                            }

                            inventory.insertItem(
                                    crystalOutputSlot,
                                    resultItem,
                                    false
                            );

                            if (canDegrade) {
                                inventory
                                        .getStackInSlot(inputSlot)
                                        .shrink(1);

                                ItemStack degradationStack =
                                        new ItemStack(degradationItem);

                                inventory.insertItem(
                                        degradationSlot,
                                        degradationStack,
                                        false
                                );
                            }

                            progress.put(inventory, 0);
                            saveChanges();

                        } else {
                            if (
                                    inventory
                                            .getStackInSlot(4)
                                            .getCount() != 64
                            ) {
                                progress.put(
                                        inventory,
                                        d + speedFactor
                                );
                            }
                        }
                    });
                }
            });
        }

        clearEmptyCache();
        matchWork();

        return hasWork()
                ? TickRateModulation.URGENT
                : TickRateModulation.SLEEP;
    }

    @Override
    public void onReady() {
        super.onReady();
        onGridConnectableSidesChanged();
    }
    

    private void clearEmptyCache() {
        for (InternalInventory inv : toRemove) {
            cachedRecipes.remove(inv);
            progress.put(inv, 0);
        }

        toRemove.clear();
    }

    private void initCache() {
        for (InternalInventory inv : progress.keySet()) {
            if (hasIngredients(inv)) {
                for (ItemStack stack : inv) {
                    if (stack.isEmpty()) {
                        continue;
                    }

                    cachedRecipes.put(
                            inv,
                            CrystalGrowthRecipe.getRecipefromStack(
                                    getLevel(),
                                    stack
                            )
                    );

                    break;
                }
            }
        }
    }

    @Override
    protected boolean readFromStream(FriendlyByteBuf data) {
        var c = super.readFromStream(data);

        var oldWorking = isWorking();
        var newWorking = data.readBoolean();

        if (oldWorking != newWorking) {
            isWorking = newWorking;
        }

        int connectedSideMask = data.readUnsignedByte();

        connectedSides =
                EnumSet.noneOf(Direction.class);

        for (Direction direction : Direction.values()) {
            if ((connectedSideMask &
                    (1 << direction.ordinal())) != 0) {

                connectedSides.add(direction);
            }
        }

        for (int i = 0; i < this.combInv.size(); i++) {
            this.combInv.setItemDirect(
                    i,
                    data.readItem()
            );
        }

        return c;
    }

    @Override
    protected void writeToStream(FriendlyByteBuf data) {
        super.writeToStream(data);

        data.writeBoolean(isWorking());

        int connectedSideMask = 0;

        for (Direction direction : connectedSides) {
            connectedSideMask |=
                    1 << direction.ordinal();
        }

        data.writeByte(connectedSideMask);

        for (int i = 0; i < this.combInv.size(); i++) {
            data.writeItem(
                    combInv.getStackInSlot(i)
            );
        }
    }

    @Nullable
    @Override
    public InternalInventory getSubInventory(ResourceLocation id) {
        if (id.equals(ISegmentedInventory.STORAGE)) {
            return this.getInternalInventory();

        } else if (id.equals(ISegmentedInventory.UPGRADES)) {
            return this.upgrades;
        }

        return super.getSubInventory(id);
    }

    @Override
    public void saveAdditional(CompoundTag data) {
        super.saveAdditional(data);

        this.upgrades.writeToNBT(
                data,
                "upgrades"
        );

        data.putBoolean(
                "working",
                isWorking
        );

        data.putIntArray(
                "progress",
                new int[]{
                        getTopProg(),
                        getMidProg(),
                        getBotProg()
                }
        );
    }

    @Override
    public void loadTag(CompoundTag data) {
        super.loadTag(data);

        this.upgrades.readFromNBT(
                data,
                "upgrades"
        );

        this.isWorking =
                data.getBoolean("working");

        int[] savedProgress =
                data.getIntArray("progress");

        this.progress.put(
                topRow,
                savedProgress[0]
        );

        this.progress.put(
                midRow,
                savedProgress[1]
        );

        this.progress.put(
                botRow,
                savedProgress[2]
        );
    }

    @Override
    public void addAdditionalDrops(
            Level level,
            BlockPos pos,
            java.util.List<ItemStack> drops
    ) {
        super.addAdditionalDrops(
                level,
                pos,
                drops
        );

        for (var upgrade : upgrades) {
            drops.add(upgrade);
        }
    }

    @Override
    public InternalInventory getInternalInventory() {
        return combInv;
    }

    @Override
    public InternalInventory getExposedInventoryForSide(
            Direction side
    ) {
        return extInventory;
    }

    @Override
    public void onChangeInventory(
            InternalInventory inv,
            int slot
    ) {
        CrystalGrowthRecipe recipe =
                CrystalGrowthRecipe.getRecipefromStack(
                        this.level,
                        inv.getStackInSlot(slot)
                );

        if (
                cachedRecipes.get(inv) != recipe
                        && recipe != null
        ) {
            cachedRecipes.put(
                    inv,
                    recipe
            );

            progress.put(
                    inv,
                    0
            );

        } else if (!hasIngredients(inv)) {
            toRemove.add(inv);
        }

        if (!this.isWorking()) {
            this.markForUpdate();
        }

        getMainNode().ifPresent(
                (grid, node) ->
                        grid.getTickManager()
                                .wakeDevice(node)
        );
    }

    public boolean hasIngredients(
            InternalInventory inv
    ) {
        for (int i = 0; i <= 2; i++) {
            if (!inv.getStackInSlot(i).isEmpty()) {
                return true;
            }
        }

        return false;
    }

    public void matchWork() {
        if (isWorking() != hasWork()) {
            isWorking = hasWork();
            this.markForUpdate();
        }
    }

    @Override
    public IUpgradeInventory getUpgrades() {
        return upgrades;
    }

    public class FilteredInventory
            implements IAEItemFilter {

        private static final Set<Integer> EXTRACT_SLOTS =
                Set.of(
                        3, 4,
                        8, 9,
                        13, 14
                );

        @Override
        public boolean allowExtract(
                InternalInventory inv,
                int slot,
                int amount
        ) {
            return EXTRACT_SLOTS.contains(slot);
        }

        @Override
        public boolean allowInsert(
                InternalInventory inv,
                int slot,
                ItemStack stack
        ) {
            CrystalGrowthRecipe recipe =
                    CrystalGrowthRecipe.getRecipefromStack(
                            getLevel(),
                            stack
                    );

            if (recipe == null) {
                return false;
            }

            switch (slot) {
                case 0, 5, 10 -> {
                    return recipe.getFlawlessCrystal().test(stack)
                            || recipe.getFlawedCrystal().test(stack);
                }

                case 1, 6, 11 -> {
                    return recipe.getChippedCrystal().test(stack);
                }

                case 2, 7, 12 -> {
                    return recipe.getDamagedCrystal().test(stack);
                }

                case 3, 8, 13 -> {
                    return false;
                }

                case 4, 9, 14 -> {
                    return false;
                }

                default -> {
                    return false;
                }
            }
        }
    }
    

    private static final int ANIMATION_FRAMES = 20;
    private static final int TICKS_PER_FRAME = 3;

    private long animationStartTick = -1;
    private boolean animationWasWorking = false;

    public int getAnimationFrame() {
    if (level == null || !level.isClientSide()) {
        return 0;
    }

    //spawnLightningParticle();

    boolean working = isWorking();

    if (!working) {
        animationStartTick = -1;
        animationWasWorking = false;
        return 0;
    }

    if (!animationWasWorking || animationStartTick < 0) {
        animationStartTick = level.getGameTime();
        animationWasWorking = true;
        return 0;
    }

    long elapsedTicks =
            level.getGameTime() - animationStartTick;

    return (int) (
            (elapsedTicks / TICKS_PER_FRAME)
                    % ANIMATION_FRAMES
    );
}    
    
    /*
    private void spawnLightningParticle() {
        if (level == null || !level.isClientSide()) {
            return;
        }

        if (!isWorking()) {
            return;
        }

        if (level.getGameTime() % 3 != 0) {
            return;
        }

        level.addParticle(
                DragonsHoard.CRYSTAL_GROWTH_LIGHTNING.get(),
                worldPosition.getX() + 0.5D,
                worldPosition.getY() + 0.5D,
                worldPosition.getZ() + 0.5D,
                0.0D,
                0.0D,
                0.0D
        );
    }    
    
    */
    
    @Override
    public void onMainNodeStateChanged(IGridNodeListener.State reason) {
        super.onMainNodeStateChanged(reason);

        if (level != null && !level.isClientSide()) {
        	onGridConnectableSidesChanged();
            updateConnectedSides();
        }
    }
    
    @Override
    public Set<Direction> getGridConnectableSides(BlockOrientation orientation) {
        if (level == null) {
            return EnumSet.noneOf(Direction.class);
        }

        EnumSet<Direction> sides = EnumSet.noneOf(Direction.class);

        for (Direction direction : Direction.values()) {
            BlockPos neighborPos = worldPosition.relative(direction);

            IPart centerPart = PartHelper.getPart(level, neighborPos, null);

            if (centerPart instanceof ICablePart) {
                sides.add(direction);
            }
        }

        return sides;
    }

    
    public void onNeighborChanged() {
    	
        onGridConnectableSidesChanged();
        updateConnectedSides();
    }
    
    

}