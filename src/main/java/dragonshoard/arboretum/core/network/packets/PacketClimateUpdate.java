package dragonshoard.arboretum.core.network.packets;

import java.io.IOException;

import dragonshoard.arboretum.api.climate.IClimateHousing;
import dragonshoard.arboretum.api.climate.IClimateTransformer;
import dragonshoard.arboretum.core.climate.ClimateTransformer;
import dragonshoard.arboretum.core.network.ForestryPacket;
import dragonshoard.arboretum.core.network.IForestryPacketClient;
import dragonshoard.arboretum.core.network.IForestryPacketHandlerClient;
import dragonshoard.arboretum.core.network.IStreamable;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import dragonshoard.arboretum.core.network.PacketIdClient;
import dragonshoard.core.world.CoreBlockEntityUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;

public class PacketClimateUpdate extends ForestryPacket implements IForestryPacketClient {

	private BlockPos pos;
	private ClimateTransformer container;

	public PacketClimateUpdate(BlockPos pos, ClimateTransformer container) {
		this.pos = pos;
		this.container = container;
	}

	@Override
	public PacketIdClient getPacketId() {
		return PacketIdClient.UPDATE_CLIMATE;
	}

	@Override
	protected void writeData(PacketBufferForestry data) {
		data.writeBlockPos(pos);
		container.writeData(data);
	}

	public static class Handler implements IForestryPacketHandlerClient {
		@Override
		public void onPacketData(PacketBufferForestry data, Player player) throws IOException {
			BlockPos position = data.readBlockPos();
			IClimateHousing housing = CoreBlockEntityUtil.getTile(player.level(), position, IClimateHousing.class);
			if (housing == null) {
				return;
			}
			IClimateTransformer transformer = housing.getTransformer();
			if (transformer instanceof IStreamable) {
				IStreamable streamable = (IStreamable) transformer;
				streamable.readData(data);
			}
			//housing.onUpdateClimate();
		}
	}
}
