/*    */ package mods.immibis.core.impl.texslice;
/*    */ 
/*    */ 
/*    */ 
/*    */ class SpritePosition1D
/*    */   implements SpritePosition
/*    */ {
/*    */   private int n;
/*    */   
/*    */   public SpritePosition1D(int n) {
/* 11 */     this.n = n;
/*    */   }
/*    */   
/*    */   public int getX(int nSpritesX, int nSpritesY) {
/* 15 */     return this.n % nSpritesX;
/*    */   }
/*    */   
/*    */   public int getY(int nSpritesX, int nSpritesY) {
/* 19 */     return this.n / nSpritesX;
/*    */   }
/*    */ 
/*    */   
/*    */   public SpritePosition increment() {
/* 24 */     return new SpritePosition1D(this.n + 1);
/*    */   }
/*    */ }


/* Location:              H:\jd-gui-windows-1.6.6\immibis-core-59.1.4.jar!\mods\immibis\core\impl\texslice\SpritePosition1D.class
 * Java compiler version: 7 (51.0)
 * JD-Core Version:       1.1.3
 */