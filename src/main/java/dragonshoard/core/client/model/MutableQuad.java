
package dragonshoard.core.client.model;



import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4fc;

import com.mojang.blaze3d.vertex.VertexConsumer;

import dragonshoard.core.expression.VecDouble;
import dragonshoard.core.expression.VecLong;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.phys.Vec3;

public class MutableQuad {

    public static final MutableQuad[] EMPTY_ARRAY = new MutableQuad[0];

    public final MutableVertex vertex_0 = new MutableVertex();
    public final MutableVertex vertex_1 = new MutableVertex();
    public final MutableVertex vertex_2 = new MutableVertex();
    public final MutableVertex vertex_3 = new MutableVertex();

    private int tintIndex = -1;
    private Direction face;
    private boolean shade;
    private TextureAtlasSprite sprite;

    public MutableQuad() {
    }

    public MutableQuad(int tintIndex, Direction face) {
        this(tintIndex, face, false);
    }

    public MutableQuad(int tintIndex, Direction face, boolean shade) {
        this.tintIndex = tintIndex;
        this.face = face;
        this.shade = shade;
    }

    public MutableQuad(MutableQuad from) {
        copyFrom(from);
    }

    public MutableQuad copyFrom(MutableQuad from) {
        this.tintIndex = from.tintIndex;
        this.face = from.face;
        this.shade = from.shade;
        this.sprite = from.sprite;

        this.vertex_0.copyFrom(from.vertex_0);
        this.vertex_1.copyFrom(from.vertex_1);
        this.vertex_2.copyFrom(from.vertex_2);
        this.vertex_3.copyFrom(from.vertex_3);

        return this;
    }

    public MutableQuad setTint(int tint) {
        this.tintIndex = tint;
        return this;
    }

    public int getTint() {
        return tintIndex;
    }

    public MutableQuad setFace(Direction face) {
        this.face = face;
        return this;
    }

    public Direction getFace() {
        return face;
    }

    public void setShade(boolean shade) {
        this.shade = shade;
    }

    public boolean isShade() {
        return shade;
    }

    public void setSprite(TextureAtlasSprite sprite) {
        this.sprite = sprite;
    }

    public TextureAtlasSprite getSprite() {
        return sprite;
    }

    public BakedQuad toBakedBlock() {
        int[] data = new int[32];

        vertex_0.toBakedBlock(data, 0);
        vertex_1.toBakedBlock(data, 8);
        vertex_2.toBakedBlock(data, 16);
        vertex_3.toBakedBlock(data, 24);

        return new BakedQuad(data, tintIndex, face, sprite, shade);
    }

    public BakedQuad toBakedItem() {
        int[] data = new int[32];

        vertex_0.toBakedItem(data, 0);
        vertex_1.toBakedItem(data, 8);
        vertex_2.toBakedItem(data, 16);
        vertex_3.toBakedItem(data, 24);

        return new BakedQuad(data, tintIndex, face, sprite, shade);
    }

    public MutableQuad fromBakedBlock(BakedQuad quad) {
        tintIndex = quad.getTintIndex();
        face = quad.getDirection();
        sprite = quad.getSprite();
        shade = quad.isShade();

        int[] data = quad.getVertices();
        int stride = data.length / 4;

        vertex_0.fromBakedBlock(data, 0);
        vertex_1.fromBakedBlock(data, stride);
        vertex_2.fromBakedBlock(data, stride * 2);
        vertex_3.fromBakedBlock(data, stride * 3);

        return this;
    }

    public MutableQuad fromBakedItem(BakedQuad quad) {
        tintIndex = quad.getTintIndex();
        face = quad.getDirection();
        sprite = quad.getSprite();
        shade = quad.isShade();

        int[] data = quad.getVertices();
        int stride = data.length / 4;

        vertex_0.fromBakedItem(data, 0);
        vertex_1.fromBakedItem(data, stride);
        vertex_2.fromBakedItem(data, stride * 2);
        vertex_3.fromBakedItem(data, stride * 3);

        return this;
    }

    public void render(VertexConsumer consumer) {
        vertex_0.render(consumer);
        vertex_1.render(consumer);
        vertex_2.render(consumer);
        vertex_3.render(consumer);
    }

    public Vector3f getCalculatedNormal() {
        Vector3f a = new Vector3f(
                vertex_1.position_x - vertex_0.position_x,
                vertex_1.position_y - vertex_0.position_y,
                vertex_1.position_z - vertex_0.position_z);

        Vector3f b = new Vector3f(
                vertex_2.position_x - vertex_0.position_x,
                vertex_2.position_y - vertex_0.position_y,
                vertex_2.position_z - vertex_0.position_z);

        return a.cross(b);
    }

    public void setCalculatedNormal() {
        normalvf(getCalculatedNormal());
    }

    public static float diffuseLight(Vector3f normal) {
        return diffuseLight(normal.x, normal.y, normal.z);
    }

    public static float diffuseLight(float x, float y, float z) {
        boolean up = y >= 0.0F;

        float xx = x * x;
        float yy = y * y;
        float zz = z * z;

        float total = xx + yy + zz;
        if (total == 0.0F) {
            return 0.0F;
        }

        float light = (xx * 0.6F + zz * 0.8F) / total;

        float yyt = yy / total;
        if (!up) {
            yyt *= 0.5F;
        }

        return light + yyt;
    }

    public float getCalculatedDiffuse() {
        return diffuseLight(getCalculatedNormal());
    }

    public void setDiffuse(Vector3f normal) {
        float diffuse = diffuseLight(normal);
        colourf(diffuse, diffuse, diffuse, 1.0F);
    }

    public void setCalculatedDiffuse() {
        float diffuse = getCalculatedDiffuse();
        colourf(diffuse, diffuse, diffuse, 1.0F);
    }

    public MutableQuad copyAndInvertNormal() {
        MutableQuad copy = new MutableQuad(this);

        copy.vertex_0.copyFrom(vertex_3).invertNormal();
        copy.vertex_1.copyFrom(vertex_2).invertNormal();
        copy.vertex_2.copyFrom(vertex_1).invertNormal();
        copy.vertex_3.copyFrom(vertex_0).invertNormal();

        return copy;
    }

    public MutableQuad rotateTextureUp(int times) {
        switch (times & 3) {
            case 0:
                return this;

            case 1: {
                var t = vertex_0.tex();
                vertex_0.texv(vertex_1.tex());
                vertex_1.texv(vertex_2.tex());
                vertex_2.texv(vertex_3.tex());
                vertex_3.texv(t);
                return this;
            }

            case 2: {
                var t0 = vertex_0.tex();
                var t1 = vertex_1.tex();

                vertex_0.texv(vertex_2.tex());
                vertex_1.texv(vertex_3.tex());
                vertex_2.texv(t0);
                vertex_3.texv(t1);

                return this;
            }

            case 3: {
                var t = vertex_3.tex();

                vertex_3.texv(vertex_2.tex());
                vertex_2.texv(vertex_1.tex());
                vertex_1.texv(vertex_0.tex());
                vertex_0.texv(t);

                return this;
            }

            default:
                throw new IllegalStateException(
                        "Unexpected texture rotation value.");
        }
    }

    public MutableQuad normalf(float x, float y, float z) {
        vertex_0.normalf(x, y, z);
        vertex_1.normalf(x, y, z);
        vertex_2.normalf(x, y, z);
        vertex_3.normalf(x, y, z);
        return this;
    }

    public MutableQuad normald(double x, double y, double z) {
        return normalf((float) x, (float) y, (float) z);
    }

    public MutableQuad normalvf(Vector3f vec) {
        return normalf(vec.x, vec.y, vec.z);
    }

    public MutableQuad normalvd(Vec3 vec) {
        return normald(vec.x, vec.y, vec.z);
    }

    public MutableQuad normalvd(VecDouble vec) {
        return normald(vec.a, vec.b, vec.c);
    }

    public Vector3f normalvf() {
        return new Vector3f(
                vertex_0.normal_x,
                vertex_0.normal_y,
                vertex_0.normal_z);
    }

    public Vec3 normalvd() {
        return new Vec3(
                vertex_0.normal_x,
                vertex_0.normal_y,
                vertex_0.normal_z);
    }

    public MutableQuad colouri(int r, int g, int b, int a) {
        vertex_0.colouri(r, g, b, a);
        vertex_1.colouri(r, g, b, a);
        vertex_2.colouri(r, g, b, a);
        vertex_3.colouri(r, g, b, a);
        return this;
    }

    public MutableQuad colouri(int rgba) {
        vertex_0.colouri(rgba);
        vertex_1.colouri(rgba);
        vertex_2.colouri(rgba);
        vertex_3.colouri(rgba);
        return this;
    }

    public MutableQuad colourf(float r, float g, float b, float a) {
        vertex_0.colourf(r, g, b, a);
        vertex_1.colourf(r, g, b, a);
        vertex_2.colourf(r, g, b, a);
        vertex_3.colourf(r, g, b, a);
        return this;
    }

    public MutableQuad colourvl(VecLong vec) {
        return colouri(
                (int) vec.a,
                (int) vec.b,
                (int) vec.c,
                (int) vec.d);
    }

    public MutableQuad colourvf(Vector4fc vec) {
        return colourf(vec.x(), vec.y(), vec.z(), vec.w());
    }

    public MutableQuad multColourd(
            double r, double g, double b, double a) {
        vertex_0.multColourd(r, g, b, a);
        vertex_1.multColourd(r, g, b, a);
        vertex_2.multColourd(r, g, b, a);
        vertex_3.multColourd(r, g, b, a);
        return this;
    }

    public MutableQuad multColourd(double by) {
        return multColouri((int) (by * 255.0D));
    }

    public MutableQuad multColouri(int by) {
        vertex_0.multColouri(by);
        vertex_1.multColouri(by);
        vertex_2.multColouri(by);
        vertex_3.multColouri(by);
        return this;
    }

    public MutableQuad multColouri(int r, int g, int b, int a) {
        r &= 0xFF;
        g &= 0xFF;
        b &= 0xFF;
        a &= 0xFF;

        vertex_0.multColouri(r, g, b, a);
        vertex_1.multColouri(r, g, b, a);
        vertex_2.multColouri(r, g, b, a);
        vertex_3.multColouri(r, g, b, a);

        return this;
    }

    public MutableQuad multShade() {
        if (isShade()) {
            setShade(false);
            vertex_0.multShade();
            vertex_1.multShade();
            vertex_2.multShade();
            vertex_3.multShade();
        }
        return this;
    }

    public MutableQuad texFromSprite(TextureAtlasSprite sprite) {
        vertex_0.texFromSprite(sprite);
        vertex_1.texFromSprite(sprite);
        vertex_2.texFromSprite(sprite);
        vertex_3.texFromSprite(sprite);
        return this;
    }

    public MutableQuad lighti(int block, int sky) {
        vertex_0.lighti(block, sky);
        vertex_1.lighti(block, sky);
        vertex_2.lighti(block, sky);
        vertex_3.lighti(block, sky);
        return this;
    }

    public MutableQuad lighti(int combined) {
        vertex_0.lighti(combined);
        vertex_1.lighti(combined);
        vertex_2.lighti(combined);
        vertex_3.lighti(combined);
        return this;
    }

    public MutableQuad lightf(float block, float sky) {
        return lighti((int) (block * 15.0F), (int) (sky * 15.0F));
    }

    public MutableQuad lightvf(Vector3f vec) {
        return lightf(vec.x, vec.y);
    }

    public MutableQuad maxLighti(int block, int sky) {
        vertex_0.maxLighti(block, sky);
        vertex_1.maxLighti(block, sky);
        vertex_2.maxLighti(block, sky);
        vertex_3.maxLighti(block, sky);
        return this;
    }

    public MutableQuad transform(Matrix4f transformation) {
        vertex_0.transform(transformation);
        vertex_1.transform(transformation);
        vertex_2.transform(transformation);
        vertex_3.transform(transformation);
        return this;
    }

    public MutableQuad translatei(int x, int y, int z) {
        return translatef(x, y, z);
    }

    public MutableQuad translatef(float x, float y, float z) {
        vertex_0.translatef(x, y, z);
        vertex_1.translatef(x, y, z);
        vertex_2.translatef(x, y, z);
        vertex_3.translatef(x, y, z);
        return this;
    }

    public MutableQuad translated(double x, double y, double z) {
        return translatef((float) x, (float) y, (float) z);
    }

    public MutableQuad translatevi(Vec3i vec) {
        return translatei(vec.getX(), vec.getY(), vec.getZ());
    }

    public MutableQuad translatevf(Vector3f vec) {
        return translatef(vec.x, vec.y, vec.z);
    }

    public MutableQuad translatevd(Vec3 vec) {
        return translated(vec.x, vec.y, vec.z);
    }

    public MutableQuad scalef(float scale) {
        vertex_0.scalef(scale);
        vertex_1.scalef(scale);
        vertex_2.scalef(scale);
        vertex_3.scalef(scale);
        return this;
    }

    public MutableQuad scaled(double scale) {
        return scalef((float) scale);
    }

    public MutableQuad scalef(float x, float y, float z) {
        vertex_0.scalef(x, y, z);
        vertex_1.scalef(x, y, z);
        vertex_2.scalef(x, y, z);
        vertex_3.scalef(x, y, z);
        return this;
    }

    public MutableQuad scaled(double x, double y, double z) {
        return scalef((float) x, (float) y, (float) z);
    }

    public void rotateX(float angle) {
        vertex_0.rotateX(angle);
        vertex_1.rotateX(angle);
        vertex_2.rotateX(angle);
        vertex_3.rotateX(angle);
    }

    public void rotateY(float angle) {
        vertex_0.rotateY(angle);
        vertex_1.rotateY(angle);
        vertex_2.rotateY(angle);
        vertex_3.rotateY(angle);
    }

    public void rotateZ(float angle) {
        vertex_0.rotateZ(angle);
        vertex_1.rotateZ(angle);
        vertex_2.rotateZ(angle);
        vertex_3.rotateZ(angle);
    }

    public void rotateDirectlyX(float cos, float sin) {
        vertex_0.rotateDirectlyX(cos, sin);
        vertex_1.rotateDirectlyX(cos, sin);
        vertex_2.rotateDirectlyX(cos, sin);
        vertex_3.rotateDirectlyX(cos, sin);
    }

    public void rotateDirectlyY(float cos, float sin) {
        vertex_0.rotateDirectlyY(cos, sin);
        vertex_1.rotateDirectlyY(cos, sin);
        vertex_2.rotateDirectlyY(cos, sin);
        vertex_3.rotateDirectlyY(cos, sin);
    }

    public void rotateDirectlyZ(float cos, float sin) {
        vertex_0.rotateDirectlyZ(cos, sin);
        vertex_1.rotateDirectlyZ(cos, sin);
        vertex_2.rotateDirectlyZ(cos, sin);
        vertex_3.rotateDirectlyZ(cos, sin);
    }

    public MutableQuad rotate(
            Direction from, Direction to,
            float ox, float oy, float oz) {

        if (from == to) {
            return this;
        }

        translatef(-ox, -oy, -oz);

        int mult;

        switch (from.getAxis()) {
            case X:
                mult = from.getStepX();
                switch (to.getAxis()) {
                    case X:
                        rotateY_180();
                        break;
                    case Y:
                        rotateZ_90(mult * to.getStepY());
                        break;
                    case Z:
                        rotateY_90(mult * to.getStepZ());
                        break;
                }
                break;

            case Y:
                mult = from.getStepY();
                switch (to.getAxis()) {
                    case X:
                        rotateZ_90(-mult * to.getStepX());
                        break;
                    case Y:
                        rotateZ_180();
                        break;
                    case Z:
                        rotateX_90(mult * to.getStepZ());
                        break;
                }
                break;

            case Z:
                mult = -from.getStepZ();
                switch (to.getAxis()) {
                    case X:
                        rotateY_90(mult * to.getStepX());
                        break;
                    case Y:
                        rotateX_90(mult * to.getStepY());
                        break;
                    case Z:
                        rotateY_180();
                        break;
                }
                break;
        }

        translatef(ox, oy, oz);
        return this;
    }

    public MutableQuad rotateX_90(float scale) {
        vertex_0.rotateX_90(scale);
        vertex_1.rotateX_90(scale);
        vertex_2.rotateX_90(scale);
        vertex_3.rotateX_90(scale);
        return this;
    }

    public MutableQuad rotateY_90(float scale) {
        vertex_0.rotateY_90(scale);
        vertex_1.rotateY_90(scale);
        vertex_2.rotateY_90(scale);
        vertex_3.rotateY_90(scale);
        return this;
    }

    public MutableQuad rotateZ_90(float scale) {
        vertex_0.rotateZ_90(scale);
        vertex_1.rotateZ_90(scale);
        vertex_2.rotateZ_90(scale);
        vertex_3.rotateZ_90(scale);
        return this;
    }

    public MutableQuad rotateX_180() {
        vertex_0.rotateX_180();
        vertex_1.rotateX_180();
        vertex_2.rotateX_180();
        vertex_3.rotateX_180();
        return this;
    }

    public MutableQuad rotateY_180() {
        vertex_0.rotateY_180();
        vertex_1.rotateY_180();
        vertex_2.rotateY_180();
        vertex_3.rotateY_180();
        return this;
    }

    public MutableQuad rotateZ_180() {
        vertex_0.rotateZ_180();
        vertex_1.rotateZ_180();
        vertex_2.rotateZ_180();
        vertex_3.rotateZ_180();
        return this;
    }

    @Override
    public String toString() {
        return "MutableQuad [vertices=" + vToS()
                + ", tintIndex=" + tintIndex
                + ", face=" + face + "]";
    }

    private String vToS() {
        return "[ " + vertex_0 + ", " + vertex_1
                + ", " + vertex_2 + ", " + vertex_3 + " ]";
    }
}
