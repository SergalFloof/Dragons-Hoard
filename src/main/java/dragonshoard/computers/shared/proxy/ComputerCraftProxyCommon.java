package dragonshoard.computers.shared.proxy;

import dragonshoard.computers.ComputerCraft;
import dragonshoard.computers.api.ComputerCraftAPI;
import dragonshoard.computers.core.computer.MainThread;
import dragonshoard.computers.shared.common.DefaultBundledRedstoneProvider;
import dragonshoard.computers.shared.common.TileGeneric;
import dragonshoard.computers.shared.computer.blocks.TileComputerBase;
import dragonshoard.computers.shared.computer.core.ServerComputer;
import dragonshoard.computers.shared.media.common.DefaultMediaProvider;
import dragonshoard.computers.shared.network.ComputerCraftPacket;
import dragonshoard.computers.shared.util.InputDebugLog;
import dragonshoard.computers.shared.peripheral.commandblock.CommandBlockPeripheralProvider;
import dragonshoard.computers.shared.peripheral.common.DefaultPeripheralProvider;

import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.RecordItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.sounds.SoundEvent;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.event.config.ModConfigEvent;

import javax.annotation.Nonnull;
import java.io.File;

public abstract class ComputerCraftProxyCommon implements IComputerCraftProxy
{
    public ComputerCraftProxyCommon()
    {
    }

    // ---------------------------------------------------------------------
    // Proxy lifecycle
    // ---------------------------------------------------------------------

    @Override
    public void preInit()
    {
        MinecraftForge.EVENT_BUS.register(this);
    }

    @Override
    public void init()
    {
        registerForgeHandlers();
        registerPeripheralProviders();
    }

    @Override
    public void deleteDisplayLists(int list, int range)
    {
    }

    // ---------------------------------------------------------------------
    // Proxy methods
    // ---------------------------------------------------------------------

    @Override
    public abstract boolean isClient();

    @Override
    public abstract boolean getGlobalCursorBlink();

    @Override
    public abstract long getRenderFrame();

    @Override
    public abstract Object getFixedWidthFontRenderer();

    @Override
    public String getRecordInfo(@Nonnull ItemStack recordStack)
    {
        if (recordStack.getItem() instanceof RecordItem)
        {
            return recordStack.getHoverName().getString();
        }

        return null;
    }

    @Override
    public abstract void playRecord(
        SoundEvent record,
        String recordInfo,
        Level world,
        BlockPos pos
    );

    // GUI creation is implemented by the client proxy.
    // Menu registration and opening are handled separately.

    // ---------------------------------------------------------------------
    // World directory
    // ---------------------------------------------------------------------

    @Override
    public abstract File getWorldDir(Level world);

    // ---------------------------------------------------------------------
    // Packet handling
    // ---------------------------------------------------------------------

    @Override
    public void handlePacket(
        final ComputerCraftPacket packet,
        final Player player
    )
    {
        if (player.level().isClientSide)
        {
            return;
        }

        if (player.getServer() != null)
        {
            player.getServer().execute(() -> processPacket(packet, player));
        }
    }

    private void processPacket(
        ComputerCraftPacket packet,
        Player player
    )
    {
        if (player.level().isClientSide)
        {
            return;
        }

        switch (packet.m_packetType)
        {
            case ComputerCraftPacket.TurnOn:
            case ComputerCraftPacket.Shutdown:
            case ComputerCraftPacket.Reboot:
            case ComputerCraftPacket.QueueEvent:
            case ComputerCraftPacket.RequestComputerUpdate:
            case ComputerCraftPacket.SetLabel:
            {
                int instance = packet.m_dataInt[0];

                ServerComputer computer =
                    ComputerCraft.serverComputerRegistry.get(instance);

                if (computer != null)
                {
                    computer.handlePacket(packet, player);
                }

                break;
            }

            case ComputerCraftPacket.RequestTileEntityUpdate:
            {
                int x = packet.m_dataInt[0];
                int y = packet.m_dataInt[1];
                int z = packet.m_dataInt[2];

                BlockPos pos = new BlockPos(x, y, z);
                Level level = player.level();

                BlockEntity blockEntity = level.getBlockEntity(pos);

                if (blockEntity instanceof TileGeneric tile)
                {
                    InputDebugLog.log(
                        "SERVER tile-update request; pos=" + pos
                            + ", tile=" + tile.getClass().getSimpleName()
                            + ", instanceID="
                            + (tile instanceof TileComputerBase computerTile
                                ? computerTile.getServerComputer() == null
                                    ? "unavailable"
                                    : computerTile.getServerComputer().getInstanceID()
                                : "not-computer")
                    );

                    Packet<ClientGamePacketListener> updatePacket =
                        blockEntity.getUpdatePacket();

                    if (updatePacket != null
                        && player instanceof net.minecraft.server.level.ServerPlayer serverPlayer)
                    {
                        serverPlayer.connection.send(updatePacket);
                        InputDebugLog.log(
                            "SERVER sent tile-update packet; pos=" + pos
                        );
                    }
                    else
                    {
                        InputDebugLog.log(
                            "SERVER could not send tile-update packet; pos=" + pos
                        );
                    }
                }
                else
                {
                    InputDebugLog.log(
                        "SERVER tile-update request target missing/wrong type; pos="
                            + pos + ", found="
                            + (blockEntity == null ? "null" : blockEntity.getClass().getName())
                    );
                }

                break;
            }
        }
    }

    // ---------------------------------------------------------------------
    // API providers
    // ---------------------------------------------------------------------

    private void registerPeripheralProviders()
    {
        ComputerCraftAPI.registerPeripheralProvider(
            new DefaultPeripheralProvider()
        );

        if (ComputerCraft.enableCommandBlock)
        {
            ComputerCraftAPI.registerPeripheralProvider(
                new CommandBlockPeripheralProvider()
            );
        }

        ComputerCraftAPI.registerBundledRedstoneProvider(
            new DefaultBundledRedstoneProvider()
        );

        ComputerCraftAPI.registerMediaProvider(
            new DefaultMediaProvider()
        );
    }

    // ---------------------------------------------------------------------
    // Forge event handlers
    // ---------------------------------------------------------------------

    private void registerForgeHandlers()
    {
        MinecraftForge.EVENT_BUS.register(new ForgeHandlers());
    }

    public class ForgeHandlers
    {
        private ForgeHandlers()
        {
        }

        @SubscribeEvent
        public void onServerTick(TickEvent.ServerTickEvent event)
        {
            if (event.phase == TickEvent.Phase.START)
            {
                MainThread.executePendingTasks();
                ComputerCraft.serverComputerRegistry.update();
            }
        }

        @SubscribeEvent
        public void onLevelLoad(LevelEvent.Load event)
        {
        }

        @SubscribeEvent
        public void onLevelUnload(LevelEvent.Unload event)
        {
        }

        @SubscribeEvent
        public void onConfigLoading(ModConfigEvent.Loading event)
        {
            if (event.getConfig().getModId().equals("dragons_hoard"))
            {
                ComputerCraft.syncConfig();
            }
        }

        @SubscribeEvent
        public void onConfigChanged(ModConfigEvent.Reloading event)
        {
            if (event.getConfig().getModId().equals("dragons_hoard"))
            {
                ComputerCraft.syncConfig();
            }
        }
    }
}