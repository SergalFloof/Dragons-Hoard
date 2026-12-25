
package dragonshoard.misc.facades.client.model.plug;

import dragonshoard.core.client.model.ModelItemSimple;
import dragonshoard.core.client.model.MutableQuad;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;

import dragonshoard.misc.facades.client.model.FacadeBlockerModel;
import dragonshoard.misc.facades.client.model.key.KeyPlugFacade;
import dragonshoard.misc.facades.item.ItemPluggableFacade;
import dragonshoard.misc.facades.plug.FacadeInstance;
import dragonshoard.misc.facades.plug.FacadePhasedState;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.LivingEntity;

public enum ModelFacadeItem implements BakedModel {
    INSTANCE;

    private static final LoadingCache<KeyPlugFacade, BakedModel> CACHE =
            CacheBuilder.newBuilder()
                    .expireAfterAccess(1, TimeUnit.MINUTES)
                    .build(CacheLoader.from(key ->
                            new ModelItemSimple(
                                    bakeForKey(key),
                                    ModelItemSimple.TRANSFORM_PLUG_AS_BLOCK,
                                    false
                            )
                    ));

    private static final ItemOverrides OVERRIDES = new FacadeOverride();

    public static void onModelBake() {
        CACHE.invalidateAll();
    }

    private static List<BakedQuad> bakeForKey(KeyPlugFacade key) {
        List<BakedQuad> quads = new ArrayList<>();

        for (MutableQuad quad : PlugBakerFacade.INSTANCE.bakeForKey(key)) {
            quads.add(quad.toBakedItem());
        }

        if (key.state.canOcclude() && !key.isHollow) {
            for (BakedQuad quad : FacadeBlockerModel.getQuads()) {
                quads.add(
                    new MutableQuad()
                        .fromBakedBlock(quad)
                        .toBakedItem()
                );
            }
        }

        return quads;
    }

    @Override
    public List<BakedQuad> getQuads(
            BlockState state,
            Direction side,
            RandomSource random
    ) {
        return List.of();
    }

    @Override
    public boolean useAmbientOcclusion() {
        return false;
    }

    @Override
    public boolean isGui3d() {
        return false;
    }

    @Override
    public boolean usesBlockLight() {
        return true;
    }

    @Override
    public boolean isCustomRenderer() {
        return false;
    }

    @Override
    public TextureAtlasSprite getParticleIcon() {
        return null;
    }

    @Override
    public ItemTransforms getTransforms() {
        return ModelItemSimple.TRANSFORM_PLUG_AS_BLOCK;
    }

    @Override
    public ItemOverrides getOverrides() {
        return OVERRIDES;
    }

    private static class FacadeOverride extends ItemOverrides {

    	@Override
    	public BakedModel resolve(
    	        BakedModel originalModel,
    	        ItemStack stack,
    	        ClientLevel level,
    	        LivingEntity entity,
    	        int seed
    	) {
            if (!(stack.getItem() instanceof ItemPluggableFacade)) {
                return originalModel;
            }

            FacadeInstance instance = ItemPluggableFacade.getStates(stack);
            if (instance == null) {
                return originalModel;
            }

            FacadePhasedState state = instance.getCurrentStateForStack();
            if (state == null || state.stateInfo == null) {
                return originalModel;
            }

            KeyPlugFacade key = new KeyPlugFacade(
                    net.minecraft.client.renderer.RenderType.translucent(),
                    Direction.WEST,
                    state.stateInfo.state,
                    instance.isHollow
            );

            return CACHE.getUnchecked(key);
        }
    }
}
