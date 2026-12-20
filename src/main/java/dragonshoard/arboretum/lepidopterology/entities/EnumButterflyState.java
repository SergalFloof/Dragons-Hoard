
package dragonshoard.arboretum.lepidopterology.entities;

public enum EnumButterflyState {

    FLYING(true),
    GLIDING(true),
    RISING(true),
    RESTING(false),
    HOVER(false);

    public static final EnumButterflyState[] VALUES = values();

    public final boolean doesMovement;

    EnumButterflyState(boolean doesMovement) {
        this.doesMovement = doesMovement;
    }

    public float getWingFlap(EntityButterfly entity, long offset, float partialTickTime) {
        if (this == RESTING || this == HOVER) {
            long systemTime = System.currentTimeMillis();
            long flapping = systemTime + offset;
            float flap = (float) (flapping % 1000) / 1000.0F;

            return getIrregularWingYaw(flapping, flap);
        } else {
            return entity.tickCount + partialTickTime;
        }
    }

    public static float getIrregularWingYaw(long flapping, float flap) {
        long irregular = flapping / 1024;
        float wingYaw;

        if (irregular % 11 == 0) {
            wingYaw = 0.75F;
        } else {
            if (irregular % 7 == 0) {
                flap *= 4;
                flap %= 1;
            } else if (irregular % 19 == 0) {
                flap *= 6;
                flap %= 1;
            }

            wingYaw = getRegularWingYaw(flap);
        }

        return wingYaw;
    }

    private static float getRegularWingYaw(float flap) {
        return flap < 0.5F ? 0.75F + flap : 1.75F - flap;
    }
}
