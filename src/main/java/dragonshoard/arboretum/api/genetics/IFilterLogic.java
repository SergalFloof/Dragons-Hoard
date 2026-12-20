package dragonshoard.arboretum.api.genetics;

import java.util.Collection;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.core.INbtReadable;
import dragonshoard.arboretum.api.core.INbtWritable;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public interface IFilterLogic extends INbtWritable, INbtReadable {

	void writeGuiData(FriendlyByteBuf data);

	void readGuiData(FriendlyByteBuf data);

	Collection<Direction> getValidDirections(ItemStack itemStack, Direction from);

	boolean isValid(ItemStack itemStack, Direction facing);

	boolean isValid(Direction facing, ItemStack itemStack, IFilterData filterData);

	boolean isValidAllelePair(Direction orientation, String activeUID, String inactiveUID);

	IFilterRuleType getRule(Direction facing);

	boolean setRule(Direction facing, IFilterRuleType rule);

	@Nullable
	IAllele getGenomeFilter(Direction facing, int index, boolean active);

	boolean setGenomeFilter(Direction facing, int index, boolean active, @Nullable IAllele allele);

	void sendToServer(Direction facing, int index, boolean active, @Nullable IAllele allele);

	void sendToServer(Direction facing, IFilterRuleType rule);

	INetworkHandler getNetworkHandler();

	interface INetworkHandler {

		/**
		 * Sends the filter logic data to players who currently have its GUI open.
		 *
		 * @param player The player that changed the filter.
		 */
		void sendToPlayers(IFilterLogic logic, ServerLevel server, Player player);
	}
}