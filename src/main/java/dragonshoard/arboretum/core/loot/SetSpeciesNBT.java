
package dragonshoard.arboretum.core.loot;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;

import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.api.genetics.IIndividual;
import dragonshoard.arboretum.api.genetics.ISpeciesRoot;
import dragonshoard.arboretum.api.genetics.ISpeciesType;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.registration.LootFunctionRegistration;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public class SetSpeciesNBT extends LootItemConditionalFunction {

    private final String speciesUid;


    public SetSpeciesNBT(
            LootItemCondition[] conditions,
            String speciesUid
    ) {
        super(conditions);
        this.speciesUid = speciesUid;
    }


    @Override
    protected ItemStack run(ItemStack stack, LootContext context) {
        ISpeciesRoot speciesRoot =
                AlleleManager.alleleRegistry.getSpeciesRoot(stack);

        if (speciesRoot != null) {
            ISpeciesType speciesType = speciesRoot.getType(stack);

            if (speciesType != null) {
                IAllele[] template = speciesRoot.getTemplate(speciesUid);

                if (template != null) {
                    IIndividual individual =
                            speciesRoot.templateAsIndividual(template);

                    return speciesRoot.getMemberStack(individual, speciesType);
                }
            }
        }

        return stack;
    }

    @Override
    public LootItemFunctionType getType() {
        return LootFunctionRegistration.SET_SPECIES_NBT.get();
    }

    public static class Serializer
            extends LootItemConditionalFunction.Serializer<SetSpeciesNBT> {

        @Override
        public void serialize(
                JsonObject json,
                SetSpeciesNBT function,
                JsonSerializationContext context
        ) {
            super.serialize(json, function, context);
            json.addProperty("speciesUid", function.speciesUid);
        }

        @Override
        public SetSpeciesNBT deserialize(
                JsonObject json,
                JsonDeserializationContext context,
                LootItemCondition[] conditions
        ) {
            return new SetSpeciesNBT(
                    conditions,
                    json.get("speciesUid").getAsString()
            );
        }
    }
}
