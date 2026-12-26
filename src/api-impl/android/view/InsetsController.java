package android.view;

import android.view.WindowInsets.Type.InsetsType;

public class InsetsController implements WindowInsetsController {
	private int appearance;
	private int behavior = 1;

	public int getSystemBarsAppearance() {
		return appearance;
	}

	public void setSystemBarsAppearance(int appearance, int mask) {
		this.appearance = (this.appearance & ~mask) | (appearance & mask);
	}

	public int getSystemBarsBehavior() {
		return behavior;
	}

	public void setSystemBarsBehavior(int behavior) {
		this.behavior = behavior;
	}

	public void show(@InsetsType int types) {}
	public void hide(@InsetsType int types) {}
}
