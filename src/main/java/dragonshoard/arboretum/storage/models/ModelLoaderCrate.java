
package dragonshoard.arboretum.storage.models;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;

import net.minecraftforge.client.model.geometry.IGeometryLoader;

public enum ModelLoaderCrate implements IGeometryLoader<ModelCrate> {
    INSTANCE;

    @Override
    public ModelCrate read(
            JsonObject jsonObject,
            JsonDeserializationContext context
    ) {
        return new ModelCrate();
    }
}
