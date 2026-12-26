package android.view;

import android.view.WindowInsets.Type.InsetsType;

public interface WindowInsetsController {
	int getSystemBarsAppearance();
	void setSystemBarsAppearance(int appearance, int mask);
	int getSystemBarsBehavior();
	void setSystemBarsBehavior(int behavior);
	void show(@InsetsType int types);
	void hide(@InsetsType int types);
}
