
package dragonshoard.core.client.model;

import dragonshoard.api.core.render.ISprite;

import org.joml.Matrix4f;
import org.joml.Vector2f;
import org.joml.Vector2fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.joml.Vector4f;
import org.joml.Vector4fc;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Vec3i;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class MutableVertex {

    public float position_x;
    public float position_y;
    public float position_z;

    public float normal_x;
    public float normal_y;
    public float normal_z;

    public short colour_r;
    public short colour_g;
    public short colour_b;
    public short colour_a;

    public float tex_u;
    public float tex_v;

    public byte light_block;
    public byte light_sky;

    public MutableVertex() {
        normal_x = 0.0F;
        normal_y = 1.0F;
        normal_z = 0.0F;

        colour_r = 255;
        colour_g = 255;
        colour_b = 255;
        colour_a = 255;
    }

    public MutableVertex(MutableVertex from) {
        copyFrom(from);
    }

    @Override
    public String toString() {
        return "{ pos = [ " + position_x + ", " + position_y + ", "
                + position_z + " ], norm = [ " + normal_x + ", "
                + normal_y + ", " + normal_z + " ], colour = [ "
                + colour_r + ", " + colour_g + ", " + colour_b + ", "
                + colour_a + " ], tex = [ " + tex_u + ", " + tex_v
                + " ], light_block = " + light_block
                + ", light_sky = " + light_sky + " }";
    }

    public MutableVertex copyFrom(MutableVertex from) {
        position_x = from.position_x;
        position_y = from.position_y;
        position_z = from.position_z;

        normal_x = from.normal_x;
        normal_y = from.normal_y;
        normal_z = from.normal_z;

        colour_r = from.colour_r;
        colour_g = from.colour_g;
        colour_b = from.colour_b;
        colour_a = from.colour_a;

        tex_u = from.tex_u;
        tex_v = from.tex_v;

        light_block = from.light_block;
        light_sky = from.light_sky;

        return this;
    }

    public void toBakedBlock(int[] data, int offset) {
        data[offset] = Float.floatToRawIntBits(position_x);
        data[offset + 1] = Float.floatToRawIntBits(position_y);
        data[offset + 2] = Float.floatToRawIntBits(position_z);
        data[offset + 3] = colourRGBA();
        data[offset + 4] = Float.floatToRawIntBits(tex_u);
        data[offset + 5] = Float.floatToRawIntBits(tex_v);
        data[offset + 6] = lightc();
        data[offset + 7] = normalToPackedInt();
    }

    public void toBakedItem(int[] data, int offset) {
        data[offset] = Float.floatToRawIntBits(position_x);
        data[offset + 1] = Float.floatToRawIntBits(position_y);
        data[offset + 2] = Float.floatToRawIntBits(position_z);
        data[offset + 3] = colourRGBA();
        data[offset + 4] = Float.floatToRawIntBits(tex_u);
        data[offset + 5] = Float.floatToRawIntBits(tex_v);
        data[offset + 6] = lightc();
        data[offset + 7] = normalToPackedInt();
    }

    public void fromBakedBlock(int[] data, int offset) {
        position_x = Float.intBitsToFloat(data[offset]);
        position_y = Float.intBitsToFloat(data[offset + 1]);
        position_z = Float.intBitsToFloat(data[offset + 2]);

        colouri(data[offset + 3]);

        tex_u = Float.intBitsToFloat(data[offset + 4]);
        tex_v = Float.intBitsToFloat(data[offset + 5]);

        lighti(data[offset + 6]);
        normali(data[offset + 7]);
    }

    public void fromBakedItem(int[] data, int offset) {
        position_x = Float.intBitsToFloat(data[offset]);
        position_y = Float.intBitsToFloat(data[offset + 1]);
        position_z = Float.intBitsToFloat(data[offset + 2]);

        colouri(data[offset + 3]);

        tex_u = Float.intBitsToFloat(data[offset + 4]);
        tex_v = Float.intBitsToFloat(data[offset + 5]);

        lighti(data[offset + 6]);
        normali(data[offset + 7]);
    }

    public void render(VertexConsumer consumer) {
        consumer.vertex(position_x, position_y, position_z)
                .color(colour_r, colour_g, colour_b, colour_a)
                .uv(tex_u, tex_v)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(lightc())
                .normal(normal_x, normal_y, normal_z);
    }

    public void renderAsBlock(VertexConsumer consumer) {
        render(consumer);
    }

    public void renderPosition(VertexConsumer consumer) {
        consumer.vertex(position_x, position_y, position_z);
    }

    public void renderNormal(VertexConsumer consumer) {
        consumer.normal(normal_x, normal_y, normal_z);
    }

    public void renderColour(VertexConsumer consumer) {
        consumer.color(colour_r, colour_g, colour_b, colour_a);
    }

    public void renderTex(VertexConsumer consumer) {
        consumer.uv(tex_u, tex_v);
    }

    public void renderTex(VertexConsumer consumer, ISprite sprite) {
    	consumer.uv(this.tex_u, this.tex_v);
    }

    public void renderLightMap(VertexConsumer consumer) {
        consumer.uv2(lightc());
    }

    public MutableVertex positionv(Vector3fc vec) {
        return positionf(vec.x(), vec.y(), vec.z());
    }

    public MutableVertex positiond(double x, double y, double z) {
        return positionf((float) x, (float) y, (float) z);
    }

    public MutableVertex positionf(float x, float y, float z) {
        position_x = x;
        position_y = y;
        position_z = z;
        return this;
    }

    public Vector3f positionvf() {
        return new Vector3f(position_x, position_y, position_z);
    }

    public MutableVertex normalv(Vector3fc vec) {
        return normalf(vec.x(), vec.y(), vec.z());
    }

    public MutableVertex normalf(float x, float y, float z) {
        normal_x = x;
        normal_y = y;
        normal_z = z;
        return this;
    }

    public MutableVertex normali(int combined) {
        normal_x = (combined & 0xFF) / 127.0F;
        normal_y = ((combined >> 8) & 0xFF) / 127.0F;
        normal_z = ((combined >> 16) & 0xFF) / 127.0F;
        return this;
    }

    public MutableVertex invertNormal() {
        return normalf(-normal_x, -normal_y, -normal_z);
    }

    public Vector3f normal() {
        return new Vector3f(normal_x, normal_y, normal_z);
    }

    public int normalToPackedInt() {
        return normalAsByte(normal_x, 0)
                | normalAsByte(normal_y, 8)
                | normalAsByte(normal_z, 16);
    }

    private static int normalAsByte(float normal, int offset) {
        return ((int) (normal * 127.0F)) << offset;
    }

    public MutableVertex colourv(Vector4fc vec) {
        return colourf(vec.x(), vec.y(), vec.z(), vec.w());
    }

    public MutableVertex colourf(float r, float g, float b, float a) {
        return colouri(
                (int) (r * 255.0F),
                (int) (g * 255.0F),
                (int) (b * 255.0F),
                (int) (a * 255.0F));
    }

    public MutableVertex colouri(int rgba) {
        return colouri(
                rgba,
                rgba >> 8,
                rgba >> 16,
                rgba >>> 24);
    }

    public MutableVertex colouri(int r, int g, int b, int a) {
        colour_r = (short) (r & 0xFF);
        colour_g = (short) (g & 0xFF);
        colour_b = (short) (b & 0xFF);
        colour_a = (short) (a & 0xFF);
        return this;
    }

    public Vector4f colourv() {
        return new Vector4f(
                colour_r / 255.0F,
                colour_g / 255.0F,
                colour_b / 255.0F,
                colour_a / 255.0F);
    }

    public int colourRGBA() {
        return (colour_r & 0xFF)
                | ((colour_g & 0xFF) << 8)
                | ((colour_b & 0xFF) << 16)
                | ((colour_a & 0xFF) << 24);
    }

    public int colourABGR() {
        return ((colour_r & 0xFF) << 24)
                | ((colour_g & 0xFF) << 16)
                | ((colour_b & 0xFF) << 8)
                | (colour_a & 0xFF);
    }

    public MutableVertex multColourd(double value) {
        return multColouri((int) (value * 255.0D));
    }

    public MutableVertex multColourd(
            double r, double g, double b, double a) {
        return multColouri(
                (int) (r * 255.0D),
                (int) (g * 255.0D),
                (int) (b * 255.0D),
                (int) (a * 255.0D));
    }

    public MutableVertex multColouri(int value) {
        return multColouri(value, value, value, 255);
    }

    public MutableVertex multColouri(int r, int g, int b, int a) {
        colour_r = (short) (colour_r * r / 255);
        colour_g = (short) (colour_g * g / 255);
        colour_b = (short) (colour_b * b / 255);
        colour_a = (short) (colour_a * a / 255);
        return this;
    }

    public MutableVertex multShade() {
        return multColourd(
                MutableQuad.diffuseLight(normal_x, normal_y, normal_z));
    }

    public MutableVertex texFromSprite(TextureAtlasSprite sprite) {
        tex_u = sprite.getU(tex_u * 16.0F);
        tex_v = sprite.getV(tex_v * 16.0F);
        return this;
    }

    public MutableVertex texv(Vector2fc vec) {
        return texf(vec.x(), vec.y());
    }

    public MutableVertex texf(float u, float v) {
        tex_u = u;
        tex_v = v;
        return this;
    }

    public Vector2f tex() {
        return new Vector2f(tex_u, tex_v);
    }

    public MutableVertex lightv(Vector2fc vec) {
        return lightf(vec.x(), vec.y());
    }

    public MutableVertex lightf(float block, float sky) {
        return lighti(
                (int) (block * 15.0F),
                (int) (sky * 15.0F));
    }

    public MutableVertex lighti(int combined) {
        return lighti(
                (combined >> 4) & 0xF,
                (combined >> 20) & 0xF);
    }

    public MutableVertex lighti(int block, int sky) {
        light_block = (byte) block;
        light_sky = (byte) sky;
        return this;
    }

    public MutableVertex maxLighti(int block, int sky) {
        return lighti(
                Math.max(block, light_block),
                Math.max(sky, light_sky));
    }

    public Vector2f lightvf() {
        return new Vector2f(
                light_block * 15.0F,
                light_sky * 15.0F);
    }

    public int lightc() {
        return LightTexture.pack(
                (light_block & 0xF) * 16,
                (light_sky & 0xF) * 16);
    }

    public int[] lighti() {
        return new int[] { light_block, light_sky };
    }

    public MutableVertex transform(Matrix4f matrix) {
        Vector3f position = positionvf();
        matrix.transformPosition(position);
        positionv(position);

        Vector3f normal = normal();
        matrix.transformDirection(normal);
        normalv(normal);

        return this;
    }

    public MutableVertex translatei(int x, int y, int z) {
        position_x += x;
        position_y += y;
        position_z += z;
        return this;
    }

    public MutableVertex translatef(float x, float y, float z) {
        position_x += x;
        position_y += y;
        position_z += z;
        return this;
    }

    public MutableVertex translated(double x, double y, double z) {
        position_x += (float) x;
        position_y += (float) y;
        position_z += (float) z;
        return this;
    }

    public MutableVertex translatevi(Vec3i vec) {
        return translatei(vec.getX(), vec.getY(), vec.getZ());
    }

    public MutableVertex translatevd(Vec3 vec) {
        return translated(vec.x, vec.y, vec.z);
    }

    public MutableVertex scalef(float scale) {
        position_x *= scale;
        position_y *= scale;
        position_z *= scale;
        return this;
    }

    public MutableVertex scaled(double scale) {
        return scalef((float) scale);
    }

    public MutableVertex scalef(float x, float y, float z) {
        position_x *= x;
        position_y *= y;
        position_z *= z;
        return this;
    }

    public MutableVertex scaled(double x, double y, double z) {
        return scalef((float) x, (float) y, (float) z);
    }

    public void rotateX(float angle) {
        rotateDirectlyX(Mth.cos(angle), Mth.sin(angle));
    }

    public void rotateY(float angle) {
        rotateDirectlyY(Mth.cos(angle), Mth.sin(angle));
    }

    public void rotateZ(float angle) {
        rotateDirectlyZ(Mth.cos(angle), Mth.sin(angle));
    }

    public void rotateDirectlyX(float cos, float sin) {
        float y = position_y;
        float z = position_z;

        position_y = y * cos - z * sin;
        position_z = y * sin + z * cos;
    }

    public void rotateDirectlyY(float cos, float sin) {
        float x = position_x;
        float z = position_z;

        position_x = x * cos - z * sin;
        position_z = x * sin + z * cos;
    }

    public void rotateDirectlyZ(float cos, float sin) {
        float x = position_x;
        float y = position_y;

        position_x = x * cos + y * sin;
        position_y = x * -sin + y * cos;
    }

    public MutableVertex rotateX_90(float scale) {
        float ym = scale;
        float zm = -ym;

        float t = position_y * ym;
        position_y = position_z * zm;
        position_z = t;

        t = normal_y * ym;
        normal_y = normal_z * zm;
        normal_z = t;

        return this;
    }

    public MutableVertex rotateY_90(float scale) {
        float xm = scale;
        float zm = -xm;

        float t = position_x * xm;
        position_x = position_z * zm;
        position_z = t;

        t = normal_x * xm;
        normal_x = normal_z * zm;
        normal_z = t;

        return this;
    }

    public MutableVertex rotateZ_90(float scale) {
        float xm = scale;
        float ym = -xm;

        float t = position_x * xm;
        position_x = position_y * ym;
        position_y = t;

        t = normal_x * xm;
        normal_x = normal_y * ym;
        normal_y = t;

        return this;
    }

    public MutableVertex rotateX_180() {
        position_y = -position_y;
        position_z = -position_z;
        normal_y = -normal_y;
        normal_z = -normal_z;
        return this;
    }

    public MutableVertex rotateY_180() {
        position_x = -position_x;
        position_z = -position_z;
        normal_x = -normal_x;
        normal_z = -normal_z;
        return this;
    }

    public MutableVertex rotateZ_180() {
        position_x = -position_x;
        position_y = -position_y;
        normal_x = -normal_x;
        normal_y = -normal_y;
        return this;
    }
}
