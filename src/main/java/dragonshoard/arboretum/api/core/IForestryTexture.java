package dragonshoard.arboretum.api.core;

import net.minecraft.resources.ResourceLocation;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public interface IForestryTexture {

    @OnlyIn(Dist.CLIENT)
    ResourceLocation getTexture();
}