package dragonshoard.forestry.core.utils;

import javax.annotation.Nullable;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public final class ModelUtil {

    private ModelUtil() {
    }

    public static boolean resourceExists(ResourceLocation location) {
        return Minecraft.getInstance()
                .getResourceManager()
                .getResource(location)
                .isPresent();
    }

    /**
     * @return The baked model used to render the given item stack.
     */
    @Nullable
    public static BakedModel getModel(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }

        return Minecraft.getInstance()
                .getItemRenderer()
                .getModel(stack, null, null, 0);
    }
}