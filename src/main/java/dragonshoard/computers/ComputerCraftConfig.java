package dragonshoard.computers;

import net.minecraftforge.common.ForgeConfigSpec;

import java.util.Arrays;
import java.util.List;

public final class ComputerCraftConfig
{
    private ComputerCraftConfig()
    {
    }

    public static final ForgeConfigSpec SPEC;

    // HTTP settings
    public static final ForgeConfigSpec.BooleanValue HTTP_ENABLE;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> HTTP_WHITELIST;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> HTTP_BLACKLIST;

    // General computer settings
    public static final ForgeConfigSpec.BooleanValue DISABLE_LUA51_FEATURES;
    public static final ForgeConfigSpec.ConfigValue<String> DEFAULT_COMPUTER_SETTINGS;
    public static final ForgeConfigSpec.BooleanValue LOG_PERIPHERAL_ERRORS;
    public static final ForgeConfigSpec.BooleanValue ENABLE_LAN_SEND_FROM;

    // Command blocks
    public static final ForgeConfigSpec.BooleanValue ENABLE_COMMAND_BLOCK;

    // Wireless modem settings
    public static final ForgeConfigSpec.IntValue MODEM_RANGE;
    public static final ForgeConfigSpec.IntValue MODEM_HIGH_ALTITUDE_RANGE;
    public static final ForgeConfigSpec.IntValue MODEM_RANGE_DURING_STORM;
    public static final ForgeConfigSpec.IntValue MODEM_HIGH_ALTITUDE_RANGE_DURING_STORM;

    // Storage settings
    public static final ForgeConfigSpec.IntValue COMPUTER_SPACE_LIMIT;
    public static final ForgeConfigSpec.IntValue FLOPPY_SPACE_LIMIT;
    public static final ForgeConfigSpec.IntValue MAXIMUM_FILES_OPEN;

    // Speaker settings
    public static final ForgeConfigSpec.IntValue MAX_NOTES_PER_TICK;

    static
    {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.push("general");

        HTTP_ENABLE = builder
            .comment("Enable the \"http\" API on Computers. See \"http_whitelist\" and \"http_blacklist\" for more fine-grained control.")
            .define("http_enable", true);

        HTTP_WHITELIST = builder
            .comment(
                "A list of wildcards for domains or IP ranges that can be accessed through the \"http\" API on Computers.",
                "Set this to \"*\" to access the entire internet.",
                "Example: \"*.pastebin.com\" will restrict access to subdomains of pastebin.com.",
                "You can use domain names, wildcards, or CIDR notation."
            )
            .defineListAllowEmpty(
                "http_whitelist",
                Arrays.asList("*"),
                value -> value instanceof String
            );

        HTTP_BLACKLIST = builder
            .comment(
                "A list of wildcards for domains or IP ranges that cannot be accessed through the \"http\" API on Computers.",
                "If this is empty, all whitelisted domains will be accessible.",
                "You can use domain names, wildcards, or CIDR notation."
            )
            .defineListAllowEmpty(
                "http_blacklist",
                Arrays.asList(
                    "127.0.0.0/8",
                    "10.0.0.0/8",
                    "172.16.0.0/12",
                    "192.168.0.0/16",
                    "fd00::/8"
                ),
                value -> value instanceof String
            );
        
        ENABLE_LAN_SEND_FROM = builder
        	    .comment("Enable the sendFrom method on LAN NIC peripherals.")
        	    .define("enableLanSendFrom", false);

        DISABLE_LUA51_FEATURES = builder
            .comment("Set this to true to disable Lua 5.1 functions that will be removed in a future update.")
            .define("disable_lua51_features", false);

        DEFAULT_COMPUTER_SETTINGS = builder
            .comment("A comma-separated list of default system settings to set on new computers.")
            .define("default_computer_settings", "");

        LOG_PERIPHERAL_ERRORS = builder
            .comment("Log exceptions thrown by peripherals and other Lua objects. This can help mod authors debug problems but may cause log spam.")
            .define("logPeripheralErrors", false);

        ENABLE_COMMAND_BLOCK = builder
            .comment("Enable Command Block peripheral support.")
            .define("enableCommandBlock", false);

        // Wireless modem settings
        MODEM_RANGE = builder
        	    .comment("The range of Wireless Modems at low altitude in clear weather, in meters.")
        	    .defineInRange("modem_range", 64, 0, Integer.MAX_VALUE);

        	MODEM_HIGH_ALTITUDE_RANGE = builder
        	    .comment("The range of Wireless Modems at maximum altitude in clear weather, in meters.")
        	    .defineInRange("modem_highAltitudeRange", 384, 0, Integer.MAX_VALUE);

        	MODEM_RANGE_DURING_STORM = builder
        	    .comment("The range of Wireless Modems at low altitude in stormy weather, in meters.")
        	    .defineInRange("modem_rangeDuringStorm", 64, 0, Integer.MAX_VALUE);

        	MODEM_HIGH_ALTITUDE_RANGE_DURING_STORM = builder
        	    .comment("The range of Wireless Modems at maximum altitude in stormy weather, in meters.")
        	    .defineInRange("modem_highAltitudeRangeDuringStorm", 384, 0, Integer.MAX_VALUE);

        	COMPUTER_SPACE_LIMIT = builder
        	    .comment("The disk space limit for computers, in bytes.")
        	    .defineInRange("computerSpaceLimit", 1000000, 0, Integer.MAX_VALUE);

        	FLOPPY_SPACE_LIMIT = builder
        	    .comment("The disk space limit for floppy disks, in bytes.")
        	    .defineInRange("floppySpaceLimit", 125000, 0, Integer.MAX_VALUE);

        	MAXIMUM_FILES_OPEN = builder
        	    .comment("The maximum number of files a computer can have open at once. Set to 0 for unlimited.")
        	    .defineInRange("maximumFilesOpen", 128, 0, Integer.MAX_VALUE);

        	MAX_NOTES_PER_TICK = builder
        	    .comment("Maximum amount of notes a speaker can play at once.")
        	    .defineInRange("maxNotesPerTick", 8, 0, Integer.MAX_VALUE);

        builder.pop();

        SPEC = builder.build();
    }
}