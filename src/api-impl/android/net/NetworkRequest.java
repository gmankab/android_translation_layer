package android.net;

public class NetworkRequest {
	private final NetworkCapabilities required;

	private NetworkRequest(NetworkCapabilities required) {
		this.required = new NetworkCapabilities(required);
	}

	public boolean canBeSatisfiedBy(NetworkCapabilities network) {
		return required.satisfiedBy(network);
	}

	public boolean hasCapability(int capability) {
		return required.hasCapability(capability);
	}

	public boolean hasTransport(int transport) {
		return required.hasTransport(transport);
	}

	public static class Builder {
		private final NetworkCapabilities required = new NetworkCapabilities();

		public NetworkRequest build() {
			return new NetworkRequest(required);
		}

		public Builder addCapability(int capability) {
			required.addCapability(capability);
			return this;
		}

		public Builder removeCapability(int capability) {
			required.removeCapability(capability);
			return this;
		}

		public Builder addTransportType(int transport) {
			required.addTransportType(transport);
			return this;
		}

		public Builder removeTransportType(int transport) {
			required.removeTransportType(transport);
			return this;
		}
	}
}
