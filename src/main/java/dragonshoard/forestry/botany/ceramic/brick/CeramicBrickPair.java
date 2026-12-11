package dragonshoard.forestry.botany.ceramic.brick;

import com.google.common.base.Preconditions;



import dragonshoard.forestry.api.botany.genetics.EnumFlowerColor;
import dragonshoard.forestry.registration.BlockRegistration;
import dragonshoard.forestry.core.utils.Translator;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

public class CeramicBrickPair {

    public static final CeramicBrickPair EMPTY = new CeramicBrickPair(
            EnumFlowerColor.DarkSeaGreen,
            EnumFlowerColor.DarkSeaGreen,
            CeramicBrickType.TILE
    );

    private final EnumFlowerColor colorFirst;
    private final EnumFlowerColor colorSecond;

    private CeramicBrickType type;
    private int ordinal;

    public CeramicBrickPair(
            EnumFlowerColor colorFirst,
            EnumFlowerColor colorSecond,
            CeramicBrickType type
    ) {
        this.colorFirst = colorFirst;
        this.colorSecond = colorSecond;
        this.type = type;
        updateOrdinal();
    }

    public CeramicBrickPair(ItemStack stack) {
        this(getId(stack));
    }

    public CeramicBrickPair(int id) {
        colorFirst = EnumFlowerColor.get(id & 0xFF);
        colorSecond = EnumFlowerColor.get((id >> 8) & 0xFF);
        type = CeramicBrickType.get((id >> 16) & 0xFF);
        updateOrdinal();
    }

    private void updateOrdinal() {
        ordinal = colorFirst.ordinal()
                + colorSecond.ordinal() * 256
                + type.ordinal() * 256 * 256;
    }

    public boolean isTwoColors() {
        return type.canDouble() && colorSecond != colorFirst;
    }

    public static int getId(ItemStack stack) {
        if (!stack.hasTag()) {
            return EMPTY.ordinal();
        }

        CompoundTag tag = stack.getTag();
        return tag != null ? tag.getInt("id") : EMPTY.ordinal();
    }

    public ItemStack getStack(int amount) {
    	ItemStack stack = new ItemStack(BlockRegistration.BOTANY_CERAMIC_BRICK.get(), amount);
        stack.getOrCreateTag().putInt("id", ordinal());
        return stack;
    }

    public String getName() {
        String name = colorFirst.getFlowerColorAllele().getColorName();

        if (type.canDouble() && colorSecond != colorFirst) {
            name += " & " + colorSecond.getFlowerColorAllele().getColorName();
        }

        return Translator.translateToLocalUnformatted(
                "botany.ceramic.type." + type.getId() + ".name"
        ).replace("%s", name);
    }

    public int ordinal() {
        return ordinal;
    }

    @Nullable
    public TextureAtlasSprite getSprite(int pass) {
        TextureAtlasSprite[] sprites = type.getSprites();

        Preconditions.checkState(
                sprites != null,
                "Sprites have not been registered."
        );

        return sprites[pass];
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(type.ordinal());
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof CeramicBrickPair other
                && other.type == type;
    }

    public EnumFlowerColor getColorFirst() {
        return colorFirst;
    }

    public EnumFlowerColor getColorSecond() {
        return colorSecond;
    }

    public CeramicBrickType getType() {
        return type;
    }

    public void setType(CeramicBrickType type) {
        this.type = type;
        updateOrdinal();
    }
}