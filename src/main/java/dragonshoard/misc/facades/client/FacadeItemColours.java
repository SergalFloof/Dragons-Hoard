
package dragonshoard.misc.facades.client;

import dragonshoard.misc.facades.item.ItemPluggableFacade;
import dragonshoard.misc.facades.plug.FacadeInstance;
import dragonshoard.misc.facades.plug.FacadePhasedState;

import net.minecraft.client.Minecraft;
import net.minecraft.client.color.item.ItemColor;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;

public enum FacadeItemColours implements ItemColor {
    INSTANCE;

    @Override
    public int getColor(ItemStack stack, int tintIndex) {
        if (stack.isEmpty()) {
            return -1;
        }

        FacadeInstance states = ItemPluggableFacade.getStates(stack);
        FacadePhasedState state = states.getCurrentStateForStack();

        if (state == null || state.stateInfo == null) {
            return -1;
        }

        var blockState = state.stateInfo.state;

        var id = BuiltInRegistries.BLOCK.getKey(blockState.getBlock());

        if (id != null && "wildnature".equals(id.getNamespace())) {
            return -1;
        }

        try {
            return Minecraft.getInstance()
                .getBlockColors()
                .getColor(blockState, null, null, tintIndex);
        } catch (NullPointerException ignored) {
            return -1;
        }
    }
}
