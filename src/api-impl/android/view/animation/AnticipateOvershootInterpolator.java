package android.view.animation;

public class AnticipateOvershootInterpolator extends BaseInterpolator {
	private final OvershootInterpolator overshoot;

	public AnticipateOvershootInterpolator() {
		this(2f);
	}

	public AnticipateOvershootInterpolator(float tension) {
		this(tension, 1.5f);
	}

	public AnticipateOvershootInterpolator(float tension, float extraTension) {
		overshoot = new OvershootInterpolator(tension * extraTension);
	}

	@Override
	public float getInterpolation(float t) {
		if (t < 0.5f)
			return (1f - overshoot.getInterpolation(1f - 2f * t)) / 2f;
		return (1f + overshoot.getInterpolation(2f * t - 1f)) / 2f;
	}
}
