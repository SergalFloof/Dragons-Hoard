
package dragonshoard.arboretum.apiculture;

import com.google.common.base.Preconditions;

import javax.annotation.Nullable;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.Stack;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import dragonshoard.arboretum.api.apiculture.BeeManager;
import dragonshoard.arboretum.api.apiculture.EnumBeeType;
import dragonshoard.arboretum.api.apiculture.IApiaristTracker;
import dragonshoard.arboretum.api.apiculture.IBee;
import dragonshoard.arboretum.api.apiculture.IBeeGenome;
import dragonshoard.arboretum.api.apiculture.IBeeHousing;
import dragonshoard.arboretum.api.apiculture.IBeeHousingInventory;
import dragonshoard.arboretum.api.apiculture.IBeeListener;
import dragonshoard.arboretum.api.apiculture.IBeeModifier;
import dragonshoard.arboretum.api.apiculture.IBeekeepingLogic;
import dragonshoard.arboretum.api.core.IErrorLogic;
import dragonshoard.arboretum.api.core.IErrorState;
import dragonshoard.arboretum.api.genetics.IEffectData;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.arboretum.apiculture.network.packets.PacketBeeLogicActive;
import dragonshoard.arboretum.apiculture.network.packets.PacketBeeLogicActiveEntity;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.errors.EnumErrorCode;
import dragonshoard.arboretum.core.utils.NetworkUtil;
import dragonshoard.arboretum.registration.ItemRegistration;
import dragonshoard.core.util.Log;

public class BeekeepingLogic implements IBeekeepingLogic {

    private static final int TOTAL_BREEDING_TIME = Constants.APIARY_BREEDING_TIME;

    private final IBeeHousing housing;
    private final IBeeModifier beeModifier;
    private final IBeeListener beeListener;

    private int beeProgress;
    private int beeProgressMax;

    private int queenWorkCycleThrottle;

    private IEffectData[] effectData = new IEffectData[2];

    private final Stack<ItemStack> spawn = new Stack<>();

    private final HasFlowersCache hasFlowersCache = new HasFlowersCache();
    private final QueenCanWorkCache queenCanWorkCache = new QueenCanWorkCache();
    private final PollenHandler pollenHandler = new PollenHandler();

    // Client state
    private boolean active;

    @Nullable
    private IBee queen;

    // Used to detect server changes and synchronize the client queen.
    private ItemStack queenStack = ItemStack.EMPTY;

    public BeekeepingLogic(IBeeHousing housing) {
        this.housing = housing;
        this.beeModifier = BeeManager.beeRoot.createBeeHousingModifier(housing);
        this.beeListener = BeeManager.beeRoot.createBeeHousingListener(housing);
    }

    /* SAVING AND LOADING */

    @Override
    public void readFromNBT(CompoundTag tag) {
        beeProgress = tag.getInt("BreedingTime");
        queenWorkCycleThrottle = tag.getInt("Throttle");

        queenStack = tag.contains("queen", Tag.TAG_COMPOUND)
                ? ItemStack.of(tag.getCompound("queen"))
                : ItemStack.EMPTY;

        queen = BeeManager.beeRoot.getMember(queenStack);

        setActive(tag.getBoolean("Active"));

        hasFlowersCache.readFromNBT(tag);

        spawn.clear();

        ListTag offspring = tag.getList("Offspring", Tag.TAG_COMPOUND);

        for (int i = 0; i < offspring.size(); i++) {
            spawn.add(ItemStack.of(offspring.getCompound(i)));
        }
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag tag) {
        tag.putInt("BreedingTime", beeProgress);
        tag.putInt("Throttle", queenWorkCycleThrottle);

        if (!queenStack.isEmpty()) {
            tag.put("queen", queenStack.save(new CompoundTag()));
        }

        tag.putBoolean("Active", active);

        hasFlowersCache.writeToNBT(tag);

        Stack<ItemStack> spawnCopy = new Stack<>();
        spawnCopy.addAll(spawn);

        ListTag offspring = new ListTag();

        while (!spawnCopy.isEmpty()) {
            offspring.add(spawnCopy.pop().save(new CompoundTag()));
        }

        tag.put("Offspring", offspring);

        return tag;
    }

    @Override
    public void writeData(FriendlyByteBuf data) {
        data.writeBoolean(active);

        if (active) {
            data.writeItem(queenStack);
            hasFlowersCache.writeData(data);
        }
    }

    @Override
    public void readData(FriendlyByteBuf data) throws IOException {
        boolean newActive = data.readBoolean();

        setActive(newActive);

        if (newActive) {
            queenStack = data.readItem();
            queen = BeeManager.beeRoot.getMember(queenStack);
            hasFlowersCache.readData(data);
        }
    }

    /* ACTIVATABLE */

    private void setActive(boolean active) {
        if (this.active == active) {
            return;
        }

        this.active = active;

        syncToClient();
    }

    /* UPDATING */

    @Override
    public boolean canWork() {
        IErrorLogic errorLogic = housing.getErrorLogic();
        errorLogic.clearErrors();

        IBeeHousingInventory beeInventory = housing.getBeeInventory();

        boolean hasSpace = addPendingProducts(beeInventory, spawn);
        errorLogic.setCondition(!hasSpace, EnumErrorCode.NO_SPACE_INVENTORY);

        ItemStack currentQueenStack = beeInventory.getQueen();
        EnumBeeType beeType = BeeManager.beeRoot.getType(currentQueenStack);

        // Check if we're breeding.
        if (beeType == EnumBeeType.PRINCESS) {
            boolean hasDrone = BeeManager.beeRoot.isDrone(beeInventory.getDrone());

            errorLogic.setCondition(!hasDrone, EnumErrorCode.NO_DRONE);

            // Not active while breeding, so no bee FX.
            setActive(false);

            return !errorLogic.hasErrors();
        }

        if (beeType == EnumBeeType.QUEEN) {
            if (!isQueenAlive(currentQueenStack)) {
                IBee dyingQueen = BeeManager.beeRoot.getMember(currentQueenStack);

                if (dyingQueen != null) {
                    Collection<ItemStack> spawned =
                            killQueen(dyingQueen, housing, beeListener);

                    spawn.addAll(spawned);
                }

                currentQueenStack = ItemStack.EMPTY;
            }
        } else {
            currentQueenStack = ItemStack.EMPTY;
        }

        if (this.queenStack != currentQueenStack) {
            if (!currentQueenStack.isEmpty()) {
                this.queen = BeeManager.beeRoot.getMember(currentQueenStack);

                if (this.queen != null) {
                    hasFlowersCache.onNewQueen(queen, housing);
                }
            } else {
                this.queen = null;
            }

            this.queenStack = currentQueenStack;
            queenCanWorkCache.clear();
        }

        if (errorLogic.setCondition(queen == null, EnumErrorCode.NO_QUEEN)) {
            setActive(false);
            beeProgress = 0;
            return false;
        }

        Set<IErrorState> queenErrors =
                queenCanWorkCache.queenCanWork(queen, housing);

        for (IErrorState errorState : queenErrors) {
            errorLogic.setCondition(true, errorState);
        }

        hasFlowersCache.update(queen, housing);

        boolean hasFlowers = hasFlowersCache.hasFlowers();
        boolean flowerCacheNeedsSync = hasFlowersCache.needsSync();

        errorLogic.setCondition(!hasFlowers, EnumErrorCode.NO_FLOWER);

        boolean canWork = !errorLogic.hasErrors();

        if (active != canWork) {
            setActive(canWork);
        } else if (flowerCacheNeedsSync) {
            syncToClient();
        }

        return canWork;
    }

    @Override
    public void doWork() {
        IBeeHousingInventory beeInventory = housing.getBeeInventory();

        ItemStack queenStack = beeInventory.getQueen();
        EnumBeeType beeType = BeeManager.beeRoot.getType(queenStack);

        if (beeType == EnumBeeType.PRINCESS) {
            tickBreed();
        } else if (beeType == EnumBeeType.QUEEN) {
            queenWorkTick(queen, queenStack);
        }
    }

    @Override
    public void clearCachedValues() {
        Level level = getLevel(housing);

        if (level != null && !level.isClientSide) {
            queenCanWorkCache.clear();

            canWork();

            if (queen != null) {
                hasFlowersCache.forceLookForFlowers(queen, housing);
            }
        }
    }

    private void queenWorkTick(@Nullable IBee queen, ItemStack queenStack) {
        if (queen == null) {
            beeProgress = 0;
            beeProgressMax = 0;
            return;
        }

        // Effects only fire when the queen can work.
        effectData = queen.doEffect(effectData, housing);

        // Work cycles are throttled rather than occurring every game tick.
        queenWorkCycleThrottle++;

        if (queenWorkCycleThrottle >= ModuleApiculture.ticksPerBeeWorkCycle) {
            queenWorkCycleThrottle = 0;

            doProduction(queen, housing, beeListener);

            Level level = requireLevel(housing);

            List<BlockState> flowers = hasFlowersCache.getFlowers(level);

            if (flowers.size() < ModuleApiculture.maxFlowersSpawnedPerHive) {
                BlockPos flowerPos = queen.plantFlowerRandom(housing, flowers);

                if (flowerPos != null) {
                    hasFlowersCache.addFlowerPos(flowerPos);
                }
            }

            pollenHandler.doPollination(queen, housing, beeListener);

            // Age the queen.
            IBeeGenome mate = Preconditions.checkNotNull(queen.getMate());

            float lifespanModifier =
                    beeModifier.getLifespanModifier(
                            queen.getGenome(),
                            mate,
                            1.0f
                    );

            queen.age(level, lifespanModifier);

            // Write the changed queen back into its item stack.
            queenStack.setTag(queen.writeToNBT(new CompoundTag()));

            housing.getBeeInventory().setQueen(queenStack);
        }

        beeProgress = queen.getHealth();
        beeProgressMax = queen.getMaxHealth();
    }

    private static void doProduction(
            IBee queen,
            IBeeHousing beeHousing,
            IBeeListener beeListener
    ) {
        List<ItemStack> products = queen.produceStacks(beeHousing);

        beeListener.wearOutEquipment(1);

        IBeeHousingInventory beeInventory = beeHousing.getBeeInventory();

        for (ItemStack stack : products) {
            beeInventory.addProduct(stack, false);
        }
    }

    private static boolean addPendingProducts(
            IBeeHousingInventory beeInventory,
            Stack<ItemStack> spawn
    ) {
        boolean housingHasSpace = true;

        while (!spawn.isEmpty()) {
            ItemStack next = spawn.peek();

            if (beeInventory.addProduct(next, true)) {
                spawn.pop();
            } else {
                housingHasSpace = false;
                break;
            }
        }

        return housingHasSpace;
    }

    /**
     * Checks if a queen is alive without reading the whole bee NBT.
     */
    private static boolean isQueenAlive(ItemStack queenStack) {
        if (queenStack.isEmpty()) {
            return false;
        }

        CompoundTag tag = queenStack.getTag();

        if (tag == null) {
            return false;
        }

        return tag.getInt("Health") > 0;
    }

    /* BREEDING */

    private void tickBreed() {
        beeProgressMax = TOTAL_BREEDING_TIME;

        IBeeHousingInventory beeInventory = housing.getBeeInventory();

        ItemStack droneStack = beeInventory.getDrone();
        ItemStack princessStack = beeInventory.getQueen();

        EnumBeeType droneType = BeeManager.beeRoot.getType(droneStack);
        EnumBeeType princessType = BeeManager.beeRoot.getType(princessStack);

        if (droneType != EnumBeeType.DRONE
                || princessType != EnumBeeType.PRINCESS) {
            beeProgress = 0;
            return;
        }

        if (beeProgress < TOTAL_BREEDING_TIME) {
            beeProgress++;
        }

        if (beeProgress < TOTAL_BREEDING_TIME) {
            return;
        }

        // Mate and replace the princess with a queen.
        IBee princess = BeeManager.beeRoot.getMember(princessStack);
        IBee drone = BeeManager.beeRoot.getMember(droneStack);

        if (princess == null || drone == null) {
            beeProgress = 0;
            return;
        }

        princess.mate(drone);

        queenStack = new ItemStack(ItemRegistration.BEE_QUEEN_GE.get());
        queenStack.setTag(princess.writeToNBT(new CompoundTag()));

        beeInventory.setQueen(queenStack);

        // Register the new queen with the breeding tracker.
        Level level = requireLevel(housing);

        BeeManager.beeRoot
                .getBreedingTracker(level, housing.getOwner())
                .registerQueen(princess);

        // Remove the drone.
        beeInventory.getDrone().shrink(1);

        // Reset breeding time.
        queen = princess;
        hasFlowersCache.onNewQueen(queen, housing);

        beeProgress = princess.getHealth();
        beeProgressMax = princess.getMaxHealth();
    }

    private static Collection<ItemStack> killQueen(
            IBee queen,
            IBeeHousing beeHousing,
            IBeeListener beeListener
    ) {
        IBeeHousingInventory beeInventory = beeHousing.getBeeInventory();

        Collection<ItemStack> offspring;

        if (queen.canSpawn()) {
            offspring = spawnOffspring(queen, beeHousing);

            beeListener.onQueenDeath();

            beeInventory.getQueen().setCount(0);
            beeInventory.setQueen(ItemStack.EMPTY);
        } else {
            Log.warning(
                    "Tried to spawn offspring off an unmated queen. "
                            + "Devolving her to a princess."
            );

            ItemStack convert =
                    new ItemStack(ItemRegistration.BEE_PRINCESS_GE.get());

            convert.setTag(queen.writeToNBT(new CompoundTag()));

            offspring = Collections.singleton(convert);

            beeInventory.setQueen(ItemStack.EMPTY);
        }

        return offspring;
    }

    /**
     * Creates the succeeding princess and between one and three drones.
     */
    private static Collection<ItemStack> spawnOffspring(
            IBee queen,
            IBeeHousing beeHousing
    ) {
        Level level = requireLevel(beeHousing);

        Stack<ItemStack> offspring = new Stack<>();

        IApiaristTracker breedingTracker =
                BeeManager.beeRoot.getBreedingTracker(
                        level,
                        beeHousing.getOwner()
                );

        // Princess.
        boolean secondPrincess =
                level.random.nextInt(10000)
                        < ModuleApiculture.getSecondPrincessChance() * 100;

        int count = secondPrincess ? 2 : 1;

        while (count > 0) {
            count--;

            IBee heiress = queen.spawnPrincess(beeHousing);

            if (heiress != null) {
                ItemStack princess =
                        BeeManager.beeRoot.getMemberStack(
                                heiress,
                                EnumBeeType.PRINCESS
                        );

                breedingTracker.registerPrincess(heiress);
                offspring.push(princess);
            }
        }

        // Drones.
        List<IBee> drones = queen.spawnDrones(beeHousing);

        for (IBee drone : drones) {
            ItemStack droneStack =
                    BeeManager.beeRoot.getMemberStack(
                            drone,
                            EnumBeeType.DRONE
                    );

            breedingTracker.registerDrone(drone);
            offspring.push(droneStack);
        }

        IBeeHousingInventory beeInventory = beeHousing.getBeeInventory();

        Collection<ItemStack> pendingOffspring = new ArrayList<>();

        while (!offspring.isEmpty()) {
            ItemStack spawned = offspring.pop();

            if (!beeInventory.addProduct(spawned, true)) {
                pendingOffspring.add(spawned);
            }
        }

        return pendingOffspring;
    }

    /* CLIENT SYNCHRONIZATION */

    @Override
    public void syncToClient() {
        Level level = getLevel(housing);

        if (level == null || level.isClientSide) {
            return;
        }

        if (housing instanceof Entity housingEntity) {
            NetworkUtil.sendNetworkPacket(
                    new PacketBeeLogicActiveEntity(housing, housingEntity),
                    housingEntity.blockPosition(),
                    level
            );
        } else {
            NetworkUtil.sendNetworkPacket(
                    new PacketBeeLogicActive(housing),
                    housing.getCoordinates(),
                    level
            );
        }
    }

    @Override
    public void syncToClient(ServerPlayer player) {
        Level level = getLevel(housing);

        if (level == null || level.isClientSide) {
            return;
        }

        if (housing instanceof BlockEntity) {
            NetworkUtil.sendToPlayer(
                    new PacketBeeLogicActive(housing),
                    player
            );
        } else if (housing instanceof Entity housingEntity) {
            NetworkUtil.sendToPlayer(
                    new PacketBeeLogicActiveEntity(housing, housingEntity),
                    player
            );
        }
    }

    @Override
    public int getBeeProgressPercent() {
        if (beeProgressMax == 0) {
            return 0;
        }

        return Math.round(beeProgress * 100.0f / beeProgressMax);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public boolean canDoBeeFX() {
        return !Minecraft.getInstance().isPaused() && active;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void doBeeFX() {
        if (queen != null) {
            queen.doFX(effectData, housing);
        }
    }

    @Override
    public List<BlockPos> getFlowerPositions() {
        return hasFlowersCache.getFlowerCoords();
    }

    /* WORLD ACCESS */

    @Nullable
    private static Level getLevel(IBeeHousing housing) {
        // IBeeHousing extends ILocatable, so this also supports multiblock
        // controllers that are not themselves entities or block entities.
        return housing.getWorldObj();
    }

    private static Level requireLevel(IBeeHousing housing) {
        Level level = getLevel(housing);

        if (level == null) {
            throw new IllegalStateException(
                    "Bee housing is not attached to a level"
            );
        }

        return level;
    }

    /* QUEEN WORK CACHE */

    private static class QueenCanWorkCache {

        private static final int TICKS_PER_CHECK = 10;

        private Set<IErrorState> queenCanWorkCached = Collections.emptySet();
        private int queenCanWorkCooldown;

        public Set<IErrorState> queenCanWork(
                IBee queen,
                IBeeHousing beeHousing
        ) {
            if (queenCanWorkCooldown <= 0) {
                queenCanWorkCached = queen.getCanWork(beeHousing);
                queenCanWorkCooldown = TICKS_PER_CHECK;
            } else {
                queenCanWorkCooldown--;
            }

            return queenCanWorkCached;
        }

        public void clear() {
            queenCanWorkCached = Collections.emptySet();
            queenCanWorkCooldown = 0;
        }
    }

    /* POLLEN */

    private static class PollenHandler {

        private static final int MAX_POLLINATION_ATTEMPTS = 20;

        @Nullable
        private IIndividual pollen;

        private int attemptedPollinations;

        public void doPollination(
                IBee queen,
                IBeeHousing beeHousing,
                IBeeListener beeListener
        ) {
            // Get pollen if none is available yet.
            if (pollen == null) {
                attemptedPollinations = 0;

                pollen = queen.retrievePollen(beeHousing);

                if (pollen != null && beeListener.onPollenRetrieved(pollen)) {
                    pollen = null;
                }
            }

            if (pollen != null) {
                attemptedPollinations++;

                if (queen.pollinateRandom(beeHousing, pollen)
                        || attemptedPollinations >= MAX_POLLINATION_ATTEMPTS) {
                    pollen = null;
                }
            }
        }
    }
}
