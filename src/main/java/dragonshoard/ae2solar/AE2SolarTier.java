package dragonshoard.ae2solar;

public enum AE2SolarTier {

    BASIC(4, 0, 2_000),
    ADVANCED(8, 1, 32_000),
    HYBRID(64, 8, 100_000),
    ULTIMATE(512, 64, 1_000_000),
    QUANTUM(4096, 2048, 10_000_000);

    public final int dayGeneration;
    public final int nightGeneration;
    public final int bufferCapacity;

    AE2SolarTier(int dayGeneration, int nightGeneration, int bufferCapacity) {
        this.dayGeneration = dayGeneration;
        this.nightGeneration = nightGeneration;
        this.bufferCapacity = bufferCapacity;
    }

    public int getPeakGeneration() {
        return Math.max(dayGeneration, nightGeneration);
    }
}
