
package dragonshoard.core.marker.volume;

import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.world.entity.player.Player;

public interface IFastAddonRenderer<T extends Addon> {

    void renderAddonFast(
            T addon,
            Player player,
            float partialTicks,
            VertexConsumer buffer
    );

    default IFastAddonRenderer<T> then(
            IFastAddonRenderer<? super T> after
    ) {
        return (addon, player, partialTicks, buffer) -> {
            renderAddonFast(addon, player, partialTicks, buffer);
            after.renderAddonFast(addon, player, partialTicks, buffer);
        };
    }
}
