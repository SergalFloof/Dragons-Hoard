
package dragonshoard.misc.pipes.core;

import java.util.Arrays;

import dragonshoard.api.pipes.core.PipeApi;
import dragonshoard.api.pipes.core.PipeDefinition;
import dragonshoard.api.pipes.core.PipeDefinition.PipeDefinitionBuilder;
import dragonshoard.api.pipes.core.PipeFlowType;

import dragonshoard.misc.pipes.core.behaviour.PipeBehaviourClay;
import dragonshoard.misc.pipes.core.behaviour.PipeBehaviourCobble;
import dragonshoard.misc.pipes.core.behaviour.PipeBehaviourDaizuli;
import dragonshoard.misc.pipes.core.behaviour.PipeBehaviourDiamondFluid;
import dragonshoard.misc.pipes.core.behaviour.PipeBehaviourDiamondItem;
import dragonshoard.misc.pipes.core.behaviour.PipeBehaviourEmzuli;
import dragonshoard.misc.pipes.core.behaviour.PipeBehaviourGold;
import dragonshoard.misc.pipes.core.behaviour.PipeBehaviourIron;
import dragonshoard.misc.pipes.core.behaviour.PipeBehaviourLapis;
import dragonshoard.misc.pipes.core.behaviour.PipeBehaviourLimiter;
import dragonshoard.misc.pipes.core.behaviour.PipeBehaviourObsidian;
import dragonshoard.misc.pipes.core.behaviour.PipeBehaviourQuartz;
import dragonshoard.misc.pipes.core.behaviour.PipeBehaviourSandstone;
import dragonshoard.misc.pipes.core.behaviour.PipeBehaviourStone;
import dragonshoard.misc.pipes.core.behaviour.PipeBehaviourStripes;
import dragonshoard.misc.pipes.core.behaviour.PipeBehaviourStructure;
import dragonshoard.misc.pipes.core.behaviour.PipeBehaviourVoid;
import dragonshoard.misc.pipes.core.behaviour.PipeBehaviourWood;
import dragonshoard.misc.pipes.core.behaviour.PipeBehaviourWoodDiamond;

import net.minecraft.core.Direction;
import net.minecraft.world.item.DyeColor;

public final class BCTransportPipes {

    public static PipeDefinition structure;

    public static PipeDefinition woodItem;
    public static PipeDefinition woodFluid;
    public static PipeDefinition woodRf;

    public static PipeDefinition stoneItem;
    public static PipeDefinition stoneFluid;
    public static PipeDefinition stoneRf;

    public static PipeDefinition cobbleItem;
    public static PipeDefinition cobbleFluid;
    public static PipeDefinition cobbleRf;

    public static PipeDefinition quartzItem;
    public static PipeDefinition quartzFluid;
    public static PipeDefinition quartzRf;

    public static PipeDefinition goldItem;
    public static PipeDefinition goldFluid;
    public static PipeDefinition goldRf;

    public static PipeDefinition sandstoneItem;
    public static PipeDefinition sandstoneFluid;
    public static PipeDefinition sandstoneRf;

    public static PipeDefinition ironItem;
    public static PipeDefinition ironFluid;
    public static PipeDefinition ironRf;

    public static PipeDefinition diamondItem;
    public static PipeDefinition diamondFluid;
    public static PipeDefinition diamondRf;

    public static PipeDefinition diaWoodItem;
    public static PipeDefinition diaWoodFluid;
    public static PipeDefinition diaWoodRf;

    public static PipeDefinition clayItem;
    public static PipeDefinition clayFluid;

    public static PipeDefinition voidItem;
    public static PipeDefinition voidFluid;

    public static PipeDefinition obsidianItem;

    public static PipeDefinition lapisItem;
    public static PipeDefinition daizuliItem;
    public static PipeDefinition emzuliItem;
    public static PipeDefinition stripesItem;

    private BCTransportPipes() {
    }

    public static void preInit() {
        DefinitionBuilder builder = new DefinitionBuilder();

        builder.logic(PipeBehaviourStructure::new, PipeBehaviourStructure::new);
        builder.builder.enableBorderColouring();
        structure = builder.idTex("structure")
                .flow(PipeApi.flowStructure)
                .define();
        builder.builder.enableColouring();

        builder.logic(PipeBehaviourWood::new, PipeBehaviourWood::new)
                .texSuffixes("_clear", "_filled");
        builder.builder.itemTex(0, 0, 1);
        woodItem = builder.idTexPrefix("wood_item").flowItem().define();
        builder.texSuffixes("_clear", "_filled");
        woodFluid = builder.idTexPrefix("wood_fluid").flowFluid().define();
        builder.texSuffixes("_clear", "_filled");
        woodRf = builder.idTexPrefix("wood_rf").flowRf().define();
        builder.builder.itemTex(0);

        builder.logic(PipeBehaviourStone::new, PipeBehaviourStone::new);
        stoneItem = builder.idTex("stone_item").flowItem().define();
        stoneFluid = builder.idTex("stone_fluid").flowFluid().define();
        stoneRf = builder.idTexPrefix("stone_rf").flowRf().define();

        builder.logic(PipeBehaviourCobble::new, PipeBehaviourCobble::new);
        cobbleItem = builder.idTex("cobblestone_item").flowItem().define();
        cobbleFluid = builder.idTex("cobblestone_fluid").flowFluid().define();
        cobbleRf = builder.idTexPrefix("cobblestone_rf").flowRf().define();

        builder.logic(PipeBehaviourQuartz::new, PipeBehaviourQuartz::new);
        quartzItem = builder.idTex("quartz_item").flowItem().define();
        quartzFluid = builder.idTex("quartz_fluid").flowFluid().define();
        quartzRf = builder.idTexPrefix("quartz_rf").flowRf().define();

        builder.logic(PipeBehaviourGold::new, PipeBehaviourGold::new);
        goldItem = builder.idTex("gold_item").flowItem().define();
        goldFluid = builder.idTex("gold_fluid").flowFluid().define();
        goldRf = builder.idTexPrefix("gold_rf").flowRf().define();

        builder.logic(PipeBehaviourSandstone::new, PipeBehaviourSandstone::new);
        sandstoneItem = builder.idTex("sandstone_item").flowItem().define();
        sandstoneFluid = builder.idTex("sandstone_fluid").flowFluid().define();
        sandstoneRf = builder.idTexPrefix("sandstone_rf").flowRf().define();

        builder.logic(PipeBehaviourIron::new, PipeBehaviourIron::new)
                .texSuffixes("_clear", "_filled");
        builder.builder.itemTex(0, 0, 1);
        ironItem = builder.idTexPrefix("iron_item").flowItem().define();
        builder.texSuffixes("_clear", "_filled");
        ironFluid = builder.idTexPrefix("iron_fluid").flowFluid().define();
        builder.builder.itemTex(0);

        String[] diamondTextureSuffixes = new String[8];
        diamondTextureSuffixes[0] = "";
        diamondTextureSuffixes[7] = "_itemstack";

        for (Direction face : Direction.values()) {
            diamondTextureSuffixes[face.ordinal() + 1] =
                    "_" + face.getName();
        }

        builder.logic(
                PipeBehaviourDiamondItem::new,
                PipeBehaviourDiamondItem::new
        ).texSuffixes(diamondTextureSuffixes);
        builder.builder.itemTex(7);
        diamondItem = builder.idTexPrefix("diamond_item")
                .flowItem()
                .define();

        builder.logic(
                PipeBehaviourDiamondFluid::new,
                PipeBehaviourDiamondFluid::new
        );
        builder.texSuffixes(diamondTextureSuffixes);
        diamondFluid = builder.idTexPrefix("diamond_fluid")
                .flowFluid()
                .define();
        builder.builder.itemTex(0);

        builder.logic(PipeBehaviourLimiter::new, PipeBehaviourLimiter::new)
                .flowRf();
        builder.texSuffixes(
                "_m0",
                "_m4",
                "_m8",
                "_m16",
                "_m32",
                "_m64",
                "_m128"
        );
        builder.builder.itemTex(6);
        ironRf = builder.idTexPrefix("iron_rf").define();
        builder.texSuffixes(
                "_m0", "_m4", "_m8", "_m16", "_m32", "_m64", "_m128"
        );
        diamondRf = builder.idTexPrefix("diamond_rf").define();
        builder.builder.itemTex(0);

        builder.logic(
                PipeBehaviourWoodDiamond::new,
                PipeBehaviourWoodDiamond::new
        ).texSuffixes("_clear", "_filled");
        builder.builder.itemTex(0, 0, 1);
        diaWoodItem = builder.idTexPrefix("diamond_wood_item")
                .flowItem()
                .define();
        builder.texSuffixes("_clear", "_filled");
        diaWoodFluid = builder.idTexPrefix("diamond_wood_fluid")
                .flowFluid()
                .define();
        builder.texSuffixes("_clear", "_filled");
        diaWoodRf = builder.idTexPrefix("diamond_wood_rf")
                .flowRf()
                .define();
        builder.builder.itemTex(0);

        builder.logic(PipeBehaviourClay::new, PipeBehaviourClay::new);
        clayItem = builder.idTex("clay_item").flowItem().define();
        clayFluid = builder.idTex("clay_fluid").flowFluid().define();

        builder.logic(PipeBehaviourVoid::new, PipeBehaviourVoid::new);
        voidItem = builder.idTex("void_item").flowItem().define();
        voidFluid = builder.idTex("void_fluid").flowFluid().define();

        builder.logic(PipeBehaviourObsidian::new, PipeBehaviourObsidian::new);
        obsidianItem = builder.idTex("obsidian_item").flowItem().define();

        DyeColor[] colourArray = DyeColor.values();
        String[] texSuffix = new String[16];

        for (int i = 0; i < 16; i++) {
            texSuffix[i] = "_" + colourArray[i].getName();
        }

        builder.logic(PipeBehaviourLapis::new, PipeBehaviourLapis::new)
                .texSuffixes(texSuffix);
        lapisItem = builder.idTexPrefix("lapis_item").flowItem().define();

        String[] texSuffixPlus = Arrays.copyOf(texSuffix, 17);
        texSuffixPlus[16] = "_filled";

        builder.logic(PipeBehaviourDaizuli::new, PipeBehaviourDaizuli::new)
                .texSuffixes(texSuffixPlus);
        builder.builder.itemTex(0, 0, 16);
        daizuliItem = builder.idTexPrefix("daizuli_item")
                .flowItem()
                .define();

        builder.logic(PipeBehaviourEmzuli::new, PipeBehaviourEmzuli::new)
                .texSuffixes("_clear", "_filled");
        builder.builder.itemTex(0, 0, 1);
        emzuliItem = builder.idTexPrefix("emzuli_item")
                .flowItem()
                .define();

        builder.builder.itemTex(0);
        builder.logic(PipeBehaviourStripes::new, PipeBehaviourStripes::new);
        stripesItem = builder.idTex("stripes_item").flowItem().define();
    }

    private static class DefinitionBuilder {

        private final PipeDefinitionBuilder builder =
                new PipeDefinitionBuilder();

        private DefinitionBuilder idTexPrefix(String name) {
            builder.idTexPrefix(name);
            return this;
        }

        private DefinitionBuilder idTex(String name) {
            builder.idTex(name);
            return this;
        }

        private DefinitionBuilder texSuffixes(String... suffixes) {
            builder.texSuffixes(suffixes);
            return this;
        }

        private DefinitionBuilder logic(
                PipeDefinition.IPipeCreator creator,
                PipeDefinition.IPipeLoader loader
        ) {
            builder.logic(creator, loader);
            return this;
        }

        private DefinitionBuilder flowItem() {
            builder.flowItem();
            return this;
        }

        private DefinitionBuilder flowFluid() {
            builder.flowFluid();
            return this;
        }

        private DefinitionBuilder flowRf() {
            builder.flowRf();
            return this;
        }

        private DefinitionBuilder flow(PipeFlowType flow) {
            builder.flow(flow);
            return this;
        }

        private PipeDefinition define() {
            PipeDefinition definition = new PipeDefinition(builder);
            PipeRegistry.INSTANCE.registerPipe(definition);

            // Suffixes describe one texture family only. Do not leak them into
            // the next pipe definition unless that definition opts in again.
            builder.textureSuffixes = new String[]{""};
            return definition;
        }
    }
}
