
package dragonshoard.arboretum.sorting;

import java.util.Collection;
import java.util.Collections;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.api.genetics.IFilterData;
import dragonshoard.arboretum.api.genetics.IFilterLogic;
import dragonshoard.arboretum.api.genetics.IFilterRuleType;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;

public final class FakeFilterLogic implements IFilterLogic {

    public static final FakeFilterLogic INSTANCE = new FakeFilterLogic();

    private FakeFilterLogic() {
    }

    @Override
    public void writeGuiData(FriendlyByteBuf data) {
    }

    @Override
    public void readGuiData(FriendlyByteBuf data) {
    }

    @Override
    public Collection<Direction> getValidDirections(
            ItemStack itemStack,
            Direction from) {
        return Collections.emptySet();
    }

    @Override
    public boolean isValid(ItemStack itemStack, Direction facing) {
        return false;
    }

    @Override
    public boolean isValid(
            Direction facing,
            ItemStack itemStack,
            IFilterData filterData) {
        return false;
    }

    @Override
    public boolean isValidAllelePair(
            Direction orientation,
            String activeUID,
            String inactiveUID) {
        return false;
    }

    @Override
    public IFilterRuleType getRule(Direction facing) {
        return DefaultFilterRuleType.CLOSED;
    }

    @Override
    public boolean setRule(Direction facing, IFilterRuleType rule) {
        return false;
    }

    @Nullable
    @Override
    public IAllele getGenomeFilter(
            Direction facing,
            int index,
            boolean active) {
        return null;
    }

    @Override
    public boolean setGenomeFilter(
            Direction facing,
            int index,
            boolean active,
            @Nullable IAllele allele) {
        return false;
    }

    @Override
    public void sendToServer(
            Direction facing,
            int index,
            boolean active,
            @Nullable IAllele allele) {
    }

    @Override
    public INetworkHandler getNetworkHandler() {
        return (logic, server, player) -> {
        };
    }

    @Override
    public void sendToServer(Direction facing, IFilterRuleType rule) {
    }

    @Override
    public void readFromNBT(CompoundTag nbt) {
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag nbt) {
        return nbt;
    }
}
