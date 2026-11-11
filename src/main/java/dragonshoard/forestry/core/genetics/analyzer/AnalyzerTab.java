
package dragonshoard.forestry.core.genetics.analyzer;

import java.util.Locale;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import dragonshoard.forestry.api.genetics.IDatabaseTab;
import dragonshoard.forestry.api.genetics.IIndividual;
import dragonshoard.forestry.api.gui.IDatabaseElement;
import dragonshoard.forestry.core.ModuleCore;

public enum AnalyzerTab implements IDatabaseTab<IIndividual> {
    ANALYZE {
        @Override
        public void createElements(
                IDatabaseElement container,
                IIndividual individual,
                ItemStack itemStack) {
            // This tab currently has no additional database elements.
        }

        @Override
        public ItemStack getIconStack() {
            return new ItemStack(ModuleCore.getItems().portableAlyzer);
        }
    };

    @Override
    public String getTooltip(IIndividual individual) {
        String translationKey = "for.gui.database.tab."
                + name().toLowerCase(Locale.ENGLISH)
                + ".name";

        return Component.translatable(translationKey).getString();
    }
}
