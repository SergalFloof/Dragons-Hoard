
package dragonshoard.core.client.model;

import com.google.gson.JsonSyntaxException;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;

import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.resources.ResourceLocation;

public class ResourceLoaderContext {

    private final Set<ResourceLocation> loaded = new HashSet<>();
    private final Deque<ResourceLocation> loadingStack = new ArrayDeque<>();

    public InputStreamReader startLoading(ResourceLocation location)
            throws IOException {
        if (!this.loaded.add(location)) {
            throw new JsonSyntaxException(
                    "Already loaded " + location + " from "
                            + this.loadingStack.peek());
        }

        this.loadingStack.push(location);

        Resource resource = Minecraft.getInstance()
                .getResourceManager()
                .getResource(location)
                .orElseThrow(() -> new IOException(
                        "Unable to find resource: " + location));

        return new InputStreamReader(
                resource.open(), StandardCharsets.UTF_8);
    }

    public void finishLoading() {
        this.loadingStack.pop();
    }
}
