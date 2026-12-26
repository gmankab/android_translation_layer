package android.net;

import android.atl.annotation.Export;
import android.os.Handler;
import android.os.Looper;

import java.util.Objects;

class ProxyInfo {}

public class ConnectivityManager {

	public static class NetworkCallback {
		private Registration registration;

		public void onAvailable(Network network) {}

		public void onLost(Network network) {}
	}

	// GNetworkMonitor reports changes to the single network exposed by ATL.
	// Notify a request only when that network starts or stops matching it.
	private final class Registration implements Runnable {
		final NetworkRequest request;
		final NetworkCallback callback;
		final Network network = new Network();
		long signal;
		boolean available;

		Registration(NetworkRequest request, NetworkCallback callback) {
			this.request = request;
			this.callback = callback;
		}

		@Export
		@Override
		public void run() {
			boolean matches;
			synchronized (callback) {
				if (callback.registration != this)
					return;
				matches = request.canBeSatisfiedBy(getNetworkCapabilities(network));
				if (matches == available)
					return;
				available = matches;
			}
			if (matches)
				callback.onAvailable(network);
			else
				callback.onLost(network);
		}
	}

	public NetworkInfo getNetworkInfo(Network network) {
		return network == null ? null : getActiveNetworkInfo();
	}

	public NetworkInfo getNetworkInfo(int networkType) {
		return new NetworkInfo(nativeGetNetworkAvailable());
	}

	public NetworkInfo getActiveNetworkInfo() {
		return new NetworkInfo(nativeGetNetworkAvailable());
	}

	private static native long nativeRegisterNetworkCallback(Registration registration);
	private static native void nativeUnregisterNetworkCallback(long signal);

	public void registerNetworkCallback(NetworkRequest request, NetworkCallback callback) {
		Objects.requireNonNull(request);
		Registration registration = new Registration(request, callback);
		synchronized (callback) {
			if (callback.registration != null)
				throw new IllegalArgumentException("NetworkCallback already registered");
			registration.signal = nativeRegisterNetworkCallback(registration);
			callback.registration = registration;
		}
		new Handler(Looper.getMainLooper()).post(registration);
	}

	public void unregisterNetworkCallback(NetworkCallback callback) {
		synchronized (callback) {
			if (callback.registration != null) {
				long signal = callback.registration.signal;
				callback.registration = null;
				nativeUnregisterNetworkCallback(signal);
			}
		}
	}

	public native boolean isActiveNetworkMetered();

	public static final int RESTRICT_BACKGROUND_STATUS_DISABLED = 1;

	public int getRestrictBackgroundStatus() {
		// ATL does not restrict background traffic, even on metered networks.
		return RESTRICT_BACKGROUND_STATUS_DISABLED;
	}

	protected native boolean nativeGetNetworkAvailable();

	public NetworkInfo[] getAllNetworkInfo() {
		return new NetworkInfo[] {getActiveNetworkInfo()};
	}

	public Network getActiveNetwork() {
		return new Network();
	}

	public Network[] getAllNetworks() {
		return new Network[] {getActiveNetwork()};
	}

	public NetworkCapabilities getNetworkCapabilities(Network network) {
		// as in getActiveNetworkInfo, a null network means there is none to report on
		if (network == null || !nativeGetNetworkAvailable())
			return null;

		NetworkCapabilities capabilities = new NetworkCapabilities();
		capabilities.addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);

		if (!isActiveNetworkMetered())
			capabilities.addCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED);

		capabilities.addTransportType(NetworkCapabilities.TRANSPORT_WIFI);

		return capabilities;
	}

	public void registerDefaultNetworkCallback(NetworkCallback cb, Handler hdl) {}

	public void registerDefaultNetworkCallback(NetworkCallback cb) {}

	public ProxyInfo getDefaultProxy() { return null; }

	public LinkProperties getLinkProperties(Network network) { return null; }
}
