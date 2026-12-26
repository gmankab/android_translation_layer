package android.graphics;

public class BitmapShader extends Shader {

	final Bitmap bitmap;
	private final TileMode tileX, tileY;

	public BitmapShader(Bitmap bitmap, TileMode tileX, TileMode tileY) {
		this.bitmap = bitmap;
		this.tileX = tileX;
		this.tileY = tileY;
	}

	public long getTextureForRect(float left, float top, float right, float bottom) {
		if (tileX != TileMode.REPEAT && (left < 0 || right > bitmap.getWidth()))
			return 0;
		if (tileY != TileMode.REPEAT && (top < 0 || bottom > bitmap.getHeight()))
			return 0;
		return bitmap.getTexture();
	}

	public void setLocalMatrix(Matrix matrix) {}
}
