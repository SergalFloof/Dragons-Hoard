
package dragonshoard.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class Configurations {

    public static final ForgeConfigSpec SPEC;

    // Pistons
    
    public static final ForgeConfigSpec.IntValue SUPER_PISTON_ROW;
    public static final ForgeConfigSpec.DoubleValue GRAVI_POWER;

    public static final ForgeConfigSpec.BooleanValue NORMAL_PISTONS;
    public static final ForgeConfigSpec.BooleanValue SUPER_PISTONS;

    public static final ForgeConfigSpec.BooleanValue DOUBLE_PISTON;
    public static final ForgeConfigSpec.BooleanValue TRIPLE_PISTON;
    public static final ForgeConfigSpec.BooleanValue QUADRUPLE_PISTON;
    public static final ForgeConfigSpec.BooleanValue QUINTUPLE_PISTON;
    public static final ForgeConfigSpec.BooleanValue SEXTUPLE_PISTON;
    public static final ForgeConfigSpec.BooleanValue SEPTUPLE_PISTON;
    public static final ForgeConfigSpec.BooleanValue OCTUPLE_PISTON;

    public static final ForgeConfigSpec.BooleanValue DOUBLE_STICKY_PISTON;
    public static final ForgeConfigSpec.BooleanValue TRIPLE_STICKY_PISTON;
    public static final ForgeConfigSpec.BooleanValue QUADRUPLE_STICKY_PISTON;
    public static final ForgeConfigSpec.BooleanValue QUINTUPLE_STICKY_PISTON;
    public static final ForgeConfigSpec.BooleanValue SEXTUPLE_STICKY_PISTON;
    public static final ForgeConfigSpec.BooleanValue SEPTUPLE_STICKY_PISTON;
    public static final ForgeConfigSpec.BooleanValue OCTUPLE_STICKY_PISTON;

    public static final ForgeConfigSpec.BooleanValue SUPER_PISTON;
    public static final ForgeConfigSpec.BooleanValue DOUBLE_SUPER_PISTON;
    public static final ForgeConfigSpec.BooleanValue TRIPLE_SUPER_PISTON;
    public static final ForgeConfigSpec.BooleanValue QUADRUPLE_SUPER_PISTON;
    public static final ForgeConfigSpec.BooleanValue QUINTUPLE_SUPER_PISTON;
    public static final ForgeConfigSpec.BooleanValue SEXTUPLE_SUPER_PISTON;
    public static final ForgeConfigSpec.BooleanValue SEPTUPLE_SUPER_PISTON;
    public static final ForgeConfigSpec.BooleanValue OCTUPLE_SUPER_PISTON;

    public static final ForgeConfigSpec.BooleanValue SUPER_STICKY_PISTON;
    public static final ForgeConfigSpec.BooleanValue DOUBLE_SUPER_STICKY_PISTON;
    public static final ForgeConfigSpec.BooleanValue TRIPLE_SUPER_STICKY_PISTON;
    public static final ForgeConfigSpec.BooleanValue QUADRUPLE_SUPER_STICKY_PISTON;
    public static final ForgeConfigSpec.BooleanValue QUINTUPLE_SUPER_STICKY_PISTON;
    public static final ForgeConfigSpec.BooleanValue SEXTUPLE_SUPER_STICKY_PISTON;
    public static final ForgeConfigSpec.BooleanValue SEPTUPLE_SUPER_STICKY_PISTON;
    public static final ForgeConfigSpec.BooleanValue OCTUPLE_SUPER_STICKY_PISTON;

    public static final ForgeConfigSpec.BooleanValue GRAVITATION_PISTON;
    public static final ForgeConfigSpec.BooleanValue GRAVITATION_STICKY_PISTON;
    
    // Dimensional Anchors
    
    public static final ForgeConfigSpec.IntValue CHUNKLOADER_MAX_CHUNKS_PER_PLAYER;
    public static final ForgeConfigSpec.BooleanValue CHUNKLOADER_REQUIRE_ONLINE;
    public static final ForgeConfigSpec.BooleanValue CHUNKLOADER_REQUIRE_FUEL;
    public static final ForgeConfigSpec.BooleanValue CHUNKLOADER_ALLOW_FUEL_PIPING;
    public static final ForgeConfigSpec.ConfigValue<String> CHUNKLOADER_FUELS;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.push("general");

        SUPER_PISTON_ROW = builder
                .comment("Maximum number of blocks a super piston can move.")
                .defineInRange("super_piston_row", 24, 1, 64);

        GRAVI_POWER = builder
                .comment("Strength of gravitational pistons.")
                .defineInRange("gravitational_piston_power", 1.5D, 0.0D, 10.0D);

        builder.pop();

        builder.push("normal_pistons");

        NORMAL_PISTONS = builder.define("enable_normal_pistons", true);

        DOUBLE_PISTON = builder.define("double_piston", true);
        TRIPLE_PISTON = builder.define("triple_piston", true);
        QUADRUPLE_PISTON = builder.define("quadruple_piston", true);
        QUINTUPLE_PISTON = builder.define("quintuple_piston", true);
        SEXTUPLE_PISTON = builder.define("sextuple_piston", true);
        SEPTUPLE_PISTON = builder.define("septuple_piston", true);
        OCTUPLE_PISTON = builder.define("octuple_piston", true);

        builder.pop();

        builder.push("normal_sticky_pistons");

        DOUBLE_STICKY_PISTON = builder.define("double_sticky_piston", true);
        TRIPLE_STICKY_PISTON = builder.define("triple_sticky_piston", true);
        QUADRUPLE_STICKY_PISTON = builder.define("quadruple_sticky_piston", true);
        QUINTUPLE_STICKY_PISTON = builder.define("quintuple_sticky_piston", true);
        SEXTUPLE_STICKY_PISTON = builder.define("sextuple_sticky_piston", true);
        SEPTUPLE_STICKY_PISTON = builder.define("septuple_sticky_piston", true);
        OCTUPLE_STICKY_PISTON = builder.define("octuple_sticky_piston", true);

        builder.pop();

        builder.push("super_pistons");

        SUPER_PISTONS = builder.define("enable_super_pistons", true);

        SUPER_PISTON = builder.define("super_piston", true);
        DOUBLE_SUPER_PISTON = builder.define("double_super_piston", true);
        TRIPLE_SUPER_PISTON = builder.define("triple_super_piston", true);
        QUADRUPLE_SUPER_PISTON = builder.define("quadruple_super_piston", true);
        QUINTUPLE_SUPER_PISTON = builder.define("quintuple_super_piston", true);
        SEXTUPLE_SUPER_PISTON = builder.define("sextuple_super_piston", true);
        SEPTUPLE_SUPER_PISTON = builder.define("septuple_super_piston", true);
        OCTUPLE_SUPER_PISTON = builder.define("octuple_super_piston", true);

        builder.pop();

        builder.push("super_sticky_pistons");

        SUPER_STICKY_PISTON = builder.define("super_sticky_piston", true);
        DOUBLE_SUPER_STICKY_PISTON = builder.define("double_super_sticky_piston", true);
        TRIPLE_SUPER_STICKY_PISTON = builder.define("triple_super_sticky_piston", true);
        QUADRUPLE_SUPER_STICKY_PISTON = builder.define("quadruple_super_sticky_piston", true);
        QUINTUPLE_SUPER_STICKY_PISTON = builder.define("quintuple_super_sticky_piston", true);
        SEXTUPLE_SUPER_STICKY_PISTON = builder.define("sextuple_super_sticky_piston", true);
        SEPTUPLE_SUPER_STICKY_PISTON = builder.define("septuple_super_sticky_piston", true);
        OCTUPLE_SUPER_STICKY_PISTON = builder.define("octuple_super_sticky_piston", true);

        builder.pop();

        builder.push("gravitational_pistons");

        GRAVITATION_PISTON = builder.define("gravitational_piston", true);
        GRAVITATION_STICKY_PISTON = builder.define("gravitational_sticky_piston", true);

        builder.pop();
        
        // Dimensional Anchors
        
        builder.push("dimensional_anchors");

        CHUNKLOADER_MAX_CHUNKS_PER_PLAYER = builder
                .comment("Maximum number of chunks loaded by each player. Use -2 for unlimited.")
                .defineInRange("max_chunks_per_player", 9, -2, 1000000);

        CHUNKLOADER_REQUIRE_ONLINE = builder
                .comment("If true, player-owned chunk loaders only operate while their owner is online.")
                .define("require_online", false);

        CHUNKLOADER_REQUIRE_FUEL = builder
                .comment("If true, chunk loaders require fuel to operate.")
                .define("require_fuel", false);

        CHUNKLOADER_ALLOW_FUEL_PIPING = builder
                .comment("If true, fuel can be supplied through pipes.")
                .define("allow_fuel_piping", false);
        
        CHUNKLOADER_FUELS = builder
                .comment(
                        "Comma-separated list of item IDs and fuel durations in ticks.",
                        "Format: minecraft:coal=12000,minecraft:charcoal=1200"
                )
                .define(
                        "fuels",
                        "minecraft:coal=12000,"
                        + "minecraft:charcoal=1200,"
                        + "minecraft:redstone=1200,"
                        + "minecraft:ender_pearl=18000,"
                        + "minecraft:magma_cream=18000,"
                        + "minecraft:ender_eye=36000,"
                        + "minecraft:dirt=20,"
                        + "minecraft:cobblestone=20,"
                        + "minecraft:stone=60,"
                        + "minecraft:netherrack=80,"
                        + "minecraft:nether_bricks=200,"
                        + "minecraft:glowstone_dust=2400"
                );

        builder.pop();

        SPEC = builder.build();
    }

    private Configurations() {
    }
}