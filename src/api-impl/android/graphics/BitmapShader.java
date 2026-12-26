package android.graphics;

public class BitmapShader extends Shader {

	final Bitmap bitmap;
	private final TileMode tileX, tileY;
	private Matrix localMatrix;

	public BitmapShader(Bitmap bitmap, TileMode tileX, TileMode tileY) {
		this.bitmap = bitmap;
		this.tileX = tileX;
		this.tileY = tileY;
	}

	@Override
	public void setLocalMatrix(Matrix matrix) {
		if (matrix == null || matrix.isIdentity()) {
			localMatrix = null;
		} else {
			// Image receivers reuse their layout matrix after assigning the shader.
			if (localMatrix == null)
				localMatrix = new Matrix();
			localMatrix.set(matrix);
		}
	}

	public long getNativeMatrix() {
		return localMatrix == null ? 0 : localMatrix.native_instance;
	}

	public long getTexture() {
		return bitmap.isRecycled() ? 0 : bitmap.getTexture();
	}

	public boolean repeatX() { return tileX == TileMode.REPEAT; }
	public boolean repeatY() { return tileY == TileMode.REPEAT; }
}
