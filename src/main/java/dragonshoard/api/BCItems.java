package dragonshoard.api;

import net.minecraft.world.item.Item;
import net.minecraftforge.registries.ObjectHolder;

public class BCItems {

    public static class Lib {
        @ObjectHolder(registryName = "minecraft:item", value = "buildcraftlib:guide")
        public static final Item GUIDE = null;
        @ObjectHolder(registryName = "minecraft:item", value = "buildcraftlib:guide_note")
        public static final Item GUIDE_NOTE = null;
        @ObjectHolder(registryName = "minecraft:item", value = "buildcraftlib:debugger")
        public static final Item DEBUGGER = null;
    }

    public static class Core {
        @ObjectHolder(registryName = "minecraft:item", value = "buildcraftcore:gear_wood")
        public static final Item GEAR_WOOD = null;
        @ObjectHolder(registryName = "minecraft:item", value = "buildcraftcore:gear_stone")
        public static final Item GEAR_STONE = null;
        @ObjectHolder(registryName = "minecraft:item", value = "buildcraftcore:gear_iron")
        public static final Item GEAR_IRON = null;
        @ObjectHolder(registryName = "minecraft:item", value = "buildcraftcore:gear_gold")
        public static final Item GEAR_GOLD = null;
        @ObjectHolder(registryName = "minecraft:item", value = "buildcraftcore:gear_diamond")
        public static final Item GEAR_DIAMOND = null;
        @ObjectHolder(registryName = "minecraft:item", value = "buildcraftcore:wrench")
        public static final Item WRENCH = null;
        @ObjectHolder(registryName = "minecraft:item", value = "buildcraftcore:paintbrush")
        public static final Item PAINTBRUSH = null;
        @ObjectHolder(registryName = "minecraft:item", value = "buildcraftcore:list")
        public static final Item LIST = null;
        @ObjectHolder(registryName = "minecraft:item", value = "buildcraftcore:map_location")
        public static final Item MAP_LOCATION = null;
        @ObjectHolder(registryName = "minecraft:item", value = "buildcraftcore:marker_connector")
        public static final Item MARKER_CONNECTOR = null;
        @ObjectHolder(registryName = "minecraft:item", value = "buildcraftcore:volume_box")
        public static final Item VOLUME_BOX = null;
        @ObjectHolder(registryName = "minecraft:item", value = "buildcraftcore:goggles")
        public static final Item GOGGLES = null;
        @ObjectHolder(registryName = "minecraft:item", value = "buildcraftcore:fragile_fluid_shard")
        public static final Item FRAGILE_FLUID_SHARD = null;
    }

    public static class Builders {
    }

    public static class Energy {
        @ObjectHolder(registryName = "minecraft:item", value = "buildcraftenergy:glob_of_oil")
        public static final Item GLOB_OF_OIL = null;
    }

    public static class Factory {
        @ObjectHolder(registryName = "minecraft:item", value = "buildcraftfactory:plastic_sheet")
        public static final Item PLASTIC_SHEET = null;
        @ObjectHolder(registryName = "minecraft:item", value = "buildcraftfactory:water_gel")
        public static final Item WATER_GEL = null;
        @ObjectHolder(registryName = "minecraft:item", value = "buildcraftfactory:gelled_water")
        public static final Item GELLED_WATER = null;
    }

    public static class Transport {
        @ObjectHolder(registryName = "minecraft:item", value = "buildcrafttransport:plug_blocker")
        public static final Item PLUG_BLOCKER = null;
        @ObjectHolder(registryName = "minecraft:item", value = "buildcrafttransport:plug_power_adaptor")
        public static final Item PLUG_POWER_ADAPTOR = null;
        @ObjectHolder(registryName = "minecraft:item", value = "buildcrafttransport:pipe_structure")
        public static final Item PIPE_STRUCTURE = null;
        @ObjectHolder(registryName = "minecraft:item", value = "buildcrafttransport:pipe_wood_item")
        public static final Item PIPE_WOOD_ITEM = null;
        @ObjectHolder(registryName = "minecraft:item", value = "buildcrafttransport:pipe_emzuli_item")
        public static final Item PIPE_EMZULI_ITEM = null;
        @ObjectHolder(registryName = "minecraft:item", value = "buildcrafttransport:pipe_diamond_wood_item")
        public static final Item PIPE_DIAMOND_WOOD_ITEM = null;
        @ObjectHolder(registryName = "minecraft:item", value = "buildcrafttransport:pipe_wood_fluid")
        public static final Item PIPE_WOOD_FLUID = null;
        @ObjectHolder(registryName = "minecraft:item", value = "buildcrafttransport:pipe_diamond_wood_fluid")
        public static final Item PIPE_DIAMOND_WOOD_FLUID = null;
    }

    public static class Silicon {
        @ObjectHolder(registryName = "minecraft:item", value = "buildcraftsilicon:redstone_chipset")
        public static final Item REDSTONE_CHIPSET = null;
        @ObjectHolder(registryName = "minecraft:item", value = "buildcraftsilicon:plug_pulsar")
        public static final Item PLUG_PULSAR = null;
    }

    public static class Robotics {
    }
}