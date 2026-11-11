package dragonshoard.forestry.book.proxy;

import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ReloadableResourceManager;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import dragonshoard.forestry.api.book.BookManager;
import dragonshoard.forestry.book.BookLoader;

@SuppressWarnings("unused")
@OnlyIn(Dist.CLIENT)
public class ProxyBookClient extends ProxyBook {

    @Override
    public void setupAPI() {
        BookManager.loader = BookLoader.INSTANCE;
    }

    @Override
    public void preInit() {
        ResourceManager resourceManager = Minecraft.getInstance().getResourceManager();

        if (resourceManager instanceof ReloadableResourceManager reloadableResourceManager) {
            reloadableResourceManager.registerReloadListener(BookLoader.INSTANCE);
        }
    }
}