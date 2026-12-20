
package dragonshoard.arboretum.apiculture.multiblock;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.apiculture.BeeManager;
import dragonshoard.arboretum.api.apiculture.DefaultBeeListener;
import dragonshoard.arboretum.api.apiculture.DefaultBeeModifier;
import dragonshoard.arboretum.api.apiculture.IBee;
import dragonshoard.arboretum.api.apiculture.IBeeGenome;
import dragonshoard.arboretum.api.apiculture.IBeeHousing;
import dragonshoard.arboretum.api.apiculture.IBeeListener;
import dragonshoard.arboretum.api.apiculture.IBeeModifier;
import dragonshoard.arboretum.api.apiculture.IBeeRoot;
import dragonshoard.arboretum.api.apiculture.IHiveFrame;
import dragonshoard.arboretum.api.multiblock.IAlvearyComponent;
import dragonshoard.arboretum.api.multiblock.IAlvearyController;
import dragonshoard.arboretum.api.multiblock.IMultiblockComponent;
import dragonshoard.arboretum.apiculture.blocks.BlockAlvearyType;
import dragonshoard.arboretum.apiculture.gui.ContainerAlvearyFrame;
import dragonshoard.arboretum.apiculture.gui.GuiAlvearyFrame;
import dragonshoard.arboretum.apiculture.inventory.InventoryAlvearyFrame;
import dragonshoard.arboretum.core.inventory.IInventoryAdapter;
import dragonshoard.arboretum.registration.MenuRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

public class TileAlvearyFrame extends TileAlveary
        implements IAlvearyComponent.BeeModifier,
        IAlvearyComponent.BeeListener,
        IMultiblockComponent.HasInventory {

    private final InventoryAlvearyFrame inventory;
    private final IBeeModifier beeModifier;
    private final IBeeListener beeListener;

    public TileAlvearyFrame(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state) {

        super(type, pos, state, BlockAlvearyType.FRAME);

        this.inventory = new InventoryAlvearyFrame(this);
        this.beeModifier = new FrameBeeModifier(inventory);
        this.beeListener = new FrameBeeListener(this, inventory);
    }

    @Override
    public IInventoryAdapter getInternalInventory() {
        return inventory;
    }

    @Override
    public IBeeModifier getBeeModifier() {
        return beeModifier;
    }

    @Override
    public IBeeListener getBeeListener() {
        return beeListener;
    }

    @Nullable
    @Override
    @OnlyIn(Dist.CLIENT)
    public AbstractContainerScreen<?> getGui(Player player, int data) {
        ContainerAlvearyFrame container = new ContainerAlvearyFrame(
                MenuRegistry.ALVEARY_FRAME.get(),
                player.containerMenu.containerId,
                player.getInventory(),
                this
        );

        return new GuiAlvearyFrame(
                player.getInventory(),
                this,
                container
        );
    }

    @Nullable
    @Override
    public AbstractContainerMenu getContainer(Player player, int data) {
        return getContainer(player, player.containerMenu.containerId, data);
    }

    @Nullable
    @Override
    public AbstractContainerMenu getContainer(
            Player player,
            int containerId,
            int data) {

        return new ContainerAlvearyFrame(
                MenuRegistry.ALVEARY_FRAME.get(),
                containerId,
                player.getInventory(),
                this
        );
    }

    @Nullable
    private static IHiveFrame getHiveFrame(InventoryAlvearyFrame inventory) {
        ItemStack stack = inventory.getStackInSlot(
                InventoryAlvearyFrame.SLOT_FRAME);

        if (!stack.isEmpty() && stack.getItem() instanceof IHiveFrame frame) {
            return frame;
        }

        return null;
    }


private static class FrameBeeModifier extends DefaultBeeModifier {
    private final InventoryAlvearyFrame inventory;

    private FrameBeeModifier(InventoryAlvearyFrame inventory) {
        this.inventory = inventory;
    }

    @Nullable
    private IHiveFrame getFrame() {
        return TileAlvearyFrame.getHiveFrame(inventory);
    }

    private ItemStack getFrameStack() {
        return inventory.getStackInSlot(
                InventoryAlvearyFrame.SLOT_FRAME);
    }

    @Nullable
    private IBeeModifier getFrameModifier() {
        IHiveFrame frame = getFrame();

        return frame == null
                ? null
                : frame.getBeeModifier(getFrameStack());
    }

    @Override
    public float getTerritoryModifier(
            IBeeGenome genome,
            float currentModifier) {
        IBeeModifier modifier = getFrameModifier();
        return modifier == null ? 1.0F
                : modifier.getTerritoryModifier(genome, currentModifier);
    }

    @Override
    public float getMutationModifier(
            IBeeGenome genome,
            IBeeGenome mate,
            float currentModifier) {
        IBeeModifier modifier = getFrameModifier();
        return modifier == null ? 1.0F
                : modifier.getMutationModifier(genome, mate, currentModifier);
    }

    @Override
    public float getLifespanModifier(
            IBeeGenome genome,
            @Nullable IBeeGenome mate,
            float currentModifier) {
        IBeeModifier modifier = getFrameModifier();
        return modifier == null ? 1.0F
                : modifier.getLifespanModifier(genome, mate, currentModifier);
    }

    @Override
    public float getProductionModifier(
            IBeeGenome genome,
            float currentModifier) {
        IBeeModifier modifier = getFrameModifier();
        return modifier == null ? 1.0F
                : modifier.getProductionModifier(genome, currentModifier);
    }

    @Override
    public float getFloweringModifier(
            IBeeGenome genome,
            float currentModifier) {
        IBeeModifier modifier = getFrameModifier();
        return modifier == null ? 1.0F
                : modifier.getFloweringModifier(genome, currentModifier);
    }

    @Override
    public float getGeneticDecay(
            IBeeGenome genome,
            float currentModifier) {
        IBeeModifier modifier = getFrameModifier();
        return modifier == null ? 1.0F
                : modifier.getGeneticDecay(genome, currentModifier);
    }

    @Override
    public boolean isSealed() {
        IBeeModifier modifier = getFrameModifier();
        return modifier != null && modifier.isSealed();
    }

    @Override
    public boolean isSelfLighted() {
        IBeeModifier modifier = getFrameModifier();
        return modifier != null && modifier.isSelfLighted();
    }

    @Override
    public boolean isSunlightSimulated() {
        IBeeModifier modifier = getFrameModifier();
        return modifier != null && modifier.isSunlightSimulated();
    }

    @Override
    public boolean isHellish() {
        IBeeModifier modifier = getFrameModifier();
        return modifier != null && modifier.isHellish();
    }
}


    private static class FrameBeeListener extends DefaultBeeListener {
        private final TileAlvearyFrame tile;
        private final InventoryAlvearyFrame inventory;

        private FrameBeeListener(
                TileAlvearyFrame tile,
                InventoryAlvearyFrame inventory) {
            this.tile = tile;
            this.inventory = inventory;
        }

        @Override
        public void wearOutEquipment(int amount) {
            IHiveFrame frame = getHiveFrame(inventory);
            if (frame == null) {
                return;
            }

            Level level = tile.getLevel();
            if (level == null || level.isClientSide) {
                return;
            }

            IAlvearyController controller =
                    tile.getMultiblockLogic().getController();

            if (controller == null) {
                return;
            }

            ItemStack queenStack = controller.getBeeInventory().getQueen();
            if (queenStack.isEmpty()) {
                return;
            }

            IBeeRoot beeRoot = BeeManager.beeRoot;
            IBee queen = beeRoot.getMember(queenStack);
            if (queen == null) {
                return;
            }

            int wear = Math.round(
                    amount * 5
                            * beeRoot.getBeekeepingMode(level).getWearModifier()
            );

            ItemStack frameStack = inventory.getStackInSlot(
                    InventoryAlvearyFrame.SLOT_FRAME);

            ItemStack frameUsed = frame.frameUsed(
                    (IBeeHousing) controller,
                    frameStack,
                    queen,
                    wear
            );

            inventory.setInventorySlotContents(
                    InventoryAlvearyFrame.SLOT_FRAME,
                    frameUsed
            );
        }
    }
}
