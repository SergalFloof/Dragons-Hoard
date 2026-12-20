package dan200.computercraft;

import dan200.computercraft.api.filesystem.IMount;
import dan200.computercraft.api.filesystem.IWritableMount;
import dan200.computercraft.api.media.IMedia;
import dan200.computercraft.api.media.IMediaProvider;
import dan200.computercraft.api.network.IPacketNetwork;
import dan200.computercraft.api.peripheral.IPeripheral;
import dan200.computercraft.api.peripheral.IPeripheralProvider;
import dan200.computercraft.api.pocket.IPocketUpgrade;
import dan200.computercraft.api.redstone.IBundledRedstoneProvider;
import dan200.computercraft.core.apis.AddressPredicate;
import dan200.computercraft.shared.common.DefaultBundledRedstoneProvider;
import dan200.computercraft.shared.computer.core.ClientComputerRegistry;
import dan200.computercraft.shared.computer.core.ServerComputerRegistry;
import dan200.computercraft.shared.network.ComputerCraftPacket;
import dan200.computercraft.shared.peripheral.modem.WirelessNetwork;
import dan200.computercraft.shared.pocket.peripherals.PocketModem;
import dan200.computercraft.shared.pocket.peripherals.PocketSpeaker;
import dan200.computercraft.shared.proxy.IComputerCraftProxy;
import dan200.computercraft.shared.registry.BlockEntityRegistration;
import dan200.computercraft.shared.registry.BlockRegistration;
import dan200.computercraft.shared.registry.CreativeTabRegistration;
import dan200.computercraft.shared.registry.ItemRegistration;
import dan200.computercraft.shared.registry.MenuRegistration;
import dan200.computercraft.shared.registry.RecipeRegistration;
import dan200.computercraft.shared.util.CreativeTabMain;
import dan200.computercraft.shared.util.InventoryUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import javax.annotation.Nonnull;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Mod(ComputerCraft.MOD_ID)
public class ComputerCraft
{
    public static final String MOD_ID = "computercraft";
    public static final String LOWER_ID = "computercraft";

    public static final int diskDriveGUIID = 100;
    public static final int computerGUIID = 101;
    public static final int printerGUIID = 102;
    public static final int printoutGUIID = 105;
    public static final int pocketComputerGUIID = 106;

    public static final int terminalWidth_computer = 51;
    public static final int terminalHeight_computer = 19;

    public static final int terminalWidth_pocketComputer = 26;
    public static final int terminalHeight_pocketComputer = 20;

    public static boolean http_enable = true;
    public static boolean enableLanSendFrom;
    public static AddressPredicate http_whitelist =
        new AddressPredicate(new String[] { "*" });
    public static AddressPredicate http_blacklist =
        new AddressPredicate(new String[] {
            "127.0.0.0/8",
            "10.0.0.0/8",
            "172.16.0.0/12",
            "192.168.0.0/16",
            "fd00::/8"
        });

    public static boolean disable_lua51_features;
    public static String default_computer_settings = "";
    public static boolean logPeripheralErrors;
    public static boolean enableCommandBlock;

    public static int modem_range = 64;
    public static int modem_highAltitudeRange = 384;
    public static int modem_rangeDuringStorm = 64;
    public static int modem_highAltitudeRangeDuringStorm = 384;

    public static int computerSpaceLimit = 1_000_000;
    public static int floppySpaceLimit = 125_000;
    public static int maximumFilesOpen = 128;
    public static int maxNotesPerTick = 8;

    public static class PocketUpgrades
    {
        public static PocketModem wirelessModem;
        public static PocketModem advancedModem;
        public static PocketSpeaker pocketSpeaker;
    }

    public static final ClientComputerRegistry clientComputerRegistry =
        new ClientComputerRegistry();

    public static final ServerComputerRegistry serverComputerRegistry =
        new ServerComputerRegistry();

    public static final Logger log = LogManager.getLogger(MOD_ID);

    public static CreativeTabMain mainCreativeTab;

    private static final List<IPeripheralProvider> peripheralProviders =
        new ArrayList<>();

    private static final List<IBundledRedstoneProvider> bundledRedstoneProviders =
        new ArrayList<>();

    private static final List<IMediaProvider> mediaProviders =
        new ArrayList<>();

    private static final Map<String, IPocketUpgrade> pocketUpgrades =
        new HashMap<>();

    public static IComputerCraftProxy proxy;

    public ComputerCraft()
    {
        IEventBus modEventBus =
            FMLJavaModLoadingContext.get().getModEventBus();

        BlockRegistration.register(modEventBus);
        ItemRegistration.register(modEventBus);
        BlockEntityRegistration.register(modEventBus);
        MenuRegistration.register(modEventBus);
        RecipeRegistration.register(modEventBus);
        CreativeTabRegistration.register(modEventBus);

        ModLoadingContext.get().registerConfig(
            ModConfig.Type.COMMON,
            ComputerCraftConfig.SPEC
        );

        proxy = FMLEnvironment.dist.isClient()
            ? createClientProxy()
            : createServerProxy();

        proxy.preInit();
        proxy.init();

        ComputerCraftNetwork.register(ComputerCraft::handlePacket);

        MinecraftForge.EVENT_BUS.register(this);
    }

    private static IComputerCraftProxy createClientProxy()
    {
        return net.minecraftforge.fml.DistExecutor.safeRunForDist(
            () -> dan200.computercraft.client.proxy.ComputerCraftProxyClient::new,
            () -> dan200.computercraft.server.proxy.ComputerCraftProxyServer::new
        );
    }

    private static IComputerCraftProxy createServerProxy()
    {
        return new dan200.computercraft.server.proxy.ComputerCraftProxyServer();
    }

    public static void syncConfig()
    {
        http_enable = ComputerCraftConfig.HTTP_ENABLE.get();

        http_whitelist = new AddressPredicate(
            ComputerCraftConfig.HTTP_WHITELIST.get().toArray(new String[0])
        );

        http_blacklist = new AddressPredicate(
            ComputerCraftConfig.HTTP_BLACKLIST.get().toArray(new String[0])
        );
        
        enableLanSendFrom =
        	    ComputerCraftConfig.ENABLE_LAN_SEND_FROM.get();

        disable_lua51_features =
            ComputerCraftConfig.DISABLE_LUA51_FEATURES.get();

        default_computer_settings =
            ComputerCraftConfig.DEFAULT_COMPUTER_SETTINGS.get();

        logPeripheralErrors =
            ComputerCraftConfig.LOG_PERIPHERAL_ERRORS.get();

        enableCommandBlock =
            ComputerCraftConfig.ENABLE_COMMAND_BLOCK.get();

        modem_range = Math.min(ComputerCraftConfig.MODEM_RANGE.get(), 100_000);
        modem_highAltitudeRange =
            Math.min(ComputerCraftConfig.MODEM_HIGH_ALTITUDE_RANGE.get(), 100_000);

        modem_rangeDuringStorm =
            Math.min(ComputerCraftConfig.MODEM_RANGE_DURING_STORM.get(), 100_000);

        modem_highAltitudeRangeDuringStorm =
            Math.min(ComputerCraftConfig.MODEM_HIGH_ALTITUDE_RANGE_DURING_STORM.get(), 100_000);

        computerSpaceLimit = ComputerCraftConfig.COMPUTER_SPACE_LIMIT.get();
        floppySpaceLimit = ComputerCraftConfig.FLOPPY_SPACE_LIMIT.get();

        maximumFilesOpen =
            Math.max(0, ComputerCraftConfig.MAXIMUM_FILES_OPEN.get());

        maxNotesPerTick =
            Math.max(1, ComputerCraftConfig.MAX_NOTES_PER_TICK.get());
    }

    public static void handlePacket(
    	    ComputerCraftPacket packet,
    	    Player player
    	)
    	{
    	    if (packet == null || proxy == null)
    	    {
    	        return;
    	    }

    	    // Packets received by the client have no server-side player.
    	    if (player == null)
    	    {
    	        if (proxy.isClient())
    	        {
    	            proxy.handlePacket(packet, null);
    	        }

    	        return;
    	    }

    	    proxy.handlePacket(packet, player);
    	}

    public static boolean canPlayerUseCommands(Player player)
    {
        return player.hasPermissions(2);
    }

    public static boolean isPlayerOpped(Player player)
    {
        MinecraftServer server = player.getServer();

        return server != null
            && server.getPlayerList().isOp(player.getGameProfile());
    }

    public static void registerPocketUpgrade(IPocketUpgrade upgrade)
    {
        String id = upgrade.getUpgradeID().toString();
        IPocketUpgrade existing = pocketUpgrades.get(id);

        if (existing != null)
        {
            throw new IllegalStateException(
                "Pocket upgrade ID '" + id + "' is already registered."
            );
        }

        pocketUpgrades.put(id, upgrade);
    }

    public static void registerPeripheralProvider(IPeripheralProvider provider)
    {
        if (provider != null && !peripheralProviders.contains(provider))
        {
            peripheralProviders.add(provider);
        }
    }

    public static void registerBundledRedstoneProvider(
        IBundledRedstoneProvider provider
    )
    {
        if (provider != null && !bundledRedstoneProviders.contains(provider))
        {
            bundledRedstoneProviders.add(provider);
        }
    }

    public static void registerMediaProvider(IMediaProvider provider)
    {
        if (provider != null && !mediaProviders.contains(provider))
        {
            mediaProviders.add(provider);
        }
    }

    public static IPeripheral getPeripheralAt(
        Level level,
        BlockPos pos,
        Direction side
    )
    {
        for (IPeripheralProvider provider : peripheralProviders)
        {
            try
            {
                IPeripheral peripheral =
                    provider.getPeripheral(level, pos, side);

                if (peripheral != null)
                {
                    return peripheral;
                }
            }
            catch (Exception e)
            {
                log.error("Peripheral provider {} errored.", provider, e);
            }
        }

        return null;
    }

    public static int getDefaultBundledRedstoneOutput(
        Level level,
        BlockPos pos,
        Direction side
    )
    {
        if (!level.isInWorldBounds(pos))
        {
            return -1;
        }

        return DefaultBundledRedstoneProvider
            .getDefaultBundledRedstoneOutput(level, pos, side);
    }

    public static int getBundledRedstoneOutput(
        Level level,
        BlockPos pos,
        Direction side
    )
    {
        if (pos.getY() < level.getMinBuildHeight()
            || pos.getY() >= level.getMaxBuildHeight())
        {
            return -1;
        }

        int combinedSignal = -1;

        for (IBundledRedstoneProvider provider : bundledRedstoneProviders)
        {
            try
            {
                int signal = provider.getBundledRedstoneOutput(level, pos, side);

                if (signal >= 0)
                {
                    combinedSignal = combinedSignal < 0
                        ? signal & 0xffff
                        : combinedSignal | (signal & 0xffff);
                }
            }
            catch (Exception e)
            {
                log.error("Bundled redstone provider {} errored.", provider, e);
            }
        }

        return combinedSignal;
    }

    public static IMedia getMedia(@Nonnull ItemStack stack)
    {
        if (stack.isEmpty())
        {
            return null;
        }

        for (IMediaProvider provider : mediaProviders)
        {
            try
            {
                IMedia media = provider.getMedia(stack);

                if (media != null)
                {
                    return media;
                }
            }
            catch (Exception e)
            {
                log.error("Media provider {} errored.", provider, e);
            }
        }

        return null;
    }

    public static IPocketUpgrade getPocketUpgrade(String id)
    {
        return pocketUpgrades.get(id);
    }

    public static IPocketUpgrade getPocketUpgrade(@Nonnull ItemStack stack)
    {
        if (stack.isEmpty())
        {
            return null;
        }

        for (IPocketUpgrade upgrade : pocketUpgrades.values())
        {
            ItemStack craftingStack = upgrade.getCraftingItem();

            if (!craftingStack.isEmpty()
                && InventoryUtil.areItemsStackable(stack, craftingStack))
            {
                return upgrade;
            }
        }

        return null;
    }

    public static Iterable<IPocketUpgrade> getVanillaPocketUpgrades()
    {
        List<IPocketUpgrade> upgrades = new ArrayList<>();

        for (IPocketUpgrade upgrade : pocketUpgrades.values())
        {
            if (upgrade instanceof PocketModem
                || upgrade instanceof PocketSpeaker)
            {
                upgrades.add(upgrade);
            }
        }

        return upgrades;
    }

    public static IPacketNetwork getWirelessNetwork()
    {
        return WirelessNetwork.getUniversal();
    }

    public static File getBaseDir()
    {
        return ComputerCraftResources.getBaseDir();
    }

    public static File getResourcePackDir()
    {
        return ComputerCraftResources.getResourcePackDir();
    }

    public static File getWorldDir(Level level)
    {
        return ComputerCraftResources.getWorldDir(level);
    }

    public static int createUniqueNumberedSaveDir(
        Level level,
        String parentSubPath
    )
    {
        return ComputerCraftResources.createUniqueNumberedSaveDir(
            level,
            parentSubPath
        );
    }

    public static IWritableMount createSaveDirMount(
        Level level,
        String subPath,
        long capacity
    )
    {
        return ComputerCraftResources.createSaveDirMount(
            level,
            subPath,
            capacity
        );
    }

    public static IMount createResourceMount(
        Class<?> modClass,
        String domain,
        String subPath
    )
    {
        return ComputerCraftResources.createResourceMount(
            modClass,
            domain,
            subPath
        );
    }

    public static java.io.InputStream getResourceFile(
        Class<?> modClass,
        String domain,
        String subPath
    )
    {
        return ComputerCraftResources.getResourceFile(
            modClass,
            domain,
            subPath
        );
    }

    public static void sendToPlayer(ServerPlayer player, ComputerCraftPacket packet)
    {
        ComputerCraftNetwork.sendToPlayer(player, packet);
    }

    public static void sendToAllPlayers(ComputerCraftPacket packet)
    {
        ComputerCraftNetwork.sendToAllPlayers(packet);
    }

    public static void sendToServer(ComputerCraftPacket packet)
    {
        ComputerCraftNetwork.sendToServer(packet);
    }

    @net.minecraftforge.eventbus.api.SubscribeEvent
    public void onServerStarted(ServerStartedEvent event)
    {
        serverComputerRegistry.reset();
        WirelessNetwork.resetNetworks();
    }

    @net.minecraftforge.eventbus.api.SubscribeEvent
    public void onServerStopped(ServerStoppedEvent event)
    {
        serverComputerRegistry.reset();
        WirelessNetwork.resetNetworks();
    }
}