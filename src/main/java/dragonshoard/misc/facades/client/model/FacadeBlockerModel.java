package dragonshoard.misc.facades.client.model;

import java.util.ArrayList;
import java.util.List;

import dragonshoard.core.client.model.MutableQuad;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraftforge.client.event.ModelEvent;

public final class FacadeBlockerModel {

    private static final ResourceLocation MODEL_LOCATION =
        new ResourceLocation("dragons_hoard", "plugs/blocker");

    private static final ModelResourceLocation MODEL_KEY =
        new ModelResourceLocation(MODEL_LOCATION, "standalone");

    private static BakedModel model;

    private FacadeBlockerModel() {
    }

    public static void registerAdditionalModel(
        ModelEvent.RegisterAdditional event
    ) {
        event.register(MODEL_LOCATION);
    }

    public static void onModelsBaked(
        ModelEvent.BakingCompleted event
    ) {
        model = event.getModels().get(MODEL_KEY);
    }

    private static List<BakedQuad> getBaseQuads() {
        if (model == null) {
            return List.of();
        }

        return model.getQuads(
            null,
            null,
            RandomSource.create()
        );
    }

    public static List<BakedQuad> getQuads() {
        return getBaseQuads();
    }

    public static List<BakedQuad> getQuads(Direction side) {
        List<BakedQuad> rotated = new ArrayList<>();

        for (BakedQuad bakedQuad : getBaseQuads()) {
            MutableQuad quad =
                new MutableQuad().fromBakedBlock(bakedQuad);

            quad.rotate(
                Direction.EAST,
                side,
                0.5F,
                0.5F,
                0.5F
            );

            Direction face = Direction.getNearest(
                quad.getCalculatedNormal().x,
                quad.getCalculatedNormal().y,
                quad.getCalculatedNormal().z
            );

            quad.setFace(face);
            quad.setCalculatedNormal();

            rotated.add(quad.toBakedBlock());
        }

        return rotated;
    }
}