package dragonshoard.registry;

import dragonshoard.DragonsHoard;
import dragonshoard.client.render.effects.CrystalGrowthLightningFX;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class Particles {

	public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES =
			DeferredRegister.create(
					ForgeRegistries.PARTICLE_TYPES,
					DragonsHoard.MOD_ID
					);

	public static final RegistryObject<SimpleParticleType>
	CRYSTAL_GROWTH_LIGHTNING =
	PARTICLE_TYPES.register(
			"crystal_growth_lightning",
			() -> new SimpleParticleType(false)
			);


	public static void register(IEventBus modEventBus) {
		System.out.println("Registering Dragon's Hoard particle types");
		PARTICLE_TYPES.register(modEventBus);
	}
/*
	@Mod.EventBusSubscriber(
			modid = DragonsHoard.MOD_ID,
			bus = Mod.EventBusSubscriber.Bus.MOD,
			value = Dist.CLIENT
			)
	public static class ClientModEvents {

		@SubscribeEvent
		public static void registerParticleProviders(
				RegisterParticleProvidersEvent event
				) {
			event.registerSpriteSet(
					CRYSTAL_GROWTH_LIGHTNING.get(),
					CrystalGrowthLightningFX.Factory::new
					);
		}
	}*/
}
