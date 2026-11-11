
package dragonshoard.forestry.core.errors;

import com.google.common.collect.ImmutableSet;

import net.minecraft.network.FriendlyByteBuf;

import dragonshoard.forestry.api.core.IErrorLogic;
import dragonshoard.forestry.api.core.IErrorState;

public class FakeErrorLogic implements IErrorLogic {

    public static final FakeErrorLogic instance = new FakeErrorLogic();

    private FakeErrorLogic() {
    }

    @Override
    public boolean setCondition(boolean condition, IErrorState errorState) {
        return false;
    }

    @Override
    public boolean contains(IErrorState state) {
        return false;
    }

    @Override
    public boolean hasErrors() {
        return true;
    }

    @Override
    public void clearErrors() {
    }

    @Override
    public void writeData(FriendlyByteBuf data) {
    }

    @Override
    public void readData(FriendlyByteBuf data) {
    }

    @Override
    public ImmutableSet<IErrorState> getErrorStates() {
        return ImmutableSet.of();
    }
}
