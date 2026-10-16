package dragonshoard.cmd;

import java.io.IOException;
import java.util.List;

import dragonshoard.datagen.DiscManager;
import dragonshoard.datagen.DiscManager.DiscDefinition;
import dragonshoard.registry.CMD;
import dragonshoard.registry.ModItems;



public class CMDCommonProxy {


public void preInit() {
    try {
        List<DiscDefinition> definitions = DiscManager.loadDefinitions();

        CMD.discDefinitions = List.copyOf(definitions);

        ModItems.registerDiscs(definitions);
    } catch (IOException exception) {
        throw new RuntimeException(
                "Failed to load custom music disc definitions.",
                exception
        );
    }
}

public void init() {
    // Client-specific model setup is handled by CMDClientProxy.
    // Item and sound registration uses the Forge mod event bus.
}


}
