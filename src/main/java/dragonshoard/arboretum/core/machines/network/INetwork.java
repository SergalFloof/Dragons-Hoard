package dragonshoard.arboretum.core.machines.network;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.Map;

public interface INetwork {

    interface SendGuiNBT {

        void sendGuiNBTToClient(final Map<String, CompoundTag> data);
    }

    interface TilePacketSync {

        void syncToNBT(CompoundTag nbt);

        void syncFromNBT(CompoundTag nbt);
    }

    interface ReceiveGuiNBT {

        void receiveGuiNBTOnServer(
                final Player player,
                final String name,
                final CompoundTag nbt
        );

        @OnlyIn(Dist.CLIENT)
        void receiveGuiNBTOnClient(
                final Player player,
                final String name,
                final CompoundTag nbt
        );
    }

    interface GuiNBT extends ReceiveGuiNBT, SendGuiNBT {
    }
}