
package dragonshoard.forestry.core;

import java.util.Collection;

import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.TextureStitchEvent.Post;
import net.minecraft.client.renderer.texture.TextureAtlas;

import dragonshoard.forestry.api.genetics.AlleleManager;
import dragonshoard.forestry.api.genetics.IAlleleRegistry;
import dragonshoard.forestry.api.genetics.IBreedingTracker;
import dragonshoard.forestry.api.genetics.ISpeciesRoot;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.errors.ErrorStateRegistry;
import dragonshoard.forestry.core.models.ModelBlockCached;
import dragonshoard.forestry.core.models.ModelBlockCustomCached;
import dragonshoard.forestry.core.render.TextureManagerForestry;
import dragonshoard.forestry.modules.ModuleManager;

public class EventHandlerCore {

    public EventHandlerCore() {
    }

    @SubscribeEvent
    public void handleItemPickup(EntityItemPickupEvent event) {
        if (event.isCanceled() || event.getResult() == Event.Result.ALLOW) {
            return;
        }

        Player player = event.getEntity();

        for (IPickupHandler handler : ModuleManager.pickupHandlers) {
            if (handler.onItemPickup(player, event.getItem())) {
                event.setResult(Event.Result.ALLOW);
                return;
            }
        }
    }

    @SubscribeEvent
    public void handlePlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        syncBreedingTrackers(event.getEntity());
    }

    @SubscribeEvent
    public void handlePlayerChangedDimension(
            PlayerEvent.PlayerChangedDimensionEvent event) {
        syncBreedingTrackers(event.getEntity());
    }

    private static void syncBreedingTrackers(Player player) {
        IAlleleRegistry alleleRegistry = AlleleManager.alleleRegistry;
        Collection<ISpeciesRoot> speciesRoots =
                alleleRegistry.getSpeciesRoot().values();

        for (ISpeciesRoot speciesRoot : speciesRoots) {
            IBreedingTracker breedingTracker = speciesRoot.getBreedingTracker(
                    player.level(),
                    player.getGameProfile());

            breedingTracker.synchToPlayer(player);
        }
    }

    @SubscribeEvent
    public void handleWorldLoad(LevelEvent.Load event) {
        if (!(event.getLevel() instanceof Level level)) {
            return;
        }

        for (ISaveEventHandler handler : ModuleManager.saveEventHandlers) {
            handler.onWorldLoad(level);
        }
    }

    @SubscribeEvent
    public void handleWorldSave(LevelEvent.Save event) {
        if (!(event.getLevel() instanceof Level level)) {
            return;
        }

        for (ISaveEventHandler handler : ModuleManager.saveEventHandlers) {
            handler.onWorldSave(level);
        }
    }

    @SubscribeEvent
    public void handleWorldUnload(LevelEvent.Unload event) {
        if (!(event.getLevel() instanceof Level level)) {
            return;
        }

        for (ISaveEventHandler handler : ModuleManager.saveEventHandlers) {
            handler.onWorldUnload(level);
        }
    }

    /**
     * Loot-table additions need to be migrated to Forge's
     * Global Loot Modifier system.
     *
     * The old LootTableLoadEvent implementation depended on the
     * 1.12 LootTableManager and should not be carried over directly.
     */

    /**
     * Apiarist villager AI registration needs to be migrated alongside
     * ApiaristAI and ModuleApiculture's villager profession registration.
     *
     * The old EntityAITasks system is not available in Minecraft 1.20.1.
     */

    @Mod.EventBusSubscriber(
            modid = dragonshoard.DragonsHoard.MOD_ID,
            bus = Mod.EventBusSubscriber.Bus.MOD,
            value = Dist.CLIENT)
    public static class ClientEvents {

        @SubscribeEvent
        @OnlyIn(Dist.CLIENT)
        public static void handleTextureStitchPre(
                net.minecraftforge.client.event.TextureStitchEvent.Pre event) {
            if (!event.getAtlas().location().equals(TextureAtlas.LOCATION_BLOCKS)) {
                return;
            }

            TextureManagerForestry.registerAtlasSprites(event);
        }

        @SubscribeEvent
        @OnlyIn(Dist.CLIENT)
        public static void handleTextureRemap(Post event) {
            if (!event.getAtlas().location().equals(TextureAtlas.LOCATION_BLOCKS)) {
                return;
            }

            ErrorStateRegistry.initSprites();
            TextureManagerForestry.initDefaultSprites();

            ModelBlockCached.clear();
            ModelBlockCustomCached.clear();
        }
    }
}
