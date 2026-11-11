
package dragonshoard.forestry.storage.items;

import com.google.common.base.Preconditions;

import javax.annotation.Nullable;
import java.util.List;

import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.client.gui.screens.Screen;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.items.IItemHandler;

import dragonshoard.forestry.api.core.IModelManager;
import dragonshoard.forestry.api.core.IItemModelRegister;
import dragonshoard.forestry.api.storage.BackpackStowEvent;
import dragonshoard.forestry.api.storage.EnumBackpackType;
import dragonshoard.forestry.api.storage.IBackpackDefinition;
import dragonshoard.forestry.core.config.Config;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.gui.GuiHandler;
import dragonshoard.forestry.core.inventory.ItemHandlerInventoryManipulator;
import dragonshoard.forestry.core.inventory.ItemInventory;
import dragonshoard.forestry.core.inventory.StandardStackFilters;
import dragonshoard.forestry.core.items.IColoredItem;
import dragonshoard.forestry.core.items.ItemWithGui;
import dragonshoard.forestry.core.tiles.TileUtil;
import dragonshoard.forestry.core.utils.Translator;
import dragonshoard.forestry.storage.BackpackMode;
import dragonshoard.forestry.storage.gui.ContainerBackpack;
import dragonshoard.forestry.storage.gui.GuiBackpack;
import dragonshoard.forestry.storage.gui.GuiBackpackT2;
import dragonshoard.forestry.storage.inventory.ItemInventoryBackpack;

public class ItemBackpack extends ItemWithGui
        implements IColoredItem, IItemModelRegister {

    private static final ResourceLocation BACKPACK_MODE =
            new ResourceLocation(Constants.MOD_ID, "backpack_mode");

    private final IBackpackDefinition definition;
    private final EnumBackpackType type;

    public ItemBackpack(IBackpackDefinition definition, EnumBackpackType type) {
        Preconditions.checkNotNull(
                definition,
                "Backpack must have a backpack definition."
        );
        Preconditions.checkNotNull(
                type,
                "Backpack must have a backpack type."
        );

        this.definition = definition;
        this.type = type;
    }

    public IBackpackDefinition getDefinition() {
        return definition;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(
            Level level,
            Player player,
            InteractionHand hand
    ) {
        ItemStack heldItem = player.getItemInHand(hand);

        if (player.isShiftKeyDown()) {
            switchMode(heldItem);
        } else if (!level.isClientSide) {
            GuiHandler.openGui(player, this, type.ordinal());
        }

        return InteractionResultHolder.sidedSuccess(
                heldItem,
                level.isClientSide
        );
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (getInventoryHit(
                context.getLevel(),
                context.getClickedPos(),
                context.getClickedFace()
        ) != null) {
            return InteractionResult.SUCCESS;
        }

        return InteractionResult.FAIL;
    }

    @Override
    public InteractionResult onItemUseFirst(
            ItemStack stack,
            UseOnContext context
    ) {
        Player player = context.getPlayer();

        if (player != null && player.isShiftKeyDown()) {
            return evaluateTileHit(
                    stack,
                    player,
                    context.getLevel(),
                    context.getClickedPos(),
                    context.getClickedFace()
            ) ? InteractionResult.PASS : InteractionResult.FAIL;
        }

        return InteractionResult.PASS;
    }

    public static void tryStowing(
            Player player,
            ItemStack backpackStack,
            ItemStack stack
    ) {
        if (getMode(backpackStack) == BackpackMode.LOCKED) {
            return;
        }

        if (!(backpackStack.getItem() instanceof ItemBackpack backpack)) {
            return;
        }

        ItemInventory inventory = new ItemInventoryBackpack(
                player,
                backpack.getBackpackSize(),
                backpackStack
        );

        if (MinecraftForge.EVENT_BUS.post(
                new BackpackStowEvent(
                        player,
                        backpack.getDefinition(),
                        inventory,
                        stack
                )
        )) {
            return;
        }

        if (stack.isEmpty()) {
            return;
        }

        IItemHandler itemHandler = inventory.getItemHandler();
        ItemHandlerInventoryManipulator manipulator =
                new ItemHandlerInventoryManipulator(itemHandler);

        ItemStack remainder = manipulator.addStack(stack);

        stack.setCount(remainder == null ? 0 : remainder.getCount());
    }

    private static void switchMode(ItemStack itemStack) {
        BackpackMode mode = getMode(itemStack);
        int nextMode = mode.ordinal() + 1;

        if (!Config.enableBackpackResupply
                && nextMode == BackpackMode.RESUPPLY.ordinal()) {
            nextMode++;
        }

        nextMode %= BackpackMode.values().length;
        itemStack.setDamageValue(nextMode);
    }

    @Nullable
    private static IItemHandler getInventoryHit(
            Level level,
            BlockPos pos,
            net.minecraft.core.Direction side
    ) {
        var targeted = TileUtil.getTile(level, pos);
        return TileUtil.getInventoryFromTile(targeted, side);
    }

    private boolean evaluateTileHit(
            ItemStack stack,
            Player player,
            Level level,
            BlockPos pos,
            net.minecraft.core.Direction side
    ) {
        IItemHandler inventory = getInventoryHit(level, pos, side);

        if (inventory == null) {
            return false;
        }

        if (inventory.getSlots() <= 0) {
            return true;
        }

        if (!level.isClientSide) {
            ItemInventoryBackpack backpackInventory =
                    new ItemInventoryBackpack(
                            player,
                            getBackpackSize(),
                            stack
                    );

            BackpackMode mode = getMode(stack);

            if (mode == BackpackMode.RECEIVE) {
                receiveFromChest(backpackInventory, inventory);
            } else {
                transferToChest(backpackInventory, inventory);
            }
        }

        return true;
    }

    private static void transferToChest(
            ItemInventoryBackpack backpackInventory,
            IItemHandler target
    ) {
        ItemHandlerInventoryManipulator manipulator =
                new ItemHandlerInventoryManipulator(
                        backpackInventory.getItemHandler()
                );

        manipulator.transferStacks(target, StandardStackFilters.ALL);
    }

    private void receiveFromChest(
            ItemInventoryBackpack backpackInventory,
            IItemHandler target
    ) {
        ItemHandlerInventoryManipulator manipulator =
                new ItemHandlerInventoryManipulator(target);

        manipulator.transferStacks(
                backpackInventory.getItemHandler(),
                definition.getFilter()
        );
    }

    public int getBackpackSize() {
        return getSlotsForType(type);
    }

    @Override
    public void appendHoverText(
            ItemStack itemStack,
            @Nullable Level level,
            List<Component> tooltip,
            TooltipFlag flag
    ) {
        super.appendHoverText(itemStack, level, tooltip, flag);

        int occupied = ItemInventory.getOccupiedSlotCount(itemStack);

        BackpackMode mode = getMode(itemStack);
        String infoKey = mode.getUnlocalizedInfo();

        if (infoKey != null) {
            tooltip.add(Component.translatable(infoKey));
        }

        String slotInfo = Translator.translateToLocal("for.gui.slots")
                .replace("%USED", String.valueOf(occupied))
                .replace("%SIZE", String.valueOf(getBackpackSize()));

        tooltip.add(Component.literal(slotInfo));
    }

    @Override
    public Component getName(ItemStack itemStack) {
        return Component.literal(definition.getName(itemStack));
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void registerModel(Item item, IModelManager manager) {
        // The item model JSON selects the correct visual model using
        // the backpack_mode item property.
        manager.registerItemModel(item, 0);

        ItemProperties.register(
                item,
                BACKPACK_MODE,
                (stack, level, entity, seed) -> getMode(stack).ordinal()
        );
    }

    @Override
    public int getColorFromItemstack(ItemStack itemStack, int tintIndex) {
        if (tintIndex == 0) {
            return definition.getPrimaryColour();
        } else if (tintIndex == 1) {
            return definition.getSecondaryColour();
        }

        return 0xFFFFFF;
    }

    private static int getSlotsForType(EnumBackpackType type) {
        return switch (type) {
            case NATURALIST -> Constants.SLOTS_BACKPACK_APIARIST;
            case WOVEN -> Constants.SLOTS_BACKPACK_WOVEN;
            case NORMAL -> Constants.SLOTS_BACKPACK_DEFAULT;
        };
    }

    public static BackpackMode getMode(ItemStack backpack) {
        Preconditions.checkArgument(
                backpack.getItem() instanceof ItemBackpack,
                "Item must be a backpack"
        );

        int damage = backpack.getDamageValue();

        if (damage >= 3) {
            return BackpackMode.RESUPPLY;
        } else if (damage >= 2) {
            return BackpackMode.RECEIVE;
        } else if (damage >= 1) {
            return BackpackMode.LOCKED;
        }

        return BackpackMode.NORMAL;
    }

    @Override
    public AbstractContainerMenu getContainer(
            int containerId,
            Player player,
            ItemStack heldItem,
            int data
    ) {
        if (data < 0 || data >= EnumBackpackType.values().length) {
            return null;
        }

        return switch (EnumBackpackType.values()[data]) {
            case NORMAL -> new ContainerBackpack(
                    containerId,
                    player,
                    ContainerBackpack.Size.DEFAULT,
                    heldItem
            );
            case WOVEN -> new ContainerBackpack(
                    containerId,
                    player,
                    ContainerBackpack.Size.T2,
                    heldItem
            );
            case NATURALIST -> null;
        };
    }

    @Override
    public boolean shouldCauseReequipAnimation(
            ItemStack oldStack,
            ItemStack newStack,
            boolean slotChanged
    ) {
        Item oldItem = oldStack.getItem();
        Item newItem = newStack.getItem();

        return oldItem != newItem
                || getMode(oldStack) != getMode(newStack);
    }

    @Nullable
    @Override
    @OnlyIn(Dist.CLIENT)
    public Screen getGui(Player player, ItemStack heldItem, int data) {
        if (data < 0 || data >= EnumBackpackType.values().length) {
            return null;
        }

        EnumBackpackType backpackType = EnumBackpackType.values()[data];

        return switch (backpackType) {
        case NORMAL -> new GuiBackpack(
                new ContainerBackpack(
                        player,
                        ContainerBackpack.Size.DEFAULT,
                        heldItem
                ),
                player.getInventory(),
                heldItem.getHoverName()
        );

        case WOVEN -> new GuiBackpackT2(
                new ContainerBackpack(
                        player,
                        ContainerBackpack.Size.T2,
                        heldItem
                ),
                player.getInventory(),
                heldItem.getHoverName()
        );
            default -> null;
        };
    }

    @Nullable
    @Override
    public AbstractContainerMenu getContainer(
            Player player,
            ItemStack heldItem,
            int data
    ) {
        if (data < 0 || data >= EnumBackpackType.values().length) {
            return null;
        }

        EnumBackpackType backpackType = EnumBackpackType.values()[data];

        return switch (backpackType) {
            case NORMAL -> new ContainerBackpack(
                    player,
                    ContainerBackpack.Size.DEFAULT,
                    heldItem
            );
            case WOVEN -> new ContainerBackpack(
                    player,
                    ContainerBackpack.Size.T2,
                    heldItem
            );
            default -> null;
        };
    }
}
