#include <gtk/gtk.h>

#include "../defines.h"
#include "../util.h"

#include "WrapperWidget.h"

#include "../generated_headers/android_widget_TextView.h"

static GtkLabel *box_get_label(JNIEnv *env, GtkWidget *box)
{
	GtkWidget *label = gtk_widget_get_last_child(GTK_WIDGET(box));
	if (!GTK_IS_LABEL(label))
		label = gtk_widget_get_prev_sibling(label);
	return GTK_LABEL(label);
}

JNIEXPORT jlong JNICALL Java_android_widget_TextView_native_1constructor(JNIEnv *env, jobject this, jobject context, jobject attrs)
{
	const char *text = attribute_set_get_string(env, attrs, "text", NULL);

	//	_SET_OBJ_FIELD(this, "text", "Ljava/lang/String;", _JSTRING(text)); //TODO: sadly this might be needed, but it's not atm

	GtkWidget *wrapper = g_object_ref(wrapper_widget_new());
	GtkWidget *box = gtk_box_new(GTK_ORIENTATION_HORIZONTAL, 0);
	GtkWidget *label = gtk_label_new(text);
	gtk_label_set_wrap(GTK_LABEL(label), TRUE);
	gtk_label_set_xalign(GTK_LABEL(label), 0.f);
	gtk_label_set_yalign(GTK_LABEL(label), 0.f);
	gtk_widget_set_hexpand(label, TRUE);
	gtk_box_append(GTK_BOX(box), label);
	wrapper_widget_set_child(WRAPPER_WIDGET(wrapper), box);
	wrapper_widget_set_jobject(WRAPPER_WIDGET(wrapper), env, this);

	PangoAttrList *pango_attrs = pango_attr_list_new();
	pango_attr_list_insert(pango_attrs, pango_attr_font_features_new("tnum"));
	gtk_label_set_attributes(GTK_LABEL(label), pango_attrs);
	pango_attr_list_unref(pango_attrs);

	return _INTPTR(box);
}

JNIEXPORT void JNICALL Java_android_widget_TextView_native_1setText(JNIEnv *env, jobject this, jobject charseq)
{
	const char *text = charseq ? (*env)->GetStringUTFChars(env, charseq, NULL) : NULL;
	atl_safe_gtk_label_set_text(box_get_label(env, _PTR(_GET_LONG_FIELD(this, "widget"))), text ?: "");
	if (text)
		(*env)->ReleaseStringUTFChars(env, charseq, text);
}

/* we kinda need per-widget css */
#pragma GCC diagnostic push
#pragma GCC diagnostic ignored "-Wdeprecated-declarations"
JNIEXPORT void JNICALL Java_android_widget_TextView_native_1setTextColor(JNIEnv *env, jobject this, jint color)
{
	GtkWidget *widget = GTK_WIDGET(_PTR(_GET_LONG_FIELD(this, "widget")));

	GtkStyleContext *style_context = gtk_widget_get_style_context(widget);

	GtkCssProvider *old_provider = g_object_get_data(G_OBJECT(widget), "color_style_provider");
	if (old_provider)
		gtk_style_context_remove_provider(style_context, GTK_STYLE_PROVIDER(old_provider));

	GtkCssProvider *css_provider = gtk_css_provider_new();

	char *css_string = g_markup_printf_escaped("* { color: #%06x%02x; }", color & 0xFFFFFF, (color >> 24) & 0xFF);
	gtk_css_provider_load_from_string(css_provider, css_string);
	g_free(css_string);

	gtk_style_context_add_provider(style_context, GTK_STYLE_PROVIDER(css_provider), GTK_STYLE_PROVIDER_PRIORITY_APPLICATION);
	g_object_set_data(G_OBJECT(widget), "color_style_provider", css_provider);
}
#pragma GCC diagnostic pop

JNIEXPORT void JNICALL Java_android_widget_TextView_native_1setAlignment(JNIEnv *env, jclass cls, jlong widget, jfloat x, jfloat y)
{
	GtkWidget *box = _PTR(widget);
	if (!GTK_IS_BOX(box))
		return;
	GtkLabel *label = box_get_label(env, box);
	gtk_label_set_xalign(label, x);
	gtk_label_set_yalign(label, y);
	gtk_label_set_justify(label, x == .5f ? GTK_JUSTIFY_CENTER : x == 1.f ? GTK_JUSTIFY_RIGHT : GTK_JUSTIFY_LEFT);
}

JNIEXPORT void JNICALL Java_android_widget_TextView_native_1applyLabelStyle(JNIEnv *env, jclass cls, jlong widget, jobject layout)
{
	GtkWidget *box = _PTR(widget);
	if (!GTK_IS_BOX(box))
		return;
	GtkLabel *label = box_get_label(env, box);
	PangoLayout *source = gtk_label_get_layout(label);
	PangoLayout *target = _PTR(_GET_LONG_FIELD(layout, "layout"));
	// Use the same font, size attributes and wrapping as the visible GTK label.
	pango_layout_set_font_description(target, pango_context_get_font_description(pango_layout_get_context(source)));
	pango_layout_set_attributes(target, pango_layout_get_attributes(source));
	pango_layout_set_wrap(target, pango_layout_get_wrap(source));
}

JNIEXPORT jfloat JNICALL Java_android_widget_TextView_native_1defaultTextSize(JNIEnv *env, jclass cls, jlong widget)
{
	PangoContext *context = gtk_widget_get_pango_context(GTK_WIDGET(_PTR(widget)));
	const PangoFontDescription *font = pango_context_get_font_description(context);
	float size = pango_font_description_get_size(font) / (float)PANGO_SCALE;
	if (pango_font_description_get_size_is_absolute(font))
		return size;
	double dpi = pango_cairo_context_get_resolution(context);
	return size * (dpi > 0 ? dpi : 96) / 72;
}

JNIEXPORT void JNICALL Java_android_widget_TextView_native_1setTextSize(JNIEnv *env, jobject this, jfloat size)
{
	GtkWidget *widget = _PTR(_GET_LONG_FIELD(this, "widget"));
	if (!GTK_IS_TEXT(widget) && !GTK_IS_BOX(widget))
		return;
	GtkLabel *label = GTK_IS_TEXT(widget) ? NULL : box_get_label(env, widget);
	PangoAttrList *attrs;

	PangoAttrList *old_attrs = label ? gtk_label_get_attributes(label) : gtk_text_get_attributes(GTK_TEXT(widget));
	if (old_attrs)
		attrs = pango_attr_list_copy(old_attrs);
	else
		attrs = pango_attr_list_new();

	PangoAttribute *size_attr = pango_attr_size_new_absolute(size * PANGO_SCALE);
	pango_attr_list_change(attrs, size_attr);
	if (label)
		gtk_label_set_attributes(label, attrs);
	else
		gtk_text_set_attributes(GTK_TEXT(widget), attrs);

	pango_attr_list_unref(attrs);
}

JNIEXPORT void JNICALL Java_android_widget_TextView_native_1set_1markup(JNIEnv *env, jobject this, jint value)
{
	GtkLabel *label = box_get_label(env, _PTR(_GET_LONG_FIELD(this, "widget")));

	gtk_label_set_use_markup(label, value);
}

JNIEXPORT void JNICALL Java_android_widget_TextView_native_1setCompoundDrawables(JNIEnv *env, jobject this, jlong widget_ptr, jlong left, jlong top, jlong right, jlong bottom)
{
	GtkWidget *box = GTK_WIDGET(_PTR(widget_ptr));
	gtk_orientable_set_orientation(GTK_ORIENTABLE(box), (left || right) ? GTK_ORIENTATION_HORIZONTAL : GTK_ORIENTATION_VERTICAL);

	GdkPaintable *paintable = _PTR(left ?: top); // paintable before text
	GtkWidget *picture = gtk_widget_get_first_child(box);
	if (GTK_IS_PICTURE(picture)) {
		gtk_picture_set_paintable(GTK_PICTURE(picture), paintable);
	} else if (paintable) {
		picture = gtk_picture_new_for_paintable(paintable);
		gtk_widget_insert_after(picture, box, NULL);
	}

	paintable = _PTR(right ?: bottom); // paintable after text
	picture = gtk_widget_get_last_child(box);
	if (GTK_IS_PICTURE(picture)) {
		gtk_picture_set_paintable(GTK_PICTURE(picture), paintable);
	} else if (paintable) {
		picture = gtk_picture_new_for_paintable(paintable);
		gtk_widget_insert_before(picture, box, NULL);
	}
}
