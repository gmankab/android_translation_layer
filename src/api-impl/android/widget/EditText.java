package android.widget;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.text.Editable;
import android.text.SpannableStringBuilder;
import android.util.AttributeSet;
import android.view.MotionEvent;

public class EditText extends TextView {
	public EditText(Context context) {
		super(context);
	}

	public EditText(Context context, AttributeSet attrs) {
		super(context, attrs);
	}

	public EditText(Context context, AttributeSet attrs, int defStyle, int defStyleRes) {
		super(context, attrs, defStyle, defStyleRes);
	}

	@Override
	protected native long native_constructor(Context context, AttributeSet attrs);
	protected native String native_getText(long widget);
	protected native void native_setText(long widget, String text);
	protected native void native_setHint(long widget, CharSequence s);
	protected native CharSequence native_getHint(long widget); // gtk_entry_set_placeholder_text

	private static native boolean nativeReceivesTouch(long widget, float x, float y);
	private static native void nativePlaceCursor(long widget, float x);
	private boolean handleTap;

	@Override
	public boolean onTouchEvent(MotionEvent event) {
		// Android can pick this editor through an overlay that intercepts the
		// corresponding GTK event. Keep direct GTK gestures for selection.
		int action = event.getActionMasked();
		if (action == MotionEvent.ACTION_DOWN)
			handleTap = !nativeReceivesTouch(widget, event.getX(), event.getY());
		if (!handleTap)
			return native_gtkEventPropagation();
		if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
			handleTap = false;
			if (action == MotionEvent.ACTION_UP && event.getX() >= 0 && event.getX() < getWidth()
					&& event.getY() >= 0 && event.getY() < getHeight() && requestFocusFromTouch()) {
				nativePlaceCursor(widget, event.getX());
				performClick();
			}
		}
		return true;
	}

	public Editable getText() {
		return new SpannableStringBuilder(native_getText(widget));
	}

	public Editable getEditableText() {
		return new SpannableStringBuilder(native_getText(widget));
	}

	@Override
	public void setText(CharSequence text) {
		native_setText(widget, text == null ? "" : text.toString());
	}

	@Override
	public void setCompoundDrawables(Drawable left, Drawable top, Drawable right, Drawable bottom) {}

	@Override
	public void setHint(CharSequence s) {
		native_setHint(widget, s == null ? "" : s.toString());
	}

	@Override
	public CharSequence getHint() {
		return native_getHint(widget);
	}

	public void selectAll() {}
}
