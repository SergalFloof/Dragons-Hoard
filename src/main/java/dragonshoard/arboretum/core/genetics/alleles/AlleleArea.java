package dragonshoard.arboretum.core.genetics.alleles;



import dragonshoard.arboretum.api.genetics.IAlleleArea;
import net.minecraft.core.Vec3i;

public class AlleleArea extends AlleleCategorized implements IAlleleArea {

	private final Vec3i area;

	public AlleleArea(String modId, String category, String name, Vec3i value, boolean isDominant) {
		super(modId, category, name, isDominant);
		this.area = value;
	}

	@Override
	public Vec3i getValue() {
		return area;
	}

	public Vec3i getArea() {
		return area;
	}
}
