#include <gtk/gtk.h>

#include "../defines.h"
#include "../util.h"
#include "../generated_headers/android_view_Choreographer.h"

extern GtkWidget *window;

static gboolean dispatch_frame(GtkWidget *widget, GdkFrameClock *clock, gpointer data)
{
	JNIEnv *env = get_jni_env();
	J__Choreographer__dispatchVsync(env, gdk_frame_clock_get_frame_time(clock) * 1000);
	return G_SOURCE_REMOVE;
}

JNIEXPORT jboolean JNICALL Java_android_view_Choreographer_nativeScheduleFrame(JNIEnv *env, jclass clazz)
{
	if (!window || !gtk_widget_get_mapped(window))
		return JNI_FALSE;

	gtk_widget_add_tick_callback(window, dispatch_frame, NULL, NULL);
	return JNI_TRUE;
}
