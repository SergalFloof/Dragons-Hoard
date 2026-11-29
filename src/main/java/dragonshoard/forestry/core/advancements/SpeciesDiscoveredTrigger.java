package dragonshoard.forestry.core.advancements;

import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;

import net.minecraft.advancements.critereon.AbstractCriterionTriggerInstance;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.DeserializationContext;
import net.minecraft.advancements.critereon.SerializationContext;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;

import dragonshoard.forestry.api.genetics.AlleleManager;
import dragonshoard.forestry.api.genetics.IAllele;
import dragonshoard.forestry.core.config.Constants;

public class SpeciesDiscoveredTrigger extends SimpleCriterionTrigger<SpeciesDiscoveredTrigger.Instance> {

    private static final ResourceLocation ID =
            new ResourceLocation(Constants.ASSETS, "species_discovered");

    public static final SpeciesDiscoveredTrigger INSTANCE = new SpeciesDiscoveredTrigger();

    @Override
    public ResourceLocation getId() {
        return ID;
    }

    @Override
    protected Instance createInstance(
            JsonObject json,
            ContextAwarePredicate player,
            DeserializationContext context
    ) {
        String uid = GsonHelper.getAsString(json, "uid");
        IAllele allele = AlleleManager.alleleRegistry.getAllele(uid);

        if (allele == null) {
            throw new JsonSyntaxException("Unknown allele '" + uid + "'");
        }

        return new Instance(player, allele);
    }

    public void trigger(ServerPlayer player, IAllele allele) {
        trigger(player, instance -> instance.test(allele));
    }

    public static class Instance extends AbstractCriterionTriggerInstance {

        private final IAllele allele;

        public Instance(ContextAwarePredicate player, IAllele allele) {
            super(ID, player);
            this.allele = allele;
        }

        public boolean test(IAllele allele) {
            return this.allele == allele;
        }

        @Override
        public JsonObject serializeToJson(SerializationContext context) {
            JsonObject json = super.serializeToJson(context);
            json.addProperty("uid", allele.getUID());
            return json;
        }
    }
}