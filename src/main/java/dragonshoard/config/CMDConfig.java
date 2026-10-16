
package dragonshoard.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class CMDConfig {

    private static final ForgeConfigSpec.Builder BUILDER =
            new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec.BooleanValue CREEPERS_DROP_DISCS_WHEN_SHOT_BY_SKELETONS;
    public static final ForgeConfigSpec.BooleanValue ENABLE_DISCS_CRAFTING;
    public static final ForgeConfigSpec.BooleanValue ENABLE_DISCS_DROPPING_BY_MOBS;
    public static final ForgeConfigSpec.BooleanValue ENABLE_DISCS_GENERATION_IN_DUNGEONS;
    public static final ForgeConfigSpec.BooleanValue UPDATE_DISCS_WHEN_LAUNCHING_MINECRAFT;
    public static final ForgeConfigSpec.BooleanValue DISC_NAME_IS_SONG_NAME;

    public static final ForgeConfigSpec SPEC;

    static {
        BUILDER.push("Mod options");

        CREEPERS_DROP_DISCS_WHEN_SHOT_BY_SKELETONS =
                BUILDER.define("creepers_drop_discs_when_shot_by_skeletons", true);

        ENABLE_DISCS_CRAFTING =
                BUILDER.define("enable_discs_crafting", true);

        ENABLE_DISCS_DROPPING_BY_MOBS =
                BUILDER.define("enable_discs_dropping_by_mobs", true);

        ENABLE_DISCS_GENERATION_IN_DUNGEONS =
                BUILDER.define("enable_discs_generation_in_dungeons", true);

        UPDATE_DISCS_WHEN_LAUNCHING_MINECRAFT =
                BUILDER.define("update_discs_when_launching_Minecraft", true);

        DISC_NAME_IS_SONG_NAME =
                BUILDER.define("disc_name_is_song_name", false);

        BUILDER.pop();

        SPEC = BUILDER.build();
    }

    private CMDConfig() {
    }
}