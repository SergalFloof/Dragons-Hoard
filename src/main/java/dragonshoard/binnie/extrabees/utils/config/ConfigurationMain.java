package dragonshoard.binnie.extrabees.utils.config;

import net.minecraftforge.common.ForgeConfigSpec;

public class ConfigurationMain implements IConfigurable {

    private static final String WORLDGEN = "World-Gen";

    private static ForgeConfigSpec.BooleanValue canQuarryMineHives;

    private static ForgeConfigSpec.DoubleValue waterHiveRate;
    private static ForgeConfigSpec.DoubleValue rockHiveRate;
    private static ForgeConfigSpec.DoubleValue netherHiveRate;
    private static ForgeConfigSpec.DoubleValue marbleHiveRate;

    public static boolean isCanQuarryMineHives() {
        return canQuarryMineHives == null || canQuarryMineHives.get();
    }

    public static float getWaterHiveRate() {
        return waterHiveRate == null ? 2.0F : waterHiveRate.get().floatValue();
    }

    public static float getRockHiveRate() {
        return rockHiveRate == null ? 2.0F : rockHiveRate.get().floatValue();
    }

    public static float getNetherHiveRate() {
        return netherHiveRate == null ? 2.0F : netherHiveRate.get().floatValue();
    }

    public static float getMarbleHiveRate() {
        return marbleHiveRate == null ? 2.0F : marbleHiveRate.get().floatValue();
    }

    @Override
    public void configure(ForgeConfigSpec.Builder builder) {

        builder.push("general");

        canQuarryMineHives = builder
                .comment("Sets whether a quarry will be able to mine hives or not.")
                .define("canQuarryMineHives", true);

        builder.pop();

        builder.push(WORLDGEN);
        builder.comment("WorldGen settings for ExtraBees");

        waterHiveRate = builder
                .comment("Sets the worldgen spawn chance for water hives.")
                .defineInRange("waterHiveRate", 2.0F, 0.0F, 10.0F);

        rockHiveRate = builder
                .comment("Sets the worldgen spawn chance for rock hives.")
                .defineInRange("rockHiveRate", 2.0F, 0.0F, 10.0F);

        netherHiveRate = builder
                .comment("Sets the worldgen spawn chance for nether hives.")
                .defineInRange("netherHiveRate", 2.0F, 0.0F, 10.0F);

        marbleHiveRate = builder
                .comment("Sets the worldgen spawn chance for marble hives.")
                .defineInRange("marbleHiveRate", 2.0F, 0.0F, 10.0F);

        builder.pop();
    }
}