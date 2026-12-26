#include <jni.h>
#include <stdbool.h>

void activity_start(JNIEnv *env, jobject activity_object);
void activity_window_ready(void);
void activity_close_all(void);
void current_activity_back_pressed(bool allow_root_fallback);
