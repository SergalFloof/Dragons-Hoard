/*     */ package buildcraft.silicon.plug;
/*     */ 
/*     */ import buildcraft.api.core.BCDebugging;
/*     */ import buildcraft.api.core.BCLog;
/*     */ import buildcraft.api.facades.FacadeAPI;
/*     */ import buildcraft.api.facades.IFacade;
/*     */ import buildcraft.api.facades.IFacadePhasedState;
/*     */ import buildcraft.api.facades.IFacadeRegistry;
/*     */ import buildcraft.api.facades.IFacadeState;
/*     */ import buildcraft.lib.BCLib;
/*     */ import buildcraft.lib.misc.BlockUtil;
/*     */ import buildcraft.lib.misc.ItemStackKey;
/*     */ import buildcraft.lib.misc.StackUtil;
/*     */ import buildcraft.lib.net.PacketBufferBC;
/*     */ import buildcraft.silicon.recipe.FacadeSwapRecipe;
/*     */ import com.google.common.base.Optional;
/*     */ import com.google.common.collect.ImmutableSet;
/*     */ import com.google.common.collect.UnmodifiableIterator;
/*     */ import io.netty.buffer.Unpooled;
/*     */ import java.util.ArrayList;
/*     */ import java.util.Arrays;
/*     */ import java.util.Collection;
/*     */ import java.util.HashMap;
/*     */ import java.util.List;
/*     */ import java.util.Map;
/*     */ import java.util.Objects;
/*     */ import java.util.Random;
/*     */ import java.util.SortedMap;
/*     */ import java.util.TreeMap;
/*     */ import java.util.concurrent.Callable;
/*     */ import javax.annotation.Nonnull;
/*     */ import net.minecraft.block.Block;
/*     */ import net.minecraft.block.properties.IProperty;
/*     */ import net.minecraft.block.state.IBlockState;
/*     */ import net.minecraft.init.Blocks;
/*     */ import net.minecraft.init.Items;
/*     */ import net.minecraft.item.EnumDyeColor;
/*     */ import net.minecraft.item.Item;
/*     */ import net.minecraft.item.ItemStack;
/*     */ import net.minecraft.nbt.NBTTagCompound;
/*     */ import net.minecraft.util.ActionResult;
/*     */ import net.minecraft.util.EnumActionResult;
/*     */ import net.minecraft.util.EnumBlockRenderType;
/*     */ import net.minecraft.util.ResourceLocation;
/*     */ import net.minecraftforge.fml.common.event.FMLInterModComms;
/*     */ import net.minecraftforge.fml.common.registry.ForgeRegistries;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public enum FacadeStateManager
/*     */   implements IFacadeRegistry
/*     */ {
/*  67 */   INSTANCE; private static final List<String> KNOWN_INVALID_REPORTED_MODS; private static final Map<IBlockState, ItemStack> customBlocks; private static final Map<Block, String> disabledBlocks; public static FacadeBlockStateInfo previewState;
/*     */   static {
/*  69 */     DEBUG = BCDebugging.shouldDebugLog("silicon.facade");
/*     */ 
/*     */ 
/*     */ 
/*     */     
/*  74 */     disabledBlocks = new HashMap<>();
/*  75 */     customBlocks = new HashMap<>();
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */     
/*  81 */     KNOWN_INVALID_REPORTED_MODS = Arrays.asList(new String[0]);
/*     */ 
/*     */ 
/*     */     
/*  85 */     validFacadeStates = new TreeMap<>(BlockUtil.blockStateComparator());
/*  86 */     stackFacades = new HashMap<>();
/*     */   }
/*     */   public static FacadeBlockStateInfo defaultState; public static final Map<ItemStackKey, List<FacadeBlockStateInfo>> stackFacades; public static final SortedMap<IBlockState, FacadeBlockStateInfo> validFacadeStates; public static final boolean DEBUG;
/*     */   public static FacadeBlockStateInfo getInfoForBlock(Block block) {
/*  90 */     return getInfoForState(block.func_176223_P());
/*     */   }
/*     */   
/*     */   private static FacadeBlockStateInfo getInfoForState(IBlockState state) {
/*  94 */     return validFacadeStates.get(state);
/*     */   }
/*     */   
/*     */   public static void receiveInterModComms(FMLInterModComms.IMCMessage message) {
/*  98 */     String id = message.key;
/*  99 */     if ("facade_disable_block".equals(id)) {
/* 100 */       if (!message.isResourceLocationMessage()) {
/* 101 */         BCLog.logger.warn("[facade.imc] Received an invalid IMC message from " + message.getSender() + " - " + id + " should have a resourcelocation value, not a " + message);
/*     */         
/*     */         return;
/*     */       } 
/* 105 */       ResourceLocation loc = message.getResourceLocationValue();
/* 106 */       Block block = (Block)Block.field_149771_c.func_82594_a(loc);
/* 107 */       if (block == Blocks.field_150350_a) {
/* 108 */         BCLog.logger.warn("[facade.imc] Received an invalid IMC message from " + message.getSender() + " - " + id + " should have a valid block target, not " + block + " (" + message + ")");
/*     */         
/*     */         return;
/*     */       } 
/* 112 */       disabledBlocks.put(block, message.getSender());
/* 113 */     } else if ("facade_custom_map_block_item".equals(id)) {
/* 114 */       if (!message.isNBTMessage()) {
/* 115 */         BCLog.logger.warn("[facade.imc] Received an invalid IMC message from " + message.getSender() + " - " + id + " should have an nbt value, not a " + message);
/*     */         
/*     */         return;
/*     */       } 
/* 119 */       NBTTagCompound nbt = message.getNBTValue();
/* 120 */       String regName = nbt.func_74779_i("block_registry_name");
/* 121 */       int meta = nbt.func_74762_e("block_meta");
/* 122 */       ItemStack stack = new ItemStack(nbt.func_74775_l("item_stack"));
/* 123 */       if (regName.isEmpty()) {
/* 124 */         BCLog.logger.warn("[facade.imc] Received an invalid IMC message from " + message.getSender() + " - " + id + " should have a registry name for the block, stored as " + "block_registry_name");
/*     */         
/*     */         return;
/*     */       } 
/*     */       
/* 129 */       if (stack.func_190926_b()) {
/* 130 */         BCLog.logger.warn("[facade.imc] Received an invalid IMC message from " + message.getSender() + " - " + id + " should have a valid ItemStack stored in " + "item_stack");
/*     */         
/*     */         return;
/*     */       } 
/* 134 */       Block block = (Block)Block.field_149771_c.func_82594_a(new ResourceLocation(regName));
/* 135 */       if (block == Blocks.field_150350_a) {
/* 136 */         BCLog.logger.warn("[facade.imc] Received an invalid IMC message from " + message.getSender() + " - " + id + " should have a valid block target, not " + block + " (" + message + ")");
/*     */         
/*     */         return;
/*     */       } 
/* 140 */       IBlockState state = block.func_176203_a(meta);
/* 141 */       customBlocks.put(state, stack);
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private static ActionResult<String> isValidFacadeBlock(Block block) {
/* 155 */     String disablingMod = disabledBlocks.get(block);
/* 156 */     if (disablingMod != null) {
/* 157 */       return new ActionResult(EnumActionResult.FAIL, "it has been disabled by " + disablingMod);
/*     */     }
/* 159 */     if (block instanceof net.minecraftforge.fluids.IFluidBlock || block instanceof net.minecraft.block.BlockLiquid) {
/* 160 */       return new ActionResult(EnumActionResult.FAIL, "it is a fluid block");
/*     */     }
/*     */ 
/*     */ 
/*     */     
/* 165 */     if (block instanceof net.minecraft.block.BlockGlass || block instanceof net.minecraft.block.BlockStainedGlass) {
/* 166 */       return new ActionResult(EnumActionResult.SUCCESS, "");
/*     */     }
/* 168 */     return new ActionResult(EnumActionResult.PASS, "");
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private static ActionResult<String> isValidFacadeState(IBlockState state) {
/* 179 */     if (state.func_177230_c().hasTileEntity(state)) {
/* 180 */       return new ActionResult(EnumActionResult.FAIL, "it has a tile entity");
/*     */     }
/* 182 */     if (state.func_185901_i() != EnumBlockRenderType.MODEL) {
/* 183 */       return new ActionResult(EnumActionResult.FAIL, "it doesn't have a normal model");
/*     */     }
/* 185 */     if (!state.func_185917_h()) {
/* 186 */       return new ActionResult(EnumActionResult.FAIL, "it isn't a full cube");
/*     */     }
/* 188 */     return new ActionResult(EnumActionResult.SUCCESS, "");
/*     */   }
/*     */   
/*     */   @Nonnull
/*     */   private static ItemStack getRequiredStack(IBlockState state) {
/* 193 */     ItemStack stack = customBlocks.get(state);
/* 194 */     if (stack != null) {
/* 195 */       return stack;
/*     */     }
/* 197 */     Block block = state.func_177230_c();
/* 198 */     Item item = Item.func_150898_a(block);
/* 199 */     if (item == Items.field_190931_a) {
/* 200 */       item = block.func_180660_a(state, new Random(0L), 0);
/*     */     }
/* 202 */     return new ItemStack(item, 1, block.func_180651_a(state));
/*     */   }
/*     */   
/*     */   public static void init() {
/* 206 */     defaultState = new FacadeBlockStateInfo(Blocks.field_150350_a.func_176223_P(), StackUtil.EMPTY, ImmutableSet.of());
/* 207 */     if (FacadeAPI.facadeItem == null) {
/* 208 */       previewState = defaultState;
/*     */       
/*     */       return;
/*     */     } 
/* 212 */     for (Block block : ForgeRegistries.BLOCKS) {
/* 213 */       scanBlock(block);
/*     */     }
/*     */     
/* 216 */     previewState = validFacadeStates.get(Blocks.field_150336_V.func_176223_P());
/* 217 */     FacadeSwapRecipe.genRecipes();
/*     */   }
/*     */   
/*     */   private static void scanBlock(Block block) {
/*     */     try {
/* 222 */       if (!DEBUG && KNOWN_INVALID_REPORTED_MODS.contains(block.getRegistryName().func_110624_b()) && 
/* 223 */         "8.0.0".startsWith("7.99")) {
/* 224 */         BCLog.logger.warn("[silicon.facade] Skipping " + block + " as it has been added to the list of broken mods!");
/*     */ 
/*     */ 
/*     */         
/*     */         return;
/*     */       } 
/*     */ 
/*     */ 
/*     */       
/* 233 */       boolean allPropertiesOk = true;
/* 234 */       for (IProperty<?> property : (Iterable<IProperty<?>>)block.func_176194_O().func_177623_d()) {
/* 235 */         allPropertiesOk &= doesPropertyConform(property);
/*     */       }
/* 237 */       if (!allPropertiesOk) {
/*     */         return;
/*     */       }
/*     */       
/* 241 */       ActionResult<String> result = isValidFacadeBlock(block);
/*     */       
/* 243 */       if (result.func_188397_a() != EnumActionResult.PASS && result.func_188397_a() != EnumActionResult.SUCCESS) {
/* 244 */         if (DEBUG)
/* 245 */           BCLog.logger.info("[silicon.facade] Disallowed block " + block.getRegistryName() + " because " + (String)result
/* 246 */               .func_188398_b()); 
/*     */         return;
/*     */       } 
/* 249 */       if (DEBUG && 
/* 250 */         result.func_188397_a() == EnumActionResult.SUCCESS) {
/* 251 */         BCLog.logger.info("[silicon.facade] Allowed block " + block.getRegistryName());
/*     */       }
/*     */       
/* 254 */       Map<IBlockState, ItemStack> usedStates = new HashMap<>();
/* 255 */       Map<ItemStackKey, Map<IProperty<?>, Comparable<?>>> varyingProperties = new HashMap<>();
/* 256 */       for (UnmodifiableIterator<IBlockState> unmodifiableIterator = block.func_176194_O().func_177619_a().iterator(); unmodifiableIterator.hasNext(); ) { ItemStack requiredStack; IBlockState state = unmodifiableIterator.next();
/*     */ 
/*     */ 
/*     */ 
/*     */         
/* 261 */         if (result.func_188397_a() != EnumActionResult.SUCCESS) {
/* 262 */           result = isValidFacadeState(state);
/* 263 */           if (result.func_188397_a() == EnumActionResult.SUCCESS) {
/* 264 */             if (DEBUG) {
/* 265 */               BCLog.logger.info("[silicon.facade] Allowed state " + state);
/*     */             }
/*     */           } else {
/* 268 */             if (DEBUG) {
/* 269 */               BCLog.logger
/* 270 */                 .info("[silicon.facade] Disallowed state " + state + " because " + (String)result.func_188398_b());
/*     */             }
/*     */             
/*     */             continue;
/*     */           } 
/*     */         } 
/*     */         try {
/* 277 */           requiredStack = getRequiredStack(state);
/* 278 */         } catch (RuntimeException e) {
/* 279 */           BCLog.logger.warn("[silicon.facade] Disallowed state " + state + " after getRequiredStack(state) threw an exception!", e);
/*     */ 
/*     */           
/*     */           continue;
/*     */         } 
/*     */         
/* 285 */         usedStates.put(state, requiredStack);
/* 286 */         ItemStackKey stackKey = new ItemStackKey(requiredStack);
/* 287 */         Map<IProperty<?>, Comparable<?>> vars = varyingProperties.get(stackKey);
/* 288 */         if (vars == null) {
/* 289 */           vars = new HashMap<>((Map<? extends IProperty<?>, ? extends Comparable<?>>)state.func_177228_b());
/* 290 */           varyingProperties.put(stackKey, vars); continue;
/*     */         } 
/* 292 */         for (UnmodifiableIterator<Map.Entry<IProperty<?>, Comparable<?>>> unmodifiableIterator1 = state.func_177228_b().entrySet().iterator(); unmodifiableIterator1.hasNext(); ) { Map.Entry<IProperty<?>, Comparable<?>> entry = unmodifiableIterator1.next();
/* 293 */           IProperty<?> prop = entry.getKey();
/* 294 */           Comparable<?> value = entry.getValue();
/* 295 */           if (vars.get(prop) != value) {
/* 296 */             vars.put(prop, null);
/*     */           } }
/*     */          }
/*     */ 
/*     */       
/* 301 */       PacketBufferBC testingBuffer = PacketBufferBC.asPacketBufferBc(Unpooled.buffer());
/* 302 */       varyingProperties.forEach((key, vars) -> {
/*     */             if (DEBUG) {
/*     */               BCLog.logger.info("[silicon.facade]   pre-" + key + ":");
/*     */               vars.keySet().forEach(());
/*     */             } 
/*     */             vars.values().removeIf(Objects::nonNull);
/*     */             if (DEBUG && !vars.isEmpty()) {
/*     */               BCLog.logger.info("[silicon.facade]   " + key + ":");
/*     */               vars.keySet().forEach(());
/*     */             } 
/*     */           });
/* 313 */       for (Map.Entry<IBlockState, ItemStack> entry : usedStates.entrySet()) {
/* 314 */         IBlockState state = entry.getKey();
/* 315 */         ItemStack stack = entry.getValue();
/* 316 */         Map<IProperty<?>, Comparable<?>> vars = varyingProperties.get(new ItemStackKey(stack));
/*     */         try {
/* 318 */           ImmutableSet<IProperty<?>> varSet = ImmutableSet.copyOf(vars.keySet());
/* 319 */           FacadeBlockStateInfo info = new FacadeBlockStateInfo(state, stack, varSet);
/* 320 */           validFacadeStates.put(state, info);
/* 321 */           if (!info.requiredStack.func_190926_b()) {
/* 322 */             ItemStackKey stackKey = new ItemStackKey(info.requiredStack);
/* 323 */             ((List<FacadeBlockStateInfo>)stackFacades.computeIfAbsent(stackKey, k -> new ArrayList())).add(info);
/*     */           } 
/*     */ 
/*     */           
/* 327 */           FacadePhasedState phasedState = info.createPhased(null);
/* 328 */           NBTTagCompound nbt = phasedState.writeToNbt();
/* 329 */           FacadePhasedState read = FacadePhasedState.readFromNbt(nbt);
/* 330 */           if (read.stateInfo != info) {
/* 331 */             throw new IllegalStateException("Read (from NBT) state was different! (\n\t" + read.stateInfo + "\n !=\n\t" + info + "\n\tNBT = " + nbt + "\n)");
/*     */           }
/*     */           
/* 334 */           phasedState.writeToBuffer(testingBuffer);
/* 335 */           read = FacadePhasedState.readFromBuffer(testingBuffer);
/* 336 */           if (read.stateInfo != info) {
/* 337 */             throw new IllegalStateException("Read (from buffer) state was different! (\n\t" + read.stateInfo + "\n !=\n\t" + info + "\n)");
/*     */           }
/*     */           
/* 340 */           testingBuffer.clear();
/* 341 */           if (DEBUG) {
/* 342 */             BCLog.logger.info("[silicon.facade]   Added " + info);
/*     */           }
/* 344 */         } catch (Throwable t) {
/* 345 */           String msg = "Scanning facade states";
/* 346 */           msg = msg + "\n\tState = " + state;
/* 347 */           msg = msg + "\n\tBlock = " + safeToString(() -> state.func_177230_c().getRegistryName());
/* 348 */           msg = msg + "\n\tStack = " + stack;
/* 349 */           msg = msg + "\n\tvarying-properties: {";
/* 350 */           for (Map.Entry<IProperty<?>, Comparable<?>> varEntry : vars.entrySet()) {
/* 351 */             msg = msg + "\n\t\t" + varEntry.getKey() + " = " + varEntry.getValue();
/*     */           }
/* 353 */           msg = msg + "\n\t}";
/* 354 */           throw new IllegalStateException(msg.replace("\t", "    "), t);
/*     */         } 
/*     */       } 
/* 357 */     } catch (RuntimeException e) {
/* 358 */       if (e instanceof IllegalStateException)
/*     */       {
/* 360 */         throw e;
/*     */       }
/* 362 */       BCLog.logger.warn("[silicon.facade] Skipping " + block + " as something about it threw an exception! ", e);
/*     */     } 
/*     */   }
/*     */   
/*     */   private static <V extends Comparable<V>> boolean doesPropertyConform(IProperty<V> property) {
/*     */     try {
/* 368 */       property.func_185929_b("");
/* 369 */     } catch (AbstractMethodError error) {
/* 370 */       String message = "Invalid IProperty object detected!";
/* 371 */       message = message + "\n  Class = " + property.getClass();
/* 372 */       message = message + "\n  Method not overriden: IProperty.parseValue(String)";
/* 373 */       RuntimeException exception = new RuntimeException(message, error);
/* 374 */       if (BCLib.DEV || !"1.12.2".equals("1.12.2")) {
/* 375 */         throw exception;
/*     */       }
/* 377 */       BCLog.logger.error("[silicon.facade] Invalid property!", exception);
/*     */       
/* 379 */       return false;
/*     */     } 
/*     */     
/* 382 */     boolean allFine = true;
/* 383 */     for (Comparable comparable1 : property.func_177700_c()) {
/* 384 */       String name = property.func_177702_a(comparable1);
/* 385 */       Optional<V> optional = property.func_185929_b(name);
/* 386 */       Comparable comparable2 = (optional == null) ? null : (Comparable)optional.orNull();
/* 387 */       if (!Objects.equals(comparable1, comparable2)) {
/* 388 */         allFine = false;
/*     */ 
/*     */         
/* 391 */         String message = "Invalid property value detected!";
/* 392 */         message = message + "\n  Property class = " + property.getClass();
/* 393 */         message = message + "\n  Property = " + property;
/* 394 */         message = message + "\n  Possible Values = " + property.func_177700_c();
/* 395 */         message = message + "\n  Value Name = " + name;
/* 396 */         message = message + "\n  Value (original) = " + comparable1;
/* 397 */         message = message + "\n  Value (parsed) = " + comparable2;
/* 398 */         message = message + "\n  Value class (original) = " + ((comparable1 == null) ? null : (String)comparable1.getClass());
/* 399 */         message = message + "\n  Value class (parsed) = " + ((comparable2 == null) ? null : (String)comparable2.getClass());
/* 400 */         if (optional == null)
/*     */         {
/* 402 */           message = message + "\n  IProperty.parseValue() -> Null com.google.common.base.Optional!!";
/*     */         }
/* 404 */         message = message + "\n";
/*     */ 
/*     */ 
/*     */         
/* 408 */         RuntimeException exception = new RuntimeException(message);
/* 409 */         if (BCLib.DEV || !"1.12.2".equals("1.12.2")) {
/* 410 */           throw exception;
/*     */         }
/* 412 */         BCLog.logger.error("[silicon.facade] Invalid property!", exception);
/*     */       } 
/*     */     } 
/*     */     
/* 416 */     return allFine;
/*     */   }
/*     */   
/*     */   private static String safeToString(Callable<Object> callable) {
/*     */     try {
/* 421 */       return Objects.toString(callable.call());
/* 422 */     } catch (Throwable t) {
/* 423 */       return "~~ERROR~~" + t.getMessage();
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public Collection<? extends IFacadeState> getValidFacades() {
/* 431 */     return validFacadeStates.values();
/*     */   }
/*     */ 
/*     */   
/*     */   public IFacadePhasedState createPhasedState(IFacadeState state, EnumDyeColor activeColor) {
/* 436 */     return new FacadePhasedState((FacadeBlockStateInfo)state, activeColor);
/*     */   }
/*     */ 
/*     */   
/*     */   public IFacade createPhasedFacade(IFacadePhasedState[] states, boolean isHollow) {
/* 441 */     FacadePhasedState[] realStates = new FacadePhasedState[states.length];
/* 442 */     for (int i = 0; i < states.length; i++) {
/* 443 */       realStates[i] = (FacadePhasedState)states[i];
/*     */     }
/* 445 */     return new FacadeInstance(realStates, isHollow);
/*     */   }
/*     */ }


/* Location:              H:\jd-gui-windows-1.6.6\buildcraft-all-8.0.0.jar!\buildcraft\silicon\plug\FacadeStateManager.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */