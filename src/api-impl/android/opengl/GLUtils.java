package android.opengl;
import android.graphics.Bitmap;

public class GLUtils {
	public static void texImage2D(int target, int level, Bitmap bitmap, int border) {
		if (bitmap.getConfig() == Bitmap.Config.ARGB_8888) {
			java.nio.ByteBuffer pixels = java.nio.ByteBuffer.allocateDirect(bitmap.getByteCount());
			bitmap.copyPixelsToBuffer(pixels);
			pixels.rewind();
			GLES20.glTexImage2D(target, level, GLES20.GL_RGBA, bitmap.getWidth(), bitmap.getHeight(),
			                   border, GLES20.GL_RGBA, GLES20.GL_UNSIGNED_BYTE, pixels);
			return;
		}
		if (native_texImage2D(target, level, -1, bitmap, -1, border) != 0) {
			throw new IllegalArgumentException("invalid Bitmap format");
		}
	}

	private static native int native_texImage2D(int target, int level, int internalformat,
	                                            Bitmap bitmap, int type, int border);
}
