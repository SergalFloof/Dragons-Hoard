package dragonshoard.binnie.botany.ceramic;

import dragonshoard.binnie.botany.api.genetics.EnumFlowerColor;
import dragonshoard.binnie.botany.modules.ModuleCeramic;
import dragonshoard.binnie.botany.registration.BotanyBlockRegistration;
import dragonshoard.binnie.design.api.IDesignMaterial;
import net.minecraft.world.item.ItemStack;

import java.util.LinkedHashMap;
import java.util.Map;

public class CeramicColor implements IDesignMaterial {

    private static final Map<EnumFlowerColor, CeramicColor> MAP = new LinkedHashMap<>();

    static {
        for (EnumFlowerColor color : EnumFlowerColor.values()) {
            MAP.put(color, new CeramicColor(color));
        }
    }

    private final EnumFlowerColor color;

    CeramicColor(EnumFlowerColor color) {
        this.color = color;
    }

    public static CeramicColor get(EnumFlowerColor color) {
        return MAP.get(color);
    }

    @Override
    public ItemStack getStack() {
        ItemStack stack = new ItemStack(BotanyBlockRegistration.CERAMIC.get());
        stack.getOrCreateTag().putInt("Color", color.getFlowerColorAllele().getID());
        return stack;
    }

    @Override
    public ItemStack getStack(boolean fireproof) {
        return getStack();
    }

    @Override
    public String getDesignMaterialName() {
        return color.getSerializedName();
    }

    @Override
    public int getColour() {
        return color.getFlowerColorAllele().getColor(false);
    }

    public int getMaterialIndex() {
        return color.ordinal();
    }
}