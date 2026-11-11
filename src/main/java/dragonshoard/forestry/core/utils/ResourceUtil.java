
package dragonshoard.forestry.core.utils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import javax.annotation.Nullable;

import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.resources.ResourceLocation;

public class ResourceUtil {

    private ResourceUtil() {
    }

    public static BufferedReader createReader(Resource resource) throws IOException {
        return new BufferedReader(
                new InputStreamReader(
                        resource.open(),
                        StandardCharsets.UTF_8
                )
        );
    }

    @Nullable
    public static Resource getResource(ResourceLocation location) {
        ResourceManager resourceManager =
                Minecraft.getInstance().getResourceManager();

        Optional<Resource> resource =
                resourceManager.getResource(location);

        return resource.orElse(null);
    }

    public static List<Resource> getResources(ResourceLocation location) {
        ResourceManager resourceManager =
                Minecraft.getInstance().getResourceManager();

        try {
            return resourceManager.getResourceStack(location);
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }
}
