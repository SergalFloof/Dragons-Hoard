package dragonshoard.computers;

import dragonshoard.computers.api.filesystem.IMount;
import dragonshoard.computers.api.filesystem.IWritableMount;
import dragonshoard.computers.api.media.IMedia;
import dragonshoard.computers.api.media.IMediaProvider;
import dragonshoard.computers.api.network.IPacketNetwork;
import dragonshoard.computers.api.peripheral.IPeripheral;
import dragonshoard.computers.api.peripheral.IPeripheralProvider;
import dragonshoard.computers.api.pocket.IPocketUpgrade;
import dragonshoard.computers.api.redstone.IBundledRedstoneProvider;
import dragonshoard.computers.client.proxy.ComputerCraftProxyClient;
import dragonshoard.computers.config.Config;
import dragonshoard.computers.core.apis.AddressPredicate;
import dragonshoard.computers.network.Network;
import dragonshoard.computers.proxy.ComputerCraftProxyServer;
import dragonshoard.computers.shared.common.DefaultBundledRedstoneProvider;
import dragonshoard.computers.shared.computer.core.ClientComputerRegistry;
import dragonshoard.computers.shared.computer.core.ServerComputerRegistry;
import dragonshoard.computers.shared.network.ComputerCraftPacket;
import dragonshoard.computers.shared.peripheral.modem.WirelessNetwork;
import dragonshoard.computers.shared.pocket.peripherals.PocketModem;
import dragonshoard.computers.shared.pocket.peripherals.PocketSpeaker;
import dragonshoard.computers.shared.proxy.IComputerCraftProxy;
import dragonshoard.computers.shared.registry.BlockEntityRegistration;
import dragonshoard.computers.shared.registry.BlockRegistration;
import dragonshoard.computers.shared.registry.CreativeTabRegistration;
import dragonshoard.computers.shared.registry.ItemRegistration;
import dragonshoard.computers.shared.registry.MenuRegistration;
import dragonshoard.computers.shared.registry.RecipeRegistration;
import dragonshoard.computers.shared.util.CreativeTabMain;
import dragonshoard.computers.shared.util.InventoryUtil;
import dragonshoard.computers.util.Resources;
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
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModLoadingContext;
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

public class DragonsComputers
{
    public static final String MOD_ID = "dragons_computers";
    public static final String LOWER_ID = "dragons_computers";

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

    public DragonsComputers()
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
            Config.SPEC
        );
        
     // Register pocket computer upgrades.
        PocketUpgrades.wirelessModem = new PocketModem(false);
        PocketUpgrades.advancedModem = new PocketModem(true);

        registerPocketUpgrade(PocketUpgrades.wirelessModem);
        registerPocketUpgrade(PocketUpgrades.advancedModem);

        proxy = FMLEnvironment.dist.isClient()
            ? createClientProxy()
            : createServerProxy();

        proxy.preInit();
        proxy.init();

        Network.register(DragonsComputers::handlePacket);

        MinecraftForge.EVENT_BUS.register(this);
    }

    private static IComputerCraftProxy createClientProxy()
    {
        return DistExecutor.safeRunForDist(
            () -> ComputerCraftProxyClient::new,
            () -> ComputerCraftProxyServer::new
        );
    }

    private static IComputerCraftProxy createServerProxy()
    {
        return new ComputerCraftProxyServer();
    }

    public static void syncConfig()
    {
        http_enable = Config.HTTP_ENABLE.get();

        http_whitelist = new AddressPredicate(
            Config.HTTP_WHITELIST.get().toArray(new String[0])
        );

        http_blacklist = new AddressPredicate(
            Config.HTTP_BLACKLIST.get().toArray(new String[0])
        );
        
        enableLanSendFrom =
        	    Config.ENABLE_LAN_SEND_FROM.get();

        disable_lua51_features =
            Config.DISABLE_LUA51_FEATURES.get();

        default_computer_settings =
            Config.DEFAULT_COMPUTER_SETTINGS.get();

        logPeripheralErrors =
            Config.LOG_PERIPHERAL_ERRORS.get();

        enableCommandBlock =
            Config.ENABLE_COMMAND_BLOCK.get();

        modem_range = Math.min(Config.MODEM_RANGE.get(), 100_000);
        modem_highAltitudeRange =
            Math.min(Config.MODEM_HIGH_ALTITUDE_RANGE.get(), 100_000);

        modem_rangeDuringStorm =
            Math.min(Config.MODEM_RANGE_DURING_STORM.get(), 100_000);

        modem_highAltitudeRangeDuringStorm =
            Math.min(Config.MODEM_HIGH_ALTITUDE_RANGE_DURING_STORM.get(), 100_000);

        computerSpaceLimit = Config.COMPUTER_SPACE_LIMIT.get();
        floppySpaceLimit = Config.FLOPPY_SPACE_LIMIT.get();

        maximumFilesOpen =
            Math.max(0, Config.MAXIMUM_FILES_OPEN.get());

        maxNotesPerTick =
            Math.max(1, Config.MAX_NOTES_PER_TICK.get());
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
        return Resources.getBaseDir();
    }

    public static File getResourcePackDir()
    {
        return Resources.getResourcePackDir();
    }

    public static File getWorldDir(Level level)
    {
        return Resources.getWorldDir(level);
    }

    public static int createUniqueNumberedSaveDir(
        Level level,
        String parentSubPath
    )
    {
        return Resources.createUniqueNumberedSaveDir(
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
        return Resources.createSaveDirMount(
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
        return Resources.createResourceMount(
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
        return Resources.getResourceFile(
            modClass,
            domain,
            subPath
        );
    }

    public static void sendToPlayer(ServerPlayer player, ComputerCraftPacket packet)
    {
        Network.sendToPlayer(player, packet);
    }

    public static void sendToAllPlayers(ComputerCraftPacket packet)
    {
        Network.sendToAllPlayers(packet);
    }

    public static void sendToServer(ComputerCraftPacket packet)
    {
        Network.sendToServer(packet);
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