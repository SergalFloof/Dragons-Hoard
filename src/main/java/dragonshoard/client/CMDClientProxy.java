
package dragonshoard.client;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;

import dragonshoard.DragonsHoard;
import dragonshoard.cmd.cmd.ItemCustomRecord;
import dragonshoard.config.CMDConfig;
import dragonshoard.registry.ModItems;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.registries.RegistryObject;

public class CMDClientProxy {

	private static final File LOCAL_DIRECTORY = new File("CMD files");

	private static final File OUTPUT_JAR =
			new File("mods/CMD Files.jar");

	private static final File TEMP_JAR =
			new File("mods/CMD files.jar.tmp");

	private static final String GENERATED_MOD_ID =
			"cmd";

	private CMDClientProxy() {
	}

	/**
	 * Register client initialization with Forge.
	 */
	public static void register(IEventBus modEventBus) {
		modEventBus.addListener(CMDClientProxy::onClientSetup);
	}

	private static void onClientSetup(FMLClientSetupEvent event) {
		event.enqueueWork(() -> new CMDClientProxy().generateIfEnabled());
	}

	/**
	 * Generate the resources when the configuration enables it.
	 */
	private void generateIfEnabled() {
		if (!CMDConfig.UPDATE_DISCS_WHEN_LAUNCHING_MINECRAFT.get()) {
			System.out.println(
					"[CustomDisk] Resource JAR generation is disabled."
					);
			return;
		}

		try {
			generateResourceJar();
		} catch (IOException e) {
			throw new RuntimeException(
					"Failed to generate the CustomDisk resource JAR.", e
					);
		}
	}

	private void generateResourceJar() throws IOException {
		Files.createDirectories(LOCAL_DIRECTORY.toPath());
		Files.createDirectories(OUTPUT_JAR.toPath().getParent());

		/*
		 * Local files take priority when two OGG files share a name.
		 */
		Map<String, File> audioFiles = new LinkedHashMap<>();
		collectAudioFiles(LOCAL_DIRECTORY, audioFiles);

		List<String> soundDefinitions = new ArrayList<>();

		for (String discName : audioFiles.keySet()) {
			String encodedName = ItemCustomRecord.encodeName(discName);

			soundDefinitions.add(
					"\"" + jsonEscape(encodedName) + "\": {"
							+ "\"category\": \"record\","
							+ "\"sounds\": [{"
							+ "\"name\": \"" + DragonsHoard.MOD_ID + ":" + encodedName + "\","
							+ "\"stream\": true"
							+ "}]"
							+ "}"
					);
		}

		String soundsJson = "{\n"
				+ String.join(",\n", soundDefinitions)
				+ "\n}\n";

		Files.deleteIfExists(TEMP_JAR.toPath());

		try (JarOutputStream jar = new JarOutputStream(
				Files.newOutputStream(TEMP_JAR.toPath()))) {

			/*
			 * Make the generated archive discoverable as a low-code mod.
			 */

			addTextEntry(
					jar,
					"META-INF/mods.toml",

					"modLoader=\"lowcodefml\"\n"
							+ "loaderVersion=\"[1,)\"\n"
							+ "license=\"All Rights Reserved\"\n"
							+ "showAsResourcePack=false\n"
							+ "\n"
							+ "[[mods]]\n"
							+ "modId=\"cmd\"\n"
							+ "version=\"1.0\"\n"
							+ "displayName=\"CMD\"\n"
							+ "description=\"Custom Music Discs resources for Dragon's Hoard.\"\n"
							+ "\n"
							+ "[[dependencies.cmd]]\n"
							+ "modId=\"forge\"\n"
							+ "mandatory=true\n"
							+ "versionRange=\"[47.1.47,48)\"\n"
							+ "ordering=\"NONE\"\n"
							+ "side=\"BOTH\"\n"
							+ "\n"
							+ "[[dependencies.cmd]]\n"
							+ "modId=\"minecraft\"\n"
							+ "mandatory=true\n"
							+ "versionRange=\"[1.20.1,1.20.2)\"\n"
							+ "ordering=\"NONE\"\n"
							+ "side=\"BOTH\"\n"
					);

			addTextEntry(
					jar,
					"pack.mcmeta",
					"""
					{
					  "pack": {
					    "pack_format": 15,
					    "description": "CMD"
					  }
					}
					"""
					);

			/*
			 * Register sound definitions in the same namespace
			 * as the SoundEvents registered by the main mod.
			 */
			addTextEntry(
					jar,
					"assets/" + DragonsHoard.MOD_ID + "/sounds.json",
					soundsJson

					);
			addLanguageFile(jar, audioFiles);

			addMusicDiscTag(jar, audioFiles);

			for (Map.Entry<String, File> entry : audioFiles.entrySet()) {
				String discName = entry.getKey();
				File audioFile = entry.getValue();
				String encodedName = ItemCustomRecord.encodeName(discName);

				addFileEntry(
						jar,
						"assets/" + DragonsHoard.MOD_ID
						+ "/sounds/" + encodedName + ".ogg",
						audioFile.toPath()
						);

				addItemModel(
						jar,
						discName,
						encodedName,
						audioFile.getParentFile()
						);
			}
		} catch (IOException e) {
			Files.deleteIfExists(TEMP_JAR.toPath());
			throw e;
		}

		try {
			Files.move(
					TEMP_JAR.toPath(),
					OUTPUT_JAR.toPath(),
					StandardCopyOption.REPLACE_EXISTING
					);
		} catch (IOException e) {
			Files.deleteIfExists(TEMP_JAR.toPath());
			throw e;
		}

		System.out.println(
				"[CustomDisk] Generated " + OUTPUT_JAR.getAbsolutePath()
				+ " with " + audioFiles.size() + " audio file(s)."
				);
	}

	private void collectAudioFiles(
			File directory,
			Map<String, File> audioFiles) {

		File[] files = directory.listFiles();

		if (files == null) {
			return;
		}

		java.util.Arrays.sort(
				files,
				java.util.Comparator.comparing(
						File::getName,
						String.CASE_INSENSITIVE_ORDER
						)
				);

		for (File file : files) {
			if (!file.isFile()
					|| !file.getName().toLowerCase().endsWith(".ogg")) {
				continue;
			}

			String filename = file.getName();
			String discName = filename.substring(0, filename.length() - 4);

			audioFiles.putIfAbsent(discName, file);
		}
	}

	private void addItemModel(
			JarOutputStream jar,
			String discName,
			String encodedName,
			File audioDirectory) throws IOException {

		/*
		 * A PNG with the same base name as the OGG is optional.
		 */
		File customIcon = new File(audioDirectory, discName + ".png");
		String texture;

		if (customIcon.isFile()) {
			addFileEntry(
					jar,
					"assets/" + DragonsHoard.MOD_ID
					+ "/textures/item/" + encodedName + ".png",
					customIcon.toPath()
					);

			texture = DragonsHoard.MOD_ID + ":item/" + encodedName;
		} else {

			texture = ItemCustomRecord.hashNameToIcon(discName);
		}

		String modelJson = "{\n"
				+ "  \"parent\": \"minecraft:item/generated\",\n"
				+ "  \"textures\": {\n"
				+ "    \"layer0\": \"" + jsonEscape(texture) + "\"\n"
				+ "  }\n"
				+ "}\n";

		addTextEntry(
				jar,
				"assets/" + DragonsHoard.MOD_ID
				+ "/models/item/" + encodedName + ".json",
				modelJson
				);
	}

	private void addTextEntry(
			JarOutputStream jar,
			String path,
			String contents) throws IOException {

		jar.putNextEntry(new JarEntry(path));
		jar.write(contents.getBytes(StandardCharsets.UTF_8));
		jar.closeEntry();
	}

	private void addFileEntry(
			JarOutputStream jar,
			String path,
			Path source) throws IOException {

		jar.putNextEntry(new JarEntry(path));

		try (FileInputStream input =
				new FileInputStream(source.toFile())) {
			input.transferTo(jar);
		}

		jar.closeEntry();
	}

	private String jsonEscape(String value) {
		return value
				.replace("\\", "\\\\")
				.replace("\"", "\\\"")
				.replace("\n", "\\n")
				.replace("\r", "\\r")
				.replace("\t", "\\t");
	}

	public static Collection<RegistryObject<Item>> getDiscs() {
		return List.copyOf(ModItems.getDiscs());
	}



	private void addLanguageFile(
			JarOutputStream jar,
			Map<String, File> audioFiles) throws IOException {

		List<String> translations = new ArrayList<>();

		translations.add(
				"\"itemGroup.dragons_hoard.cmd\": \"Custom Discs\""
				);

		for (String discName : audioFiles.keySet()) {
			String encodedName = ItemCustomRecord.encodeName(discName);
			String escapedName = jsonEscape(discName);
			String escapedId = jsonEscape(encodedName);


			translations.add(
					"\"item." + DragonsHoard.MOD_ID + "." + escapedId
					+ "\": \"" + escapedName + "\""
					);

			translations.add(
					"\"item." + DragonsHoard.MOD_ID + "." + escapedId
					+ ".desc\": \"" + escapedName + "\""
					);
		}

		String languageJson = "{\n"
				+ String.join(",\n", translations)
				+ "\n}\n";

		addTextEntry(
				jar,
				"assets/" + GENERATED_MOD_ID + "/lang/en_us.json",
				languageJson
				);
	}



	private void addMusicDiscTag(
			JarOutputStream jar,
			Map<String, File> audioFiles) throws IOException {

		List<String> discIds = new ArrayList<>();

		for (String discName : audioFiles.keySet()) {
			String encodedName = ItemCustomRecord.encodeName(discName);
			discIds.add("\"" + DragonsHoard.MOD_ID + ":" + encodedName + "\"");
		}

		String tagJson = "{\n"
				+ "  \"replace\": false,\n"
				+ "  \"values\": [\n"
				+ "    " + String.join(",\n    ", discIds) + "\n"
				+ "  ]\n"
				+ "}\n";

		addTextEntry(
				jar,
				"data/minecraft/tags/items/music_discs.json",
				tagJson
				);
	}


}