/*    */ package mods.immibis.core.impl.texslice;
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ 
/*    */ class SpritePosition2D
/*    */   implements SpritePosition
/*    */ {
/*    */   private int x;
/*    */   private int y;
/*    */   
/*    */   public SpritePosition2D(int x, int y) {
/* 30 */     this.x = x; this.y = y;
/*    */   }
/*    */   
/*    */   public int getX(int nSpritesX, int nSpritesY) {
/* 34 */     return this.x;
/*    */   }
/*    */   
/*    */   public int getY(int nSpritesX, int nSpritesY) {
/* 38 */     return this.y;
/*    */   }
/*    */ 
/*    */   
/*    */   public SpritePosition increment() {
/* 43 */     return new SpritePosition2D(this.x + 1, this.y);
/*    */   }
/*    */ }


/* Location:              H:\jd-gui-windows-1.6.6\immibis-core-59.1.4.jar!\mods\immibis\core\impl\texslice\SpritePosition2D.class
 * Java compiler version: 7 (51.0)
 * JD-Core Version:       1.1.3
 */