#include <gio/gio.h>

#include "../defines.h"
#include "../util.h"

#include "../generated_headers/android_net_ConnectivityManager.h"

JNIEXPORT jboolean JNICALL Java_android_net_ConnectivityManager_isActiveNetworkMetered(JNIEnv *env, jobject this)
{
	return g_network_monitor_get_network_metered(g_network_monitor_get_default());
}

JNIEXPORT jboolean JNICALL Java_android_net_ConnectivityManager_nativeGetNetworkAvailable(JNIEnv *env, jobject this)
{
	return g_network_monitor_get_network_available(g_network_monitor_get_default());
}

static void on_network_changed(GNetworkMonitor *self, gboolean network_available, jobject registration)
{
	JNIEnv *env = get_jni_env();
	J__ConnectivityManager__Registration__run(env, registration);
	if ((*env)->ExceptionCheck(env))
		(*env)->ExceptionDescribe(env);
}

static void release_registration(gpointer registration, GClosure *closure)
{
	JNIEnv *env = get_jni_env();
	_UNREF(registration);
}

JNIEXPORT jlong JNICALL Java_android_net_ConnectivityManager_nativeRegisterNetworkCallback(JNIEnv *env, jclass cls, jobject registration)
{
	return g_signal_connect_data(g_network_monitor_get_default(), "network-changed",
		G_CALLBACK(on_network_changed), _REF(registration), release_registration, 0);
}

JNIEXPORT void JNICALL Java_android_net_ConnectivityManager_nativeUnregisterNetworkCallback(JNIEnv *env, jclass cls, jlong signal)
{
	g_signal_handler_disconnect(g_network_monitor_get_default(), signal);
}
