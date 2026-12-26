#include "back_button.h"

#include "../api-impl-jni/app/android_app_Activity.h"

static GtkWidget *back_button;

static gboolean key_pressed(GtkEventControllerKey *controller, guint keyval, guint keycode, GdkModifierType state, GtkWidget *button)
{
	if (keyval != GDK_KEY_Escape)
		return GDK_EVENT_PROPAGATE;

	gboolean back = !(state & gtk_accelerator_get_default_mod_mask()) && gtk_widget_is_sensitive(button);
	g_object_set_data(G_OBJECT(controller), "escape-pressed", GINT_TO_POINTER(back));
	return back;
}

static void key_released(GtkEventControllerKey *controller, guint keyval, guint keycode, GdkModifierType state, GtkWidget *button)
{
	// Wait for release so holding Escape only dismisses one level.
	if (keyval == GDK_KEY_Escape && g_object_steal_data(G_OBJECT(controller), "escape-pressed") &&
	    !(state & gtk_accelerator_get_default_mod_mask()) && gtk_widget_is_sensitive(button))
		current_activity_back_pressed(false);
}

static void back_clicked(GtkButton *button, gpointer user_data)
{
	current_activity_back_pressed(true);
}

GtkWidget *back_button_new(GtkWidget *window)
{
	back_button = gtk_button_new_from_icon_name("go-previous");

	g_signal_connect(back_button, "clicked", G_CALLBACK(back_clicked), NULL);

	// Capture before a focused text editor or an Android view sees Escape.
	GtkEventController *keys = gtk_event_controller_key_new();
	gtk_event_controller_set_name(keys, "android-back");
	gtk_event_controller_set_propagation_phase(keys, GTK_PHASE_CAPTURE);
	g_signal_connect_object(keys, "key-pressed", G_CALLBACK(key_pressed), back_button, 0);
	g_signal_connect_object(keys, "key-released", G_CALLBACK(key_released), back_button, 0);
	gtk_widget_add_controller(window, keys);

	back_button_set_sensitive(false);
	return back_button;
}

void back_button_set_sensitive(bool sensitive)
{
	gtk_widget_set_sensitive(GTK_WIDGET(back_button), sensitive);
}
