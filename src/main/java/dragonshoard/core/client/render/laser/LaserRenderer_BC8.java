package dragonshoard.core.client.render.laser;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;

import com.mojang.blaze3d.vertex.BufferBuilder;

import net.minecraft.client.Minecraft;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.inventory.InventoryMenu;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class LaserRenderer_BC8 {

    private static final Map<LaserData_BC8.LaserType, CompiledLaserType> COMPILED_LASER_TYPES =
            new HashMap<>();

    private static final LoadingCache<LaserData_BC8, LaserCompiledList> COMPILED_STATIC_LASERS =
            CacheBuilder.newBuilder()
                    .expireAfterWrite(5, TimeUnit.SECONDS)
                    .build(CacheLoader.from(LaserRenderer_BC8::makeStaticLaser));

    private static final LoadingCache<LaserData_BC8, LaserCompiledBuffer> COMPILED_DYNAMIC_LASERS =
            CacheBuilder.newBuilder()
                    .expireAfterWrite(5, TimeUnit.SECONDS)
                    .build(CacheLoader.from(LaserRenderer_BC8::makeDynamicLaser));

    public static void clearModels() {
        COMPILED_LASER_TYPES.clear();
        COMPILED_STATIC_LASERS.invalidateAll();
        COMPILED_DYNAMIC_LASERS.invalidateAll();
    }

    private static CompiledLaserType compileType(LaserData_BC8.LaserType laserType) {
        return COMPILED_LASER_TYPES.computeIfAbsent(
                laserType,
                CompiledLaserType::new
        );
    }

    private static LaserCompiledList makeStaticLaser(LaserData_BC8 data) {
        LaserCompiledList.Builder renderer =
                new LaserCompiledList.Builder(data.enableDiffuse);

        makeLaser(data, renderer);

        return renderer.build();
    }

    private static LaserCompiledBuffer makeDynamicLaser(LaserData_BC8 data) {
        LaserCompiledBuffer.Builder renderer =
                new LaserCompiledBuffer.Builder(data.enableDiffuse);

        makeLaser(data, renderer);

        return renderer.build();
    }

    private static void makeLaser(LaserData_BC8 data, ILaserRenderer renderer) {
        LaserContext context = new LaserContext(
                renderer,
                data,
                data.enableDiffuse,
                data.doubleFace
        );

        CompiledLaserType type = compileType(data.laserType);
        type.bakeFor(context);
    }

    public static int computeLightmap(
            double x,
            double y,
            double z,
            int minBlockLight
    ) {
        Level level = Minecraft.getInstance().level;

        if (level == null) {
            return 0;
        }

        int blockLight = minBlockLight >= 15
                ? 15
                : Math.max(
                        minBlockLight,
                        getLightFor(level, LightLayer.BLOCK, x, y, z)
                );

        int skyLight = getLightFor(level, LightLayer.SKY, x, y, z);

        return skyLight << 20 | blockLight << 4;
    }

    private static int getLightFor(
            Level level,
            LightLayer layer,
            double x,
            double y,
            double z
    ) {
        int max = 0;
        int count = 0;
        int sum = 0;

        boolean ambientOcclusion = Minecraft.useAmbientOcclusion();

        double xn = (x % 1.0D + 1.0D) % 1.0D;
        double yn = (y % 1.0D + 1.0D) % 1.0D;
        double zn = (z % 1.0D + 1.0D) % 1.0D;

        int xl = ambientOcclusion ? (xn < 0.3D ? -1 : 0) : -1;
        int yl = ambientOcclusion ? (yn < 0.3D ? -1 : 0) : -1;
        int zl = ambientOcclusion ? (zn < 0.3D ? -1 : 0) : -1;

        int xu = ambientOcclusion ? (xn > 0.7D ? 1 : 0) : 1;
        int yu = ambientOcclusion ? (yn > 0.7D ? 1 : 0) : 1;
        int zu = ambientOcclusion ? (zn > 0.7D ? 1 : 0) : 1;

        for (int xp = xl; xp <= xu; xp++) {
            for (int yp = yl; yp <= yu; yp++) {
                for (int zp = zl; zp <= zu; zp++) {
                    int light = level.getBrightness(
                            layer,
                            BlockPos.containing(x + xp, y + yp, z + zp)
                    );

                    if (light > 0) {
                        sum += light;
                        count++;
                    }

                    max = Math.max(max, light);
                }
            }
        }

        return ambientOcclusion
                ? (count == 0 ? 0 : sum / count)
                : max;
    }

    private static void bindBlockTextureMap() {
        Minecraft.getInstance()
                .getTextureManager()
                .bindForSetup(InventoryMenu.BLOCK_ATLAS);
    }

    public static void renderLaserStatic(
            LaserData_BC8 data,
            BufferBuilder buffer
    ) {
        LaserCompiledList compiled = COMPILED_STATIC_LASERS.getUnchecked(data);

        bindBlockTextureMap();
        compiled.render(buffer);
    }

    public static void renderLaserDynamic(
            LaserData_BC8 data,
            BufferBuilder buffer
    ) {
        LaserCompiledBuffer compiled = COMPILED_DYNAMIC_LASERS.getUnchecked(data);

        bindBlockTextureMap();
        compiled.render(buffer);
    }
}