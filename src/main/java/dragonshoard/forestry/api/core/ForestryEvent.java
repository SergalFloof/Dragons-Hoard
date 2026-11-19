package dragonshoard.forestry.api.core;

import com.mojang.authlib.GameProfile;

import net.minecraft.world.entity.player.Player;

import net.minecraftforge.eventbus.api.Event;

import dragonshoard.forestry.api.genetics.IAlleleSpecies;
import dragonshoard.forestry.api.genetics.IBreedingTracker;
import dragonshoard.forestry.api.genetics.IMutation;
import dragonshoard.forestry.api.genetics.ISpeciesRoot;

public abstract class ForestryEvent extends Event {

	private abstract static class BreedingEvent extends ForestryEvent {
		public final ISpeciesRoot root;
		public final IBreedingTracker tracker;
		public final GameProfile username;

		private BreedingEvent(ISpeciesRoot root, GameProfile username, IBreedingTracker tracker) {
			this.root = root;
			this.username = username;
			this.tracker = tracker;
		}
	}

	public static class SpeciesDiscovered extends BreedingEvent {
		public final IAlleleSpecies species;

		public SpeciesDiscovered(ISpeciesRoot root, GameProfile username, IAlleleSpecies species,
				IBreedingTracker tracker) {
			super(root, username, tracker);
			this.species = species;
		}
	}

	public static class MutationDiscovered extends BreedingEvent {
		public final IMutation allele;

		public MutationDiscovered(ISpeciesRoot root, GameProfile username, IMutation allele,
				IBreedingTracker tracker) {
			super(root, username, tracker);
			this.allele = allele;
		}
	}

	public static class SyncedBreedingTracker extends ForestryEvent {
		public final IBreedingTracker tracker;
		public final Player player;

		public SyncedBreedingTracker(IBreedingTracker tracker, Player player) {
			this.tracker = tracker;
			this.player = player;
		}
	}

	/**
	 * Posted before Forestry registers all items and blocks.
	 *
	 * @deprecated Removed in Minecraft 1.13.
	 */
	@Deprecated
	public static class PreInit extends ForestryEvent {
		/**
		 * The main mod instance for dragonshoard.forestry.
		 */
		public Object instance;

		/**
		 * The legacy pre-initialization event, no longer available in modern Forge.
		 */
		@Deprecated
		public final Object event;

		public PreInit(Object instance, Object event) {
			this.instance = instance;
			this.event = event;
		}
	}
}