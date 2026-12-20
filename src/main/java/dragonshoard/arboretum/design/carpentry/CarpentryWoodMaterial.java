
package dragonshoard.arboretum.design.carpentry;

import dragonshoard.arboretum.api.arboriculture.CarpentryManager;
import dragonshoard.arboretum.api.arboriculture.EnumForestryWoodType;
import dragonshoard.arboretum.api.arboriculture.EnumVanillaWoodType;
import dragonshoard.arboretum.api.arboriculture.IWoodType;
import dragonshoard.arboretum.api.arboriculture.TreeManager;
import dragonshoard.arboretum.api.arboriculture.WoodBlockKind;
import dragonshoard.arboretum.api.design.IDesignMaterial;
import dragonshoard.core.util.Translator;
import net.minecraft.world.item.ItemStack;

public enum CarpentryWoodMaterial implements IDesignMaterial {

    // Vanilla woods: indexes 0-5
    OAK(0, EnumVanillaWoodType.OAK, 11833434, "vanilla.oak"),
    SPRUCE(1, EnumVanillaWoodType.SPRUCE, 8412726, "vanilla.spruce"),
    BIRCH(2, EnumVanillaWoodType.BIRCH, 14139781, "vanilla.birch"),
    JUNGLE(3, EnumVanillaWoodType.JUNGLE, 11632732, "vanilla.jungle"),
    ACACIA(4, EnumVanillaWoodType.ACACIA, 12215095, "vanilla.acacia"),
    DARK_OAK(5, EnumVanillaWoodType.DARK_OAK, 4599061, "vanilla.big_oak"),

    // Additional Forestry woods: indexes 32-67
    FIR(32, EnumForestryWoodType.FIR, 12815444, "fir"),
    CEDAR(33, EnumForestryWoodType.CEDAR, 14181940, "cedar"),
    HEMLOCK(34, EnumForestryWoodType.HEMLOCK, 13088108, "hemlock"),
    CYPRESS(35, EnumForestryWoodType.CYPRESS, 16169052, "cypress"),
    FIG(36, EnumForestryWoodType.FIG, 13142058, "fig"),
    BEECH(37, EnumForestryWoodType.BEECH, 14784849, "beech"),
    ALDER(38, EnumForestryWoodType.ALDER, 12092755, "alder"),
    HAZEL(39, EnumForestryWoodType.HAZEL, 13480341, "hazel"),
    HORNBEAM(40, EnumForestryWoodType.HORNBEAM, 12818528, "hornbeam"),
    BOX(41, EnumForestryWoodType.BOX, 16511430, "box"),
    BUTTERNUT(42, EnumForestryWoodType.BUTTERNUT, 15510138, "butternut"),
    HICKORY(43, EnumForestryWoodType.HICKORY, 14333070, "hickory"),
    WHITEBEAM(44, EnumForestryWoodType.WHITEBEAM, 13222585, "whitebeam"),
    ELM(45, EnumForestryWoodType.ELM, 15772004, "elm"),
    APPLE(46, EnumForestryWoodType.APPLE, 6305064, "apple"),
    YEW(47, EnumForestryWoodType.YEW, 14722426, "yew"),
    PEAR(48, EnumForestryWoodType.PEAR, 12093805, "pear"),
    HAWTHORN(49, EnumForestryWoodType.HAWTHORN, 13402978, "hawthorn"),
    ROWAN(50, EnumForestryWoodType.ROWAN, 13610394, "rowan"),
    ELDER(51, EnumForestryWoodType.ELDER, 12489337, "elder"),
    MACLURA(52, EnumForestryWoodType.MACLURA, 15970862, "maclura"),
    SYZGIUM(53, EnumForestryWoodType.SYZGIUM, 15123393, "syzgium"),
    BRAZILWOOD(54, EnumForestryWoodType.BRAZILWOOD, 7487063, "brazilwood"),
    LOGWOOD(55, EnumForestryWoodType.LOGWOOD, 10762028, "logwood"),
    IROKO(56, EnumForestryWoodType.IROKO, 7681024, "iroko"),
    LOCUST(57, EnumForestryWoodType.LOCUST, 12816736, "locust"),
    EUCALYPTUS(58, EnumForestryWoodType.EUCALYPTUS, 16165771, "eucalyptus"),
    PURPLEHEART(59, EnumForestryWoodType.PURPLEHEART, 5970991, "purpleheart"),
    ASH(60, EnumForestryWoodType.ASH, 16107368, "ash"),
    HOLLY(61, EnumForestryWoodType.HOLLY, 16512743, "holly"),
    OLIVE(62, EnumForestryWoodType.OLIVE, 11578760, "olive"),
    SWEETGUM(63, EnumForestryWoodType.SWEETGUM, 13997656, "sweetgum"),
    ROSEWOOD(64, EnumForestryWoodType.ROSEWOOD, 7738624, "rosewood"),
    GINGKO(65, EnumForestryWoodType.GINGKO, 16050106, "gingko"),
    PINK_IVORY(66, EnumForestryWoodType.PINKIVORY, 15502496, "pinkivory"),
    BANANA(67, EnumForestryWoodType.BANANA, 9466691, "banana"),

    // Forestry woods: indexes 128-156
    LARCH(128, EnumForestryWoodType.LARCH, 14131085, "dragonshoard.arboretum.larch"),
    TEAK(129, EnumForestryWoodType.TEAK, 8223075, "dragonshoard.arboretum.teak"),
    FORESTRY_ACACIA(130, EnumForestryWoodType.ACACIA, 9745287, "dragonshoard.arboretum.acacia"),
    LIME(131, EnumForestryWoodType.LIME, 13544048, "dragonshoard.arboretum.lime"),
    CHESTNUT(132, EnumForestryWoodType.CHESTNUT, 12298845, "dragonshoard.arboretum.chestnut"),
    WENGE(133, EnumForestryWoodType.WENGE, 6182474, "dragonshoard.arboretum.wenge"),
    BAOBAB(134, EnumForestryWoodType.BAOBAB, 9608290, "dragonshoard.arboretum.baobab"),
    SEQUOIA(135, EnumForestryWoodType.SEQUOIA, 10050135, "dragonshoard.arboretum.sequoia"),
    KAPOK(136, EnumForestryWoodType.KAPOK, 8156212, "dragonshoard.arboretum.kapok"),
    EBONY(137, EnumForestryWoodType.EBONY, 3946288, "dragonshoard.arboretum.ebony"),
    MAHOGANY(138, EnumForestryWoodType.MAHOGANY, 7749432, "dragonshoard.arboretum.mahogany"),
    BALSA(139, EnumForestryWoodType.BALSA, 11117209, "dragonshoard.arboretum.balsa"),
    WILLOW(140, EnumForestryWoodType.WILLOW, 11710818, "dragonshoard.arboretum.willow"),
    WALNUT(141, EnumForestryWoodType.WALNUT, 6836802, "dragonshoard.arboretum.walnut"),
    GREENHEART(142, EnumForestryWoodType.GREENHEART, 5144156, "dragonshoard.arboretum.greenheart"),
    FORESTRY_CHERRY(143, EnumForestryWoodType.CHERRY, 11895348, "dragonshoard.arboretum.cherry"),
    MAHOE(144, EnumForestryWoodType.MAHOE, 8362154, "dragonshoard.arboretum.mahoe"),
    POPLAR(145, EnumForestryWoodType.POPLAR, 13619074, "dragonshoard.arboretum.poplar"),
    PALM(146, EnumForestryWoodType.PALM, 13271115, "dragonshoard.arboretum.palm"),
    PAPAYA(147, EnumForestryWoodType.PAPAYA, 14470005, "dragonshoard.arboretum.papaya"),
    PINE(148, EnumForestryWoodType.PINE, 12885585, "dragonshoard.arboretum.pine"),
    PLUM(149, EnumForestryWoodType.PLUM, 11364479, "dragonshoard.arboretum.plum"),
    MAPLE(150, EnumForestryWoodType.MAPLE, 11431211, "dragonshoard.arboretum.maple"),
    CITRUS(151, EnumForestryWoodType.CITRUS, 10266653, "dragonshoard.arboretum.citrus"),
    GIGANTEUM(152, EnumForestryWoodType.GIGANTEUM, 5186590, "dragonshoard.arboretum.giganteum"),
    IPE(153, EnumForestryWoodType.IPE, 5057822, "dragonshoard.arboretum.ipe"),
    PADAUK(154, EnumForestryWoodType.PADAUK, 11756341, "dragonshoard.arboretum.padauk"),
    COCOBOLO(155, EnumForestryWoodType.COCOBOLO, 7541506, "dragonshoard.arboretum.cocobolo"),
    ZEBRAWOOD(156, EnumForestryWoodType.ZEBRAWOOD, 10912334, "dragonshoard.arboretum.zebrawood");

    private final int index;
    private final IWoodType woodType;
    private final int colour;
    private final String translationKey;

    CarpentryWoodMaterial(
            int index,
            IWoodType woodType,
            int colour,
            String translationKey
    ) {
        this.index = index;
        this.woodType = woodType;
        this.colour = colour;
        this.translationKey = translationKey;
    }

    public int getIndex() {
        return index;
    }

    @Override
    public ItemStack getStack() {
        return getStack(true);
    }

    @Override
    public ItemStack getStack(boolean fireproof) {
        return TreeManager.woodAccess.getStack(
                woodType,
                WoodBlockKind.PLANKS,
                fireproof
        );
    }

    @Override
    public String getDesignMaterialName() {
        String woodKey = translationKey.startsWith("dragonshoard.arboretum.")
                ? translationKey.substring("dragonshoard.arboretum.".length())
                : translationKey;

        return Translator.translateToLocal(
                "dragonshoard.arboretum.planks." + woodKey
        );
    }
    
    public String getDescription() {
        String woodKey = translationKey.startsWith("dragonshoard.arboretum.")
                ? translationKey.substring("dragonshoard.arboretum.".length())
                : translationKey;

        return Translator.translateToLocal(
                "dragonshoard.arboretum.block.planks."
                        + woodKey
                        + ".desc"
        );
    }

    @Override
    public int getColour() {
        return colour;
    }
    
    public IWoodType getWoodType() {
        return woodType;
    }

    public static CarpentryWoodMaterial getByIndex(int index) {
        for (CarpentryWoodMaterial material : values()) {
            if (material.getIndex() == index) {
                return material;
            }
        }

        return null;
    }

    public static void registerAll() {
        if (CarpentryManager.carpentryInterface == null) {
            return;
        }

        for (CarpentryWoodMaterial material : values()) {
            CarpentryManager.carpentryInterface.registerCarpentryWood(
                    material.index,
                    material
            );
        }
    }
}
