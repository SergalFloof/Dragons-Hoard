
package dragonshoard.arboretum.book.data.content;

import javax.annotation.Nullable;

import java.io.BufferedReader;
import java.io.IOException;

import net.minecraft.server.packs.resources.Resource;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import dragonshoard.arboretum.api.book.BookContent;
import dragonshoard.arboretum.api.gui.IElementGroup;
import dragonshoard.arboretum.api.gui.IGuiElement;
import dragonshoard.arboretum.api.gui.IGuiElementFactory;
import dragonshoard.arboretum.book.BookLoader;
import dragonshoard.arboretum.book.data.structure.BlockData;
import dragonshoard.arboretum.book.data.structure.StructureData;
import dragonshoard.arboretum.book.gui.elements.MultiblockElement;
import dragonshoard.core.util.Log;
import dragonshoard.core.util.ResourceUtil;

/**
 * A book content that displays a multiblock structure.
 */
@OnlyIn(Dist.CLIENT)
public class StructureContent extends BookContent<Void> {

    @Nullable
    private String structureFile;

    @Nullable
    private transient StructureData structureData;

    @Override
    @Nullable
    public Class<Void> getDataClass() {
        return null;
    }

    @Override
    public void onDeserialization() {
        if (structureFile == null || structureFile.isEmpty()) {
            return;
        }

        Resource resource = BookLoader.getResource(structureFile);

        if (resource == null) {
            return;
        }

        try (BufferedReader reader = ResourceUtil.createReader(resource)) {
            structureData = BookLoader.GSON.fromJson(
                    reader,
                    StructureData.class
            );
        } catch (IOException e) {
            Log.error("Failed to load structure file {}.{}", structureFile, e);
        }
    }

    @Override
    public boolean addElements(
            IElementGroup page,
            IGuiElementFactory factory,
            @Nullable BookContent previous,
            @Nullable IGuiElement previousElement,
            int pageHeight
    ) {
        if (structureData == null) {
            return false;
        }

        int[] size = structureData.size;
        BlockData[] structure = structureData.structure;

        if (size == null || size.length != 3
                || structure == null || structure.length == 0) {
            return false;
        }

        int offset = 0;
        int structureSizeX = page.getWidth();
        int structureSizeY = 155 - 10;

        MultiblockElement elementStructure = new MultiblockElement(
                offset,
                0,
                structureSizeX,
                structureSizeY,
                size,
                structure
        );

        page.add(elementStructure);
        return true;
    }
}
