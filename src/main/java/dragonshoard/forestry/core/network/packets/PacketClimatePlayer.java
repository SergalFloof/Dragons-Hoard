package dragonshoard.forestry.core.network.packets;

import java.io.IOException;



import dragonshoard.forestry.api.climate.IClimateState;
import dragonshoard.forestry.core.ClimateHandlerClient;
import dragonshoard.forestry.core.network.ForestryPacket;
import dragonshoard.forestry.core.network.IForestryPacketClient;
import dragonshoard.forestry.core.network.IForestryPacketHandlerClient;
import dragonshoard.forestry.core.network.PacketBufferForestry;
import dragonshoard.forestry.core.network.PacketIdClient;
import net.minecraft.world.entity.player.Player;

public class PacketClimatePlayer extends ForestryPacket implements IForestryPacketClient {

	private IClimateState climateState;

	public PacketClimatePlayer(IClimateState climateState) {
		this.climateState = climateState;
	}

	@Override
	protected void writeData(PacketBufferForestry data) {
		data.writeClimateState(climateState);
	}

	@Override
	public PacketIdClient getPacketId() {
		return PacketIdClient.CLIMATE_PLAYER;
	}

	public static class Handler implements IForestryPacketHandlerClient {
		@Override
		public void onPacketData(PacketBufferForestry data, Player player) throws IOException {
			ClimateHandlerClient.setCurrentState(data.readClimateState());
		}
	}
}
