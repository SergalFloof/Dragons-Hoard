
package dragonshoard.core.client.resource;

import com.google.gson.JsonObject;

import net.minecraft.server.packs.metadata.MetadataSectionSerializer;
import net.minecraft.util.GsonHelper;

public class DataMetadataSection {

    public static final String SECTION_NAME = "buildcraft_data";

    public final JsonObject data;

    public DataMetadataSection(JsonObject data) {
        this.data = data;
    }

    public static final MetadataSectionSerializer<DataMetadataSection> DESERIALISER =
            new MetadataSectionSerializer<>() {

                @Override
                public DataMetadataSection fromJson(JsonObject json) {
                    return new DataMetadataSection(
                            GsonHelper.getAsJsonObject(json, SECTION_NAME)
                    );
                }

                @Override
                public String getMetadataSectionName() {
                    return SECTION_NAME;
                }
            };
}
