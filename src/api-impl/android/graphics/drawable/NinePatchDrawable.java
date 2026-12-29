package android.graphics.drawable;

import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.ColorFilter;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.Rect;

public class NinePatchDrawable extends Drawable {
	private PorterDuffColorFilter tint;
	private ColorFilter colorFilter;

	public NinePatchDrawable(Resources res, Bitmap bitmap, byte[] data, Rect padding, String name) {
		if (bitmap != null && data != null)
			setPaintable(nativeCreate(data, bitmap.getTexture()));
	}

	NinePatchDrawable(String path) {
		setPaintable(nativeCreate(path));
	}

	@Override
	public void setTint(int tint) {
		this.tint = new PorterDuffColorFilter(tint, PorterDuff.Mode.SRC_IN);
		updateTint();
	}

	@Override
	public void setColorFilter(ColorFilter filter) {
		colorFilter = filter;
		updateTint();
	}

	@Override
	public ColorFilter getColorFilter() {
		return colorFilter;
	}

	@Override
	public void clearColorFilter() {
		setColorFilter(null);
	}

	private void updateTint() {
		if (paintable == 0)
			return;
		PorterDuffColorFilter filter = colorFilter instanceof PorterDuffColorFilter ? (PorterDuffColorFilter)colorFilter : tint;
		boolean multiply = filter != null && filter.getMode() == PorterDuff.Mode.MULTIPLY;
		boolean enabled = multiply || (filter != null && filter.getMode() == PorterDuff.Mode.SRC_IN);
		if (nativeSetTint(paintable, enabled ? filter.getColor() : 0, enabled, multiply))
			invalidateSelf();
	}

	private native long nativeCreate(byte[] data, long texture);
	private native long nativeCreate(String path);
	private native boolean nativeSetTint(long paintable, int tint, boolean enabled, boolean multiply);
}
