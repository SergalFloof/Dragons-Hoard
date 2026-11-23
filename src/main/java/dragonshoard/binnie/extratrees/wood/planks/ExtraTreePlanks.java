
package dragonshoard.binnie.extratrees.wood.planks;

import dragonshoard.binnie.extratrees.wood.EnumETLog;
import dragonshoard.binnie.extratrees.wood.IFenceProvider;
import dragonshoard.forestry.api.arboriculture.TreeManager;
import dragonshoard.forestry.api.arboriculture.WoodBlockKind;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.utils.Translator;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public enum ExtraTreePlanks implements IPlankType, IFenceProvider, StringRepresentable {
    Fir(12815444),
    Cedar(14181940),
    Hemlock(13088108),
    Cypress(16169052),
    Fig(13142058),
    Beech(14784849),
    Alder(12092755),
    Hazel(13480341),
    Hornbeam(12818528),
    Box(16511430),
    Butternut(15510138),
    Hickory(14333070),
    Whitebeam(13222585),
    Elm(15772004),
    Apple(6305064),
    Yew(14722426),
    Pear(12093805),
    Hawthorn(13402978),
    Rowan(13610394),
    Elder(12489337),
    Maclura(15970862),
    Syzgium(15123393),
    Brazilwood(7487063),
    Logwood(10762028),
    Iroko(7681024),
    Locust(12816736),
    Eucalyptus(16165771),
    Purpleheart(5970991),
    Ash(16107368),
    Holly(16512743),
    Olive(11578760),
    Sweetgum(13997656),
    Rosewood(7738624),
    Gingko(16050106),
    PinkIvory(15502496),
    Banana(9466691);

    public static final ExtraTreePlanks[] VALUES = values();

    private final int color;
    private EnumETLog woodType;

    ExtraTreePlanks(int color) {
        this.color = color;
    }

    public static void initWoodTypes() {
        Fir.setWoodType(EnumETLog.Fir);
        Cedar.setWoodType(EnumETLog.Cedar);
        Hemlock.setWoodType(EnumETLog.Hemlock);
        Cypress.setWoodType(EnumETLog.Cypress);
        Fig.setWoodType(EnumETLog.Fig);
        Beech.setWoodType(EnumETLog.Beech);
        Alder.setWoodType(EnumETLog.Alder);
        Hazel.setWoodType(EnumETLog.Hazel);
        Hornbeam.setWoodType(EnumETLog.Hornbeam);
        Box.setWoodType(EnumETLog.Box);
        Butternut.setWoodType(EnumETLog.Butternut);
        Hickory.setWoodType(EnumETLog.Hickory);
        Whitebeam.setWoodType(EnumETLog.Whitebeam);
        Elm.setWoodType(EnumETLog.Elm);
        Apple.setWoodType(EnumETLog.Apple);
        Yew.setWoodType(EnumETLog.Yew);
        Pear.setWoodType(EnumETLog.Pear);
        Hawthorn.setWoodType(EnumETLog.Hawthorn);
        Rowan.setWoodType(EnumETLog.Rowan);
        Elder.setWoodType(EnumETLog.Elder);
        Maclura.setWoodType(EnumETLog.Maclura);
        Syzgium.setWoodType(EnumETLog.Syzgium);
        Brazilwood.setWoodType(EnumETLog.Brazilwood);
        Logwood.setWoodType(EnumETLog.Logwood);
        Iroko.setWoodType(EnumETLog.Iroko);
        Locust.setWoodType(EnumETLog.Locust);
        Eucalyptus.setWoodType(EnumETLog.Eucalyptus);
        Purpleheart.setWoodType(EnumETLog.Purpleheart);
        Ash.setWoodType(EnumETLog.Ash);
        Holly.setWoodType(EnumETLog.Holly);
        Olive.setWoodType(EnumETLog.Olive);
        Sweetgum.setWoodType(EnumETLog.Sweetgum);
        Rosewood.setWoodType(EnumETLog.Rosewood);
        Gingko.setWoodType(EnumETLog.Gingko);
        PinkIvory.setWoodType(EnumETLog.PinkIvory);
        Banana.setWoodType(EnumETLog.Banana);
    }

    @Override
    public EnumETLog getWoodType() {
        return woodType;
    }

    public void setWoodType(EnumETLog woodType) {
        this.woodType = woodType;
    }

    @Override
    public String getSerializedName() {
        return "block.planks." + name().toLowerCase();
    }

    @Override
    public String getDesignMaterialName() {
        return Translator.translateToLocal(
                "extratrees.block.planks." + name().toLowerCase()
        );
    }

    @Override
    public String getPlankTextureName() {
        return Constants.EXTRA_TREES_MOD_ID
                + ":blocks/planks/"
                + name().toLowerCase();
    }

    @Override
    public String getDescription() {
        return Translator.translateToLocal(
                "extratrees.block.planks."
                        + name().toLowerCase()
                        + ".desc"
        );
    }

    @Override
    public int getColour() {
        return color;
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
    public ItemStack getStack() {
        return getStack(true);
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public TextureAtlasSprite getSprite() {
        ResourceLocation texture = ResourceLocation.tryParse(
                getPlankTextureName()
        );

        if (texture == null) {
            throw new IllegalStateException(
                    "Invalid plank texture location: " + getPlankTextureName()
            );
        }

        return Minecraft.getInstance()
                .getTextureAtlas(TextureAtlas.LOCATION_BLOCKS)
                .apply(texture);
    }

    @Override
    public ItemStack getFence() {
        return TreeManager.woodAccess.getStack(
                woodType,
                WoodBlockKind.FENCE,
                false
        );
    }
}
