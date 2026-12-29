package android.app;

import android.content.Context;
import android.content.LocusId;
import android.graphics.Bitmap;
import android.graphics.drawable.Icon;
import android.media.AudioAttributes;
import android.media.session.MediaSession;
import android.net.Uri;
import android.os.Bundle;
import android.os.Parcelable;
import android.widget.RemoteViews;
import java.util.ArrayList;
import java.util.List;

public class Notification implements Parcelable {

	public static final AudioAttributes AUDIO_ATTRIBUTES_DEFAULT = new AudioAttributes();

	public long when;

	public int audioStreamType;

	public int icon;

	public PendingIntent deleteIntent;

	public CharSequence tickerText;

	public int iconLevel;

	public RemoteViews bigContentView;

	public RemoteViews contentView;

	public RemoteViews headsUpContentView;

	public long[] vibrate;

	public int ledARGB;

	public int ledOnMS;

	public int ledOffMS;

	public int flags;

	public int defaults;

	public Uri sound;

	public AudioAttributes audioAttributes;

	public Bundle extras = new Bundle();

	public String category;

	String text;
	String title;
	List<Action> actions = new ArrayList<Action>();
	PendingIntent intent;
	String iconPath;
	boolean ongoing;
	Style style;
	private String channelId;
	private String group;
	private String shortcutId;
	private LocusId locusId;
	private boolean allowContextualActions = true;
	private BubbleMetadata bubbleMetadata;

	public String toString() {
		return "Notification [" + title + ", " + text + ", " + actions + "]";
	}

	public String getChannelId() { return channelId; }
	public String getGroup() { return group; }
	public String getShortcutId() { return shortcutId; }
	public LocusId getLocusId() { return locusId; }
	public boolean getAllowSystemGeneratedContextualActions() { return allowContextualActions; }
	public BubbleMetadata getBubbleMetadata() { return bubbleMetadata; }

	// AndroidX passes null here even on systems without notification bubbles.
	public static final class BubbleMetadata {}

	public static class Builder {
		private final Context mContext;
		private Notification notification;

		public Builder(Context context) {
			mContext = context;
			notification = new Notification();
		}

		public Builder(Context context, String channelId) {
			this(context);
			notification.channelId = channelId;
		}

		public Builder setChannelId(String channelId) {
			notification.channelId = channelId;
			return this;
		}

		public Builder setWhen(long when) {
			notification.when = when;
			return this;
		}

		public Builder setSmallIcon(int icon, int level) {
			notification.iconPath = mContext.getString(icon);
			return this;
		}

		public Builder setContent(RemoteViews contentView) { return this; }

		public Builder setTicker(CharSequence tickerText, RemoteViews contentView) { return this; }

		public Builder setVibrate(long[] pattern) { return this; }

		public Builder setLights(int argb, int onMs, int offMs) { return this; }

		public Builder setOngoing(boolean ongoing) {
			notification.ongoing = ongoing;
			return this;
		}

		public Builder setOnlyAlertOnce(boolean onlyAlertOnce) { return this; }

		public Builder setAutoCancel(boolean autoCancel) { return this; }

		public Builder setDefaults(int defaults) { return this; }

		public Builder setContentTitle(CharSequence title) {
			notification.title = title != null ? title.toString() : null;
			return this;
		}

		public Builder setContentText(CharSequence text) {
			notification.text = text != null ? text.toString() : null;
			return this;
		}

		public Builder setContentInfo(CharSequence info) { return this; }

		public Builder setContentIntent(PendingIntent intent) {
			notification.intent = intent;
			return this;
		}

		public Builder setDeleteIntent(PendingIntent intent) { return this; }

		public Builder setFullScreenIntent(PendingIntent intent, boolean highPriority) { return this; }

		public Builder setLargeIcon(Bitmap icon) { return this; }

		public Builder setNumber(int number) { return this; }

		public Builder setProgress(int max, int progress, boolean indeterminate) { return this; }

		public Builder setSubText(CharSequence subText) { return this; }

		public Builder setUsesChronometer(boolean useChronometer) { return this; }

		public Builder setPriority(int priority) { return this; }

		public Builder setShowWhen(boolean showWhen) { return this; }

		public Builder setLocalOnly(boolean localOnly) { return this; }

		public Builder setGroup(String group) {
			notification.group = group;
			return this;
		}

		public Builder setSortKey(String sortKey) { return this; }

		public Builder setGroupSummary(boolean isGroupSummary) { return this; }

		public Builder setCategory(String category) {
			notification.category = category;
			return this;
		}

		public Builder setColor(int argb) { return this; }

		public Builder setVisibility(int visibility) { return this; }

		public Builder setPublicVersion(Notification notification) { return this; }

		public Builder setSound(Uri sound, AudioAttributes audioAttributes) { return this; }

		public Builder addAction(Action action) {
			notification.actions.add(action);
			return this;
		}

		public Builder setStyle(Style style) {
			notification.style = style;
			if (style instanceof MediaStyle) {
				notification.ongoing = true;
			}
			return this;
		}

		public Builder setExtras(Bundle extras) {
			notification.extras = extras == null ? new Bundle() : new Bundle(extras);
			return this;
		}

		public Builder addPerson(String uri) { return this; }

		public Builder addPerson(Person person) { return this; }

		public Builder setAllowSystemGeneratedContextualActions(boolean allow) {
			notification.allowContextualActions = allow;
			return this;
		}

		public Builder setBubbleMetadata(BubbleMetadata metadata) {
			notification.bubbleMetadata = metadata;
			return this;
		}

		public Builder setLocusId(LocusId id) {
			notification.locusId = id;
			return this;
		}

		public Builder setShortCriticalText(String text) { return this; }

		public Builder setLargeIcon(Icon icon) { return this; }

		public Builder setRemoteInputHistory(CharSequence[] history) { return this; }

		public Builder setBadgeIconType(int iconType) { return this; }

		public Builder setSettingsText(CharSequence settingsText) { return this; }

		public Builder setShortcutId(String shortcutId) {
			notification.shortcutId = shortcutId;
			return this;
		}

		public Builder setTimeoutAfter(long timeout) { return this; }

		public Builder setGroupAlertBehavior(int groupAlertBehavior) { return this; }

		public Builder setSound(Uri sound) { return this; }

		public Builder setSmallIcon(int icon) { return this.setSmallIcon(icon, -1); }

		public Builder setTicker(CharSequence tickerText) { return this; }

		public Builder addExtras(Bundle bundle) {
			if (bundle != null)
				notification.extras.putAll(bundle);
			return this;
		}

		public Notification build() {
			if (notification.style != null)
				notification.style.apply(notification);
			return notification;
		}
	}

	public static class Action {

		int icon;
		String title;
		PendingIntent intent;
		private final Bundle extras = new Bundle();
		private final List<RemoteInput> remoteInputs = new ArrayList<>();
		private boolean allowGeneratedReplies = true;
		private boolean contextual;
		private boolean authenticationRequired;
		private int semanticAction;
		private int emphasisHint;
		private int styleHint;

		public Bundle getExtras() { return extras; }
		public RemoteInput[] getRemoteInputs() {
			return remoteInputs.isEmpty() ? null : remoteInputs.toArray(new RemoteInput[0]);
		}
		public boolean getAllowGeneratedReplies() { return allowGeneratedReplies; }
		public boolean isContextual() { return contextual; }
		public boolean isAuthenticationRequired() { return authenticationRequired; }
		public int getSemanticAction() { return semanticAction; }
		public int getEmphasisHint() { return emphasisHint; }
		public int getStyleHint() { return styleHint; }

		public String toString() {
			return "Action [" + icon + ", " + title + ", " + intent + "]";
		}

		public static final class Builder {

			private Action action;
			public Builder(int icon, CharSequence title, PendingIntent intent) {
				action = new Action();
				action.icon = icon;
				action.title = String.valueOf(title);
				action.intent = intent;
			}

			public Builder(Icon icon, CharSequence title, PendingIntent intent) {
				this(0, title, intent);
			}

			public Builder addExtras(Bundle extras) {
				if (extras != null)
					action.extras.putAll(extras);
				return this;
			}

			public Builder addRemoteInput(RemoteInput remoteInput) {
				action.remoteInputs.add(remoteInput);
				return this;
			}

			public Builder setAllowGeneratedReplies(boolean allow) {
				action.allowGeneratedReplies = allow;
				return this;
			}

			public Builder setSemanticAction(int semanticAction) {
				action.semanticAction = semanticAction;
				return this;
			}

			public Builder setContextual(boolean contextual) {
				action.contextual = contextual;
				return this;
			}

			public Builder setAuthenticationRequired(boolean required) {
				action.authenticationRequired = required;
				return this;
			}

			public Builder setEmphasisHint(int hint) {
				action.emphasisHint = hint;
				return this;
			}

			public Builder setStyleHint(int hint) {
				action.styleHint = hint;
				return this;
			}

			public Action build() {
				return action;
			}
		}
	}

	public static abstract class Style {
		public void setBuilder(Builder builder) {
			if (builder != null)
				builder.setStyle(this);
		}

		void apply(Notification notification) {}
	}

	public static class MessagingStyle extends Style {
		private final Person user;
		private CharSequence conversationTitle;
		private boolean groupConversation;
		private final List<Message> messages = new ArrayList<>();
		private final List<Message> history = new ArrayList<>();

		public MessagingStyle(Person user) { this.user = user; }
		public MessagingStyle(CharSequence name) { this(new Person.Builder().setName(name).build()); }
		public Person getUser() { return user; }
		public List<Message> getMessages() { return messages; }
		public List<Message> getHistoricMessages() { return history; }
		public CharSequence getConversationTitle() { return conversationTitle; }
		public boolean isGroupConversation() { return groupConversation; }

		public MessagingStyle setConversationTitle(CharSequence title) {
			conversationTitle = title;
			return this;
		}

		public MessagingStyle setGroupConversation(boolean group) {
			groupConversation = group;
			return this;
		}

		public MessagingStyle addMessage(Message message) {
			messages.add(message);
			return this;
		}

		public MessagingStyle addHistoricMessage(Message message) {
			history.add(message);
			return this;
		}

		@Override
		void apply(Notification notification) {
			// Prefer the app's preview. Desktop notifications only have one title and body.
			if (messages.isEmpty())
				return;
			Message last = messages.get(messages.size() - 1);
			CharSequence title = conversationTitle != null ? conversationTitle : last.getSender();
			if (notification.title == null && title != null)
				notification.title = title.toString();
			if (notification.text == null && last.text != null)
				notification.text = last.text.toString();
		}

		public static final class Message {
			private final CharSequence text;
			private final long timestamp;
			private final Person sender;
			private final Bundle extras = new Bundle();
			private String mimeType;
			private Uri uri;

			public Message(CharSequence text, long timestamp, Person sender) {
				this.text = text;
				this.timestamp = timestamp;
				this.sender = sender;
			}

			public Message(CharSequence text, long timestamp, CharSequence sender) {
				this(text, timestamp, sender == null ? null : new Person.Builder().setName(sender).build());
			}

			public Message setData(String mimeType, Uri uri) {
				this.mimeType = mimeType;
				this.uri = uri;
				return this;
			}

			public Bundle getExtras() { return extras; }
			public CharSequence getText() { return text; }
			public long getTimestamp() { return timestamp; }
			public Person getSenderPerson() { return sender; }
			public CharSequence getSender() { return sender == null ? null : sender.getName(); }
			public String getDataMimeType() { return mimeType; }
			public Uri getDataUri() { return uri; }
		}
	}

	// GNotification displays the existing text preview for picture notifications.
	public static class BigPictureStyle extends Style {
		public BigPictureStyle() {}
		public BigPictureStyle(Builder builder) { setBuilder(builder); }
		public BigPictureStyle bigPicture(Bitmap bitmap) { return this; }
		public BigPictureStyle bigPicture(Icon icon) { return this; }
		public BigPictureStyle bigLargeIcon(Bitmap bitmap) { return this; }
		public BigPictureStyle bigLargeIcon(Icon icon) { return this; }
		public BigPictureStyle setBigContentTitle(CharSequence title) { return this; }
		public BigPictureStyle setContentDescription(CharSequence description) { return this; }
		public BigPictureStyle setSummaryText(CharSequence text) { return this; }
		public BigPictureStyle showBigPictureWhenCollapsed(boolean show) { return this; }
	}

	public static class MediaStyle extends Style {

		public MediaStyle setShowActionsInCompactView(int... viewActions) { return this; }

		public MediaStyle setMediaSession(MediaSession.Token token) { return this; }
	}

	public static class BigTextStyle extends Style {

		public BigTextStyle() {}
		public BigTextStyle(Notification.Builder builder) { setBuilder(builder); }

		public BigTextStyle setBigContentTitle(CharSequence title) { return this; }

		public BigTextStyle bigText(CharSequence text) { return this; }

		public BigTextStyle setSummaryText(CharSequence summaryText) { return this; }
	}

	public static class InboxStyle extends Style {

		public InboxStyle(Notification.Builder builder) { setBuilder(builder); }

		public InboxStyle setBigContentTitle(CharSequence title) { return this; }

		public InboxStyle setSummaryText(CharSequence summaryText) { return this; }

		public InboxStyle addLine(CharSequence line) { return this; }
	}
}
