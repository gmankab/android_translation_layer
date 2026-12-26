package android.graphics;

public class LinearGradient extends Shader {

	final float x0, y0, x1, y1;
	final int[] colors;
	final float[] positions;
	final boolean repeat;

	public LinearGradient(float x0, float y0, float x1, float y1, int[] colors, float[] positions, TileMode mode) {
		int count = colors.length;
		if (count < 2 || (positions != null && positions.length != count))
			throw new IllegalArgumentException("Expected at least two colors and one position per color");
		boolean mirror = mode == TileMode.MIRROR;
		this.x0 = x0;
		this.y0 = y0;
		this.x1 = mirror ? 2 * x1 - x0 : x1;
		this.y1 = mirror ? 2 * y1 - y0 : y1;
		repeat = mode != TileMode.CLAMP;
		int size = mirror ? 2 * count : count;
		this.colors = new int[size];
		this.positions = new float[size];
		float offset = 0;
		for (int i = 0; i < count; i++) {
			offset = positions == null ? (float)i / (count - 1) : Math.max(offset, Math.min(1, positions[i]));
			this.colors[i] = colors[i];
			this.positions[i] = mirror ? offset / 2 : offset;
			if (mirror) {
				this.colors[size - 1 - i] = colors[i];
				this.positions[size - 1 - i] = 1 - this.positions[i];
			}
		}
	}

	public LinearGradient(float x0, float y0, float x1, float y1, long[] colors, float[] positions, TileMode tile) {
		this(x0, y0, x1, y1, unpackSrgb(colors), positions, tile);
	}

	private static int[] unpackSrgb(long[] colors) {
		int[] result = new int[colors.length];
		for (int i = 0; i < result.length; i++)
			result[i] = (int)(colors[i] >>> 32);
		return result;
	}

	public LinearGradient(float x0, float y0, float x1, float y1, int color0, int color1, TileMode tile) {
		this(x0, y0, x1, y1, new int[]{color0, color1}, null, tile);
	}
}
