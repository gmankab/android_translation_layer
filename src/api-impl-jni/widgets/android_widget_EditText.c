#include <gtk/gtk.h>
#include <math.h>

#include "../defines.h"
#include "../util.h"

#include "WrapperWidget.h"

#include "../generated_headers/android_widget_EditText.h"

// GTK expects standard UTF-8, including when an editor contains a country flag.
static char *editor_utf8(JNIEnv *env, jstring value)
{
	const jchar *chars = (*env)->GetStringChars(env, value, NULL);
	if (!chars)
		return NULL;
	char *text = g_utf16_to_utf8(chars, (*env)->GetStringLength(env, value), NULL, NULL, NULL);
	(*env)->ReleaseStringChars(env, value, chars);
	return text;
}

static jstring editor_string(JNIEnv *env, const char *text)
{
	if (!text)
		return NULL;
	glong length;
	g_autofree gunichar2 *chars = g_utf8_to_utf16(text, -1, NULL, &length, NULL);
	return chars ? (*env)->NewString(env, chars, length) : NULL;
}

static void focus_changed(GtkEventControllerFocus *controller, GParamSpec *spec, WrapperWidget *wrapper)
{
	JNIEnv *env = get_jni_env();
	jobject view = (*env)->NewLocalRef(env, wrapper->jobj);
	if (!view)
		return;
	J__View__dispatchFocusChange(env, view, gtk_event_controller_focus_contains_focus(controller));
	(*env)->DeleteLocalRef(env, view);
	if ((*env)->ExceptionCheck(env))
		(*env)->ExceptionDescribe(env);
}

static void changed_cb(GtkEditable *self)
{
	WrapperWidget *wrapper = WRAPPER_WIDGET(gtk_widget_get_parent(GTK_WIDGET(self)));
	JNIEnv *env = get_jni_env();

	jstring text = editor_string(env, gtk_editable_get_text(self));
	if (!text)
		return;
	jsize length = (*env)->GetStringLength(env, text);
	jobject text_obj = J_new__SpannableStringBuilder(env, text);
	if (text_obj)
		J__TextView__onTextChanged(env, wrapper->jobj, text_obj, 0, 0, length);
	(*env)->DeleteLocalRef(env, text_obj);
	(*env)->DeleteLocalRef(env, text);
	if ((*env)->ExceptionCheck(env))
		(*env)->ExceptionDescribe(env);
}

static void on_activate(GtkText *gtk_text)
{
	WrapperWidget *wrapper = WRAPPER_WIDGET(gtk_widget_get_parent(GTK_WIDGET(gtk_text)));
	JNIEnv *env = get_jni_env();

	J__TextView__onEditorAction(env, wrapper->jobj, 0);
	if ((*env)->ExceptionCheck(env))
		(*env)->ExceptionDescribe(env);
}

JNIEXPORT jlong JNICALL Java_android_widget_EditText_native_1constructor(JNIEnv *env, jobject this, jobject context, jobject attrs)
{
	GtkWidget *wrapper = g_object_ref(wrapper_widget_new());
	GtkWidget *gtk_text = gtk_text_new();
	wrapper_widget_set_child(WRAPPER_WIDGET(wrapper), gtk_text);
	wrapper_widget_set_jobject(WRAPPER_WIDGET(wrapper), env, this);
	wrapper_widget_register_invalidation_listener(WRAPPER_WIDGET(wrapper));
	GtkEventController *focus = gtk_event_controller_focus_new();
	g_signal_connect_object(focus, "notify::contains-focus", G_CALLBACK(focus_changed), wrapper, 0);
	gtk_widget_add_controller(gtk_text, focus);
	g_signal_connect(gtk_text, "changed", G_CALLBACK(changed_cb), NULL);
	g_signal_connect(gtk_text, "activate", G_CALLBACK(on_activate), NULL);
	return _INTPTR(gtk_text);
}

JNIEXPORT jboolean JNICALL Java_android_widget_EditText_nativeReceivesTouch(JNIEnv *env, jclass cls, jlong widget_ptr, jfloat x, jfloat y)
{
	GtkWidget *widget = GTK_WIDGET(_PTR(widget_ptr));
	GtkWidget *root = GTK_WIDGET(gtk_widget_get_root(widget));
	graphene_point_t point;
	if (!root || !gtk_widget_compute_point(widget, root, &GRAPHENE_POINT_INIT(x, y), &point))
		return FALSE;
	GtkWidget *target = gtk_widget_pick(root, point.x, point.y, GTK_PICK_DEFAULT);
	return target && (target == widget || gtk_widget_is_ancestor(target, widget));
}

JNIEXPORT void JNICALL Java_android_widget_EditText_nativePlaceCursor(JNIEnv *env, jclass cls, jlong widget_ptr, jfloat x)
{
	GtkText *text = GTK_TEXT(_PTR(widget_ptr));
	int length = gtk_entry_buffer_get_length(gtk_text_get_buffer(text));
	float nearest = G_MAXFLOAT;
	int position = 0;
	for (int i = 0; i <= length; i++) {
		graphene_rect_t cursor;
		gtk_text_compute_cursor_extents(text, i, &cursor, NULL);
		float distance = fabsf(cursor.origin.x - x);
		if (distance < nearest) {
			nearest = distance;
			position = i;
		}
	}
	gtk_editable_set_position(GTK_EDITABLE(text), position);
}

JNIEXPORT jstring JNICALL Java_android_widget_EditText_native_1getText(JNIEnv *env, jobject this, jlong widget_ptr)
{
	GtkText *gtk_text = GTK_TEXT(_PTR(widget_ptr));
	const char *text = gtk_entry_buffer_get_text(gtk_text_get_buffer(gtk_text));
	return editor_string(env, text);
}

JNIEXPORT void JNICALL Java_android_widget_EditText_native_1setText(JNIEnv *env, jobject this, jlong widget_ptr, jstring text_jstr)
{
	g_autofree char *text = editor_utf8(env, text_jstr);
	if (text)
		gtk_entry_buffer_set_text(gtk_text_get_buffer(GTK_TEXT(_PTR(widget_ptr))), text, -1);
}

JNIEXPORT void JNICALL Java_android_widget_EditText_native_1setHint(JNIEnv *env, jobject this, jlong widget_ptr, jstring text_jstr)
{
	g_autofree char *text = editor_utf8(env, text_jstr);
	gtk_text_set_placeholder_text(GTK_TEXT(_PTR(widget_ptr)), text);
}

JNIEXPORT jstring JNICALL Java_android_widget_EditText_native_1getHint(JNIEnv *env, jobject this, jlong widget_ptr)
{
	GtkText *gtk_text = GTK_TEXT(_PTR(widget_ptr));
	const char *text = gtk_text_get_placeholder_text(gtk_text);
	return editor_string(env, text);
}
