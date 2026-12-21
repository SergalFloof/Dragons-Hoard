package dragonshoard.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class MusicDiscConfig {

    public static final ForgeConfigSpec.BooleanValue CREEPERS_DROP_CUSTOM_DISCS;
    public static final ForgeConfigSpec.BooleanValue ENABLE_CUSTOM_MOB_DROPS;
    public static final ForgeConfigSpec.BooleanValue SHOW_SONG_AS_ITEM_NAME;
    public static final ForgeConfigSpec SPEC;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.push("music_discs");

        CREEPERS_DROP_CUSTOM_DISCS = builder
                .comment("Allow creepers killed by skeletons to drop custom music discs alongside vanilla discs.")
                .define("creepers_drop_custom_discs", true);

        ENABLE_CUSTOM_MOB_DROPS = builder
                .comment("Enable custom mob drop rules defined in disc JSON files.")
                .define("enable_custom_mob_drops", true);

        SHOW_SONG_AS_ITEM_NAME = builder
                .comment("Display the song title directly as the item name instead of in the tooltip.")
                .define("show_song_as_item_name", false);

        builder.pop();
        SPEC = builder.build();
    }

    private MusicDiscConfig() {}
}
