
package dragonshoard.api.facades;

import java.util.Collection;

import javax.annotation.Nullable;

import net.minecraft.world.item.DyeColor;

public interface IFacadeRegistry {

    Collection<? extends IFacadeState> getValidFacades();

    IFacadePhasedState createPhasedState(
        IFacadeState state,
        @Nullable DyeColor color
    );

    IFacade createPhasedFacade(
        IFacadePhasedState[] phasedStates,
        boolean isHollow
    );

    default IFacade createBasicFacade(IFacadeState state, boolean isHollow) {
        return createPhasedFacade(
            new IFacadePhasedState[] { createPhasedState(state, null) },
            isHollow
        );
    }
}
