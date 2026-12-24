
package dragonshoard.core.marker.volume;

import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class AddonDefaultRenderer<T extends Addon>
        implements IFastAddonRenderer<T> {

    private static final int LIGHT = LightTexture.pack(15, 0);

    private final TextureAtlasSprite sprite;

    public AddonDefaultRenderer(TextureAtlasSprite sprite) {
        this.sprite = sprite;
    }

    @Override
    public void renderAddonFast(
            T addon,
            Player player,
            float partialTicks,
            VertexConsumer buffer
    ) {
        AABB bb = addon.getBoundingBox();

        float u0 = sprite.getU0();
        float u1 = sprite.getU1();
        float v0 = sprite.getV0();
        float v1 = sprite.getV1();

        // Top-facing side
        vertex(buffer, bb.minX, bb.maxY, bb.minZ, 204, 204, 204, u0, v0);
        vertex(buffer, bb.maxX, bb.maxY, bb.minZ, 204, 204, 204, u0, v1);
        vertex(buffer, bb.maxX, bb.minY, bb.minZ, 204, 204, 204, u1, v1);
        vertex(buffer, bb.minX, bb.minY, bb.minZ, 204, 204, 204, u1, v0);

        // Bottom-facing side
        vertex(buffer, bb.minX, bb.minY, bb.maxZ, 204, 204, 204, u0, v0);
        vertex(buffer, bb.maxX, bb.minY, bb.maxZ, 204, 204, 204, u0, v1);
        vertex(buffer, bb.maxX, bb.maxY, bb.maxZ, 204, 204, 204, u1, v1);
        vertex(buffer, bb.minX, bb.maxY, bb.maxZ, 204, 204, 204, u1, v0);

        // Lower-facing side
        vertex(buffer, bb.minX, bb.minY, bb.minZ, 127, 127, 127, u0, v0);
        vertex(buffer, bb.maxX, bb.minY, bb.minZ, 127, 127, 127, u0, v1);
        vertex(buffer, bb.maxX, bb.minY, bb.maxZ, 127, 127, 127, u1, v1);
        vertex(buffer, bb.minX, bb.minY, bb.maxZ, 127, 127, 127, u1, v0);

        // Upper-facing side
        vertex(buffer, bb.minX, bb.maxY, bb.maxZ, 255, 255, 255, u0, v0);
        vertex(buffer, bb.maxX, bb.maxY, bb.maxZ, 255, 255, 255, u0, v1);
        vertex(buffer, bb.maxX, bb.maxY, bb.minZ, 255, 255, 255, u1, v1);
        vertex(buffer, bb.minX, bb.maxY, bb.minZ, 255, 255, 255, u1, v0);

        // Left-facing side
        vertex(buffer, bb.minX, bb.minY, bb.maxZ, 153, 153, 153, u0, v0);
        vertex(buffer, bb.minX, bb.maxY, bb.maxZ, 153, 153, 153, u0, v1);
        vertex(buffer, bb.minX, bb.maxY, bb.minZ, 153, 153, 153, u1, v1);
        vertex(buffer, bb.minX, bb.minY, bb.minZ, 153, 153, 153, u1, v0);

        // Right-facing side
        vertex(buffer, bb.maxX, bb.minY, bb.minZ, 153, 153, 153, u0, v0);
        vertex(buffer, bb.maxX, bb.maxY, bb.minZ, 153, 153, 153, u0, v1);
        vertex(buffer, bb.maxX, bb.maxY, bb.maxZ, 153, 153, 153, u1, v1);
        vertex(buffer, bb.maxX, bb.minY, bb.maxZ, 153, 153, 153, u1, v0);
    }

    private static void vertex(
            VertexConsumer buffer,
            double x,
            double y,
            double z,
            int red,
            int green,
            int blue,
            float u,
            float v
    ) {
        buffer.vertex(x, y, z)
                .color(red, green, blue, 255)
                .uv(u, v)
                .uv2(LIGHT)
                .endVertex();
    }
}
