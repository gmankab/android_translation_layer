package android.animation;

public class TimeAnimator extends ValueAnimator {
	public interface TimeListener {
		void onTimeUpdate(TimeAnimator animation, long totalTime, long deltaTime);
	}

	private TimeListener listener;
	private long previous;

	public void setTimeListener(TimeListener listener) {
		this.listener = listener;
	}

	@Override
	public void start() {
		previous = -1;
		super.start();
	}

	@Override
	boolean animateBasedOnTime(long currentTime) {
		long delta = previous < 0 ? 0 : currentTime - previous;
		previous = currentTime;
		if (listener != null)
			listener.onTimeUpdate(this, currentTime - mStartTime, delta);
		return false;
	}

	// TimeAnimator reports frame times without animating property values.
	@Override
	void initAnimation() {
		mInitialized = true;
	}

	@Override
	void animateValue(float fraction) {}
}
