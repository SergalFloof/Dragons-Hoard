package dragonshoard.binnie.core.modules;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.event.config.ModConfigEvent;

import java.io.File;
import java.util.Set;

import dragonshoard.forestry.core.modules.IConfigHandler;

public interface IModuleContainer {

    /**
     * @return Unique identifier for the module container, no spaces!
     */
    String getID();

    /**
     * @return The config folder of this container.
     */
    File getConfigFolder();

    void enableModule(String uid);

    boolean isModuleEnabled(String moduleID);

    Set<Module> getLoadedModules();

    Set<Module> getUnloadedModules();

    boolean isAvailable();

    ForgeConfigSpec getModulesConfig();

    void registerConfigHandler(IConfigHandler handler);

    void onConfigChanged(ModConfigEvent.Reloading event);
}