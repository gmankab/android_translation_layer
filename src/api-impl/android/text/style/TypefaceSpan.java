package android.text.style;

import android.graphics.Typeface;

public class TypefaceSpan extends MetricAffectingSpan {
	private final String family;
	private final Typeface typeface;

	public TypefaceSpan(String family) {
		this.family = family;
		this.typeface = null;
	}

	public TypefaceSpan(Typeface typeface) {
		this.family = null;
		this.typeface = typeface;
	}

	public String getFamily() {
		return family;
	}

	public Typeface getTypeface() {
		return typeface;
	}
}
