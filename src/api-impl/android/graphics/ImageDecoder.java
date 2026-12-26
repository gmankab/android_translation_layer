package android.graphics;

import android.content.ContentResolver;
import android.content.res.AssetManager;
import android.net.Uri;
import android.util.Size;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;

public final class ImageDecoder {
	public static final int ALLOCATOR_DEFAULT = 0;
	public static final int ALLOCATOR_SOFTWARE = 1;

	public abstract static class Source {
		abstract InputStream open() throws IOException;
	}

	public static Source createSource(AssetManager assets, String fileName) {
		return new Source() {
			InputStream open() throws IOException {
				return assets.open(fileName);
			}
		};
	}

	public static Source createSource(File file) {
		return new Source() {
			InputStream open() throws IOException {
				return new FileInputStream(file);
			}
		};
	}

	public static Source createSource(ContentResolver resolver, Uri uri) {
		return new Source() {
			InputStream open() throws IOException {
				return resolver.openInputStream(uri);
			}
		};
	}

	public static final class ImageInfo {
		private final Size size;

		private ImageInfo(Bitmap bitmap) {
			size = new Size(bitmap.getWidth(), bitmap.getHeight());
		}

		public Size getSize() {
			return size;
		}
	}

	public interface OnHeaderDecodedListener {
		void onHeaderDecoded(ImageDecoder decoder, ImageInfo info, Source source);
	}

	private final ImageInfo info;
	private int width, height;
	private Rect crop;
	private boolean mutable;
	private boolean unpremultiplied;
	private PostProcessor postProcessor;

	private ImageDecoder(Bitmap bitmap) {
		info = new ImageInfo(bitmap);
		width = bitmap.getWidth();
		height = bitmap.getHeight();
	}

	public void setAllocator(int allocator) {
		if (allocator != ALLOCATOR_DEFAULT && allocator != ALLOCATOR_SOFTWARE)
			throw new IllegalArgumentException("Unsupported bitmap allocator");
	}

	public void setMutableRequired(boolean mutable) {
		this.mutable = mutable;
	}

	public void setUnpremultipliedRequired(boolean required) {
		unpremultiplied = required;
	}

	public void setPostProcessor(PostProcessor postProcessor) {
		this.postProcessor = postProcessor;
	}

	public void setTargetSize(int width, int height) {
		if (width <= 0 || height <= 0)
			throw new IllegalArgumentException("Invalid image dimensions");
		this.width = width;
		this.height = height;
	}

	public void setTargetSampleSize(int sampleSize) {
		if (sampleSize <= 0)
			throw new IllegalArgumentException("Invalid sample size");
		setTargetSize(Math.max(1, info.size.getWidth() / sampleSize), Math.max(1, info.size.getHeight() / sampleSize));
	}

	public void setCrop(Rect crop) {
		this.crop = crop == null ? null : new Rect(crop);
	}

	public static Bitmap decodeBitmap(Source source) throws IOException {
		return decodeBitmap(source, null);
	}

	public static Bitmap decodeBitmap(Source source, OnHeaderDecodedListener listener) throws IOException {
		Bitmap bitmap;
		try (InputStream input = source.open()) {
			bitmap = BitmapFactory.decodeStream(input);
		}
		if (bitmap == null)
			throw new IOException("Could not decode image");
		ImageDecoder decoder = new ImageDecoder(bitmap);
		try {
			if (listener != null)
				listener.onHeaderDecoded(decoder, decoder.info, source);
			return decoder.finish(bitmap);
		} catch (RuntimeException | Error e) {
			bitmap.recycle();
			throw e;
		}
	}

	private Bitmap finish(Bitmap bitmap) {
		if (crop != null && (crop.isEmpty() || crop.left < 0 || crop.top < 0 ||
				crop.right > width || crop.bottom > height))
			throw new IllegalStateException("Crop lies outside the target image");
		if (width != bitmap.getWidth() || height != bitmap.getHeight() || crop != null) {
			int left = crop == null ? 0 : crop.left;
			int top = crop == null ? 0 : crop.top;
			Bitmap target = Bitmap.createBitmap(crop == null ? width : crop.width(),
					crop == null ? height : crop.height(), bitmap.getConfig());
			Rect dst = new Rect(-left, -top, width - left, height - top);
			new Canvas(target).drawBitmap(bitmap, null, dst, null);
			bitmap.transferFrom(target);
		}
		if (postProcessor != null) {
			int format = postProcessor.onPostProcess(new Canvas(bitmap));
			if (format == PixelFormat.OPAQUE || format == PixelFormat.TRANSLUCENT)
				bitmap.setHasAlpha(format == PixelFormat.TRANSLUCENT);
			else if (format != PixelFormat.UNKNOWN)
				throw new IllegalArgumentException("Invalid post-processor pixel format");
		}
		bitmap.setPremultiplied(!unpremultiplied);
		bitmap.mutable = mutable;
		return bitmap;
	}
}
