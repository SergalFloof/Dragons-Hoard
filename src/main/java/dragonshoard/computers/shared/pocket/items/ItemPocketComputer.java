package dragonshoard.computers.shared.pocket.items;

import dragonshoard.computers.DragonsComputers;
import dragonshoard.computers.api.filesystem.IMount;
import dragonshoard.computers.api.media.IMedia;
import dragonshoard.computers.api.pocket.IPocketUpgrade;
import dragonshoard.computers.shared.common.IColouredItem;
import dragonshoard.computers.shared.computer.blocks.ComputerState;
import dragonshoard.computers.shared.computer.core.ClientComputer;
import dragonshoard.computers.shared.computer.core.ComputerFamily;
import dragonshoard.computers.shared.computer.core.ServerComputer;
import dragonshoard.computers.shared.computer.items.IComputerItem;
import dragonshoard.computers.shared.pocket.apis.PocketAPI;
import dragonshoard.computers.shared.pocket.core.PocketServerComputer;
import dragonshoard.computers.shared.pocket.inventory.ContainerPocketComputer;
import dragonshoard.computers.shared.registry.MenuRegistration;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkHooks;

import net.minecraft.ChatFormatting;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.SimpleMenuProvider;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import java.util.List;
import java.util.Objects;

public class ItemPocketComputer extends Item
    implements IComputerItem, IMedia, IColouredItem
{
    private static final String TAG_COMPUTER_ID = "computerID";
    private static final String TAG_INSTANCE_ID = "instanceID";
    private static final String TAG_SESSION_ID = "sessionID";
    private static final String TAG_UPGRADE = "upgrade";
    private static final String TAG_UPGRADE_INFO = "upgrade_info";
    private static final String TAG_COLOUR = "colour";

    public ItemPocketComputer()
    {
        super(new Item.Properties().stacksTo(1));
    }

    // ---------------------------------------------------------------------
    // Item creation
    // ---------------------------------------------------------------------

    public ItemStack create(
        int id,
        @Nullable String label,
        int colour,
        ComputerFamily family,
        @Nullable IPocketUpgrade upgrade
    )
    {
        if (family != ComputerFamily.Normal
            && family != ComputerFamily.Advanced)
        {
            return ItemStack.EMPTY;
        }

        ItemStack result = new ItemStack(this);

        result.setDamageValue(
            family == ComputerFamily.Advanced ? 1 : 0
        );

        if (id >= 0 || upgrade != null)
        {
            CompoundTag tag = result.getOrCreateTag();

            if (id >= 0)
            {
                tag.putInt(TAG_COMPUTER_ID, id);
            }

            if (upgrade != null)
            {
                tag.putString(
                    TAG_UPGRADE,
                    upgrade.getUpgradeID().toString()
                );
            }
        }

        if (label != null)
        {
            result.setHoverName(Component.literal(label));
        }

        if (colour != -1)
        {
            result.getOrCreateTag().putInt(TAG_COLOUR, colour);
        }

        return result;
    }

    // ---------------------------------------------------------------------
    // Creative inventory
    // ---------------------------------------------------------------------

    public void addCreativeItems(NonNullList<ItemStack> items)
    {
        addCreativeItems(items, ComputerFamily.Normal);
        addCreativeItems(items, ComputerFamily.Advanced);
    }

    private void addCreativeItems(
        NonNullList<ItemStack> items,
        ComputerFamily family
    )
    {
        items.add(
            PocketComputerItemFactory.create(
                -1,
                null,
                -1,
                family,
                null
            )
        );

        for (IPocketUpgrade upgrade : DragonsComputers.getVanillaPocketUpgrades())
        {
            items.add(
                PocketComputerItemFactory.create(
                    -1,
                    null,
                    -1,
                    family,
                    upgrade
                )
            );
        }
    }

    // ---------------------------------------------------------------------
    // Inventory ticking
    // ---------------------------------------------------------------------

    @Override
    public void inventoryTick(
        ItemStack stack,
        Level level,
        Entity entity,
        int slot,
        boolean selected
    )
    {
        if (!level.isClientSide)
        {
            Player player = entity instanceof Player
                ? (Player) entity
                : null;

            PocketServerComputer computer = createServerComputer(
                level,
                player,
                entity,
                stack
            );

            if (computer != null)
            {
                IPocketUpgrade upgrade = getUpgrade(stack);

                computer.keepAlive();
                computer.setWorld(level);
                computer.updateValues(entity, stack, upgrade);

                int id = computer.getID();

                if (id != getComputerID(stack))
                {
                    setComputerID(stack, id);

                    if (player != null)
                    {
                        player.getInventory().setChanged();
                    }
                }

                String label = computer.getLabel();

                if (!Objects.equals(label, getLabel(stack)))
                {
                    setLabel(stack, label);

                    if (player != null)
                    {
                        player.getInventory().setChanged();
                    }
                }

                if (upgrade != null)
                {
                    upgrade.update(
                        computer,
                        computer.getPeripheral(2)
                    );
                }
            }
        }
        else
        {
            createClientComputer(stack);
        }
    }

    // ---------------------------------------------------------------------
    // Right-click interaction
    // ---------------------------------------------------------------------

    @Override
    @Nonnull
    public InteractionResultHolder<ItemStack> use(
        Level level,
        Player player,
        InteractionHand hand
    )
    {
        ItemStack stack = player.getItemInHand(hand);

        if (!level.isClientSide)
        {
            PocketServerComputer computer = createServerComputer(
                level,
                player,
                player,
                stack
            );

            boolean stop = false;

            if (computer != null)
            {
                computer.turnOn();

                IPocketUpgrade upgrade = getUpgrade(stack);

                if (upgrade != null)
                {
                    computer.updateValues(player, stack, upgrade);

                    stop = upgrade.onRightClick(
                        level,
                        computer,
                        computer.getPeripheral(2)
                    );
                }
            }

            if (!stop && player instanceof ServerPlayer serverPlayer)
            {
                NetworkHooks.openScreen(
                    serverPlayer,
                    new SimpleMenuProvider(
                        (containerId, inventory, menuPlayer) ->
                            new ContainerPocketComputer(
                                MenuRegistration.POCKET_COMPUTER.get(),
                                containerId,
                                inventory,
                                hand
                            ),
                        stack.getHoverName()
                    ),
                    data -> data.writeEnum(hand)
                );
            }
        }

        return InteractionResultHolder.sidedSuccess(
            stack,
            level.isClientSide
        );
    }

    // ---------------------------------------------------------------------
    // Display name
    // ---------------------------------------------------------------------

    @Override
    @Nonnull
    public Component getName(ItemStack stack)
    {
        String baseString =
            getFamily(stack) == ComputerFamily.Advanced
                ? "item.dragons_computers.advanced_pocket_computer"
                : "item.dragons_computers.pocket_computer";

        IPocketUpgrade upgrade = getUpgrade(stack);

        if (upgrade != null)
        {
            return Component.translatable(
                baseString + ".upgraded.name",
                Component.translatable(
                    upgrade.getUnlocalisedAdjective()
                )
            );
        }

        return Component.translatable(baseString);
    }

    // ---------------------------------------------------------------------
    // Tooltip
    // ---------------------------------------------------------------------

    @Override
    public void appendHoverText(
        ItemStack stack,
        @Nullable Level level,
        List<Component> tooltip,
        TooltipFlag flag
    )
    {
        super.appendHoverText(stack, level, tooltip, flag);

        if (flag.isAdvanced())
        {
            int id = getComputerID(stack);

            if (id >= 0)
            {
                tooltip.add(
                    Component.literal("(Computer ID: " + id + ")")
                        .withStyle(ChatFormatting.GRAY)
                );
            }
        }
    }

    // ---------------------------------------------------------------------
    // Server computer management
    // ---------------------------------------------------------------------

    @Nullable
    private PocketServerComputer createServerComputer(
        Level level,
        @Nullable Player player,
        @Nullable Entity entity,
        @Nonnull ItemStack stack
    )
    {
        if (level.isClientSide)
        {
            return null;
        }

        PocketServerComputer computer;

        int instanceID = getInstanceID(stack);
        int sessionID = getSessionID(stack);

        int correctSessionID =
            DragonsComputers.serverComputerRegistry.getSessionID();

        if (instanceID >= 0
            && sessionID == correctSessionID
            && DragonsComputers.serverComputerRegistry.contains(instanceID))
        {
            computer = (PocketServerComputer)
                DragonsComputers.serverComputerRegistry.get(instanceID);
        }
        else
        {
            if (instanceID < 0 || sessionID != correctSessionID)
            {
                instanceID =
                    DragonsComputers.serverComputerRegistry.getUnusedInstanceID();

                setInstanceID(stack, instanceID);
                setSessionID(stack, correctSessionID);
            }

            int computerID = getComputerID(stack);

            if (computerID < 0)
            {
                computerID = DragonsComputers.createUniqueNumberedSaveDir(
                    level,
                    "computer"
                );

                setComputerID(stack, computerID);
            }

            computer = new PocketServerComputer(
                level,
                computerID,
                getLabel(stack),
                instanceID,
                getFamily(stack)
            );

            computer.updateValues(
                entity,
                stack,
                getUpgrade(stack)
            );

            computer.addAPI(new PocketAPI(computer));

            DragonsComputers.serverComputerRegistry.add(
                instanceID,
                computer
            );

            if (player != null)
            {
                player.getInventory().setChanged();
            }
        }

        computer.setWorld(level);

        return computer;
    }

    public ServerComputer getServerComputer(ItemStack stack)
    {
        int instanceID = getInstanceID(stack);

        if (instanceID >= 0)
        {
            return DragonsComputers.serverComputerRegistry.get(instanceID);
        }

        return null;
    }

    // ---------------------------------------------------------------------
    // Client computer management
    // ---------------------------------------------------------------------

    public ClientComputer createClientComputer(ItemStack stack)
    {
        int instanceID = getInstanceID(stack);

        if (instanceID >= 0)
        {
            if (!DragonsComputers.clientComputerRegistry.contains(instanceID))
            {
                DragonsComputers.clientComputerRegistry.add(
                    instanceID,
                    new ClientComputer(instanceID)
                );
            }

            return DragonsComputers.clientComputerRegistry.get(instanceID);
        }

        return null;
    }

    @Nullable
    private ClientComputer getClientComputer(ItemStack stack)
    {
        int instanceID = getInstanceID(stack);

        if (instanceID >= 0)
        {
            return DragonsComputers.clientComputerRegistry.get(instanceID);
        }

        return null;
    }

    // ---------------------------------------------------------------------
    // IComputerItem
    // ---------------------------------------------------------------------

    @Override
    public int getComputerID(ItemStack stack)
    {
        CompoundTag tag = stack.getTag();

        if (tag != null && tag.contains(TAG_COMPUTER_ID, Tag.TAG_INT))
        {
            return tag.getInt(TAG_COMPUTER_ID);
        }

        return -1;
    }

    private void setComputerID(ItemStack stack, int computerID)
    {
        stack.getOrCreateTag().putInt(TAG_COMPUTER_ID, computerID);
    }

    @Override
    @Nullable
    public String getLabel(ItemStack stack)
    {
        if (stack.hasCustomHoverName())
        {
            return stack.getHoverName().getString();
        }

        return null;
    }

    @Override
    public ComputerFamily getFamily(ItemStack stack)
    {
        return stack.getDamageValue() == 1
            ? ComputerFamily.Advanced
            : ComputerFamily.Normal;
    }

    // ---------------------------------------------------------------------
    // IMedia
    // ---------------------------------------------------------------------

    @Override
    public boolean setLabel(ItemStack stack, @Nullable String label)
    {
        if (label != null)
        {
            stack.setHoverName(Component.literal(label));
        }
        else
        {
            stack.resetHoverName();
        }

        return true;
    }

    @Override
    @Nullable
    public String getAudioTitle(ItemStack stack)
    {
        return null;
    }

    @Override
    @Nullable
    public SoundEvent getAudio(ItemStack stack)
    {
        return null;
    }

    @Override
    @Nullable
    public IMount createDataMount(
        ItemStack stack,
        Level level
    )
    {
        ServerComputer computer = createServerComputer(
            level,
            null,
            null,
            stack
        );

        if (computer != null)
        {
            return computer.getRootMount();
        }

        return null;
    }

    // ---------------------------------------------------------------------
    // Instance and session IDs
    // ---------------------------------------------------------------------

    private int getInstanceID(ItemStack stack)
    {
        CompoundTag tag = stack.getTag();

        if (tag != null && tag.contains(TAG_INSTANCE_ID, Tag.TAG_INT))
        {
            return tag.getInt(TAG_INSTANCE_ID);
        }

        return -1;
    }

    private void setInstanceID(ItemStack stack, int instanceID)
    {
        stack.getOrCreateTag().putInt(TAG_INSTANCE_ID, instanceID);
    }

    private int getSessionID(ItemStack stack)
    {
        CompoundTag tag = stack.getTag();

        if (tag != null && tag.contains(TAG_SESSION_ID, Tag.TAG_INT))
        {
            return tag.getInt(TAG_SESSION_ID);
        }

        return -1;
    }

    private void setSessionID(ItemStack stack, int sessionID)
    {
        stack.getOrCreateTag().putInt(TAG_SESSION_ID, sessionID);
    }

    // ---------------------------------------------------------------------
    // Client display state
    // ---------------------------------------------------------------------

    @OnlyIn(Dist.CLIENT)
    public ComputerState getState(ItemStack stack)
    {
        ClientComputer computer = getClientComputer(stack);

        if (computer != null && computer.isOn())
        {
            return computer.isCursorDisplayed()
                ? ComputerState.Blinking
                : ComputerState.On;
        }

        return ComputerState.Off;
    }

    @OnlyIn(Dist.CLIENT)
    public int getLightState(ItemStack stack)
    {
        ClientComputer computer = getClientComputer(stack);

        if (computer != null && computer.isOn())
        {
            CompoundTag computerNBT = computer.getUserData();

            if (computerNBT != null
                && computerNBT.contains(
                    "modemLight",
                    Tag.TAG_ANY_NUMERIC
                ))
            {
                return computerNBT.getInt("modemLight");
            }
        }

        return -1;
    }

    // ---------------------------------------------------------------------
    // Pocket upgrades
    // ---------------------------------------------------------------------

    @Nullable
    public IPocketUpgrade getUpgrade(ItemStack stack)
    {
        CompoundTag tag = stack.getTag();

        if (tag == null)
        {
            return null;
        }

        if (tag.contains(TAG_UPGRADE, Tag.TAG_STRING))
        {
            return DragonsComputers.getPocketUpgrade(
                tag.getString(TAG_UPGRADE)
            );
        }

        // Legacy upgrade ID compatibility.
        if (tag.contains(TAG_UPGRADE, Tag.TAG_ANY_NUMERIC))
        {
            int id = tag.getInt(TAG_UPGRADE);

            if (id == 1)
            {
                return DragonsComputers.getPocketUpgrade(
                    "dragons_computers:wireless_modem"
                );
            }
        }

        return null;
    }

    public void setUpgrade(
        ItemStack stack,
        @Nullable IPocketUpgrade upgrade
    )
    {
        CompoundTag tag = stack.getOrCreateTag();

        if (upgrade == null)
        {
            tag.remove(TAG_UPGRADE);
        }
        else
        {
            tag.putString(
                TAG_UPGRADE,
                upgrade.getUpgradeID().toString()
            );
        }

        tag.remove(TAG_UPGRADE_INFO);
    }

    @Nonnull
    public CompoundTag getUpgradeInfo(ItemStack stack)
    {
        CompoundTag tag = stack.getOrCreateTag();

        if (tag.contains(TAG_UPGRADE_INFO, Tag.TAG_COMPOUND))
        {
            return tag.getCompound(TAG_UPGRADE_INFO);
        }

        CompoundTag subTag = new CompoundTag();

        tag.put(TAG_UPGRADE_INFO, subTag);

        return subTag;
    }

    // ---------------------------------------------------------------------
    // IColouredItem
    // ---------------------------------------------------------------------

    @Override
    public int getColour(ItemStack stack)
    {
        CompoundTag tag = stack.getTag();

        if (tag != null
            && tag.contains(TAG_COLOUR, Tag.TAG_ANY_NUMERIC))
        {
            return tag.getInt(TAG_COLOUR);
        }

        return -1;
    }

    @Override
    public ItemStack setColour(ItemStack stack, int colour)
    {
        ItemStack copy = stack.copy();

        setColourDirect(copy, colour);

        return copy;
    }

    public void setColourDirect(ItemStack stack, int colour)
    {
        CompoundTag tag = stack.getTag();

        if (colour == -1)
        {
            if (tag != null)
            {
                tag.remove(TAG_COLOUR);
            }
        }
        else
        {
            stack.getOrCreateTag().putInt(TAG_COLOUR, colour);
        }
    }
}