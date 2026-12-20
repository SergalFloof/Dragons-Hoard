
package dragonshoard.arboretum.apiculture.multiblock;

import javax.annotation.Nullable;
import java.util.Map.Entry;
import java.util.Random;
import java.util.Stack;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import dragonshoard.arboretum.api.apiculture.BeeManager;
import dragonshoard.arboretum.api.apiculture.EnumBeeType;
import dragonshoard.arboretum.api.apiculture.IBee;
import dragonshoard.arboretum.api.multiblock.IAlvearyComponent;
import dragonshoard.arboretum.api.multiblock.IMultiblockComponent;
import dragonshoard.arboretum.apiculture.blocks.BlockAlvearyType;
import dragonshoard.arboretum.apiculture.inventory.InventorySwarmer;
import dragonshoard.arboretum.apiculture.worldgen.Hive;
import dragonshoard.arboretum.apiculture.worldgen.HiveDecorator;
import dragonshoard.arboretum.apiculture.worldgen.HiveDescriptionSwarmer;
import dragonshoard.arboretum.core.inventory.IInventoryAdapter;
import dragonshoard.arboretum.core.network.packets.PacketActiveUpdate;
import dragonshoard.arboretum.core.utils.NetworkUtil;
import dragonshoard.core.util.CoreItemStackUtil;
import dragonshoard.core.world.IActivatable;

public class TileAlvearySwarmer extends TileAlveary
        implements IActivatable,
        IAlvearyComponent.Active,
        IMultiblockComponent.HasInventory {

    private static final String TAG_ACTIVE = "Active";
    private static final String TAG_PENDING_SPAWNS = "PendingSpawns";

    private final InventorySwarmer inventory;
    private final Stack<ItemStack> pendingSpawns = new Stack<>();

    private boolean active;

    public TileAlvearySwarmer(
            BlockEntityType<?> tileEntityType,
            BlockPos pos,
            net.minecraft.world.level.block.state.BlockState state) {

        super(tileEntityType, pos, state, BlockAlvearyType.SWARMER);

        this.inventory = new InventorySwarmer(this);
    }

    /* Inventory */

    @Override
    public IInventoryAdapter getInternalInventory() {
        return inventory;
    }

    @Override
    public boolean allowsAutomation() {
        return true;
    }

    /* Updating */

    @Override
    public void updateServer(int tickCount) {
        if (!pendingSpawns.isEmpty()) {
            setActive(true);

            if (tickCount % 1000 == 0) {
                trySpawnSwarm();
            }
        } else {
            setActive(false);
        }

        if (tickCount % 500 != 0) {
            return;
        }

        ItemStack princessStack = getPrincessStack();

        if (princessStack == null) {
            return;
        }

        int chance = consumeInducerAndGetChance();

        if (chance == 0) {
            return;
        }

        Level level = getLevel();

        if (level == null || level.isClientSide) {
            return;
        }

        // Try to spawn a princess.
        if (level.getRandom().nextInt(1000) >= chance) {
            return;
        }

        IBee princess = BeeManager.beeRoot.getMember(princessStack);

        if (princess == null) {
            return;
        }

        princess.setIsNatural(false);

        pendingSpawns.push(
                BeeManager.beeRoot.getMemberStack(
                        princess,
                        EnumBeeType.PRINCESS
                )
        );

        setChanged();
    }

    @Override
    public void updateClient(int tickCount) {
        // No client-side ticking required.
    }

    @Nullable
    private ItemStack getPrincessStack() {
        if (getMultiblockLogic().getController() == null) {
            return null;
        }

        ItemStack princessStack =
                getMultiblockLogic().getController()
                        .getBeeInventory()
                        .getQueen();

        if (princessStack != null
                && !princessStack.isEmpty()
                && BeeManager.beeRoot.isMated(princessStack)) {
            return princessStack;
        }

        return null;
    }

    private int consumeInducerAndGetChance() {
        for (int slotIndex = 0;
                slotIndex < inventory.getSizeInventory();
                slotIndex++) {

            ItemStack stack = inventory.getStackInSlot(slotIndex);

            if (stack.isEmpty()) {
                continue;
            }

            for (Entry<ItemStack, Integer> entry
                    : BeeManager.inducers.entrySet()) {

                if (CoreItemStackUtil.isIdenticalItem(entry.getKey(), stack)) {
                    inventory.decrStackSize(slotIndex, 1);
                    setChanged();

                    return entry.getValue();
                }
            }
        }

        return 0;
    }

    private void trySpawnSwarm() {
        Level level = getLevel();

        if (level == null || level.isClientSide || pendingSpawns.isEmpty()) {
            return;
        }

        ItemStack toSpawn = pendingSpawns.peek();

        HiveDescriptionSwarmer hiveDescription =
                new HiveDescriptionSwarmer(toSpawn);

        Hive hive = new Hive(hiveDescription);

        BlockPos pos = getBlockPos();

        int x = pos.getX() + level.getRandom().nextInt(80) - 40;
        int z = pos.getZ() + level.getRandom().nextInt(80) - 40;

        // HiveDecorator currently accepts java.util.Random.
        Random random = new Random(level.getRandom().nextLong());

        if (HiveDecorator.tryGenHive(level, random, x, z, hive)) {
            pendingSpawns.pop();
            setChanged();
        }
    }

    /* Network */

    @Override
    protected void encodeDescriptionPacket(CompoundTag packetData) {
        super.encodeDescriptionPacket(packetData);
        packetData.putBoolean(TAG_ACTIVE, active);
    }

    @Override
    protected void decodeDescriptionPacket(CompoundTag packetData) {
        super.decodeDescriptionPacket(packetData);
        setActive(packetData.getBoolean(TAG_ACTIVE));
    }

    /* Saving and loading */

    @Override
    public void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);

        tag.putBoolean(TAG_ACTIVE, active);

        ListTag pendingTag = new ListTag();

        for (int i = 0; i < pendingSpawns.size(); i++) {
            ItemStack stack = pendingSpawns.get(i);

            if (stack.isEmpty()) {
                continue;
            }

            CompoundTag stackTag = new CompoundTag();
            stackTag.putByte("Slot", (byte) i);
            stack.save(stackTag);

            pendingTag.add(stackTag);
        }

        tag.put(TAG_PENDING_SPAWNS, pendingTag);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);

        setActive(tag.getBoolean(TAG_ACTIVE));
        pendingSpawns.clear();

        ListTag pendingTag = tag.getList(
                TAG_PENDING_SPAWNS,
                Tag.TAG_COMPOUND
        );

        for (int i = 0; i < pendingTag.size(); i++) {
            CompoundTag stackTag = pendingTag.getCompound(i);
            ItemStack stack = ItemStack.of(stackTag);

            if (!stack.isEmpty()) {
                pendingSpawns.push(stack);
            }
        }
    }

    /* Active state */

    @Override
    public boolean isActive() {
        return active;
    }

    @Override
    public void setActive(boolean active) {
        if (this.active == active) {
            return;
        }

        this.active = active;

        Level level = getLevel();

        if (level != null && !level.isClientSide) {
            NetworkUtil.sendNetworkPacket(
                    new PacketActiveUpdate(this),
                    getBlockPos(),
                    level
            );
        }

        setChanged();
    }

    /* GUI */

    @Override
    @Nullable
    public AbstractContainerScreen<?> getGui(Player player, int data) {
        // TODO: Connect the migrated Swarmer screen.
        return null;
    }

    @Override
    @Nullable
    public AbstractContainerMenu getContainer(Player player, int data) {
        // TODO: Connect the registered Swarmer menu type.
        return null;
    }
}
