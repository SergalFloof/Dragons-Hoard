package dragonshoard.registry;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import dragonshoard.DragonsHoard;
import dragonshoard.api.pipes.core.PipeDefinition;
import dragonshoard.misc.pipes.core.BCTransportPipes;
import dragonshoard.misc.pipes.item.ItemPipeHolder;
import dragonshoard.music.HoardMusicDiscItem;
import dragonshoard.music.DiscCatalog.DiscEntry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ItemReg {

	public static final DeferredRegister<Item> ITEMS =
			DeferredRegister.create(
					ForgeRegistries.ITEMS,
					DragonsHoard.MOD_ID
					);

	public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
			DeferredRegister.create(
					ForgeRegistries.SOUND_EVENTS,
					DragonsHoard.MOD_ID
					);

	private static final Map<String, RegistryObject<Item>> DISCS =
			new LinkedHashMap<>();

	private ItemReg() {
	}

	// =========================================================
			// Custom Music Discs
			// =========================================================

	public static void registerDiscs(List<DiscEntry> entries) {
		for (DiscEntry entry : entries) {
			String slug = entry.registrySlug();
			ResourceLocation soundId = new ResourceLocation(DragonsHoard.MOD_ID, slug);

			RegistryObject<SoundEvent> sound = SOUND_EVENTS.register(
					slug,
					() -> SoundEvent.createVariableRangeEvent(soundId)
					);

			RegistryObject<Item> disc = ITEMS.register(
					slug,
					() -> new HoardMusicDiscItem(
							entry.displayName(),
							entry.comparatorOutput(),
							sound,
							entry.durationTicks()
							)
					);

			DISCS.put(slug, disc);
		}
	}

	public static RegistryObject<Item> getDisc(String slug) {
		return DISCS.get(slug);
	}

	public static List<RegistryObject<Item>> getDiscs() {
		return List.copyOf(DISCS.values());
	}



	// =========================================================
	// Block Item Registration Helper
	// =========================================================

	private static RegistryObject<Item> registerBlockItem(
			String name,
			Supplier<? extends Block> block) {

		return ITEMS.register(
				name,
				() -> new BlockItem(
						block.get(),
						new Item.Properties()
						)
				);
	}

	// =========================================================
	// Piston Utility Items
	// =========================================================

	public static final RegistryObject<Item> PISTON_EXTENSION =
			registerBlockItem(
					"piston_extension",
					BlockReg.PISTON_EXTENSION
					);

	public static final RegistryObject<Item> PISTON_ROD =
			registerBlockItem(
					"piston_rod",
					BlockReg.PISTON_ROD
					);

	// =========================================================
	// Dimensional Anchor
	// =========================================================

	public static final RegistryObject<Item> CHUNK_LOADER =
			registerBlockItem(
					"chunk_loader",
					BlockReg.CHUNK_LOADER
					);

	// =========================================================
	// Ordinary Pistons
	// =========================================================

	public static final RegistryObject<Item> DOUBLE_PISTON_BASE =
			registerBlockItem("double_piston_base",
					BlockReg.DOUBLE_PISTON_BASE);

	public static final RegistryObject<Item> DOUBLE_STICKY_PISTON_BASE =
			registerBlockItem("double_sticky_piston_base",
					BlockReg.DOUBLE_STICKY_PISTON_BASE);

	public static final RegistryObject<Item> TRIPLE_PISTON_BASE =
			registerBlockItem("triple_piston_base",
					BlockReg.TRIPLE_PISTON_BASE);

	public static final RegistryObject<Item> TRIPLE_STICKY_PISTON_BASE =
			registerBlockItem("triple_sticky_piston_base",
					BlockReg.TRIPLE_STICKY_PISTON_BASE);

	public static final RegistryObject<Item> QUADRUPLE_PISTON_BASE =
			registerBlockItem("quadruple_piston_base",
					BlockReg.QUADRUPLE_PISTON_BASE);

	public static final RegistryObject<Item> QUADRUPLE_STICKY_PISTON_BASE =
			registerBlockItem("quadruple_sticky_piston_base",
					BlockReg.QUADRUPLE_STICKY_PISTON_BASE);

	public static final RegistryObject<Item> QUINTUPLE_PISTON_BASE =
			registerBlockItem("quintuple_piston_base",
					BlockReg.QUINTUPLE_PISTON_BASE);

	public static final RegistryObject<Item> QUINTUPLE_STICKY_PISTON_BASE =
			registerBlockItem("quintuple_sticky_piston_base",
					BlockReg.QUINTUPLE_STICKY_PISTON_BASE);

	public static final RegistryObject<Item> SEXTUPLE_PISTON_BASE =
			registerBlockItem("sextuple_piston_base",
					BlockReg.SEXTUPLE_PISTON_BASE);

	public static final RegistryObject<Item> SEXTUPLE_STICKY_PISTON_BASE =
			registerBlockItem("sextuple_sticky_piston_base",
					BlockReg.SEXTUPLE_STICKY_PISTON_BASE);

	public static final RegistryObject<Item> SEPTUPLE_PISTON_BASE =
			registerBlockItem("septuple_piston_base",
					BlockReg.SEPTUPLE_PISTON_BASE);

	public static final RegistryObject<Item> SEPTUPLE_STICKY_PISTON_BASE =
			registerBlockItem("septuple_sticky_piston_base",
					BlockReg.SEPTUPLE_STICKY_PISTON_BASE);

	public static final RegistryObject<Item> OCTUPLE_PISTON_BASE =
			registerBlockItem("octuple_piston_base",
					BlockReg.OCTUPLE_PISTON_BASE);

	public static final RegistryObject<Item> OCTUPLE_STICKY_PISTON_BASE =
			registerBlockItem("octuple_sticky_piston_base",
					BlockReg.OCTUPLE_STICKY_PISTON_BASE);

	// =========================================================
	// Gravitational Pistons
	// =========================================================

	public static final RegistryObject<Item> GRAVITATIONAL_PISTON_BASE =
			registerBlockItem("gravitational_piston_base",
					BlockReg.GRAVITATIONAL_PISTON_BASE);

	public static final RegistryObject<Item> GRAVITATIONAL_STICKY_PISTON_BASE =
			registerBlockItem("gravitational_sticky_piston_base",
					BlockReg.GRAVITATIONAL_STICKY_PISTON_BASE);

	// =========================================================
	// Super Pistons
	// =========================================================

	public static final RegistryObject<Item> SUPER_PISTON_BASE =
			registerBlockItem("super_piston_base",
					BlockReg.SUPER_PISTON_BASE);

	public static final RegistryObject<Item> SUPER_STICKY_PISTON_BASE =
			registerBlockItem("super_sticky_piston_base",
					BlockReg.SUPER_STICKY_PISTON_BASE);

	public static final RegistryObject<Item> DOUBLE_SUPER_PISTON_BASE =
			registerBlockItem("double_super_piston_base",
					BlockReg.DOUBLE_SUPER_PISTON_BASE);

	public static final RegistryObject<Item> DOUBLE_SUPER_STICKY_PISTON_BASE =
			registerBlockItem("double_super_sticky_piston_base",
					BlockReg.DOUBLE_SUPER_STICKY_PISTON_BASE);

	public static final RegistryObject<Item> TRIPLE_SUPER_PISTON_BASE =
			registerBlockItem("triple_super_piston_base",
					BlockReg.TRIPLE_SUPER_PISTON_BASE);

	public static final RegistryObject<Item> TRIPLE_SUPER_STICKY_PISTON_BASE =
			registerBlockItem("triple_super_sticky_piston_base",
					BlockReg.TRIPLE_SUPER_STICKY_PISTON_BASE);

	public static final RegistryObject<Item> QUADRUPLE_SUPER_PISTON_BASE =
			registerBlockItem("quadruple_super_piston_base",
					BlockReg.QUADRUPLE_SUPER_PISTON_BASE);

	public static final RegistryObject<Item> QUADRUPLE_SUPER_STICKY_PISTON_BASE =
			registerBlockItem("quadruple_super_sticky_piston_base",
					BlockReg.QUADRUPLE_SUPER_STICKY_PISTON_BASE);

	public static final RegistryObject<Item> QUINTUPLE_SUPER_PISTON_BASE =
			registerBlockItem("quintuple_super_piston_base",
					BlockReg.QUINTUPLE_SUPER_PISTON_BASE);

	public static final RegistryObject<Item> QUINTUPLE_SUPER_STICKY_PISTON_BASE =
			registerBlockItem("quintuple_super_sticky_piston_base",
					BlockReg.QUINTUPLE_SUPER_STICKY_PISTON_BASE);

	public static final RegistryObject<Item> SEXTUPLE_SUPER_PISTON_BASE =
			registerBlockItem("sextuple_super_piston_base",
					BlockReg.SEXTUPLE_SUPER_PISTON_BASE);

	public static final RegistryObject<Item> SEXTUPLE_SUPER_STICKY_PISTON_BASE =
			registerBlockItem("sextuple_super_sticky_piston_base",
					BlockReg.SEXTUPLE_SUPER_STICKY_PISTON_BASE);

	public static final RegistryObject<Item> SEPTUPLE_SUPER_PISTON_BASE =
			registerBlockItem("septuple_super_piston_base",
					BlockReg.SEPTUPLE_SUPER_PISTON_BASE);

	public static final RegistryObject<Item> SEPTUPLE_SUPER_STICKY_PISTON_BASE =
			registerBlockItem("septuple_super_sticky_piston_base",
					BlockReg.SEPTUPLE_SUPER_STICKY_PISTON_BASE);

	public static final RegistryObject<Item> OCTUPLE_SUPER_PISTON_BASE =
			registerBlockItem("octuple_super_piston_base",
					BlockReg.OCTUPLE_SUPER_PISTON_BASE);

	public static final RegistryObject<Item> OCTUPLE_SUPER_STICKY_PISTON_BASE =
			registerBlockItem("octuple_super_sticky_piston_base",
					BlockReg.OCTUPLE_SUPER_STICKY_PISTON_BASE);

	// Core marker items

	public static final RegistryObject<Item> MARKER_VOLUME =
			registerBlockItem(
					"marker_volume",
					BlockReg.MARKER_VOLUME
					);

	public static final RegistryObject<Item> MARKER_PATH =
			registerBlockItem(
					"marker_path",
					BlockReg.MARKER_PATH
					);
	
	public static final RegistryObject<Item> QUARRY_FRAME =
	        registerBlockItem("quarry_frame", BlockReg.QUARRY_FRAME);

	public static final RegistryObject<Item> QUARRY =
	        registerBlockItem("quarry", BlockReg.QUARRY);
	
	public static final RegistryObject<Item> PUMP =
	        registerBlockItem("pump", BlockReg.PUMP);

	public static final RegistryObject<Item> TANK =
	        registerBlockItem("tank", BlockReg.TANK);

	private static RegistryObject<Item> registerPipeItem(
			String name,
			Supplier<PipeDefinition> definition
			) {
		return ITEMS.register(name, () ->
		ItemPipeHolder.create(
				BlockReg.PIPE_HOLDER.get(),
				definition.get()
				).registerWithPipeApi()
				);
	}

	// =========================================================
			// Transport Pipes
	// =========================================================

	public static final RegistryObject<Item> PIPE_WOOD_ITEM =
			registerPipeItem("pipe_wood_item", () -> BCTransportPipes.woodItem);
	public static final RegistryObject<Item> PIPE_WOOD_FLUID =
			registerPipeItem("pipe_wood_fluid", () -> BCTransportPipes.woodFluid);
	public static final RegistryObject<Item> PIPE_WOOD_RF =
			registerPipeItem("pipe_wood_rf", () -> BCTransportPipes.woodRf);

	public static final RegistryObject<Item> PIPE_STONE_ITEM =
			registerPipeItem("pipe_stone_item", () -> BCTransportPipes.stoneItem);
	public static final RegistryObject<Item> PIPE_STONE_FLUID =
			registerPipeItem("pipe_stone_fluid", () -> BCTransportPipes.stoneFluid);
	public static final RegistryObject<Item> PIPE_STONE_RF =
			registerPipeItem("pipe_stone_rf", () -> BCTransportPipes.stoneRf);

	public static final RegistryObject<Item> PIPE_COBBLESTONE_ITEM =
			registerPipeItem("pipe_cobblestone_item", () -> BCTransportPipes.cobbleItem);
	public static final RegistryObject<Item> PIPE_COBBLESTONE_FLUID =
			registerPipeItem("pipe_cobblestone_fluid", () -> BCTransportPipes.cobbleFluid);
	public static final RegistryObject<Item> PIPE_COBBLESTONE_RF =
			registerPipeItem("pipe_cobblestone_rf", () -> BCTransportPipes.cobbleRf);

	public static final RegistryObject<Item> PIPE_QUARTZ_ITEM =
			registerPipeItem("pipe_quartz_item", () -> BCTransportPipes.quartzItem);
	public static final RegistryObject<Item> PIPE_QUARTZ_FLUID =
			registerPipeItem("pipe_quartz_fluid", () -> BCTransportPipes.quartzFluid);
	public static final RegistryObject<Item> PIPE_QUARTZ_RF =
			registerPipeItem("pipe_quartz_rf", () -> BCTransportPipes.quartzRf);

	public static final RegistryObject<Item> PIPE_GOLD_ITEM =
			registerPipeItem("pipe_gold_item", () -> BCTransportPipes.goldItem);
	public static final RegistryObject<Item> PIPE_GOLD_FLUID =
			registerPipeItem("pipe_gold_fluid", () -> BCTransportPipes.goldFluid);
	public static final RegistryObject<Item> PIPE_GOLD_RF =
			registerPipeItem("pipe_gold_rf", () -> BCTransportPipes.goldRf);

	public static final RegistryObject<Item> PIPE_SANDSTONE_ITEM =
			registerPipeItem("pipe_sandstone_item", () -> BCTransportPipes.sandstoneItem);
	public static final RegistryObject<Item> PIPE_SANDSTONE_FLUID =
			registerPipeItem("pipe_sandstone_fluid", () -> BCTransportPipes.sandstoneFluid);
	public static final RegistryObject<Item> PIPE_SANDSTONE_RF =
			registerPipeItem("pipe_sandstone_rf", () -> BCTransportPipes.sandstoneRf);

	public static final RegistryObject<Item> PIPE_IRON_ITEM =
			registerPipeItem("pipe_iron_item", () -> BCTransportPipes.ironItem);
	public static final RegistryObject<Item> PIPE_IRON_FLUID =
			registerPipeItem("pipe_iron_fluid", () -> BCTransportPipes.ironFluid);
	public static final RegistryObject<Item> PIPE_IRON_RF =
			registerPipeItem("pipe_iron_rf", () -> BCTransportPipes.ironRf);

	public static final RegistryObject<Item> PIPE_DIAMOND_ITEM =
			registerPipeItem("pipe_diamond_item", () -> BCTransportPipes.diamondItem);
	public static final RegistryObject<Item> PIPE_DIAMOND_FLUID =
			registerPipeItem("pipe_diamond_fluid", () -> BCTransportPipes.diamondFluid);
	public static final RegistryObject<Item> PIPE_DIAMOND_RF =
			registerPipeItem("pipe_diamond_rf", () -> BCTransportPipes.diamondRf);

	public static final RegistryObject<Item> PIPE_DIAMOND_WOOD_ITEM =
			registerPipeItem("pipe_diamond_wood_item", () -> BCTransportPipes.diaWoodItem);
	public static final RegistryObject<Item> PIPE_DIAMOND_WOOD_FLUID =
			registerPipeItem("pipe_diamond_wood_fluid", () -> BCTransportPipes.diaWoodFluid);
	public static final RegistryObject<Item> PIPE_DIAMOND_WOOD_RF =
			registerPipeItem("pipe_diamond_wood_rf", () -> BCTransportPipes.diaWoodRf);

	public static final RegistryObject<Item> PIPE_CLAY_ITEM =
			registerPipeItem("pipe_clay_item", () -> BCTransportPipes.clayItem);
	public static final RegistryObject<Item> PIPE_CLAY_FLUID =
			registerPipeItem("pipe_clay_fluid", () -> BCTransportPipes.clayFluid);

	public static final RegistryObject<Item> PIPE_VOID_ITEM =
			registerPipeItem("pipe_void_item", () -> BCTransportPipes.voidItem);
	public static final RegistryObject<Item> PIPE_VOID_FLUID =
			registerPipeItem("pipe_void_fluid", () -> BCTransportPipes.voidFluid);

	public static final RegistryObject<Item> PIPE_OBSIDIAN_ITEM =
			registerPipeItem("pipe_obsidian_item", () -> BCTransportPipes.obsidianItem);

	public static final RegistryObject<Item> PIPE_LAPIS_ITEM =
			registerPipeItem("pipe_lapis_item", () -> BCTransportPipes.lapisItem);
	public static final RegistryObject<Item> PIPE_DAIZULI_ITEM =
			registerPipeItem("pipe_daizuli_item", () -> BCTransportPipes.daizuliItem);
	public static final RegistryObject<Item> PIPE_EMZULI_ITEM =
			registerPipeItem("pipe_emzuli_item", () -> BCTransportPipes.emzuliItem);
	public static final RegistryObject<Item> PIPE_STRIPES_ITEM =
			registerPipeItem("pipe_stripes_item", () -> BCTransportPipes.stripesItem);
	public static final RegistryObject<Item> PIPE_STRUCTURE =
			registerPipeItem("pipe_structure", () -> BCTransportPipes.structure);
	
	public static final RegistryObject<Item> PIPE_PLUG_BLOCKER =
	        ITEMS.register(
	                "pipe_plug_blocker",
	                () -> new Item(new Item.Properties())
	        );

	// =========================================================
	// Registration
	// =========================================================

	public static void register(IEventBus modEventBus) {
		SOUND_EVENTS.register(modEventBus);
		ITEMS.register(modEventBus);


	}
}