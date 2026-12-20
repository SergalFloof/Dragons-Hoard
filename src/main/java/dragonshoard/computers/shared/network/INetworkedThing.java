package dragonshoard.computers.shared.network;

import net.minecraft.world.entity.player.Player;

public interface INetworkedThing
{
    void handlePacket( ComputerCraftPacket packet, Player sender );
}
