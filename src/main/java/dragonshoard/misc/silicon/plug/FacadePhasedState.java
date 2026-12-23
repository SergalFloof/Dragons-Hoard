/*     */ package buildcraft.silicon.plug;
/*     */ 
/*     */ import buildcraft.api.facades.IFacadePhasedState;
/*     */ import buildcraft.api.facades.IFacadeState;
/*     */ import buildcraft.lib.misc.MessageUtil;
/*     */ import buildcraft.lib.misc.NBTUtilBC;
/*     */ import buildcraft.lib.net.PacketBufferBC;
/*     */ import io.netty.buffer.ByteBuf;
/*     */ import javax.annotation.Nullable;
/*     */ import net.minecraft.block.state.BlockFaceShape;
/*     */ import net.minecraft.block.state.IBlockState;
/*     */ import net.minecraft.item.EnumDyeColor;
/*     */ import net.minecraft.nbt.NBTBase;
/*     */ import net.minecraft.nbt.NBTTagCompound;
/*     */ import net.minecraft.nbt.NBTUtil;
/*     */ import net.minecraft.network.PacketBuffer;
/*     */ import net.minecraft.util.EnumFacing;
/*     */ 
/*     */ public class FacadePhasedState
/*     */   implements IFacadePhasedState {
/*     */   public final FacadeBlockStateInfo stateInfo;
/*     */   @Nullable
/*     */   public final EnumDyeColor activeColour;
/*     */   
/*     */   public FacadePhasedState(FacadeBlockStateInfo stateInfo, EnumDyeColor activeColour) {
/*  26 */     this.stateInfo = stateInfo;
/*  27 */     this.activeColour = activeColour;
/*     */   }
/*     */   
/*     */   public static FacadePhasedState readFromNbt(NBTTagCompound nbt) {
/*  31 */     FacadeBlockStateInfo stateInfo = FacadeStateManager.defaultState;
/*  32 */     if (nbt.func_74764_b("state")) {
/*     */       try {
/*  34 */         IBlockState blockState = NBTUtil.func_190008_d(nbt.func_74775_l("state"));
/*  35 */         stateInfo = FacadeStateManager.validFacadeStates.get(blockState);
/*  36 */         if (stateInfo == null) {
/*  37 */           stateInfo = FacadeStateManager.defaultState;
/*     */         }
/*  39 */       } catch (Throwable t) {
/*  40 */         throw new RuntimeException("Failed badly when reading a facade state!", t);
/*     */       } 
/*     */     }
/*  43 */     EnumDyeColor colour = (EnumDyeColor)NBTUtilBC.readEnum(nbt.func_74781_a("activeColour"), EnumDyeColor.class);
/*  44 */     return new FacadePhasedState(stateInfo, colour);
/*     */   }
/*     */   
/*     */   public NBTTagCompound writeToNbt() {
/*  48 */     NBTTagCompound nbt = new NBTTagCompound();
/*     */     try {
/*  50 */       nbt.func_74782_a("state", (NBTBase)NBTUtil.func_190009_a(new NBTTagCompound(), this.stateInfo.state));
/*  51 */     } catch (Throwable t) {
/*  52 */       throw new IllegalStateException("Writing facade block state\n\tState = " + this.stateInfo + "\n\tBlock = " + this.stateInfo.state
/*     */           
/*  54 */           .func_177230_c() + "\n\tBlock Class = " + this.stateInfo.state
/*  55 */           .func_177230_c().getClass(), t);
/*     */     } 
/*  57 */     if (this.activeColour != null) {
/*  58 */       nbt.func_74782_a("activeColour", NBTUtilBC.writeEnum((Enum)this.activeColour));
/*     */     }
/*  60 */     return nbt;
/*     */   }
/*     */   
/*     */   public static FacadePhasedState readFromBuffer(PacketBufferBC buf) {
/*  64 */     IBlockState state = MessageUtil.readBlockState((PacketBuffer)buf);
/*  65 */     EnumDyeColor colour = (EnumDyeColor)MessageUtil.readEnumOrNull((ByteBuf)buf, EnumDyeColor.class);
/*  66 */     FacadeBlockStateInfo info = FacadeStateManager.validFacadeStates.get(state);
/*  67 */     if (info == null) {
/*  68 */       info = FacadeStateManager.defaultState;
/*     */     }
/*  70 */     return new FacadePhasedState(info, colour);
/*     */   }
/*     */   
/*     */   public void writeToBuffer(PacketBufferBC buf) {
/*     */     try {
/*  75 */       MessageUtil.writeBlockState((PacketBuffer)buf, this.stateInfo.state);
/*  76 */     } catch (Throwable t) {
/*  77 */       throw new IllegalStateException("Writing facade block state\n\tState = " + this.stateInfo.state, t);
/*     */     } 
/*  79 */     MessageUtil.writeEnumOrNull((ByteBuf)buf, (Enum)this.activeColour);
/*     */   }
/*     */   
/*     */   public FacadePhasedState withColour(EnumDyeColor colour) {
/*  83 */     return new FacadePhasedState(this.stateInfo, colour);
/*     */   }
/*     */   
/*     */   public boolean isSideSolid(EnumFacing side) {
/*  87 */     return this.stateInfo.isSideSolid[side.ordinal()];
/*     */   }
/*     */   
/*     */   public BlockFaceShape getBlockFaceShape(EnumFacing side) {
/*  91 */     return this.stateInfo.blockFaceShape[side.ordinal()];
/*     */   }
/*     */ 
/*     */   
/*     */   public String toString() {
/*  96 */     return ((this.activeColour == null) ? "" : (this.activeColour + " ")) + getState();
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public IFacadeState getState() {
/* 103 */     return this.stateInfo;
/*     */   }
/*     */ 
/*     */   
/*     */   public EnumDyeColor getActiveColor() {
/* 108 */     return this.activeColour;
/*     */   }
/*     */ }


/* Location:              H:\jd-gui-windows-1.6.6\buildcraft-all-8.0.0.jar!\buildcraft\silicon\plug\FacadePhasedState.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */