
package dragonshoard.arboretum.arboriculture.models;

import com.google.common.collect.ImmutableMap;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public abstract class WoodTexture {

    private WoodTexture() {
    }

    abstract ImmutableMap<String, String> getLocations(String kindName);

    static class SimpleTexture extends WoodTexture {

        private final ImmutableMap<String, String> locations;

        public SimpleTexture(ImmutableMap<String, String> locations) {
            this.locations = locations;
        }

        @Override
        ImmutableMap<String, String> getLocations(String kindName) {
            return locations;
        }
    }

    static class TextureMap extends WoodTexture {

        private final ImmutableMap<String, SimpleTexture> textures;

        public TextureMap(ImmutableMap<String, SimpleTexture> textures) {
            this.textures = textures;
        }

        @Override
        ImmutableMap<String, String> getLocations(String kindName) {
            SimpleTexture texture = textures.get(kindName);

            if (texture == null) {
                return ImmutableMap.of();
            }

            return texture.getLocations(kindName);
        }
    }
}
