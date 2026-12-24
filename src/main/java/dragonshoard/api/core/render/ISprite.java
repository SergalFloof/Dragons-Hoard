package dragonshoard.api.core.render;

public interface ISprite {
  void bindTexture();
  
  double getInterpU(double paramDouble);
  
  double getInterpV(double paramDouble);
}
