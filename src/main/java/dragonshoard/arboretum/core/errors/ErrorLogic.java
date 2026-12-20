package dragonshoard.arboretum.core.errors;

import java.util.HashSet;
import java.util.Set;

import com.google.common.collect.ImmutableSet;

import dragonshoard.arboretum.api.core.ForestryAPI;
import dragonshoard.arboretum.api.core.IErrorLogic;
import dragonshoard.arboretum.api.core.IErrorState;
import net.minecraft.network.FriendlyByteBuf;

public class ErrorLogic implements IErrorLogic {
    private final Set<IErrorState> errorStates = new HashSet<>();

    @Override
    public final boolean setCondition(boolean condition, IErrorState errorState) {
        if (errorState == null) {
            return false;
        }

        if (condition) {
            errorStates.add(errorState);
        } else {
            errorStates.remove(errorState);
        }

        return condition;
    }

    @Override
    public final boolean contains(IErrorState state) {
        return errorStates.contains(state);
    }

    @Override
    public final boolean hasErrors() {
        return !errorStates.isEmpty();
    }

    @Override
    public final ImmutableSet<IErrorState> getErrorStates() {
        return ImmutableSet.copyOf(errorStates);
    }

    @Override
    public void clearErrors() {
        errorStates.clear();
    }

    @Override
    public void writeData(FriendlyByteBuf data) {
        data.writeShort(errorStates.size());

        for (IErrorState errorState : errorStates) {
            data.writeShort(errorState.getID());
        }
    }

    @Override
    public void readData(FriendlyByteBuf data) {
        clearErrors();

        short errorStateCount = data.readShort();
        for (int i = 0; i < errorStateCount; i++) {
            short errorStateId = data.readShort();
            IErrorState errorState =
                    ForestryAPI.errorStateRegistry.getErrorState(errorStateId);

            if (errorState != null) {
                errorStates.add(errorState);
            }
        }
    }
}