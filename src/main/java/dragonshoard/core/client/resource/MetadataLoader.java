package dragonshoard.core.client.resource;

import java.io.IOException;
import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;

public final class MetadataLoader {

    private MetadataLoader() {
    }

    @Nullable
    public static DataMetadataSection getData(
            ResourceLocation location,
            boolean samePack
    ) {
        List<Resource> resources = Minecraft.getInstance()
                .getResourceManager()
                .getResourceStack(location);

        DataMetadataSection section = null;

        for (Resource resource : resources) {
            try {
            	section = resource.metadata()
            	        .getSection(DataMetadataSection.DESERIALISER)
            	        .orElse(null);

                if (section != null || samePack) {
                    break;
                }
            } catch (IOException exception) {
                exception.printStackTrace();
            }
        }

        return section;
    }
}