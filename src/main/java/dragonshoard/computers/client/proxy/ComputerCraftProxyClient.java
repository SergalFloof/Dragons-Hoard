package dragonshoard.computers.client.proxy;

import dragonshoard.computers.DragonsComputers;
import dragonshoard.computers.client.gui.FixedWidthFontRenderer;
import dragonshoard.computers.client.render.TileEntityMonitorRenderer;
import dragonshoard.computers.client.render.TileEntityRFIDWriterRenderer;
import dragonshoard.computers.client.gui.GuiPrintout;
import dragonshoard.computers.client.gui.GuiDiskDrive;
import dragonshoard.computers.client.gui.GuiPrinter;
import dragonshoard.computers.shared.peripheral.diskdrive.ContainerDiskDrive;
import dragonshoard.computers.shared.peripheral.printer.ContainerPrinter;
import dragonshoard.computers.client.gui.GuiComputer;
import dragonshoard.computers.shared.computer.core.ClientComputer;
import dragonshoard.computers.shared.computer.inventory.ContainerComputer;
import dragonshoard.computers.shared.pocket.inventory.ContainerPocketComputer;
import dragonshoard.computers.shared.media.inventory.ContainerHeldItem;
import dragonshoard.computers.shared.media.items.ItemDiskLegacy;
import dragonshoard.computers.shared.media.items.ItemPrintout;
import dragonshoard.computers.shared.network.ComputerCraftPacket;
import dragonshoard.computers.shared.peripheral.diskdrive.TileDiskDrive;
import dragonshoard.computers.shared.peripheral.printer.TilePrinter;
import dragonshoard.computers.shared.computer.blocks.TileComputer;
import dragonshoard.computers.shared.proxy.ComputerCraftProxyCommon;
import dragonshoard.computers.shared.registry.ItemRegistration;
import dragonshoard.computers.shared.registry.MenuRegistration;
import dragonshoard.computers.shared.registry.BlockEntityRegistration;
import dragonshoard.computers.shared.util.Colour;
import dragonshoard.computers.util.Resources;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.client.event.EntityRenderersEvent.RegisterRenderers;
import net.minecraftforge.event.TickEvent.RenderTickEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

import javax.annotation.Nonnull;

import java.io.File;

public class ComputerCraftProxyClient extends ComputerCraftProxyCommon
{
    private long m_tick;
    private long m_renderFrame;

    private FixedWidthFontRenderer m_fixedWidthFontRenderer;

    // ---------------------------------------------------------------------
    // Proxy lifecycle
    // ---------------------------------------------------------------------

    public ComputerCraftProxyClient()
    {
        m_tick = 0;
        m_renderFrame = 0;
    }

    @Override
    public void preInit()
    {
        super.preInit();

        m_tick = 0;
        m_renderFrame = 0;

        // Register client-specific event handlers.
        MinecraftForge.EVENT_BUS.register(this);

        // Register item colour handlers on the mod event bus.
        FMLJavaModLoadingContext.get()
            .getModEventBus()
            .addListener(this::registerItemColors);

        FMLJavaModLoadingContext.get()
            .getModEventBus()
            .addListener(this::onClientSetup);

        FMLJavaModLoadingContext.get()
            .getModEventBus()
            .addListener(this::registerRenderers);
    }

    @Override
    public void init()
    {
        super.init();

        Minecraft minecraft = Minecraft.getInstance();

        TextureManager textureManager = minecraft.getTextureManager();

        m_fixedWidthFontRenderer =
            new FixedWidthFontRenderer(textureManager);
    }

    // ---------------------------------------------------------------------
    // Item colour registration
    // ---------------------------------------------------------------------

    private void onClientSetup(FMLClientSetupEvent event)
    {
        event.enqueueWork(() ->
        {
            ItemProperties.register(
                ItemRegistration.PRINTOUT.get(),
                new ResourceLocation("dragons_computers", "type"),
                (stack, level, entity, seed) ->
                    ItemPrintout.getType(stack).ordinal()
            );

            ItemProperties.register(
                ItemRegistration.POCKET_COMPUTER.get(),
                new ResourceLocation("dragons_computers", "advanced"),
                (stack, level, entity, seed) ->
                    stack.getDamageValue() == 1 ? 1.0F : 0.0F
            );

            MenuScreens.<ContainerDiskDrive, GuiDiskDrive>register(
                MenuRegistration.DISK_DRIVE.get(),
                (menu, inventory, title) -> new GuiDiskDrive(menu, inventory, title)
            );
            MenuScreens.<ContainerPrinter, GuiPrinter>register(
                MenuRegistration.PRINTER.get(),
                (menu, inventory, title) -> new GuiPrinter(menu, inventory, title)
            );
            MenuScreens.<ContainerComputer, GuiComputer<ContainerComputer>>register(
                MenuRegistration.COMPUTER.get(),
                (menu, inventory, title) -> new GuiComputer<ContainerComputer>(
                    menu,
                    inventory,
                    menu.getFamily(),
                    menu.getComputer(),
                    DragonsComputers.terminalWidth_computer,
                    DragonsComputers.terminalHeight_computer
                )
            );

            MenuScreens.<ContainerPocketComputer, GuiComputer<ContainerPocketComputer>>register(
                MenuRegistration.POCKET_COMPUTER.get(),
                (menu, inventory, title) -> new GuiComputer<ContainerPocketComputer>(
                    menu,
                    inventory,
                    menu.getFamily(),
                    menu.getComputer(),
                    DragonsComputers.terminalWidth_pocketComputer,
                    DragonsComputers.terminalHeight_pocketComputer
                )
            );
        });
    }

    private void registerRenderers(RegisterRenderers event)
    {
        event.registerBlockEntityRenderer(
            BlockEntityRegistration.MONITOR.get(),
            TileEntityMonitorRenderer::new
        );
        
        event.registerBlockEntityRenderer(
        	    BlockEntityRegistration.RFID_WRITER.get(),
        	    TileEntityRFIDWriterRenderer::new
        	);
    }

    private void registerItemColors(RegisterColorHandlersEvent.Item event)
    {
        // Standard disk.
        event.register(
            new DiskColorHandler(ItemRegistration.DISK.get()),
            ItemRegistration.DISK.get()
        );

        // Expanded disk.
        event.register(
            new DiskColorHandler(ItemRegistration.DISK_EXPANDED.get()),
            ItemRegistration.DISK_EXPANDED.get()
        );

        // Pocket computer.
        event.register(
            (stack, layer) ->
            {
                switch (layer)
                {
                    case 0:
                    default:
                        return 0xFFFFFF;

                    case 1:
                    {
                        int colour =
                        		ItemRegistration.POCKET_COMPUTER.get().getColour(stack);

                        return colour == -1 ? 0xFFFFFF : colour;
                    }

                    case 2:
                    {
                        int colour =
                        		ItemRegistration.POCKET_COMPUTER.get().getLightState(stack);

                        return colour == -1
                            ? Colour.Black.getHex()
                            : colour;
                    }
                }
            },
            ItemRegistration.POCKET_COMPUTER.get()
        );
    }

    // ---------------------------------------------------------------------
    // Client state
    // ---------------------------------------------------------------------

    @Override
    public boolean isClient()
    {
        return true;
    }

    @Override
    public boolean getGlobalCursorBlink()
    {
        return (m_tick / 8) % 2 == 0;
    }

    @Override
    public long getRenderFrame()
    {
        return m_renderFrame;
    }

    @Override
    public Object getFixedWidthFontRenderer()
    {
        return m_fixedWidthFontRenderer;
    }

    // ---------------------------------------------------------------------
    // Rendering compatibility
    // ---------------------------------------------------------------------

    @Override
    public void deleteDisplayLists(int list, int range)
    {
        /*
         * OpenGL display lists are not supported by the modern
         * Minecraft rendering system.
         *
         * Monitor rendering must use modern VertexConsumer/
         * RenderType rendering instead.
         */
    }

    // ---------------------------------------------------------------------
    // Record information
    // ---------------------------------------------------------------------

    @Override
    public String getRecordInfo(@Nonnull ItemStack recordStack)
    {
        return super.getRecordInfo(recordStack);
    }

    @Override
    public void playRecord(
        SoundEvent record,
        String recordInfo,
        Level world,
        BlockPos pos
    )
    {
        if (record == null || world == null)
        {
            return;
        }

        world.playSound(
            null,
            pos,
            record,
            SoundSource.RECORDS,
            4.0F,
            1.0F
        );
    }

    // ---------------------------------------------------------------------
    // GUI compatibility
    // ---------------------------------------------------------------------

    /*
     * Minecraft 1.20.1 uses MenuType and MenuScreens.
     *
     * These methods remain because they are part of the existing
     * IComputerCraftProxy interface. Actual screen registration and
     * opening must be handled through the modern menu system.
     */

    @Override
    public Object getDiskDriveGUI(
        Inventory inventory,
        TileDiskDrive drive
    )
    {
        return null;
    }

    @Override
    public Object getComputerGUI(TileComputer computer)
    {
        return null;
    }

    @Override
    public Object getPrinterGUI(
        Inventory inventory,
        TilePrinter printer
    )
    {
        return null;
    }

    @Override
    public Object getPrintoutGUI(
        Player player,
        InteractionHand hand
    )
    {
        if (player == null)
        {
            return null;
        }

        ContainerHeldItem container =
            new ContainerHeldItem(player, hand);

        if (container.getStack().isEmpty())
        {
            return null;
        }

        GuiPrintout screen = new GuiPrintout(
            container,
            player.getInventory()
        );

        Minecraft.getInstance().setScreen(screen);
        return screen;
    }

    @Override
    public Object getPocketComputerGUI(
        Player player,
        InteractionHand hand
    )
    {
        /*
         * Pocket computer screens are handled through MenuScreens.
         * The old 1.12 GUI construction path is no longer used.
         */
        return null;
    }

    // ---------------------------------------------------------------------
    // World directory
    // ---------------------------------------------------------------------

    @Override
    public File getWorldDir(Level world)
    {
        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft != null)
        {
            net.minecraft.server.MinecraftServer server =
                minecraft.getSingleplayerServer();

            if (server != null)
            {
                return server.getWorldPath(
                    net.minecraft.world.level.storage.LevelResource.ROOT
                ).toFile();
            }

            // A remote server's save directory is not available to the client.
            // Use the local game directory as a safe fallback.
            return minecraft.gameDirectory;
        }

        return Resources.getBaseDir();
    }

    // ---------------------------------------------------------------------
    // Packet handling
    // ---------------------------------------------------------------------

    @Override
    public void handlePacket(
        final ComputerCraftPacket packet,
        final Player player
    )
    {
        if (packet == null)
        {
            return;
        }

        switch (packet.m_packetType)
        {
            case ComputerCraftPacket.ComputerChanged:
            case ComputerCraftPacket.ComputerDeleted:
            {
                Minecraft minecraft = Minecraft.getInstance();

                if (minecraft == null)
                {
                    return;
                }

                minecraft.execute(
                    () -> processPacket(packet, player)
                );

                break;
            }

            default:
            {
                super.handlePacket(packet, player);
                break;
            }
        }
    }

    private void processPacket(
        ComputerCraftPacket packet,
        Player player
    )
    {
        switch (packet.m_packetType)
        {
            case ComputerCraftPacket.ComputerChanged:
            {
                if (packet.m_dataInt == null ||
                    packet.m_dataInt.length == 0)
                {
                    return;
                }

                int instanceID = packet.m_dataInt[0];

                if (!DragonsComputers.clientComputerRegistry.contains(instanceID))
                {
                    DragonsComputers.clientComputerRegistry.add(
                        instanceID,
                        new ClientComputer(instanceID)
                    );
                }

                ClientComputer computer =
                    DragonsComputers.clientComputerRegistry.get(instanceID);

                if (computer != null)
                {
                    computer.handlePacket(packet, player);
                }

                break;
            }

            case ComputerCraftPacket.ComputerDeleted:
            {
                if (packet.m_dataInt == null ||
                    packet.m_dataInt.length == 0)
                {
                    return;
                }

                int instanceID = packet.m_dataInt[0];

                if (DragonsComputers.clientComputerRegistry.contains(instanceID))
                {
                    DragonsComputers.clientComputerRegistry.remove(instanceID);
                }

                break;
            }
        }
    }

    // ---------------------------------------------------------------------
    // Client tick events
    // ---------------------------------------------------------------------

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event)
    {
        if (event.phase == TickEvent.Phase.START)
        {
            m_tick++;
        }
    }

    @SubscribeEvent
    public void onRenderTick(RenderTickEvent event)
    {
        if (event.phase == TickEvent.Phase.START)
        {
            m_renderFrame++;
        }
    }

    // ---------------------------------------------------------------------
    // Item colour handler
    // ---------------------------------------------------------------------

    private static class DiskColorHandler
        implements net.minecraft.client.color.item.ItemColor
    {
        private final ItemDiskLegacy disk;

        private DiskColorHandler(ItemDiskLegacy disk)
        {
            this.disk = disk;
        }

        @Override
        public int getColor(
            @Nonnull ItemStack stack,
            int layer
        )
        {
            return layer == 0
                ? 0xFFFFFF
                : disk.getColour(stack);
        }
    }
}