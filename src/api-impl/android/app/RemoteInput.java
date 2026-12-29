package android.app;

import android.os.Bundle;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class RemoteInput {
	private final String resultKey;
	private final CharSequence label;
	private final CharSequence[] choices;
	private final boolean allowFreeFormInput;
	private final int editChoicesBeforeSending;
	private final Set<String> allowedDataTypes;
	private final Bundle extras;

	private RemoteInput(Builder builder) {
		resultKey = builder.resultKey;
		label = builder.label;
		choices = builder.choices;
		allowFreeFormInput = builder.allowFreeFormInput;
		editChoicesBeforeSending = builder.editChoicesBeforeSending;
		allowedDataTypes = Collections.unmodifiableSet(new HashSet<>(builder.allowedDataTypes));
		extras = new Bundle(builder.extras);
	}

	public String getResultKey() { return resultKey; }
	public CharSequence getLabel() { return label; }
	public CharSequence[] getChoices() { return choices; }
	public boolean getAllowFreeFormInput() { return allowFreeFormInput; }
	public int getEditChoicesBeforeSending() { return editChoicesBeforeSending; }
	public Set<String> getAllowedDataTypes() { return allowedDataTypes; }
	public Bundle getExtras() { return extras; }

	public static class Builder {
		private final String resultKey;
		private CharSequence label;
		private CharSequence[] choices;
		private boolean allowFreeFormInput = true;
		private int editChoicesBeforeSending;
		private final Set<String> allowedDataTypes = new HashSet<>();
		private final Bundle extras = new Bundle();

		public Builder(String resultKey) {
			this.resultKey = resultKey;
		}

		public Builder setLabel(CharSequence label) {
			this.label = label;
			return this;
		}

		public Builder setChoices(CharSequence[] choices) {
			this.choices = choices;
			return this;
		}

		public Builder setAllowFreeFormInput(boolean allow) {
			allowFreeFormInput = allow;
			return this;
		}

		public Builder setAllowDataType(String mimeType, boolean allow) {
			if (allow)
				allowedDataTypes.add(mimeType);
			else
				allowedDataTypes.remove(mimeType);
			return this;
		}

		public Builder setEditChoicesBeforeSending(int mode) {
			editChoicesBeforeSending = mode;
			return this;
		}

		public Builder addExtras(Bundle extras) {
			if (extras != null)
				this.extras.putAll(extras);
			return this;
		}

		public RemoteInput build() {
			return new RemoteInput(this);
		}
	}
}
