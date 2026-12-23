package android.graphics.drawable;

public class PaintDrawable extends ShapeDrawable {
	public PaintDrawable() {}

	public PaintDrawable(int color) {
		getPaint().setColor(color);
	}
}
