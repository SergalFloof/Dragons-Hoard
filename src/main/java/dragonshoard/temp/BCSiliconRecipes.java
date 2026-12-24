/*     */ package buildcraft.silicon;
/*     */ 
/*     */ import dragonshoard.api.BCItems;
/*     */ import dragonshoard.api.core.BCLog;
/*     */ import dragonshoard.api.enums.EnumEngineType;
/*     */ import dragonshoard.api.enums.EnumRedstoneChipset;
/*     */ import dragonshoard.api.mj.MjAPI;
/*     */ import dragonshoard.api.recipes.AssemblyRecipe;
/*     */ import dragonshoard.api.recipes.AssemblyRecipeBasic;
/*     */ import dragonshoard.api.recipes.IngredientStack;
/*     */ import buildcraft.core.BCCoreBlocks;
/*     */ import buildcraft.core.BCCoreConfig;
/*     */ import buildcraft.core.BCCoreItems;
/*     */ import buildcraft.lib.misc.ColourUtil;
/*     */ import buildcraft.lib.recipe.AssemblyRecipeRegistry;
/*     */ import buildcraft.lib.recipe.IngredientNBTBC;
/*     */ import buildcraft.lib.recipe.RecipeBuilderShaped;
/*     */ import buildcraft.silicon.gate.EnumGateLogic;
/*     */ import buildcraft.silicon.gate.EnumGateMaterial;
/*     */ import buildcraft.silicon.gate.EnumGateModifier;
/*     */ import buildcraft.silicon.gate.GateVariant;
/*     */ import buildcraft.silicon.recipe.FacadeAssemblyRecipes;
/*     */ import buildcraft.silicon.recipe.FacadeSwapRecipe;
/*     */ import com.google.common.collect.ImmutableSet;
/*     */ import com.google.gson.Gson;
/*     */ import com.google.gson.GsonBuilder;
/*     */ import com.google.gson.JsonElement;
/*     */ import com.google.gson.JsonObject;
/*     */ import com.google.gson.JsonParseException;
/*     */ import com.google.gson.JsonSyntaxException;
/*     */ import java.io.BufferedReader;
/*     */ import java.io.IOException;
/*     */ import java.nio.file.FileVisitResult;
/*     */ import java.nio.file.Files;
/*     */ import java.nio.file.Path;
/*     */ import java.nio.file.SimpleFileVisitor;
/*     */ import java.nio.file.attribute.BasicFileAttributes;
/*     */ import java.nio.file.attribute.FileAttribute;
/*     */ import java.util.ArrayList;
/*     */ import java.util.HashSet;
/*     */ import java.util.Iterator;
/*     */ import java.util.Set;
/*     */ import net.minecraft.init.Blocks;
/*     */ import net.minecraft.init.Items;
/*     */ import net.minecraft.item.EnumDyeColor;
/*     */ import net.minecraft.item.Item;
/*     */ import net.minecraft.item.ItemStack;
/*     */ import net.minecraft.item.crafting.IRecipe;
/*     */ import net.minecraft.item.crafting.Ingredient;
/*     */ import net.minecraft.util.JsonUtils;
/*     */ import net.minecraft.util.ResourceLocation;
/*     */ import net.minecraftforge.common.crafting.CraftingHelper;
/*     */ import net.minecraftforge.common.crafting.JsonContext;
/*     */ import net.minecraftforge.event.RegistryEvent;
/*     */ import net.minecraftforge.fml.common.Loader;
/*     */ import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
/*     */ import net.minecraftforge.fml.common.ModContainer;
/*     */ import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
/*     */ import net.minecraftforge.fml.common.registry.ForgeRegistries;
/*     */ import net.minecraftforge.oredict.ShapedOreRecipe;
/*     */ import net.minecraftforge.registries.IForgeRegistryEntry;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ @EventBusSubscriber(modid = "buildcraftsilicon")
/*     */ public class BCSiliconRecipes
/*     */ {
/*  73 */   private static Gson GSON = (new GsonBuilder()).setPrettyPrinting().disableHtmlEscaping().create();
/*     */   
/*     */   @SubscribeEvent
/*     */   public static void registerRecipes(RegistryEvent.Register<IRecipe> event) {
/*  77 */     if (BCSiliconItems.plugGate != null) {
/*     */       
/*  79 */       RecipeBuilderShaped builder = new RecipeBuilderShaped();
/*  80 */       builder.add(" m ");
/*  81 */       builder.add("mrm");
/*  82 */       builder.add(" b ");
/*  83 */       builder.map('r', new Object[] { "dustRedstone" });
/*  84 */       builder.map('b', new Object[] { BCItems.Transport.PLUG_BLOCKER, Blocks.field_150347_e });
/*     */ 
/*     */ 
/*     */       
/*  88 */       builder.map('m', new Object[] { Items.field_151118_aC });
/*  89 */       makeGateRecipe(builder, EnumGateMaterial.CLAY_BRICK, EnumGateModifier.NO_MODIFIER);
/*     */       
/*  91 */       builder.map('m', new Object[] { "ingotIron" });
/*  92 */       makeGateRecipe(builder, EnumGateMaterial.IRON, EnumGateModifier.NO_MODIFIER);
/*     */       
/*  94 */       builder.map('m', new Object[] { Items.field_151130_bT });
/*  95 */       makeGateRecipe(builder, EnumGateMaterial.NETHER_BRICK, EnumGateModifier.NO_MODIFIER);
/*     */ 
/*     */       
/*  98 */       GateVariant variant = new GateVariant(EnumGateLogic.AND, EnumGateMaterial.IRON, EnumGateModifier.NO_MODIFIER);
/*     */       
/* 100 */       ItemStack ironGateBase = BCSiliconItems.plugGate.getStack(variant);
/* 101 */       builder = new RecipeBuilderShaped();
/* 102 */       builder.add(" m ");
/* 103 */       builder.add("mgm");
/* 104 */       builder.add(" m ");
/* 105 */       builder.map('g', new Object[] { ironGateBase });
/*     */       
/* 107 */       builder.map('m', new Object[] { new ItemStack(Items.field_151100_aR, 1, EnumDyeColor.BLUE.func_176767_b()) });
/* 108 */       makeGateRecipe(builder, EnumGateMaterial.IRON, EnumGateModifier.LAPIS);
/*     */       
/* 110 */       builder.map('m', new Object[] { Items.field_151128_bU });
/* 111 */       makeGateRecipe(builder, EnumGateMaterial.IRON, EnumGateModifier.QUARTZ);
/*     */ 
/*     */ 
/*     */       
/* 115 */       for (EnumGateMaterial material : EnumGateMaterial.VALUES) {
/* 116 */         if (material != EnumGateMaterial.CLAY_BRICK)
/*     */         {
/*     */           
/* 119 */           for (EnumGateModifier modifier : EnumGateModifier.VALUES) {
/* 120 */             GateVariant varAnd = new GateVariant(EnumGateLogic.AND, material, modifier);
/* 121 */             ItemStack resultAnd = BCSiliconItems.plugGate.getStack(varAnd);
/*     */             
/* 123 */             GateVariant varOr = new GateVariant(EnumGateLogic.OR, material, modifier);
/* 124 */             ItemStack resultOr = BCSiliconItems.plugGate.getStack(varOr);
/*     */             
/* 126 */             String regNamePrefix = resultOr.func_77973_b().getRegistryName() + "_" + modifier + "_" + material;
/* 127 */             ForgeRegistries.RECIPES.register((new ShapedOreRecipe(resultOr.func_77973_b().getRegistryName(), resultAnd, new Object[] { "i", 
/* 128 */                     Character.valueOf('i'), new IngredientNBTBC(resultOr) })).setRegistryName(regNamePrefix + "_or"));
/* 129 */             ForgeRegistries.RECIPES.register((new ShapedOreRecipe(resultAnd.func_77973_b().getRegistryName(), resultOr, new Object[] { "i", 
/* 130 */                     Character.valueOf('i'), new IngredientNBTBC(resultAnd) })).setRegistryName(regNamePrefix + "_and"));
/*     */           } 
/*     */         }
/*     */       } 
/*     */     } 
/* 135 */     if (BCSiliconItems.plugPulsar != null) {
/* 136 */       ItemStack redstoneEngine, output = new ItemStack((Item)BCSiliconItems.plugPulsar);
/*     */ 
/*     */       
/* 139 */       if (BCCoreBlocks.engine != null) {
/* 140 */         redstoneEngine = BCCoreBlocks.engine.getStack((Enum)EnumEngineType.WOOD);
/*     */       } else {
/* 142 */         redstoneEngine = new ItemStack(Blocks.field_150451_bX);
/*     */       } 
/*     */       
/* 145 */       Set<IngredientStack> input = new HashSet<>();
/* 146 */       input.add(new IngredientStack(Ingredient.func_193369_a(new ItemStack[] { redstoneEngine })));
/* 147 */       input.add(new IngredientStack(CraftingHelper.getIngredient("ingotIron"), 2));
/* 148 */       AssemblyRecipeBasic assemblyRecipeBasic = new AssemblyRecipeBasic("plug_pulsar", 1000L * MjAPI.MJ, input, output);
/* 149 */       AssemblyRecipeRegistry.register((AssemblyRecipe)assemblyRecipeBasic);
/*     */     } 
/* 151 */     if (BCSiliconItems.plugGate != null) {
/* 152 */       IngredientStack lapis = IngredientStack.of("gemLapis");
/* 153 */       makeGateAssembly(20000, EnumGateMaterial.IRON, EnumGateModifier.NO_MODIFIER, EnumRedstoneChipset.IRON, new IngredientStack[0]);
/* 154 */       makeGateAssembly(40000, EnumGateMaterial.NETHER_BRICK, EnumGateModifier.NO_MODIFIER, EnumRedstoneChipset.IRON, new IngredientStack[] {
/* 155 */             IngredientStack.of(new ItemStack(Blocks.field_150385_bj)) });
/* 156 */       makeGateAssembly(80000, EnumGateMaterial.GOLD, EnumGateModifier.NO_MODIFIER, EnumRedstoneChipset.GOLD, new IngredientStack[0]);
/*     */       
/* 158 */       makeGateModifierAssembly(40000, EnumGateMaterial.IRON, EnumGateModifier.LAPIS, new IngredientStack[] { lapis });
/* 159 */       makeGateModifierAssembly(60000, EnumGateMaterial.IRON, EnumGateModifier.QUARTZ, new IngredientStack[] {
/* 160 */             IngredientStack.of(EnumRedstoneChipset.QUARTZ.getStack()) });
/* 161 */       makeGateModifierAssembly(80000, EnumGateMaterial.IRON, EnumGateModifier.DIAMOND, new IngredientStack[] {
/* 162 */             IngredientStack.of(EnumRedstoneChipset.DIAMOND.getStack())
/*     */           });
/* 164 */       makeGateModifierAssembly(80000, EnumGateMaterial.NETHER_BRICK, EnumGateModifier.LAPIS, new IngredientStack[] { lapis });
/* 165 */       makeGateModifierAssembly(100000, EnumGateMaterial.NETHER_BRICK, EnumGateModifier.QUARTZ, new IngredientStack[] {
/* 166 */             IngredientStack.of(EnumRedstoneChipset.QUARTZ.getStack()) });
/* 167 */       makeGateModifierAssembly(120000, EnumGateMaterial.NETHER_BRICK, EnumGateModifier.DIAMOND, new IngredientStack[] {
/* 168 */             IngredientStack.of(EnumRedstoneChipset.DIAMOND.getStack())
/*     */           });
/* 170 */       makeGateModifierAssembly(100000, EnumGateMaterial.GOLD, EnumGateModifier.LAPIS, new IngredientStack[] { lapis });
/* 171 */       makeGateModifierAssembly(140000, EnumGateMaterial.GOLD, EnumGateModifier.QUARTZ, new IngredientStack[] {
/* 172 */             IngredientStack.of(EnumRedstoneChipset.QUARTZ.getStack()) });
/* 173 */       makeGateModifierAssembly(180000, EnumGateMaterial.GOLD, EnumGateModifier.DIAMOND, new IngredientStack[] {
/* 174 */             IngredientStack.of(EnumRedstoneChipset.DIAMOND.getStack())
/*     */           });
/*     */     } 
/* 177 */     if (BCSiliconItems.plugLightSensor != null) {
/* 178 */       AssemblyRecipeRegistry.register((AssemblyRecipe)new AssemblyRecipeBasic("light-sensor", 500L * MjAPI.MJ, 
/* 179 */             ImmutableSet.of(IngredientStack.of(Blocks.field_150453_bW)), new ItemStack((Item)BCSiliconItems.plugLightSensor)));
/*     */     }
/*     */ 
/*     */     
/* 183 */     if (BCSiliconItems.plugTimer != null) {
/* 184 */       AssemblyRecipeRegistry.register((AssemblyRecipe)new AssemblyRecipeBasic("timer", 500L * MjAPI.MJ, 
/* 185 */             ImmutableSet.of(IngredientStack.of(Items.field_151113_aN)), new ItemStack((Item)BCSiliconItems.plugTimer)));
/*     */     }
/*     */ 
/*     */     
/* 189 */     if (BCSiliconItems.plugFacade != null) {
/* 190 */       AssemblyRecipeRegistry.register((AssemblyRecipe)FacadeAssemblyRecipes.INSTANCE);
/* 191 */       ForgeRegistries.RECIPES.register((IForgeRegistryEntry)FacadeSwapRecipe.INSTANCE);
/*     */     } 
/*     */     
/* 194 */     if (BCSiliconItems.plugLens != null) {
/* 195 */       for (EnumDyeColor colour : ColourUtil.COLOURS) {
/* 196 */         String name = String.format("lens-regular-%s", new Object[] { colour.func_176762_d() });
/* 197 */         IngredientStack stainedGlass = IngredientStack.of("blockGlass" + ColourUtil.getName(colour));
/* 198 */         ImmutableSet<IngredientStack> immutableSet = ImmutableSet.of(stainedGlass);
/* 199 */         ItemStack itemStack = BCSiliconItems.plugLens.getStack(colour, false);
/* 200 */         AssemblyRecipeRegistry.register((AssemblyRecipe)new AssemblyRecipeBasic(name, 500L * MjAPI.MJ, immutableSet, itemStack));
/*     */         
/* 202 */         name = String.format("lens-filter-%s", new Object[] { colour.func_176762_d() });
/* 203 */         itemStack = BCSiliconItems.plugLens.getStack(colour, true);
/* 204 */         immutableSet = ImmutableSet.of(stainedGlass, IngredientStack.of(new ItemStack(Blocks.field_150411_aY)));
/* 205 */         AssemblyRecipeRegistry.register((AssemblyRecipe)new AssemblyRecipeBasic(name, 500L * MjAPI.MJ, immutableSet, itemStack));
/*     */       } 
/*     */       
/* 208 */       IngredientStack glass = IngredientStack.of("blockGlass");
/* 209 */       ImmutableSet<IngredientStack> input = ImmutableSet.of(glass);
/* 210 */       ItemStack output = BCSiliconItems.plugLens.getStack(null, false);
/* 211 */       AssemblyRecipeRegistry.register((AssemblyRecipe)new AssemblyRecipeBasic("lens-regular", 500L * MjAPI.MJ, input, output));
/*     */       
/* 213 */       output = BCSiliconItems.plugLens.getStack(null, true);
/* 214 */       input = ImmutableSet.of(glass, IngredientStack.of(new ItemStack(Blocks.field_150411_aY)));
/* 215 */       AssemblyRecipeRegistry.register((AssemblyRecipe)new AssemblyRecipeBasic("lens-filter", 500L * MjAPI.MJ, input, output));
/*     */     } 
/*     */     
/* 218 */     if (BCSiliconItems.redstoneChipset != null) {
/* 219 */       ImmutableSet<IngredientStack> input = ImmutableSet.of(IngredientStack.of("dustRedstone"));
/* 220 */       ItemStack output = EnumRedstoneChipset.RED.getStack(1);
/*     */       
/* 222 */       AssemblyRecipeRegistry.register((AssemblyRecipe)new AssemblyRecipeBasic("redstone_chipset", 10000L * MjAPI.MJ, input, output));
/*     */       
/* 224 */       input = ImmutableSet.of(IngredientStack.of("dustRedstone"), IngredientStack.of("ingotIron"));
/* 225 */       output = EnumRedstoneChipset.IRON.getStack(1);
/* 226 */       AssemblyRecipeRegistry.register((AssemblyRecipe)new AssemblyRecipeBasic("iron_chipset", 20000L * MjAPI.MJ, input, output));
/*     */       
/* 228 */       input = ImmutableSet.of(IngredientStack.of("dustRedstone"), IngredientStack.of("ingotGold"));
/* 229 */       output = EnumRedstoneChipset.GOLD.getStack(1);
/* 230 */       AssemblyRecipeRegistry.register((AssemblyRecipe)new AssemblyRecipeBasic("gold_chipset", 40000L * MjAPI.MJ, input, output));
/*     */       
/* 232 */       input = ImmutableSet.of(IngredientStack.of("dustRedstone"), IngredientStack.of("gemQuartz"));
/* 233 */       output = EnumRedstoneChipset.QUARTZ.getStack(1);
/* 234 */       AssemblyRecipeRegistry.register((AssemblyRecipe)new AssemblyRecipeBasic("quartz_chipset", 60000L * MjAPI.MJ, input, output));
/*     */       
/* 236 */       input = ImmutableSet.of(IngredientStack.of("dustRedstone"), IngredientStack.of("gemDiamond"));
/* 237 */       output = EnumRedstoneChipset.DIAMOND.getStack(1);
/*     */       
/* 239 */       AssemblyRecipeRegistry.register((AssemblyRecipe)new AssemblyRecipeBasic("diamond_chipset", 80000L * MjAPI.MJ, input, output));
/*     */     } 
/*     */     
/* 242 */     if (BCSiliconItems.gateCopier != null) {
/* 243 */       ImmutableSet.Builder<IngredientStack> input = ImmutableSet.builder();
/* 244 */       if (BCCoreItems.wrench != null) {
/* 245 */         input.add(IngredientStack.of(BCCoreItems.wrench));
/*     */       } else {
/* 247 */         input.add(IngredientStack.of(Items.field_151055_y));
/* 248 */         input.add(IngredientStack.of(Items.field_151042_j));
/*     */       } 
/*     */       
/* 251 */       if (BCSiliconItems.redstoneChipset != null) {
/* 252 */         input.add(IngredientStack.of(EnumRedstoneChipset.IRON.getStack(1)));
/*     */       } else {
/* 254 */         input.add(IngredientStack.of("dustRedstone"));
/* 255 */         input.add(IngredientStack.of("dustRedstone"));
/* 256 */         input.add(IngredientStack.of("ingotGold"));
/*     */       } 
/*     */       
/* 259 */       AssemblyRecipeRegistry.register((AssemblyRecipe)new AssemblyRecipeBasic("gate_copier", 500L * MjAPI.MJ, input
/*     */             
/* 261 */             .build(), new ItemStack((Item)BCSiliconItems.gateCopier)));
/*     */     } 
/*     */ 
/*     */ 
/*     */     
/* 266 */     scanForJsonRecipes();
/*     */   }
/*     */ 
/*     */   
/*     */   private static void makeGateModifierAssembly(int multiplier, EnumGateMaterial material, EnumGateModifier modifier, IngredientStack... mods) {
/* 271 */     for (EnumGateLogic logic : EnumGateLogic.VALUES) {
/* 272 */       String name = String.format("gate-modifier-%s-%s-%s", new Object[] { logic, material, modifier });
/* 273 */       GateVariant variantFrom = new GateVariant(logic, material, EnumGateModifier.NO_MODIFIER);
/* 274 */       ItemStack toUpgrade = BCSiliconItems.plugGate.getStack(variantFrom);
/* 275 */       ItemStack output = BCSiliconItems.plugGate.getStack(new GateVariant(logic, material, modifier));
/* 276 */       ImmutableSet.Builder<IngredientStack> inputBuilder = new ImmutableSet.Builder();
/* 277 */       inputBuilder.add(new IngredientStack((Ingredient)new IngredientNBTBC(toUpgrade)));
/* 278 */       inputBuilder.add((Object[])mods);
/* 279 */       ImmutableSet<IngredientStack> input = inputBuilder.build();
/* 280 */       AssemblyRecipeRegistry.register((AssemblyRecipe)new AssemblyRecipeBasic(name, MjAPI.MJ * multiplier, input, output));
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   private static void makeGateAssembly(int multiplier, EnumGateMaterial material, EnumGateModifier modifier, EnumRedstoneChipset chipset, IngredientStack... additional) {
/* 286 */     ImmutableSet.Builder<IngredientStack> temp = ImmutableSet.builder();
/* 287 */     temp.add(new IngredientStack((Ingredient)new IngredientNBTBC(chipset.getStack())));
/* 288 */     temp.add((Object[])additional);
/* 289 */     ImmutableSet<IngredientStack> input = temp.build();
/*     */     
/* 291 */     String name = String.format("gate-and-%s-%s", new Object[] { material, modifier });
/* 292 */     ItemStack output = BCSiliconItems.plugGate.getStack(new GateVariant(EnumGateLogic.AND, material, modifier));
/* 293 */     AssemblyRecipeRegistry.register((AssemblyRecipe)new AssemblyRecipeBasic(name, MjAPI.MJ * multiplier, input, output));
/*     */     
/* 295 */     name = String.format("gate-or-%s-%s", new Object[] { material, modifier });
/* 296 */     output = BCSiliconItems.plugGate.getStack(new GateVariant(EnumGateLogic.OR, material, modifier));
/* 297 */     AssemblyRecipeRegistry.register((AssemblyRecipe)new AssemblyRecipeBasic(name, MjAPI.MJ * multiplier, input, output));
/*     */   }
/*     */ 
/*     */   
/*     */   private static void makeGateRecipe(RecipeBuilderShaped builder, EnumGateMaterial material, EnumGateModifier modifier) {
/* 302 */     GateVariant variant = new GateVariant(EnumGateLogic.AND, material, modifier);
/* 303 */     builder.setResult(BCSiliconItems.plugGate.getStack(variant));
/* 304 */     builder.registerNbtAware("buildcraftsilicon:plug_gate_create_" + material + "_" + modifier);
/*     */   }
/*     */   
/*     */   private static void scanForJsonRecipes() {
/* 308 */     final boolean[] failed = { false };
/* 309 */     for (Iterator<ModContainer> iterator = Loader.instance().getActiveModList().iterator(); iterator.hasNext(); ) { ModContainer mod = iterator.next();
/* 310 */       final JsonContext ctx = new JsonContext(mod.getModId());
/* 311 */       CraftingHelper.findFiles(mod, "assets/" + mod.getModId() + "/assembly_recipes_pre_mj", null, (root, file) -> {
/*     */             try {
/*     */               readAndAddJsonRecipe(ctx, root, file);
/*     */               return Boolean.valueOf(true);
/* 315 */             } catch (IOException io) {
/*     */               BCLog.logger.error("Couldn't read recipe " + root.relativize(file) + " from " + file, io);
/*     */               
/*     */               failed[0] = true;
/*     */               return Boolean.valueOf(true);
/*     */             } 
/*     */           }false, false); }
/*     */     
/* 323 */     final Path configRoot = BCCoreConfig.configFolder.toPath().resolve("assembly_recipes_pre_mj");
/* 324 */     if (!Files.isDirectory(configRoot, new java.nio.file.LinkOption[0])) {
/*     */       try {
/* 326 */         Files.createDirectory(configRoot, (FileAttribute<?>[])new FileAttribute[0]);
/* 327 */       } catch (IOException e) {
/* 328 */         BCLog.logger.warn("[silicon.assembly] Unable to create the folder " + configRoot);
/* 329 */         failed[0] = true;
/*     */         
/*     */         return;
/*     */       } 
/*     */     }
/*     */     try {
/* 335 */       final JsonContext ctx = new JsonContext("_config");
/* 336 */       Files.walkFileTree(configRoot, new SimpleFileVisitor<Path>()
/*     */           {
/*     */             public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
/*     */               try {
/* 340 */                 BCSiliconRecipes.readAndAddJsonRecipe(ctx, configRoot, file);
/* 341 */               } catch (JsonParseException e) {
/* 342 */                 e.printStackTrace();
/* 343 */                 failed[0] = true;
/* 344 */               } catch (IOException io) {
/* 345 */                 io.printStackTrace();
/* 346 */                 failed[0] = true;
/*     */               } 
/* 348 */               return FileVisitResult.CONTINUE;
/*     */             }
/*     */           });
/* 351 */     } catch (IOException e) {
/* 352 */       BCLog.logger.warn("[silicon.assembly] Failed to walk the config folder " + configRoot, e);
/* 353 */       failed[0] = false;
/*     */     } 
/*     */     
/* 356 */     if (failed[0]) {
/* 357 */       throw new IllegalStateException("Failed to read some assembly recipe files! Check the log for details");
/*     */     }
/*     */   }
/*     */ 
/*     */   
/*     */   private static void readAndAddJsonRecipe(JsonContext ctx, Path root, Path file) throws JsonParseException, IOException {
/* 363 */     if (!file.toString().endsWith(".json")) {
/*     */       return;
/*     */     }
/*     */     
/* 367 */     String name = root.relativize(file).toString().replace("\\", "/");
/* 368 */     ResourceLocation key = new ResourceLocation(ctx.getModId(), name);
/* 369 */     try (BufferedReader reader = Files.newBufferedReader(file)) {
/* 370 */       JsonObject json = (JsonObject)JsonUtils.func_193839_a(GSON, reader, JsonObject.class);
/* 371 */       if (json == null || json.isJsonNull()) throw new JsonSyntaxException("Json is null (empty file?)");
/*     */       
/* 373 */       ItemStack output = CraftingHelper.getItemStack(json.getAsJsonObject("result"), ctx);
/* 374 */       long powercost = json.get("MJ").getAsLong() * MjAPI.MJ;
/*     */       
/* 376 */       ArrayList<IngredientStack> ingredients = new ArrayList<>();
/*     */       
/* 378 */       json.getAsJsonArray("components").forEach(element -> {
/*     */             JsonObject object = element.getAsJsonObject();
/*     */             
/*     */             ingredients.add(new IngredientStack(CraftingHelper.getIngredient(object.get("ingredient"), ctx), JsonUtils.func_151208_a(object, "amount", 1)));
/*     */           });
/*     */       
/* 384 */       AssemblyRecipeRegistry.REGISTRY.put(key, new AssemblyRecipeBasic(key, powercost, 
/* 385 */             ImmutableSet.copyOf(ingredients), output));
/*     */     } 
/*     */   }
/*     */ }


/* Location:              H:\jd-gui-windows-1.6.6\buildcraft-all-8.0.0.jar!\buildcraft\silicon\BCSiliconRecipes.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */