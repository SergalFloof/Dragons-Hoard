
package dragonshoard.arboretum.core.network.packets;

import java.io.IOException;

import dragonshoard.arboretum.core.network.ForestryPacket;
import dragonshoard.arboretum.core.network.IForestryPacketClient;
import dragonshoard.arboretum.core.network.IForestryPacketHandlerClient;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import dragonshoard.arboretum.core.network.PacketIdClient;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.sounds.SoundSource;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class PacketFXSignal extends ForestryPacket implements IForestryPacketClient {

    public enum VisualFXType {
        NONE,
        BLOCK_BREAK,
        SAPLING_PLACE
    }

    public enum SoundFXType {
        NONE,
        BLOCK_BREAK,
        BLOCK_PLACE
    }

    private final BlockPos pos;
    private final VisualFXType visualFX;
    private final SoundFXType soundFX;
    private final BlockState blockState;

    public PacketFXSignal(VisualFXType type, BlockPos pos, BlockState blockState) {
        this(type, SoundFXType.NONE, pos, blockState);
    }

    public PacketFXSignal(SoundFXType type, BlockPos pos, BlockState blockState) {
        this(VisualFXType.NONE, type, pos, blockState);
    }

    public PacketFXSignal(
            VisualFXType visualFX,
            SoundFXType soundFX,
            BlockPos pos,
            BlockState blockState
    ) {
        this.pos = pos;
        this.visualFX = visualFX;
        this.soundFX = soundFX;
        this.blockState = blockState;
    }

    @Override
    protected void writeData(PacketBufferForestry data) {
        data.writeBlockPos(pos);
        data.writeEnum(visualFX, VisualFXType.values());
        data.writeEnum(soundFX, SoundFXType.values());
        data.writeVarInt(Block.getId(blockState));
    }

    @Override
    public PacketIdClient getPacketId() {
        return PacketIdClient.FX_SIGNAL;
    }

    @OnlyIn(Dist.CLIENT)
    public static class Handler implements IForestryPacketHandlerClient {

        @Override
        public void onPacketData(PacketBufferForestry data, Player player) throws IOException {
            BlockPos pos = data.readBlockPos();
            VisualFXType visualFX = data.readEnum(VisualFXType.values());
            SoundFXType soundFX = data.readEnum(SoundFXType.values());

            Level level = player.level();
            BlockState blockState = Block.stateById(data.readVarInt());

            if (visualFX == VisualFXType.BLOCK_BREAK) {
                level.levelEvent(2001, pos, Block.getId(blockState));
            }

            if (soundFX != SoundFXType.NONE) {
                SoundType soundType = blockState.getSoundType();
                float volume = (soundType.getVolume() + 1.0F) / 2.0F;
                float pitch = soundType.getPitch() * 0.8F;

                if (soundFX == SoundFXType.BLOCK_BREAK) {
                    level.playLocalSound(
                            pos.getX() + 0.5,
                            pos.getY() + 0.5,
                            pos.getZ() + 0.5,
                            soundType.getBreakSound(),
                            SoundSource.BLOCKS,
                            volume,
                            pitch,
                            false
                    );
                } else if (soundFX == SoundFXType.BLOCK_PLACE) {
                    level.playLocalSound(
                            pos.getX() + 0.5,
                            pos.getY() + 0.5,
                            pos.getZ() + 0.5,
                            soundType.getPlaceSound(),
                            SoundSource.BLOCKS,
                            volume,
                            pitch,
                            false
                    );
                }
            }
        }
    }
}
