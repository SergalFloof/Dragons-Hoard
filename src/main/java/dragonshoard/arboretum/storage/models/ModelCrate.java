
package dragonshoard.arboretum.storage.models;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import javax.annotation.Nullable;

import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.storage.items.ItemCrated;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;

import net.minecraftforge.client.model.geometry.IGeometryBakingContext;
import net.minecraftforge.client.model.geometry.IUnbakedGeometry;

public class ModelCrate implements IUnbakedGeometry<ModelCrate> {

    private static final ResourceLocation CRATE_MODEL =
            new ResourceLocation(Constants.ASSETS, "item/crate-filled");

    public ModelCrate() {
    }

    @Override
    public BakedModel bake(
            IGeometryBakingContext context,
            net.minecraft.client.resources.model.ModelBaker baker,
            Function<net.minecraft.client.resources.model.Material, TextureAtlasSprite> spriteGetter,
            ModelState modelState,
            net.minecraft.client.renderer.block.model.ItemOverrides overrides,
            ResourceLocation modelLocation
    ) {
        BakedModel crateModel = baker.bake(
                CRATE_MODEL,
                modelState,
                spriteGetter
        );

        List<BakedQuad> quads = new ArrayList<>();

        for (BakedQuad quad : crateModel.getQuads(
                null,
                null,
                RandomSource.create(0L)
        )) {
            // Tint index 100 prevents the crate shell from being recolored.
            quads.add(new BakedQuad(
                    quad.getVertices(),
                    100,
                    quad.getDirection(),
                    quad.getSprite(),
                    quad.isShade()
            ));
        }

        ItemCrated crated = getCratedItem(modelLocation);

        if (crated == null) {
            return new ModelCrateBaked(quads);
        }

        BakedModel customContentModel = getCustomContentModel(
                baker,
                spriteGetter,
                modelState,
                crated
        );

        if (customContentModel != null) {
            quads.addAll(customContentModel.getQuads(
                    null,
                    null,
                    RandomSource.create(0L)
            ));

            return new ModelCrateBaked(quads);
        }

        return new ModelCrateBaked(
                quads,
                crated.getContained()
        );
    }

    @Nullable
    private static ItemCrated getCratedItem(ResourceLocation modelLocation) {
        String path = modelLocation.getPath();

        if (path.startsWith("item/")) {
            path = path.substring("item/".length());
        }

        ResourceLocation itemLocation = new ResourceLocation(
                modelLocation.getNamespace(),
                path
        );

        if (BuiltInRegistries.ITEM.get(itemLocation) instanceof ItemCrated crated) {
            return crated;
        }

        return null;
    }

    @Nullable
    private static BakedModel getCustomContentModel(
            net.minecraft.client.resources.model.ModelBaker baker,
            Function<net.minecraft.client.resources.model.Material, TextureAtlasSprite> spriteGetter,
            ModelState modelState,
            ItemCrated crated
    ) {
        ResourceLocation registryName = BuiltInRegistries.ITEM.getKey(crated);

        if (registryName == null) {
            return null;
        }

        String containedName = registryName.getPath()
                .replace("crated.", "");

        ResourceLocation location = new ResourceLocation(
                Constants.ASSETS,
                "item/crates/" + containedName
        );

        return baker.bake(location, modelState, spriteGetter);
    }
}
