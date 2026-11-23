
package dragonshoard.binnie.extratrees.genetics;

import com.google.common.base.Preconditions;

import dragonshoard.forestry.api.arboriculture.IWoodProvider;
import dragonshoard.forestry.api.arboriculture.IWoodType;
import dragonshoard.forestry.api.arboriculture.TreeManager;
import dragonshoard.forestry.api.arboriculture.WoodBlockKind;
import dragonshoard.forestry.api.core.ITextureManager;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;

public class WoodProvider implements IWoodProvider {

    private final IWoodType type;

    @OnlyIn(Dist.CLIENT)
    @Nullable
    private TextureAtlasSprite trunk;

    @OnlyIn(Dist.CLIENT)
    @Nullable
    private TextureAtlasSprite bark;

    public WoodProvider(IWoodType type) {
        this.type = type;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void registerSprites(Item item, ITextureManager manager) {
        ResourceLocation trunkLocation = ResourceLocation.tryParse(type.getHeartTexture());
        ResourceLocation barkLocation = ResourceLocation.tryParse(type.getBarkTexture());

        Preconditions.checkNotNull(trunkLocation, "Invalid heartwood texture: %s", type.getHeartTexture());
        Preconditions.checkNotNull(barkLocation, "Invalid bark texture: %s", type.getBarkTexture());

        this.trunk = manager.registerGuiSprite(trunkLocation);
        this.bark = manager.registerGuiSprite(barkLocation);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public TextureAtlasSprite getSprite(boolean isTop) {
        if (isTop) {
            Preconditions.checkState(this.trunk != null, "Sprites have not been registered");
            return this.trunk;
        }

        Preconditions.checkState(this.bark != null, "Sprites have not been registered");
        return this.bark;
    }

    @Override
    public ItemStack getWoodStack() {
        return TreeManager.woodAccess.getStack(
                this.type,
                WoodBlockKind.LOG,
                false
        );
    }
}
