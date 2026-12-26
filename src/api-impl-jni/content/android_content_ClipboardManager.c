#include <gtk/gtk.h>

#include "../defines.h"
#include "../util.h"

#include "../generated_headers/android_content_ClipboardManager.h"

static char *clipboard_text(JNIEnv *env, jstring value)
{
	if (!value)
		return NULL;
	const jchar *chars = (*env)->GetStringChars(env, value, NULL);
	if (!chars)
		return NULL;
	char *text = g_utf16_to_utf8(chars, (*env)->GetStringLength(env, value), NULL, NULL, NULL);
	(*env)->ReleaseStringChars(env, value, chars);
	return text;
}

JNIEXPORT void JNICALL Java_android_content_ClipboardManager_native_1set_1clipboard(JNIEnv *env, jclass class, jstring text_jstring, jstring html_jstring)
{
	g_autofree char *text = clipboard_text(env, text_jstring);
	if (!text)
		return;
	GdkClipboard *clipboard = gdk_display_get_clipboard(gdk_display_get_default());
	char *html = clipboard_text(env, html_jstring);
	if (!html) {
		gdk_clipboard_set_text(clipboard, text);
		return;
	}

	g_autoptr(GBytes) bytes = g_bytes_new_take(html, strlen(html));
	GdkContentProvider *formats[] = {
		gdk_content_provider_new_typed(G_TYPE_STRING, text),
		gdk_content_provider_new_for_bytes("text/html", bytes),
	};
	g_autoptr(GdkContentProvider) provider = gdk_content_provider_new_union(formats, G_N_ELEMENTS(formats));
	gdk_clipboard_set_content(clipboard, provider);
}
