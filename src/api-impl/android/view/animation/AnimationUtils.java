package android.view.animation;

import android.content.Context;
import android.os.SystemClock;

public class AnimationUtils {
	public static Animation loadAnimation(Context context, int dummy) { return new Animation(); }

	public static long currentAnimationTimeMillis() {
		return SystemClock.uptimeMillis();
	}

	public static Interpolator loadInterpolator(Context context, int dummy) {
		return null;
	}
}
