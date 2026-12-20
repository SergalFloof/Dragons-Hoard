
package dragonshoard.arboretum.apiculture.render;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class TextureHabitatLocator {

    private static TextureHabitatLocator instance;

    @Nullable
    private BlockPos targetBiome;

    private boolean targetBiomeFound;

    private double currentAngle;
    private double angleDelta;

    public TextureHabitatLocator() {
        instance = this;
    }

    @Nullable
    public static TextureHabitatLocator getInstance() {
        return instance;
    }

    public void setTargetCoordinates(@Nullable BlockPos coordinates) {
        targetBiome = coordinates;
        targetBiomeFound = false;
    }

    /**
     * Updates the compass direction using the player's current position
     * and rotation.
     */
    public void update(double playerX, double playerZ, double playerYaw) {
        updateCompass(playerX, playerZ, playerYaw);
    }

    private void updateCompass(
            double playerX,
            double playerZ,
            double playerYaw
    ) {
        double targetAngle;

        if (targetBiome == null) {
            // Spin wildly when there is no target.
            targetAngle = Math.random() * Math.PI * 2.0D;
        } else {
            double xPart = targetBiome.getX() - playerX;
            double zPart = targetBiome.getZ() - playerZ;

            if (Math.abs(xPart) + Math.abs(zPart) < 10 || targetBiomeFound) {
                // Spin steadily after the target biome is found.
                targetAngle = currentAngle + 1.0D;
                targetBiomeFound = true;
            } else {
                playerYaw %= 360.0D;

                targetAngle = -(
                        (playerYaw - 90.0D) * Math.PI / 180.0D
                                - Math.atan2(zPart, xPart)
                );
            }
        }

        double angleChange = targetAngle - currentAngle;

        while (angleChange < -Math.PI) {
            angleChange += Math.PI * 2.0D;
        }

        while (angleChange >= Math.PI) {
            angleChange -= Math.PI * 2.0D;
        }

        angleChange = Math.max(-1.0D, Math.min(1.0D, angleChange));

        angleDelta += angleChange * 0.1D;
        angleDelta *= 0.8D;
        currentAngle += angleDelta;
    }

    /**
     * Returns the current compass angle in radians.
     */
    public double getCurrentAngle() {
        return currentAngle;
    }

    /**
     * Returns the current animation frame for a texture containing
     * equally sized compass frames.
     */
    public int getFrameIndex(int frameCount) {
        if (frameCount <= 0) {
            return 0;
        }

        int frame = (int) (
                (currentAngle / (Math.PI * 2.0D) + 1.0D) * frameCount
        ) % frameCount;

        return Math.floorMod(frame, frameCount);
    }
}
